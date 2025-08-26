package com.example.notes.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Format a timestamp (Long in millis) into readable date string
fun Long.toDateString(
    pattern: String = "dd MMM yyyy, HH:mm"
): String {
    val sdf = SimpleDateFormat(pattern, Locale.getDefault())
    return sdf.format(Date(this))
}
