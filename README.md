<p align="center">
  <img src="docs/assets/banner.svg" alt="SpoonShare - One meal shared is one life cared" width="100%">
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.02.01-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Material%203-1FB9AA?logo=materialdesign&logoColor=white" alt="Material 3">
  <img src="https://img.shields.io/badge/Mapbox%20Maps-11.33.0-000000?logo=mapbox&logoColor=white" alt="Mapbox">
  <img src="https://img.shields.io/badge/Room-2.8.5-3DDC84?logo=android&logoColor=white" alt="Room">
  <img src="https://img.shields.io/badge/minSdk-24-3DDC84?logo=android&logoColor=white" alt="minSdk 24">
  <img src="https://img.shields.io/badge/targetSdk-37-3DDC84?logo=android&logoColor=white" alt="targetSdk 37">
</p>

<p align="center">
  <a href="https://github.com/QAmatAS/Spoonshare-Backend"><img src="https://img.shields.io/badge/Backend-Spoonshare--Backend-339933?logo=nodedotjs&logoColor=white" alt="Backend repo"></a>
  <img src="https://img.shields.io/badge/Mata%20Kuliah-PAPB-1FB9AA" alt="PAPB">
  <img src="https://img.shields.io/badge/Kelompok-5-FF6F61" alt="Kelompok 5">
  <img src="https://img.shields.io/badge/FILKOM-Universitas%20Brawijaya-0D7C66" alt="FILKOM UB">
</p>

# SpoonShare (Android)

**SpoonShare** adalah aplikasi Android untuk berbagi makanan layak konsumsi. Pengguna yang punya
kelebihan makanan (kantin, katering, acara kampus, rumah tangga) memasang donasi, lalu orang lain di
sekitarnya menemukannya lewat **peta**, melihat detailnya, dan menghubungi pemberi donasi lewat
WhatsApp atau Google Maps untuk mengambilnya. Setiap donasi diverifikasi admin sebelum tampil di peta,
dan relawan (NGO) mendaftar dengan verifikasi KTP.

> Proyek akhir mata kuliah **Pengembangan Aplikasi Perangkat Bergerak (PAPB)**, Kelompok 5,
> Fakultas Ilmu Komputer, Universitas Brawijaya.
> Repositori pasangan: [Spoonshare-Backend](https://github.com/QAmatAS/Spoonshare-Backend)
> (REST API Express + MongoDB).

## Daftar isi

- [Fitur](#fitur)
- [Tech stack](#tech-stack)
- [Arsitektur](#arsitektur)
- [Struktur proyek](#struktur-proyek)
- [Cara menjalankan](#cara-menjalankan)
- [Konfigurasi API: cloud atau lokal](#konfigurasi-api-cloud-atau-lokal)
- [Perizinan aplikasi](#perizinan-aplikasi)
- [Sinkronisasi offline dan notifikasi](#sinkronisasi-offline-dan-notifikasi)
- [Keamanan](#keamanan)
- [Pengujian](#pengujian)
- [Akun demo](#akun-demo)
- [Tim pengembang](#tim-pengembang)

## Fitur

### Untuk semua pengguna
| Area | Yang bisa dilakukan |
| ---- | ------------------- |
| **Jelajah** | Peta Mapbox dengan pin donasi berwarna per kategori (makanan berat, ringan, minuman, bakery, buah dan sayur, dan lainnya), daftar donasi di bottom sheet, pencarian lokal yang digabung dengan pencarian server, serta detail donasi lengkap dengan foto, porsi, tenggat, dan catatan pengambilan |
| **Detail donasi** | Kontak pemberi donasi, tombol **WhatsApp** (disembunyikan bila pemberi tidak punya nomor) dan tombol **Google Maps** |
| **Kontribusi** | Form donasi: judul, kategori, porsi dan satuan, tenggat, lokasi, catatan, sampai 5 foto (kamera atau galeri). Lokasi bisa diisi dari **GPS**, diketik, atau dipilih langsung di peta dengan **pencarian tempat** (Mapbox Search Box) |
| **Donasi** | Kelola donasi sendiri: tandai dipesan, sudah diambil, batalkan, ubah, hapus, lihat alasan penolakan admin, dan ulangi sinkron yang gagal |
| **Gabung** | Pendaftaran relawan/NGO dengan data diri dan unggah foto KTP, lengkap dengan status pendaftaran (menunggu, disetujui, ditolak beserta alasannya) |
| **Profil** | Data akun, statistik donasi, ubah nama, bio, nomor WhatsApp, dan foto profil, pengaturan notifikasi, serta pengaturan izin |
| **Notifikasi** | Pemberitahuan donasi baru di sekitar yang dapat dinyalakan atau dimatikan dari Profil, dengan radius, jam tenang, dan batas harian bawaan |
| **Mode offline** | Data tetap tampil saat tidak ada internet, dan donasi yang dibuat offline dikirim otomatis saat koneksi kembali |

### Khusus admin
Admin melihat tab **Jelajah**, **Donasi**, dan **NGO**. Tab Kontribusi dan Gabung disembunyikan
karena admin tidak mendaftar sebagai relawan.

| Tab | Fungsi |
| --- | ------ |
| **Donasi** | Antrean verifikasi: setujui donasi, atau tolak dengan alasan |
| **NGO** | Tinjau pendaftaran relawan, lihat foto KTP, setujui, atau tolak dengan alasan |

## Tech stack

<p>
  <img src="https://skillicons.dev/icons?i=kotlin,androidstudio,gradle,jetpackcompose,sqlite,nodejs,express,mongodb,postman,git,github" alt="Tech stack">
</p>

| Lapisan | Teknologi |
| ------- | --------- |
| Bahasa | Kotlin 2.2.10 |
| UI | Jetpack Compose (BOM 2026.02.01), Material 3, Navigation Compose 2.9.8, font Pacifico untuk identitas merek |
| Peta | Mapbox Maps SDK `android-ndk27` 11.33.0 dan `maps-compose-ndk27` 11.33.0 (pin lewat `PointAnnotationGroup`) |
| Pencarian tempat | Mapbox Search Box API (REST) lewat OkHttp, tanpa library tambahan |
| Jaringan | Retrofit 3.0.0, converter Gson, OkHttp 4.12.0 dengan `AuthInterceptor` |
| Penyimpanan lokal | Room 2.8.5 (skema versi 3 dengan migrasi), SharedPreferences, Android Keystore (AES/GCM) untuk token |
| Latar belakang | WorkManager 2.12.0 (polling notifikasi dan antrean sinkron) |
| Gambar | Coil 2.6.0 |
| Build | Android Gradle Plugin 9.3.3, Gradle 9.5.0, KSP 2.2.10-2.0.2, `minSdk` 24, `compileSdk` dan `targetSdk` 37 |
| Pengujian | JUnit 4, MockWebServer, Espresso, Compose UI Test |

## Arsitektur

Aplikasi memakai pola berlapis dengan **Room sebagai sumber kebenaran lokal** dan API di cloud
sebagai sumber kebenaran data bersama. UI hanya membaca dari database lokal; sinkronisasi berjalan
terpisah di latar belakang. Dependensi dirakit manual di `AppContainer` tanpa framework DI.

```mermaid
flowchart LR
    UI["UI Compose<br/>Screen dan Components"] --> VM["ViewModel"]
    VM --> REPO["Repository"]
    REPO --> ROOM[("Room<br/>cache lokal")]
    REPO --> API["Retrofit + OkHttp"]
    API --> CLOUD[("REST API<br/>Express + MongoDB")]
    SYNC["WorkManager<br/>FeedSyncer, OutboxProcessor,<br/>NotificationPoller"] --> REPO
    ROOM -. "Flow" .-> VM
```

**Pendekatan hybrid lokal dan cloud.** Pembacaan selalu dari data lokal (cepat dan tetap jalan tanpa
internet), sedangkan penulisan dan data bersama berada di cloud:

- **Pull sync:** `FeedSyncer` mengambil feed donasi per halaman (maks. 100 per halaman) dan
  `/api/me/listings`, lalu menyimpannya ke Room. Donasi yang sudah tidak ada di server dibersihkan
  dari cache.
- **Outbox (offline write):** membuat, mengubah, mengubah status, atau menghapus donasi saat offline
  dicatat di tabel outbox. `OutboxProcessor` mengirimnya lewat WorkManager saat jaringan tersedia,
  dengan *exponential backoff* mulai 30 detik. Respons `409` pada pembuatan dan `404` pada
  penghapusan dianggap sukses agar pengiriman ulang aman (idempoten).
- **Foto:** foto dari kamera atau galeri disalin dan diperkecil ke penyimpanan aplikasi, lalu diunggah
  sebagai multipart saat sinkron.
- **API dapat dipindah** antara server cloud dan backend lokal hanya dengan satu properti Gradle
  (lihat [Konfigurasi API](#konfigurasi-api-cloud-atau-lokal)).

## Struktur proyek

```
.
├── app
│   ├── schemas/                      Skema Room (1, 2, 3) untuk uji migrasi
│   └── src
│       ├── main
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/mapboxtestapp
│       │   │   ├── MainActivity.kt, SpoonShareApp.kt
│       │   │   ├── di/                AppContainer (DI manual)
│       │   │   ├── data
│       │   │   │   ├── local/         Room (entity, DAO, AppDatabase), TokenStore, penyimpanan foto
│       │   │   │   ├── remote/        Retrofit API, DTO, AuthInterceptor, PlaceSearchClient
│       │   │   │   ├── repository/    Auth, Food, Volunteer
│       │   │   │   ├── sync/          FeedSyncer, OutboxProcessor, NotificationPoller dan Scheduler
│       │   │   │   ├── session/       SessionRepository
│       │   │   │   ├── location/      CurrentLocationProvider
│       │   │   │   ├── permission/    AppPermissions
│       │   │   │   ├── mapper/ model/ Pemetaan DTO, entity, dan model domain
│       │   │   ├── notification/      NotificationHelper
│       │   │   └── ui
│       │   │       ├── AppRoot.kt     Splash, tamu, dan beranda sesuai status sesi
│       │   │       ├── navigation/    AppDestination, AppNavHost
│       │   │       ├── screen/        Welcome, Login, SignUp, Home, Profile, EditProfile
│       │   │       ├── viewmodel/     ViewModel dan UI state
│       │   │       ├── components/    Peta, bottom sheet, form, kartu, dialog izin, dan lainnya
│       │   │       └── theme/         Warna, tipografi, tema
│       │   └── res/                   Ikon, ilustrasi, pin peta, font Pacifico, konfigurasi jaringan
│       ├── debug/                     Konfigurasi jaringan khusus debug
│       ├── test/                      Unit test (JVM)
│       └── androidTest/               Uji instrumentasi (migrasi DB, komponen UI)
├── docs                               Aset dan dokumen perencanaan
├── build.gradle.kts, settings.gradle.kts
└── gradle/libs.versions.toml          Katalog versi dependensi
```

## Cara menjalankan

**Prasyarat**

- Android Studio versi terbaru yang mendukung AGP 9.3 (sudah termasuk JDK yang sesuai)
- Android SDK Platform 37 dan perangkat atau emulator Android 7.0 (API 24) ke atas
- Internet untuk mengunduh dependensi (termasuk Mapbox dari `api.mapbox.com/downloads/v2/releases/maven`)

**Langkah**

```bash
git clone https://github.com/QAmatAS/Spoonshare-App.git
cd Spoonshare-App
```

1. Buka folder di Android Studio, lalu tunggu **Sync Project with Gradle Files** selesai.
2. Pilih perangkat atau emulator, lalu jalankan konfigurasi **app** (tombol *Run*).
   Atau lewat terminal (Windows: `gradlew.bat`):

   ```bash
   ./gradlew installDebug
   ```
3. Token publik Mapbox sudah ada di `app/src/main/res/values/mapbox_access_token.xml`. Ganti dengan
   token milik sendiri bila perlu.
4. Saat pertama dibuka, aplikasi menampilkan dialog izin (lihat [Perizinan](#perizinan-aplikasi)).
   Semua izin bersifat pilihan.

Berkas `local.properties` (berisi `sdk.dir`) dibuat otomatis oleh Android Studio dan tidak masuk ke Git.

## Konfigurasi API: cloud atau lokal

Secara bawaan aplikasi terhubung ke server cloud **`https://ralwa.honeyotu.my.id`**, jadi bisa langsung
dipakai tanpa menjalankan backend. Alamat ini dibaca dari properti Gradle `apiBaseUrl` dan masuk ke
`BuildConfig.API_BASE_URL`.

| Skenario | Perintah |
| -------- | -------- |
| Server cloud (bawaan) | `./gradlew installDebug` |
| Backend lokal di komputer, perangkat USB atau emulator | `./gradlew installDebug -PapiBaseUrl=http://localhost:3000` |
| Alamat lain (tunnel atau jaringan LAN) | `./gradlew installDebug -PapiBaseUrl=https://spoonshare-test-tunnel.loca.lt` |
| Matikan polling notifikasi | tambahkan `-PnotificationsEnabled=false` |

Untuk backend lokal, jalankan [Spoonshare-Backend](https://github.com/QAmatAS/Spoonshare-Backend)
di port 3000. Tugas Gradle `connectDevApi` otomatis menjalankan `adb reverse tcp:3000 tcp:3000`
setiap kali `assembleDebug` atau `installDebug` selesai, sehingga `localhost:3000` di perangkat
menunjuk ke komputer pengembang. Konfigurasi jaringan mengizinkan trafik HTTP biasa hanya untuk
`localhost`, `10.0.2.2` (emulator), dan alamat LAN pengembangan; server cloud memakai HTTPS.

## Perizinan aplikasi

Empat izin diminta **sekali** di awal pemakaian lewat dialog penjelasan, dan semuanya opsional:
penolakan tidak membuat aplikasi berhenti. Pengguna dapat memeriksa statusnya dan mengubahnya kapan
saja lewat **Profil, Pengaturan izin**, yang membuka pengaturan aplikasi Android.

| Izin | Dipakai untuk | Bila ditolak |
| ---- | ------------- | ------------ |
| Lokasi (presisi atau perkiraan) | Tombol **Lokasi saya** pada form donasi dan penentuan area donasi sekitar untuk notifikasi. Di Android 12 ke atas pengguna memilih presisi atau perkiraan pada dialog sistem | Koordinat tetap bisa diketik atau dipilih di peta |
| Notifikasi (Android 13 ke atas) | Pemberitahuan donasi baru di sekitar | Aplikasi berjalan tanpa notifikasi |
| Kamera | Tombol **Ambil foto** | Foto tetap bisa dipilih dari galeri |
| Foto dan galeri | Memilih foto makanan dan foto profil | Pemilih foto Android tetap berfungsi |

## Sinkronisasi offline dan notifikasi

**Notifikasi donasi sekitar** berjalan dengan `WorkManager` (kerja berkala tiap 15 menit, hanya saat
terhubung internet) yang memanggil `GET /api/foods/new`. Server hanya mengembalikan donasi yang sudah
disetujui setelah penanda `since`, jadi donasi lama tidak dinotifikasikan ulang pada instalasi baru.
Kebijakan frekuensi dikelola di aplikasi (`NotificationPolicy`) dengan nilai bawaan berikut:

| Pengaturan | Nilai |
| ---------- | ------ |
| Radius | 10 km |
| Jam tenang | 22.00 sampai 07.00 (tidak ada notifikasi) |
| Batas harian | 5 notifikasi |
| Jeda antarnotifikasi | 30 detik |

Pengguna menyalakan atau mematikan notifikasi lewat saklar di halaman Profil. Penanda waktu `since` memakai
`server_time` dari server, bukan jam perangkat, sehingga jam HP yang tidak akurat tidak membuat
donasi terlewat atau terulang.

## Keamanan

- Token JWT disimpan **terenkripsi** dengan kunci AES/GCM di Android Keystore.
- `AuthInterceptor` menambahkan header `Authorization: Bearer`, dan respons `401` otomatis
  mengeluarkan pengguna dan membersihkan data sesi lokal.
- Foto KTP relawan hanya dapat dilihat admin dan pemiliknya (dilayani backend lewat endpoint yang
  memeriksa otorisasi, bukan berkas publik).
- Pencarian tempat memakai klien HTTP terpisah, sehingga token login tidak pernah ikut terkirim ke
  Mapbox.

## Pengujian

```bash
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
```

- **78 unit test** (JVM) meliputi mapper, kebijakan notifikasi, `FeedSyncer`, `OutboxProcessor`,
  API feed notifikasi (MockWebServer), validasi form relawan, UI state, dan parser hasil pencarian tempat.
- **11 uji instrumentasi** meliputi migrasi database Room dan komponen UI profil serta admin.
  Perintah kedua memerlukan perangkat atau emulator yang terhubung.

## Akun demo

Tersedia di server cloud dan di backend lokal setelah menjalankan skrip seed. Kata sandi semuanya
`password123`.

| Email | Peran |
| ----- | ----- |
| `alice@example.com` | Admin (verifikasi donasi dan relawan) |
| `maya@example.com` | Kontributor |
| `budi@example.com` | Kontributor |
| `bob@example.com` | Kontributor |

## Tim pengembang

**Kelompok 5, PAPB, FILKOM Universitas Brawijaya**

| Nama | NIM |
| ---- | --- |
| Muhammad Hasan Fadhlillah | 225150207111026 |
| Muhammad Husain Fadhlillah | 225150207111027 |
| Hilda Tri Fatikasari Hilal | 225150207111023 |
| Narendra Atha Abhinaya | 225150200111005 |

<p align="center">
  <sub>One meal shared is one life cared.</sub>
</p>
