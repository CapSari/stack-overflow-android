package com.dvesari.stackoverflow.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateFormatter {

    fun relative(epochSeconds: Long, nowMillis: Long = System.currentTimeMillis()): String {
        val diffMillis = (nowMillis - epochSeconds * 1000).coerceAtLeast(0)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(diffMillis)
        val hours = TimeUnit.MILLISECONDS.toHours(diffMillis)
        val days = TimeUnit.MILLISECONDS.toDays(diffMillis)
        val months = days / 30
        val years = days / 365

        return when {
            minutes < 1 -> "just now"
            minutes < 60 -> "${minutes}m ago"
            hours < 24 -> "${hours}h ago"
            days < 30 -> "${days}d ago"
            months < 12 -> "$months month${if (months == 1L) "" else "s"} ago"
            else -> "$years year${if (years == 1L) "" else "s"} ago"
        }
    }

    fun shortDate(epochSeconds: Long): String {
        val formatter = SimpleDateFormat("MMM d ''yy", Locale.US)
        return formatter.format(Date(epochSeconds * 1000))
    }

    fun fullDate(epochSeconds: Long): String {
        val formatter = SimpleDateFormat("MMM d yyyy 'at' HH:mm", Locale.US)
        return formatter.format(Date(epochSeconds * 1000))
    }
}
