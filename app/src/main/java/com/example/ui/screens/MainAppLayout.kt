@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.ui.screens

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.model.Recording
import com.example.data.model.Screenshot
import com.example.data.model.Settings
import com.example.ui.theme.*
import com.example.ui.viewmodel.AuthState
import com.example.ui.viewmodel.RecordState
import com.example.ui.viewmodel.ScreenRecorderViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun MainAppLayout(viewModel: ScreenRecorderViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val authState by viewModel.authState.collectAsState()
    val settings by viewModel.appSettings.collectAsState()

    MyApplicationTheme(themeSetting = settings.theme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Background Atmosphere shader
                Canvas(modifier = Modifier.fillMaxSize().alpha(0.12f)) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(RedPrimary, Color.Transparent),
                            center = Offset(size.width * 0.8f, size.height * 0.2f),
                            radius = size.width * 0.7f
                        )
                    )
                }

                when (currentScreen) {
                    "auth" -> {
                        AuthScreen(viewModel = viewModel)
                    }
                    else -> {
                        AuthenticatedLayout(
                            viewModel = viewModel,
                            currentScreen = currentScreen,
                            settings = settings
                        )
                    }
                }
            }
        }
    }
}

// --- AUTHENTICATION SCREEN ---
@Composable
fun AuthScreen(viewModel: ScreenRecorderViewModel) {
    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showForgotPassword by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 400.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Icon / Header
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(RedPrimary, RedSecondary)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Videocam,
                    contentDescription = "RecordX Logo",
                    tint = Color.White,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "RecordX Pro",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.SansSerif,
                color = RedPrimary
            )
            Text(
                text = "Smart, High-Performance Screen Recorder",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Card container
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isSignUp) "Create Account" else "Welcome Back",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (isSignUp) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Full Name") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("name_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RedPrimary,
                                focusedLabelColor = RedPrimary
                            )
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("email_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RedPrimary,
                            focusedLabelColor = RedPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("password_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RedPrimary,
                            focusedLabelColor = RedPrimary
                        )
                    )

                    if (!isSignUp) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            TextButton(onClick = { showForgotPassword = true }) {
                                Text("Forgot Password?", color = RedPrimary, fontSize = 12.sp)
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    errorMsg?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    Button(
                        onClick = {
                            if (email.isEmpty() || password.isEmpty() || (isSignUp && name.isEmpty())) {
                                errorMsg = "Please fill in all fields"
                            } else {
                                errorMsg = null
                                viewModel.loginWithEmail(email, if (isSignUp) name else "Professional User")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("submit_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isSignUp) "Sign Up" else "Log In", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    TextButton(onClick = {
                        isSignUp = !isSignUp
                        errorMsg = null
                    }) {
                        Text(
                            text = if (isSignUp) "Already have an account? Log In" else "Don't have an account? Sign Up",
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Google Sign In & Guest mode simulation
            Text("OR", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = { viewModel.loginWithEmail("rajgu764@gmail.com", "Raj Kumar") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .widthIn(max = 400.dp)
                    .testTag("google_signin_button"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "Google Logo",
                        tint = RedPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Continue with Google", color = MaterialTheme.colorScheme.onBackground)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { viewModel.loginGuest() },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .widthIn(max = 400.dp)
                    .testTag("guest_mode_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Explore as Guest", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    if (showForgotPassword) {
        AlertDialog(
            onDismissRequest = { showForgotPassword = false },
            title = { Text("Reset Password") },
            text = {
                Column {
                    Text("Enter your email address to receive password retrieval link.", fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showForgotPassword = false
                        viewModel.loginWithEmail(email.ifEmpty { "user@recordx.pro" }, "Recovered User")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RedPrimary)
                ) {
                    Text("Send Link")
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotPassword = false }) {
                    Text("Cancel", color = RedPrimary)
                }
            }
        )
    }
}

// --- AUTHENTICATED CORE LAYOUT ---
@Composable
fun AuthenticatedLayout(
    viewModel: ScreenRecorderViewModel,
    currentScreen: String,
    settings: Settings
) {
    val recordings by viewModel.recordings.collectAsState()
    val screenshots by viewModel.screenshots.collectAsState()
    val recordingState by viewModel.recordingState.collectAsState()
    val duration by viewModel.recordingDuration.collectAsState()
    val countdown by viewModel.countdownValue.collectAsState()

    val showFloating by viewModel.showFloatingWidget.collectAsState()
    val showFacecam by viewModel.showFacecam.collectAsState()

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = currentScreen == "dashboard",
                    onClick = { viewModel.navigateTo("dashboard") },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("Home") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = RedPrimary,
                        indicatorColor = RedPrimary
                    )
                )
                NavigationBarItem(
                    selected = currentScreen == "recordings",
                    onClick = { viewModel.navigateTo("recordings") },
                    icon = { Icon(Icons.Default.Folder, contentDescription = "My Files") },
                    label = { Text("Recordings") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = RedPrimary,
                        indicatorColor = RedPrimary
                    )
                )
                NavigationBarItem(
                    selected = currentScreen == "editor",
                    onClick = { viewModel.navigateTo("editor") },
                    icon = { Icon(Icons.Default.Edit, contentDescription = "Video Editor") },
                    label = { Text("Editor") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = RedPrimary,
                        indicatorColor = RedPrimary
                    )
                )
                NavigationBarItem(
                    selected = currentScreen == "live",
                    onClick = { viewModel.navigateTo("live") },
                    icon = { Icon(Icons.Default.Tv, contentDescription = "Live Stream") },
                    label = { Text("Live") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = RedPrimary,
                        indicatorColor = RedPrimary
                    )
                )
                NavigationBarItem(
                    selected = currentScreen == "ai_hub" || currentScreen == "settings",
                    onClick = { viewModel.navigateTo("ai_hub") },
                    icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "AI Hub") },
                    label = { Text("AI Helper") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = RedPrimary,
                        indicatorColor = RedPrimary
                    )
                )
            }
        },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "RecordX Pro",
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            color = RedPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        if (recordingState == RecordState.RECORDING) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(RedPrimary.copy(alpha = 0.15f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(RedPrimary)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = formatTimer(duration),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = RedPrimary
                                    )
                                }
                            }
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.navigateTo("settings") }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onBackground)
                    }
                    IconButton(onClick = { viewModel.logout() }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Log out", tint = MaterialTheme.colorScheme.onBackground)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.9f)
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                "dashboard" -> DashboardView(viewModel)
                "recordings" -> RecordingsView(viewModel, recordings, screenshots)
                "editor" -> VideoEditorView(viewModel)
                "live" -> LiveStreamingView(viewModel)
                "ai_hub" -> AIHelperView(viewModel)
                "settings" -> SettingsView(viewModel, settings)
            }

            // Draggable FLOATING TOOLBOX
            if (showFloating) {
                FloatingWidgetOverlay(viewModel = viewModel, recordingState = recordingState, duration = duration)
            }

            // Draggable FACECAM bubble
            if (showFacecam) {
                FacecamOverlay(viewModel = viewModel)
            }

            // Countdown banner blocker popup when start countdown
            if (recordingState == RecordState.COUNTDOWN) {
                CountdownOverlay(countdown)
            }

            // Video Player Fullscreen Dialog
            ActiveVideoPlayerDialog(viewModel)

            // Screenshot editor Dialog
            ActiveScreenshotEditorDialog(viewModel)
        }
    }
}

// --- SUB-SCREEN VIEW: DASHBOARD ---
@Composable
fun DashboardView(viewModel: ScreenRecorderViewModel) {
    val recordingState by viewModel.recordingState.collectAsState()
    val recordings by viewModel.recordings.collectAsState()
    val settings by viewModel.appSettings.collectAsState()
    val showFacecam by viewModel.showFacecam.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. App Header styled beautifully like Bento
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "RecordX",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Pro",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = RedPrimary
                    )
                }
                Text(
                    text = if (recordingState == RecordState.RECORDING) "Recording is active" else "Ready to capture your screen",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
            
            // Dynamic pulsating indicator status
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1E1E1E))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                val isRecording = recordingState == RecordState.RECORDING
                val alphaAnim by if (isRecording) {
                    infiniteTransition.animateFloat(
                        initialValue = 0.3f,
                        targetValue = 1.0f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(800, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        ), label = "alpha"
                    )
                } else {
                    remember { mutableFloatStateOf(1.0f) }
                }
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .alpha(alphaAnim)
                        .clip(CircleShape)
                        .background(RedPrimary)
                )
            }
        }

        // 2. Bento Dashboard Grid Row 1 (Start Recording 1/2 of screen, actions 1/2 of screen)
        Row(
            modifier = Modifier.fillMaxWidth().height(210.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // LEFT CARD: Start/Stop Recording Bento Block (Col-span 1, Row-span 2)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(32.dp))
                    .background(
                        if (recordingState == RecordState.RECORDING) {
                            Brush.verticalGradient(listOf(RedPrimary, Color(0xFF9E1D1D)))
                        } else {
                            Brush.verticalGradient(listOf(RedPrimary, RedSecondary))
                        }
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(32.dp))
                    .clickable {
                        if (recordingState == RecordState.IDLE) {
                            viewModel.startCountdown()
                        } else {
                            viewModel.stopRecording()
                        }
                    }
                    .padding(20.dp)
                    .testTag("record_card_hero"),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top Icon Frame
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (recordingState == RecordState.RECORDING) Icons.Default.Stop else Icons.Default.Videocam,
                            contentDescription = "Recording Button",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    // Content Title and quality subtitle
                    Column {
                        Text(
                            text = if (recordingState == RecordState.RECORDING) "Stop\nRecording" else "Start\nRecording",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            lineHeight = 22.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.White.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${settings.resolution} • ${settings.fps} FPS",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }

            // RIGHT COLUMN: 2 Stacked Cards (Capture Screenshot & Facecam)
            Column(
                modifier = Modifier
                    .weight(1.3f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Card 1: Capture (Screenshot)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF1E1E1E))
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
                        .clickable { viewModel.captureInstantScreenshot() }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.05f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = "Capture Screenshot",
                            tint = RedPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Capture",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Screenshot",
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                    }
                }

                // Card 2: Facecam Overlay Option
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(if (showFacecam) Color(0xFFE53935).copy(alpha = 0.15f) else Color(0xFF1E1E1E))
                        .border(
                            width = 1.dp,
                            color = if (showFacecam) RedPrimary.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .clickable { viewModel.showFacecam.value = !showFacecam }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (showFacecam) RedPrimary.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Face,
                            contentDescription = "Facecam",
                            tint = if (showFacecam) RedPrimary else Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Facecam",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (showFacecam) RedPrimary else Color.White
                        )
                        Text(
                            text = if (showFacecam) "On" else "Off",
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        }

        // 3. Bento Dashboard Row 2 (Go Live & AI Helper)
        Row(
            modifier = Modifier.fillMaxWidth().height(100.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live Stream Card (Go Live)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF1E1E1E))
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
                    .clickable { viewModel.navigateTo("live") }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.05f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Tv,
                        contentDescription = "Go Live",
                        tint = RedPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "Go Live",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Live Stream",
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }
            }

            // AI Hub Card (Gemini Assistant)
            Row(
                modifier = Modifier
                    .weight(1.1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF1E1E1E))
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
                    .clickable { viewModel.navigateTo("ai_hub") }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.05f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "AI Assistant",
                        tint = RedAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "AI Hub",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Gemini Copilot",
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }
            }
        }

        // 4. Storage Card (col-span-2 equivalent)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF1E1E1E))
                .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "Storage Space",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Available Storage",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "48.2 GB / 128 GB",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                
                // Track style progress bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.05f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.38f) // 38% filled
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(RedPrimary, RedAccent)
                                )
                            )
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(RedPrimary))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Recordings: 12.4 GB", fontSize = 11.sp, color = Color.Gray)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color.Gray))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Other: 67.4 GB", fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }
        }

        // 5. Presets Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF1E1E1E))
                .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Recording Quality Presets",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf("480P", "720P", "1080P", "1440P", "4K").forEach { res ->
                        val active = settings.resolution == res
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(40.dp))
                                .background(if (active) RedPrimary else Color.White.copy(alpha = 0.05f))
                                .clickable { viewModel.changeResolution(res) }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = res,
                                color = if (active) Color.White else Color.Gray,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // 6. Recent clips grid header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recent Clips",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                letterSpacing = 1.sp
            )
            TextButton(
                onClick = { viewModel.navigateTo("recordings") },
                contentPadding = PaddingValues(0.dp)
            ) {
                Text("VIEW ALL", color = RedPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        // 7. Recent clips cards
        if (recordings.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF1E1E1E))
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("No recordings yet. Tap Start Recording to begin!", fontSize = 12.sp, color = Color.Gray)
            }
        } else {
            recordings.take(2).forEach { rec ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF1E1E1E).copy(alpha = 0.5f))
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
                        .clickable { viewModel.activePlayingVideo.value = rec }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(80.dp)
                            .height(56.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF2A2A2A))
                            .drawBehind {
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))
                                    )
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Play icon",
                            tint = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(24.dp)
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(4.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.Black.copy(alpha = 0.6f))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = formatTimer(rec.duration / 1000),
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = rec.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Today • ${(rec.size / (1024 * 1024))} MB",
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                    }

                    IconButton(
                        onClick = { viewModel.deleteRecording(rec) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = Color.Gray,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

// --- ROW ITEM COMPONENTS ---
@Composable
fun RecordingItemRow(
    recording: Recording,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(RedPrimary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = RedPrimary)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = recording.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${formatTimer(recording.duration / 1000)} • ${(recording.size / (1024 * 1024))} MB",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }

            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
            }
        }
    }
}

// --- SUB-SCREEN VIEW: MY RECORDINGS & FILE GALLERIES ---
@Composable
fun RecordingsView(
    viewModel: ScreenRecorderViewModel,
    recordings: List<Recording>,
    screenshots: List<Screenshot>
) {
    var selectedTab by remember { mutableStateOf(0) } // 0 = Videos, 1 = Screenshots
    var query by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            placeholder = { Text("Search files...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            shape = RoundedCornerShape(16.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RedPrimary
            )
        )

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Transparent,
            contentColor = RedPrimary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = RedPrimary
                )
            }
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                Text("Screen Recordings (${recordings.size})", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
            }
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                Text("Screenshots (${screenshots.size})", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (selectedTab == 0) {
            // Videos tab
            val filteredRecs = recordings.filter { it.title.contains(query, ignoreCase = true) }
            if (filteredRecs.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No recordings matching search.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredRecs) { rec ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.activePlayingVideo.value = rec },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                        ) {
                            Column {
                                // simulated thumbnail display
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(130.dp)
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color.DarkGray, Color.Black)
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    // Simulated red waveform / video visualizer background
                                    Canvas(modifier = Modifier.fillMaxSize().alpha(0.3f)) {
                                        val barCount = 15
                                        val barWidth = size.width / (barCount * 2)
                                        for (i in 0 until barCount) {
                                            val barHeight = (40..100).random().dp.toPx()
                                            drawRect(
                                                color = RedPrimary,
                                                topLeft = Offset((i * 2 + 1) * barWidth, size.height - barHeight),
                                                size = androidx.compose.ui.geometry.Size(barWidth, barHeight)
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(CircleShape)
                                            .background(RedPrimary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                                    }

                                    // Duration tag
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(10.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color.Black.copy(alpha = 0.7f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(formatTimer(rec.duration / 1000), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(rec.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${(rec.size / (1024 * 1024))} MB • Screen RecordX", fontSize = 11.sp, color = Color.Gray)
                                    }

                                    IconButton(onClick = { viewModel.activeVideoToEdit.value = rec; viewModel.navigateTo("editor") }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit in editor", tint = RedPrimary)
                                    }

                                    IconButton(onClick = { viewModel.deleteRecording(rec) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Screenshots tab
            if (screenshots.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No captured screenshots yet.", color = Color.Gray)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(screenshots) { shot ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clickable { viewModel.activeScreenshotToEdit.value = shot },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                AsyncImage(
                                    model = shot.image_url,
                                    contentDescription = "captured screen",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )

                                // Dark overlay on bottom
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.BottomCenter)
                                        .background(Color.Black.copy(alpha = 0.5f))
                                        .padding(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Shot #${shot.id}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        IconButton(
                                            onClick = { viewModel.deleteScreenshot(shot) },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- SUB-SCREEN VIEW: VIDEO EDITOR ---
@Composable
fun VideoEditorView(viewModel: ScreenRecorderViewModel) {
    val activeVideoEdit by viewModel.activeVideoToEdit.collectAsState()
    val isEditorProcessed by viewModel.isEditorProcessed.collectAsState()
    
    val selectedFilter by viewModel.videoFilter.collectAsState()
    val speed by viewModel.videoSpeed.collectAsState()
    val watermark by viewModel.isWatermarked.collectAsState()

    var activeTrimStart by remember { mutableStateOf(0f) }
    var activeTrimEnd by remember { mutableStateOf(1f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("RecordX Core Video Studio", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))

        if (activeVideoEdit == null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.MovieFilter, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(50.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No Active Video Selected for Editing", fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { viewModel.navigateTo("recordings") },
                        colors = ButtonDefaults.buttonColors(containerColor = RedPrimary)
                    ) {
                        Text("Pick from Recordings")
                    }
                }
            }
        } else {
            val video = activeVideoEdit!!

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column {
                    // Video simulated Canvas displaying changes
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        // Drawing visual cue depending on selected filter!
                        val filterOverlayColor = when (selectedFilter) {
                            "HDR" -> Color.Cyan.copy(alpha = 0.15f)
                            "Cinematic" -> Color(0xFFE2A76F).copy(alpha = 0.2f)
                            "Gaming" -> Color.Magenta.copy(alpha = 0.15f)
                            "Vivid" -> Color.Red.copy(alpha = 0.15f)
                            "Vintage" -> Color(0xFFC19A6B).copy(alpha = 0.25f)
                            "Cool" -> Color.Blue.copy(alpha = 0.15f)
                            "Warm" -> Color.Yellow.copy(alpha = 0.12f)
                            "Black & White" -> Color.Transparent // handled by grayscaler
                            else -> Color.Transparent
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(filterOverlayColor)
                        )

                        Text(
                            text = "PREVIEW [${selectedFilter}]",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                                .background(Color.Black.copy(alpha = 0.6f))
                                .padding(4.dp)
                        )

                        if (watermark) {
                            Text(
                                text = "RecordX Pro",
                                color = Color.White.copy(alpha = 0.4f),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(8.dp)
                            )
                        }

                        Icon(Icons.Default.PlayCircleFilled, contentDescription = null, tint = Color.White, modifier = Modifier.size(60.dp))
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(video.title, fontWeight = FontWeight.Bold, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                        Spacer(modifier = Modifier.height(12.dp))

                        // Trim range slider
                        Text("Trim Range (Trim/Cut)", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        RangeSlider(
                            value = activeTrimStart..activeTrimEnd,
                            steps = 10,
                            onValueChange = { range ->
                                activeTrimStart = range.start
                                activeTrimEnd = range.endInclusive
                            },
                            valueRange = 0f..1f,
                            colors = SliderDefaults.colors(
                                activeTrackColor = RedPrimary,
                                inactiveTrackColor = Color.LightGray,
                                thumbColor = RedPrimary
                            )
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Start: ${(activeTrimStart * video.duration / 1000).toInt()}s", fontSize = 11.sp)
                            Text("End: ${(activeTrimEnd * video.duration / 1000).toInt()}s", fontSize = 11.sp)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Filters selections
                        Text("Apply Cinematic Filters", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Normal", "HDR", "Cinematic", "Gaming", "Vivid", "Vintage", "Cool", "Warm", "Black & White").forEach { filter ->
                                val active = selectedFilter == filter
                                FilterChip(
                                    selected = active,
                                    onClick = { viewModel.videoFilter.value = filter },
                                    label = { Text(filter) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RedPrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Speed controls
                        Text("Speed Adjustment multiplier (x)", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            listOf(0.5f, 1.0f, 1.5f, 2.0f, 3.0f).forEach { s ->
                                FilterChip(
                                    selected = speed == s,
                                    onClick = { viewModel.videoSpeed.value = s },
                                    label = { Text("${s}x") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RedPrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Added Watermark switch
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Add Watermark tag", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                                Text("Affix 'RecordX Pro' watermark in bottom left zone.", fontSize = 11.sp, color = Color.Gray)
                            }
                            Switch(
                                checked = watermark,
                                onCheckedChange = { viewModel.isWatermarked.value = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = RedPrimary, checkedTrackColor = RedPrimary.copy(alpha = 0.4f))
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Process saving buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = { viewModel.clearEditorSuccessfully() },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            Button(
                                onClick = { viewModel.processEditedVideo() },
                                colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                                modifier = Modifier.weight(1.5f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Save, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Save Video", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        if (isEditorProcessed) {
            AlertDialog(
                onDismissRequest = { viewModel.clearEditorSuccessfully() },
                title = { Text("Video Render Complete") },
                text = { Text("Your edited video has been compiled with filter annotations, trim factors and watermarks. Check 'My recordings'!", fontSize = 14.sp) },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.navigateTo("recordings")
                            viewModel.clearEditorSuccessfully()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RedPrimary)
                    ) {
                        Text("View Recordings")
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

// --- SUB-SCREEN VIEW: LIVE STREAMING ---
@Composable
fun LiveStreamingView(viewModel: ScreenRecorderViewModel) {
    val platform by viewModel.streamPlatform.collectAsState()
    val rtmpUrl by viewModel.streamRtmpUrl.collectAsState()
    val streamKey by viewModel.streamKey.collectAsState()
    val isStreaming by viewModel.isStreaming.collectAsState()
    val viewers by viewModel.streamViewerCount.collectAsState()
    val likes by viewModel.streamLikeCount.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Live RTMP Streaming Center", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text("Broadcast gameplay & guides to top streaming platforms instantly.", fontSize = 12.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Select Live Destination", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf("YouTube", "Twitch", "Facebook", "Custom RTMP").forEach { dest ->
                        val active = platform == dest
                        FilterChip(
                            selected = active,
                            onClick = {
                                viewModel.streamPlatform.value = dest
                                if (dest == "Custom RTMP") {
                                    viewModel.streamRtmpUrl.value = "rtmp://"
                                } else {
                                    viewModel.streamRtmpUrl.value = "rtmp://live.${dest.lowercase()}.com/app"
                                }
                            },
                            label = { Text(dest) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RedPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = rtmpUrl,
                    onValueChange = { viewModel.streamRtmpUrl.value = it },
                    label = { Text("Server RTMP Endpoint URL") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RedPrimary)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = streamKey,
                    onValueChange = { viewModel.streamKey.value = it },
                    label = { Text("Stream Key") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RedPrimary)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { viewModel.toggleStreaming() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isStreaming) Color.DarkGray else RedPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = if (isStreaming) Icons.Default.PortableWifiOff else Icons.Default.Tv,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isStreaming) "Stop Live Broadcast" else "Begin Live Streaming",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }

        if (isStreaming) {
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = RedPrimary.copy(alpha = 0.08f)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, RedPrimary)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Broadcast Statistics [LIVE]", color = RedPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Platform", fontSize = 12.sp, color = Color.Gray)
                            Text(platform, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("Viewers", fontSize = 12.sp, color = Color.Gray)
                            Text("$viewers", fontWeight = FontWeight.Bold, color = RedPrimary)
                        }
                        Column {
                            Text("Likes", fontSize = 12.sp, color = Color.Gray)
                            Text("$likes", fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("Bitrate", fontSize = 12.sp, color = Color.Gray)
                            Text("4,200 kbps", fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Live custom chat overlay simulator
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text("Live Chat Overlay Mockup", fontSize = 10.sp, color = RedPrimary, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("User_73: Insane gameplay bro! 🔥", fontSize = 11.sp, maxLines = 1)
                            Text("MobileKing: Record quality is crystal clear! 👌", fontSize = 11.sp, maxLines = 1)
                            Text("GamerPro_9: 60FPS setup is extremely smooth", fontSize = 11.sp, maxLines = 1)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

// --- SUB-SCREEN VIEW: AI ASSISTANT HUB ---
@Composable
fun AIHelperView(viewModel: ScreenRecorderViewModel) {
    val aiIsLoading by viewModel.aiIsLoading.collectAsState()
    val titles by viewModel.aiTitleSuggestions.collectAsState()
    val optimization by viewModel.aiOptimizationReport.collectAsState()
    val activeRes by viewModel.aiActiveResponse.collectAsState()

    var customInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("AI Recording Assistant Hub", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text("Leverage Google Gemini flash optimization models to enhance recordings.", fontSize = 12.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(16.dp))

        // Preset AI action cards
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Select Assistant Preset Tool", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { viewModel.generateAIVideoTitle("CoD Warzone Gameplay 1080P") },
                        colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Suggest Titles", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { viewModel.fetchAlOptimizationRecommendations() },
                        colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Tune Record", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { viewModel.applyAINoiseClean() },
                        colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Voice Clean", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Custom sandbox Prompter
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Ask AI Custom Questions", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = customInput,
                    onValueChange = { customInput = it },
                    placeholder = { Text("e.g. How do I record internal game sound without audio lagging?") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RedPrimary)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (customInput.isNotEmpty()) {
                            viewModel.askCustomAI(customInput)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                    modifier = Modifier.align(Alignment.End),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Inquire AI")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Display results output section
        if (aiIsLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = RedPrimary)
            }
        } else {
            if (titles.isNotEmpty() || optimization.isNotEmpty() || activeRes.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = RedPrimary.copy(alpha = 0.05f)),
                    border = BorderStroke(1.dp, RedPrimary.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = RedPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Gemini AI Report Response", fontWeight = FontWeight.Bold, color = RedPrimary)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (titles.isNotEmpty()) {
                            Text("Viral Suggested Video Titles:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(titles, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        if (optimization.isNotEmpty()) {
                            Text("Ideal Hardware tune profile:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(optimization, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        if (activeRes.isNotEmpty()) {
                            Text("Custom prompt solver:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(activeRes, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

// --- SUB-SCREEN VIEW: SETTINGS ---
@Composable
fun SettingsView(viewModel: ScreenRecorderViewModel, settings: Settings) {
    var showAppLockDialog by remember { mutableStateOf(false) }
    var pinValue by remember { mutableStateOf("") }
    var appLockOn by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("RecordX Config Presets", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))

        Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Video Quality Settings", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(16.dp))

                // Resolution
                Text("Resolution Selection", fontSize = 12.sp, color = Color.Gray)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(settings.resolution, fontWeight = FontWeight.Bold, color = RedPrimary)
                    Button(
                        onClick = {
                            val nextRes = when (settings.resolution) {
                                "480P" -> "720P"
                                "720P" -> "1080P"
                                "1080P" -> "1440P"
                                "1440P" -> "4K"
                                else -> "480P"
                            }
                            viewModel.changeResolution(nextRes)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RedPrimary)
                    ) {
                        Text("Cycle Res", fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // FPS selection
                Text("FPS (Frames Per Second)", fontSize = 12.sp, color = Color.Gray)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${settings.fps} FPS", fontWeight = FontWeight.Bold, color = RedPrimary)
                    Button(
                        onClick = {
                            val nextFps = when (settings.fps) {
                                24 -> 30
                                30 -> 60
                                60 -> 90
                                90 -> 120
                                else -> 24
                            }
                            viewModel.changeFps(nextFps)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RedPrimary)
                    ) {
                        Text("Cycle FPS", fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Audio Configuration", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(16.dp))

                listOf("Mute", "Microphone", "Internal Audio", "Internal + Microphone").forEach { source ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.changeAudioSource(source) }
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(source, fontWeight = if (settings.audio_source == source) FontWeight.Bold else FontWeight.Normal)
                        RadioButton(
                            selected = settings.audio_source == source,
                            onClick = { viewModel.changeAudioSource(source) },
                            colors = RadioButtonDefaults.colors(selectedColor = RedPrimary)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("App & Theme Settings", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(16.dp))

                listOf("Dark", "Light", "AMOLED").forEach { th ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.changeTheme(th) }
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(th, fontWeight = if (settings.theme == th) FontWeight.Bold else FontWeight.Normal)
                        RadioButton(
                            selected = settings.theme == th,
                            onClick = { viewModel.changeTheme(th) },
                            colors = RadioButtonDefaults.colors(selectedColor = RedPrimary)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Device Security Setup", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("App PIN Lock", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Require lock pin before accessing files.", fontSize = 11.sp, color = Color.Gray)
                    }
                    Switch(
                        checked = appLockOn,
                        onCheckedChange = {
                            if (it) {
                                showAppLockDialog = true
                            } else {
                                appLockOn = false
                            }
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = RedPrimary, checkedTrackColor = RedPrimary.copy(alpha = 0.4f))
                    )
                }
            }
        }

        if (showAppLockDialog) {
            AlertDialog(
                onDismissRequest = { showAppLockDialog = false },
                title = { Text("Set Security Numeric PIN") },
                text = {
                    OutlinedTextField(
                        value = pinValue,
                        onValueChange = { if (it.length <= 4) pinValue = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        label = { Text("Enter 4-digit PIN") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RedPrimary)
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (pinValue.length == 4) {
                                showAppLockDialog = false
                                appLockOn = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RedPrimary)
                    ) {
                        Text("Lock App")
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

// --- DRAGGABLE INTERACTIVE HOVER FLOATING WIDGET W/ SCREEN BUTTONS ---
@Composable
fun FloatingWidgetOverlay(
    viewModel: ScreenRecorderViewModel,
    recordingState: RecordState,
    duration: Long
) {
    var offsetX by remember { mutableStateOf(50f) }
    var offsetY by remember { mutableStateOf(450f) }
    var opacity by remember { mutableStateOf(0.9f) }
    var showExtendedControls by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "dotPulse")
    val dotAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "dotAlpha"
    )

    Box(
        modifier = Modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    offsetX += dragAmount.x
                    offsetY += dragAmount.y
                }
            }
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF161616).copy(alpha = opacity))
            .border(
                BorderStroke(
                    1.5.dp,
                    Brush.horizontalGradient(
                        listOf(RedPrimary, RedAccent.copy(alpha = 0.5f))
                    )
                ),
                RoundedCornerShape(24.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("floating_bubble"),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (showExtendedControls) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Small pulsating indicator first in controls
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .alpha(if (recordingState == RecordState.RECORDING) dotAlpha else 1f)
                            .clip(CircleShape)
                            .background(if (recordingState == RecordState.RECORDING) RedPrimary else Color(0xFF4CAF50))
                    )

                    // Record/Stop Button triggers
                    IconButton(
                        onClick = {
                            if (recordingState == RecordState.IDLE) {
                                viewModel.startCountdown()
                            } else {
                                viewModel.stopRecording()
                            }
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(RedPrimary.copy(alpha = 0.15f))
                    ) {
                        Icon(
                            imageVector = if (recordingState == RecordState.RECORDING) Icons.Default.Stop else Icons.Default.FiberManualRecord,
                            contentDescription = "Trigger floating recording",
                            tint = RedPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Pause/Resume actions
                    if (recordingState == RecordState.RECORDING) {
                        IconButton(
                            onClick = { viewModel.pauseRecording() },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.05f))
                        ) {
                            Icon(Icons.Default.Pause, contentDescription = "Pause", tint = Color.White)
                        }
                    } else if (recordingState == RecordState.PAUSED) {
                        IconButton(
                            onClick = { viewModel.resumeRecording() },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.05f))
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Resume", tint = Color.Green)
                        }
                    }

                    // Instant Screenshot capture button
                    IconButton(
                        onClick = { viewModel.captureInstantScreenshot() },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.05f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = "Capture Instant screenshot",
                            tint = Color.LightGray,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Opacity controller quick button
                    IconButton(
                        onClick = { opacity = if (opacity >= 0.9f) 0.45f else 0.9f },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.05f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Opacity,
                            contentDescription = "Opacity Controller",
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Divider separator
                    Box(modifier = Modifier.width(1.dp).height(20.dp).background(Color.White.copy(alpha = 0.15f)))

                    // Close/Hide entire floating widget button
                    IconButton(
                        onClick = { viewModel.showFloatingWidget.value = false },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.05f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Floating Toolbar",
                            tint = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Collapse controls button
                    IconButton(
                        onClick = { showExtendedControls = false },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Collapse", tint = Color.White)
                    }
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Small pulsating dot
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .alpha(if (recordingState == RecordState.RECORDING) dotAlpha else 1f)
                            .clip(CircleShape)
                            .background(if (recordingState == RecordState.RECORDING) RedPrimary else Color(0xFF4CAF50))
                    )

                    if (recordingState == RecordState.RECORDING) {
                        Text(
                            text = formatTimer(duration),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 0.5.sp
                        )
                    } else {
                        Text(
                            text = "RecordX Pro",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.2.sp
                        )
                    }

                    // Separation line
                    Box(modifier = Modifier.width(1.dp).height(14.dp).background(Color.White.copy(alpha = 0.15f)))

                    // Tap to expand button
                    IconButton(
                        onClick = { showExtendedControls = true },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Expand controls",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

// --- DRAGGABLE INTERACTIVE FACECAM OVERLAY CAMERA WINDOW ---
@Composable
fun FacecamOverlay(viewModel: ScreenRecorderViewModel) {
    var offsetX by remember { mutableStateOf(200f) }
    var offsetY by remember { mutableStateOf(150f) }

    val shapeType by viewModel.facecamShape.collectAsState()
    val opacity by viewModel.facecamOpacity.collectAsState()

    val facecamShape = if (shapeType == "Circular") CircleShape else RoundedCornerShape(12.dp)

    Box(
        modifier = Modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    offsetX += dragAmount.x
                    offsetY += dragAmount.y
                }
            }
            .size(110.dp)
            .clip(facecamShape)
            .background(Color.DarkGray.copy(alpha = opacity))
            .border(BorderStroke(2.dp, RedPrimary), facecamShape)
            .testTag("facecam_widget_bubble"),
        contentAlignment = Alignment.Center
    ) {
        // Simulated Camera feed image (cool custom user facial/avatar graphics)
        AsyncImage(
            model = "https://picsum.photos/id/64/200/200",
            contentDescription = "Simulated Front camera overlay",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Custom indicator
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .size(8.dp)
                .clip(CircleShape)
                .background(Color.Red)
        )

        // Drag handle text clue
        Text(
            text = "Camera On",
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .background(Color.Black.copy(alpha = 0.6f))
                .padding(horizontal = 4.dp)
        )
    }
}

// --- RECORDING LAUNCH COUNTDOWN SCREEN ---
@Composable
fun CountdownOverlay(count: Int) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.82f))
            .testTag("countdown_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$count",
                fontSize = 110.sp,
                fontWeight = FontWeight.Black,
                color = RedPrimary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Preparing high-quality video projection stream...",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}

// --- DETAILED VIDEO PLAYER VIEW OVERLAY DIALOG ---
@Composable
fun ActiveVideoPlayerDialog(viewModel: ScreenRecorderViewModel) {
    val playingVideo by viewModel.activePlayingVideo.collectAsState()
    if (playingVideo != null) {
        val video = playingVideo!!
        var isPlaying by remember { mutableStateOf(true) }
        var playRate by remember { mutableStateOf(1f) }
        var speedMenuExpanded by remember { mutableStateOf(false) }

        Dialog(
            onDismissRequest = { viewModel.activePlayingVideo.value = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color.Black
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Simulated Player background stream with animated sliders representation
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Top HUD Actions
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { viewModel.activePlayingVideo.value = null }) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "back", tint = Color.White)
                            }

                            Text(
                                text = video.title,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
                                textAlign = TextAlign.Center
                            )

                            IconButton(onClick = { /* Simulated pip */ }) {
                                Icon(Icons.Default.PictureInPicture, contentDescription = "PiP", tint = Color.White)
                            }
                        }

                        // Huge central Play toggle
                        IconButton(
                            onClick = { isPlaying = !isPlaying },
                            modifier = Modifier.size(80.dp)
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.PauseCircleFilled else Icons.Default.PlayCircleFilled,
                                contentDescription = "Play Control",
                                tint = RedPrimary,
                                modifier = Modifier.size(80.dp)
                            )
                        }

                        // Bottom controllers HUD
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                        ) {
                            // Video timeline scrubber
                            var seekPosition by remember { mutableStateOf(0.4f) }
                            Slider(
                                value = seekPosition,
                                onValueChange = { seekPosition = it },
                                colors = SliderDefaults.colors(
                                    thumbColor = RedPrimary,
                                    activeTrackColor = RedPrimary
                                )
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                val elapsedSecs = (video.duration * seekPosition / 1000).toLong()
                                Text(formatTimer(elapsedSecs), color = Color.White, fontSize = 12.sp)
                                Text(formatTimer(video.duration / 1000), color = Color.White, fontSize = 12.sp)
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { /* Back 10s */ }) {
                                    Icon(Icons.Default.Replay10, contentDescription = "Seek minus", tint = Color.White)
                                }

                                TextButton(onClick = { speedMenuExpanded = true }) {
                                    Text("Speed: ${playRate}x", color = Color.White, fontWeight = FontWeight.Bold)
                                }

                                DropdownMenu(
                                    expanded = speedMenuExpanded,
                                    onDismissRequest = { speedMenuExpanded = false }
                                ) {
                                    listOf(0.5f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { rt ->
                                        DropdownMenuItem(
                                            text = { Text("${rt}x") },
                                            onClick = {
                                                playRate = rt
                                                speedMenuExpanded = false
                                            }
                                        )
                                    }
                                }

                                IconButton(onClick = { /* Forward 10s */ }) {
                                    Icon(Icons.Default.Forward10, contentDescription = "Seek plus", tint = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- SCREENSHOT EDITOR WITH DRAWING CANVAS, TEXT, ARROW, BLUR OPTIONS ---
@Composable
fun ActiveScreenshotEditorDialog(viewModel: ScreenRecorderViewModel) {
    val editTarget by viewModel.activeScreenshotToEdit.collectAsState()
    if (editTarget != null) {
        val shot = editTarget!!
        var brushColor by remember { mutableStateOf(Color.Red) }
        var drawLinesStateByCoordinates = remember { mutableStateListOf<Offset>() }
        
        var showDrawingOverlay by remember { mutableStateOf(true) }
        var showTextOverlay by remember { mutableStateOf(false) }

        var addedAnnotationText by remember { mutableStateOf("") }
        val editSuccess by viewModel.editedScreenshotSuccess.collectAsState()

        Dialog(
            onDismissRequest = { viewModel.clearScreenshotEditSuccessfully() },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header Studio HUD
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .statusBarsPadding(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { viewModel.clearScreenshotEditSuccessfully() }) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onBackground)
                        }

                        Text("Screen Markup Editor", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                        Button(
                            onClick = {
                                viewModel.editAndSaveScreenshot("https://picsum.photos/id/${(100..200).random()}/800/1600")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RedPrimary)
                        ) {
                            Text("Done", fontWeight = FontWeight.Bold)
                        }
                    }

                    // Main Image Canvas representing edit states
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = shot.image_url,
                            contentDescription = "annotated source",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Interactive draw paint overlay
                        if (showDrawingOverlay) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .pointerInput(Unit) {
                                        detectDragGestures { change, dragAmount ->
                                            change.consume()
                                            drawLinesStateByCoordinates.add(change.position)
                                        }
                                    }
                            ) {
                                drawLinesStateByCoordinates.forEach { pt ->
                                    drawCircle(
                                        color = brushColor,
                                        radius = 6f,
                                        center = pt
                                    )
                                }
                            }
                        }

                        // Simulated blur banner / crop borders
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(240.dp)
                                .border(BorderStroke(2.dp, Color.White), RoundedCornerShape(2.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .background(Color.Black.copy(alpha = 0.5f))
                                    .padding(4.dp)
                            ) {
                                Text("CROP AREA", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Added overlay text display
                        if (addedAnnotationText.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .offset(y = 120.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Yellow)
                                    .padding(8.dp)
                            ) {
                                Text(addedAnnotationText, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }
                    }

                    // Bottom Markup toolkit toolbar
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .navigationBarsPadding(),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                IconButton(onClick = { showDrawingOverlay = !showDrawingOverlay; showTextOverlay = false }) {
                                    Icon(Icons.Default.Brush, contentDescription = "Draw", tint = if (showDrawingOverlay) RedPrimary else Color.Gray)
                                }

                                IconButton(onClick = { showTextOverlay = !showTextOverlay; showDrawingOverlay = false }) {
                                    Icon(Icons.Default.TextFields, contentDescription = "Text Annotation", tint = if (showTextOverlay) RedPrimary else Color.Gray)
                                }

                                IconButton(onClick = {
                                    brushColor = if (brushColor == Color.Red) Color.Yellow else Color.Red
                                }) {
                                    Icon(Icons.Default.Palette, contentDescription = "Color Select", tint = brushColor)
                                }

                                IconButton(onClick = { drawLinesStateByCoordinates.clear(); addedAnnotationText = "" }) {
                                    Icon(Icons.Default.DeleteSweep, contentDescription = "Clear All markup", tint = Color.Gray)
                                }
                            }

                            if (showTextOverlay) {
                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedTextField(
                                    value = addedAnnotationText,
                                    onValueChange = { addedAnnotationText = it },
                                    label = { Text("Annotation Text") },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RedPrimary)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (editSuccess) {
            AlertDialog(
                onDismissRequest = { viewModel.clearScreenshotEditSuccessfully() },
                title = { Text("Annotations Saved") },
                text = { Text("Your cropped, annotated screenshot has been added back to your file catalogs.", fontSize = 14.sp) },
                confirmButton = {
                    Button(
                        onClick = { viewModel.clearScreenshotEditSuccessfully() },
                        colors = ButtonDefaults.buttonColors(containerColor = RedPrimary)
                    ) {
                        Text("Awesome")
                    }
                }
            )
        }
    }
}

// --- HELPER TIME PARSER ---
fun formatTimer(seconds: Long): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return String.format("%02d:%02d", mins, secs)
}
