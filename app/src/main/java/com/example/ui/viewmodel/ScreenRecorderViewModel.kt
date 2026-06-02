package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.model.User
import com.example.data.model.Recording
import com.example.data.model.Screenshot
import com.example.data.model.Settings
import com.example.data.repository.AppRepository
import com.example.data.api.GeminiClient
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File

sealed class AuthState {
    object Unauthenticated : AuthState()
    object Loading : AuthState()
    data class Authenticated(val user: User) : AuthState()
    data class Error(val message: String) : AuthState()
}

enum class RecordState {
    IDLE, COUNTDOWN, RECORDING, PAUSED
}

class ScreenRecorderViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = AppRepository(
        userDao = db.userDao,
        recordingDao = db.recordingDao,
        screenshotDao = db.screenshotDao,
        settingsDao = db.settingsDao
    )

    // Current User
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Unauthenticated)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    // Database flow recordings & screenshots
    val recordings: StateFlow<List<Recording>> = _currentUser
        .filterNotNull()
        .flatMapLatest { user -> repository.observeRecordings(user.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val screenshots: StateFlow<List<Screenshot>> = _currentUser
        .filterNotNull()
        .flatMapLatest { user -> repository.observeScreenshots(user.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // App Preferences / Settings
    private val _appSettings = MutableStateFlow(Settings("guest"))
    val appSettings: StateFlow<Settings> = _appSettings.asStateFlow()

    // Recording States
    private val _recordingState = MutableStateFlow(RecordState.IDLE)
    val recordingState: StateFlow<RecordState> = _recordingState.asStateFlow()

    private val _recordingDuration = MutableStateFlow(0L) // Seconds
    val recordingDuration: StateFlow<Long> = _recordingDuration.asStateFlow()

    private val _countdownValue = MutableStateFlow(3)
    val countdownValue: StateFlow<Int> = _countdownValue.asStateFlow()

    // Floating Tool Options & Active Views
    val showFloatingWidget = MutableStateFlow(false)
    val showFacecam = MutableStateFlow(false)
    val facecamShape = MutableStateFlow("Circular") // Circular, Square
    val facecamScale = MutableStateFlow(1.0f) // Size multiplier
    val facecamOpacity = MutableStateFlow(1.0f)

    // Current screen navigation
    private val _currentScreen = MutableStateFlow("auth")
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    // Screenshots Editing States
    val activeScreenshotToEdit = MutableStateFlow<Screenshot?>(null)
    val editCropRect = MutableStateFlow(true)
    val editBlurIntensity = MutableStateFlow(0f)
    val editAddedText = MutableStateFlow("")
    val editedScreenshotSuccess = MutableStateFlow(false)

    // Video Editor States
    val activeVideoToEdit = MutableStateFlow<Recording?>(null)
    val videoFilter = MutableStateFlow("Normal") // HDR, Cinematic, Gaming, Vivid, Vintage, Cool, Warm, Black & White
    val videoSpeed = MutableStateFlow(1.0f)
    val isWatermarked = MutableStateFlow(false)
    val isEditorProcessed = MutableStateFlow(false)

    // AI suggestion states
    val aiTitleSuggestions = MutableStateFlow("")
    val aiIsLoading = MutableStateFlow(false)
    val aiOptimizationReport = MutableStateFlow("")
    val aiActiveResponse = MutableStateFlow("")

    // Active playing video (ExoPlayer simulated state)
    val activePlayingVideo = MutableStateFlow<Recording?>(null)

    // Live Streaming Configuration
    val streamPlatform = MutableStateFlow("YouTube") // YouTube, Twitch, Facebook, RTMP
    val streamRtmpUrl = MutableStateFlow("rtmp://a.rtmp.youtube.com/live2")
    val streamKey = MutableStateFlow("")
    val isStreaming = MutableStateFlow(false)
    val streamViewerCount = MutableStateFlow(0)
    val streamLikeCount = MutableStateFlow(0)

    init {
        // Automatically sign in as Guest first to populate values
        loginGuest()
    }

    // --- Authentication ---
    fun loginGuest() {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val guest = User(id = "guest_user", name = "Guest User", email = "guest@recordx.pro", photo = null)
            repository.saveUser(guest)
            _currentUser.value = guest
            _authState.value = AuthState.Authenticated(guest)
            
            // Observe configurations
            _appSettings.value = repository.getSettings("guest_user")
            _currentScreen.value = "dashboard"
            prepopulateDataIfEmpty("guest_user")
        }
    }

    fun loginWithEmail(email: String, name: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val formattedId = email.replace(".", "_").replace("@", "_")
            val user = User(id = formattedId, name = name, email = email, photo = null)
            repository.saveUser(user)
            _currentUser.value = user
            _authState.value = AuthState.Authenticated(user)
            
            _appSettings.value = repository.getSettings(formattedId)
            _currentScreen.value = "dashboard"
            prepopulateDataIfEmpty(formattedId)
        }
    }

    fun logout() {
        _currentUser.value = null
        _authState.value = AuthState.Unauthenticated
        _currentScreen.value = "auth"
    }

    // --- Data Prepopulation ---
    private suspend fun prepopulateDataIfEmpty(userId: String) {
        val currentRecordings = repository.observeRecordings(userId).first()
        if (currentRecordings.isEmpty()) {
            repository.saveRecording(
                Recording(
                    user_id = userId,
                    title = "Modern Combat 5 Gameplay Run",
                    video_url = "https://flutter.github.io/assets-for-api-docs/assets/videos/butterfly.mp4",
                    thumbnail = null,
                    duration = 145000, // 2:25
                    size = 18400000, // 18.4 MB
                    created_at = System.currentTimeMillis() - 7200000
                )
            )
            repository.saveRecording(
                Recording(
                    user_id = userId,
                    title = "Android App Development Jetpack Compose Tutorial",
                    video_url = "https://flutter.github.io/assets-for-api-docs/assets/videos/bee.mp4",
                    thumbnail = null,
                    duration = 320000, // 5:20
                    size = 42500000,
                    created_at = System.currentTimeMillis() - 86400000
                )
            )
            repository.saveScreenshot(
                Screenshot(
                    user_id = userId,
                    image_url = "https://picsum.photos/800/1600",
                    created_at = System.currentTimeMillis() - 15000000
                )
            )
        }
    }

    // --- Screen Recording Actions ---
    fun startCountdown() {
        if (_recordingState.value == RecordState.IDLE) {
            _recordingState.value = RecordState.COUNTDOWN
            _countdownValue.value = 3
            showFloatingWidget.value = true
            viewModelScope.launch {
                for (i in 3 downTo 1) {
                    _countdownValue.value = i
                    kotlinx.coroutines.delay(1000)
                }
                _recordingState.value = RecordState.RECORDING
                _recordingDuration.value = 0
                startRecordingTimer()
            }
        }
    }

    private fun startRecordingTimer() {
        viewModelScope.launch {
            while (_recordingState.value == RecordState.RECORDING) {
                kotlinx.coroutines.delay(1000)
                if (_recordingState.value == RecordState.RECORDING) {
                    _recordingDuration.value += 1
                }
            }
        }
    }

    fun pauseRecording() {
        if (_recordingState.value == RecordState.RECORDING) {
            _recordingState.value = RecordState.PAUSED
        }
    }

    fun resumeRecording() {
        if (_recordingState.value == RecordState.PAUSED) {
            _recordingState.value = RecordState.RECORDING
            startRecordingTimer()
        }
    }

    fun stopRecording(customTitle: String = "") {
        if (_recordingState.value == RecordState.RECORDING || _recordingState.value == RecordState.PAUSED) {
            val durationSec = _recordingDuration.value
            val finalState = _recordingState.value
            _recordingState.value = RecordState.IDLE
            showFloatingWidget.value = false
            
            viewModelScope.launch {
                val user = _currentUser.value ?: return@launch
                val settings = _appSettings.value
                val title = if (customTitle.isNotEmpty()) customTitle else "RecordX Pro Master Video - ${settings.resolution}"
                val sizeBytes = (durationSec * 150000) + 1200000 // estimation based on resolution/fps
                repository.saveRecording(
                    Recording(
                        user_id = user.id,
                        title = title,
                        video_url = "https://flutter.github.io/assets-for-api-docs/assets/videos/butterfly.mp4",
                        thumbnail = null,
                        duration = durationSec * 1000,
                        size = sizeBytes,
                        created_at = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    // --- Screenshot Capture Actions ---
    fun captureInstantScreenshot() {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            val newScreenshot = Screenshot(
                user_id = user.id,
                image_url = "https://picsum.photos/id/${(10..100).random()}/800/1600",
                created_at = System.currentTimeMillis()
            )
            repository.saveScreenshot(newScreenshot)
        }
    }

    fun editAndSaveScreenshot(imageUrl: String) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            // Save modified screenshot
            repository.saveScreenshot(
                Screenshot(
                    user_id = user.id,
                    image_url = imageUrl,
                    created_at = System.currentTimeMillis()
                )
            )
            editedScreenshotSuccess.value = true
        }
    }

    // --- Video Editor Actions ---
    fun processEditedVideo() {
        viewModelScope.launch {
            val active = activeVideoToEdit.value ?: return@launch
            val user = _currentUser.value ?: return@launch
            
            // Create a new recording record showing editing changes applied
            repository.saveRecording(
                Recording(
                    user_id = user.id,
                    title = "Edited: ${active.title} [${videoFilter.value}]",
                    video_url = active.video_url,
                    thumbnail = active.thumbnail,
                    duration = (active.duration / videoSpeed.value).toLong(),
                    size = (active.size * 0.9).toLong(), // custom sizes based on speed/compression
                    created_at = System.currentTimeMillis()
                )
            )
            isEditorProcessed.value = true
        }
    }

    // --- Settings Saving ---
    fun changeResolution(res: String) {
        viewModelScope.launch {
            val settings = _appSettings.value.copy(resolution = res)
            repository.saveSettings(settings)
            _appSettings.value = settings
        }
    }

    fun changeFps(fps: Int) {
        viewModelScope.launch {
            val settings = _appSettings.value.copy(fps = fps)
            repository.saveSettings(settings)
            _appSettings.value = settings
        }
    }

    fun changeAudioSource(source: String) {
        viewModelScope.launch {
            val settings = _appSettings.value.copy(audio_source = source)
            repository.saveSettings(settings)
            _appSettings.value = settings
        }
    }

    fun changeTheme(theme: String) {
        viewModelScope.launch {
            val settings = _appSettings.value.copy(theme = theme)
            repository.saveSettings(settings)
            _appSettings.value = settings
        }
    }

    // --- AI Generator Options ---
    fun generateAIVideoTitle(videoTitle: String) {
        viewModelScope.launch {
            aiIsLoading.value = true
            val prompt = "Generate 4 punchy, professional YouTube and gaming title recommendations for a screen recording currently named: '$videoTitle'."
            val result = GeminiClient.generateCompletion(prompt)
            aiTitleSuggestions.value = result
            aiIsLoading.value = false
        }
    }

    fun fetchAlOptimizationRecommendations() {
        viewModelScope.launch {
            aiIsLoading.value = true
            val settings = _appSettings.value
            val prompt = "Analyze these Android screen recorder settings: Resolution=${settings.resolution}, FPS=${settings.fps}, Audio Source=${settings.audio_source}. Provide a 3-sentence optimal gaming and tutorial performance and resolution tuning advice."
            val result = GeminiClient.generateCompletion(prompt)
            aiOptimizationReport.value = result
            aiIsLoading.value = false
        }
    }

    fun applyAINoiseClean() {
        viewModelScope.launch {
            aiIsLoading.value = true
            val prompt = "Describe how AI noise reduction and vocal mid-range booster elements clean an audio track with background noise and keyboard rumbles."
            val result = GeminiClient.generateCompletion(prompt)
            aiActiveResponse.value = result
            aiIsLoading.value = false
        }
    }

    fun askCustomAI(prompt: String) {
        viewModelScope.launch {
            aiActiveResponse.value = ""
            aiIsLoading.value = true
            val result = GeminiClient.generateCompletion(prompt)
            aiActiveResponse.value = result
            aiIsLoading.value = false
        }
    }

    // --- Live Streaming Simulated Actions ---
    fun toggleStreaming() {
        if (isStreaming.value) {
            isStreaming.value = false
            streamViewerCount.value = 0
            streamLikeCount.value = 0
        } else {
            isStreaming.value = true
            streamViewerCount.value = (100..1500).random()
            streamLikeCount.value = (10..500).random()
            // Simulate changing statistics
            viewModelScope.launch {
                while (isStreaming.value) {
                    kotlinx.coroutines.delay(3000)
                    if (isStreaming.value) {
                        streamViewerCount.value += (-50..80).random()
                        streamLikeCount.value += (1..15).random()
                    }
                }
            }
        }
    }

    // --- Navigation Screen Trigger ---
    fun navigateTo(screenId: String) {
        _currentScreen.value = screenId
    }

    fun deleteRecording(recording: Recording) {
        viewModelScope.launch {
            repository.deleteRecording(recording)
        }
    }

    fun deleteScreenshot(screenshot: Screenshot) {
        viewModelScope.launch {
            repository.deleteScreenshot(screenshot)
        }
    }

    fun clearEditorSuccessfully() {
        isEditorProcessed.value = false
        activeVideoToEdit.value = null
    }

    fun clearScreenshotEditSuccessfully() {
        editedScreenshotSuccess.value = false
        activeScreenshotToEdit.value = null
    }
}
