package com.adt.adtclient.sell.data.remote

import com.adt.adtclient.sell.data.local.TokenManager
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject

/**
 * Interceptor that adds the authentication token to all requests
 * and detects 401 (invalid/expired token) responses
 */
class AuthInterceptor(
    private val tokenManager: TokenManager,
    private val onUnauthorized: () -> Unit
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // Add token to request if available
        val token = tokenManager.getToken()
        val requestBuilder: Request.Builder = originalRequest.newBuilder()

        if (token != null) {
            // Add token to request body for POST requests
            requestBuilder.header("Authorization", "Bearer $token")
        }

        val request = requestBuilder.build()
        val response = chain.proceed(request)

        // Check for 401 unauthorized in response body (JSON-RPC format)
        if (response.isSuccessful) {
            val responseBody = response.peekBody(Long.MAX_VALUE).string()
            if (isTokenInvalidResponse(responseBody)) {
                // Trigger logout on main thread
                onUnauthorized()
            }
        }

        return response
    }

    private fun isTokenInvalidResponse(responseBody: String): Boolean {
        return try {
            val json = JSONObject(responseBody)
            if (json.has("result")) {
                val result = json.getJSONObject("result")
                val success = result.optBoolean("success", true)
                val code = result.optInt("code", 0)
                val error = result.optString("error", "")

                // Check for 401 error code or "Invalid or expired token" error message
                !success && (code == 401 || error.contains("Invalid or expired token", ignoreCase = true))
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }
}
