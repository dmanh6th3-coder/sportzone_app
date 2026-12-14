package com.devpro.sportzone.core.utils

import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import com.devpro.sportzone.core.ui.adapter.AddressPredictionAdapter
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import com.google.android.libraries.places.api.net.PlacesClient
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

data class AddressSuggestionItem(
    val fullAddress: String,
    val placeId: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)

object AddressAutocompleteHelper {
    private const val TAG = "AddressAutocomplete"
    private const val MAPS_API_KEY_METADATA = "com.google.android.geo.API_KEY"

    interface Controller {
        fun destroy()
    }

    fun getPlacesClient(context: Context): PlacesClient? {
        if (!Places.isInitialized()) {
            val apiKey = try {
                val appInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    context.packageManager.getApplicationInfo(
                        context.packageName,
                        PackageManager.ApplicationInfoFlags.of(PackageManager.GET_META_DATA.toLong())
                    )
                } else {
                    @Suppress("DEPRECATION")
                    context.packageManager.getApplicationInfo(
                        context.packageName,
                        PackageManager.GET_META_DATA
                    )
                }
                appInfo.metaData?.getString(MAPS_API_KEY_METADATA)
            } catch (e: Exception) {
                Log.e(TAG, "Error reading Maps API key: ${e.message}")
                null
            }

            if (apiKey.isNullOrBlank()) {
                Log.w(TAG, "Maps API key not found in metadata")
                return null
            }

            try {
                Places.initializeWithNewPlacesApiEnabled(context.applicationContext, apiKey)
            } catch (e: Exception) {
                Log.w(TAG, "initializeWithNewPlacesApiEnabled failed, trying Places.initialize: ${e.message}")
                try {
                    Places.initialize(context.applicationContext, apiKey)
                } catch (e2: Exception) {
                    Log.e(TAG, "Places.initialize failed: ${e2.message}")
                    return null
                }
            }
        }
        return try {
            Places.createClient(context)
        } catch (e: Exception) {
            Log.e(TAG, "Places.createClient error: ${e.message}")
            null
        }
    }

    fun setupAddressAutocomplete(
        context: Context,
        autoCompleteTextView: MaterialAutoCompleteTextView,
        textInputLayout: TextInputLayout? = null,
        coroutineScope: CoroutineScope,
        threshold: Int = 2,
        debounceMs: Long = 300L,
        onSuggestionSelected: (AddressSuggestionItem) -> Unit
    ): Controller {
        val placesClient = getPlacesClient(context)
        val adapter = AddressPredictionAdapter(context)
        autoCompleteTextView.setAdapter(adapter)
        autoCompleteTextView.threshold = threshold

        var currentSuggestions = listOf<AddressSuggestionItem>()
        var isSelecting = false
        val handler = Handler(Looper.getMainLooper())
        var searchRunnable: Runnable? = null

        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (isSelecting) return

                val query = s?.toString()?.trim().orEmpty()
                textInputLayout?.error = null
                searchRunnable?.let(handler::removeCallbacks)

                if (query.length < threshold) {
                    currentSuggestions = emptyList()
                    adapter.updatePredictions(emptyList())
                    try {
                        autoCompleteTextView.dismissDropDown()
                    } catch (_: Exception) { }
                    return
                }

                val runnable = Runnable {
                    searchAddresses(
                        context = context,
                        placesClient = placesClient,
                        query = query,
                        coroutineScope = coroutineScope
                    ) { suggestions ->
                        val currentText = autoCompleteTextView.text.toString().trim()
                        if (currentText == query) {
                            currentSuggestions = suggestions
                            adapter.updatePredictions(suggestions.map { it.fullAddress })
                            if (suggestions.isNotEmpty()) {
                                try {
                                    autoCompleteTextView.showDropDown()
                                } catch (e: Exception) {
                                    Log.e(TAG, "showDropDown error: ${e.message}")
                                }
                            }
                        }
                    }
                }
                searchRunnable = runnable
                handler.postDelayed(runnable, debounceMs)
            }

            override fun afterTextChanged(s: Editable?) = Unit
        }

        autoCompleteTextView.addTextChangedListener(textWatcher)

        autoCompleteTextView.setOnItemClickListener { _, _, position, _ ->
            isSelecting = true
            val item = currentSuggestions.getOrNull(position)
            if (item != null) {
                autoCompleteTextView.setText(item.fullAddress)
                autoCompleteTextView.setSelection(item.fullAddress.length)
                try {
                    autoCompleteTextView.dismissDropDown()
                } catch (_: Exception) { }
                onSuggestionSelected(item)
            }
            isSelecting = false
        }

        return object : Controller {
            override fun destroy() {
                searchRunnable?.let(handler::removeCallbacks)
                autoCompleteTextView.removeTextChangedListener(textWatcher)
            }
        }
    }

    private fun searchAddresses(
        context: Context,
        placesClient: PlacesClient?,
        query: String,
        coroutineScope: CoroutineScope,
        onResult: (List<AddressSuggestionItem>) -> Unit
    ) {
        if (placesClient == null) {
            queryGeocoderFallback(context, query, coroutineScope, onResult)
            return
        }

        val request = try {
            FindAutocompletePredictionsRequest.builder()
                .setQuery(query)
                .setCountries(listOf("VN"))
                .build()
        } catch (_: Exception) {
            FindAutocompletePredictionsRequest.builder()
                .setQuery(query)
                .build()
        }

        placesClient.findAutocompletePredictions(request)
            .addOnSuccessListener { response ->
                val predictions = response.autocompletePredictions
                if (predictions.isNotEmpty()) {
                    val list = predictions.map { prediction ->
                        AddressSuggestionItem(
                            fullAddress = prediction.getFullText(null).toString(),
                            placeId = prediction.placeId
                        )
                    }
                    onResult(list)
                } else {
                    queryGeocoderFallback(context, query, coroutineScope, onResult)
                }
            }
            .addOnFailureListener { error ->
                Log.w(TAG, "Places API predictions failed: ${error.message}, falling back to Geocoder")
                queryGeocoderFallback(context, query, coroutineScope, onResult)
            }
    }

    private fun queryGeocoderFallback(
        context: Context,
        query: String,
        coroutineScope: CoroutineScope,
        onResult: (List<AddressSuggestionItem>) -> Unit
    ) {
        coroutineScope.launch(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale("vi", "VN"))
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocationName(query, 5)
                val list = addresses?.mapNotNull { address ->
                    val line = address.getAddressLine(0)
                    if (!line.isNullOrBlank()) {
                        AddressSuggestionItem(
                            fullAddress = line,
                            latitude = address.latitude,
                            longitude = address.longitude
                        )
                    } else null
                } ?: emptyList()

                withContext(Dispatchers.Main) {
                    onResult(list)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Geocoder fallback error: ${e.message}")
                withContext(Dispatchers.Main) {
                    onResult(emptyList())
                }
            }
        }
    }
}

