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
import com.mindvault.adapters.JournalAdapter
import com.mindvault.ai.OpenRouterAIEngine
import com.mindvault.database.AppDatabase
import com.mindvault.models.JournalEntry
import kotlinx.coroutines.launch

class JournalFragment : Fragment() {

    private lateinit var database: AppDatabase
    private lateinit var aiEngine: OpenRouterAIEngine
    private lateinit var adapter: JournalAdapter
    private lateinit var editText: TextInputEditText
    private lateinit var btnSave: MaterialButton
    private lateinit var recyclerView: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_journal, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        database = AppDatabase.getDatabase(requireContext())
        aiEngine = OpenRouterAIEngine(requireContext())

        editText = view.findViewById(R.id.etJournalEntry)
        btnSave = view.findViewById(R.id.btnSaveEntry)
        recyclerView = view.findViewById(R.id.rvJournalEntries)

        adapter = JournalAdapter { entry ->
            deleteEntry(entry)
        }
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        database.journalDao().getAllEntries(userId).observe(viewLifecycleOwner) { entries ->
            adapter.submitList(entries)
        }

        btnSave.setOnClickListener {
            saveEntry()
        }
    }

    private fun saveEntry() {
        val content = editText.text.toString().trim()
        if (content.isEmpty()) {
            Toast.makeText(requireContext(), "Please write something", Toast.LENGTH_SHORT).show()
            return
        }

        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        btnSave.isEnabled = false
        btnSave.text = "Analyzing..."

        lifecycleScope.launch {
            try {
                val analysis = aiEngine.analyzeJournalEntry(content)
                val entry = JournalEntry(
                    userId = userId,
                    content = content,
                    aiAnalysis = analysis
                )
                database.journalDao().insert(entry)
                editText.text?.clear()
                Toast.makeText(requireContext(), "Entry saved with AI analysis!", Toast.LENGTH_SHORT).show()
            } catch (e: java.io.IOException) {
                Toast.makeText(requireContext(), "Network error: ${e.message}", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                btnSave.isEnabled = true
                btnSave.text = "Save & Analyze"
            }
        }
    }

    private fun deleteEntry(entry: JournalEntry) {
        lifecycleScope.launch {
            database.journalDao().delete(entry)
            Toast.makeText(requireContext(), "Entry deleted", Toast.LENGTH_SHORT).show()
        }
    }
}