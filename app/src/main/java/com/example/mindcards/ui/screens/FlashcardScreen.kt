
package com.example.mindcards.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Blue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mindcards.sensor.ShakeDetector
import com.example.mindcards.viewmodel.FlashcardViewModel

@Composable
fun FlashcardScreen(
    flashcardViewModel: FlashcardViewModel = viewModel()
) {
    val cards by flashcardViewModel.flashcards.collectAsState()
    val currentIndex by flashcardViewModel.currentIndex.collectAsState()

    var isFlipped by remember {
        mutableStateOf(false)
    }

    val context = LocalContext.current

    // Shake Sensor
    DisposableEffect(flashcardViewModel) {
        val detector = ShakeDetector(context) {
            flashcardViewModel.nextCard()
        }

        detector.start()

        onDispose {
            detector.stop()
        }
    }

    // Reset posisi kartu ketika berganti
    LaunchedEffect(currentIndex) {
        isFlipped = false
    }

    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(500),
        label = "Card Flip"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        // Header
        Column {
            Text(
                text = "Flashcards",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Learn something new today!",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Category
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "日本語",
                    color = MaterialTheme.colorScheme.primaryContainer,                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Hiragana",
                    color = MaterialTheme.colorScheme.primaryContainer,
                )
            }
        }

        if (cards.isNotEmpty()) {

            // Card Counter
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Card ${currentIndex + 1}",
                    fontWeight = FontWeight.Bold
                )

                Text("${cards.size} Cards")
            }

            LinearProgressIndicator(
                progress = {
                    (currentIndex + 1).toFloat() / cards.size
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Flashcard
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clickable {
                        isFlipped = !isFlipped
                    }
                    .graphicsLayer {
                        rotationY = rotation
                        cameraDistance = 12 * density
                    },
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isFlipped) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.primary
                    }                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 8.dp
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = if (isFlipped)
                                "ANSWER"
                            else "QUESTION",
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(
                            modifier = Modifier.height(30.dp)
                        )

                        Text(
                            text = if (isFlipped)
                                cards[currentIndex].answer
                            else cards[currentIndex].question,
                            color = Color.White,
                            fontSize = if (isFlipped) 42.sp else 76.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer {
                                    if (isFlipped) {
                                        rotationY = 180f
                                    }
                                }
                        )

                        if (isFlipped) {
                            Spacer(
                                modifier = Modifier.height(16.dp)
                            )

                            Text(
                                text = cards[currentIndex].explanation,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer {
                                        rotationY = 180f
                                    }
                            )
                        }

                        Spacer(
                            modifier = Modifier.height(35.dp)
                        )

                        Text(
                            text = "Tap to flip card",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 13.sp,
                            modifier = Modifier.graphicsLayer {
                                if (isFlipped) {
                                    rotationY = 180f
                                }
                            }
                        )
                    }
                }
            }

            // Navigation Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        flashcardViewModel.previousCard()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Previous"
                    )

                    Spacer(Modifier.width(6.dp))

                    Text("Previous")
                }

                Button(
                    onClick = {
                        flashcardViewModel.nextCard()
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Next")

                    Spacer(Modifier.width(6.dp))

                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Next"
                    )
                }
            }

            // Shuffle
            OutlinedButton(
                onClick = {
                    flashcardViewModel.shuffleCards()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Default.Shuffle,
                    contentDescription = "Shuffle"
                )

                Spacer(Modifier.width(8.dp))

                Text("Shuffle Cards")
            }

        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No flashcards available")
            }
        }
    }
}

