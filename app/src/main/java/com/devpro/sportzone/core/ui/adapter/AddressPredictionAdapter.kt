package com.devpro.sportzone.core.ui.adapter

import android.content.Context
import android.widget.ArrayAdapter
import android.widget.Filter

class AddressPredictionAdapter(
    context: Context,
    private val items: MutableList<String> = mutableListOf()
) : ArrayAdapter<String>(context, android.R.layout.simple_dropdown_item_1line, items) {

    private val noOpFilter = object : Filter() {
        override fun performFiltering(constraint: CharSequence?): FilterResults {
            return FilterResults().apply {
                values = items
                count = items.size
            }
        }

        override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
            if (results != null && results.count > 0) {
                notifyDataSetChanged()
            } else {
                notifyDataSetInvalidated()
            }
        }
    }

    override fun getFilter(): Filter = noOpFilter

    fun updatePredictions(newItems: List<String>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}

