# Integrasi fer ke main

Jalankan dari root Android. Periksa git remote get-url origin dan git status -sb. Pastikan branch fer dan hanya file yang dimaksud akan masuk commit. Hindari git add . pada repo tanpa aturan ignore bersama.

## Persiapan Fer

1. Simpan perubahan yang diinginkan pada fer dengan git add diikuti path spesifik. Periksa git diff --cached dan git diff --cached --check sebelum git commit.
2. Jalankan git fetch origin. Pastikan git status --porcelain kosong. Cek git branch -r untuk memastikan origin/main ada.
3. Jalankan git merge origin/main pada fer agar perubahan terbaru dari tim ikut diuji. Jika terjadi konflik, periksa git status. Selesaikan konflik, stage hanya file yang sudah beres dan jalankan git merge --continue. Gunakan git merge --abort bila ingin kembali ke kondisi sebelum merge yang masih berlangsung.
4. Periksa git diff --stat origin/main...HEAD dan git diff --check origin/main...HEAD. Cek file sensitif yang dilacak dan riwayat perubahan yang akan dikirim. Jika secret sungguhan pernah di-commit, hentikan push dan ganti kunci yang terekspos. Jangan mengandalkan ignore untuk menghapus riwayat.
5. Jalankan tes di TESTING.md. Jika hasil sesuai, jalankan git push -u origin fer. Jika push ditolak karena remote lebih baru, fetch dan periksa perubahan pada origin/fer. Hindari force push.

## Pull request

Buka repo GitHub lalu Pull requests dan New pull request. Pilih base main dan compare fer. Periksa Files changed, buat PR, isi hasil nyata, lalu ikuti pemeriksaan dan review yang diwajibkan repo. Pilih Create a merge commit bila tersedia agar riwayat fer tetap terhubung. Setelah konfirmasi merge, jalankan git fetch origin dan git switch main lalu git pull --ff-only origin main.

Periksa git status -sb dan git log -1 --oneline. Ulangi build dan unit test di main. Jika main lokal menyimpang, periksa git log --oneline --left-right main...origin/main dan jangan memaksa reset. Branch fer dapat dipertahankan. Bila PR di-squash, periksa status Merged di GitHub karena hash commit di main berbeda.

## Anggota lain

Masing-masing mulai dari main yang sudah diperbarui. Gunakan satu branch per fitur, uji di emulator dan buat PR. Jangan menyalin local.properties milik Fer. Saat anggota mengirim PR, reviewer perlu menguji alur masuk, navigasi ke halaman baru, Back dan logout.
