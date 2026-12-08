package com.example.mindcards.ui.theme

import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)


data class MindCardsPalette(
    val primary: Color,
    val secondary: Color
)

fun getMindCardsPalette(name: String): MindCardsPalette {
    return when (name) {
        "Pink" -> MindCardsPalette(
            Color(0xFFE66B9A),
            Color(0xFFCA4F80)
        )
        "Green" -> MindCardsPalette(
            Color(0xFF399B75),
            Color(0xFF267D5D)
        )
        "Blue" -> MindCardsPalette(
            Color(0xFF5276DC),
            Color(0xFF365BB9)
        )
        "Red" -> MindCardsPalette(
            Color(0xFFD95757),
            Color(0xFFB83C3C)
        )
        "Orange" -> MindCardsPalette(
            Color(0xFFE58B42),
            Color(0xFFC56C27)
        )
        "Teal" -> MindCardsPalette(
            Color(0xFF269D9A),
            Color(0xFF187B79)
        )
        "Black" -> MindCardsPalette(
            Color(0xFF454550),
            Color(0xFF30303A)
        )
        "Lavender" -> MindCardsPalette(
            Color(0xFF9B8AD9),
            Color(0xFF7966BB)
        )
        else -> MindCardsPalette(
            Color(0xFF7956D8),
            Color(0xFF5276DC)
        )
    }
}
