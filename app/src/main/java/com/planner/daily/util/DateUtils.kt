package com.planner.daily.util

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateUtils {
    private val dateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ru"))
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    fun todayEpochDay(): Long = LocalDate.now().toEpochDay()
    fun formatDate(epochDay: Long): String = LocalDate.ofEpochDay(epochDay).format(dateFormatter)
    fun formatTime(minutes: Int): String = LocalTime.of(minutes / 60, minutes % 60).format(timeFormatter)

    fun parseTime(text: String): Int? {
        return try {
            val parts = text.trim().split(":")
            if (parts.size != 2) return null
            val h = parts[0].toInt(); val m = parts[1].toInt()
            if (h !in 0..23 || m !in 0..59) null else h * 60 + m
        } catch (_: Exception) {
            null
        }
    }
}
