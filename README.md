# 🏨 SWISS-BELINN INDRAMAYU
**Aplikasi Desktop Admin Panel (`SwissBelApp`) Berbasis Java Swing**

*Mempermudah pemantauan kamar, membantu pengelolaan tamu skala besar, dan mendukung operasional hotel yang lebih terstruktur.*

---

## 📌 Tentang Proyek
**Swiss-Belinn Indramayu — Admin Panel (`SwissBelApp`)** merupakan aplikasi desktop berbasis **Java Swing** yang dikembangkan untuk mempermudah admin dan resepsionis hotel dalam mengelola operasional harian secara terpusat.

Sistem ini menyediakan antarmuka yang bersih dan responsif untuk memantau status kamar secara *live*, mengelola data kamar dan status *housekeeping*, mengelola data tamu dalam skala besar (termasuk dukungan *seed* hingga 500.000 data untuk uji performa UI), serta mengelola informasi akun dan sesi aktif.

Proyek ini dikembangkan sebagai tugas besar mata kuliah **Pemrograman Berorientasi Objek (PBO)** yang mengedepankan prinsip modularitas, pemrosesan asinkron (`SwingWorker`), dan integrasi API.

---

## 🎯 Tujuan
- Mempermudah admin memantau status ketersediaan kamar secara *live*.
- Membantu pengelolaan dan pembaruan status kamar (`Tersedia`, `Terisi`, `Dibersihkan`, `Maintenance`) dengan cepat.
- Memudahkan pencarian, pemfilteran, dan pengelolaan data tamu skala besar tanpa membuat antarmuka membeku (*freeze*).
- Menyeragamkan format label jenis kelamin (`Laki-laki` / `Perempuan`) di seluruh tabel dan riwayat.
- Menyediakan navigasi dan aksi *refresh* yang konsisten di setiap modul aplikasi.

---

## ✨ Fitur Utama

| Fitur | Deskripsi |
| :--- | :--- |
| **Dashboard Live** | Menampilkan ringkasan status kamar, notifikasi *housekeeping*, akses cepat antarmodul, dan tombol *refresh* terintegrasi. |
| **Manajemen Kamar** | Menampilkan kartu KPI (Total, Tersedia, Terisi, Dibersihkan/Perbaikan), pencarian & filter status, serta pembaruan status via klik ganda. |
| **Manajemen Tamu** | Pengelolaan data tamu skala besar (dukungan *seed* 500.000 baris), pencarian *real-time*, tambah tamu baru, dan riwayat menginap. |
| **Normalisasi Data** | Penyeragaman otomatis kode jenis kelamin (`L`/`P`/`M`/`F`) menjadi `"Laki-laki"` atau `"Perempuan"`. |
| **Refresh Asinkron** | Pembaruan data di modul Kamar dan Tamu menggunakan `SwingWorker` agar *Event Dispatch Thread* (EDT) tetap responsif. |
| **Akun & Sesi** | Memantau informasi akun dan sesi aktif dengan aksi *refresh* tampilan yang seragam. |
| **Utilitas Bersama** | Helper terpusat (`RefreshButtonHelper`) dan tema visual (`SwissBelTheme`) untuk menjaga konsistensi UI. |

---

## 👥 Hak Akses & Peran Sistem
Sistem dirancang untuk mendukung alur kerja operasional internal hotel:
1. **Admin Panel** – Memantau keseluruhan KPI kamar, mengelola data kamar, mengelola data tamu, serta memantau sesi aktif.
2. **Operasional / Resepsionis** – Memeriksa ketersediaan kamar, melakukan pencarian data tamu secara cepat, dan memperbarui status kamar pasca *check-in*/*check-out* atau pembersihan.

---

## 🔄 Alur Penggunaan
1. Admin menjalankan aplikasi `SwissBelApp`.
2. Sistem memuat data kamar melalui `KamarApiClient` dan menampilkannya pada **Dashboard**.
3. Admin membuka **Manajemen Kamar** untuk memantau KPI, memfilter status, atau klik ganda pada baris kamar untuk mengubah status.
4. Admin menekan tombol **Refresh** untuk memperbarui data secara asinkron (`SwingWorker`).
5. Admin beralih ke **Manajemen Tamu** untuk mencari data tamu, memeriksa riwayat menginap, atau menambahkan tamu baru.
6. Admin memantau informasi sesi aktif pada modul **Akun & Sesi**.

---

## 🛠️ Teknologi yang Digunakan

| Teknologi | Kegunaan |
| :--- | :--- |
| **Java (JDK 17+)** | Bahasa pemrograman utama |
| **Java Swing** | Pengembangan antarmuka grafis desktop (GUI) |
| **SwingWorker** | Pemrosesan asinkron / multithreading agar UI tidak *freeze* |
| **MySQL** | Target basis data (`db_swissbel_indramayu.sql`) |
| **Git & GitHub** | Sistem kontrol versi dan kolaborasi kode |
| **PowerShell** | Otomatisasi pembersihan BOM UTF-8, kompilasi `javac`, dan eksekusi aplikasi |

---

## ⚙️ Instalasi dan Menjalankan Proyek

### 1. Persiapan
Pastikan perangkat telah memiliki:
- **JDK** (Java 17 atau lebih baru)
- **Git**
- **PowerShell** (Windows)
- **MySQL / Laragon** (bila menghubungkan data *live* ke `db_swissbel_indramayu.sql`)

### 2. Clone Repository
```powershell
git clone URL_REPOSITORY
cd swissbell-indramayu-tubesPBO\swissbel-client
```

### 3. Bersihkan BOM UTF-8 (Opsional bila muncul error `\ufeff`)
```powershell
$utf8NoBom = New-Object System.Text.UTF8Encoding($false)
Get-ChildItem -Path .\src -Recurse -Filter *.java | ForEach-Object {
    $bytes = [System.IO.File]::ReadAllBytes($_.FullName)
    while ($bytes.Length -ge 3 -and $bytes[0] -eq 0xEF -and $bytes[1] -eq 0xBB -and $bytes[2] -eq 0xBF) {
        $bytes = $bytes[3..($bytes.Length - 1)]
    }
    $text = [System.Text.Encoding]::UTF8.GetString($bytes)
    [System.IO.File]::WriteAllText($_.FullName, $text, $utf8NoBom)
}
```

### 4. Kompilasi Proyek
```powershell
if (Test-Path .\out) { Remove-Item -Recurse -Force .\out }
New-Item -ItemType Directory -Path .\out | Out-Null

$sources = Get-ChildItem -Path .\src -Recurse -Filter *.java |
    Where-Object { $_.FullName -notmatch '\\backup_' } |
    Select-Object -ExpandProperty FullName

javac -encoding UTF-8 -cp ".;lib\*" -d out $sources
```

### 5. Jalankan Aplikasi
```powershell
java -cp "out;lib\*" SwissBelApp
```

---

## 📂 Struktur Proyek
```text
swissbel-client/
│
├── lib/                        # Library / dependency JAR eksternal
├── out/                        # Hasil kompilasi .class (diabaikan di Git)
└── src/
    ├── SwissBelApp.java        # Entry point aplikasi
    ├── api/
    │   └── KamarApiClient.java
    ├── model/
    │   └── Kamar.java
    └── view/
        ├── akun/
        │   └── AkunSesiPanel.java
        ├── common/
        │   └── RefreshButtonHelper.java
        ├── dashboard/
        │   └── DashboardPanel.java
        ├── kamar/
        │   └── ManajemenKamarPanel.java
        ├── tamu/
        │   └── ManajemenTamuPanel.java
        └── theme/
            └── SwissBelTheme.java
```

---

## 🎓 Informasi Proyek

| Keterangan | Detail |
| :--- | :--- |
| **Nama Proyek** | Swiss-Belinn Indramayu — Admin Panel (`SwissBelApp`) |
| **Jenis Proyek** | Tugas Besar Pemrograman Berorientasi Objek (PBO) |
| **Program Studi** | D3 Teknik Informatika |
| **Institusi** | Politeknik Negeri Indramayu |
| **Tahun** | 2026 |

---

## 👩‍💻 Tim Pengembang
- Amanda Zulfah
- Anggi Kumalasari
- Dea Chelsya Lovany

---

**SWISS-BELINN INDRAMAYU — ADMIN PANEL**  
*Mendukung pemantauan kamar dan pengelolaan tamu yang lebih terstruktur.*  
© 2026 D3 Teknik Informatika, Politeknik Negeri Indramayu
