package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.PersianUtils
import com.example.data.local.AppDatabase
import com.example.data.local.DocumentVaultEntity
import com.example.data.local.FamilyMemberEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.OrderEntity
import com.example.data.local.OrderMessageEntity
import com.example.data.local.ReminderEntity
import com.example.data.local.SavedRecordEntity
import com.example.data.local.SessionPreferences
import com.example.data.local.SessionState
import com.example.data.local.UserEntity
import com.example.data.local.WalletTransactionEntity
import com.example.data.model.AuthState
import com.example.data.model.AuthStep
import com.example.data.model.CatalogPayload
import com.example.data.model.DynamicService
import com.example.data.model.ThemeMode
import com.example.data.remote.CatalogServerClient
import com.example.data.remote.OtpSendResult
import com.example.data.remote.OtpVerifyResult
import com.example.data.remote.RayganSmsRepository
import com.example.data.repository.KafinetRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    val repository = KafinetRepository(
        context = application,
        userDao = db.userDao(),
        orderDao = db.orderDao(),
        notificationDao = db.notificationDao(),
        catalogCacheDao = db.catalogCacheDao(),
        documentVaultDao = db.documentVaultDao(),
        walletDao = db.walletDao(),
        reminderDao = db.reminderDao(),
        familyMemberDao = db.familyMemberDao(),
        savedRecordDao = db.savedRecordDao(),
        sessionPreferences = SessionPreferences(application),
        rayganSmsRepository = RayganSmsRepository(),
        catalogServerClient = CatalogServerClient(),
    )

    val sessionState: StateFlow<SessionState> = repository.sessionFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SessionState(),
        )

    private val _sessionLoaded = MutableStateFlow(false)
    val sessionLoaded: StateFlow<Boolean> = _sessionLoaded.asStateFlow()

    val catalog: StateFlow<CatalogPayload> = repository.catalogFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CatalogPayload())

    val currentUser: StateFlow<UserEntity?> = sessionState
        .flatMapLatest { session ->
            val phone = session.currentPhone
            if (phone.isNullOrBlank()) flowOf(null) else repository.observeUser(phone)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val orders: StateFlow<List<OrderEntity>> = sessionState
        .flatMapLatest { session ->
            val phone = session.currentPhone
            if (phone.isNullOrBlank()) flowOf(emptyList()) else repository.observeOrders(phone)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = sessionState
        .flatMapLatest { session ->
            val phone = session.currentPhone
            if (phone.isNullOrBlank()) flowOf(emptyList()) else repository.observeNotifications(phone)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadCount: StateFlow<Int> = sessionState
        .flatMapLatest { session ->
            val phone = session.currentPhone
            if (phone.isNullOrBlank()) flowOf(0) else repository.observeUnreadCount(phone)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val vaultDocuments: StateFlow<List<DocumentVaultEntity>> = sessionState
        .flatMapLatest { session ->
            val phone = session.currentPhone
            if (phone.isNullOrBlank()) flowOf(emptyList()) else repository.observeVaultDocuments(phone)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val walletTransactions: StateFlow<List<WalletTransactionEntity>> = sessionState
        .flatMapLatest { session ->
            val phone = session.currentPhone
            if (phone.isNullOrBlank()) flowOf(emptyList()) else repository.observeWalletTransactions(phone)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reminders: StateFlow<List<ReminderEntity>> = sessionState
        .flatMapLatest { session ->
            val phone = session.currentPhone
            if (phone.isNullOrBlank()) flowOf(emptyList()) else repository.observeReminders(phone)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val familyMembers: StateFlow<List<FamilyMemberEntity>> = sessionState
        .flatMapLatest { session ->
            val phone = session.currentPhone
            if (phone.isNullOrBlank()) flowOf(emptyList()) else repository.observeFamilyMembers(phone)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedRecords: StateFlow<List<SavedRecordEntity>> = sessionState
        .flatMapLatest { session ->
            val phone = session.currentPhone
            if (phone.isNullOrBlank()) flowOf(emptyList()) else repository.observeSavedRecords(phone)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _homeSearchQuery = MutableStateFlow("")
    val homeSearchQuery: StateFlow<String> = _homeSearchQuery.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private var pendingServiceId: String? = null
    private var reorderPrefillPair: Pair<String, String>? = null
    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeedCatalog()
        }
        viewModelScope.launch {
            repository.sessionFlow.collect { session ->
                _sessionLoaded.value = true
                val phone = session.currentPhone
                if (!phone.isNullOrBlank()) {
                    repository.ensureDemoOrdersForUser(phone)
                    repository.ensureDemoRemindersForUser(phone)
                }
            }
        }
        // Silent background auto-sync loop: pulls admin panel updates (fields, docs, prices, icons)
        // seamlessly in real time without manual refresh or restarting forms.
        viewModelScope.launch {
            delay(1_200L)
            while (isActive) {
                val url = sessionState.value.adminServerUrl
                runCatching { repository.autoSyncCatalogSilently(url) }
                delay(6_000L)
            }
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun setPendingService(serviceId: String?) {
        pendingServiceId = serviceId
    }

    fun consumePendingService(): String? {
        val id = pendingServiceId
        pendingServiceId = null
        return id
    }

    fun setHomeSearchQuery(q: String) {
        _homeSearchQuery.value = q
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setNotificationsEnabled(enabled)
        }
    }

    fun setVaultLockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setVaultLockEnabled(enabled)
            _toastMessage.value = if (enabled) {
                "قفل امنیتی اثر انگشت / رمز گوشی برای کیف مدارک و کیف پول فعال شد."
            } else {
                "قفل امنیتی غیرفعال شد."
            }
        }
    }

    fun setEasyModeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setEasyModeEnabled(enabled)
            _toastMessage.value = if (enabled) {
                "حالت آسان فعال شد (نوشته‌های درشت‌تر و راهنمای صوتی)."
            } else {
                "حالت نمایش استاندارد فعال شد."
            }
        }
    }

    fun setGuestGender(gender: String) {
        val clean = if (gender == "female") "female" else "male"
        viewModelScope.launch {
            repository.setGuestGender(clean)
        }
    }

    // --- Authentication Flow (Mobile -> Lookup Existing vs New -> OTP) ---

    fun updatePhoneInput(input: String) {
        val cleaned = PersianUtils.toEnglishDigits(input).filter { it.isDigit() || it == '+' }.take(14)
        _authState.update { it.copy(phoneInput = cleaned, errorMessage = null, infoBanner = null) }
    }

    fun updateOtpInput(input: String) {
        val cleaned = PersianUtils.toEnglishDigits(input).filter { it.isDigit() }.take(6)
        _authState.update { it.copy(otpInput = cleaned, errorMessage = null) }
    }

    fun backToPhoneInput() {
        timerJob?.cancel()
        _authState.update {
            it.copy(
                step = AuthStep.PHONE_INPUT,
                otpInput = "",
                resendSecondsLeft = 0,
                errorMessage = null,
                statusMessage = null,
                infoBanner = null,
            )
        }
    }

    fun submitPhoneForOtp() {
        val raw = _authState.value.phoneInput
        if (!PersianUtils.isValidIranMobile(raw)) {
            _authState.update {
                it.copy(errorMessage = "لطفاً یک شماره موبایل معتبر ایرانی (مثلاً ۰۹۱۲۳۴۵۶۷۸۹) وارد کنید.")
            }
            return
        }
        val normalized = PersianUtils.normalizePhone(raw)
        viewModelScope.launch {
            _authState.update { it.copy(isLoading = true, errorMessage = null, infoBanner = null) }
            val existingUser = repository.findUserByPhone(normalized)
            val isExisting = existingUser != null

            when (val result = repository.sendOtp(normalized)) {
                is OtpSendResult.Success -> {
                    _authState.update {
                        it.copy(
                            isLoading = false,
                            normalizedPhone = normalized,
                            isExistingUser = isExisting,
                            step = AuthStep.OTP_VERIFY,
                            otpInput = "",
                            statusMessage = if (result.isTestMode) {
                                "حالت موقت فعال است — کد تأیید پیش‌فرض: ۱۲۳۴۵۶"
                            } else if (isExisting) {
                                "کد ورود برای ${PersianUtils.toPersianDigits(normalized)} پیامک شد."
                            } else {
                                "شماره جدید است؛ کد تأیید ثبت‌نام به ${PersianUtils.toPersianDigits(normalized)} ارسال شد."
                            },
                            errorMessage = null,
                        )
                    }
                    startResendTimer()
                }
                is OtpSendResult.Error -> {
                    _authState.update {
                        it.copy(
                            isLoading = false,
                            normalizedPhone = normalized,
                            isExistingUser = isExisting,
                            errorMessage = result.messageFa,
                        )
                    }
                }
            }
        }
    }

    fun resendOtp() {
        val state = _authState.value
        if (state.resendSecondsLeft > 0 || state.normalizedPhone.isBlank()) return
        viewModelScope.launch {
            _authState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.sendOtp(state.normalizedPhone)) {
                is OtpSendResult.Success -> {
                    _authState.update {
                        it.copy(
                            isLoading = false,
                            statusMessage = if (result.isTestMode) {
                                "کد تأیید پیش‌فرض همچنان ۱۲۳۴۵۶ است."
                            } else {
                                "کد تأیید مجدداً ارسال شد."
                            },
                            errorMessage = null,
                        )
                    }
                    startResendTimer()
                }
                is OtpSendResult.Error -> {
                    _authState.update {
                        it.copy(isLoading = false, errorMessage = result.messageFa)
                    }
                }
            }
        }
    }

    fun verifyOtp(onLoginComplete: () -> Unit) {
        val state = _authState.value
        val code = state.otpInput.trim()
        if (code.length < 4) {
            _authState.update { it.copy(errorMessage = "لطفاً کد تأیید را کامل وارد کنید.") }
            return
        }
        viewModelScope.launch {
            _authState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.verifyOtp(state.normalizedPhone, code)) {
                is OtpVerifyResult.Verified -> {
                    timerJob?.cancel()
                    if (state.isExistingUser) {
                        repository.loginExistingUser(state.normalizedPhone)
                        _authState.value = AuthState()
                        _toastMessage.value = "با موفقیت وارد حساب کاربری خود شدید."
                        onLoginComplete()
                    } else {
                        _authState.update {
                            it.copy(
                                isLoading = false,
                                step = AuthStep.REGISTER_PROFILE,
                                statusMessage = "شماره شما تأیید شد! لطفاً اطلاعات حساب خود را تکمیل کنید.",
                                errorMessage = null,
                            )
                        }
                    }
                }
                is OtpVerifyResult.Invalid -> {
                    _authState.update { it.copy(isLoading = false, errorMessage = result.messageFa) }
                }
                is OtpVerifyResult.Error -> {
                    _authState.update { it.copy(isLoading = false, errorMessage = result.messageFa) }
                }
            }
        }
    }

    fun completeRegistration(
        firstName: String,
        lastName: String,
        nationalCode: String,
        province: String,
        city: String,
        gender: String,
        email: String,
        onRegistered: () -> Unit,
    ) {
        val cleanFirst = PersianUtils.sanitizeText(firstName.trim(), 40)
        val cleanLast = PersianUtils.sanitizeText(lastName.trim(), 50)
        val cleanNational = PersianUtils.toEnglishDigits(nationalCode).filter { it.isDigit() }
        val cleanEmail = PersianUtils.sanitizeText(email.trim(), 80)
        val cleanGender = if (gender == "female") "female" else "male"
        val cleanProvince = province.trim().ifBlank { "تهران" }
        val cleanCity = city.trim().ifBlank { "تهران" }

        if (cleanFirst.length < 2 || cleanLast.length < 2) {
            _authState.update { it.copy(errorMessage = "نام و نام خانوادگی باید حداقل ۲ حرف باشند.") }
            return
        }
        if (!PersianUtils.isValidNationalCode(cleanNational)) {
            _authState.update { it.copy(errorMessage = "کد ملی ۱۰ رقمی واردشده معتبر نیست.") }
            return
        }
        if (cleanEmail.isNotBlank() && !cleanEmail.contains("@")) {
            _authState.update { it.copy(errorMessage = "نشانی ایمیل معتبر نیست.") }
            return
        }

        val phone = _authState.value.normalizedPhone
        viewModelScope.launch {
            _authState.update { it.copy(isLoading = true, errorMessage = null) }
            val user = UserEntity(
                phone = phone,
                firstName = cleanFirst,
                lastName = cleanLast,
                nationalCode = cleanNational,
                province = cleanProvince,
                city = cleanCity,
                gender = cleanGender,
                email = cleanEmail,
            )
            repository.registerNewUser(user)
            repository.setGuestGender(cleanGender)
            _authState.value = AuthState()
            _toastMessage.value = "ثبت‌نام شما با موفقیت انجام شد، $cleanFirst عزیز!"
            onRegistered()
        }
    }

    fun enterGuestMode(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.enterGuestMode()
            _authState.value = AuthState()
            onDone()
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            pendingServiceId = null
            repository.logout()
            _authState.value = AuthState()
            onLoggedOut()
        }
    }

    fun updateProfile(
        firstName: String,
        lastName: String,
        nationalCode: String,
        province: String,
        city: String,
        gender: String,
        email: String,
        onResult: (Boolean, String) -> Unit,
    ) {
        val existing = currentUser.value ?: return onResult(false, "کاربر یافت نشد.")
        val cleanFirst = PersianUtils.sanitizeText(firstName.trim(), 40)
        val cleanLast = PersianUtils.sanitizeText(lastName.trim(), 50)
        val cleanNational = PersianUtils.toEnglishDigits(nationalCode).filter { it.isDigit() }
        val cleanGender = if (gender == "female") "female" else "male"
        if (cleanFirst.length < 2 || cleanLast.length < 2) {
            return onResult(false, "نام و نام خانوادگی معتبر وارد کنید.")
        }
        if (!PersianUtils.isValidNationalCode(cleanNational)) {
            return onResult(false, "کد ملی ۱۰ رقمی معتبر نیست.")
        }
        viewModelScope.launch {
            repository.updateUserProfile(
                existing.copy(
                    firstName = cleanFirst,
                    lastName = cleanLast,
                    nationalCode = cleanNational,
                    province = province.trim().ifBlank { existing.province },
                    city = city.trim().ifBlank { existing.city },
                    gender = cleanGender,
                    email = PersianUtils.sanitizeText(email.trim(), 80),
                )
            )
            repository.setGuestGender(cleanGender)
            onResult(true, "مشخصات حساب با موفقیت ذخیره شد.")
        }
    }

    // --- Orders, Vault, Wallet, Reminders & Notifications ---

    fun setReorderPrefill(serviceId: String, submittedFieldsJson: String) {
        reorderPrefillPair = serviceId to submittedFieldsJson
    }

    fun consumeReorderPrefill(serviceId: String): String? {
        val pair = reorderPrefillPair
        return if (pair != null && pair.first == serviceId) {
            reorderPrefillPair = null
            pair.second
        } else null
    }

    fun saveVaultDocument(
        docType: String,
        titleFa: String,
        imageUri: String,
        ownerName: String = "خودم",
        note: String = "",
    ) {
        val phone = sessionState.value.currentPhone ?: return
        viewModelScope.launch {
            repository.saveVaultDocument(phone, docType, titleFa, imageUri, ownerName, note)
            _toastMessage.value = "مدرک «$titleFa» به‌صورت امن فقط روی گوشی شما ذخیره شد."
        }
    }

    fun saveFamilyMember(
        fullName: String,
        relationFa: String,
        nationalCode: String,
        phone: String,
        birthDateFa: String,
    ) {
        val ownerPhone = sessionState.value.currentPhone ?: return
        val cleanName = PersianUtils.sanitizeText(fullName.trim(), 60)
        val cleanNat = PersianUtils.toEnglishDigits(nationalCode).filter { it.isDigit() }
        if (cleanName.length < 3) {
            _toastMessage.value = "نام و نام خانوادگی را کامل وارد کنید."
            return
        }
        if (!PersianUtils.isValidNationalCode(cleanNat)) {
            _toastMessage.value = "کد ملی ۱۰ رقمی معتبر نیست."
            return
        }
        viewModelScope.launch {
            repository.saveFamilyMember(
                FamilyMemberEntity(
                    userPhone = ownerPhone,
                    fullName = cleanName,
                    relationFa = relationFa.ifBlank { "خانواده" },
                    nationalCode = cleanNat,
                    phone = PersianUtils.toEnglishDigits(phone).filter { it.isDigit() }.take(11),
                    birthDateFa = PersianUtils.sanitizeText(birthDateFa.trim(), 20),
                )
            )
            _toastMessage.value = "پروفایل «$cleanName» اضافه شد."
        }
    }

    fun deleteFamilyMember(id: Long) {
        viewModelScope.launch {
            repository.deleteFamilyMember(id)
            _toastMessage.value = "عضو خانواده حذف شد."
        }
    }

    fun saveArchiveRecord(
        recordType: String,
        labelFa: String,
        valueText: String,
        note: String,
    ) {
        val phone = sessionState.value.currentPhone ?: return
        val cleanLabel = PersianUtils.sanitizeText(labelFa.trim(), 60)
        val cleanVal = PersianUtils.sanitizeText(valueText.trim(), 80)
        if (cleanLabel.isBlank() || cleanVal.isBlank()) {
            _toastMessage.value = "عنوان و مقدار را وارد کنید."
            return
        }
        viewModelScope.launch {
            repository.saveRecord(
                SavedRecordEntity(
                    userPhone = phone,
                    recordType = recordType,
                    labelFa = cleanLabel,
                    valueText = cleanVal,
                    note = PersianUtils.sanitizeText(note.trim(), 160),
                )
            )
            _toastMessage.value = "«$cleanLabel» در آرشیو امن ذخیره شد."
        }
    }

    fun deleteArchiveRecord(id: Long) {
        viewModelScope.launch {
            repository.deleteRecord(id)
            _toastMessage.value = "مورد از آرشیو حذف شد."
        }
    }

    fun deleteVaultDocument(id: Long) {
        viewModelScope.launch {
            repository.deleteVaultDocument(id)
            _toastMessage.value = "مدرک از کیف مدارک حذف شد."
        }
    }

    fun topUpWallet(amountToman: Long) {
        val phone = sessionState.value.currentPhone ?: return
        viewModelScope.launch {
            val ok = repository.topUpWallet(phone, amountToman)
            _toastMessage.value = if (ok) {
                "موجودی کیف پول به میزان ${PersianUtils.formatToman(amountToman)} افزایش یافت."
            } else {
                "افزایش موجودی انجام نشد."
            }
        }
    }

    fun applyReferralCode(code: String) {
        val phone = sessionState.value.currentPhone ?: return
        viewModelScope.launch {
            val (_, msg) = repository.applyReferralCode(phone, code)
            _toastMessage.value = msg
        }
    }

    fun settleRemainingOrderPayment(orderId: Long) {
        val phone = sessionState.value.currentPhone ?: return
        viewModelScope.launch {
            val (_, msg) = repository.settleRemainingOrderPayment(phone, orderId)
            _toastMessage.value = msg
        }
    }

    fun addReminder(title: String, categoryKey: String, dueDateFa: String, daysFromNow: Int, note: String) {
        val phone = sessionState.value.currentPhone ?: return
        if (title.isBlank()) {
            _toastMessage.value = "لطفاً عنوان یادآور را وارد کنید."
            return
        }
        viewModelScope.launch {
            repository.addReminder(phone, title, categoryKey, dueDateFa, daysFromNow, note)
            _toastMessage.value = "یادآور «$title» ثبت شد."
        }
    }

    fun toggleReminderDone(id: Long, isDone: Boolean) {
        viewModelScope.launch { repository.toggleReminderDone(id, isDone) }
    }

    fun deleteReminder(id: Long) {
        viewModelScope.launch {
            repository.deleteReminder(id)
            _toastMessage.value = "یادآور حذف شد."
        }
    }

    fun createOrder(
        service: DynamicService,
        fieldValues: Map<String, String>,
        notes: String,
        attachmentUri: String?,
        promoCode: String? = null,
        discountToman: Long = 0L,
        paymentMode: String = "pay_later",
        voiceNotePath: String? = null,
        voiceDurationSec: Int = 0,
        isExpress: Boolean = false,
        expressFeeToman: Long = 0L,
        deliverySlotFa: String = "عادی (اولین فرصت)",
        forFamilyMemberName: String = "",
        onCreated: (Long) -> Unit,
        onRequireLogin: () -> Unit,
    ) {
        val phone = sessionState.value.currentPhone
        if (phone.isNullOrBlank()) {
            onRequireLogin()
            return
        }
        viewModelScope.launch {
            val orderId = repository.createOrder(
                userPhone = phone,
                service = service,
                fieldValues = fieldValues,
                notes = notes,
                attachmentUri = attachmentUri,
                adminServerUrl = sessionState.value.adminServerUrl,
                promoCode = promoCode,
                discountToman = discountToman,
                paymentMode = paymentMode,
                voiceNotePath = voiceNotePath,
                voiceDurationSec = voiceDurationSec,
                isExpress = isExpress,
                expressFeeToman = expressFeeToman,
                deliverySlotFa = deliverySlotFa,
                forFamilyMemberName = forFamilyMemberName,
            )
            _toastMessage.value = "سفارش «${service.shortTitleFa}» با موفقیت ثبت شد."
            onCreated(orderId)
        }
    }

    fun resolveMissingDoc(orderId: Long, newUri: String) {
        val phone = sessionState.value.currentPhone ?: return
        viewModelScope.launch {
            repository.resolveMissingDoc(phone, orderId, newUri)
            _toastMessage.value = "مدرک جایگزین با موفقیت ارسال شد."
        }
    }

    fun submitOrderRating(orderId: Long, stars: Int, comment: String) {
        viewModelScope.launch {
            repository.submitOrderRating(orderId, stars, comment)
            _toastMessage.value = "از ثبت امتیاز و نظر ارزشمند شما سپاسگزاریم!"
        }
    }

    fun observeOrder(orderId: Long): Flow<OrderEntity?> = repository.observeOrder(orderId)

    fun observeOrderMessages(orderId: Long): Flow<List<OrderMessageEntity>> =
        repository.observeOrderMessages(orderId)

    fun sendOrderMessage(orderId: Long, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.sendOrderMessage(orderId, text)
        }
    }

    fun sendOrderVoiceMessage(orderId: Long, audioPath: String, durationSec: Int) {
        viewModelScope.launch {
            repository.sendOrderVoiceMessage(orderId, audioPath, durationSec)
        }
    }

    fun cancelOrder(orderId: Long, trackingCode: String) {
        val phone = sessionState.value.currentPhone ?: return
        viewModelScope.launch {
            repository.cancelOrder(phone, orderId, trackingCode)
            _toastMessage.value = "سفارش $trackingCode لغو شد."
        }
    }

    fun markAllNotificationsRead() {
        val phone = sessionState.value.currentPhone ?: return
        viewModelScope.launch {
            repository.markAllNotificationsRead(phone)
        }
    }

    fun markNotificationRead(id: Long) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    private fun startResendTimer() {
        timerJob?.cancel()
        _authState.update { it.copy(resendSecondsLeft = 120) }
        timerJob = viewModelScope.launch {
            while (_authState.value.resendSecondsLeft > 0) {
                delay(1000L)
                _authState.update { it.copy(resendSecondsLeft = (it.resendSecondsLeft - 1).coerceAtLeast(0)) }
            }
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
