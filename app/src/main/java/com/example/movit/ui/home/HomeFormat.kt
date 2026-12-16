package com.example.movit.ui.home

import com.google.firebase.Timestamp
import java.util.Calendar
import java.util.Date

/** Format detik menjadi "m:ss". Contoh: 372 → "6:12", 45 → "0:45". */
fun formatDuration(totalSec: Int): String {
    val minutes = totalSec / 60
    val seconds = totalSec % 60
    return "%d:%02d".format(minutes, seconds)
}

/** Teks waktu relatif dari [timestamp]: "hari ini", "kemarin", atau "N hari lalu". */
fun relativeDayText(timestamp: Timestamp): String {
    val diffDays = ((startOfDay(Date()) - startOfDay(timestamp.toDate())) / MILLIS_PER_DAY).toInt()
    return when (diffDays) {
        0 -> "hari ini"
        1 -> "kemarin"
        else -> "$diffDays hari lalu"
    }
}

/** Waktu pukul 00:00 di hari yang sama dengan [date], dalam milidetik. */
private fun startOfDay(date: Date): Long =
    Calendar.getInstance().apply {
        time = date
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

private const val MILLIS_PER_DAY = 24 * 60 * 60 * 1000L