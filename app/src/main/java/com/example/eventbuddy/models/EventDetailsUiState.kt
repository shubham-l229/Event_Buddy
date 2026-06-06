package com.example.eventbuddy.models

data class GroupUi(
    val id: String,
    val name: String,
    val members: Int,
    val maxSize: Int,
    val joined: Boolean = false
)

data class ParticipantUi(
    val id: String,
    val name: String,
    val isMe: Boolean = false
)

data class EventDetailsUiState(
    val title: String = "",
    val category: String = "",
    val description: String = "",
    val selectedTab: Int = 0,                  // 0 = Individuals, 1 = Groups
    val joinedAsIndividual: Boolean = false,
    val groups: List<GroupUi> = emptyList(),
    val participants: List<ParticipantUi> = emptyList(),
    val currentUserName: String = "",
    val userGroupId: String? = null            // group user is already in (null = none)
)
