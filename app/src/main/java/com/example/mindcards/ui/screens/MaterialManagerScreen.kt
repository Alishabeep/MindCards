
package com.example.mindcards.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mindcards.data.model.Flashcard
import com.example.mindcards.viewmodel.FlashcardViewModel
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.ui.Alignment
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@Composable
fun MaterialManagerScreen(
    onBack: () -> Unit,
    flashcardViewModel: FlashcardViewModel = viewModel(),
) {
    val cards by flashcardViewModel.flashcards.collectAsState()

    var question by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Hiragana") }
    var language by remember { mutableStateOf("Japanese") }
    var explanation by remember { mutableStateOf("") }

    var editingCard by remember {
        mutableStateOf<Flashcard?>(null)
    }

    var deletingCard by remember {
        mutableStateOf<Flashcard?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Seluruh isi My Materials
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }

            Column {
                Text(
                    "My Materials",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Create and manage your flashcards"
                )
            }
        }

        Text(
            text = "Create and manage your flashcards",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    if (editingCard == null)
                        "Add New Material"
                    else "Edit Material",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    label = { Text("Question") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = answer,
                    onValueChange = { answer = it },
                    label = { Text("Answer") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = language,
                    onValueChange = { language = it },
                    label = { Text("Language") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = explanation,
                    onValueChange = { explanation = it },
                    label = { Text("Explanation (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )

                Button(
                    onClick = {
                        if (
                            question.isNotBlank() &&
                            answer.isNotBlank() &&
                            category.isNotBlank() &&
                            language.isNotBlank()
                        ) {
                            val currentCard = editingCard

                            if (currentCard == null) {
                                flashcardViewModel.addFlashcard(
                                    question = question.trim(),
                                    answer = answer.trim(),
                                    category = category.trim(),
                                    language = language.trim(),
                                    explanation = explanation.trim()
                                )
                            } else {
                                flashcardViewModel.updateFlashcard(
                                    currentCard.copy(
                                        question = question.trim(),
                                        answer = answer.trim(),
                                        category = category.trim(),
                                        language = language.trim(),
                                        explanation = explanation.trim()
                                    )
                                )
                            }

                            question = ""
                            answer = ""
                            category = "Hiragana"
                            language = "Japanese"
                            explanation = ""
                            editingCard = null
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        if (editingCard == null)
                            "Save Material"
                        else "Update Material"
                    )
                }

                if (editingCard != null) {
                    OutlinedButton(
                        onClick = {
                            question = ""
                            answer = ""
                            category = "Hiragana"
                            language = "Japanese"
                            explanation = ""
                            editingCard = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Cancel Edit")
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "Saved Materials (${cards.size})",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(
                items = cards,
                key = { it.id }
            ) { card ->

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text(
                            card.question,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Text("Answer: ${card.answer}")

                        Text(
                            "${card.language} • ${card.category}",
                            color = MaterialTheme.colorScheme.primary
                        )

                        if (card.explanation.isNotBlank()) {
                            Text(card.explanation)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    editingCard = card
                                    question = card.question
                                    answer = card.answer
                                    category = card.category
                                    language = card.language
                                    explanation = card.explanation
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "Edit"
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Edit")
                            }

                            Button(
                                onClick = {
                                    deletingCard = card
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Delete"
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Delete")
                            }
                        }
                    }
                }
            }
        }
    }

    deletingCard?.let { card ->
        AlertDialog(
            onDismissRequest = {
                deletingCard = null
            },
            title = {
                Text("Delete Material?")
            },
            text = {
                Text(
                    "Are you sure you want to delete \"${card.question}\"?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        flashcardViewModel.deleteFlashcard(card)
                        deletingCard = null
                    }
                ) {
                    Text(
                        "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        deletingCard = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
