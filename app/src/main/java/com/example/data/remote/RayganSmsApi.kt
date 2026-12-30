package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

private const val TAG = "RayganSmsApi"
private const val RAYGAN_BASE_URL = "https://raygansms.com/"
const val DEFAULT_TEST_OTP = "123456"
private const val USE_DEFAULT_OTP_MODE = true

interface RayganSmsService {
    @GET("AutoSendCode.ashx")
    suspend fun autoSendCode(
        @Query("UserName") userName: String,
        @Query("Password") password: String,
        @Query("Mobile") mobile: String,
        @Query("Footer") footer: String,
    ): ResponseBody

    @GET("CheckSendCode.ashx")
    suspend fun checkSendCode(
        @Query("UserName") userName: String,
        @Query("Password") password: String,
        @Query("Mobile") mobile: String,
        @Query("Code") code: String,
    ): ResponseBody
}

sealed interface OtpSendResult {
    data class Success(val trackingId: String, val isTestMode: Boolean = false) : OtpSendResult
    data class Error(val messageFa: String, val isMissingConfig: Boolean = false) : OtpSendResult
}

sealed interface OtpVerifyResult {
    data object Verified : OtpVerifyResult
    data class Invalid(val messageFa: String) : OtpVerifyResult
    data class Error(val messageFa: String) : OtpVerifyResult
}

class RayganSmsRepository {
    private val service: RayganSmsService by lazy {
        val logging = HttpLoggingInterceptor { msg ->
            // Redact credentials from logs
            val sanitized = msg
                .replace(Regex("UserName=[^&\\s]+"), "UserName=***")
                .replace(Regex("Password=[^&\\s]+"), "Password=***")
            Log.d(TAG, sanitized)
        }.apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC
            else HttpLoggingInterceptor.Level.NONE
        }

        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()

        Retrofit.Builder()
            .baseUrl(RAYGAN_BASE_URL)
            .client(client)
            .build()
            .create(RayganSmsService::class.java)
    }

    private fun readCredentials(): Triple<String, String, String>? {
        val user = BuildConfig.RAYGAN_SMS_USERNAME.trim()
        val pass = BuildConfig.RAYGAN_SMS_PASSWORD.trim()
        val footer = BuildConfig.RAYGAN_SMS_FOOTER.trim().ifBlank { "کافی نت آرسام" }
        val userInvalid = user.isBlank() || user.startsWith("YOUR_")
        val passInvalid = pass.isBlank() || pass.startsWith("YOUR_")
        return if (userInvalid || passInvalid) null else Triple(user, pass, footer)
    }

    fun isConfigured(): Boolean = readCredentials() != null

    suspend fun sendOtp(mobile: String): OtpSendResult = withContext(Dispatchers.IO) {
        if (USE_DEFAULT_OTP_MODE) {
            return@withContext OtpSendResult.Success(trackingId = "TEST-OTP", isTestMode = true)
        }

        val creds = readCredentials()
            ?: return@withContext OtpSendResult.Error(
                messageFa = "اطلاعات وب‌سرویس پیامک RayganSMS هنوز در تنظیمات Secrets وارد نشده است (RAYGAN_SMS_USERNAME و RAYGAN_SMS_PASSWORD).",
                isMissingConfig = true,
            )

        return@withContext try {
            val responseText = service.autoSendCode(
                userName = creds.first,
                password = creds.second,
                mobile = mobile,
                footer = creds.third,
            ).string().trim()

            val numericId = responseText.toLongOrNull()
            when {
                numericId != null && numericId > 2000L -> {
                    OtpSendResult.Success(trackingId = numericId.toString())
                }
                responseText == "8" -> OtpSendResult.Error(
                    "دسترسی وب‌سرویس URL در پنل RayganSMS فعال نیست (کد ۸)."
                )
                responseText == "2002" -> OtpSendResult.Error(
                    "نام کاربری یا رمز عبور وب‌سرویس RayganSMS مجاز نیست (کد ۲۰۰۲)."
                )
                responseText == "2003" -> OtpSendResult.Error(
                    "آی‌پی سرور در پنل RayganSMS مجاز نیست (کد ۲۰۰۳)."
                )
                responseText == "3003" -> OtpSendResult.Error(
                    "اعتبار پنل پیامک RayganSMS کافی نیست (کد ۳۰۰۳)."
                )
                responseText == "1004" -> OtpSendResult.Error(
                    "پارامترهای ارسالی نامعتبر است (کد ۱۰۰۴)."
                )
                responseText == "5001" -> OtpSendResult.Error(
                    "خطای داخلی سرور پیامک. لطفاً چند لحظه دیگر تلاش کنید (کد ۵۰۰۱)."
                )
                else -> {
                    Log.w(TAG, "Unexpected AutoSendCode response: $responseText")
                    OtpSendResult.Error(
                        "پاسخ نامعتبر از سرویس پیامک دریافت شد ($responseText). لطفاً دوباره تلاش کنید."
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "RayganSMS sendOtp failed", e)
            OtpSendResult.Error(
                "امکان اتصال به سرور پیامک raygansms.com برقرار نشد. اینترنت خود را بررسی کنید."
            )
        }
    }

    suspend fun verifyOtp(mobile: String, code: String): OtpVerifyResult = withContext(Dispatchers.IO) {
        if (USE_DEFAULT_OTP_MODE) {
            return@withContext if (code.trim() == DEFAULT_TEST_OTP) {
                OtpVerifyResult.Verified
            } else {
                OtpVerifyResult.Invalid("کد تأیید واردشده اشتباه است. کد پیش‌فرض موقت: ۱۲۳۴۵۶")
            }
        }

        val creds = readCredentials()
            ?: return@withContext OtpVerifyResult.Error(
                "اطلاعات وب‌سرویس پیامک RayganSMS در Secrets تنظیم نشده است."
            )

        return@withContext try {
            val responseText = service.checkSendCode(
                userName = creds.first,
                password = creds.second,
                mobile = mobile,
                code = code,
            ).string().trim().lowercase()

            when (responseText) {
                "true" -> OtpVerifyResult.Verified
                "false" -> OtpVerifyResult.Invalid("کد تأیید واردشده اشتباه یا منقضی شده است.")
                else -> {
                    Log.w(TAG, "Unexpected CheckSendCode response: $responseText")
                    OtpVerifyResult.Error("خطا در بررسی کد تأیید ($responseText). دوباره تلاش کنید.")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "RayganSMS verifyOtp failed", e)
            OtpVerifyResult.Error("خطا در ارتباط با سرور تأیید پیامک. لطفاً مجدداً تلاش کنید.")
        }
    }
}
