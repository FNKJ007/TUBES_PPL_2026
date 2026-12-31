# A4-2 — Desain Before/After dan Hasil Regresi

- Basis: `tubes/integration` commit `bc099fa`
- Branch: `rm/perfective-denda-validation`
- Tanggal uji: 31 Desember 2026

Kedua diagram memakai posisi class yang sama. Hanya class yang terkait denda dan validasi yang digambar. Panah berarti "memakai".

## Before
![Diagram before](A4-1_before_diagram.png)

## After
![Diagram after](A4-2_after_diagram.png)

## Perubahan
| Sebelum | Sesudah |
|---|---|
| Tarif 20000 di 4 file | Satu konstanta di `DendaCalculator` |
| Teks "Rp 20.000" diketik di 4 tempat | `DendaCalculator.formatTarif()` |
| Rumus denda di 3 file | `DendaCalculator.hitungDenda()` |
| `BukuPanel.validateForm()` 33 baris | 9 baris, memakai `Validator.validateBuku()` |
| `RevenuePanel.kembalikanBuku()` 118 baris | Dipecah menjadi method kecil |

Class baru: `util.DendaCalculator`.

Method baru:
- `DendaCalculator`: `isTerlambat`, `hitungHariTerlambat`, `hitungDenda`, `formatTarif`
- `Validator`: `isInteger`, `validateHariTerlambat`
- `RevenuePanel`: `prosesPengembalianTerlambat`, `prosesPengembalianHariIni`, `konfirmasi`, `tambahHari`, `simpanPengembalian`
- `Order`: `getTanggalCek`

Diubah: `Validator.validateBuku()` sekarang memakai aturan form yang sebenarnya; versi lama tidak pernah dipanggil.
Dihapus: `OrderController.hitungDenda()`, karena tidak pernah dipanggil.

## Regresi
17 lulus, 0 gagal, termasuk 1.728 kombinasi form buku yang dibandingkan dengan aturan lama.
Uji lewat tampilan aplikasi: dilengkapi dengan screenshot A4-2.

Bug lama yang dipertahankan: pinjaman yang jatuh tempo hari ini sudah berstatus terlambat, 0 hari, tanpa denda.
