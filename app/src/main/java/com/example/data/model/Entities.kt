package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val photo: String?,
    val created_at: Long = System.currentTimeMillis()
)

@Entity(tableName = "recordings")
data class Recording(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val user_id: String,
    val title: String,
    val video_url: String,
    val thumbnail: String?,
    val duration: Long, // in milliseconds
    val size: Long, // in bytes
    val created_at: Long = System.currentTimeMillis()
)

@Entity(tableName = "screenshots")
data class Screenshot(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val user_id: String,
    val image_url: String,
    val created_at: Long = System.currentTimeMillis()
)

@Entity(tableName = "settings")
data class Settings(
    @PrimaryKey val user_id: String, // One settings entry per user
    val resolution: String = "1080P",
    val fps: Int = 60,
    val audio_source: String = "Internal + Microphone",
    val theme: String = "Dark" // Default to Dark, supports AMOED Mode
)
