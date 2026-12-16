package com.bruce.alp.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** Error dari server atau jaringan; [message] sudah berupa kalimat yang boleh ditampilkan ke user. */
class ApiException(message: String, val status: Int = 0) : Exception(message)

/**
 * Klien HTTP sederhana ke backend (HttpURLConnection + org.json, sama seperti ExerciseRepository),
 * jadi tidak perlu library tambahan.
 */
object ApiClient {

    /**
     * Memanggil endpoint backend. Mengembalikan body JSON, atau null kalau body kosong (mis. 204).
     * Melempar [ApiException] untuk status non-2xx (pesan dari server) dan gangguan jaringan.
     */
    suspend fun request(
        method: String,
        path: String,
        body: JSONObject? = null,
        token: String? = TokenStore.get(),
    ): JSONObject? = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(ApiConfig.BASE_URL + path.trimStart('/')).openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 8_000
                readTimeout = 15_000
                setRequestProperty("Accept", "application/json")
                if (token != null) setRequestProperty("Authorization", "Bearer $token")
                if (body != null) {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                }
            }

            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()

            if (status in 200..299) {
                if (text.isBlank()) null else JSONObject(text)
            } else {
                val message = runCatching { JSONObject(text).optString("error") }.getOrNull().orEmpty()
                throw ApiException(message.ifBlank { "Server error ($status)." }, status)
            }
        } catch (e: ApiException) {
            throw e
        } catch (e: IOException) {
            throw ApiException("Tidak bisa terhubung ke server. Pastikan backend sudah jalan dan alamatnya benar.")
        } catch (e: JSONException) {
            throw ApiException("Respons server tidak bisa dibaca.")
        } finally {
            connection?.disconnect()
        }
    }
}
