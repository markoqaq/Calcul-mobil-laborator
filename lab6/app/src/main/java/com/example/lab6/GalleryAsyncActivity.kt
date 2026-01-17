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
import kotlinx.coroutines.*

/**
 * Gallery Activity using AsyncTask (Kotlin Coroutines)
 * AsyncTask is deprecated, so we use Coroutines as modern replacement
 * This provides the same functionality: doInBackground, onProgressUpdate, onPostExecute
 */
class GalleryAsyncActivity : ComponentActivity() {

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Lab6Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    GalleryAsyncScreen()
                }
            }
        }
    }

    @Composable
    fun GalleryAsyncScreen() {
        var currentIndex by remember { mutableStateOf(0) }
        var isRunning by remember { mutableStateOf(false) }
        var progress by remember { mutableStateOf(0f) }
        val coroutineScope = rememberCoroutineScope()
        var currentJob by remember { mutableStateOf<Job?>(null) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Title
            Text(
                text = "Gallery with AsyncTask (Coroutines)",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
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
                        progress = 0f

                        // AsyncTask equivalent using Coroutines
                        currentJob = coroutineScope.launch {
                            // onPreExecute equivalent
                            withContext(Dispatchers.Main) {
                                // Already on main thread
                            }

                            // doInBackground equivalent
                            withContext(Dispatchers.IO) {
                                for (i in 0 until myItems.size) {
                                    if (!isActive) break

                                    delay(1000) // Wait 1 second

                                    // onProgressUpdate equivalent
                                    withContext(Dispatchers.Main) {
                                        currentIndex = i
                                        progress = (i + 1).toFloat() / myItems.size
                                    }
                                }
                            }

                            // onPostExecute equivalent
                            withContext(Dispatchers.Main) {
                                isRunning = false
                            }
                        }
                    },
                    enabled = !isRunning
                ) {
                    Text("Start")
                }

                Button(
                    onClick = {
                        currentJob?.cancel()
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
                        currentJob?.cancel()
                        currentIndex = 0
                        progress = 0f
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
                    progress = progress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp)
                )
                Text(
                    text = "${currentIndex + 1} / ${myItems.size}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Using Coroutines (AsyncTask replacement)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
    }
}

