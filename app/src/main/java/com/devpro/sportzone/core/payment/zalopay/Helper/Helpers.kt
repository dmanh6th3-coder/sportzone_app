package com.devpro.sportzone.core.payment.zalopay.Helper

import android.annotation.SuppressLint
import com.devpro.sportzone.core.payment.zalopay.Helper.HMac.HMacUtil
import java.security.InvalidKeyException
import java.security.NoSuchAlgorithmException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Random

object Helpers {
    @SuppressLint("SimpleDateFormat")
    fun getAppTransId(): String {
        val formatDateTime = SimpleDateFormat("yyMMdd")
        val dateString = formatDateTime.format(Date())
        val random = Random()
        val randomNumber = random.nextInt(900000) + 100000
        return String.format("%s_%d", dateString, randomNumber)
    }

    @Throws(NoSuchAlgorithmException::class, InvalidKeyException::class)
    fun getMac(key: String, data: String): String {
        return HMacUtil.hMacHexStringEncode(HMacUtil.HMACSHA256, key, data)!!
    }
}
