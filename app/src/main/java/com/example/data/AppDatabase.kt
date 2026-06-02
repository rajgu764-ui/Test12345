package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.UserDao
import com.example.data.dao.RecordingDao
import com.example.data.dao.ScreenshotDao
import com.example.data.dao.SettingsDao
import com.example.data.model.User
import com.example.data.model.Recording
import com.example.data.model.Screenshot
import com.example.data.model.Settings

@Database(
    entities = [User::class, Recording::class, Screenshot::class, Settings::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract val userDao: UserDao
    abstract val recordingDao: RecordingDao
    abstract val screenshotDao: ScreenshotDao
    abstract val settingsDao: SettingsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "recordx_pro_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
