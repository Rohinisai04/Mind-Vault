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
import com.mindvault.adapters.TransactionAdapter
import com.mindvault.ai.OpenRouterAIEngine
import com.mindvault.database.AppDatabase
import com.mindvault.models.Transaction
import kotlinx.coroutines.launch

class FinanceFragment : Fragment() {

    private lateinit var database: AppDatabase
    private lateinit var aiEngine: OpenRouterAIEngine
    private lateinit var adapter: TransactionAdapter
    private lateinit var etDescription: TextInputEditText
    private lateinit var etAmount: TextInputEditText
    private lateinit var btnAdd: MaterialButton
    private lateinit var recyclerView: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_finance, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        database = AppDatabase.getDatabase(requireContext())
        aiEngine = OpenRouterAIEngine(requireContext())

        etDescription = view.findViewById(R.id.etDescription)
        etAmount = view.findViewById(R.id.etAmount)
        btnAdd = view.findViewById(R.id.btnAddTransaction)
        recyclerView = view.findViewById(R.id.rvTransactions)

        adapter = TransactionAdapter { transaction ->
            deleteTransaction(transaction)
        }
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        database.transactionDao().getAllTransactions(userId).observe(viewLifecycleOwner) { transactions ->
            adapter.submitList(transactions)
        }

        btnAdd.setOnClickListener {
            addTransaction()
        }
    }

    private fun addTransaction() {
        val description = etDescription.text.toString().trim()
        val amountText = etAmount.text.toString().trim()

        if (description.isEmpty()) {
            Toast.makeText(requireContext(), "Please enter a description", Toast.LENGTH_SHORT).show()
            return
        }

        if (amountText.isEmpty()) {
            Toast.makeText(requireContext(), "Please enter an amount", Toast.LENGTH_SHORT).show()
            return
        }

        val amount = try {
            amountText.toDouble()
        } catch (e: NumberFormatException) {
            Toast.makeText(requireContext(), "Invalid amount", Toast.LENGTH_SHORT).show()
            return
        }

        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        btnAdd.isEnabled = false
        btnAdd.text = "Categorizing..."

        lifecycleScope.launch {
            try {
                val category = aiEngine.categorizeTransaction(description)
                val transaction = Transaction(
                    userId = userId,
                    description = description,
                    amount = amount,
                    category = category.name,
                    categoryEmoji = category.emoji
                )
                database.transactionDao().insert(transaction)
                etDescription.text?.clear()
                etAmount.text?.clear()
                Toast.makeText(requireContext(), "Transaction added!", Toast.LENGTH_SHORT).show()
            } catch (e: java.io.IOException) {
                Toast.makeText(requireContext(), "Network error: ${e.message}", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                btnAdd.isEnabled = true
                btnAdd.text = "Add Transaction"
            }
        }
    }

    private fun deleteTransaction(transaction: Transaction) {
        lifecycleScope.launch {
            database.transactionDao().delete(transaction)
            Toast.makeText(requireContext(), "Transaction deleted", Toast.LENGTH_SHORT).show()
        }
    }
}

