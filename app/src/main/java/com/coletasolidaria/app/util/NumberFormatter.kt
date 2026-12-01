package com.coletasolidaria.app.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object NumberFormatter {

    private val brazilianLocale = Locale.Builder()
        .setLanguage("pt")
        .setRegion("BR")
        .build()

    private val decimalFormat = DecimalFormat("#,##0.#", DecimalFormatSymbols(brazilianLocale))
    private val integerFormat = DecimalFormat("#,##0", DecimalFormatSymbols(brazilianLocale))

    /** 6.5 -> "6,5 kg"; 38.0 -> "38 kg" */
    fun kg(value: Double): String = "${decimalFormat.format(value)} kg"

    /** 1250 -> "1.250" */
    fun integer(value: Int): String = integerFormat.format(value)

    /** 1250 -> "1.250 pts" */
    fun points(value: Int): String = "${integer(value)} pts"
}
