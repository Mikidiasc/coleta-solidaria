package com.coletasolidaria.app.util

import com.coletasolidaria.app.domain.model.TimeSlot
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Datas no formato do protótipo ("Qua, 12 nov"). Os nomes ficam fixos em português
 * para não depender do idioma configurado no aparelho.
 */
object DateFormatter {

    private val shortWeekdays = mapOf(
        DayOfWeek.MONDAY to "Seg",
        DayOfWeek.TUESDAY to "Ter",
        DayOfWeek.WEDNESDAY to "Qua",
        DayOfWeek.THURSDAY to "Qui",
        DayOfWeek.FRIDAY to "Sex",
        DayOfWeek.SATURDAY to "Sáb",
        DayOfWeek.SUNDAY to "Dom"
    )

    private val longWeekdays = mapOf(
        DayOfWeek.MONDAY to "Segunda-feira",
        DayOfWeek.TUESDAY to "Terça-feira",
        DayOfWeek.WEDNESDAY to "Quarta-feira",
        DayOfWeek.THURSDAY to "Quinta-feira",
        DayOfWeek.FRIDAY to "Sexta-feira",
        DayOfWeek.SATURDAY to "Sábado",
        DayOfWeek.SUNDAY to "Domingo"
    )

    private val shortMonths = listOf(
        "jan", "fev", "mar", "abr", "mai", "jun", "jul", "ago", "set", "out", "nov", "dez"
    )

    private val longMonths = listOf(
        "janeiro", "fevereiro", "março", "abril", "maio", "junho",
        "julho", "agosto", "setembro", "outubro", "novembro", "dezembro"
    )

    /** "Qua, 12 nov" */
    fun shortDate(date: LocalDate): String =
        "${shortWeekdays.getValue(date.dayOfWeek)}, ${dayMonth(date)}"

    /** "12 nov" */
    fun dayMonth(date: LocalDate): String =
        "${date.dayOfMonth.toString().padStart(2, '0')} ${shortMonths[date.monthValue - 1]}"

    /** "Quarta-feira, 12 de novembro de 2026" */
    fun longDate(date: LocalDate): String =
        "${longWeekdays.getValue(date.dayOfWeek)}, ${date.dayOfMonth} de " +
                "${longMonths[date.monthValue - 1]} de ${date.year}"

    /** "Qua, 12 nov · 10h–12h" */
    fun dateWithSlot(date: LocalDate, slot: TimeSlot): String = "${shortDate(date)} · ${slot.label}"

    /** "Hoje · Qua, 12 nov", "Amanhã · Qui, 13 nov" ou "Sex, 14 nov" */
    fun relativeDay(date: LocalDate, today: LocalDate = LocalDate.now()): String = when (date) {
        today -> "Hoje · ${shortDate(date)}"
        today.plusDays(1) -> "Amanhã · ${shortDate(date)}"
        today.minusDays(1) -> "Ontem · ${shortDate(date)}"
        else -> shortDate(date)
    }

    /** "Dom, 09 nov · 16:32" */
    fun dateTime(epochMillis: Long): String {
        val dateTime = Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).toLocalDateTime()
        val hour = dateTime.hour.toString().padStart(2, '0')
        val minute = dateTime.minute.toString().padStart(2, '0')
        return "${shortDate(dateTime.toLocalDate())} · $hour:$minute"
    }

    fun toLocalDate(epochMillis: Long): LocalDate =
        Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).toLocalDate()
}
