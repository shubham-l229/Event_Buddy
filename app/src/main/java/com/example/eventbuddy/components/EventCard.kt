package com.example.eventbuddy.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eventbuddy.models.Event
import com.example.eventbuddy.utils.getCategoryIcon
import com.example.eventbuddy.theme.black
import com.example.eventbuddy.theme.light_blue
import com.example.eventbuddy.theme.light_green
import com.example.eventbuddy.theme.light_purple
import com.example.eventbuddy.theme.light_red
import com.example.eventbuddy.theme.light_yellow

@Composable
fun EventCard(
    event: Event,
    onJoin: () -> Unit
) {
    // Map categories to background colors (all light colors from palette)
    val cardBgColor = when (event.category) {
        "Music" -> light_purple
        "Sports" -> light_blue
        "Tech" -> light_green
        "Food" -> light_yellow
        "Other" -> light_red
        else -> light_blue // Default to a light color
    }

    // Since all category colors are light, we use black for all content for consistency
    val contentColor = black
    val subTextColor = black.copy(alpha = 0.6f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = cardBgColor
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon without background box
            Icon(
                imageVector = getCategoryIcon(event.category),
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = contentColor
            )

            Spacer(Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = event.title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = contentColor
                )
                Text(
                    text = event.date,
                    fontSize = 13.sp,
                    color = subTextColor,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = event.description,
                    fontSize = 14.sp,
                    color = subTextColor,
                    maxLines = 2,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.width(12.dp))

            // Button with simple styling (black text/border or simple black fill)
            Button(
                onClick = onJoin,
                colors = ButtonDefaults.buttonColors(
                    containerColor = contentColor,
                    contentColor = cardBgColor // Button text matches the card color for a clean look
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(40.dp)
            ) {
                Text(
                    text = "Join", 
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
