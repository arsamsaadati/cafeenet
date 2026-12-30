package com.example.data.repository

import android.content.Context
import com.example.core.PersianUtils
import com.example.data.local.CatalogCacheDao
import com.example.data.local.CatalogCacheEntity
import com.example.data.local.NotificationDao
import com.example.data.local.NotificationEntity
import com.example.data.local.OrderDao
import com.example.data.local.OrderEntity
import com.example.data.local.OrderMessageEntity
import com.example.data.local.SessionPreferences
import com.example.data.local.SessionState
import com.example.data.local.UserDao
import com.example.data.local.UserEntity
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

    suspend fun sendOtp(mobile: String): OtpSendResult = rayganSmsRepository.sendOtp(mobile)

    suspend fun verifyOtp(mobile: String, code: String): OtpVerifyResult =
        rayganSmsRepository.verifyOtp(mobile, code)

    suspend fun loginExistingUser(phone: String) {
        sessionPreferences.saveLoggedInUser(phone)
        ensureDemoOrdersForUser(phone)
    }

    suspend fun registerNewUser(user: UserEntity) {
        userDao.upsertUser(user)
        sessionPreferences.saveLoggedInUser(user.phone)
        notificationDao.insertNotification(
            NotificationEntity(
                userPhone = user.phone,
                title = "به کافی نت آرسام خوش آمدید!",
                body = "${user.firstName} عزیز، حساب کاربری شما فعال شد. الان می‌توانید با ۳ مرحله ساده سفارش ثبت کنید.",
                type = "system",
            )
        )
        ensureDemoOrdersForUser(user.phone)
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
                text = "مدارک شما دریافت شد و کارشناس در حال تطبیق اطلاعات است.",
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
                text = "سفارش نمونه (دمو) تکمیل و فایل سوابق آماده تحویل است.",
                timestampMs = now - 3 * 60 * minuteMs,
            )
        )
    }

    suspend fun updateUserProfile(user: UserEntity) {
        userDao.updateUser(user)
    }

    suspend fun enterGuestMode() = sessionPreferences.enterGuestMode()

    suspend fun logout() = sessionPreferences.clearSession()

    suspend fun setThemeMode(mode: ThemeMode) = sessionPreferences.setThemeMode(mode)

    suspend fun setNotificationsEnabled(enabled: Boolean) =
        sessionPreferences.setNotificationsEnabled(enabled)

    suspend fun createOrder(
        userPhone: String,
        service: DynamicService,
        fieldValues: Map<String, String>,
        notes: String,
        attachmentUri: String?,
        adminServerUrl: String,
    ): Long {
        val tracking = PersianUtils.generateTrackingCode()
        val now = System.currentTimeMillis()
        val estMinutes = if (service.estimatedMinutes > 0) service.estimatedMinutes
        else PersianUtils.parseEstimatedMinutes(service.turnaroundFa)
        val estCompletionMs = now + estMinutes * 60_000L

        val fieldsJsonObj = JSONObject()
        val summaryBuilder = StringBuilder()
        fieldValues.forEach { (k, v) ->
            val cleanVal = PersianUtils.sanitizeText(v, maxLen = 600)
            if (cleanVal.isNotBlank()) {
                fieldsJsonObj.put(k, cleanVal)
                val label = service.formFields.find { it.key == k }?.labelFa ?: k
                val displayVal = when {
                    cleanVal.startsWith("content://") || cleanVal.startsWith("file://") -> "تصویر پیوست شد"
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
                feeToman = service.feeToman,
                statusCode = OrderStatus.PENDING.code,
                notes = summaryBuilder.toString().trim(),
                submittedFieldsJson = fieldsJsonObj.toString(),
                attachmentUri = attachmentUri,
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
                text = "سفارش شما با کد پیگیری $tracking با موفقیت ثبت شد. زمان تحویل تقریبی: ${service.turnaroundFa}.",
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
        notificationDao.insertNotification(
            NotificationEntity(
                userPhone = userPhone,
                title = "سفارش جدید ثبت شد ($tracking)",
                body = "درخواست «${service.shortTitleFa}» در صف بررسی قرار گرفت.",
                type = "order",
            )
        )

        // Best-effort mirror to backend server
        val mirrorJson = JSONObject().apply {
            put("trackingCode", tracking)
            put("userPhone", userPhone)
            put("serviceId", service.id)
            put("serviceTitle", service.titleFa)
            put("feeToman", service.feeToman)
            put("status", OrderStatus.PENDING.code)
            put("estimatedMinutes", estMinutes)
            put("notes", summaryBuilder.toString().trim())
            put("submittedFields", fieldsJsonObj)
        }.toString()
        catalogServerClient.pushOrder(adminServerUrl, mirrorJson)

        return orderId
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

    suspend fun markAllNotificationsRead(phone: String) = notificationDao.markAllRead(phone)

    suspend fun markNotificationRead(id: Long) = notificationDao.markRead(id)
}
