package com.devpro.sportzone.core.ui.dialog

import android.Manifest
import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Geocoder
import android.os.Bundle
import android.util.Log
import android.view.Window
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toDrawable
import com.devpro.sportzone.core.utils.AddressAutocompleteHelper
import com.devpro.sportzone.core.utils.AddressSuggestionItem
import com.devpro.sportzone.databinding.DialogEditAddressBinding
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.net.FetchPlaceRequest
import com.google.android.libraries.places.api.net.PlacesClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class EditAddressDialog(
    private val context: Context,
    private val currentAddress: String,
    private val onSave: (address: String) -> Unit,
) : Dialog(context) {

    private lateinit var binding: DialogEditAddressBinding
    private var googleMap: GoogleMap? = null
    private var placesClient: PlacesClient? = null
    private val dialogScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var autocompleteController: AddressAutocompleteHelper.Controller? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogEditAddressBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        setCancelable(true)

        // Initialize MapView
        binding.mapView.onCreate(savedInstanceState)
        binding.mapView.onResume()

        if (currentAddress.isNotBlank() && currentAddress != "Chưa cập nhật địa chỉ") {
            binding.edtAddress.setText(currentAddress)
        }

        setupAddressSuggestions()

        binding.mapView.getMapAsync { map ->
            googleMap = map
            map.uiSettings.isZoomControlsEnabled = true

            val defaultLatLng = LatLng(10.7769, 106.7009) // TP.HCM default
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLatLng, 12f))

            if (currentAddress.isNotBlank() && currentAddress != "Chưa cập nhật địa chỉ") {
                updateMapFromAddress(currentAddress)
            }

            map.setOnMapClickListener { latLng ->
                updateAddressFromLatLng(latLng)
            }
        }

        binding.tilAddress.setEndIconOnClickListener {
            val inputAddress = binding.edtAddress.text.toString().trim()
            if (inputAddress.isNotEmpty()) {
                updateMapFromAddress(inputAddress)
            }
        }

        binding.btnMyLocation.setOnClickListener {
            fetchMyLocation()
        }

        binding.btnSave.setOnClickListener {
            val newAddress = binding.edtAddress.text.toString().trim()
            if (newAddress.isEmpty()) {
                Toast.makeText(context, "Vui lòng nhập địa chỉ giao hàng", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            onSave(newAddress)
            dismiss()
        }

        binding.btnCancel.setOnClickListener {
            dismiss()
        }

        setOnDismissListener {
            autocompleteController?.destroy()
            dialogScope.cancel()
            try {
                binding.mapView.onPause()
                binding.mapView.onDestroy()
            } catch (e: Exception) {
                Log.e(TAG, "MapView destroy error: ${e.message}")
            }
        }
    }

    private fun setupAddressSuggestions() {
        placesClient = AddressAutocompleteHelper.getPlacesClient(context)
        autocompleteController = AddressAutocompleteHelper.setupAddressAutocomplete(
            context = context,
            autoCompleteTextView = binding.edtAddress,
            textInputLayout = binding.tilAddress,
            coroutineScope = dialogScope,
            threshold = 2,
            onSuggestionSelected = { suggestion ->
                handleSuggestionSelected(suggestion)
            }
        )
    }

    private fun handleSuggestionSelected(suggestion: AddressSuggestionItem) {
        if (!suggestion.placeId.isNullOrEmpty()) {
            fetchPlace(suggestion.placeId, suggestion.fullAddress)
        } else if (suggestion.latitude != null && suggestion.longitude != null) {
            val latLng = LatLng(suggestion.latitude, suggestion.longitude)
            googleMap?.clear()
            googleMap?.addMarker(MarkerOptions().position(latLng).title(suggestion.fullAddress))
            googleMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 16f))
        } else {
            updateMapFromAddress(suggestion.fullAddress)
        }
    }

    private fun fetchPlace(placeId: String, fallbackAddress: String) {
        val client = placesClient ?: AddressAutocompleteHelper.getPlacesClient(context) ?: run {
            updateMapFromAddress(fallbackAddress)
            return
        }

        val request = FetchPlaceRequest.newInstance(
            placeId,
            listOf(Place.Field.FORMATTED_ADDRESS, Place.Field.LOCATION)
        )
        client.fetchPlace(request)
            .addOnSuccessListener { response ->
                if (!isShowing) return@addOnSuccessListener
                val place = response.place
                val latLng = place.location
                if (latLng != null) {
                    googleMap?.clear()
                    googleMap?.addMarker(
                        MarkerOptions().position(latLng).title(place.formattedAddress ?: fallbackAddress)
                    )
                    googleMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 16f))
                } else {
                    updateMapFromAddress(place.formattedAddress ?: fallbackAddress)
                }
            }
            .addOnFailureListener { error ->
                Log.e(TAG, "Failed to load selected address: ${error.message}")
                updateMapFromAddress(fallbackAddress)
            }
    }

    private fun setAddressText(address: String) {
        binding.edtAddress.setText(address)
        binding.edtAddress.setSelection(address.length)
    }

    private fun updateMapFromAddress(addressText: String) {
        if (addressText.isBlank() || googleMap == null) return
        dialogScope.launch(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale.getDefault())
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocationName(addressText, 1)
                if (!addresses.isNullOrEmpty()) {
                    val location = addresses[0]
                    val latLng = LatLng(location.latitude, location.longitude)
                    withContext(Dispatchers.Main) {
                        googleMap?.clear()
                        googleMap?.addMarker(MarkerOptions().position(latLng).title("Địa chỉ giao hàng"))
                        googleMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 16f))
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Geocoder error: ${e.message}")
            }
        }
    }

    private fun updateAddressFromLatLng(latLng: LatLng) {
        if (googleMap == null) return
        googleMap?.clear()
        googleMap?.addMarker(MarkerOptions().position(latLng).title("Vị trí đã chọn"))
        googleMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 16f))

        dialogScope.launch(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale.getDefault())
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)
                if (!addresses.isNullOrEmpty()) {
                    val fullAddress = addresses[0].getAddressLine(0) ?: ""
                    withContext(Dispatchers.Main) {
                        if (fullAddress.isNotEmpty()) {
                            setAddressText(fullAddress)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Geocoder error: ${e.message}")
            }
        }
    }

    private fun fetchMyLocation() {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

        if (!hasFine && !hasCoarse) {
            Toast.makeText(context, "Vui lòng cấp quyền vị trí để lấy vị trí hiện tại của bạn.", Toast.LENGTH_SHORT).show()
            val activity = context as? Activity
            if (activity != null) {
                ActivityCompat.requestPermissions(
                    activity,
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ),
                    1001
                )
            }
            return
        }

        try {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    val currentLatLng = LatLng(location.latitude, location.longitude)
                    updateAddressFromLatLng(currentLatLng)
                } else {
                    Toast.makeText(context, "Không thể lấy vị trí hiện tại. Hãy kiểm tra GPS.", Toast.LENGTH_SHORT).show()
                }
            }.addOnFailureListener { e ->
                Toast.makeText(context, "Lỗi định vị: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        } catch (e: SecurityException) {
            Toast.makeText(context, "Lỗi quyền vị trí: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private companion object {
        const val TAG = "EditAddressDialog"
    }
}
