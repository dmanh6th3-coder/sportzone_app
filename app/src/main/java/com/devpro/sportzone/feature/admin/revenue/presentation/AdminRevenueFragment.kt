package com.devpro.sportzone.feature.admin.revenue.presentation

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.core.utils.PriceUtils
import com.devpro.sportzone.databinding.FragmentAdminRevenueBinding
import com.devpro.sportzone.feature.customer.checkout.domain.model.Order
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.ValueFormatter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@AndroidEntryPoint
class AdminRevenueFragment : Fragment() {

    private var _binding: FragmentAdminRevenueBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AdminRevenueViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminRevenueBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
        observeViewModel()
    }

    private fun setupUI() {
        binding.ivBack.setOnClickListener { findNavController().popBackStack() }
        setupChart()
    }

    private fun setupChart() {
        with(binding.barChart) {
            description.isEnabled = false
            setDrawGridBackground(false)
            setDrawBarShadow(false)
            legend.isEnabled = false
            
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                granularity = 1f
                textColor = Color.GRAY
            }
            
            axisLeft.apply {
                textColor = Color.GRAY
                setDrawGridLines(true)
                axisMinimum = 0f
            }
            
            axisRight.isEnabled = false
            setScaleEnabled(false)
            setPinchZoom(false)
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.revenueState.collectLatest { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                            binding.progressBar.isVisible = true
                        }
                        is Resource.Success -> {
                            binding.progressBar.isVisible = false
                            updateSummary(resource.data ?: emptyList())
                            updateChart(resource.data ?: emptyList())
                        }
                        is Resource.Error -> {
                            binding.progressBar.isVisible = false
                            Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    private fun updateSummary(orders: List<Order>) {
        val totalRevenue = orders.sumOf { it.totalAmount }
        binding.tvTotalRevenue.text = PriceUtils.formatPrice(totalRevenue)
        binding.tvTotalOrders.text = orders.size.toString()
    }

    private fun updateChart(orders: List<Order>) {
        val calendar = Calendar.getInstance()
        val sdf = SimpleDateFormat("dd/MM", Locale.getDefault())
        val entries = mutableListOf<BarEntry>()
        val labels = mutableListOf<String>()

        // Get revenue for last 7 days
        for (i in 6 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dateStr = sdf.format(calendar.time)
            labels.add(dateStr)

            val dayStart = getStartOfDay(calendar.time)
            val dayEnd = getEndOfDay(calendar.time)

            val dayRevenue = orders.filter { it.createdAt in dayStart..dayEnd }
                .sumOf { it.totalAmount }
            
            entries.add(BarEntry((6 - i).toFloat(), (dayRevenue / 1000).toFloat())) // Value in thousands
        }

        val dataSet = BarDataSet(entries, "Doanh thu (k)").apply {
            color = Color.parseColor("#7C2BE8")
            valueTextColor = Color.BLACK
            valueTextSize = 10f
            valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    return "${value.toInt()}k"
                }
            }
        }

        binding.barChart.xAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                return labels.getOrNull(value.toInt()) ?: ""
            }
        }

        binding.barChart.data = BarData(dataSet)
        binding.barChart.invalidate()
    }

    private fun getStartOfDay(date: Date): Long {
        val calendar = Calendar.getInstance()
        calendar.time = date
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    private fun getEndOfDay(date: Date): Long {
        val calendar = Calendar.getInstance()
        calendar.time = date
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        return calendar.timeInMillis
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
