package com.elt7.meusarquivos.fs

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateFormatter {
    private val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR"))

    fun format(timestamp: Long): String {
        if (timestamp <= 0L) return "—"
        return formatter.format(Date(timestamp))
    }
}
