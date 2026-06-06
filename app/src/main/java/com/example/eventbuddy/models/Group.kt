package com.example.eventbuddy.models

data class Group(
    val id: String = "",
    val eventId: String = "",
    val name: String = "",
    val maxSize: Int = 5,
    val members: List<String> = emptyList() // List of User UIDs
)
