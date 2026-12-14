package com.devpro.sportzone.core.repository

import android.content.ContentResolver
import android.net.Uri
import com.devpro.sportzone.core.network.RetrofitInstance
import com.devpro.sportzone.core.network.model.CloudinaryResponse
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CloudinaryRepository @Inject constructor() {

    private val uploadPreset = "sportzone_upload"

    suspend fun uploadImage(
        contentResolver: ContentResolver,
        cacheDir: File,
        imageUri: Uri
    ): Result<CloudinaryResponse> {
        return try {
            val file = if (imageUri.scheme == "file") {
                File(imageUri.path!!)
            } else {
                uriToFile(contentResolver, cacheDir, imageUri)
            }

            val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
            val filePart = MultipartBody.Part.createFormData("file", file.name, requestFile)
            val presetBody = uploadPreset.toRequestBody("text/plain".toMediaTypeOrNull())

            val response = RetrofitInstance.api.uploadImage(filePart, presetBody)
            Result.success(response)
        } catch (e: retrofit2.HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            android.util.Log.e("CloudinaryUpload", "HTTP ${e.code()}: $errorBody")
            Result.failure(Exception(errorBody ?: e.message()))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun uriToFile(contentResolver: ContentResolver, cacheDir: File, uri: Uri): File {
        val inputStream = contentResolver.openInputStream(uri)
            ?: throw IllegalArgumentException("Không đọc được ảnh từ Uri")

        val tempFile = File(cacheDir, "upload_${System.currentTimeMillis()}.jpg")
        FileOutputStream(tempFile).use { output ->
            inputStream.copyTo(output)
        }
        inputStream.close()
        return tempFile
    }
}
