package com.elt7.meusarquivos.fs

import java.util.Locale
import kotlin.math.ln
import kotlin.math.pow

object SizeFormatter {
    fun format(bytes: Long): String {
        if (bytes < 0L) return "0 B"
        if (bytes < 1024L) return "$bytes B"
        val units = arrayOf("KB", "MB", "GB", "TB")
        val exp = (ln(bytes.toDouble()) / ln(1024.0)).toInt().coerceAtMost(units.size)
        val value = bytes / 1024.0.pow(exp.toDouble())
        val unit = units[exp - 1]
        return if (value >= 10 || value == value.toLong().toDouble()) {
            String.format(Locale.US, "%.0f %s", value, unit)
        } else {
            String.format(Locale.US, "%.1f %s", value, unit)
        }
    }

    fun formatGb(bytes: Long): String {
        val gb = bytes / (1024.0 * 1024.0 * 1024.0)
        return String.format(Locale.US, "%.1f GB", gb)
    }
}
