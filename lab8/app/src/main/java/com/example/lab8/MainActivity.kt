package com.example.lab8

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lab8.ui.theme.Lab8Theme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private var mediaPlayer: MediaPlayer? = null
    private var stopwatchService: StopwatchService? = null
    private var isBound = false

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as StopwatchService.StopwatchBinder
            stopwatchService = binder.getService()
            isBound = true
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            isBound = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Start and bind to stopwatch service
        val serviceIntent = Intent(this, StopwatchService::class.java)
        startService(serviceIntent)
        bindService(serviceIntent, connection, Context.BIND_AUTO_CREATE)

        enableEdgeToEdge()
        setContent {
            Lab8Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(
                        modifier = Modifier.padding(innerPadding),
                        getStopwatchService = { stopwatchService }
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        if (isBound) {
            unbindService(connection)
            isBound = false
        }
    }
}

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    getStopwatchService: () -> StopwatchService?
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = "Lab 8 - Services Demo",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // MP3 Player Section
        MP3PlayerCard()

        // Stopwatch Section
        StopwatchCard(getStopwatchService = getStopwatchService)
    }
}

@Composable
fun MP3PlayerCard() {
    val context = LocalContext.current
    var isPlaying by remember { mutableStateOf(false) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var fileName by remember { mutableStateOf("No file selected") }
    var currentPosition by remember { mutableIntStateOf(0) }
    var duration by remember { mutableIntStateOf(0) }

    // File picker launcher - use OpenDocument for better file access
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            selectedUri = it
            // Get file name from URI
            fileName = it.lastPathSegment?.substringAfterLast("/") ?: "Unknown file"
            // Release old player if exists
            mediaPlayer?.release()
            mediaPlayer = null
            isPlaying = false
            currentPosition = 0
            duration = 0
        }
    }

    // Update progress periodically
    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            mediaPlayer?.let { player ->
                currentPosition = player.currentPosition
                duration = player.duration
            }
            delay(500)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer?.release()
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🎵 MP3 Player",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            // File selection button
            OutlinedButton(
                onClick = { filePickerLauncher.launch(arrayOf("audio/*")) }
            ) {
                Text("Choose MP3 File")
            }

            Spacer(modifier = Modifier.height(8.dp))

            // File name display
            Text(
                text = fileName,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (isPlaying) "▶ Now Playing..." else if (selectedUri != null) "⏸ Paused" else "Select a file",
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Progress bar
            if (duration > 0) {
                LinearProgressIndicator(
                    progress = { currentPosition.toFloat() / duration.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Time display: current / total
                Text(
                    text = "${formatMillis(currentPosition)} / ${formatMillis(duration)}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        if (mediaPlayer == null && selectedUri != null) {
                            mediaPlayer = MediaPlayer().apply {
                                setDataSource(context, selectedUri!!)
                                prepare()
                                setOnCompletionListener {
                                    isPlaying = false
                                    currentPosition = 0
                                }
                            }
                            duration = mediaPlayer?.duration ?: 0
                        }
                        mediaPlayer?.start()
                        isPlaying = true
                    },
                    enabled = !isPlaying && selectedUri != null
                ) {
                    Text("Play")
                }

                Button(
                    onClick = {
                        mediaPlayer?.pause()
                        isPlaying = false
                    },
                    enabled = isPlaying
                ) {
                    Text("Pause")
                }

                Button(
                    onClick = {
                        mediaPlayer?.stop()
                        mediaPlayer?.release()
                        mediaPlayer = null
                        isPlaying = false
                        currentPosition = 0
                        duration = 0
                    },
                    enabled = mediaPlayer != null
                ) {
                    Text("Stop")
                }
            }
        }
    }
}

// Format milliseconds to mm:ss
fun formatMillis(millis: Int): String {
    val totalSeconds = millis / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d", minutes, seconds)
}

@Composable
fun StopwatchCard(getStopwatchService: () -> StopwatchService?) {
    var seconds by remember { mutableIntStateOf(0) }
    var isRunning by remember { mutableStateOf(false) }

    // Update listener when service is available
    DisposableEffect(Unit) {
        val service = getStopwatchService()
        service?.setOnTickListener { newSeconds ->
            seconds = newSeconds
        }
        seconds = service?.getSeconds() ?: 0
        isRunning = service?.isRunning() ?: false

        onDispose { }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "⏱️ Stopwatch Service",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Time display
            Text(
                text = formatTime(seconds),
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = {
                        getStopwatchService()?.let { service ->
                            service.setOnTickListener { newSeconds ->
                                seconds = newSeconds
                            }
                            service.start()
                            isRunning = true
                        }
                    },
                    enabled = !isRunning
                ) {
                    Text("Start")
                }

                Button(
                    onClick = {
                        getStopwatchService()?.stop()
                        isRunning = false
                    },
                    enabled = isRunning
                ) {
                    Text("Stop")
                }

                Button(
                    onClick = {
                        getStopwatchService()?.reset()
                        isRunning = false
                        seconds = 0
                    }
                ) {
                    Text("Reset")
                }
            }
        }
    }
}

fun formatTime(totalSeconds: Int): String {
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val secs = totalSeconds % 60
    return String.format("%02d:%02d:%02d", hours, minutes, secs)
}


