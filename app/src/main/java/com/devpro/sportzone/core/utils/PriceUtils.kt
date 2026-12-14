package com.devpro.sportzone.core.utils

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.*

object PriceUtils {
    fun formatPrice(price: Double): String {
        val symbols = DecimalFormatSymbols(Locale.getDefault())
        symbols.groupingSeparator = '.'
        val decimalFormat = DecimalFormat("#,###", symbols)
        return "${decimalFormat.format(price)}đ"
    }
}
