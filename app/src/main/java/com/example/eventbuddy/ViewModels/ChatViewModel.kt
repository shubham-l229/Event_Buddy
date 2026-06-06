package com.example.eventbuddy.ViewModels

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventbuddy.DataRepo.AuthRepository
import com.example.eventbuddy.models.ChatMessage
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ChatViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : ViewModel() {

    var message = mutableStateOf("")
        private set

    val messageList = mutableStateListOf<ChatMessage>()
    
    var errorEvent = mutableStateOf<String?>(null)
        private set

    private var currentGroupId: String? = null
    private var chatSubscriptionJob: Job? = null

    fun setGroup(groupId: String) {
        if (currentGroupId == groupId && chatSubscriptionJob?.isActive == true) return
        currentGroupId = groupId
        observeMessages(groupId)
    }

    private fun observeMessages(groupId: String) {
        chatSubscriptionJob?.cancel()
        messageList.clear()
        
        chatSubscriptionJob = viewModelScope.launch {
            getMessagesFlow(groupId)
                .collectLatest { messages ->
                    messageList.clear()
                    messageList.addAll(messages)
                    Log.d("ChatViewModel", "Real-time update: ${messages.size} messages received for $groupId")
                }
        }
    }

    private fun getMessagesFlow(groupId: String): Flow<List<ChatMessage>> = callbackFlow {
        Log.d("ChatViewModel", "Starting listener for group: $groupId")
        
        // Listen to the chats collection filtered by groupId
        val subscription = db.collection("chats")
            .whereEqualTo("groupId", groupId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("ChatViewModel", "Firestore Listener Error: ${error.message}")
                    errorEvent.value = "Chat connection error: ${error.message}"
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    try {
                        val messages = snapshot.toObjects(ChatMessage::class.java)
                            .sortedBy { it.timestamp }
                        
                        val result = trySend(messages)
                        if (result.isFailure) {
                            Log.e("ChatViewModel", "Failed to send messages to flow")
                        }
                    } catch (e: Exception) {
                        Log.e("ChatViewModel", "Error parsing messages: ${e.message}")
                    }
                }
            }

        // Keep the listener alive until the flow is closed or cancelled
        awaitClose { 
            Log.d("ChatViewModel", "Closing listener for group: $groupId")
            subscription.remove() 
        }
    }

    fun onMessageChange(newMessage: String) {
        message.value = newMessage
    }

    fun sendMessage() {
        val groupId = currentGroupId ?: return
        val currentUser = authRepository.getCurrentUser() ?: return
        val text = message.value

        if (text.isNotBlank()) {
            val currentText = text // Capture current text
            viewModelScope.launch {
                try {
                    val profile = authRepository.getUserData(currentUser.uid)
                    val senderName = profile?.name ?: currentUser.email ?: "Unknown"
                    
                    val docRef = db.collection("chats").document()
                    val newMessage = ChatMessage(
                        id = docRef.id,
                        groupId = groupId,
                        senderId = currentUser.uid,
                        senderName = senderName,
                        text = currentText,
                        timestamp = System.currentTimeMillis()
                    )
                    
                    // Clear input immediately for better UX
                    message.value = ""
                    
                    docRef.set(newMessage).await()
                    Log.d("ChatViewModel", "Message sent successfully to $groupId")
                } catch (e: Exception) {
                    Log.e("ChatViewModel", "Send error: ${e.message}")
                    errorEvent.value = "Send failed: ${e.message}"
                    // Restore text if send fails
                    message.value = currentText
                }
            }
        }
    }

    fun clearError() {
        errorEvent.value = null
    }
}
