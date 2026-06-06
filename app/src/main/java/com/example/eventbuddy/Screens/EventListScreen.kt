package com.example.eventbuddy.Screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.eventbuddy.ViewModels.EventViewModel
import com.example.eventbuddy.components.EventCard
import com.example.eventbuddy.theme.black
import com.example.eventbuddy.theme.light_blue
import com.example.eventbuddy.theme.light_green
import com.example.eventbuddy.theme.light_purple
import com.example.eventbuddy.theme.light_red
import com.example.eventbuddy.theme.light_yellow
import com.example.eventbuddy.theme.red
import com.example.eventbuddy.theme.white

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventListScreen(
    navController: NavController,
    onNavigateToProfile: () -> Unit,
    onJoinClick: (String) -> Unit,
    viewModel: EventViewModel = viewModel()
) {
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Music", "Sports", "Tech", "Food", "Other")

    // Map categories to colors
    fun getCategoryColor(category: String): Color {
        return when (category) {
            "Music" -> light_purple
            "Sports" -> light_blue
            "Tech" -> light_green
            "Food" -> light_yellow
            "Other" -> light_red
            else -> red
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Event Buddy",
                        color = red,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 26.sp
                    )
                },
                actions = {
                    Surface(
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .size(40.dp)
                            .clip(CircleShape)
                            .border(2.dp, red, CircleShape)
                            .background(white),
                        onClick = onNavigateToProfile
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = "Profile",
                                tint = red,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = black
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    navController.navigate("create_event")
                },
                containerColor = red,
                contentColor = white,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 12.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Event", modifier = Modifier.size(30.dp))
            }
        },
        containerColor = black
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(black)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                Text(
                    text = "Discover Events",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = white
                )
                Text(
                    text = "Find your vibe, connect with people",
                    fontSize = 16.sp,
                    color = light_red,
                    fontWeight = FontWeight.Medium
                )
            }

            Card(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(topStart = 48.dp, topEnd = 48.dp),
                colors = CardDefaults.cardColors(containerColor = white),
                elevation = CardDefaults.cardElevation(defaultElevation = 15.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp)
                ) {
                    Spacer(modifier = Modifier.height(28.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        items(categories) { category ->
                            val catColor = getCategoryColor(category)
                            val isSelected = selectedCategory == category
                            
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedCategory = category },
                                label = { 
                                    Text(
                                        category, 
                                        fontWeight = if(isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 15.sp
                                    ) 
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = catColor,
                                    selectedLabelColor = if (category == "Food" || category == "Tech" || category=="Sports"||category=="Music") black else white,
                                    containerColor = white,
                                    labelColor = black.copy(alpha = 0.6f)
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = if (isSelected) catColor else black.copy(alpha = 0.1f),
                                    borderWidth = 2.dp
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(40.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    val filteredEvents = viewModel.filterByCategory(selectedCategory)

                    if (filteredEvents.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "No events found in this category",
                                color = black.copy(alpha = 0.4f),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(20.dp),
                            contentPadding = PaddingValues(top = 8.dp, bottom = 100.dp)
                        ) {
                            items(filteredEvents, key = { it.id }) { event ->
                                EventCard(
                                    event = event,
                                    onJoin = { onJoinClick(event.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
