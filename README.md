# WorkFolk • Android

WorkFolk mempertemukan klien dan freelancer. Klien dapat mencari jasa atau memasang proyek. Freelancer dapat menawarkan jasa dan mengirim proposal. Tim mengaitkan proyek NMP ini dengan SDG 8, target 8.5 dan indikator 8.5.2, melalui akses ke peluang kerja. Aplikasi tidak mengukur angka pengangguran secara langsung.

## Mulai di sini

1. Baca [Panduan anggota](docs/workfolk/ONBOARDING.md) untuk menyiapkan Android Studio, backend development dan branch pribadi.
2. Buka project pada folder yang memiliki `gradlew.bat`. Pilih emulator dan lakukan Gradle Sync.
3. Jalankan `./gradlew.bat :app:assembleDebug :app:testDebugUnitTest` melalui PowerShell.
4. Lihat [kontrak API dan navigasi](docs/workfolk/INTEGRATION.md), [rencana halaman](docs/workfolk/PAGES.md), dan [pengujian](docs/workfolk/TESTING.md).

Panduan merge dan pull request tersedia di [Alur Git](docs/workfolk/GIT.md).

## Pembagian tim

| Pemilik | Area | Halaman | Branch yang disarankan |
|---|---|---|---|
| Fer | Akun dan dashboard | P01–P06 | fer |
| Anggota 2 | Jasa | P07–P12 | feature/gigs |
| Anggota 3 | Proyek dan proposal | P13–P18 | feature/jobs |
| Anggota 4 | Pesanan dan review | P19–P24 | feature/orders |

Dokumen ini membedakan rencana 24 halaman dari hasil pengujian. Dasar aplikasi dan P01–P06 disiapkan oleh Fer. Periksa bagian fitur lainnya pada branch masing-masing. Dashboard menggunakan dialog atau menu daftar ketika tujuan detail dan form belum terdaftar.

## Arsitektur

Kotlin, XML, ViewBinding, Navigation Component, ViewModel, LiveData, Retrofit, OkHttp, Gson, Coil dan Room. Lokasi kode utama adalah `app/src/main/java/com/example/workfolk`.

- `core/` memuat jaringan, sesi, model umum, database lokal dan utilitas.
- `feature/account/`, `feature/gig/`, `feature/job/` dan `feature/order/` memisahkan fitur.
- `shared/` menyimpan dialog dan komponen bersama.
- `app/src/test/` untuk unit test JVM. `app/src/androidTest/` untuk pengujian emulator.
- Fragment mengelola tampilan. ViewModel mengelola state. Repository memanggil Retrofit atau DAO.
- PostgreSQL diakses lewat REST API Express dan Prisma. Room menyimpan data lokal seperti jasa tersimpan dan riwayat pencarian berdasarkan akun.

## Aturan kerja

Buka satu pull request per fitur menuju main. Sebelum merge, sertakan hasil tes dan bukti tampilan tanpa data pribadi. Koordinasikan perubahan pada MainActivity, resource bersama, Gradle dan graph utama. Simpan kunci Gemini, data login database dan secret JWT di backend. Jangan commit local.properties, file .env, keystore, token, hasil build atau file private pengguna.
