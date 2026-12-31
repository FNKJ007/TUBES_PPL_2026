# Sistem Perpustakaan

Aplikasi manajemen perpustakaan berbasis Java Swing dengan MySQL.

## Fitur

### Admin
- **Kelola Buku**: CRUD data buku (judul, penulis, penerbit, kategori, tahun terbit, stok)
- **Peminjaman**: Lihat semua peminjaman, kembalikan buku, kelola denda
- **Data User**: Lihat dan hapus anggota perpustakaan

### User (Anggota)
- **Katalog Buku**: Lihat dan pinjam buku yang tersedia
- **Riwayat Peminjaman**: Lihat status peminjaman dan denda

## Aturan Peminjaman

| Aturan | Nilai |
|--------|-------|
| Maksimal lama pinjam | **10 hari** |
| Denda keterlambatan | **Rp 20.000/hari** |
| Maksimal pinjam buku | 5 buku per transaksi |

## Menjalankan Aplikasi

### 1. Setup Database & Environment
Pastikan MySQL berjalan (default kode: `localhost:3306`, user `root`, password kosong). Jika memakai MAMP (umumnya port `8889`) atau konfigurasi lain, atur *environment variable* / *system property* berikut:

- `DB_URL` / `-Ddb.url` (contoh: `jdbc:mysql://localhost:8889/perpustakaan_db?useSSL=false&serverTimezone=Asia/Jakarta`)
- `DB_USER` / `-Ddb.user` (contoh: `root`)
- `DB_PASS` / `-Ddb.password` (isi kredensial lokal Anda; jangan tulis password asli ke repo)

Import skema database (sesuaikan path `mysql` dan kredensial lokal):
```bash
mysql -h 127.0.0.1 -P 3306 -u root -p < sql/create_tables.sql
# Contoh MAMP (macOS):
# /Applications/MAMP/Library/bin/mysql -h 127.0.0.1 -P 8889 -u root -p < sql/create_tables.sql
```

### 2. Dependencies & Classpath (`lib/`)
Pastikan kedua JAR berikut tersedia di folder `lib/`:
- `lib/mysql-connector-j-8.0.33.jar`
- `lib/itextpdf-5.5.13.3.jar`

### 3. Compile
macOS / Linux (separator `:`):
```bash
mkdir -p out/production/TechnoLite-PP2-A-2026
javac -cp "lib/mysql-connector-j-8.0.33.jar:lib/itextpdf-5.5.13.3.jar:src" \
  -d out/production/TechnoLite-PP2-A-2026 \
  $(find src -name "*.java")
```

Windows (separator `;`):
```cmd
javac -cp "lib\mysql-connector-j-8.0.33.jar;lib\itextpdf-5.5.13.3.jar;src" -d out\production\TechnoLite-PP2-A-2026 src\Main.java src\config\*.java src\model\*.java src\controller\*.java src\util\*.java src\view\*.java src\view\admin\*.java src\view\user\*.java
```

### 4. Run
macOS / Linux:
```bash
java -cp "out/production/TechnoLite-PP2-A-2026:lib/mysql-connector-j-8.0.33.jar:lib/itextpdf-5.5.13.3.jar" \
  -DDB_URL="jdbc:mysql://localhost:3306/perpustakaan_db" \
  -DDB_USER="root" \
  -DDB_PASS="<PASSWORD_LOKAL>" \
  Main
```

## Login

| Role | Username | Password |
|------|----------|----------|
| Admin | `admin` | `admin123` |
| User | (daftar baru) | - |

## Struktur Project

```
src/
├── Main.java
├── config/
│   └── DatabaseConnection.java
├── model/
│   ├── User.java
│   ├── Buku.java
│   ├── Order.java
│   └── OrderDetail.java
├── controller/
│   ├── AuthController.java
│   ├── BukuController.java
│   ├── UserController.java
│   └── OrderController.java
├── view/
│   ├── LoginFrame.java
│   ├── RegisterFrame.java
│   ├── admin/
│   │   ├── AdminDashboard.java
│   │   ├── BukuPanel.java
│   │   ├── RevenuePanel.java
│   │   └── UserPanel.java
│   └── user/
│       ├── UserDashboard.java
│       ├── KatalogPanel.java
│       └── OrderPanel.java
└── util/
    ├── Validator.java
    └── PDFExporter.java
```

## Database Schema

- **users**: Data admin dan anggota
- **buku**: Koleksi buku perpustakaan
- **orders**: Data peminjaman (tanggal pinjam, tanggal kembali, denda)
- **order_detail**: Detail buku yang dipinjam
