package com.devpro.sportzone.core.payment.zalopay.Api

import android.util.Log
import okhttp3.*
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object HttpProvider {
    fun sendPost(URL: String, formBody: RequestBody): JSONObject? {
        return try {
            val client = OkHttpClient.Builder()
                .callTimeout(10, TimeUnit.SECONDS)
                .build()

            val request = Request.Builder()
                .url(URL)
                .post(formBody)
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()
            
            Log.d("HttpProvider", "Response: $responseBody")

            if (response.isSuccessful && responseBody != null) {
                JSONObject(responseBody)
            } else {
                Log.e("HttpProvider", "Request failed: ${response.code}")
                null
            }
        } catch (e: Exception) {
            Log.e("HttpProvider", "Error: ${e.message}")
            null
        }
    }
}
