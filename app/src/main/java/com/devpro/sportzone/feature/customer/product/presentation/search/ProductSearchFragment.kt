package com.devpro.sportzone.feature.customer.product.presentation.search

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.devpro.sportzone.R
import com.devpro.sportzone.databinding.FragmentProductSearchBinding
import com.devpro.sportzone.databinding.ItemSearchHistoryBinding
import com.devpro.sportzone.feature.customer.home.presentation.adapter.ProductRecommendAdapter
import com.devpro.sportzone.feature.customer.product.domain.model.Product
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ProductSearchFragment : Fragment() {

    private var _binding: FragmentProductSearchBinding? = null
    private val binding get() = _binding!!

    private val searchHistory = mutableListOf<String>()
    private val PREFS_NAME = "search_prefs"
    private val KEY_HISTORY = "search_history"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProductSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadSearchHistory()
        setupUI()
    }

    private fun setupUI() {
        binding.ivBack.setOnClickListener { findNavController().navigateUp() }

        binding.etSearch.requestFocus()
        binding.etSearch.post {
            val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(binding.etSearch, InputMethodManager.SHOW_IMPLICIT)
        }

        binding.etSearch.setOnEditorActionListener { v: android.widget.TextView, actionId: Int, event: android.view.KeyEvent? ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val query = binding.etSearch.text.toString().trim()
                if (query.isNotEmpty()) {
                    addToHistory(query)
                    performSearch(query)
                }
                true
            } else false
        }

        binding.tvClearHistory.setOnClickListener {
            searchHistory.clear()
            saveSearchHistory()
            updateHistoryUI()
        }

        updateHistoryUI()
    }

    private fun loadSearchHistory() {
        val prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val historySet = prefs.getStringSet(KEY_HISTORY, emptySet())
        searchHistory.clear()
        searchHistory.addAll(historySet?.toList()?.reversed() ?: emptyList())
    }

    private fun saveSearchHistory() {
        val prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putStringSet(KEY_HISTORY, searchHistory.toSet()).apply()
    }

    private fun addToHistory(query: String) {
        searchHistory.remove(query)
        searchHistory.add(0, query)
        if (searchHistory.size > 10) searchHistory.removeAt(10)
        saveSearchHistory()
        updateHistoryUI()
    }

    private fun updateHistoryUI() {
        binding.layoutHistory.isVisible = searchHistory.isNotEmpty()

        binding.rvHistory.layoutManager = LinearLayoutManager(requireContext())
        binding.rvHistory.adapter = object : RecyclerView.Adapter<HistoryViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
                val b = ItemSearchHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                return HistoryViewHolder(b)
            }

            override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
                val keyword = searchHistory[position]
                holder.binding.tvKeyword.text = keyword
                holder.binding.root.setOnClickListener {
                    binding.etSearch.setText(keyword)
                    performSearch(keyword)
                }
                holder.binding.ivDelete.setOnClickListener {
                    searchHistory.removeAt(position)
                    saveSearchHistory()
                    updateHistoryUI()
                }
            }

            override fun getItemCount() = searchHistory.size
        }
    }

    class HistoryViewHolder(val binding: ItemSearchHistoryBinding) : RecyclerView.ViewHolder(binding.root)

    private fun performSearch(query: String) {
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.etSearch.windowToken, 0)

        binding.layoutHistory.isVisible = false
        binding.rvResults.isVisible = true

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val snapshot = FirebaseFirestore.getInstance().collection("products")
                    .get().await()

                val results = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Product::class.java)?.copy(id = doc.id)
                }.filter {
                    it.name.contains(query, ignoreCase = true) ||
                            it.category.contains(query, ignoreCase = true)
                }

                binding.rvResults.layoutManager = GridLayoutManager(requireContext(), 2)
                binding.rvResults.adapter = ProductRecommendAdapter(results) { product ->
                    val bundle = Bundle().apply {
                        putString("productId", product.id)
                        putString("productName", product.name)
                        putFloat("productPrice", product.price.toFloat())
                        putInt("productDiscount", product.discount)
                        putString("productImage", product.imageUrl)
                        putString("productDesc", product.description)
                        putString("productSizes", product.sizes)
                        putString("productColors", product.colors)
                    }
                    findNavController().navigate(R.id.action_homeFragment_to_productDetailFragment, bundle)
                }
            } catch (e: Exception) {
                // Error handling
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}