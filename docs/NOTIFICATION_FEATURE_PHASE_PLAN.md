# Notification Feature — Phased Implementation Plan

Tanggal: 26 November 2026  
Status: **planning** — belum ada perubahan kode untuk fitur ini  
Terkait: `docs/BACKEND_API_INTEGRATION_PLAN.md` Phase 8 (P-23)

---

## 1. Kondisi saat ini

Fitur notifikasi saat ini **belum berjalan**; hanya toggle kosmetik.

### Status implementasi fase

| Phase | Status | Catatan |
|---|---|---|
| N0 | **done (dengan catatan)** | DTO `GET /api/foods/new`, `NotificationSettings`, `NotificationLogEntity` + DAO, Room v3 + migrasi 2→3, unit test, dan instrumentation migration test sudah ada. Kontrak endpoint terverifikasi; cursor yang benar adalah `since`, `items` berisi preview minimal. |
| N1 | **done** | Permission `POST_NOTIFICATIONS`, channel, toggle persisten, denied rationale + link settings, scheduler WorkManager 15 menit, dan reschedule saat app restart. |
| N2 | **done** | `NotificationPoller` + worker polling `GET /api/foods/new?since=...`, cursor `server_time`, dedupe `notification_log`, baseline poll tanpa notifikasi, serialized poll+commit, dan location cache dari map center (tanpa background GPS). |
| N3 | **done** | Notifikasi lokal via channel `new_nearby_listings` (judul + porsi), small icon, PendingIntent unik, deep link ke detail listing untuk warm & cold start. |
| N4 | **done** | `NotificationPolicy` untuk quiet hours, daily cap, cooldown; logout cleanup (`NotificationLifecycle`) menghapus cursor/log/runtime/location dan membatalkan worker; izin dicabut menonaktifkan polling; cek session sebelum posting. |
| N5 | **done** | MockWebServer contract, poller failure, Room DAO, Compose toggle, policy tests, worker failure mapping, feature flag, logging. Reboot fisik: `notification_log`/cursor persist dan poll berikutnya `new=0` (tidak ada duplikat). |

| Item | Kondisi |
|---|---|
| Toggle di Profile | Ada di `ui/components/ProfileSections.kt`, tetapi memakai `remember { mutableStateOf(false) }` |
| Persistensi pilihan | Tidak ada; toggle kembali OFF setelah keluar/masuk Profile atau restart |
| `POST_NOTIFICATIONS` | Tidak ada di `AndroidManifest.xml` |
| Runtime permission | Tidak pernah diminta |
| Notification channel | Tidak ada |
| `NotificationManager` / `NotificationCompat` | Tidak dipakai |
| Worker polling | Tidak ada |
| Endpoint backend | `GET /api/foods/new` sudah tersedia |
| Push/FCM | Tidak ada; mekanisme yang disepakati adalah polling |

### Kontrak API yang sudah diverifikasi

``` 
GET /api/foods/new?lat=-7.978&lng=112.634&radiusKm=10&since=2026-11-25T00:00:00.000Z
Authorization: Bearer <token>
``` 

Respons:

```json
{
  "server_time": "2026-11-26T13:12:21.293Z",
  "count": 2,
  "items": [
    {
      "food_id": "food_notif180746",
      "title": "Notification Probe",
      "quantity_portions": 1,
      "quantity_unit": "bungkus",
      "created_at": "2026-11-26T11:07:46.745Z"
    }
  ]
}
```

Catatan hasil verifikasi:
- `lat` + `lng` wajib; tanpa keduanya server mengembalikan `400`.
- Cursor yang benar adalah **`since`**, bukan `server_time`; `server_time` di body respons adalah nilai untuk poll berikutnya.
- `radiusKm` didukung.
- `items` berisi preview minimal (id, title, portions, unit, created_at), bukan full listing; endpoint juga tidak mengembalikan listing milik user yang meminta.

---

## 2. Tujuan dan non-tujuan

### Tujuan
- Toggle notifikasi benar-benar tersimpan.
- Izin notifikasi diminta dengan benar di Android 13+.
- Notifikasi lokal muncul untuk listing baru yang **approved**, **available**, dan berada dalam radius tertentu.
- Tidak ada notifikasi duplikat setelah reboot, app restart, atau poll berulang.
- Tap notifikasi membuka detail listing.
- Logout membersihkan cursor, antrean, dan log agar akun berbeda tidak saling bocor.
- Ada batas anti-spam: dedupe, cooldown, quiet hours, dan daily cap.

### Non-tujuan (fase ini)
- Push notification real-time via FCM.
- Notifikasi untuk status listing milik sendiri (misalnya “listing kamu di-approve”).
- Notification center / inbox di dalam aplikasi.
- Notifikasi volunteer/admin.
- Sinkronisasi pengaturan notifikasi antar-device.

---

## 3. Arsitektur target

```
Profile toggle / permission
        │
        ▼
NotificationSettings (SharedPreferences)
        │
        ▼
NotificationScheduler (WorkManager)
        │
        ▼
NotificationPollWorker
        │  GET /api/foods/new?lat&lng&radiusKm&server_time
        ▼
NotificationPoller
   ├─ baseline cursor (first run: prime only, no notification)
   ├─ dedupe by food_id (Room)
   ├─ filter own/inactive/rejected listings
   ├─ policy: quiet hours + daily cap + cooldown
   ├─ upsert preview ke Room
   └─ NotificationHelper → NotificationManagerCompat
                                │
                                ▼
                    Tap → MainActivity → Home detail
```

Prinsip:
- WorkManager menangani jadwal, constraint network, dan retry.
- Cursor disimpan dari `server_time` server, bukan waktu perangkat.
- Dedupe disimpan di Room agar tahan reboot.
- Polling pertama hanya “priming” cursor; tidak memunculkan notifikasi lama.
- Tidak ada notifikasi jika user logout atau toggle OFF.

---

## 4. Perubahan data dan konfigurasi

### 4.1 Preferensi (tanpa dependency baru)

Gunakan `SharedPreferences` seperti pola `TokenStore`, untuk menghindari penambahan DataStore pada fase ini.

`NotificationSettings`:

| Key | Tipe | Default | Fungsi |
|---|---|---|---|
| `enabled` | Boolean | false | Toggle user |
| `radius_km` | Int | 10 | Radius notifikasi |
| `quiet_start` | Int (0–23) | 22 | Awal quiet hours |
| `quiet_end` | Int (0–23) | 7 | Akhir quiet hours |
| `daily_cap` | Int | 5 | Maksimal notifikasi/hari |
| `notified_today` | Int | 0 | Counter harian |
| `counter_date` | String | "" | Tanggal counter (`yyyy-MM-dd`) |
| `last_notified_at` | Long | 0 | Cooldown terakhir |

Cursor dan dedupe disimpan di Room, bukan di preferences.

### 4.2 Room (schema v3)

1. `SyncStateEntity`
   - Tambah scope `SCOPE_NOTIFICATIONS = "notifications"`.
   - `cursor` menyimpan `server_time`.
   - `lastSyncedAt` menyimpan waktu poll terakhir.

2. `NotificationLogEntity` (baru)
   ```kotlin
   @Entity(tableName = "notification_log")
   data class NotificationLogEntity(
       @PrimaryKey val foodId: String,
       val notifiedAt: Long,
   )
   ```
   - Mencegah duplikat setelah reboot.
   - Dipangkas otomatis (mis. > 500 baris / > 30 hari).

3. Migrasi `2 → 3`
   - `CREATE TABLE notification_log (...)`
   - Tidak ada perubahan kolom listing.

4. `NotificationLogDao`
   - `isNotified(foodId)`
   - `markNotified(foodId, timestamp)`
   - `pruneBefore(timestamp)`
   - `clear()`

### 4.3 Manifest

```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```

Tidak perlu service/FCM receiver karena memakai polling WorkManager.

---

## 5. Phase plan

### Phase N0 — Contract & skeleton (0.25 hari)

**Tujuan:** memastikan kontrak API dan titik integrasi.

Tasks:
- Tambah DTO `NewListingsResponse { server_time, count, items }` dan item DTO/preview.
- Tambah `FoodApi.getNewListings(lat, lng, radiusKm, serverTime)`.
- Verifikasi `items` dengan satu listing baru dari akun lain.
- Tambah `NotificationSettings` + unit test default values.
- Tambah `NotificationLogEntity`, DAO, migrasi Room 2→3.

**Done:**
- DTO `NewListingsResponse`/`NewListingItemDto` dan `FoodApi.getNewListings(...)` tersedia.
- Panggilan API mengembalikan 200/400 sesuai kontrak; `items` live belum pernah berisi data saat probe (perlu dicek saat N2).
- `NotificationSettings` + `NotificationSettingsStore` tersedia.
- `NotificationLogEntity`/DAO + migrasi Room 2→3 + test migrasi berhasil.
- `SyncStateEntity.SCOPE_NOTIFICATIONS` tersedia.

---

### Phase N1 — Permission & toggle persistence (0.5 hari)

**Tujuan:** toggle benar-benar mengontrol fitur dan izin diminta dengan benar.

Tasks:
- Ganti state lokal di `ProfileAccountSection` dengan `NotificationSettings.enabled`.
- Saat toggle ON:
  - Android 13+: minta `POST_NOTIFICATIONS`.
  - Jika ditolak: toggle tetap OFF + tampilkan alasan singkat.
  - Jika diizinkan: simpan `enabled = true`, jadwalkan worker.
- Saat toggle OFF:
  - Batalkan unique work.
  - Simpan `enabled = false`.
- Tampilkan status izin (granted/denied) di deskripsi Account.
- Sediakan rationale singkat sebelum meminta izin (opsional dialog).

**Done:**
- Toggle memakai `NotificationSettingsStore` dan bertahan setelah keluar Profile maupun restart app.
- Android 13+: permission `POST_NOTIFICATIONS` diminta saat toggle ON; denied menampilkan alasan dan link ke pengaturan Android.
- Permission granted: toggle ON + unique periodic WorkManager (15 menit) terjadwal.
- Channel `new_nearby_listings` dibuat saat app start.
- Worker masih no-op sampai Phase N2.

---

### Phase N2 — Polling worker, cursor, dedupe (1 hari)

**Tujuan:** data listing baru masuk secara berkala tanpa duplikat.

Tasks:
- `NotificationScheduler`:
  - `schedulePeriodic()` — unique periodic work 15 menit, `NetworkType.CONNECTED`.
  - `runNow()` — one-time work saat app start / setelah toggle ON.
  - `cancel()` — saat logout/toggle OFF.
- `NotificationPollWorker`:
  - Cek session `LoggedIn`, `enabled`, dan izin notifikasi.
  - Ambil lokasi via `CurrentLocationProvider` (last known fallback).
  - Baca cursor `SCOPE_NOTIFICATIONS`.
  - Panggil `GET /api/foods/new`.
  - **First run tanpa cursor:** simpan `server_time` saja, tidak menotifikasi.
  - Poll berikutnya: filter item baru.
- Dedupe:
  - Skip `foodId` yang sudah ada di `notification_log`.
  - Filter `contributorId == current user`.
  - Filter `verification_status == approved`, `status == available`, belum expired.
- Simpan cursor `server_time` **setelah** batch diproses, dalam transaksi yang sama dengan `notification_log`.

**Done:**
- `NotificationPoller` memanggil `GET /api/foods/new?lat&lng&radiusKm&since`.
- Baseline poll hanya menyimpan cursor; poll berikutnya mengembalikan preview baru.
- Dedupe `food_id` via `notification_log`; cursor disimpan dari `server_time`.
- `pollAndCommit` diserialisasi dengan `Mutex` agar periodic + one-time worker tidak balapan.
- Location cache dari map center dipakai worker (tanpa background GPS).
- Logcat `NotificationPoll` memverifikasi `baseline=true new=0`, lalu `new=1`, lalu `new=0` pada poll berikutnya.
- **Belum menampilkan notifikasi**; render/deep link masuk N3.

---

### Phase N3 — Notification rendering & deep link (0.5–1 hari)

**Tujuan:** notifikasi terlihat benar dan membuka detail listing.

Tasks:
- Buat channel `new_nearby_listings` (importance default, deskripsi jelas).
- `NotificationHelper`:
  - Title: nama makanan.
  - Text: kategori • porsi • lokasi.
  - Small icon dari drawable yang sudah ada / ikon notifikasi baru.
  - PendingIntent unik per `food_id` (requestCode dari hash).
- Deep link:
  - `MainActivity` membaca extra `food_id` (cold start & `onNewIntent`).
  - Teruskan ke `AppRoot`/`HomeScreen`.
  - Home membuka detail listing; jika data belum ada di Room, tampilkan loading/fallback lalu `GET /api/foods/:id`.
- Detail listing diambil ulang dari `GET /api/foods/:id` saat notifikasi dibuka (preview
  notifikasi hanya berisi judul + porsi).
- Klik notifikasi menutup notifikasi terkait.

**Done:**
- Notifikasi lokal muncul dengan judul listing + porsi.
- Tap notifikasi dari kondisi app terbuka (Profile) membuka Home + detail listing.
- Cold start dari extra `notification_food_id` juga membuka detail.
- Worker mengirim 1 notifikasi untuk listing baru; poll berikutnya `new=0`.

---

### Phase N4 — Policy anti-spam & lifecycle (0.5 hari)

**Tujuan:** notifikasi tidak mengganggu dan tidak bocor antar akun.

Tasks:
- Cooldown minimal (mis. 30 detik antar notifikasi).
- Quiet hours: tidak menampilkan notifikasi pada jam yang ditentukan; cursor tetap maju.
- Daily cap: maksimal `daily_cap` per hari; reset berdasarkan tanggal lokal.
- Saat logout:
  - `NotificationScheduler.cancel()`.
  - `notification_log.clear()`.
  - Hapus cursor `SCOPE_NOTIFICATIONS`.
  - Jangan hapus preferensi toggle user (tetap tersimpan untuk login berikutnya).
- Saat login berikutnya: prime cursor lagi agar listing lama tidak muncul.
- Saat toggle OFF: cancel work, tidak menampilkan notifikasi, cursor tidak berubah.
- Saat izin dicabut dari Settings: worker mendeteksi dan berhenti tanpa crash.

**Done:**
- `NotificationPolicy`: quiet hours (termasuk wrap midnight), daily cap, cooldown 30 detik; unit test lulus.
- Item yang disuppress tetap di-commit oleh poller sehingga cursor maju dan tidak replay.
- `NotificationLifecycle`: logout membatalkan worker, menghapus `notification_log`, mereset cursor, runtime counter, dan location cache; preferensi toggle tetap tersimpan.
- Login berikutnya menjadwalkan ulang worker dan memulai baseline baru.
- Izin dicabut: worker mendeteksi, menonaktifkan setting, membatalkan worker, dan berhenti tanpa crash.
- `ProfileAccountSection` mengecek ulang izin saat direkomposisi.
- Worker memeriksa session sebelum posting untuk mencegah notifikasi lintas akun.

---

### Phase N5 — Testing, observability, rollout (0.5–1 hari)

Tasks:
- Unit test:
  - first-run priming
  - dedupe
  - own listing filter
  - quiet hours
  - daily cap
  - cursor tidak maju jika request gagal
- MockWebServer:
  - 200 normal
  - 400 lat/lng hilang
  - 401 → hentikan worker, jangan retry loop
  - IOException/5xx → retry backoff
- Room test:
  - migrasi 2→3
  - prune log
- Compose test:
  - toggle ON meminta izin / OFF membatalkan work (dengan fake scheduler)
  - state persisted
- Manual device test:
  - buat listing baru dari akun contributor lain
  - tunggu poll / trigger `runNow`
  - notifikasi muncul
  - tap → detail
  - reboot → tidak duplikat
  - logout → work batal, cursor/log bersih
- Observability minimum:
  - Log WorkManager result (success/failure/retry).
  - Opsional analytics: notification shown / opened / permission denied.
- Rollout:
  - Feature flag `notifications_enabled` (default OFF) sampai smoke test lolos.
  - Aktifkan bertahap: dev device → internal → beta.

**Done:**
- MockWebServer: query `lat/lng/radiusKm/since`, parsing preview, dan `401` → `HttpException`.
- `NotificationPoller`: baseline/dedupe/cursor dan request gagal tidak mengubah cursor/log.
- Room: migrasi 2→3 dan `notification_log` prune.
- Compose: toggle OFF memanggil callback; state ON ditampilkan benar.
- `NotificationPolicy`: quiet hours, daily cap, cooldown.
- `NotificationPollFailurePolicy`: `400` → failure, `401` → success, `5xx`/`IOException` → retry.
- Worker menunggu session restore selesai (maks. 15 detik) sebelum polling, memperbaiki race saat proses start/reboot.
- Manual: listing baru → notifikasi muncul → tap warm start & cold start membuka detail.
- Manual N4: logout menghapus cursor/log/runtime/location dan membatalkan worker; izin dicabut menonaktifkan polling.
- Feature flag `NOTIFICATIONS_ENABLED` (default true; disable with
  `-PnotificationsEnabled=false`).
- Observability: log `NotificationPoll` untuk baseline/jumlah item/posted/suppressed/HTTP error.
- Reboot fisik terverifikasi: `notification_log` tetap 2 entri, cursor persist, dan poll
  setelah reboot menghasilkan `new=0`; tidak ada notifikasi duplikat.
- Test: **49 unit** dan **11 instrumented** lulus.

---

## 6. File yang akan disentuh

| Area | File |
|---|---|
| Manifest | `app/src/main/AndroidManifest.xml` |
| Settings | `data/local/NotificationSettings.kt` |
| API/DTO | `data/remote/FoodApi.kt`, `data/remote/dto/NotificationDtos.kt` |
| Room | `data/local/entity/NotificationLogEntity.kt`, `data/local/dao/NotificationLogDao.kt`, `AppDatabase.kt` |
| Sync | `data/sync/NotificationPollWorker.kt`, `NotificationScheduler.kt`, `NotificationPoller.kt` |
| Notification | `notification/NotificationHelper.kt`, channel setup |
| UI | `ui/components/ProfileSections.kt`, `ProfileScreen.kt` |
| Deep link | `MainActivity.kt`, `ui/AppRoot.kt`, `ui/screen/HomeScreen.kt` |
| DI | `di/AppContainer.kt` |

---

## 7. Test matrix

| Skenario | Ekspektasi |
|---|---|
| Toggle ON + izin granted | Worker terjadwal, toggle persisten |
| Toggle ON + izin denied | Toggle OFF, tidak ada worker, pesan jelas |
| First poll | Cursor di-prime, tidak ada notifikasi lama |
| Listing baru approved nearby | 1 notifikasi |
| Poll berikutnya | Tidak ada duplikat |
| Listing milik sendiri | Tidak dinotifikasi |
| Listing rejected/expired | Tidak dinotifikasi |
| Quiet hours | Tidak ada notifikasi, cursor tetap maju |
| Daily cap tercapai | Tidak ada notifikasi tambahan |
| Reboot | Tidak ada replay |
| Tap notifikasi (cold/warm) | Detail listing terbuka |
| Listing sudah dihapus | Pesan fallback, tidak crash |
| Logout → login akun lain | Tidak ada notifikasi/cursor akun lama |
| Offline | Worker retry backoff, tidak crash |
| 401 | Worker berhenti, tidak loop |

---

## 8. Risiko & mitigasi

| Risiko | Mitigasi |
|---|---|
| Polling 15 menit tidak real-time | Jelaskan di UI bahwa notifikasi bersifat periodik; evaluasi FCM di fase berikut |
| Battery/background restriction | Pakai WorkManager periodic + constraint, tanpa foreground service |
| Permission Android 13+ ditolak | Toggle OFF + rationale, tidak memaksa |
| Spam notifikasi | Dedupe, cooldown, quiet hours, daily cap |
| Duplikat setelah reboot | Cursor server + `notification_log` |
| Cursor mundur/clock skew | Selalu pakai `server_time` dari respons |
| Lokasi tidak tersedia | Skip poll notifikasi, cursor tidak maju (atau opsi fallback lokasi terakhir) |
| Data antar akun bocor | Logout membersihkan cursor + log + worker |
| Backend item shape berubah | DTO defensif + test MockWebServer |

---

## 9. Estimasi

| Phase | Estimasi |
|---|---|
| N0 — Contract & skeleton | 0.25 hari |
| N1 — Permission & toggle persistence | 0.5 hari |
| N2 — Worker, cursor, dedupe | 1 hari |
| N3 — Rendering & deep link | 0.5–1 hari |
| N4 — Policy & lifecycle | 0.5 hari |
| N5 — Testing & rollout | 0.5–1 hari |
| **Total** | **3.25–4.25 hari** |

---

## 10. Definition of Done

- Toggle Notification tersimpan dan mengontrol worker.
- Izin `POST_NOTIFICATIONS` ditangani untuk grant/deny.
- Polling `GET /api/foods/new` berjalan dengan cursor server.
- Notifikasi hanya untuk listing baru yang relevan, tanpa duplikat.
- Tap notifikasi membuka detail listing (cold & warm start).
- Quiet hours, daily cap, cooldown, dan logout cleanup bekerja.
- Unit, MockWebServer, Room migration, Compose, dan manual device test lulus.
- Fitur dapat dimatikan lewat feature flag sampai siap dirilis.
