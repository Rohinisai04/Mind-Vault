package com.mindvault.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.mindvault.R
import com.mindvault.adapters.ChatAdapter
import com.mindvault.ai.OpenRouterAIEngine
import com.mindvault.database.AppDatabase
import com.mindvault.models.ChatMessage
import kotlinx.coroutines.launch

class ChatFragment : Fragment() {

    private lateinit var database: AppDatabase
    private lateinit var aiEngine: OpenRouterAIEngine
    private lateinit var adapter: ChatAdapter
    private lateinit var etMessage: TextInputEditText
    private lateinit var btnSend: MaterialButton
    private lateinit var recyclerView: RecyclerView
    private var currentMessages: List<ChatMessage> = emptyList()
    private var welcomeMessageSent = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_chat, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        database = AppDatabase.getDatabase(requireContext())
        aiEngine = OpenRouterAIEngine(requireContext())

        etMessage = view.findViewById(R.id.etMessage)
        btnSend = view.findViewById(R.id.btnSend)
        recyclerView = view.findViewById(R.id.rvChat)

        adapter = ChatAdapter()
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        database.chatDao().getAllMessages(userId).observe(viewLifecycleOwner) { messages ->
            currentMessages = messages
            adapter.submitList(messages)
            if (messages.isNotEmpty()) {
                recyclerView.scrollToPosition(messages.size - 1)
            }
            
            // Send welcome message if first time
            if (!welcomeMessageSent && messages.isEmpty()) {
                welcomeMessageSent = true
                lifecycleScope.launch {
                    val welcomeMsg = ChatMessage(
                        userId = userId,
                        message = "Hey! 👋 I'm your privacy-first AI assistant. All our conversations stay completely on your device. How can I help you today?",
                        isUser = false
                    )
                    database.chatDao().insert(welcomeMsg)
                }
            }
        }

        btnSend.setOnClickListener {
            sendMessage()
        }
    }

    private fun sendMessage() {
        val messageText = etMessage.text.toString().trim()
        if (messageText.isEmpty()) return

        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        btnSend.isEnabled = false

        lifecycleScope.launch {
            try {
                // Save user message
                val userMsg = ChatMessage(
                    userId = userId,
                    message = messageText,
                    isUser = true
                )
                database.chatDao().insert(userMsg)
                etMessage.text?.clear()

                // Get AI response using current messages
                val history = currentMessages.takeLast(10).map { it.message }
                val response = aiEngine.generateChatResponse(messageText, history)

                // Save AI response
                val aiMsg = ChatMessage(
                    userId = userId,
                    message = response,
                    isUser = false
                )
                database.chatDao().insert(aiMsg)

            } catch (e: java.io.IOException) {
                Toast.makeText(requireContext(), "Network error: ${e.message}", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                btnSend.isEnabled = true
            }
        }
    }
}