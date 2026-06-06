package com.example.eventbuddy.Screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eventbuddy.models.EventDetailsUiState
import com.example.eventbuddy.theme.black
import com.example.eventbuddy.theme.red
import com.example.eventbuddy.theme.white
import com.example.eventbuddy.theme.light_red

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailsScreen(
    state: EventDetailsUiState,
    onBackClick: () -> Unit,
    onTabSelected: (Int) -> Unit,
    onToggleJoinAsIndividual: () -> Unit,
    onToggleJoinGroup: (groupId: String) -> Unit,
    onCreateNewGroup: () -> Unit,
    onChatClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Event Details",
                        color = red,
                        fontWeight = FontWeight.ExtraBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = red
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = black
                )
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
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Text(
                    text = state.title,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = white
                )
                Text(
                    text = state.category,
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
                        .padding(horizontal = 24.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    Text(
                        text = "Description",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = black
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = state.description,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        color = Color.DarkGray
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Selection Tabs
                    TabRow(
                        selectedTabIndex = state.selectedTab,
                        containerColor = white,
                        contentColor = red,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[state.selectedTab]),
                                color = red
                            )
                        },
                        divider = {}
                    ) {
                        Tab(
                            selected = state.selectedTab == 0,
                            onClick = { onTabSelected(0) },
                            text = { Text("Individuals", fontWeight = if (state.selectedTab == 0) FontWeight.Bold else FontWeight.Normal) },
                            selectedContentColor = red,
                            unselectedContentColor = Color.Gray
                        )
                        Tab(
                            selected = state.selectedTab == 1,
                            onClick = { onTabSelected(1) },
                            text = { Text("Groups", fontWeight = if (state.selectedTab == 1) FontWeight.Bold else FontWeight.Normal) },
                            selectedContentColor = red,
                            unselectedContentColor = Color.Gray
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    if (state.selectedTab == 0) {
                        // Individuals Tab Content
                        Button(
                            onClick = onToggleJoinAsIndividual,
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (state.joinedAsIndividual) red else black, 
                                contentColor = white
                            ),
                            shape = RoundedCornerShape(16.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                        ) {
                            Text(
                                if (state.joinedAsIndividual) "Leave Event" else "Join as Individual",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }

                        if (state.joinedAsIndividual) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Current Participants", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = black)
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.Gray.copy(alpha = 0.1f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = state.currentUserName,
                                        fontWeight = FontWeight.Medium,
                                        color = black
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("(You)", fontSize = 12.sp, color = red)
                                }
                            }
                        }
                    } else {
                        // Groups Tab Content
                        if (state.userGroupId == null) {
                            OutlinedButton(
                                onClick = onCreateNewGroup,
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                border = androidx.compose.foundation.BorderStroke(2.dp, red),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = red)
                            ) {
                                Text("Create New Group", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                        
                        Text("Available Groups", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = black)
                        
                        Spacer(modifier = Modifier.height(12.dp))

                        state.groups.forEach { group ->
                            val isFull = group.members >= group.maxSize
                            val userInThisGroup = group.joined
                            val userInAnotherGroup = state.userGroupId != null && !group.joined

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.Gray.copy(alpha = 0.05f)),
                                border = if(userInThisGroup) androidx.compose.foundation.BorderStroke(1.dp, red) else null
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(16.dp)
                                        .fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = group.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = black
                                        )
                                        Text(
                                            "${group.members} / ${group.maxSize} members",
                                            fontSize = 14.sp,
                                            color = Color.Gray
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (userInThisGroup) {
                                            IconButton(
                                                onClick = onChatClick,
                                                modifier = Modifier.padding(end = 4.dp)
                                            ) {
                                                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Chat", tint = black)
                                            }
                                        }

                                        Button(
                                            onClick = { onToggleJoinGroup(group.id) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (userInThisGroup) red else black,
                                                contentColor = white
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            enabled = !userInAnotherGroup && (!isFull || userInThisGroup)
                                        ) {
                                            Text(
                                                when {
                                                    userInThisGroup -> "Leave"
                                                    userInAnotherGroup -> "Joined"
                                                    isFull -> "Full"
                                                    else -> "Join"
                                                },
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }
}
