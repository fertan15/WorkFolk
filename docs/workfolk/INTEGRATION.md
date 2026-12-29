# Kontrak integrasi Android

## Jaringan dan sesi

Base URL Retrofit berakhir dengan /api/v1/. Gunakan path relatif pada anotasi Retrofit. GET /health berada di luar prefix tersebut. RetrofitClient.create(Service::class.java) menggunakan interceptor sesi. Jangan menyimpan bearer token dalam XML, mencetaknya di Logcat atau mengirimnya ke host lain.

Response sukses umumnya memiliki success, message dan data. List terpaginasikan juga memiliki meta.page, limit, total dan totalPages. Model response disesuaikan dengan bentuk data endpoint. Periksa status HTTP sebelum membaca data. Bedakan 401, validasi 400, data tidak ditemukan 404 dan gangguan jaringan. Pertahankan pembatalan coroutine dengan melempar ulang CancellationException.

| Fitur | Method dan path relatif | Data penting |
|---|---|---|
| Masuk | POST auth/login, POST auth/register | data.user dan data.token |
| Sesi | GET auth/me atau GET users/me | user aktif |
| Profil | PATCH users/me | name 2–100, bio hingga 1000, skills maksimal 20 dengan panjang 1–50 per item |
| Avatar | POST users/me/avatar | multipart avatar, JPEG/PNG/WebP hingga 5 MiB |
| Profil publik | GET users/{id} | UUID freelancer, jangan tampilkan email |
| Jasa | GET gigs, GET gigs/{id}, POST gigs, PATCH atau DELETE gigs/{id} | gunakan freelancerId dan isActive=true untuk daftar publik |
| Thumbnail | POST gigs/{id}/thumbnail | multipart thumbnail |
| Proyek | GET jobs, GET jobs/{id}, POST jobs, PATCH atau DELETE jobs/{id} | clientId, status=OPEN |
| Proposal | POST atau GET jobs/{jobId}/proposals, GET proposals/me | daftar milik sendiri berupa array |
| Keputusan | PATCH proposals/{id}/accept, reject atau withdraw | suffix terakhir mengikuti aksi |
| Pesanan | POST orders, GET orders, GET orders/{id} | gigId, tier, requirements untuk direct order. Filter GET role=client atau freelancer |
| Status | PATCH orders/{id}/accept, complete atau cancel | suffix terakhir mengikuti aksi |
| Hasil kerja | POST orders/{id}/deliver | multipart file dan deliveryNote |
| Unduhan | GET orders/{id}/deliverable-url, GET orders/{id}/download | ikuti URL sementara yang diterbitkan server |
| Ulasan | POST reviews, GET reviews/freelancer/{freelancerId} | daftar ada di data.reviews |
| AI | POST ai/match-recommendations | hanya jobRequestId atau freelancerId, limit 1–10 |
| AI | POST ai/summarize-reviews/{freelancerId} | perlu autentikasi dan ulasan. Hasil disimpan di aiReviewSummary |
| AI | POST ai/generate-gig, POST ai/generate-job-brief | draf yang perlu diperiksa pengguna |

## Komponen bersama

- Gunakan ViewBinding dan observe(viewLifecycleOwner). Lepaskan binding yang disimpan sebagai properti di onDestroyView.
- Gunakan UiState untuk Idle, Loading, Empty, Success dan Error. Untuk daftar gunakan layout_ui_state bersama konten dan tombol retry. Lihat deklarasi UiStateComponent, DialogUtils dan StatusBadge sebelum memanggil helper.
- ImageUtils.loadAvatar(imageView, url) dan ImageUtils.loadThumbnail(imageView, url) menangani gambar. AvatarUtils membaca foto dan menyiapkan multipart avatar. Gunakan CurrencyUtils dan DateUtils sesuai signature pada repo.
- Gunakan AppDatabase.getDatabase(context) dengan savedGigDao() dan searchHistoryDao(). Batasi data dengan userId aktif. Jangan simpan password dalam Room.
- Tambahkan strings dengan prefix fitur agar tidak bentrok. Gunakan warna wf_primary, wf_background, wf_surface, wf_border, wf_text_primary dan wf_text_secondary. Hindari mengubah style global untuk satu halaman.

## Navigasi

Menu utama memakai dashboardFragment, gigListFragment, jobListFragment, orderListFragment dan myProfileFragment. Pertahankan ID agar pemilihan tab oleh MainActivity tetap berfungsi. Gunakan nav_account.xml sebagai contoh untuk graph per fitur. Tambahkan include di nav_graph.xml sekali setelah file tujuan tersedia. Jangan daftarkan destination yang sama dua kali.

| URI internal | Pemilik | Argumen |
|---|---|---|
| workfolk://account/edit-profile | Fer | tidak ada |
| workfolk://account/freelancer/{freelancerId} | Fer | freelancerId |
| workfolk://gig/detail/{gigId} | Anggota 2 | gigId |
| workfolk://gig/create | Anggota 2 | gigId nullable jika memakai form gabungan |
| workfolk://job/detail/{jobId} | Anggota 3 | jobId |
| workfolk://job/create | Anggota 3 | jobId nullable jika memakai form gabungan |
| workfolk://order/detail/{orderId} | Anggota 4 | orderId |

Gunakan AccountNavigator.openFreelancerProfile(findNavController(), freelancerId) dari P09 dan P17. Kirim ID freelancer yang dipilih. Halaman P19 menerima gigId dan tier BASIC, STANDARD atau PREMIUM. P16–P17 menerima jobId dan P21–P24 menerima orderId. Semua ID adalah String UUID. Kontrak anggota 2–4 perlu dicek pada branch masing-masing.

Tambahkan elemen berikut di dalam destination P09 jika belum ada.

```xml
<argument android:name="gigId" app:argType="string" />
<deepLink app:uri="workfolk://gig/detail/{gigId}" />
```

## Aturan bisnis yang perlu dipertahankan

- Dashboard menjumlahkan totalPrice dari order COMPLETED pada semua halaman. PENDING, IN_PROGRESS dan DELIVERED dihitung aktif. CANCELLED tidak masuk keduanya. Nilai selesai bukan saldo yang sudah dibayarkan.
- Rekomendasi lokal memakai maksimal 25 kandidat. Tombol AI memanggil server saat ditekan. Jangan menyertakan Gemini API key dalam Android.
- Simpan teks profil sebelum avatar. Jika hanya upload gagal, pertahankan preview lalu ulangi upload. Batalkan perubahan tanpa menyimpan saat pengguna menyetujui dialog.
- Uji profil tanpa review, dengan review, dan kasus token tidak valid. Jangan menyatakan fitur AI lulus jika hanya rekomendasi lokal yang diuji.
