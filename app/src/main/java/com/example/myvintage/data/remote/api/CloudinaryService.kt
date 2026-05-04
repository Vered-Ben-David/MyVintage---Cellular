package com.example.myvintage.data.remote.api

import android.net.Uri
import android.content.Context
import com.example.myvintage.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.DataOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

object CloudinaryService {

    private val cloudName = BuildConfig.CLOUDINARY_CLOUD_NAME
    private val uploadPreset = BuildConfig.CLOUDINARY_UPLOAD_PRESET

    suspend fun uploadImage(context: Context, imageUri: Uri): String? {
        return withContext(Dispatchers.IO) {
            try {
                val url = URL("https://api.cloudinary.com/v1_1/$cloudName/image/upload")
                val connection = url.openConnection() as HttpURLConnection
                val boundary = "Boundary-${UUID.randomUUID()}"

                connection.doOutput = true
                connection.requestMethod = "POST"
                connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")

                val inputStream = context.contentResolver.openInputStream(imageUri)
                val imageBytes = inputStream?.readBytes() ?: return@withContext null
                inputStream.close()

                val outputStream = DataOutputStream(connection.outputStream)

                outputStream.writeBytes("--$boundary\r\n")
                outputStream.writeBytes("Content-Disposition: form-data; name=\"upload_preset\"\r\n\r\n")
                outputStream.writeBytes("$uploadPreset\r\n")

                outputStream.writeBytes("--$boundary\r\n")
                outputStream.writeBytes("Content-Disposition: form-data; name=\"file\"; filename=\"image.jpg\"\r\n")
                outputStream.writeBytes("Content-Type: image/jpeg\r\n\r\n")
                outputStream.write(imageBytes)
                outputStream.writeBytes("\r\n")
                outputStream.writeBytes("--$boundary--\r\n")
                outputStream.flush()
                outputStream.close()

                val responseCode = connection.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val response = connection.inputStream.bufferedReader().readText()
                    val urlStart = response.indexOf("\"secure_url\":\"") + 14
                    val urlEnd = response.indexOf("\"", urlStart)
                    response.substring(urlStart, urlEnd).replace("\\/", "/")
                } else {
                    null
                }
            } catch (e: Exception) {
                null
            }
        }
    }
}