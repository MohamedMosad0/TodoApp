package com.mohamedmosad.todoapp.ui.utils

import java.util.Calendar

fun Calendar.getFormattedDate(): String{
    var year = get(Calendar.YEAR)
    var month = get(Calendar.MONTH) + 1
    var day = get(Calendar.DAY_OF_MONTH)
    return "$year / $month / $day"
}

fun Calendar.getFormattedTime(): String {
    val hour = get(Calendar.HOUR_OF_DAY)
    val minute = get(Calendar.MINUTE)
    return String.format(java.util.Locale.ENGLISH, "%02d:%02d", hour, minute)
}