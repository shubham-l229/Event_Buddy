package com.example.eventbuddy.ViewModels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventbuddy.DataRepo.AuthRepository
import com.example.eventbuddy.DataRepo.EventRepository
import com.example.eventbuddy.models.EventDetailsUiState
import com.example.eventbuddy.models.GroupUi
import com.example.eventbuddy.models.Event
import com.example.eventbuddy.models.Group
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EventDetailsViewModel(
    private val repository: EventRepository = EventRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(EventDetailsUiState())
    val uiState = _uiState.asStateFlow()
    
    private var currentEventId: String? = null
    private var groupObservationJob: Job? = null
    private var eventObservationJob: Job? = null

    fun setEvent(event: Event) {
        if (currentEventId == event.id) return 
        
        currentEventId = event.id
        _uiState.update {
            it.copy(
                title = event.title,
                category = event.category,
                description = event.description,
                selectedTab = 0 
            )
        }
        observeEventDetails(event.id)
        observeGroups(event.id)
    }

    private fun observeEventDetails(eventId: String) {
        eventObservationJob?.cancel()
        eventObservationJob = viewModelScope.launch {
            repository.getEventById(eventId)
                .catch { e -> Log.e("EventDetailsViewModel", "Error observing event: ${e.message}") }
                .collectLatest { event ->
                    if (event != null) {
                        val currentUserId = authRepository.getCurrentUser()?.uid ?: ""
                        val isJoined = event.participants.contains(currentUserId)
                        
                        if (isJoined && _uiState.value.currentUserName == "Neha Wakhare") {
                            val userData = authRepository.getUserData(currentUserId)
                            if (userData != null) {
                                _uiState.update { it.copy(currentUserName = userData.name) }
                            }
                        }

                        _uiState.update {
                            it.copy(
                                title = event.title,
                                category = event.category,
                                description = event.description,
                                joinedAsIndividual = isJoined
                            )
                        }
                    }
                }
        }
    }

    private fun observeGroups(eventId: String) {
        groupObservationJob?.cancel()
        groupObservationJob = viewModelScope.launch {
            repository.getGroupsForEvent(eventId)
                .catch { e ->
                    Log.e("EventDetailsViewModel", "Error observing groups: ${e.message}")
                    _uiState.update { it.copy(groups = emptyList()) }
                }
                .collectLatest { groups ->
                    val currentUserId = authRepository.getCurrentUser()?.uid ?: ""
                    val userGroup = groups.find { it.members.contains(currentUserId) }
                    val groupUiList = groups.map { group ->
                        GroupUi(
                            id = group.id,
                            name = group.name,
                            members = group.members.size,
                            maxSize = group.maxSize,
                            joined = group.members.contains(currentUserId)
                        )
                    }
                    _uiState.update {
                        it.copy(
                            groups = groupUiList,
                            userGroupId = userGroup?.id
                        )
                    }
                }
        }
    }

    fun onTabSelected(index: Int) {
        _uiState.update { it.copy(selectedTab = index) }
    }

    fun onToggleJoinAsIndividual() {
        val eventId = currentEventId ?: return
        val currentUserId = authRepository.getCurrentUser()?.uid ?: return
        val currentlyJoined = _uiState.value.joinedAsIndividual

        viewModelScope.launch {
            if (currentlyJoined) {
                repository.leaveEventAsIndividual(eventId, currentUserId)
            } else {
                repository.joinEventAsIndividual(eventId, currentUserId)
            }
        }
    }

    fun onToggleJoinGroup(groupId: String) {
        val currentUserId = authRepository.getCurrentUser()?.uid ?: return
        val state = _uiState.value
        val group = state.groups.find { it.id == groupId }

        viewModelScope.launch {
            if (group?.joined == true) {
                repository.leaveGroup(groupId, currentUserId)
            } else {
                if (state.userGroupId != null) return@launch
                repository.joinGroup(groupId, currentUserId)
            }
        }
    }

    fun createNewGroupWithName(name: String, maxSize: Int = 5) {
        val eventId = currentEventId ?: return
        val currentUserId = authRepository.getCurrentUser()?.uid ?: return

        viewModelScope.launch {
            try {
                val existingGroup = repository.isUserInAnyGroup(eventId, currentUserId)
                if (existingGroup != null) {
                    Log.d("EventDetailsViewModel", "User already in a group: $existingGroup")
                    return@launch
                }

                val newGroup = Group(
                    eventId = eventId,
                    name = name,
                    maxSize = maxSize,
                    members = listOf(currentUserId)
                )
                val result = repository.createGroup(newGroup)
                if (result.isSuccess) {
                    Log.d("EventDetailsViewModel", "Group created successfully")
                    _uiState.update { it.copy(selectedTab = 1) }
                } else {
                    Log.e("EventDetailsViewModel", "Failed to create group: ${result.exceptionOrNull()?.message}")
                }
            } catch (e: Exception) {
                Log.e("EventDetailsViewModel", "Error creating group: ${e.message}")
            }
        }
    }
}
