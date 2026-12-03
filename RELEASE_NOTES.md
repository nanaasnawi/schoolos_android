# 🚀 Catatan Rilis — Akselerasi-Edu Platform (v1.3.8 / Build 38)

**Tanggal Rilis:** 1 Desember 2026 *(Rebuild)*  
**Status Build:** Production Release Verified (`R8 Minified`, `Baseline Profiles`, `Signed`)  
**Target Distribusi:** Google Play Console (AAB) & Instalasi Langsung (APK)

---

## 📦 Paket Rilis yang Tersedia (Build 38 / v1.3.8)
* **Android App Bundle (AAB — Google Play):** [`android/app/build/outputs/bundle/release/app-release.aab`](file:///c:/Users/USER/Documents/Akselerasi-Edu/android/app/build/outputs/bundle/release/app-release.aab) *(25.23 MB, Signed with `schoolos-upload.jks`)*  
  `SHA-256: 441F9343B4A522EF5EA3C28F50487A9A5A2F7C263CD7DBA79872091C6344AEF4`
* **Android APK Release (Instalasi Langsung):** [`android/app/build/outputs/apk/release/app-release.apk`](file:///c:/Users/USER/Documents/Akselerasi-Edu/android/app/build/outputs/apk/release/app-release.apk) *(28.40 MB, Signed with `schoolos-upload.jks`)*  
  `SHA-256: 1D981198AAAD413BA33EAEBEE6E600DE698F44E2EC3FFA273FBD692ED7F7EB2A`

---

## 🌟 Sorotan Pembaruan (v1.3.8 / Build 38)
* **Pop-Up Ujian Aktif di Home & Pemisahan Halaman Jadwal Siswa:**
  * **Pop-Up Otomatis di Home (`LiveExamHomePopupDialog`):** Saat ujian CBT/akhir semester sedang dibuka hari itu, siswa yang membuka halaman Beranda/Home langsung melihat pop-up interaktif; sekali ketuk mengarahkan ke rute khusus **Ujian Aktif Hari Ini** (`Screen.ActiveQuizzesToday`) yang hanya menampilkan ujian aktif hari tersebut.
  * **Pemisahan Halaman Jadwal Ujian Mendatang (`Screen.UpcomingQuizzes`):** Ujian terjadwal berikutnya tidak lagi bercampur di daftar utama **Portal Ujian & CBT Siswa**, melainkan ditempatkan di halaman terpisah *Jadwal Ujian Mendatang* dengan kartu pintasan khusus agar siswa tidak bingung mana ujian yang harus segera dikerjakan.
* **Pematangan Proteksi & Sinkronisasi Ujian CBT Serentak:**
  * **Aturan Berjenjang 3x Pelanggaran (`1/3 → 2/3 → 3/3 Auto-Submit & Kunci`):** Penghitung pelanggaran keluar layar/aplikasi disinkronkan dari server (`leaveViolationsCount`), menampilkan **Peringatan (`1/3`)**, **Peringatan Terakhir (`2/3`)**, dan langsung **mengumpulkan jawaban otomatis + mengunci sesi** pada pelanggaran ke-`3/3` hingga dibuka ulang pengawas.
  * **Sinkronisasi Penutupan Pengawas (*Paksa Selesai* & *Buka Ulang*):** Heartbeat CBT langsung membaca status server (`attempt_not_active`), sehingga sesi siswa otomatis tertutup rapi saat pengawas menutup ujian di panel proktor; proktor juga dapat melihat lencana `3/3 Keluar • TERKUNCI` dan menekan **Buka Ulang** (mereset penghitung aktif `0/3`).
  * **Penguncian Tugas Terjadwal / Draft (`isBlockedUnpublishedForStudent`):** Tugas yang masih berstatus `draft`, `scheduled`, atau memiliki jadwal tayang (`release_at`) di masa depan kini disembunyikan dari daftar/statistik beranda siswa dan dikunci pada layar detail agar soal tidak tampil maupun terkirim sebelum waktu tayang.
  * **Penyembunyian Unggah Berkas Non-Upload:** Tugas daring bertipe Pilihan Ganda, Esai, atau Game Interaktif tidak lagi menampilkan kotak unggah foto/berkas opsional.

---

## 📋 Teks Singkat "Yang Baru" (Siap Tempel ke Google Play Console — ≤ 500 Karakter)

```text
Pembaruan v1.3.8:
• Pop-up ujian aktif di Beranda & pemisahan halaman Ujian Aktif Hari Ini vs Jadwal Mendatang agar siswa tidak bingung memilih ujian.
• Keamanan Ujian CBT: peringatan 1/3 → 2/3 → 3/3 pengumpulan otomatis & penguncian sesi, serta sinkronisasi proktor real-time.
• Penguncian tugas berstatus Draft/Terjadwal sebelum waktu tayang, dan penyembunyian unggah berkas untuk tugas non-upload.
```

---

# 🗂️ Arsip Rilis Sebelumnya (v1.3.7 / Build 37)

**Tanggal Rilis:** 29 November 2026  
**Status Build:** Production Release Verified (`R8 Minified`, `Baseline Profiles`, `Signed`)  
**Target Distribusi:** Google Play Console (AAB) & Instalasi Langsung (APK)

---

## 📦 Paket Rilis yang Tersedia (Build 37 / v1.3.7)
* **Android App Bundle (AAB — Google Play):** [`android/app/build/outputs/bundle/release/app-release.aab`](file:///c:/Users/USER/Documents/Akselerasi-Edu/android/app/build/outputs/bundle/release/app-release.aab) *(25.18 MB, Signed with `schoolos-upload.jks`)*  
  `SHA-256: BC1E301CDB7FDDAE3F8FD69ED47595338A3719A9BF1E1C5F883500BD828F316F`
* **Android APK Release (Instalasi Langsung):** [`android/app/build/outputs/apk/release/app-release.apk`](file:///c:/Users/USER/Documents/Akselerasi-Edu/android/app/build/outputs/apk/release/app-release.apk) *(28.39 MB, Signed with `schoolos-upload.jks`)*  
  `SHA-256: 5BC4326E2D6CCB41EDBA1618A434F5CE4DBE39B3A4F072886574E5645FB32461`

---

## 🌟 Sorotan Pembaruan Utama (v1.3.7 / Build 37)

### 1. 🎨 Pembaruan Desain Antarmuka (UI/UX Redesign & Presisi Layout)
* **Wajah Baru Beranda Seluruh Peran (Siswa, Guru, Kepala Sekolah & Orang Tua):**
  * **Hero Card Simetris & Presisi:** Penataan ulang kartu sambutan utama (*Executive Hero Surface*) dengan proporsi padding atas-bawah yang seimbang, badge rombel/NISN rapi, serta tombol aksi cepat (`PortalQuickAction`) seragam di seluruh peran.
  * **Ikon Tema Modern:** Penggantian tombol ganti tema Terang/Gelap memakai vektor baru (`ic_modern_sun` & `ic_modern_moon`) dengan transisi warna kontras tinggi di *Light* maupun *Dark Mode*.
* **Perbaikan Presisi Portal Ujian & CBT Siswa/Guru:**
  * Penyelarasan posisi badge status **`TERJADWAL`** agar selalu sejajar rapi di sisi kanan kartu ujian (tidak lagi bergeser mengikuti panjang nama mata pelajaran).
  * Perbaikan akurasi filter slide horizontal (**Semua / Live / Terjadwal / Draf / Selesai / Bentrok**) pada **Kendali Kuis & Ujian CBT** (tab *Jadwal & Pantau*) agar hitungan pill dan daftar sesi selalu sinkron.
* **Penyempurnaan Pengumpulan Tugas Siswa:**
  * Menyembunyikan kotak **Unggah Berkas / Foto** pada tugas non-berkas (Pilihan Ganda, Esai daring, dan Game Interaktif), serta tetap menampilkannya khusus untuk tugas pengumpulan berkas (`HOMEWORK` / PR / `HYBRID`).
* **Skeleton Loading Shimmer Menyeluruh (Semua Role):**
  * Perombakan total *shimmer skeleton* (`Shimmer.kt`) pada layar Beranda, Tugas, Kuis CBT, Materi, Jadwal, Nilai/Rapor, Profil, dan Notifikasi sehingga struktur loading menyamai layout kartu asli dan mulus di mode terang maupun gelap.
* **Filter Mapel Modern & Thumbnail Modul Terpadu:**
  * Pemilih filter mata pelajaran baru berbasis *Modal Bottom Sheet* dengan tombol *tune* kompak (`SubjectFilterBottomSheet.kt` / `FilterTuneIconButton`) serta komponen `ModuleThumbnailBox` terpadu untuk tampilan materi & buku audio SIBI yang lebih bersih.

---

### 2. 🧠 Perbaikan Bug Major — Generator Soal AI (Kuis CBT & Tugas)
* **Isolasi Ketat Mata Pelajaran & Penghapusan Hijack EYD V:**
  * Menghilangkan kontaminasi *guardrail* EYD V / PUEBI pada mata pelajaran non-Bahasa Indonesia (sebelumnya soal PAI/PPKn/Matematika bisa melenceng menanyakan kaidah ejaan/kata sapaan EYD V).
  * Memperketat grounding materi backend & frontend berdasarkan `subject_id` dan rumpun mapel (`IPAS` vs `IPA` vs `IPS`, `Fisika`/`Kimia`/`Biologi`, `Bahasa Indonesia` vs `Bahasa Inggris` vs `Bahasa Daerah`, `PPKn`, `PAI`, `Sejarah`, `Geografi`, `Ekonomi`, `Sosiologi`, `PJOK`, `Seni Budaya`, `Informatika`) — menghapus bug fallback SQL `OR m.description ILIKE` lintas mapel.
  * Menambahkan isolasi jenjang dua arah (**Paket A/SD**, **Paket B/SMP**, **Paket C/SMA**) sekaligus isolasi sub-kelas spesifik (mis. **Paket A Kelas 4** tidak lagi menarik modul eksplisit **Kelas 6**).
  * Mode **100% Bahasa Inggris alami** kini aktif penuh di jalur Variatif AKM maupun CBT Backend untuk mapel Bahasa Inggris.
* **Perbaikan Jumlah Butir Soal & Hilangnya Soal Isian Singkat (`SHORT_ANSWER`):**
  * Memperbaiki skema JSON dinamis per batch di backend (sebelumnya contoh JSON selalu menuliskan `MULTIPLE_CHOICE` dan kurung kurawal ganda `{{ }}`, menyebabkan tipe `SHORT_ANSWER` gagal ter-parse dan terhapus).
  * Memperluas pemulihan kunci jawaban `SHORT_ANSWER` (`accepted_answers` array/string, `answer`, `correct_answer`, `kunci_jawaban`, `jawaban`) dan menaikkan batas `num_questions` backend dari 15 ke 50 butir.
  * Menambahkan banner peringatan kekurangan kuota & tombol **"Lengkapi Sisa X Soal"** (1 klik) di modal Web tanpa menghapus soal yang sudah jadi.
* **Akurasi Kunci Jawaban & Kebersihan Redaksi Soal:**
  * Memperbaiki parser opsi di `generate_assignment`, `variatifQuizAi.ts`, dan Android (`CurriculumGeneratorRepositoryImpl.kt`) agar mendukung `isCorrect` (camelCase), `correct_key`, format objek `options`, deduplikasi opsi, serta memastikan tepat 1 kunci benar pada Pilihan Ganda.
  * Memperbaiki sanitasi label jenjang bocor (`Paket A kelas IV`, `Guru kelas IV Paket A` → `Guru`, bukan `Guru kelas IV para siswa`), menghapus frasa yatim `"Perhatikan gambar berikut..."` pada soal tanpa gambar, serta memblokir judul *section header* seperti `"A. Pilihan Ganda (Nomor 1–30)"`.
* **Proteksi Modal & Auto-Simpan Draf (Anti Hilang Saat Klik Luar):**
  * **Android & Web:** Menutup celah klik tidak sengaja di luar modal/dialog (`dismissOnClickOutside = false` di Android; backdrop click tidak lagi menutup modal di Web) serta reset otomatis topik kustom saat berganti mapel.
  * **Web Auto-Recovery:** Hasil generate kini otomatis tersimpan di `sessionStorage` dan langsung dipulihkan bila modal ditutup sementara, dilengkapi konfirmasi tutup bila hasil belum diterapkan ke formulir.

---

## 📋 Teks Singkat "Yang Baru" (Siap Tempel ke Google Play Console — ≤ 500 Karakter)

```text
Pembaruan v1.3.7:
• Desain baru Beranda seluruh peran dengan Hero Card lebih presisi, ikon tema modern, filter mapel Bottom Sheet, serta skeleton shimmer baru di semua layar.
• Perbaikan layout badge TERJADWAL pada Portal Ujian & CBT Siswa.
• Perbaikan besar AI Generator Soal: isolasi ketat per mapel & kelas, jumlah soal & Isian Singkat akurat, kunci jawaban konsisten, redaksi bebas label jenjang, dan dialog aman dari sentuhan luar tak sengaja.
```

---

# 🗂️ Arsip Rilis Sebelumnya (v1.3.1 / Build 31)

**Tanggal Rilis:** 3 November 2026  
**Status Build:** Production Release Verified  
**Target Distribusi:** Google Play Console (AAB) & Instalasi Langsung (APK)  

---

## 📦 Paket Rilis yang Tersedia (Build 31)
* **Android App Bundle (AAB):** [`android/app/build/outputs/bundle/release/app-release.aab`](file:///c:/Users/USER/Documents/Akselerasi-Edu/android/app/build/outputs/bundle/release/app-release.aab) *(22.6 MB, Signed with `schoolos-upload.jks`)*
* **Android APK Release:** [`android/app/build/outputs/apk/release/app-release.apk`](file:///c:/Users/USER/Documents/Akselerasi-Edu/android/app/build/outputs/apk/release/app-release.apk) *(27.7 MB, Signed with `schoolos-upload.jks`)*

---

## 🌟 Sorotan Pembaruan (Build 31 / v1.3.1)

### 1. 🛡️ Fail-Fast Session Expiration & 401 Force Logout
* **Intersepsi 401 Cepat:** `OkHttpClient` interceptor menangkap token/sesi yang kedaluwarsa secara langsung.
* **Pembersihan Datastore Instan:** Otomatis menghapus cache sesi mati dan me-redirect pengguna ke `Screen.Auth` untuk mencegah loop request zombie yang memicu spike p99 latency di backend Axum.

### 2. 📖 Strict Student Page Confinement (SIBI PDF Reader)
* Siswa hanya dapat membaca halaman yang secara eksplisit ditugaskan oleh guru (`startPage..endPage`).
* Tombol pembuka aplikasi eksternal dan toggle dokumen penuh diisolasi khusus untuk akun guru.

---

# 🚀 Arsip Rilis Sebelumnya (v1.2.8 / Build 29)

**Tanggal Rilis:** 31 Oktober 2026  
**Status Build:** Production Stable  
**Target Distribusi:** Google Play Console (AAB) & Instalasi Langsung (APK)  

---

## 📦 Paket Rilis yang Tersedia
* **Android App Bundle (AAB):** `android/app/build/outputs/bundle/release/app-release.aab` *(~22.5 MB, Signed)*
* **Android APK Release:** `android/app/build/outputs/apk/release/app-release.apk` *(~27.7 MB, Signed)*

---

## 🌟 Sorotan Pembaruan Utama (Highlights)

### 1. 🎨 Modernisasi Tampilan Antarmuka (UI/UX Redesign)
* **Pintasan Sumber Daya Kelas (Detail Jadwal Guru):**
  * Tiga kartu aksi utama (*Beri Tugas, Buat Kuis, Unggah Materi*) kini mengadopsi desain *modern squircle* (`RoundedCornerShape(16.dp)`) dengan *soft elevation*, gradien aksen halus, kontainer ikon 44dp, dan *pill badge* yang rapi.
  * Header bagian diperbarui menjadi **"Kelola Sumber Daya Kelas"** dengan subjudul **"Pintasan Aksi"** untuk navigasi yang lebih intuitif.
* **Metrik Warga Belajar (Profil Detail Siswa):**
  * Empat kartu ringkasan (*Rata-rata, Kuis, Tugas, Hadir*) didesain ulang menggunakan konsep *Bento Grid*.
  * Tipografi angka kini menggunakan kontras tinggi dengan bobot ekstra (*ExtraBold/Black*), memberikan kejelasan informasi performa belajar siswa dalam satu lirikan.
* **Pratinjau Modul AI (Infografis Majalah):**
  * Blok bertipe `GAMBAR / DIAGRAM` kini langsung menampilkan visual gambar resolusi proporsional menggunakan *engine caching* Coil (`SubcomposeAsyncImage`) dengan status *loading indicator* dan penanganan *fallback* gambar.

---

### 2. 📢 Perbaikan Pusat Siaran Sekolah & Notifikasi (Kepala Sekolah)
* **Eliminasi Error Autentikasi (HTTP 401):**
  * Memperbaiki kendala kegagalan kirim siaran akibat rotasi rahasia token (`JWT_SECRET`) di server.
  * Mengganti tampilan kode teknis mentah (*raw code* seperti `HTTP 401`) dengan banner informasi ramah pengguna dalam bahasa Indonesia yang membimbing pengguna untuk memperbarui sesi login.
* **Integrasi Push Notification FCM & Real-Time SSE:**
  * Pengumuman resmi dari Kepala Sekolah kini secara instan disiarkan ke tiga target civitas (*Siswa, Dewan Guru, Orang Tua/Wali Murid*) baik sebagai notifikasi *in-app* maupun notifikasi *banner* perangkat via Firebase Cloud Messaging (FCM).

---

### 3. 🧠 Modul Ajar AI & Kurasi Visual Ensiklopedia (Backend)
* **Integrasi Wikimedia / Wikipedia API:**
  * Generator modul AI materi ajar kini mencari diagram dan gambar edukatif resmi melalui Wikipedia API (`fetch_wikipedia_educational_image`) untuk mata pelajaran dan topik kurikulum Indonesia.
  * Mencegah kemunculan foto stok acak atau tautan gambar rusak (*broken links*).
* **Filter Cerdas Buku SIBI Kemendikdasmen:**
  * Katalog buku teks Kurikulum Merdeka difilter secara otomatis di tingkat backend berdasarkan mata pelajaran yang diampu guru serta tingkat kelas/fase rombelnya (memenuhi kepatuhan **ADR-0011** dan **ADR-0008**).

---

### 4. 🔒 Pengamanan Kredensial Super Admin & Eliminasi Kebocoran
* **Enkripsi Kredensial via Environment Variables:**
  * Kredensial Super Admin platform (`SYSADMIN_EMAIL` dan `SYSADMIN_PASSWORD`) kini diisolasi sepenuhnya melalui *Environment Variables* terenkripsi di Railway.
* **Penghapusan Hardcoded Fallback & Default Password:**
  * Menghapus seluruh nilai sandi bawaan (`sysadmin123`) dari kode sumber backend. Jika variabel *environment* tidak terpasang, sistem langsung menolak login demi mencegah akses tanpa izin (*zero backdoor policy*).
  * Membersihkan template `.env.example` dari kredensial riil.

---

## 🛠️ Petunjuk Pembaruan untuk Pengguna

1. **Bagi Kepala Sekolah & Guru di Android:**
   * Unduh dan pasang file APK rilis terbaru.
   * Lakukan **Keluar (Logout)** 1 kali melalui menu profil, lalu **Masuk (Login)** kembali untuk mendapatkan token sesi baru yang tersinkronisasi dengan server.
2. **Bagi Super Admin Web:**
   * Masuk melalui portal `/system-admin/login` menggunakan email dan kata sandi baru yang telah Anda konfigurasikan di Railway Variables.

