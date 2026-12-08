package com.example.mindcards.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctAnswer: Int,
    val explanation: String
)

private val quizQuestions = listOf(
    QuizQuestion(
        question = "Apa huruf Hiragana untuk bunyi 'あ'?",
        options = listOf("A", "I", "U", "E", "O"),
        correctAnswer = 0,
        explanation = "あ dibaca 'a'."
    ),
    QuizQuestion(
        question = "Apa arti kata bahasa Jepang 'ねこ'?",
        options = listOf("Anjing", "Kucing", "Burung", "Ikan", "Kelinci"),
        correctAnswer = 1,
        explanation = "ねこ (neko) berarti kucing."
    ),
    QuizQuestion(
        question = "Apa bahasa Inggris dari 'buku'?",
        options = listOf("Table", "Chair", "Book", "Pen", "Bag"),
        correctAnswer = 2,
        explanation = "Buku dalam bahasa Inggris adalah book."
    ),
    QuizQuestion(
        question = "Manakah yang termasuk perangkat input komputer?",
        options = listOf("Monitor", "Printer", "Speaker", "Keyboard", "Projector"),
        correctAnswer = 3,
        explanation = "Keyboard digunakan untuk memasukkan data ke komputer."
    ),
    QuizQuestion(
        question = "Apa kepanjangan dari CPU?",
        options = listOf(
            "Central Processing Unit",
            "Computer Personal Unit",
            "Central Program Utility",
            "Control Processing User",
            "Computer Processing Usage"
        ),
        correctAnswer = 0,
        explanation = "CPU adalah singkatan dari Central Processing Unit."
    )
)

@Composable
fun QuizScreen() {
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedAnswer by remember { mutableIntStateOf(-1) }
    var score by remember { mutableIntStateOf(0) }
    var quizFinished by remember { mutableStateOf(false) }

    val currentQuestion = quizQuestions[currentIndex]

    fun restartQuiz() {
        currentIndex = 0
        selectedAnswer = -1
        score = 0
        quizFinished = false
    }

    if (quizFinished) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Quiz Completed!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(20.dp))

            Text(
                text = "$score / ${quizQuestions.size}",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Your Score",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Kamu berhasil menjawab $score dari ${quizQuestions.size} pertanyaan dengan benar.",
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(Modifier.height(28.dp))

            Button(
                onClick = { restartQuiz() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Try Again")
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            Text(
                text = "Quiz Game",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Question ${currentIndex + 1} of ${quizQuestions.size}")
                Text("Score: $score")
            }

            Spacer(Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = (currentIndex + 1).toFloat() / quizQuestions.size,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
            )

            Spacer(Modifier.height(28.dp))

            Text(
                text = currentQuestion.question,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(20.dp))

            currentQuestion.options.forEachIndexed { index, option ->
                val isSelected = selectedAnswer == index
                val isCorrect = index == currentQuestion.correctAnswer

                val containerColor = when {
                    selectedAnswer == -1 ->
                        MaterialTheme.colorScheme.surfaceContainer
                    isCorrect ->
                        MaterialTheme.colorScheme.primaryContainer
                    isSelected ->
                        MaterialTheme.colorScheme.errorContainer
                    else ->
                        MaterialTheme.colorScheme.surfaceContainer
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clickable(enabled = selectedAnswer == -1) {
                            selectedAnswer = index
                            if (index == currentQuestion.correctAnswer) {
                                score++
                            }
                        },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = containerColor
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${'A' + index}.",
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.width(12.dp))

                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            if (selectedAnswer != -1) {
                Spacer(Modifier.height(12.dp))

                val answerIsCorrect =
                    selectedAnswer == currentQuestion.correctAnswer

                Text(
                    text = if (answerIsCorrect) {
                        "Correct!"
                    } else {
                        "Incorrect!"
                    },
                    color = if (answerIsCorrect) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = currentQuestion.explanation,
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (currentIndex < quizQuestions.lastIndex) {
                            currentIndex++
                            selectedAnswer = -1
                        } else {
                            quizFinished = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (currentIndex == quizQuestions.lastIndex) {
                            "See Results"
                        } else {
                            "Next Question"
                        }
                    )
                }
            }
        }
    }
}
