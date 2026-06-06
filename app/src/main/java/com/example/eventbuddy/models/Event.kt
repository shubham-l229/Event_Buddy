package com.example.eventbuddy.models

data class Event(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val date: String = "",
    val createdBy: String = "",
    val interestedCount: Int = 0,
    val participants: List<String> = emptyList() // User UIDs of individual participants
)
