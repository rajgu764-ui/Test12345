package com.example.data.repository

import com.example.data.dao.UserDao
import com.example.data.dao.RecordingDao
import com.example.data.dao.ScreenshotDao
import com.example.data.dao.SettingsDao
import com.example.data.model.User
import com.example.data.model.Recording
import com.example.data.model.Screenshot
import com.example.data.model.Settings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.first

class AppRepository(
    private val userDao: UserDao,
    private val recordingDao: RecordingDao,
    private val screenshotDao: ScreenshotDao,
    private val settingsDao: SettingsDao
) {
    // Users
    suspend fun getUser(userId: String): User? = userDao.getUserById(userId)
    fun observeUser(userId: String): Flow<User?> = userDao.observeUserById(userId)
    suspend fun saveUser(user: User) = userDao.insertUser(user)

    // Recordings
    fun observeRecordings(userId: String): Flow<List<Recording>> = recordingDao.getAllRecordings(userId)
    suspend fun getRecording(id: Int): Recording? = recordingDao.getRecordingById(id)
    suspend fun saveRecording(recording: Recording) = recordingDao.insertRecording(recording)
    suspend fun deleteRecording(recording: Recording) = recordingDao.deleteRecording(recording)
    suspend fun deleteMultipleRecordings(ids: List<Int>) = recordingDao.deleteRecordingsByIds(ids)

    // Screenshots
    fun observeScreenshots(userId: String): Flow<List<Screenshot>> = screenshotDao.getAllScreenshots(userId)
    suspend fun saveScreenshot(screenshot: Screenshot) = screenshotDao.insertScreenshot(screenshot)
    suspend fun deleteScreenshot(screenshot: Screenshot) = screenshotDao.deleteScreenshot(screenshot)

    // Settings
    suspend fun getSettings(userId: String): Settings {
        val existing = settingsDao.getSettingsByUserId(userId)
        if (existing == null) {
            val defaultSettings = Settings(user_id = userId)
            settingsDao.saveSettings(defaultSettings)
            return defaultSettings
        }
        return existing
    }
    fun observeSettings(userId: String): Flow<Settings?> = settingsDao.observeSettings(userId)
    suspend fun saveSettings(settings: Settings) = settingsDao.saveSettings(settings)
}
