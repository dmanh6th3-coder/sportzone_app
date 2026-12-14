package com.devpro.sportzone

import android.app.Application
import android.util.Log
import com.devpro.sportzone.core.payment.zalopay.Constant.AppInfo
import dagger.hilt.android.HiltAndroidApp
import vn.zalopay.sdk.ZaloPaySDK
import vn.zalopay.sdk.Environment
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@HiltAndroidApp
class SportZoneApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            ZaloPaySDK.init(AppInfo.APP_ID, Environment.SANDBOX)
            Log.d("SportZoneApp", "ZaloPay SDK initialized successfully")
        } catch (e: Exception) {
            Log.e("SportZoneApp", "Failed to initialize ZaloPay SDK: ${e.message}")
        }
    }
}
