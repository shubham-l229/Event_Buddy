package com.example.eventbuddy.ViewModels

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventbuddy.DataRepo.AuthRepository
import com.example.eventbuddy.DataRepo.EventRepository
import com.example.eventbuddy.models.Event
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class EventViewModel(
    private val repository: EventRepository = EventRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _events = mutableStateListOf<Event>()
    val events: List<Event> = _events

    init {
        observeEvents()
    }

    private fun observeEvents() {
        viewModelScope.launch {
            repository.getEvents()
                .catch { e ->
                    Log.e("EventViewModel", "Error observing events: ${e.message}")
                }
                .collectLatest { eventList ->
                    _events.clear()
                    _events.addAll(eventList)
                }
        }
    }

    fun createEvent(
        title: String,
        description: String,
        category: String,
        date: String,
        user: String
    ) {
        viewModelScope.launch {
            try {
                val event = Event(
                    title = title,
                    description = description,
                    category = category,
                    date = date,
                    createdBy = user,
                    interestedCount = 0
                )
                repository.createEvent(event)
            } catch (e: Exception) {
                Log.e("EventViewModel", "Error creating event: ${e.message}")
            }
        }
    }

    fun joinEvent(eventId: String) {
        val currentUserId = authRepository.getCurrentUser()?.uid ?: return
        viewModelScope.launch {
            try {
                repository.joinEventAsIndividual(eventId, currentUserId)
            } catch (e: Exception) {
                Log.e("EventViewModel", "Error joining event: ${e.message}")
            }
        }
    }

    fun filterByCategory(category: String): List<Event> {
        return if (category == "All") {
            _events
        } else {
            _events.filter { it.category == category }
        }
    }
}
