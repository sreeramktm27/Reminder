package com.sreeram.tryout.reminder.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.sreeram.tryout.reminder.domain.model.Reminder

@Database(
    entities = [Reminder::class],
    version = 1,
    exportSchema = false)
abstract class ReminderDatabase: RoomDatabase() {

    abstract fun getReminderDao(): ReminderDao

    companion object{
        fun getInstance(
            context: Context
        ) = Room.databaseBuilder(
            context,
            ReminderDatabase::class.java,
            "reminder_db"
        ).build()
    }

}