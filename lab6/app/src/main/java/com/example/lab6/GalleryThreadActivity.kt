package com.example.lab6

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lab6.ui.theme.Lab6Theme

/**
 * Gallery Activity using Thread
 * Displays images automatically in a slideshow fashion
 */
class GalleryThreadActivity : ComponentActivity() {

    private val myItems = listOf(
        ImageData(R.drawable.img9, "Nine"),
        ImageData(R.drawable.img8, "Eight"),
        ImageData(R.drawable.img7, "Seven"),
        ImageData(R.drawable.img6, "Six"),
        ImageData(R.drawable.img5, "Five"),
        ImageData(R.drawable.img4, "Four"),
        ImageData(R.drawable.img3, "Three"),
        ImageData(R.drawable.img2, "Two"),
        ImageData(R.drawable.img1, "One"),
        ImageData(R.drawable.img0, "Zero"),
        ImageData(R.drawable.joker, "E N D")
    )

    private var galleryThread: Thread? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Lab6Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    GalleryThreadScreen()
                }
            }
        }
    }

    @Composable
    fun GalleryThreadScreen() {
        var currentIndex by remember { mutableStateOf(0) }
        var isRunning by remember { mutableStateOf(false) }

        // Start/Stop thread effect
        LaunchedEffect(isRunning) {
            if (isRunning) {
                galleryThread = Thread {
                    try {
                        while (currentIndex < myItems.size && !Thread.currentThread().isInterrupted) {
                            Thread.sleep(1000) // Wait 1 second

                            // Update UI on main thread using runOnUiThread equivalent
                            runOnUiThread {
                                if (currentIndex < myItems.size - 1) {
                                    currentIndex++
                                } else {
                                    isRunning = false
                                }
                            }
                        }
                    } catch (e: InterruptedException) {
                        e.printStackTrace()
                    }
                }.apply { start() }
            } else {
                galleryThread?.interrupt()
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Title
            Text(
                text = "Gallery with Thread",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Image name/description
            Text(
                text = myItems[currentIndex].description,
                fontSize = 30.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )

            // Image display
            Image(
                painter = painterResource(id = myItems[currentIndex].imageRes),
                contentDescription = myItems[currentIndex].description,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .padding(16.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Control buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = {
                        isRunning = true
                        currentIndex = 0
                    },
                    enabled = !isRunning
                ) {
                    Text("Start")
                }

                Button(
                    onClick = {
                        isRunning = false
                    },
                    enabled = isRunning,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Stop")
                }

                Button(
                    onClick = {
                        currentIndex = 0
                        isRunning = false
                    }
                ) {
                    Text("Reset")
                }
            }

            // Progress indicator
            if (isRunning) {
                Spacer(modifier = Modifier.height(16.dp))
                LinearProgressIndicator(
                    progress = (currentIndex + 1).toFloat() / myItems.size,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp)
                )
                Text(
                    text = "${currentIndex + 1} / ${myItems.size}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        galleryThread?.interrupt()
    }
}

