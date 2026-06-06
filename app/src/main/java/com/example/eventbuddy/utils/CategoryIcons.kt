package com.example.eventbuddy.utils

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

fun getCategoryIcon(category: String): ImageVector {
    return when (category) {
        "Music" -> Icons.Default.MusicNote
        "Sports" -> Icons.Default.SportsFootball
        "Tech" -> Icons.Default.Build
        "Food" -> Icons.Default.Fastfood
        "Other" -> Icons.Default.MoreHoriz
        else -> Icons.Default.DateRange
    }
}
