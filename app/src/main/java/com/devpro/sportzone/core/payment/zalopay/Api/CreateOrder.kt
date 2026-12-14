package com.devpro.sportzone.core.payment.zalopay.Api

import com.devpro.sportzone.core.payment.zalopay.Constant.AppInfo
import com.devpro.sportzone.core.payment.zalopay.Helper.Helpers
import okhttp3.FormBody
import okhttp3.RequestBody
import org.json.JSONObject
import java.util.*

class CreateOrder {
    private inner class CreateOrderData constructor(amount: String) {
        var appId: String
        var appUser: String
        var appTime: String
        var amount: String
        var appTransId: String
        var embedData: String
        var items: String
        var bankCode: String
        var description: String
        var mac: String

        init {
            val appTimeLong = Date().time
            appId = AppInfo.APP_ID.toString()
            appUser = "Android_Demo" // Đồng bộ với Demo ZaloPay
            appTime = appTimeLong.toString()
            this.amount = amount
            appTransId = Helpers.getAppTransId()
            embedData = "{}"
            items = "[]"
            bankCode = "zalopayapp"
            description = "SportZone Payment"

            // THỨ TỰ HMAC CỰC KỲ QUAN TRỌNG: appid|apptransid|appuser|amount|apptime|embeddata|item
            val inputHMac = "$appId|$appTransId|$appUser|$amount|$appTime|$embedData|$items"
            mac = Helpers.getMac(AppInfo.MAC_KEY, inputHMac)
        }
    }

    fun createOrder(amount: String): JSONObject? {
        return try {
            val input = CreateOrderData(amount)
            val formBody: RequestBody = FormBody.Builder()
                .add("appid", input.appId)
                .add("appuser", input.appUser)
                .add("apptime", input.appTime)
                .add("amount", input.amount)
                .add("apptransid", input.appTransId)
                .add("embeddata", input.embedData)
                .add("item", input.items)
                .add("bankcode", input.bankCode)
                .add("description", input.description)
                .add("mac", input.mac)
                .build()

            HttpProvider.sendPost(AppInfo.URL_CREATE_ORDER, formBody)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
