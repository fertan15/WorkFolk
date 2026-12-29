# Rencana 24 halaman WorkFolk

Gunakan sebagai panduan implementasi. Cocokkan kontrak API dengan backend saat ini. Halaman berikut tidak otomatis dianggap selesai.

## Fer • Akun

### P01 • Login

**Semua**

Email, kata sandi, ikon tampilkan sandi, Masuk, Daftar, indikator proses.

Periksa format email dan sandi terisi. Kunci tombol selama request. Simpan token dan user saat berhasil.

Sesi valid membuka 03. Daftar membuka 02. Sesi kedaluwarsa kembali ke 01.

**Uji penerimaan**

Sandi salah menampilkan pesan. Login sukses lalu buka ulang aplikasi tanpa login kedua.

### P02 • Register

**Semua**

Nama, email, kata sandi, konfirmasi, pilihan CLIENT atau FREELANCER, bio dan daftar keahlian opsional.

Nama 2–100 karakter, sandi 8–100 dan harus cocok. Maksimal 20 keahlian. Kirim role sesuai pilihan.

Ambil data.user dan data.token untuk 03. Sediakan tautan kembali ke 01.

**Uji penerimaan**

Sandi 7 karakter ditolak. Email terdaftar tidak menghapus input lain.

### P03 • Home Dashboard

**Keduanya**

Sapaan, pesanan aktif dan terbaru. Klien melihat nilai pesanan selesai dan proyek miliknya. Freelancer melihat nilai pekerjaan selesai, jasa dan lamaran.

Jumlahkan hanya pesanan COMPLETED. Ambil semua halaman yang diperlukan. Pisahkan data yang gagal dimuat dari nilai nol.

Menu Beranda, Jasa, Proyek, Pesanan, Profil. Kartu pesanan mengirim orderId ke 21. Tombol buat membuka 11 atau 15.

**Uji penerimaan**

Coba dua role. Pesanan CANCELLED tidak masuk total. Uji lebih dari satu halaman data.

### P04 • My Profile

**Keduanya**

Avatar, nama, email, peran, bio, keahlian, Edit Profil dan Keluar.

Muat akun aktif. Tampilkan avatar bawaan jika kosong. Minta konfirmasi keluar dan hapus sesi jika setuju.

Edit membuka 05. Keluar membuka 01 dan membersihkan riwayat navigasi.

**Uji penerimaan**

Batal keluar mempertahankan sesi. Setelah keluar tombol Kembali tidak membuka data privat.

### P05 • Edit Profile

**Keduanya**

Nama, bio, daftar keahlian, galeri, opsi kamera CameraX pada tahap lanjutan, pratinjau, Simpan dan Batal.

Nama 2–100 karakter, bio maks. 1.000. Foto JPEG, PNG atau WebP maks. 5 MB. Unggah field avatar terpisah.

Muat nilai dari 04. Simpan perubahan lalu perbarui 04. Versi awal memakai Photo Picker.

**Uji penerimaan**

Jika foto gagal setelah teks tersimpan, ulangi unggahan saja. Uji ukuran lebih dari 5 MB.

### P06 • Public Freelancer Profile

**Keduanya**

Foto, nama, bio, keahlian, rating, jumlah ulasan, komentar terbaru dan kartu jasa aktif.

Gunakan ID freelancer yang dipilih. Sembunyikan edit dan logout. Tampilkan pesan jika belum ada ulasan.

Terima freelancerId dari 09 atau 17. Klik jasa mengirim gigId ke 09.

**Uji penerimaan**

Buka dua penjual berbeda. Profil dan daftar jasa harus berganti sesuai ID.

## Anggota 2 • Jasa

### P07 • Explore Gigs

**Keduanya**

RecyclerView berisi thumbnail, judul, penjual, harga Basic, durasi dan bookmark. Sediakan kategori dan tombol cari.

Muat jasa aktif per halaman. Saat kategori berubah, ulangi dari halaman pertama dan hindari kartu ganda.

Cari ke 08, gigId ke 09, Jasa Saya ke 10, bookmark ke 12.

**Uji penerimaan**

Uji daftar kosong, muat ulang saat gagal dan scroll ke halaman kedua.

### P08 • Search & Filter Gigs

**Keduanya**

Kolom kata kunci, kategori, harga minimum dan maksimum, urutan, Terapkan, Reset, riwayat dan hasil.

Harga tidak negatif dan minimum ≤ maksimum. Pilih newest, price_asc atau price_desc. Simpan riwayat per akun.

Buka dari 07. Klik riwayat mengisi pencarian. Kirim gigId hasil ke 09.

**Uji penerimaan**

Rentang terbalik ditolak. Reset menampilkan hasil awal. Hapus riwayat hanya untuk akun ini.

### P09 • Gig Detail

**Keduanya**

Gambar, judul, deskripsi, tags, durasi, penjual, ulasan, bookmark serta harga BASIC, STANDARD dan PREMIUM.

Pilihan paket mengubah harga. Pesan hanya untuk klien dan jasa aktif. Pemilik mendapat tombol edit.

freelancerId ke 06, gigId ke 11 atau gigId dan tier ke 19.

**Uji penerimaan**

Pilih PREMIUM lalu cek harga di checkout. Jasa nonaktif tidak bisa dipesan.

### P10 • My Gigs

**Freelancer**

Tab aktif dan nonaktif, daftar jasa sendiri, tombol tambah, ubah, sakelar status dan hapus.

Filter dengan ID pengguna aktif. Minta konfirmasi hapus. Kembalikan sakelar ke kondisi awal jika perubahan gagal.

Tambah ke 11 tanpa ID. Edit ke 11 dengan gigId. Muat ulang setelah perubahan.

**Uji penerimaan**

Nonaktifkan satu jasa. Pastikan hilang dari 07 dan muncul di tab nonaktif. Coba batal hapus.

### P11 • Create / Edit Gig

**Freelancer**

Judul, deskripsi, kategori, tags, tiga harga, durasi, thumbnail, tombol buat draf Gemini dan Simpan.

Judul 5–150, deskripsi 20–5.000 karakter. Harga positif Basic ≤ Standard ≤ Premium. Durasi 1–180 hari. Thumbnail maks. 5 MB.

Jika ada gigId isi data lama. Kirim skills untuk draf opsional. Unggah thumbnail setelah ID tersedia. Kembali ke 10.

**Uji penerimaan**

Harga terbalik ditolak. Jika AI gagal, formulir manual tetap bisa disimpan. Gagal upload tidak membuat jasa kedua.

### P12 • Saved Gigs

**Keduanya**

Kartu tersimpan dengan judul, harga terakhir, gambar jika tersedia, waktu simpan, hapus dan info offline.

Room memakai kunci gabungan userId dan gigId. Amati perubahan melalui Flow. Konfirmasi sebelum menghapus.

Terima perubahan dari 07 dan 09. Saat tersambung, periksa ketersediaan sebelum ke 09.

**Uji penerimaan**

Simpan dua kali, tutup aplikasi dan buka offline. Hanya satu kartu muncul. Ganti akun dan cek pemisahan data.

## Anggota 3 • Proyek

### P13 • Explore Jobs

**Keduanya**

Daftar proyek, pencarian, skill, kategori, rentang anggaran, tenggat, status. Tab Proyek Saya untuk klien dan Proposal Saya untuk freelancer.

Freelancer menjelajah proyek OPEN. Gunakan clientId untuk proyek sendiri. Reset pagination ketika filter berubah.

Kirim jobId ke 14. Tambah ke 15. Proposal Saya ke 18.

**Uji penerimaan**

Uji kombinasi filter tanpa hasil, reset filter, dan pastikan proyek pengguna lain tidak masuk Proyek Saya.

### P14 • Job Detail

**Keduanya**

Judul, deskripsi, klien, requiredSkills, anggaran, deadlineDays, status dan aksi sesuai peran.

Freelancer dapat melamar proyek OPEN. Pemilik mengelola proyek dan membuka pelamar. Periksa riwayat untuk mencegah lamaran ganda.

Kirim jobId ke 15 untuk edit, 16 untuk melamar atau 17 untuk daftar pelamar.

**Uji penerimaan**

Proyek yang sudah berjalan tidak bisa dilamar. Klien lain tidak melihat kontrol pemilik.

### P15 • Create / Edit Job

**Klien**

Judul, deskripsi, kategori, keahlian, anggaran minimum dan maksimum, durasi, ide untuk draf Gemini dan Simpan.

Judul 5–150, deskripsi 20–5.000 karakter. Kedua anggaran positif dan min ≤ maks. Durasi 1–365 hari. Ide AI minimal 10 karakter.

Tanpa jobId buat baru. Saat edit isi data dari 14. Tinjau draf AI sebelum menyimpan lalu kembali ke 13 atau 14.

**Uji penerimaan**

Tolak anggaran terbalik. Draf yang diubah pengguna tetap tersimpan jika permintaan AI gagal.

### P16 • Submit Proposal

**Freelancer**

Ringkasan proyek, anggaran, deadline, surat penawaran, penghitung karakter, harga, estimasi hari, pratinjau dan konfirmasi.

coverLetter 15–4.000 karakter, proposedPrice positif, deliveryDays 1–365. Beri peringatan jika melebihi anggaran atau tenggat.

Terima jobId dari 14. Setelah sukses tampilkan status PENDING di 18. Pertahankan input bila koneksi terputus.

**Uji penerimaan**

Tolak surat 14 karakter. Tangani lamaran ganda dan proyek yang ditutup saat formulir terbuka.

### P17 • Manage Applicants

**Klien pemilik**

Daftar pelamar, profil, surat, harga, durasi, status, urut harga atau hari, Terima dan Tolak.

Konfirmasi sebelum memilih satu proposal PENDING pada proyek OPEN. Server menolak proposal pending lain dan membuat order IN_PROGRESS.

freelancerId ke 06. Setelah terima kirim data.order.id ke 21. Segarkan pelamar dan proyek.

**Uji penerimaan**

Uji dua pelamar. Satu diterima, satu ditolak, hanya satu order terbentuk. Tangani konflik dengan muat ulang.

### P18 • My Proposals

**Freelancer**

Daftar proyek yang dilamar, nilai penawaran, durasi, status PENDING, ACCEPTED, REJECTED atau WITHDRAWN dan tombol tarik.

Filter status secara lokal. Hanya proposal PENDING milik sendiri dapat ditarik. Minta konfirmasi. Pasangan proyek dan pelamar tetap unik.

Dari 13 atau 16. jobRequestId membuka 14. Pesanan dari proposal diterima dapat dicari di 20.

**Uji penerimaan**

Tarik satu lamaran. Pastikan tindakan hilang setelah refresh dan tidak ada opsi melamar ulang.

## Anggota 4 • Pesanan

### P19 • Checkout

**Klien**

Ringkasan jasa, penjual, paket pilihan, harga, durasi, kebutuhan klien dan tombol konfirmasi pesanan.

Periksa jasa aktif dan harga terbaru. Kirim gigId, tier dan requirements maksimal 3.000 karakter. Kunci tombol selama request.

Terima gigId dan tier dari 09. Kirim data.id ke 21. Pesanan GIG_DIRECT mulai PENDING. Tidak ada pembayaran riil.

**Uji penerimaan**

Ketuk dua kali dan cek satu order. Jika koneksi putus setelah kirim, cek 20 sebelum mencoba lagi.

### P20 • My Orders

**Keduanya**

Daftar pesanan, pihak terkait, judul jasa atau proyek, nilai, status, filter sumber, riwayat dan muat ulang.

Pisahkan GIG_DIRECT dan JOB_PROPOSAL. Tampilkan data sesuai sumber walau gig kosong. Gunakan role client atau freelancer.

Buka dari 03 atau 18. Kirim orderId ke 21. Segarkan daftar saat kembali.

**Uji penerimaan**

Uji kedua sumber. Order proyek tetap memiliki judul. Filter CANCELLED hanya menampilkan pesanan batal.

### P21 • Order Detail

**Kedua pihak**

Timeline, lawan transaksi, jumlah, paket atau proyek, kebutuhan, tombol terima, batal, kirim hasil, lihat hasil dan ulas.

Hanya freelancer menerima PENDING. Kedua pihak bisa membatalkan PENDING setelah konfirmasi. Order proposal langsung IN_PROGRESS.

Terima orderId dari 17, 19 atau 20. Kirim ke 22 saat berjalan, 23 setelah pengiriman atau 24 bila selesai dan belum diulas.

**Uji penerimaan**

Bandingkan kedua sumber. Pastikan tidak ada Terima atau Batal untuk IN_PROGRESS. Muat ulang bila status berubah.

### P22 • Submit Delivery

**Freelancer terkait**

Kebutuhan klien, pemilih dokumen, nama dan ukuran berkas, ganti file, catatan, progres unggah dan Kirim.

Hanya IN_PROGRESS. Satu berkas wajib maks. 25 MB, misalnya PDF, ZIP, PNG atau DOCX. Catatan maks. 2.000 karakter.

Ambil orderId dari 21. Setelah sukses muat ulang 21 dengan status DELIVERED.

**Uji penerimaan**

Tolak file melebihi batas. Simulasikan unggahan gagal dan periksa status sebelum mengirim ulang.

### P23 • Delivery Preview

**Kedua pihak**

Info freelancer, catatan pengiriman, nama file, pratinjau gambar jika didukung, Unduh dan konfirmasi selesai untuk klien.

Minta URL baru bila kedaluwarsa. Hanya klien dapat menyelesaikan DELIVERED. Berikan opsi unduh jika pratinjau gagal.

Terima orderId dari 21. Setelah COMPLETED, tawarkan 24 dan perbarui 20 serta 21.

**Uji penerimaan**

Uji link kedaluwarsa, unduh PDF dan batalkan konfirmasi. Freelancer tidak bisa menyelesaikan order.

### P24 • Give Review

**Klien pemilik**

Ringkasan pesanan, nama freelancer, bintang 1–5, komentar, penghitung karakter dan tombol Kirim.

Pastikan order COMPLETED dan belum memiliki review. Rating bilangan bulat 1–5, komentar 3–2.000 karakter. Kirim orderId, rating, comment.

Ambil orderId dari 21 atau 23. Kembali ke 21 dan perbarui daftar ulasan di 06 atau 09.

**Uji penerimaan**

Komentar dua karakter ditolak. Setelah sukses tombol ulasan hilang. Uji submit kedua dari sesi lain.
