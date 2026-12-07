# Smart PC Upgrade Compatibility Advisor

Aplikasi konsol (CLI) berbasis **Java + SWI-Prolog** untuk membantu memilih komponen PC (CPU, GPU, RAM, Motherboard) dan menganalisis **bottleneck** antara CPU dan GPU. Java menangani antarmuka dan alur program, sedangkan **basis pengetahuan (database) dan aturan analisis ada di Prolog**. Keduanya dihubungkan lewat **JPL** (Java–Prolog Interface).

> Tugas Besar / LKM M12 Pemrograman Lanjut — TI-A, Kelompok 3
> Anggota: _(isi nama anggota kelompok di sini)_

---

## Daftar Isi

1. [Fitur](#fitur)
2. [Struktur Folder](#struktur-folder)
3. [Prasyarat](#prasyarat)
4. [Cara Menjalankan](#cara-menjalankan)
5. [Cara Memakai Program](#cara-memakai-program)
6. [Mengatasi Perbedaan Environment (Versi Java / Prolog)](#mengatasi-perbedaan-environment-versi-java--prolog)
7. [Troubleshooting](#troubleshooting)
8. [Catatan Data](#catatan-data)

---

## Fitur

**1. Database komponen di Prolog** (`Prolog/Database.pl`)

| Komponen    | Jumlah data | Atribut utama                                        |
|-------------|-------------|------------------------------------------------------|
| CPU         | 89          | nama, brand, tahun, harga, clock, socket, skor       |
| GPU         | 18          | nama, brand, tahun, harga, VRAM, TDP, interface, skor|
| RAM         | 13          | nama, brand, tahun, harga, versi DDR, kecepatan      |
| Motherboard | 50          | nama, brand, tahun, harga, socket CPU, interface GPU, versi DDR |

**2. Pemilihan komponen interaktif** (menu 1)
- Pilih CPU, GPU, RAM, dan Motherboard dari daftar berhalaman (10 item per halaman).
- Navigasi dengan keyboard langsung di terminal (tanpa perlu mengetik nomor).
- Komponen yang sudah dipilih ditampilkan di ringkasan setiap kali kembali ke menu.

**3. Filter dan pengurutan** (tombol `F` di dalam daftar)
- `kata:i7` atau cukup `i7` — cari kata kunci pada nama, brand, tahun, dan spesifikasi (beberapa kata = semuanya harus cocok)
- `tahun:2025` atau cukup `2025` — filter tahun rilis (4 digit)
- `harga:5jt-10jt` — filter rentang harga (angka rupiah atau format `5jt`); bisa juga `min:5jt` dan `max:10jt`
- `urut:termurah` / `urut:termahal` — urutkan berdasarkan harga (kata `termurah` / `termahal` saja juga bisa)
- `reset` — hapus semua filter

  Beberapa filter bisa digabung dalam satu baris, contoh: `i5 tahun:2024 urut:termurah`. Tekan `Enter` tanpa mengetik apa pun untuk mempertahankan filter yang sedang aktif.

**4. Analisis bottleneck CPU vs GPU** (menu 2)
- Skor CPU dan GPU dinormalisasi terhadap skor tertinggi di database, lalu dihitung selisih performanya (dilakukan di Prolog lewat predikat `cek_bottleneck/5`).
- Hasil: persentase selisih, komponen yang menjadi bottleneck (CPU / GPU / seimbang), kategori, dan saran.

| Selisih performa | Kategori        |
|------------------|-----------------|
| < 10%            | Seimbang        |
| 10% – 25%        | Dapat diterima  |
| > 25%            | Signifikan      |

**5. Tier performa 1–5**
- Skor mentah CPU dan GPU dikonversi menjadi tier 1–5 (relatif terhadap skor terendah dan tertinggi di database) agar mudah dibaca.

**6. Logika kompatibilitas** (kelas `PCBuild`)
- Pengecekan socket CPU ↔ Motherboard dan versi DDR RAM ↔ Motherboard, serta penjumlahan total harga, tersedia di kelas `PCBuild` dan `NoCompatibleBuildException`.

---

## Struktur Folder

```
project-akhir-pemlan/
├── Java/                       # Source code Java (package: Java)
│   ├── Main.java               # Entry point + menu utama
│   ├── DataLoader.java         # Memuat data dari Prolog ke objek Java
│   ├── ComponentPagination.java# Daftar berhalaman + filter (JLine)
│   ├── ComponentRepository.java
│   ├── BottleneckChecker.java  # Memanggil cek_bottleneck/5 di Prolog
│   ├── PCBuild.java            # Cek kompatibilitas & total harga
│   ├── NoCompatibleBuildException.java
│   ├── HardwareComponent.java  # Kelas induk komponen
│   └── CPU.java, GPU.java, RAM.java, Motherboard.java, RGB.java
├── Prolog/
│   ├── Database.pl             # Database + aturan bottleneck (DIPAKAI program)
│   └── backup-database-with-mobile.pl  # Cadangan lama, TIDAK dipakai program
├── Intel Data/                 # CSV spesifikasi Intel (data referensi)
├── lib/                        # Dependensi: jline-3.28.0.jar, jansi-2.4.1.jar
└── .vscode/settings.json       # Path library untuk VS Code
```

---

## Prasyarat

| Kebutuhan       | Versi yang sudah diuji / disarankan                         |
|-----------------|-------------------------------------------------------------|
| JDK             | 11 atau lebih baru (diuji dengan JDK 21)                    |
| SWI-Prolog      | 9.x **dengan JPL** (diuji dengan 9.0.4)                     |
| JLine & Jansi   | Sudah termasuk di folder `lib/`                             |
| Terminal        | Terminal asli (lihat [Troubleshooting](#troubleshooting))   |

> **Penting:** kode memakai paket `org.jpl7`, jadi butuh JPL versi 7 ke atas yang ikut terpasang bersama SWI-Prolog modern. Versi lama (`org.jpl`) tidak akan cocok.

### Instalasi cepat

**Windows**
1. Pasang JDK (mis. Temurin / OpenJDK) dari adoptium.net.
2. Pasang SWI-Prolog 64-bit dari swi-prolog.org (JPL sudah disertakan, biasanya di `C:\Program Files\swipl`).
3. Pastikan keduanya **sama-sama 64-bit**.

**Ubuntu / Debian**
```bash
sudo apt update
sudo apt install default-jdk swi-prolog swi-prolog-java
```

**Fedora** (nama paket JPL bisa berbeda; cek dengan `dnf search swi-prolog`)
```bash
sudo dnf install java-latest-openjdk-devel swi-prolog swi-prolog-java
```

**macOS (Homebrew)**
```bash
brew install openjdk swi-prolog
```

---

## Cara Menjalankan

> **Selalu jalankan dari folder root project** (folder yang berisi `Java/`, `Prolog/`, dan `lib/`). Program membaca `Prolog/Database.pl` secara relatif dari folder tempat Java dijalankan.

### 1. Clone repo

```bash
git clone https://github.com/Kirosaurus/project-akhir-pemlan.git
cd project-akhir-pemlan
```

### 2. Cari lokasi `jpl.jar`

Lokasinya berbeda-beda tiap sistem:

| Sistem                | Lokasi umum `jpl.jar`                                   |
|-----------------------|---------------------------------------------------------|
| Windows               | `C:\Program Files\swipl\lib\jpl.jar`                    |
| Ubuntu / Debian       | `/usr/lib/swi-prolog/lib/jpl.jar`                       |
| Fedora                | `/usr/lib64/swipl/lib/jpl.jar`                          |

Jika tidak ketemu, cari dengan:

```bash
# Windows (PowerShell)
Get-ChildItem "C:\Program Files\swipl" -Recurse -Filter jpl.jar
```

### 3. Windows (PowerShell)

```powershell
$SWI = "C:\Program Files\swipl"
$JPL = "$SWI\lib\jpl.jar"

# Agar jpl.dll dan libswipl.dll ditemukan
$env:SWI_HOME_DIR = $SWI
$env:PATH = "$SWI\bin;$env:PATH"

# Kompilasi
New-Item -ItemType Directory -Force out | Out-Null
javac -d out -cp "lib/*;$JPL" Java/*.java

# Jalankan
java -Djava.library.path="$SWI\bin" -cp "out;lib/*;$JPL" Java.Main
```

> Di Windows pemisah classpath adalah `;`, sedangkan di Linux/macOS adalah `:`.

### 3B. VS Code

1. Buka folder project di VS Code (pasang *Extension Pack for Java*).
2. Di `.vscode/settings.json` sudah ada pengaturan `java.project.referencedLibraries` untuk `lib/**/*.jar` serta path `jpl.jar` Windows dan Fedora. **Tambahkan path `jpl.jar` milikmu** jika berbeda (mis. Ubuntu: `/usr/lib/swi-prolog/lib/jpl.jar`).
3. Jalankan `Main.java` **lewat terminal VS Code** (bukan tombol Run bawaan) agar navigasi keyboard berfungsi. Gunakan perintah dari langkah 3A/3B.

---

## Cara Memakai Program

Setelah dijalankan, akan tampil menu utama:

```
=== Sistem Rekomendasi Komponen PC ===
1. Cari Rekomendasi
2. Cek Performa atau Kompatibilitas dari Komponen yang Dipilih
3. Keluar
```

### Menu 1 — Cari Rekomendasi

Pilih komponen yang ingin diisi (CPU, GPU, RAM, Motherboard). Di dalam daftar berhalaman:

| Tombol            | Fungsi                                  |
|-------------------|-----------------------------------------|
| `←` / `→`         | Halaman sebelumnya / berikutnya         |
| `↑` / `↓`         | Pindah baris                            |
| `Enter`           | Pilih komponen yang disorot             |
| `F`               | Buka filter dan urut harga              |
| `Q`               | Batal dan kembali                       |

Pilih opsi `5` untuk kembali ke menu utama.

### Menu 2 — Cek Performa (Bottleneck)

Wajib sudah memilih **CPU dan GPU** di menu 1. Program menampilkan selisih performa, komponen yang jadi bottleneck, kategori, dan saran upgrade.

### Menu 3 — Keluar

---

## Mengatasi Perbedaan Environment (Versi Java / Prolog)

Karena Java dan Prolog dihubungkan lewat library native (JPL), masalah paling sering muncul karena **versi atau arsitektur yang tidak cocok antar anggota tim**. Checklist berikut membantu menyamakan environment.

### 1. Samakan arsitektur (32/64-bit)
JDK, SWI-Prolog, dan JPL harus **sama-sama 64-bit** (atau sama-sama 32-bit). Campuran keduanya menyebabkan `UnsatisfiedLinkError` atau `Can't load IA 32-bit .dll on a AMD 64-bit platform`.

### 2. Cek versi yang terpasang

```bash
java -version
javac -version
swipl --version
```

Pastikan `java` dan `javac` memiliki versi **major yang sama** (keduanya 17, atau keduanya 21).

### 3. Gunakan `jpl.jar` dari instalasi SWI-Prolog yang sama
`jpl.jar` dan library native (`jpl.dll` / `libjpl.so`) harus berasal dari **satu instalasi SWI-Prolog yang sama**. Jangan mencampur `jpl.jar` dari satu versi dengan SWI-Prolog versi lain.

### 4. Kompilasi untuk target versi yang lebih rendah
Jika teman memakai Java lebih lama dari yang kamu pakai, kompilasi dengan `--release`:

```bash
javac --release 11 -d out -cp "lib/*:$JPL_JAR" Java/*.java
```

Hasil kompilasi bisa dijalankan di Java 11 atau lebih baru. Ini mencegah error `UnsupportedClassVersionError`.

### 5. Atur variabel lingkungan jika JPL tidak ketemu

| Variabel          | Fungsi                                                       |
|-------------------|--------------------------------------------------------------|
| `SWI_HOME_DIR`    | Folder instalasi SWI-Prolog                                  |
| `LD_LIBRARY_PATH` | (Linux) folder berisi `libswipl.so` dan `libjpl.so`          |
| `PATH`            | (Windows) harus memuat `C:\Program Files\swipl\bin`          |
| `-Djava.library.path` | Argumen JVM, arahkan ke folder library native JPL       |

Untuk mencari tahu folder instalasi SWI-Prolog:

```bash
swipl --dump-runtime-variables | grep PLBASE
```

### 6. Satu perintah untuk semua anggota (opsional)
Agar tidak repot mengetik ulang, simpan path masing-masing di satu skrip lokal (jangan di-commit jika path-nya berbeda tiap orang), misalnya `run.sh`:

```bash
#!/usr/bin/env bash
JPL_JAR="${JPL_JAR:-/usr/lib/swi-prolog/lib/jpl.jar}"
mkdir -p out
javac -d out -cp "lib/*:$JPL_JAR" Java/*.java && \
java -cp "out:lib/*:$JPL_JAR" Java.Main
```

Jalankan dengan `JPL_JAR=/path/ke/jpl.jar ./run.sh` jika lokasi `jpl.jar` berbeda.

---

## Troubleshooting

| Gejala / Error | Penyebab umum | Solusi |
|---|---|---|
| `package org.jpl7 does not exist` / `ClassNotFoundException: org.jpl7.Query` | `jpl.jar` belum masuk classpath | Tambahkan path `jpl.jar` ke `-cp` (lihat langkah 2) |
| `UnsatisfiedLinkError: no jpl in java.library.path` | Library native JPL tidak ditemukan | Atur `-Djava.library.path`, `LD_LIBRARY_PATH` (Linux), atau `PATH` (Windows) |
| `Can't load IA 32-bit .dll on a AMD 64-bit platform` | Java dan SWI-Prolog beda arsitektur | Pasang keduanya versi 64-bit |
| `UnsupportedClassVersionError` | Dikompilasi dengan Java lebih baru dari yang menjalankan | Kompilasi dengan `--release 11` atau samakan versi Java |
| `PrologException: existence_error(source_sink, '.../Prolog/Database.pl')` | Program dijalankan bukan dari folder root project | `cd` ke folder root (yang berisi `Java/` dan `Prolog/`) lalu jalankan lagi |
| `IllegalStateException: Gagal memuat database Prolog` | File `Database.pl` tidak terbaca atau ada error sintaks | Cek path file; buka dengan `swipl Prolog/Database.pl` untuk melihat pesan error |
| `NoClassDefFoundError: org/jline/...` | JLine/Jansi tidak ada di classpath | Pastikan `lib/*` ada di `-cp` |
| `Gagal membuka terminal interaktif` atau tombol panah tidak berfungsi | Dijalankan lewat konsol IDE (Run window) yang bukan terminal asli | Jalankan lewat terminal sungguhan (Terminal VS Code, PowerShell, Windows Terminal, bash) |
| Layar berantakan di Windows lama | Terminal tidak mendukung ANSI | Gunakan Windows Terminal atau PowerShell terbaru |

Untuk memastikan semuanya terpasang dengan benar, jalankan program dan pilih menu `3` (Keluar). Jika menu utama tampil tanpa error, berarti Java, JPL, dan `Database.pl` sudah terhubung dengan baik.

---

## Catatan Data

- Database yang dipakai program adalah `Prolog/Database.pl`. File `Prolog/backup-database-with-mobile.pl` adalah cadangan versi lama (berisi lebih banyak CPU/GPU, tetapi tanpa data RAM dan Motherboard dan dengan skor CPU yang belum lengkap), jadi **jangan** dipakai sebagai pengganti.
- Beberapa harga, VRAM, dan TDP bernilai `unknown` di database; program menanganinya sebagai data kosong.
- Folder `Intel Data/` berisi ekspor CSV perbandingan spesifikasi produk Intel sebagai sumber data referensi.
- Skor tertinggi di database dipakai sebagai patokan normalisasi bottleneck; menambah CPU/GPU dengan skor lebih tinggi akan mengubah hasil normalisasi komponen lain.
