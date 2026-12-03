package com.simats.enhancedcyclecareai.data.api

import com.google.gson.GsonBuilder
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Safe retry interceptor that automatically retries idempotent (GET/HEAD) requests
 * with exponential backoff on temporary network failures or transient 503/504 errors.
 *
 * STRICT SAFETY RULE:
 * State-changing or mutating HTTP requests (POST, PUT, DELETE, PATCH) are NEVER retried
 * automatically to guarantee that duplicate user registrations, repeated login submissions,
 * or duplicate meal/symptom logs are completely prevented.
 */
class SafeRetryInterceptor(
    private val maxRetries: Int = 2,
    private val initialDelayMs: Long = 1000L
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val isIdempotent = request.method.equals("GET", ignoreCase = true) ||
                request.method.equals("HEAD", ignoreCase = true)

        var attempt = 0

        while (true) {
            try {
                val response = chain.proceed(request)

                // Only retry on transient server errors (503 Service Unavailable, 504 Gateway Timeout)
                // for idempotent requests, giving the backend a chance to recover.
                if (!response.isSuccessful && (response.code == 503 || response.code == 504) && isIdempotent && attempt < maxRetries) {
                    response.close()
                    attempt++
                    val backoff = initialDelayMs * (1L shl (attempt - 1))
                    try {
                        Thread.sleep(backoff)
                    } catch (_: InterruptedException) {
                        Thread.currentThread().interrupt()
                    }
                    continue
                }
                return response
            } catch (e: IOException) {
                // If it's a network failure and the request is idempotent, retry with exponential backoff
                if (isIdempotent && attempt < maxRetries) {
                    attempt++
                    val backoff = initialDelayMs * (1L shl (attempt - 1))
                    try {
                        Thread.sleep(backoff)
                    } catch (_: InterruptedException) {
                        Thread.currentThread().interrupt()
                        throw e
                    }
                } else {
                    // Never retry POST (signup, login, etc.) — surface IOException immediately
                    throw e
                }
            }
        }
    }
}

/**
 * Singleton Retrofit client for the Enhanced CycleCare AI backend.
 *
 * Logging policy:
 *  - Only HEADERS are logged in debug builds (HTTP method, URL, status code, content-type).
 *  - BODY logging is intentionally disabled to prevent passwords, reset tokens,
 *    profile images, or menstrual-health data from appearing in logcat.
 */
object ApiClient {

    private val loggingInterceptor: HttpLoggingInterceptor by lazy {
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.HEADERS
            redactHeader("Authorization")
            redactHeader("Cookie")
        }
    }

    private val retryInterceptor: SafeRetryInterceptor by lazy {
        SafeRetryInterceptor(maxRetries = 2, initialDelayMs = 1000L)
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(ApiConfig.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(ApiConfig.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(ApiConfig.WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .callTimeout(ApiConfig.CALL_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .addInterceptor(retryInterceptor)
            .addInterceptor(loggingInterceptor)
            .retryOnConnectionFailure(true)
            .build()
    }

    val retrofit: Retrofit by lazy {
        val gson = GsonBuilder()
            .setLenient()
            .create()

        Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(CleanJsonConverterFactory.create(gson))
            .build()
    }

    /** Returns a lazily-created implementation of the given Retrofit service interface. */
    inline fun <reified T> createService(): T = retrofit.create(T::class.java)
}
