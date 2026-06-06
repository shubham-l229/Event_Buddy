package com.example.eventbuddy.Screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eventbuddy.ViewModels.EventDetailsViewModel
import com.example.eventbuddy.theme.black
import com.example.eventbuddy.theme.red
import com.example.eventbuddy.theme.white
import com.example.eventbuddy.theme.light_red

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateGroupScreen(
    viewModel: EventDetailsViewModel,
    onNavigateBack: () -> Unit
) {
    var groupName by remember { mutableStateOf("") }
    val sizeOptions = listOf(2, 3, 4, 5, 6, 8, 10)
    var selectedSize by remember { mutableIntStateOf(5) }
    var sizeExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Create Group", 
                        color = red, 
                        fontWeight = FontWeight.ExtraBold 
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack, 
                            contentDescription = "Back", 
                            tint = red
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = black)
            )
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
                    text = "New Group",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = white
                )
                Text(
                    text = "Create a squad for this event",
                    fontSize = 16.sp,
                    color = light_red
                )
            }

            Card(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(topStart = 48.dp, topEnd = 48.dp),
                colors = CardDefaults.cardColors(containerColor = white),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    OutlinedTextField(
                        value = groupName,
                        onValueChange = { groupName = it },
                        label = { Text("Group Name") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        placeholder = { Text("e.g. The Party Animals") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = red,
                            focusedLabelColor = red,
                            cursorColor = red
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Group Size Selector
                    ExposedDropdownMenuBox(
                        expanded = sizeExpanded,
                        onExpandedChange = { sizeExpanded = !sizeExpanded }
                    ) {
                        OutlinedTextField(
                            value = "$selectedSize members",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Group Size") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sizeExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = red,
                                focusedLabelColor = red,
                                cursorColor = red
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = sizeExpanded,
                            onDismissRequest = { sizeExpanded = false },
                            modifier = Modifier.background(white)
                        ) {
                            sizeOptions.forEach { size ->
                                DropdownMenuItem(
                                    text = { Text("$size members") },
                                    onClick = {
                                        selectedSize = size
                                        sizeExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Button(
                        onClick = {
                            if (groupName.isNotBlank()) {
                                viewModel.createNewGroupWithName(groupName, selectedSize)
                                onNavigateBack()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = red,
                            contentColor = white
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                        enabled = groupName.isNotBlank()
                    ) {
                        Text(
                            "Create & Join", 
                            fontSize = 18.sp, 
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}
