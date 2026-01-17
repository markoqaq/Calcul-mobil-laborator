package com.example.lab6

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.lab6.ui.theme.Lab6Theme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivityAsync : ComponentActivity() {

    private val imageList = listOf(
        ImageData(R.drawable.img0, "Image 0 - Description for first image"),
        ImageData(R.drawable.img1, "Image 1 - Description for second image"),
        ImageData(R.drawable.img2, "Image 2 - Description for third image"),
        ImageData(R.drawable.img3, "Image 3 - Description for fourth image"),
        ImageData(R.drawable.img4, "Image 4 - Description for fifth image")
    )

    private var currentDescriptions = mutableMapOf<Int, String>()

    private val detailsLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val newDescription = result.data?.getStringExtra("description")
            val position = result.data?.getIntExtra("position", -1) ?: -1
            if (position != -1 && newDescription != null) {
                currentDescriptions[position] = newDescription
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize descriptions
        imageList.forEachIndexed { index, imageData ->
            currentDescriptions[index] = imageData.description
        }

        setContent {
            Lab6Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ImageGalleryScreenAsync()
                }
            }
        }
    }

    @Composable
    fun ImageGalleryScreenAsync() {
        var currentIndex by remember { mutableStateOf(0) }
        var currentDescription by remember { mutableStateOf(currentDescriptions[0] ?: imageList[0].description) }
        var isLoading by remember { mutableStateOf(false) }
        val coroutineScope = rememberCoroutineScope()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Image and description fragment
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator()
                    Text(
                        text = "Loading with Coroutines (AsyncTask replacement)...",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                } else {
                    Image(
                        painter = painterResource(id = imageList[currentIndex].imageRes),
                        contentDescription = currentDescription,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        contentScale = ContentScale.Fit
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = currentDescription,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // Buttons at the bottom
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            isLoading = true
                            // Simulate background work (like AsyncTask doInBackground)
                            val newIndex = withContext(Dispatchers.IO) {
                                delay(500) // Simulate loading
                                if (currentIndex > 0) currentIndex - 1 else imageList.size - 1
                            }
                            // Update UI (like AsyncTask onPostExecute)
                            currentIndex = newIndex
                            currentDescription = currentDescriptions[newIndex] ?: imageList[newIndex].description
                            isLoading = false
                        }
                    },
                    enabled = !isLoading
                ) {
                    Text("Prev")
                }

                Button(
                    onClick = {
                        val intent = Intent(this@MainActivityAsync, DetailsActivity::class.java).apply {
                            putExtra("description", currentDescription)
                            putExtra("position", currentIndex)
                        }
                        detailsLauncher.launch(intent)
                    },
                    enabled = !isLoading
                ) {
                    Text("Details")
                }

                Button(
                    onClick = {
                        coroutineScope.launch {
                            isLoading = true
                            // Simulate background work (like AsyncTask doInBackground)
                            val newIndex = withContext(Dispatchers.IO) {
                                delay(500) // Simulate loading
                                if (currentIndex < imageList.size - 1) currentIndex + 1 else 0
                            }
                            // Update UI (like AsyncTask onPostExecute)
                            currentIndex = newIndex
                            currentDescription = currentDescriptions[newIndex] ?: imageList[newIndex].description
                            isLoading = false
                        }
                    },
                    enabled = !isLoading
                ) {
                    Text("Next")
                }
            }
        }
    }
}

