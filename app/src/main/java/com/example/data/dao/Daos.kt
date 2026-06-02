package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.example.data.model.User
import com.example.data.model.Recording
import com.example.data.model.Screenshot
import com.example.data.model.Settings
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserById(userId: String): User?

    @Query("SELECT * FROM users WHERE id = :userId")
    fun observeUserById(userId: String): Flow<User?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)
}

@Dao
interface RecordingDao {
    @Query("SELECT * FROM recordings WHERE user_id = :userId ORDER BY created_at DESC")
    fun getAllRecordings(userId: String): Flow<List<Recording>>

    @Query("SELECT * FROM recordings WHERE id = :id")
    suspend fun getRecordingById(id: Int): Recording?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecording(recording: Recording)

    @Delete
    suspend fun deleteRecording(recording: Recording)

    @Query("DELETE FROM recordings WHERE id IN (:ids)")
    suspend fun deleteRecordingsByIds(ids: List<Int>)
}

@Dao
interface ScreenshotDao {
    @Query("SELECT * FROM screenshots WHERE user_id = :userId ORDER BY created_at DESC")
    fun getAllScreenshots(userId: String): Flow<List<Screenshot>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScreenshot(screenshot: Screenshot)

    @Delete
    suspend fun deleteScreenshot(screenshot: Screenshot)
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM settings WHERE user_id = :userId")
    suspend fun getSettingsByUserId(userId: String): Settings?

    @Query("SELECT * FROM settings WHERE user_id = :userId")
    fun observeSettings(userId: String): Flow<Settings?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: Settings)
}
