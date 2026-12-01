package com.coletasolidaria.app.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import java.time.LocalDate
import java.time.temporal.ChronoUnit

sealed interface DayMonthResult {
    data class Valid(val date: LocalDate) : DayMonthResult
    data class Invalid(val errorMessage: String) : DayMonthResult
}

/**
 * Converte o texto "ddmm" digitado no campo de data da coleta em uma data.
 * Se o dia/mês já passou neste ano, considera o ano seguinte (ex.: 05/01 digitado em novembro).
 */
object DayMonthParser {

    const val MAX_DAYS_AHEAD = 120L

    fun parse(digits: String, today: LocalDate = LocalDate.now()): DayMonthResult {
        if (digits.isBlank()) return DayMonthResult.Invalid("Informe o dia e o mês da coleta")
        if (digits.length != 4 || !digits.all { it.isDigit() }) {
            return DayMonthResult.Invalid("Use o formato dd/mm")
        }

        val day = digits.substring(0, 2).toInt()
        val month = digits.substring(2, 4).toInt()

        val thisYear = runCatching { LocalDate.of(today.year, month, day) }.getOrNull()
        val date = if (thisYear != null && !thisYear.isBefore(today)) {
            thisYear
        } else {
            runCatching { LocalDate.of(today.year + 1, month, day) }.getOrNull()
        } ?: return DayMonthResult.Invalid("Data inválida")

        if (ChronoUnit.DAYS.between(today, date) > MAX_DAYS_AHEAD) {
            return DayMonthResult.Invalid("Escolha uma data a partir de hoje, nos próximos 4 meses")
        }
        return DayMonthResult.Valid(date)
    }
}

/** Exibe os dígitos "1211" como "12/11" no campo de texto. */
class DayMonthVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.take(4)
        val formatted = buildString {
            digits.forEachIndexed { index, char ->
                append(char)
                if (index == 1 && digits.length > 2) append('/')
            }
        }
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val safe = offset.coerceIn(0, digits.length)
                return if (safe <= 2 || digits.length <= 2) safe else safe + 1
            }

            override fun transformedToOriginal(offset: Int): Int {
                val safe = offset.coerceIn(0, formatted.length)
                return if (safe <= 2 || digits.length <= 2) safe else (safe - 1).coerceAtMost(digits.length)
            }
        }
        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}
