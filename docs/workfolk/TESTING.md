# Pengujian dan pemeriksaan sebelum merge

Catat commit dari git rev-parse --short HEAD, perangkat, tanggal, environment dan penguji di deskripsi PR. Isi hasil sesuai laporan. Jangan menandai tes yang belum dijalankan.

## Tes otomatis

Jalankan dari root Android pada PowerShell. Pastikan backend dan emulator menggunakan database development terpisah dari data pengguna. AuthenticationTest dan ProfileApiTest dapat membuat akun dummy baru setiap kali dijalankan. Jangan mengarahkan rangkaian tes ini ke production. Jangan menghapus data aplikasi yang masih dibutuhkan untuk demo.

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest
if ($LASTEXITCODE -ne 0) { throw "Perbaiki build, unit test atau lint" }
.\gradlew.bat :app:connectedDebugAndroidTest
if ($LASTEXITCODE -ne 0) { throw "Periksa laporan androidTest" }
```

| Kelas | Lokasi | Target rancangan | Hasil aktual |
|---|---|---:|---|
| UtilityTest | test | 10 | Belum dicatat |
| DashboardRulesTest | test | 10 | Belum dicatat |
| BackendConnectionTest | androidTest | 3 | Belum dicatat |
| RoomDatabaseTest | androidTest | 8 | Belum dicatat |
| AuthenticationTest | androidTest | 8 | Belum dicatat |
| ProfileApiTest | androidTest | 12 | Belum dicatat |

Jumlah rancangan 51. Gunakan jumlah aktual per kelas karena ada kemungkinan tes contoh bawaan, beberapa emulator atau tes yang dilewati. Pastikan tidak ada target yang tidak ditemukan, gagal atau dilewati. Lihat app/build/reports/tests/testDebugUnitTest/index.html, app/build/reports/androidTests/connected/debug/index.html dan app/build/reports/lint-results-debug.html.

## Uji manual P01–P06

- [ ] P01. Password salah ditolak. Login benar membuka dashboard sesuai role. Tutup dan buka kembali aplikasi untuk memeriksa sesi.
- [ ] P02. Coba email duplikat, password kurang dari delapan karakter dan dua role. Gunakan akun uji.
- [ ] P03. Periksa total pesanan selesai, jumlah aktif dan tiga pesanan terbaru. Coba satu akun tanpa pesanan dan satu akun dengan data. Pastikan error tidak ditampilkan sebagai Rp0.
- [ ] P03 Client. Pilih proyek terbuka, periksa rekomendasi jasa, coba View freelancer dan generate AI bila tersedia.
- [ ] P03 Freelancer. Periksa jumlah jasa aktif, proposal, pekerjaan yang sudah dilamar, dan rekomendasi berdasarkan skills.
- [ ] P04. Periksa perbedaan Client dan Freelancer, lalu batal logout. Logout sungguhan harus membersihkan sesi dan riwayat halaman privat.
- [ ] P05. Uji nama satu huruf, bio kosong, skills duplikat, Cancel, rotasi, preview, Undo dan foto terlalu besar. Simpan foto valid dan cek setelah login ulang.
- [ ] P06. Buka dua ID freelancer berbeda. Pastikan isi berbeda, email tersembunyi, pagination berfungsi jika ada data, ulasan kosong ditangani dan summary tersimpan dapat dibuka lagi.
- [ ] Matikan backend lokal milik sendiri sebentar, cek pesan error lalu hidupkan kembali dan tekan Retry. Jangan matikan server bersama.
- [ ] Ganti akun Client ke Freelancer dan sebaliknya. Periksa profil, daftar, sesi, saved gigs dan history sesuai akun bila halaman tersedia.
- [ ] Hapus akses debug yang memasang UUID tetap. Jika fitur tim belum terhubung, catat secara eksplisit sebagai integrasi tertunda.

## Perapian

Format hanya file yang dikerjakan dengan Ctrl+Alt+L dan Optimize Imports dengan Ctrl+Alt+O pada keymap Windows bawaan. Periksa diff. Cari Log.d, println, Test ID, TODO dan data dummy. Pertahankan data uji di source set tes. Jangan menghapus helper bersama hanya karena belum dipanggil. Jangan menjalankan penghapusan resource massal saat halaman anggota lain masih dikembangkan.

## Templat deskripsi pull request

- Tujuan dan halaman yang berubah
- Branch asal dan commit yang diuji
- Hasil build, lint, tes JVM dan tes perangkat beserta jumlah gagal atau dilewati
- Hasil uji manual Client dan Freelancer
- Screenshot yang sudah disensor bila dibutuhkan
- Deep link atau dependensi lintas anggota yang belum tersedia
- Risiko dan cara verifikasi setelah merge
