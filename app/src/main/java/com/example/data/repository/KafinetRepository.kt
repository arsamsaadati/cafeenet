package com.example.data.repository

import android.content.Context
import com.example.core.PersianUtils
import com.example.core.PromoCodes
import com.example.core.ReminderNotificationHelper
import com.example.data.local.CatalogCacheDao
import com.example.data.local.CatalogCacheEntity
import com.example.data.local.DocumentVaultDao
import com.example.data.local.DocumentVaultEntity
import com.example.data.local.FamilyMemberDao
import com.example.data.local.FamilyMemberEntity
import com.example.data.local.NotificationDao
import com.example.data.local.NotificationEntity
import com.example.data.local.OrderDao
import com.example.data.local.OrderEntity
import com.example.data.local.OrderMessageEntity
import com.example.data.local.ReminderDao
import com.example.data.local.ReminderEntity
import com.example.data.local.SavedRecordDao
import com.example.data.local.SavedRecordEntity
import com.example.data.local.SessionPreferences
import com.example.data.local.SessionState
import com.example.data.local.UserDao
import com.example.data.local.UserEntity
import com.example.data.local.WalletDao
import com.example.data.local.WalletTransactionEntity
import com.example.data.model.CatalogJsonParser
import com.example.data.model.CatalogPayload
import com.example.data.model.DynamicService
import com.example.data.model.OrderStatus
import com.example.data.model.ThemeMode
import com.example.data.remote.CatalogServerClient
import com.example.data.remote.CatalogSyncResult
import com.example.data.remote.OtpSendResult
import com.example.data.remote.OtpVerifyResult
import com.example.data.remote.RayganSmsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONObject

class KafinetRepository(
    private val context: Context,
    private val userDao: UserDao,
    private val orderDao: OrderDao,
    private val notificationDao: NotificationDao,
    private val catalogCacheDao: CatalogCacheDao,
    private val documentVaultDao: DocumentVaultDao,
    private val walletDao: WalletDao,
    private val reminderDao: ReminderDao,
    private val familyMemberDao: FamilyMemberDao,
    private val savedRecordDao: SavedRecordDao,
    private val sessionPreferences: SessionPreferences,
    private val rayganSmsRepository: RayganSmsRepository,
    private val catalogServerClient: CatalogServerClient,
) {
    val sessionFlow: Flow<SessionState> = sessionPreferences.sessionFlow

    val catalogFlow: Flow<CatalogPayload> = catalogCacheDao.observeCatalog().map { cache ->
        val json = cache?.jsonPayload
        if (!json.isNullOrBlank()) {
            runCatching { CatalogJsonParser.parse(json) }.getOrElse { loadAssetCatalog() }
        } else {
            loadAssetCatalog()
        }
    }

    private fun readAssetCatalogJson(): String =
        context.assets.open("catalog.json").bufferedReader().use { it.readText() }

    private fun loadAssetCatalog(): CatalogPayload =
        runCatching { CatalogJsonParser.parse(readAssetCatalogJson()) }.getOrDefault(CatalogPayload())

    suspend fun ensureSeedCatalog() = withContext(Dispatchers.IO) {
        val current = catalogCacheDao.getCatalog()
        val assetJson = readAssetCatalogJson()
        val assetVersion = runCatching { JSONObject(assetJson).optInt("version", 1) }.getOrDefault(1)
        if (current == null || (current.source == "asset" && current.version < assetVersion)) {
            catalogCacheDao.saveCatalog(
                CatalogCacheEntity(
                    id = 1,
                    jsonPayload = assetJson,
                    version = assetVersion,
                    source = "asset",
                )
            )
        }
    }

    /**
     * Silent background auto-sync so admin updates (new custom fields, docs, prices, icons)
     * propagate straight into live user forms with zero manual refresh or app restart.
     */
    suspend fun autoSyncCatalogSilently(baseUrl: String): Boolean = withContext(Dispatchers.IO) {
        val currentVersion = catalogCacheDao.getCatalog()?.version ?: 0
        when (val result = catalogServerClient.fetchCatalog(baseUrl, knownVersion = currentVersion)) {
            is CatalogSyncResult.Success -> {
                catalogCacheDao.saveCatalog(
                    CatalogCacheEntity(
                        id = 1,
                        jsonPayload = result.json,
                        version = result.version,
                        source = "server",
                        updatedAtMs = System.currentTimeMillis(),
                    )
                )
                sessionPreferences.setLastCatalogSyncMs(System.currentTimeMillis())
                true
            }
            CatalogSyncResult.Unchanged, is CatalogSyncResult.Error -> false
        }
    }

    suspend fun setGuestGender(gender: String) = sessionPreferences.setGuestGender(gender)

    suspend fun findUserByPhone(phone: String): UserEntity? = userDao.getUserByPhone(phone)

    fun observeUser(phone: String): Flow<UserEntity?> = userDao.observeUser(phone)

    fun observeOrders(phone: String): Flow<List<OrderEntity>> = orderDao.observeOrdersForUser(phone)

    fun observeOrder(orderId: Long): Flow<OrderEntity?> = orderDao.observeOrder(orderId)

    fun observeOrderMessages(orderId: Long): Flow<List<OrderMessageEntity>> =
        orderDao.observeMessages(orderId)

    fun observeNotifications(phone: String): Flow<List<NotificationEntity>> =
        notificationDao.observeNotifications(phone)

    fun observeUnreadCount(phone: String): Flow<Int> =
        notificationDao.observeUnreadCount(phone)

    fun observeVaultDocuments(phone: String): Flow<List<DocumentVaultEntity>> =
        documentVaultDao.observeDocuments(phone)

    fun observeWalletTransactions(phone: String): Flow<List<WalletTransactionEntity>> =
        walletDao.observeTransactions(phone)

    fun observeReminders(phone: String): Flow<List<ReminderEntity>> =
        reminderDao.observeReminders(phone)

    fun observeFamilyMembers(phone: String): Flow<List<FamilyMemberEntity>> =
        familyMemberDao.observeMembers(phone)

    fun observeSavedRecords(phone: String): Flow<List<SavedRecordEntity>> =
        savedRecordDao.observeRecords(phone)

    suspend fun sendOtp(mobile: String): OtpSendResult = rayganSmsRepository.sendOtp(mobile)

    suspend fun verifyOtp(mobile: String, code: String): OtpVerifyResult =
        rayganSmsRepository.verifyOtp(mobile, code)

    suspend fun loginExistingUser(phone: String) {
        sessionPreferences.saveLoggedInUser(phone)
        val existing = userDao.getUserByPhone(phone)
        if (existing != null && existing.referralCode.isBlank()) {
            userDao.updateReferralCode(phone, PromoCodes.generateReferralCode(phone))
        }
        ensureDemoOrdersForUser(phone)
        ensureDemoRemindersForUser(phone)
    }

    suspend fun registerNewUser(user: UserEntity) {
        val withCode = user.copy(
            referralCode = user.referralCode.ifBlank { PromoCodes.generateReferralCode(user.phone) },
            walletBalanceToman = if (user.walletBalanceToman == 0L) 50_000L else user.walletBalanceToman,
        )
        userDao.upsertUser(withCode)
        walletDao.insertTransaction(
            WalletTransactionEntity(
                userPhone = user.phone,
                amountToman = 50_000L,
                type = "referral",
                title = "اعتبار هدیه خوش‌آمدگویی عضویت",
            )
        )
        sessionPreferences.saveLoggedInUser(user.phone)
        notificationDao.insertNotification(
            NotificationEntity(
                userPhone = user.phone,
                title = "به کافی نت آرسام خوش آمدید!",
                body = "${user.firstName} عزیز، حساب شما فعال شد و ۵۰٬۰۰۰ تومان اعتبار هدیه در کیف پولتان شارژ گردید.",
                type = "wallet",
            )
        )
        ensureDemoOrdersForUser(user.phone)
        ensureDemoRemindersForUser(user.phone)
    }

    /**
     * Seeds realistic demo orders once for newly logged-in accounts so the user can immediately
     * preview the live animated countdown timeline across all stages.
     */
    suspend fun ensureDemoOrdersForUser(phone: String) = withContext(Dispatchers.IO) {
        if (phone.isBlank()) return@withContext
        if (orderDao.countOrdersForUser(phone) > 0) return@withContext
        val now = System.currentTimeMillis()
        val minuteMs = 60_000L

        val demo1 = orderDao.insertOrder(
            OrderEntity(
                trackingCode = "ARS-482910",
                userPhone = phone,
                serviceId = "car_violation",
                serviceTitle = "استعلام خلافی و ریز جرایم خودرو",
                categoryId = "vehicle",
                feeToman = 35_000L,
                statusCode = OrderStatus.IN_PROGRESS.code,
                notes = "• شماره پلاک: ۶۲ ب ۴۳۸ ایران ۱۱\n• کد ملی مالک: ثبت‌شده در پروفایل",
                estimatedMinutes = 30,
                estimatedCompletionAtMs = now + 18 * minuteMs,
                isDemo = true,
                createdAtMs = now - 12 * minuteMs,
                updatedAtMs = now - 2 * minuteMs,
            )
        )
        orderDao.insertMessage(
            OrderMessageEntity(
                orderId = demo1,
                isFromUser = false,
                text = "سفارش نمونه (دمو) در حال استعلام نهایی است. فایل ریز جرایم تا چند دقیقه دیگر ارسال می‌شود.",
                timestampMs = now - 4 * minuteMs,
            )
        )

        val demo2 = orderDao.insertOrder(
            OrderEntity(
                trackingCode = "ARS-471523",
                userPhone = phone,
                serviceId = "sana_registration",
                serviceTitle = "ثبت‌نام سامانه ثنا (راهنمایی و نوبت)",
                categoryId = "judicial",
                feeToman = 65_000L,
                statusCode = OrderStatus.REVIEWING.code,
                notes = "• وضعیت مدارک: تصویر کارت ملی بارگذاری شده است.",
                missingDocRequest = "تصویر روی کارت ملی کمی تار افتاده است؛ لطفاً با نور بهتر عکس واضح‌تری جایگزین کنید تا کار متوقف نشود.",
                paymentMode = "split_50",
                paidAmountToman = 32_500L,
                remainingAmountToman = 32_500L,
                estimatedMinutes = 60,
                estimatedCompletionAtMs = now + 46 * minuteMs,
                isDemo = true,
                createdAtMs = now - 14 * minuteMs,
                updatedAtMs = now - 5 * minuteMs,
            )
        )
        orderDao.insertMessage(
            OrderMessageEntity(
                orderId = demo2,
                isFromUser = false,
                text = "مدارک شما دریافت شد؛ لطفاً از کارت «تکمیل مدرک ناقص» بالای صفحه عکس واضح‌تر کارت ملی را بفرستید.",
                timestampMs = now - 5 * minuteMs,
            )
        )

        val demo3 = orderDao.insertOrder(
            OrderEntity(
                trackingCode = "ARS-469084",
                userPhone = phone,
                serviceId = "resume_design",
                serviceTitle = "طراحی رزومه کاری حرفه‌ای (PDF)",
                categoryId = "graphic",
                feeToman = 140_000L,
                statusCode = OrderStatus.PENDING.code,
                notes = "• زبان رزومه: فارسی و انگلیسی\n• قالب پیشنهادی: مدرن آبی",
                paymentMode = "pay_later",
                paidAmountToman = 0L,
                remainingAmountToman = 140_000L,
                estimatedMinutes = 180,
                estimatedCompletionAtMs = now + 165 * minuteMs,
                isDemo = true,
                createdAtMs = now - 15 * minuteMs,
                updatedAtMs = now - 15 * minuteMs,
            )
        )
        orderDao.insertMessage(
            OrderMessageEntity(
                orderId = demo3,
                isFromUser = false,
                text = "سفارش شما ثبت شد و به‌زودی به طراح ارجاع داده می‌شود.",
                timestampMs = now - 15 * minuteMs,
            )
        )

        val demo4 = orderDao.insertOrder(
            OrderEntity(
                trackingCode = "ARS-452107",
                userPhone = phone,
                serviceId = "insurance_history",
                serviceTitle = "استعلام سوابق بیمه تأمین اجتماعی",
                categoryId = "insurance",
                feeToman = 40_000L,
                statusCode = OrderStatus.COMPLETED.code,
                notes = "• نسخه PDF سوابق با موفقیت آماده شد.",
                paymentMode = "wallet_full",
                paidAmountToman = 40_000L,
                remainingAmountToman = 0L,
                deliverableTitle = "گزارش کامل سوابق بیمه تأمین اجتماعی (PDF)",
                deliverableSummary = "استعلام رسمی با موفقیت انجام شد. می‌توانید فایل نهایی و رسید سفارش را ذخیره یا با دیگران به اشتراک بگذارید.",
                deliverableReady = true,
                estimatedMinutes = 25,
                estimatedCompletionAtMs = now - 3 * 60 * minuteMs,
                isDemo = true,
                createdAtMs = now - 4 * 60 * minuteMs,
                updatedAtMs = now - 3 * 60 * minuteMs,
            )
        )
        orderDao.insertMessage(
            OrderMessageEntity(
                orderId = demo4,
                isFromUser = false,
                text = "سفارش نمونه (دمو) تکمیل و فایل سوابق آماده دریافت است.",
                timestampMs = now - 3 * 60 * minuteMs,
            )
        )
    }

    suspend fun ensureDemoRemindersForUser(phone: String) = withContext(Dispatchers.IO) {
        if (phone.isBlank() || reminderDao.countRemindersForUser(phone) > 0) return@withContext
        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L
        reminderDao.insertReminder(
            ReminderEntity(
                userPhone = phone,
                title = "تمدید بیمه شخص ثالث خودرو",
                categoryKey = "insurance",
                dueDateFa = "۱۲ روز دیگر",
                dueEpochMs = now + 12 * dayMs,
                note = "برای جلوگیری از جریمه دیرکرد، مدارک را در کیف مدارک آماده کنید.",
            )
        )
        reminderDao.insertReminder(
            ReminderEntity(
                userPhone = phone,
                title = "بررسی مهلت معاینه فنی خودرو",
                categoryKey = "car",
                dueDateFa = "۲۸ روز دیگر",
                dueEpochMs = now + 28 * dayMs,
                note = "امکان نوبت‌دهی غیرحضوری از بخش خودرو در اپلیکیشن وجود دارد.",
            )
        )
    }

    // --- Document Vault ---
    suspend fun saveVaultDocument(
        userPhone: String,
        docType: String,
        titleFa: String,
        imageUri: String,
        ownerName: String = "خودم",
        note: String = "",
    ): Long = documentVaultDao.insertDocument(
        DocumentVaultEntity(
            userPhone = userPhone,
            docType = docType,
            titleFa = PersianUtils.sanitizeText(titleFa, 80),
            ownerName = PersianUtils.sanitizeText(ownerName.ifBlank { "خودم" }, 40),
            imageUri = imageUri,
            note = PersianUtils.sanitizeText(note, 200),
        )
    )

    suspend fun deleteVaultDocument(id: Long) = documentVaultDao.deleteDocument(id)

    // --- Family Members ---
    suspend fun saveFamilyMember(member: FamilyMemberEntity): Long =
        familyMemberDao.upsertMember(member)

    suspend fun deleteFamilyMember(id: Long) = familyMemberDao.deleteMember(id)

    // --- Saved Archive Records (Sheba, Postal, Plates, Tracking Codes) ---
    suspend fun saveRecord(record: SavedRecordEntity): Long =
        savedRecordDao.upsertRecord(record)

    suspend fun deleteRecord(id: Long) = savedRecordDao.deleteRecord(id)

    // --- Wallet & Referral ---
    suspend fun topUpWallet(phone: String, amountToman: Long): Boolean = withContext(Dispatchers.IO) {
        if (amountToman <= 0L) return@withContext false
        val user = userDao.getUserByPhone(phone) ?: return@withContext false
        val newBalance = (user.walletBalanceToman + amountToman).coerceAtLeast(0L)
        userDao.updateWalletBalance(phone, newBalance)
        walletDao.insertTransaction(
            WalletTransactionEntity(
                userPhone = phone,
                amountToman = amountToman,
                type = "topup",
                title = "افزایش موجودی کیف پول",
            )
        )
        notificationDao.insertNotification(
            NotificationEntity(
                userPhone = phone,
                title = "شارژ کیف پول انجام شد",
                body = "مبلغ ${PersianUtils.formatToman(amountToman)} به موجودی کیف پول شما اضافه شد.",
                type = "wallet",
            )
        )
        true
    }

    suspend fun applyReferralCode(phone: String, rawCode: String): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val code = rawCode.trim().uppercase()
        val user = userDao.getUserByPhone(phone) ?: return@withContext false to "کاربر یافت نشد."
        if (!user.referredByCode.isNullOrBlank()) {
            return@withContext false to "کد معرف قبلاً روی حساب شما ثبت شده است."
        }
        if (code.length < 5 || !code.startsWith("ARS")) {
            return@withContext false to "کد معرف معتبر نیست (مثال: ARS4821)."
        }
        if (code == user.referralCode.uppercase()) {
            return@withContext false to "نمی‌توانید کد معرف خودتان را ثبت کنید."
        }
        val bonus = PromoCodes.REFERRAL_BONUS_TOMAN
        userDao.updateReferredByCode(phone, code)
        userDao.updateWalletBalance(phone, user.walletBalanceToman + bonus)
        walletDao.insertTransaction(
            WalletTransactionEntity(
                userPhone = phone,
                amountToman = bonus,
                type = "referral",
                title = "هدیه ثبت کد معرف ($code)",
            )
        )
        true to "کد معرف با موفقیت ثبت شد و ${PersianUtils.formatToman(bonus)} هدیه به کیف پولتان اضافه گردید."
    }

    suspend fun settleRemainingOrderPayment(phone: String, orderId: Long): Pair<Boolean, String> =
        withContext(Dispatchers.IO) {
            val order = orderDao.getOrderById(orderId) ?: return@withContext false to "سفارش یافت نشد."
            val user = userDao.getUserByPhone(phone) ?: return@withContext false to "کاربر یافت نشد."
            val remaining = order.remainingAmountToman
            if (remaining <= 0L) return@withContext true to "این سفارش تسویه کامل است."
            if (user.walletBalanceToman < remaining) {
                return@withContext false to "موجودی کیف پول کافی نیست. ابتدا کیف پول را شارژ کنید."
            }
            userDao.updateWalletBalance(phone, user.walletBalanceToman - remaining)
            orderDao.updateOrderPayment(orderId, order.paidAmountToman + remaining, 0L)
            walletDao.insertTransaction(
                WalletTransactionEntity(
                    userPhone = phone,
                    amountToman = -remaining,
                    type = "payment",
                    title = "تسویه مانده سفارش ${order.trackingCode}",
                    trackingCode = order.trackingCode,
                )
            )
            orderDao.insertMessage(
                OrderMessageEntity(
                    orderId = orderId,
                    isFromUser = false,
                    text = "مانده مبلغ (${PersianUtils.formatToman(remaining)}) از کیف پول با موفقیت تسویه شد.",
                )
            )
            true to "تسویه سفارش با موفقیت انجام شد."
        }

    // --- Reminders with Real Local Notification Scheduling ---
    suspend fun addReminder(
        userPhone: String,
        title: String,
        categoryKey: String,
        dueDateFa: String,
        daysFromNow: Int,
        note: String,
    ): Long {
        val cleanTitle = PersianUtils.sanitizeText(title, 100)
        val cleanNote = PersianUtils.sanitizeText(note, 250)
        val dueEpoch = System.currentTimeMillis() + daysFromNow.coerceAtLeast(1) * 86_400_000L
        val id = reminderDao.insertReminder(
            ReminderEntity(
                userPhone = userPhone,
                title = cleanTitle,
                categoryKey = categoryKey,
                dueDateFa = dueDateFa.ifBlank { "${PersianUtils.toPersianDigits(daysFromNow.toString())} روز دیگر" },
                dueEpochMs = dueEpoch,
                note = cleanNote,
            )
        )
        ReminderNotificationHelper.scheduleReminderAlarm(
            context = context,
            reminderId = id,
            title = "یادآور: $cleanTitle",
            body = cleanNote.ifBlank { "موعد انجام کار ثبت‌شده در کافی نت آرسام فرا رسیده است." },
            triggerAtMs = dueEpoch,
        )
        return id
    }

    suspend fun toggleReminderDone(id: Long, isDone: Boolean) {
        reminderDao.setReminderDone(id, isDone)
        if (isDone) ReminderNotificationHelper.cancelReminderAlarm(context, id)
    }

    suspend fun deleteReminder(id: Long) {
        ReminderNotificationHelper.cancelReminderAlarm(context, id)
        reminderDao.deleteReminder(id)
    }

    suspend fun updateUserProfile(user: UserEntity) {
        userDao.updateUser(user)
    }

    suspend fun enterGuestMode() = sessionPreferences.enterGuestMode()

    suspend fun logout() = sessionPreferences.clearSession()

    suspend fun setThemeMode(mode: ThemeMode) = sessionPreferences.setThemeMode(mode)

    suspend fun setNotificationsEnabled(enabled: Boolean) =
        sessionPreferences.setNotificationsEnabled(enabled)

    suspend fun setVaultLockEnabled(enabled: Boolean) =
        sessionPreferences.setVaultLockEnabled(enabled)

    suspend fun setEasyModeEnabled(enabled: Boolean) =
        sessionPreferences.setEasyModeEnabled(enabled)

    suspend fun createOrder(
        userPhone: String,
        service: DynamicService,
        fieldValues: Map<String, String>,
        notes: String,
        attachmentUri: String?,
        adminServerUrl: String,
        promoCode: String? = null,
        discountToman: Long = 0L,
        paymentMode: String = "pay_later", // wallet_full, split_50, pay_later
        voiceNotePath: String? = null,
        voiceDurationSec: Int = 0,
        isExpress: Boolean = false,
        expressFeeToman: Long = 0L,
        deliverySlotFa: String = "عادی (اولین فرصت)",
        forFamilyMemberName: String = "",
    ): Long {
        val tracking = PersianUtils.generateTrackingCode()
        val now = System.currentTimeMillis()
        val baseMinutes = if (service.estimatedMinutes > 0) service.estimatedMinutes
        else PersianUtils.parseEstimatedMinutes(service.turnaroundFa)
        val estMinutes = if (isExpress) (baseMinutes / 2).coerceAtLeast(10) else baseMinutes
        val estCompletionMs = now + estMinutes * 60_000L

        val safeExpressFee = if (isExpress) expressFeeToman.coerceAtLeast(0L) else 0L
        val grossFee = service.feeToman + safeExpressFee
        val safeDiscount = discountToman.coerceIn(0L, grossFee)
        val payableTotal = (grossFee - safeDiscount).coerceAtLeast(0L)
        val requestedPayNow = when (paymentMode) {
            "wallet_full" -> payableTotal
            "split_50" -> payableTotal / 2L
            else -> 0L
        }
        val user = userDao.getUserByPhone(userPhone)
        val actualPaidNow = if (requestedPayNow > 0L && user != null && user.walletBalanceToman >= requestedPayNow) {
            userDao.updateWalletBalance(userPhone, user.walletBalanceToman - requestedPayNow)
            walletDao.insertTransaction(
                WalletTransactionEntity(
                    userPhone = userPhone,
                    amountToman = -requestedPayNow,
                    type = "payment",
                    title = if (paymentMode == "split_50") "پیش‌پرداخت سفارش $tracking" else "پرداخت سفارش $tracking",
                    trackingCode = tracking,
                )
            )
            requestedPayNow
        } else {
            0L
        }
        val remaining = (payableTotal - actualPaidNow).coerceAtLeast(0L)

        val fieldsJsonObj = JSONObject()
        val serverSafeFieldsObj = JSONObject() // NEVER upload local ID image paths/files to server!
        val summaryBuilder = StringBuilder()
        if (forFamilyMemberName.isNotBlank()) {
            summaryBuilder.append("• ثبت شده برای: $forFamilyMemberName\n")
        }
        if (isExpress) {
            summaryBuilder.append("• نوع انجام: فوری / خارج از نوبت ($deliverySlotFa)\n")
        }
        fieldValues.forEach { (k, v) ->
            val cleanVal = PersianUtils.sanitizeText(v, maxLen = 600)
            if (cleanVal.isNotBlank()) {
                fieldsJsonObj.put(k, cleanVal)
                val isLocalMedia = cleanVal.startsWith("content://") || cleanVal.startsWith("file://")
                if (!isLocalMedia) {
                    serverSafeFieldsObj.put(k, cleanVal)
                } else {
                    serverSafeFieldsObj.put(k, "[روی گوشی کاربر نگهداری می‌شود]")
                }
                val label = service.formFields.find { it.key == k }?.labelFa ?: k
                val displayVal = when {
                    isLocalMedia -> "تصویر روی گوشی ذخیره شد (محلی و امن)"
                    cleanVal == "true" -> "تأیید شد"
                    else -> cleanVal
                }
                summaryBuilder.append("• $label: $displayVal\n")
            }
        }
        val cleanNotes = PersianUtils.sanitizeText(notes.trim(), maxLen = 800)
        if (cleanNotes.isNotBlank()) {
            summaryBuilder.append("• توضیحات تکمیلی: $cleanNotes")
        }

        val orderId = orderDao.insertOrder(
            OrderEntity(
                trackingCode = tracking,
                userPhone = userPhone,
                serviceId = service.id,
                serviceTitle = service.titleFa,
                categoryId = service.categoryId,
                feeToman = grossFee,
                discountToman = safeDiscount,
                promoCode = promoCode?.takeIf { it.isNotBlank() },
                paymentMode = if (actualPaidNow > 0L) paymentMode else "pay_later",
                paidAmountToman = actualPaidNow,
                remainingAmountToman = remaining,
                statusCode = OrderStatus.PENDING.code,
                notes = summaryBuilder.toString().trim(),
                submittedFieldsJson = fieldsJsonObj.toString(),
                attachmentUri = attachmentUri,
                voiceNotePath = voiceNotePath,
                isExpress = isExpress,
                expressFeeToman = safeExpressFee,
                deliverySlotFa = deliverySlotFa,
                forFamilyMemberName = forFamilyMemberName,
                estimatedMinutes = estMinutes,
                estimatedCompletionAtMs = estCompletionMs,
                isDemo = false,
                createdAtMs = now,
                updatedAtMs = now,
            )
        )
        orderDao.insertMessage(
            OrderMessageEntity(
                orderId = orderId,
                isFromUser = false,
                text = "سفارش شما با کد پیگیری $tracking با موفقیت ثبت شد. ${if (isExpress) "اولویت: فوری ($deliverySlotFa)." else "زمان تقریبی: ${service.turnaroundFa}."}",
                timestampMs = now,
            )
        )
        if (summaryBuilder.isNotBlank()) {
            orderDao.insertMessage(
                OrderMessageEntity(
                    orderId = orderId,
                    isFromUser = true,
                    text = summaryBuilder.toString().trim(),
                    timestampMs = now,
                )
            )
        }
        if (!voiceNotePath.isNullOrBlank()) {
            orderDao.insertMessage(
                OrderMessageEntity(
                    orderId = orderId,
                    isFromUser = true,
                    text = "پیام صوتی توضیحات سفارش",
                    audioPath = voiceNotePath,
                    audioDurationSec = voiceDurationSec,
                    timestampMs = now + 50,
                )
            )
        }
        notificationDao.insertNotification(
            NotificationEntity(
                userPhone = userPhone,
                title = "سفارش جدید ثبت شد ($tracking)",
                body = "درخواست «${service.shortTitleFa}» در صف بررسی قرار گرفت.",
                type = "order",
            )
        )

        // Best-effort metadata mirror to backend server (personal ID images remain strictly on-device!)
        val mirrorJson = JSONObject().apply {
            put("trackingCode", tracking)
            put("userPhone", userPhone)
            put("serviceId", service.id)
            put("serviceTitle", service.titleFa)
            put("feeToman", payableTotal)
            put("status", OrderStatus.PENDING.code)
            put("isExpress", isExpress)
            put("deliverySlot", deliverySlotFa)
            put("estimatedMinutes", estMinutes)
            put("notes", summaryBuilder.toString().trim())
            put("submittedFields", serverSafeFieldsObj)
        }.toString()
        catalogServerClient.pushOrder(adminServerUrl, mirrorJson)

        return orderId
    }

    suspend fun resolveMissingDoc(userPhone: String, orderId: Long, newUri: String) {
        orderDao.resolveMissingDoc(orderId, newUri, OrderStatus.REVIEWING.code)
        orderDao.insertMessage(
            OrderMessageEntity(
                orderId = orderId,
                isFromUser = true,
                text = "تصویر جدید برای تکمیل مدرک ناقص ارسال شد.",
                attachmentUri = newUri,
            )
        )
        orderDao.insertMessage(
            OrderMessageEntity(
                orderId = orderId,
                isFromUser = false,
                text = "مدرک جدید دریافت شد و سفارش دوباره در حال بررسی است. سپاس از سرعت عمل شما!",
            )
        )
        notificationDao.insertNotification(
            NotificationEntity(
                userPhone = userPhone,
                title = "مدرک ناقص تکمیل شد",
                body = "سفارش شما به مرحله بررسی بازگردانده شد.",
                type = "order",
            )
        )
    }

    suspend fun submitOrderRating(orderId: Long, stars: Int, comment: String) {
        orderDao.submitOrderRating(
            orderId = orderId,
            stars = stars.coerceIn(1, 5),
            comment = PersianUtils.sanitizeText(comment.trim(), 300),
        )
    }

    suspend fun cancelOrder(userPhone: String, orderId: Long, trackingCode: String) {
        orderDao.updateOrderStatus(orderId, OrderStatus.CANCELLED.code)
        orderDao.insertMessage(
            OrderMessageEntity(
                orderId = orderId,
                isFromUser = false,
                text = "این سفارش بنا به درخواست شما لغو شد.",
            )
        )
        notificationDao.insertNotification(
            NotificationEntity(
                userPhone = userPhone,
                title = "لغو سفارش $trackingCode",
                body = "سفارش شما با موفقیت لغو شد.",
                type = "order",
            )
        )
    }

    suspend fun sendOrderMessage(orderId: Long, text: String) {
        val clean = PersianUtils.sanitizeText(text.trim(), maxLen = 800)
        if (clean.isBlank()) return
        orderDao.insertMessage(
            OrderMessageEntity(
                orderId = orderId,
                isFromUser = true,
                text = clean,
            )
        )
    }

    suspend fun sendOrderVoiceMessage(orderId: Long, audioPath: String, durationSec: Int) {
        orderDao.insertMessage(
            OrderMessageEntity(
                orderId = orderId,
                isFromUser = true,
                text = "پیام صوتی",
                audioPath = audioPath,
                audioDurationSec = durationSec.coerceAtLeast(1),
            )
        )
    }

    suspend fun markAllNotificationsRead(phone: String) = notificationDao.markAllRead(phone)

    suspend fun markNotificationRead(id: Long) = notificationDao.markRead(id)
}
