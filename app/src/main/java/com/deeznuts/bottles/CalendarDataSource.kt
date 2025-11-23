package com.deeznuts.bottles

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.compose.ui.graphics.Color
import java.time.LocalDate
import java.time.ZoneOffset

class CalendarDataSource(context: Context) {

    private val dbHelper = CalendarDbHelper(context)

    // For populating with dummy data
    fun addDummyEvents() {
        val db = dbHelper.writableDatabase
        db.execSQL("DELETE FROM calendarEvents") // Clear previous dummy data
        val today = LocalDate.now()

        // 1 event -> Green
        addEvent(db, CalendarEvent("user1", today.minusDays(1).atStartOfDay().toEpochSecond(ZoneOffset.UTC), "typeA"))

        // 3 events -> Yellow
        for (i in 0..2) {
            addEvent(db, CalendarEvent("user1", today.minusDays(2).atStartOfDay().toEpochSecond(ZoneOffset.UTC), "typeA"))
        }

        // 7 events -> Orange
        for (i in 0..6) {
            addEvent(db, CalendarEvent("user1", today.minusDays(3).atStartOfDay().toEpochSecond(ZoneOffset.UTC), "typeC"))
        }

        // 12 events -> Red
        for (i in 0..11) {
            addEvent(db, CalendarEvent("user1", today.minusDays(4).atStartOfDay().toEpochSecond(ZoneOffset.UTC), "typeD"))
        }
        db.close()
    }

    private fun addEvent(db: SQLiteDatabase, event: CalendarEvent) {
        val values = ContentValues().apply {
            put("user_id", event.userId)
            put("timestamp", event.timestamp)
            put("eventType", event.eventType)
        }
        db.insert("calendarEvents", null, values)
    }

    fun addEventForDate(date: LocalDate) {
        val db = dbHelper.writableDatabase
        val event = CalendarEvent(
            userId = "user1",
            timestamp = date.atStartOfDay().toEpochSecond(ZoneOffset.UTC),
            eventType = "manual_add"
        )
        addEvent(db, event)
        db.close()
    }

    fun removeLastEventForDate(date: LocalDate) {
        val db = dbHelper.writableDatabase
        val startOfDay = date.atStartOfDay().toEpochSecond(ZoneOffset.UTC)
        val endOfDay = date.plusDays(1).atStartOfDay().toEpochSecond(ZoneOffset.UTC)
        val query = "DELETE FROM calendarEvents WHERE rowid IN (SELECT rowid FROM calendarEvents WHERE timestamp >= $startOfDay AND timestamp < $endOfDay LIMIT 1)"
        db.execSQL(query)
        db.close()
    }

    fun getEventCountForDay(date: LocalDate): Int {
        val db = dbHelper.readableDatabase
        val startOfDay = date.atStartOfDay().toEpochSecond(ZoneOffset.UTC)
        val endOfDay = date.plusDays(1).atStartOfDay().toEpochSecond(ZoneOffset.UTC)

        val selection = "timestamp >= ? AND timestamp < ?"
        val selectionArgs = arrayOf(startOfDay.toString(), endOfDay.toString())

        val cursor = db.query("calendarEvents", arrayOf("COUNT(*)"), selection, selectionArgs, null, null, null)

        var count = 0
        with(cursor) {
            if (moveToFirst()) {
                count = getInt(0)
            }
        }
        cursor.close()
        return count
    }

    fun getEventColorForDay(date: LocalDate): Color {
        val eventCount = getEventCountForDay(date)
        return when (eventCount) {
            in 0..1 -> Color.Green
            in 2..4 -> Color.Yellow
            in 5..10 -> Color(0xFFFFA500) // Orange
            else -> Color.Red
        }
    }
}