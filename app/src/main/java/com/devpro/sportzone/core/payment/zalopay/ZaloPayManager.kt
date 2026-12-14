package com.devpro.sportzone.core.payment.zalopay

import android.app.Activity
import android.util.Log
import com.devpro.sportzone.core.payment.zalopay.Api.CreateOrder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import vn.zalopay.sdk.ZaloPaySDK
import vn.zalopay.sdk.listeners.PayOrderListener
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ZaloPayManager @Inject constructor() {

    private val TAG = "ZaloPayManager"

    suspend fun createOrder(amount: Double): String? = withContext(Dispatchers.IO) {
        try {
            val orderApi = CreateOrder()
            val data = orderApi.createOrder(amount.toInt().toString())
            
            if (data == null) {
                Log.e(TAG, "Tạo đơn hàng thất bại: Server không phản hồi")
                return@withContext null
            }

            Log.d(TAG, "CreateOrder Response: $data")
            
            val returnCode = data.optString("returncode", "")
            if (returnCode == "1") {
                val token = data.optString("zptranstoken", "")
                Log.d(TAG, "Lấy token thành công: $token")
                token
            } else {
                val message = data.optString("returnmessage", "Lỗi không xác định")
                Log.e(TAG, "ZaloPay Error ($returnCode): $message")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception: ${e.message}")
            null
        }
    }

    fun pay(activity: Activity, token: String, listener: PayOrderListener) {
        try {
            ZaloPaySDK.getInstance().payOrder(activity, token, "demozpdk://app", listener)
        } catch (e: Exception) {
            Log.e(TAG, "ZaloPay Pay Exception: ${e.message}")
            listener.onPaymentError(null, token, "")
        }
    }
}
