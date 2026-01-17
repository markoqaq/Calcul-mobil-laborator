package com.example.myapplication

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.MyApplicationTheme

class DetailsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val description = intent.getStringExtra("DESCRIPTION") ?: ""
        val imageId = intent.getIntExtra("IMAGE_ID", -1)

        setContent {
            MyApplicationTheme {
                DetailsScreen(
                    initialDescription = description,
                    onSave = { newDescription ->
                        if (imageId != -1) {
                            ImagesRepository.updateDescription(imageId, newDescription)
                        }
                        val resultIntent = Intent()
                        resultIntent.putExtra("UPDATED_DESCRIPTION", newDescription)
                        resultIntent.putExtra("IMAGE_ID", imageId)
                        setResult(Activity.RESULT_OK, resultIntent)
                        finish()
                    },
                    onBack = { finish() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(
    initialDescription: String,
    onSave: (String) -> Unit,
    onBack: () -> Unit
) {
    var description by remember { mutableStateOf(initialDescription) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Description") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text("←", style = MaterialTheme.typography.headlineMedium)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Edit the description below:",
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                maxLines = 10
            )

            Button(
                onClick = { onSave(description) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save and Go Back")
            }
        }
    }
}

