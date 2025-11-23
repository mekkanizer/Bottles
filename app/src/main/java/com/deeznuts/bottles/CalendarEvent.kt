package com.deeznuts.bottles

data class CalendarEvent(
    val userId: String,
    val timestamp: Long,
    val eventType: String
)