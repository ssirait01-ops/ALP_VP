package com.bruce.alp.data.repository

import android.content.Context
import com.bruce.alp.data.model.Exercise
import com.bruce.alp.data.model.MuscleGroup
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

enum class ExerciseLoadState { IDLE, LOADING, READY, FAILED }

data class DownloadProgress(val loaded: Int = 0, val total: Int = 0)

/**
 * Sumber data gerakan: ExerciseDB V1 (versi gratis, https://oss.exercisedb.dev).
 *
 * Alurnya:
 * 1. Server gratis membatasi 25 gerakan per request, jadi 1.500 gerakan = 60 request.
 * 2. Unduhan berjalan sekali, daftar di layar terisi bertahap, dan progres disimpan di HP.
 * 3. Kalau terputus (internet mati / server error), "Coba lagi" melanjutkan dari halaman terakhir.
 * 4. Setelah lengkap, app selalu memakai cache dan tidak memanggil server lagi.
 * 5. Selama belum ada data, tampil 10 gerakan contoh (DummyExerciseRepository).
 *
 * Syarat pemakaian ExerciseDB gratis: non-komersial dan wajib mencantumkan kredit ke AscendAPI.
 */
object ExerciseRepository {

    private const val BASE_URL = "https://oss.exercisedb.dev/api/v1/exercises"
    private const val PAGE_SIZE = 25 // batas maksimum dari server
    private const val MAX_PAGES = 100
    private const val PAGE_DELAY_MS = 250L
    private const val SAVE_EVERY_PAGES = 5
    private const val CACHE_FILE_NAME = "exercises_cache_v2.json"
    private const val LEGACY_CACHE_FILE_NAME = "exercises_cache.json"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _exercises = MutableStateFlow(DummyExerciseRepository.getAll())
    val exercises: StateFlow<List<Exercise>> = _exercises.asStateFlow()

    private val _loadState = MutableStateFlow(ExerciseLoadState.IDLE)
    val loadState: StateFlow<ExerciseLoadState> = _loadState.asStateFlow()

    private val _progress = MutableStateFlow(DownloadProgress())
    val progress: StateFlow<DownloadProgress> = _progress.asStateFlow()

    private var cacheFile: File? = null
    private var started = false

    /** Panggil sekali dari MainActivity.onCreate. Aman dipanggil berulang. */
    fun init(context: Context) {
        if (started) return
        started = true
        val dir = context.applicationContext.filesDir
        cacheFile = File(dir, CACHE_FILE_NAME)
        // Cache versi lama bisa tidak lengkap, jadi dibuang saja.
        File(dir, LEGACY_CACHE_FILE_NAME).delete()
        load()
    }

    /** Dipanggil tombol "Coba lagi": melanjutkan unduhan dari halaman terakhir yang tersimpan. */
    fun retry() {
        if (_loadState.value == ExerciseLoadState.LOADING) return
        load()
    }

    fun getAll(): List<Exercise> = _exercises.value

    fun getById(id: String): Exercise? = _exercises.value.firstOrNull { it.id == id }

    /**
     * Mencari gerakan untuk item jadwal: pakai [exerciseId] kalau ada, kalau tidak
     * cocokkan lewat nama (sama persis dulu, lalu semua kata nama ada di nama gerakan;
     * kalau banyak yang cocok, ambil nama terpendek). Null = tidak ketemu.
     */
    fun resolve(exerciseId: String?, name: String): Exercise? {
        val list = _exercises.value
        if (exerciseId != null) {
            list.firstOrNull { it.id == exerciseId }?.let { return it }
        }
        val query = name.trim().lowercase()
        if (query.isEmpty()) return null
        list.firstOrNull { it.name.equals(query, ignoreCase = true) }?.let { return it }
        val words = query.split(Regex("\\s+"))
        return list
            .filter { exercise ->
                val text = exercise.name.lowercase()
                words.all { text.contains(it) }
            }
            .minByOrNull { it.name.length }
    }

    private fun load() {
        _loadState.value = ExerciseLoadState.LOADING
        scope.launch {
            try {
                val cache = readCache()
                val items = cache?.items ?: JSONArray()

                if (items.length() > 0) {
                    publish(items)
                    _progress.value = DownloadProgress(items.length(), _progress.value.total)
                }

                if (cache?.complete == true) {
                    _loadState.value = ExerciseLoadState.READY
                    return@launch
                }

                download(items, cache?.nextCursor)
                _loadState.value = ExerciseLoadState.READY
            } catch (e: Exception) {
                // Data yang sudah terunduh tetap dipakai; sisanya bisa dilanjutkan lewat "Coba lagi".
                _loadState.value = ExerciseLoadState.FAILED
            }
        }
    }

    // ---------- Unduh ----------

    private suspend fun download(items: JSONArray, startCursor: String?) {
        var cursor: String? = startCursor
        var pages = 0
        // Hasil parsing disimpan terus, jadi tiap halaman baru cukup di-parse sekali
        // dan daftar di layar bisa diperbarui setiap halaman tanpa memproses ulang semuanya.
        val parsed = ArrayList<Exercise>(parseItems(items))

        try {
            while (true) {
                val json = JSONObject(httpGetWithRetry(pageUrl(cursor)))
                val data = json.optJSONArray("data") ?: JSONArray()
                for (i in 0 until data.length()) {
                    val item = data.getJSONObject(i)
                    items.put(item)
                    parseItem(item)?.let(parsed::add)
                }

                val meta = json.optJSONObject("meta")
                val total = meta?.optInt("total", 0) ?: 0
                val next = meta?.optString("nextCursor").orEmpty()
                val hasNext = meta?.optBoolean("hasNextPage") == true && next.isNotEmpty() && data.length() > 0
                cursor = if (hasNext) next else null

                pages++
                _progress.value = DownloadProgress(items.length(), total)

                // Tampilkan tiap halaman begitu selesai: daftar sudah bisa dipakai sejak 25 gerakan pertama.
                if (parsed.isNotEmpty()) _exercises.value = parsed.toList()
                if (cursor == null || pages % SAVE_EVERY_PAGES == 0) {
                    writeCache(items, complete = cursor == null, nextCursor = cursor)
                }

                if (cursor == null) return
                if (pages >= MAX_PAGES) throw IOException("Terlalu banyak halaman")
                delay(PAGE_DELAY_MS)
            }
        } catch (e: Exception) {
            // Simpan progres supaya "Coba lagi" bisa melanjutkan, bukan mengulang dari awal.
            if (items.length() > 0) {
                publish(items)
                writeCache(items, complete = false, nextCursor = cursor)
            }
            throw e
        }
    }

    private fun pageUrl(cursor: String?): String = buildString {
        append(BASE_URL).append("?limit=").append(PAGE_SIZE)
        if (cursor != null) append("&after=").append(cursor)
    }

    private suspend fun httpGetWithRetry(url: String): String {
        var lastError: IOException? = null
        repeat(4) { attempt ->
            try {
                return httpGet(url)
            } catch (e: IOException) {
                lastError = e
                // 429 = terlalu banyak request, tunggu lebih lama.
                val wait = if (e.message?.contains("429") == true) 4_000L else 1_500L
                delay(wait * (attempt + 1))
            }
        }
        throw lastError ?: IOException("Gagal mengunduh")
    }

    private fun httpGet(url: String): String {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 20_000
            setRequestProperty("Accept", "application/json")
        }
        try {
            val code = connection.responseCode
            if (code != HttpURLConnection.HTTP_OK) throw IOException("HTTP $code")
            return connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    // ---------- Cache ----------

    private class CacheData(
        val items: JSONArray,
        val complete: Boolean,
        val nextCursor: String?,
    )

    private fun readCache(): CacheData? {
        val file = cacheFile ?: return null
        if (!file.exists()) return null
        return try {
            val json = JSONObject(file.readText())
            CacheData(
                items = json.getJSONArray("items"),
                complete = json.optBoolean("complete", false),
                nextCursor = json.optString("nextCursor").takeIf { it.isNotEmpty() && it != "null" },
            )
        } catch (e: Exception) {
            file.delete() // cache rusak -> unduh ulang
            null
        }
    }

    private fun writeCache(items: JSONArray, complete: Boolean, nextCursor: String?) {
        val file = cacheFile ?: return
        val text = JSONObject()
            .put("complete", complete)
            .put("nextCursor", nextCursor ?: "")
            .put("items", items)
            .toString()
        // Tulis ke file sementara dulu supaya cache tidak rusak kalau proses terputus.
        val temp = File(file.parentFile, "$CACHE_FILE_NAME.tmp")
        temp.writeText(text)
        if (!temp.renameTo(file)) {
            file.writeText(text)
            temp.delete()
        }
    }

    // ---------- Parsing ----------

    private fun publish(items: JSONArray) {
        val parsed = parseItems(items)
        if (parsed.isNotEmpty()) _exercises.value = parsed
    }

    private fun parseItems(items: JSONArray): List<Exercise> {
        val result = ArrayList<Exercise>(items.length())
        for (i in 0 until items.length()) {
            val item = items.optJSONObject(i) ?: continue
            parseItem(item)?.let(result::add)
        }
        return result
    }

    private fun parseItem(item: JSONObject): Exercise? {
        val id = item.optString("exerciseId")
        val name = item.optString("name")
        if (id.isEmpty() || name.isEmpty()) return null

        val bodyParts = item.optJSONArray("bodyParts").toStringList()
        val equipments = item.optJSONArray("equipments").toStringList()
        val stepPrefix = Regex("^Step:\\s*\\d+\\s*")

        return Exercise(
            id = id,
            name = name.toTitleCase(),
            muscle = mapBodyPart(bodyParts.firstOrNull()),
            equipment = equipments.joinToString(", ") { it.toTitleCase() }.ifEmpty { "-" },
            level = null,
            steps = item.optJSONArray("instructions").toStringList()
                .map { it.replace(stepPrefix, "") },
            imageUrl = item.optString("gifUrl").takeIf { it.isNotEmpty() },
            targetMuscles = item.optJSONArray("targetMuscles").toStringList()
                .map { it.toTitleCase() },
            secondaryMuscles = item.optJSONArray("secondaryMuscles").toStringList()
                .map { it.toTitleCase() },
        )
    }

    private fun mapBodyPart(bodyPart: String?): MuscleGroup = when (bodyPart) {
        "chest" -> MuscleGroup.DADA
        "back" -> MuscleGroup.PUNGGUNG
        "shoulders" -> MuscleGroup.BAHU
        "upper arms", "lower arms" -> MuscleGroup.LENGAN
        "upper legs", "lower legs" -> MuscleGroup.KAKI
        "waist" -> MuscleGroup.PERUT
        else -> MuscleGroup.LAINNYA // neck, cardio, dll.
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return List(length()) { index -> optString(index) }.filter { it.isNotEmpty() }
    }

    private fun String.toTitleCase(): String =
        split(" ").joinToString(" ") { word ->
            word.replaceFirstChar { char -> char.uppercaseChar() }
        }
}
