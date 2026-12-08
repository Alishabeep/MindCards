package com.example.mindcards

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import com.example.mindcards.sensor.GyroscopeManager
import com.example.mindcards.sensor.ShakeDetector
import com.example.mindcards.ui.screens.FlashcardScreen
import com.example.mindcards.ui.screens.MaterialManagerScreen
import com.example.mindcards.ui.screens.MoodTrackerScreen
import com.example.mindcards.ui.screens.NotesScreen
import com.example.mindcards.ui.screens.QuizScreen
import com.example.mindcards.ui.screens.SettingsScreen
import com.example.mindcards.ui.theme.MindCardsTheme

private val Purple = Color(0xFF7956D8)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MindCardsApp()
        }
    }
}

@Composable
fun MindCardsApp() {
    val context = LocalContext.current

    val preferences = remember {
        context.getSharedPreferences("mindcards_settings", Context.MODE_PRIVATE)
    }

    var selectedTab by remember {
        mutableIntStateOf(0)
    }

    var showMaterials by remember {
        mutableStateOf(false)
    }

    var themeMode by remember {
        mutableStateOf(
            preferences.getString("theme_mode", "System") ?: "System"
        )
    }

    var colorTheme by remember {
        mutableStateOf(
            preferences.getString("color_theme", "Purple") ?: "Purple"
        )
    }

    val darkTheme = when (themeMode) {
        "Dark" -> true
        "Light" -> false
        else -> isSystemInDarkTheme()
    }

    MindCardsTheme(
        darkTheme = darkTheme,
        dynamicColor = false,
        themeColor = colorTheme
    ) {
        Scaffold(
            bottomBar = {
                if (!showMaterials) {
                    NavigationBar {
                        val items = listOf(
                            "Home",
                            "Cards",
                            "Games",
                            "Notes",
                            "Mood",
                            "Settings"
                        )

                        val icons = listOf(
                            Icons.Default.Home,
                            Icons.Default.Style,
                            Icons.Default.SportsEsports,
                            Icons.Default.EditNote,
                            Icons.Default.Mood,
                            Icons.Default.Settings
                        )

                        items.forEachIndexed { index, item ->
                            NavigationBarItem(
                                selected = selectedTab == index,
                                onClick = {
                                    selectedTab = index
                                },
                                icon = {
                                    Icon(
                                        icons[index],
                                        contentDescription = item
                                    )
                                },
                                label = {
                                    Text(item)
                                }
                            )
                        }
                    }
                }
            }
        ) { padding ->

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                if (showMaterials) {
                    MaterialManagerScreen(
                        onBack = {
                            showMaterials = false
                        }
                    )
                } else {
                    when (selectedTab) {
                        0 -> HomeScreen(
                            onManageMaterials = {
                                showMaterials = true
                            }
                        )

                        1 -> FlashcardScreen()

                        2 -> QuizScreen()

                        3 -> NotesScreen()

                        4 -> MoodTrackerScreen()

                        5 -> SettingsScreen(
                            themeMode = themeMode,
                            colorTheme = colorTheme,
                            onThemeChange = { newTheme ->
                                themeMode = newTheme
                                preferences.edit {
                                    putString("theme_mode", newTheme)
                                }
                            },
                            onColorThemeChange = { newColor ->
                                colorTheme = newColor
                                preferences.edit {
                                    putString("color_theme", newColor)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    onManageMaterials: () -> Unit = {}
) {
    val context = LocalContext.current
    var shakeMessage by remember {
        mutableStateOf("Shake your phone to try it!")
    }
    var rotationMessage by remember {
        mutableStateOf("Waiting for rotation...")
    }

    DisposableEffect(context) {
        val detector = ShakeDetector(context) {
            shakeMessage = "Shake detected! Ready to study!"
        }
        detector.start()

        val gyroscope = GyroscopeManager(context) { x, y, z ->
            rotationMessage = "X: %.2f | Y: %.2f | Z: %.2f".format(x, y, z)
        }
        gyroscope.start()

        onDispose {
            detector.stop()
            gyroscope.stop()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column {
            Text(
                "Good Morning!",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                "Welcome to MindCards",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {
                Text(
                    "Gyroscope Sensor",
                    fontWeight = FontWeight.Bold
                )

                Text(
                    rotationMessage,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {
                Text(
                    "Motion Sensor",
                    fontWeight = FontWeight.Bold
                )

                Text(
                    shakeMessage,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Column(
                modifier = Modifier.padding(22.dp)
            ) {
                Text(
                    "Your Daily Progress",
                    color = Color.White
                )

                Text(
                    "0 / 10 Cards",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                LinearProgressIndicator(
                    progress = { 0f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.3f)
                )
            }
        }

        Text(
            "Quick Access",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        FeatureCard(
            title = "My Materials",
            subtitle = "Add and manage flashcards",
            color = MaterialTheme.colorScheme.primaryContainer,            modifier = Modifier.fillMaxWidth(),
            onClick = onManageMaterials
        )
    }
}

@Composable
fun FeatureCard(
    title: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = modifier.clickable {
            onClick()
        },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = color
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                title,
                fontWeight = FontWeight.Bold
            )

            Text(
                subtitle,
                fontSize = 12.sp
            )
        }
    }
}
