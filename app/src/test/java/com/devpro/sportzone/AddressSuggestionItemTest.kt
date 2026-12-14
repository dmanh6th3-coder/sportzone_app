package com.devpro.sportzone

import com.devpro.sportzone.core.utils.AddressSuggestionItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AddressSuggestionItemTest {

    @Test
    fun createPlacesSuggestion_storesPlaceIdAndAddress() {
        val item = AddressSuggestionItem(
            fullAddress = "123 Đường Cầu Giấy, Quan Hoa, Cầu Giấy, Hà Nội",
            placeId = "ChIJ123456"
        )

        assertEquals("123 Đường Cầu Giấy, Quan Hoa, Cầu Giấy, Hà Nội", item.fullAddress)
        assertEquals("ChIJ123456", item.placeId)
        assertNull(item.latitude)
        assertNull(item.longitude)
    }

    @Test
    fun createGeocoderSuggestion_storesCoordinatesAndAddress() {
        val item = AddressSuggestionItem(
            fullAddress = "Hồ Hoàn Kiếm, Hàng Trống, Hoàn Kiếm, Hà Nội",
            latitude = 21.0285,
            longitude = 105.8542
        )

        assertEquals("Hồ Hoàn Kiếm, Hàng Trống, Hoàn Kiếm, Hà Nội", item.fullAddress)
        assertNull(item.placeId)
        assertNotNull(item.latitude)
        assertNotNull(item.longitude)
        assertEquals(21.0285, item.latitude!!, 0.0001)
        assertEquals(105.8542, item.longitude!!, 0.0001)
    }
}

