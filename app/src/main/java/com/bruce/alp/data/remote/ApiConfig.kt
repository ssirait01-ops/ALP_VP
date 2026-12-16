package com.bruce.alp.data.remote

object ApiConfig {
    /**
     * Alamat backend (folder `backend/`).
     * - Emulator Android Studio: http://10.0.2.2:3000/api/  (10.0.2.2 = laptop yang menjalankan emulator)
     * - HP asli di Wi-Fi yang sama: ganti dengan IP laptop, mis. http://192.168.1.10:3000/api/
     * Harus diakhiri tanda "/".
     */
    const val BASE_URL = "http://10.0.2.2:3000/api/"
}
