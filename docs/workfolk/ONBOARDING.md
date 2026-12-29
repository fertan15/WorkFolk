# Memulai WorkFolk untuk anggota kelompok

Gunakan Windows PowerShell dari folder induk tempat project akan disimpan. Satu anggota membuat repo. Anggota lainnya menerima undangan collaborator dari pemilik jika diperlukan. Tidak perlu membuat repo, menjalankan git init, atau menambahkan origin lagi.

## 1. Clone satu kali

Salin URL HTTPS dari repo GitHub milik tim, kemudian jalankan blok ini. Gunakan folder baru jika sudah ada folder WorkFolk yang tidak ingin ditimpa.

```powershell
$repo = Read-Host "Tempel URL HTTPS repo Android WorkFolk"
git clone --branch main $repo WorkFolk
if ($LASTEXITCODE -ne 0) { throw "Clone gagal" }
Set-Location WorkFolk
git remote get-url origin
git status -sb
```

Buat hanya satu branch yang sesuai, misalnya `git switch -c feature/gigs` untuk Anggota 2, `git switch -c feature/jobs` untuk Anggota 3, atau `git switch -c feature/orders` untuk Anggota 4. Jika branch sudah ada di origin, gunakan `git fetch origin` lalu `git switch feature/gigs` dengan nama yang sesuai.

## 2. Siapkan Android

Buka folder yang memuat gradlew.bat dengan Android Studio. Gunakan Android SDK 37 sesuai konfigurasi project, Gradle Wrapper repo, Gradle JDK bawaan Android Studio yang kompatibel dengan project dan emulator seperti Pixel API 35. Jika terminal tidak mengenali Java, samakan JAVA_HOME dengan JDK yang dipakai Android Studio. Gunakan `.\gradlew.bat --version` untuk memeriksa.

Karena tim menggunakan pengecualian lokal, jalankan sekali di setiap clone sebelum staging.

```powershell
$exclude = git rev-parse --git-path info/exclude
@('/local.properties','.env','.env.*','*.jks','*.keystore','/.gradle/','/.idea/','**/build/','/.kotlin/','/captures/') | ForEach-Object {
    if (!(Select-String -LiteralPath $exclude -SimpleMatch -Pattern $_ -Quiet)) {
        Add-Content -LiteralPath $exclude -Value $_ -Encoding Ascii
    }
}
git check-ignore -v local.properties
git ls-files -- local.properties
```

Perintah terakhir seharusnya tidak menampilkan nama file. Jika sudah dilacak, beri tahu Fer. Exclude lokal tidak menghapus file yang sudah dilacak.

Buka local.properties pada root Android. Pertahankan sdk.dir dari Android Studio. Tambahkan atau perbarui masing-masing key sekali.

```properties
BASE_URL=http://10.0.2.2:8080/api/v1/
API_TIMEOUT=30
ENVIRONMENT=development
```

Alamat ini berlaku jika emulator Android Studio dan backend berada di laptop yang sama. Setiap anggota yang memakai alamat tersebut memerlukan backend lokal sendiri. Untuk backend development bersama gunakan URL HTTPS yang diberikan tim dengan akhiran /api/v1/. Jangan memasukkan secret ke BuildConfig. Sync Gradle dan build ulang setelah mengubah konfigurasi. Untuk avatar, pastikan URL yang diberikan server dapat dijangkau perangkat.

## 3. Jalankan backend

Jika Fer sudah memberikan URL server development bersama, cek /health di host tersebut dan lewati instalasi backend lokal. Pastikan tes yang menulis data hanya dijalankan pada database uji.

Jika memilih lokal, minta source backend terpisah dari Fer. Buka terminal kedua pada folder berisi package.json, docker-compose.yml dan prisma/schema.prisma. Gunakan Node.js 20+ dan Docker Desktop. Pada database yang sebelumnya sudah disiapkan, jalankan docker compose up -d postgres dan npm run dev. Untuk instalasi pertama di database kosong milik sendiri, jalankan langkah awal ini.

```powershell
npm ci
if (!(Test-Path .env)) { Copy-Item .env.example .env }
docker compose up -d postgres
docker compose ps
```

Periksa .env backend. Pastikan NODE_ENV=development, PORT=8080, STORAGE_DRIVER=local, TASK_DRIVER=local dan DATABASE_URL menunjuk ke PostgreSQL development sendiri. Gunakan nilai acak berbeda untuk JWT_SECRET, LOCAL_SIGNING_SECRET dan LOCAL_WORKER_SECRET. Jalankan perintah berikut tiga kali untuk membuat nilai masing-masing, lalu simpan hanya di .env backend.

```powershell
node -e "console.log(require('crypto').randomBytes(32).toString('hex'))"
```

GEMINI_API_KEY hanya dibutuhkan untuk fitur AI. Tunggu PostgreSQL healthy. Paket backend awal tidak menyertakan folder migrations. Pada database development kosong yang baru dibuat, gunakan blok berikut. Bila repo backend sudah memiliki migrations, ikuti panduan migrasi tim.

```powershell
npm run db:generate
if ($LASTEXITCODE -ne 0) { throw "Generate gagal" }
npx prisma db push
if ($LASTEXITCODE -ne 0) { throw "Periksa konfigurasi DB" }
npm run dev
```

Jika muncul peringatan data akan hilang, hentikan. Jangan jalankan db:reset atau db:seed pada database berisi data. Seed dari paket awal menghapus data lama. Gunakan Register untuk membuat akun uji.

## 4. Jalankan Android dan kerjakan fitur

Kembali ke terminal Android.

```powershell
Invoke-RestMethod http://localhost:8080/health | Select-Object status,database,environment,aiConfigured
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
```

Untuk server bersama, ganti host /health. Jalankan app di emulator. Uji Login, Dashboard, Profile dan Logout. Jika login gagal, cek BASE_URL, server, dan jaringan. Git tidak menyalin database, backend, atau sesi milik anggota lain.

## 5. Rutinitas Git

Saat working tree bersih, jalankan git fetch origin lalu git merge origin/main di branch pribadi. Jika terjadi konflik, selesaikan bersama pemilik file atau gunakan git merge --abort untuk membatalkan merge yang sedang berlangsung. Jangan melakukan force push.

Sebelum commit, jalankan git status --short. Gunakan git add diikuti path spesifik Kotlin, XML dan test yang dikerjakan. Periksa git diff --cached --stat dan git diff --cached. Setelah itu jalankan git commit -m "feat(gig): implement explore gigs" dengan pesan sesuai fitur, kemudian git push -u origin HEAD. Di GitHub buka pull request dari branch pribadi ke main.
