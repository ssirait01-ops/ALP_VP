# ALP Backend

REST API untuk aplikasi gym ALP. Stack: **Express 4**, **Prisma 6**, **SQLite**, JWT.

## Menjalankan (pertama kali)

Butuh Node.js 18 atau lebih baru. Buka folder `backend` di VS Code, lalu di terminal:

```bash
npm install
copy .env.example .env      # Windows (di Mac/Linux: cp .env.example .env)
npx prisma db push          # membuat database SQLite (prisma/dev.db)
npm run seed                # opsional: akun demo demo@alp.test / password123
npm run dev                 # server jalan di http://localhost:3000
```

Cek: buka http://localhost:3000/api/health, harus muncul `{"status":"ok",...}`.

Skrip lain: `npm test` (tes logika streak/poin), `npm run db:studio` (lihat isi database).

Setelah mengubah `prisma/schema.prisma`, jalankan lagi `npx prisma db push`.

## Menyambungkan dari Android

| Dijalankan di | Base URL |
|---|---|
| Emulator Android Studio | `http://10.0.2.2:3000/api/` |
| HP asli (satu Wi-Fi dengan laptop) | `http://<IP-laptop>:3000/api/` (cek dengan `ipconfig`) |

Karena memakai `http` (bukan `https`), aplikasi Android perlu `android:usesCleartextTraffic="true"`
di tag `<application>` pada `AndroidManifest.xml` selama masa pengembangan.
Izin `INTERNET` sudah ada. Di HP asli, firewall Windows mungkin perlu mengizinkan Node.js.

Semua endpoint selain register, login, dan health butuh header:
`Authorization: Bearer <token>`. Token didapat dari register/login.

Format error selalu: `{ "error": "pesan dalam bahasa Indonesia" }` dengan status 400/401/404/409.

## Endpoint

### Auth
| Method | Path | Body | Hasil |
|---|---|---|---|
| POST | `/api/auth/register` | `{ email, username, password }` | 201 `{ token, user }` |
| POST | `/api/auth/login` | `{ email, password }` | 200 `{ token, user }` |

Password minimal 6 karakter. Username 3-30 karakter (huruf, angka, `.`, `_`).

### Profil
| Method | Path | Keterangan |
|---|---|---|
| GET | `/api/me` | Profil sendiri (termasuk `email`, `currentStreak`) |
| PATCH | `/api/me` | Ubah `username`, `bio`, `photoUrl`, `goal`, `level`, `favoriteGym` (semua opsional) |
| GET | `/api/users/:username` | Profil publik user lain |

`goal`: `BULKING` / `CUTTING` / `MAINTAIN`. `level`: `BEGINNER` / `INTERMEDIATE` / `ADVANCED`.
Field `postsCount`, `followersCount`, `followingCount` selalu 0 (fitur teman belum ada).

### Jadwal
| Method | Path | Keterangan |
|---|---|---|
| GET | `/api/schedules` | Semua jadwal milik user: `{ schedules: [...] }` |
| POST | `/api/schedules` | Buat jadwal, 201 `{ schedule }` |
| GET | `/api/schedules/:id` | Satu jadwal |
| PUT | `/api/schedules/:id` | Ganti seluruh isi jadwal (termasuk daftar gerakan) |
| PATCH | `/api/schedules/:id/active` | `{ isActive: true/false }` |
| DELETE | `/api/schedules/:id` | 204 tanpa isi |

Bentuk jadwal (mengikuti `WorkoutSchedule` di aplikasi):

```json
{
  "id": "cm...",
  "name": "Push (Dorong)",
  "days": ["MONDAY", "THURSDAY"],
  "time": "18:00",
  "exercises": [
    { "name": "Barbell Bench Press", "sets": 4, "reps": 8, "exerciseId": "abc123" }
  ],
  "isActive": true,
  "reminderEnabled": true,
  "updatedAtMillis": 1797241222873
}
```

`days` memakai nama `java.time.DayOfWeek`, `time` format 24 jam `HH:mm`.
`id` dibuat server; aplikasi sebaiknya memakai id dari respons.

### Sesi latihan, poin, streak
| Method | Path | Keterangan |
|---|---|---|
| POST | `/api/workouts` | Dipanggil saat sesi selesai (lihat di bawah) |
| GET | `/api/workouts?limit=50` | Riwayat sesi, terbaru dulu |
| GET | `/api/stats/progress?weeks=12` | `summary`, `weekly` (per minggu), `recent` |
| GET | `/api/stats/streak` | `current`, `longest`, `week` (status Senin-Minggu) |
| GET | `/api/stats/points` | `totalPoints`, `level`, `entries`, `rules` |
| GET | `/api/stats/calendar?month=2026-12` | Status tiap tanggal + kepatuhan bulan itu |

`POST /api/workouts`:

```json
{ "name": "Push (Dorong)", "durationMinutes": 62, "scheduleId": "cm...",
  "volumeKg": 5400, "completedSets": 15, "totalSets": 15, "date": "2026-12-15" }
```

Hanya `name` dan `durationMinutes` yang wajib; `date` default hari ini (tidak boleh masa depan).
Respons 201: `{ workout, pointsAwarded, totalPoints, streak: { current, longest } }`.

Status kalender: `COMPLETED`, `MISSED`, `SCHEDULED`, `REST`.

## Aturan poin (ubah di `src/domain/points.js`)

- Sesi di hari yang ada di jadwal aktif: +10. Sesi di luar jadwal: +5.
- Streak kelipatan 7 hari: bonus +50. Kelipatan 30 hari: bonus +200.
- Bonus streak hanya untuk sesi hari ini, dan sekali per tanggal.
- Level: Pemula 0, Konsisten 200, Atlet 500, Legenda 1000.

Streak dihitung seperti `StreakCalculator.kt` di aplikasi: hari istirahat tidak memutus streak,
satu hari terjadwal yang terlewat mereset ke 0. Tanggal memakai jam lokal server.

## Mencoba dengan curl

```bash
curl -X POST http://localhost:3000/api/auth/login -H "Content-Type: application/json" \
  -d "{\"email\":\"demo@alp.test\",\"password\":\"password123\"}"

curl http://localhost:3000/api/schedules -H "Authorization: Bearer <token>"
```

## Struktur

```
backend/
  prisma/schema.prisma   model database
  prisma/seed.js         data demo
  src/app.js             Express app (middleware + route)
  src/server.js          titik masuk
  src/routes/            auth, users, schedules, workouts, stats
  src/domain/            logika streak, poin, progres (murni, ada tesnya)
  src/middleware/        auth JWT, penanganan error
  tests/                 npm test
```

Catatan: ini untuk pengembangan. Sebelum dipublikasikan, ganti `JWT_SECRET`, pakai HTTPS,
dan batasi CORS.
