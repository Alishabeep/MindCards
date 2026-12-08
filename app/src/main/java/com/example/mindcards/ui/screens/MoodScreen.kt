package com.example.mindcards.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mindcards.data.model.Mood
import com.example.mindcards.viewmodel.MoodViewModel

private val moodOptions = listOf(
    "Happy" to "😊",
    "Excited" to "🤩",
    "Calm" to "😌",
    "Tired" to "😴",
    "Sad" to "😢",
    "Stressed" to "😣"
)

@Composable
fun MoodTrackerScreen(
    moodViewModel: MoodViewModel = viewModel()
) {
    val moods by moodViewModel.moods.collectAsState()

    var selectedMood by remember { mutableStateOf("Happy") }
    var note by remember { mutableStateOf("") }

    val todayMood = moods.firstOrNull {
        it.date == java.text.SimpleDateFormat(
            "yyyy-MM-dd",
            java.util.Locale.getDefault()
        ).format(java.util.Date())
    }

    LaunchedEffect(todayMood) {
        if (todayMood != null) {
            selectedMood = todayMood.mood
            note = todayMood.note
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = "Mood Tracker",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = "How are you feeling today?",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(24.dp))

        Text(
            text = "Choose your mood",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(14.dp))

        moodOptions.chunked(3).forEach { rowMoods ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowMoods.forEach { (name, emoji) ->
                    val isSelected = selectedMood == name

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(100.dp),
                        onClick = {
                            selectedMood = name
                        },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            }
                        ),
                        border = if (isSelected) {
                            androidx.compose.foundation.BorderStroke(
                                2.dp,
                                MaterialTheme.colorScheme.primary
                            )
                        } else null
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(emoji, style = MaterialTheme.typography.headlineMedium)
                            Spacer(Modifier.height(5.dp))
                            Text(name, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Add a note (optional)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Write about your day...")
            },
            minLines = 3
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                moodViewModel.saveMood(selectedMood, note)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Today's Mood")
        }

        Spacer(Modifier.height(28.dp))

        Text(
            text = "Mood History",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        if (moods.isEmpty()) {
            Text(
                text = "Your mood history will appear here.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(moods, key = { it.id }) { mood ->
                    MoodHistoryCard(
                        mood = mood,
                        onDelete = {
                            moodViewModel.deleteMood(mood)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MoodHistoryCard(
    mood: Mood,
    onDelete: () -> Unit
) {
    val emoji = moodOptions.firstOrNull {
        it.first == mood.mood
    }?.second ?: "🙂"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = emoji,
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mood.mood,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = mood.date,
                    style = MaterialTheme.typography.bodySmall
                )
                if (mood.note.isNotBlank()) {
                    Text(
                        text = mood.note,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            TextButton(onClick = onDelete) {
                Text(
                    "Delete",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}