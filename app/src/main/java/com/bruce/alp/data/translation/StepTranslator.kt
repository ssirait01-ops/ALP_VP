package com.bruce.alp.data.translation

import android.content.Context
import com.google.android.gms.tasks.Task
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Menerjemahkan langkah gerakan (Inggris -> Indonesia) di HP dengan ML Kit,
 * hanya saat sebuah gerakan dibuka. Hasilnya disimpan di file lokal,
 * jadi gerakan yang sama tidak diterjemahkan dua kali.
 *
 * Pertama kali dipakai, ML Kit mengunduh model bahasa sekali (sekitar 30 MB, perlu internet).
 */
object StepTranslator {

    private val options = TranslatorOptions.Builder()
        .setSourceLanguage(TranslateLanguage.ENGLISH)
        .setTargetLanguage(TranslateLanguage.INDONESIAN)
        .build()

    private val translator: Translator by lazy { Translation.getClient(options) }
    private val mutex = Mutex()
    private var cache: JSONObject? = null

    /** Mengembalikan langkah berbahasa Indonesia, atau null kalau gagal (mis. tanpa internet pertama kali). */
    suspend fun translate(context: Context, exerciseId: String, steps: List<String>): List<String>? =
        withContext(Dispatchers.IO) {
            if (steps.isEmpty()) return@withContext steps
            val file = File(context.applicationContext.filesDir, CACHE_FILE)

            mutex.withLock { loadCache(file).optJSONArray(exerciseId) }?.let { saved ->
                if (saved.length() == steps.size) {
                    return@withContext List(saved.length()) { saved.getString(it) }
                }
            }

            try {
                translator.downloadModelIfNeeded(DownloadConditions.Builder().build()).await()
                val result = steps.map { translator.translate(it).await() }
                mutex.withLock {
                    val json = loadCache(file)
                    json.put(exerciseId, JSONArray(result))
                    file.writeText(json.toString())
                }
                result
            } catch (e: Exception) {
                null
            }
        }

    private fun loadCache(file: File): JSONObject {
        cache?.let { return it }
        val loaded = try {
            if (file.exists()) JSONObject(file.readText()) else JSONObject()
        } catch (e: Exception) {
            JSONObject()
        }
        cache = loaded
        return loaded
    }

    private const val CACHE_FILE = "steps_id_cache_v1.json"
}

private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { cont.resume(it) }
    addOnFailureListener { cont.resumeWithException(it) }
    addOnCanceledListener { cont.cancel() }
}
