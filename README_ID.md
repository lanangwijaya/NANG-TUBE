# NANG TUBE — Android starter project

## Fitur yang sudah ada
- UI dark premium dengan tab Home, Musik, YouTube, Owner.
- Memilih dan memutar file audio lokal melalui Android Media3.
- MediaSessionService untuk background playback, notifikasi media, dan kontrol layar kunci.
- Tombol pencarian yang membuka hasil di YouTube resmi.
- Kartu sponsor manual dan pratinjau edit sponsor (contoh lokal perangkat).

## Batasan penting
- Integrasi YouTube diarahkan ke aplikasi/situs YouTube resmi. Aplikasi ini tidak mengambil stream YouTube, tidak menghapus iklan, tidak mengunduh video, dan tidak menyediakan background playback YouTube yang melanggar ketentuan.
- Background playback aktif untuk audio lokal yang dimiliki pengguna atau berlisensi.
- Panel sponsor pada starter ini hanya contoh lokal. Belum ada akun owner, backend, pencatatan impresi/klik, atau pembayaran. Pendapatan iklan tidak otomatis terjadi hanya dengan menampilkan kartu sponsor.
- Jangan menambahkan iklan ke konten YouTube atau mengklaim dukungan YouTube tanpa mengikuti kebijakan dan merek dagang yang berlaku.

## Build APK dari HP (tanpa laptop)
1. Unduh ZIP proyek ini.
2. Buka GitHub melalui browser HP dan buat repository baru, misalnya `nang-tube-android`.
3. Upload isi ZIP yang sudah diekstrak ke repository (folder `app`, `gradle.properties`, `settings.gradle.kts`, `build.gradle.kts`, dan `README_ID.md` harus berada di root repository).
4. Di GitHub buka **Actions** → **New workflow** → **set up a workflow yourself**.
5. Buat file `.github/workflows/build.yml` dengan isi:

```yaml
name: Build NANG TUBE APK
on:
  workflow_dispatch:
  push:
    branches: [ main ]
permissions:
  contents: read
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '17'
      - uses: android-actions/setup-android@v3
      - uses: gradle/actions/setup-gradle@v4
      - name: Build debug APK
        run: |
          gradle --version
          gradle assembleDebug
      - name: Upload APK
        uses: actions/upload-artifact@v4
        with:
          name: NANG-TUBE-debug
          path: app/build/outputs/apk/debug/app-debug.apk
```
6. Simpan file, buka tab **Actions**, pilih workflow **Build NANG TUBE APK**, lalu tekan **Run workflow**.
7. Setelah status hijau, buka hasil run → bagian **Artifacts** → unduh `NANG-TUBE-debug`.
8. Ekstrak ZIP artifact, lalu buka `app-debug.apk` dan instal. Jika diminta, izinkan browser memasang aplikasi dari sumber tersebut.

## Build lewat Android Studio
- Gunakan Android Studio versi stabil dengan JDK 17 dan Android SDK 35.
- Open folder proyek, tunggu Gradle Sync, lalu Build → Build APK(s).
- APK debug berada di `app/build/outputs/apk/debug/app-debug.apk`.

## Sebelum rilis publik
- Tambahkan ikon aplikasi dan aset merek milik sendiri.
- Buat login owner yang aman di server (jangan hardcode PIN/password di APK).
- Simpan sponsor di backend, tambahkan periode tayang, tautan sponsor, persetujuan materi, dan laporan klik/impresi.
- Siapkan signing key rilis dan lindungi secara pribadi.
- Uji notifikasi dan background playback pada beberapa versi Android.
