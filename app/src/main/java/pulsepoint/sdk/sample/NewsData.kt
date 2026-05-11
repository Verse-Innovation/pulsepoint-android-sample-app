package pulsepoint.sdk.sample

import androidx.compose.ui.graphics.Color


data class NewsData(
    val bgColor: Color,
    val category: String,
    val title: String,
    val meta: String,
    val likes: String,
    val shares: String
)
