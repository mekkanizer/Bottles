package com.deeznuts.bottles

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class CalendarDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(SQL_CREATE_ENTRIES)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL(SQL_DELETE_ENTRIES)
        onCreate(db)
    }

    companion object {
        const val DATABASE_VERSION = 1
        const val DATABASE_NAME = "Calendar.db"
        private const val TABLE_NAME = "calendarEvents"
        private const val COLUMN_NAME_USER_ID = "user_id"
        private const val COLUMN_NAME_TIMESTAMP = "timestamp"
        private const val COLUMN_NAME_EVENT_TYPE = "eventType"

        private const val SQL_CREATE_ENTRIES = "CREATE TABLE $TABLE_NAME (" +
                "$COLUMN_NAME_USER_ID TEXT," +
                "$COLUMN_NAME_TIMESTAMP INTEGER," +
                "$COLUMN_NAME_EVENT_TYPE TEXT)"

        private const val SQL_DELETE_ENTRIES = "DROP TABLE IF EXISTS $TABLE_NAME"
    }
}