# Sistem Manajemen Toko Retail (TR) Bandung

Aplikasi konsol berbasis Java untuk operasional kasir, manajemen produk, pemantauan stok, pemrosesan transaksi, dan pelaporan harian Toko Retail (TR) di Kota Bandung. Seluruh kode ditulis dari awal menggunakan pustaka standar Java (JDK 8 ke atas) tanpa dependensi eksternal.

## 1. Struktur Proyek

```text
sistem-toko-retail-tr/
├── README.md
└── src/
    └── tr/
        ├── Main.java
        ├── TestRunner.java
        ├── exception/
        │   ├── PembayaranTidakValidException.java
        │   ├── ProdukTidakDitemukanException.java
        │   ├── StokTidakCukupException.java
        │   └── TransaksiTidakDitemukanException.java
        ├── model/
        │   ├── ItemTransaksi.java
        │   ├── Kasir.java
        │   ├── KategoriProduk.java
        │   ├── MetodePembayaran.java
        │   ├── Produk.java
        │   └── Transaksi.java
        ├── service/
        │   ├── LayananLaporan.java
        │   ├── LayananTransaksi.java
        │   └── ManajemenProduk.java
        └── util/
            ├── FormatRupiah.java
            └── InputHelper.java
```

## 2. Fitur Aplikasi

1. **Manajemen Produk**
   - Menyimpan data produk (`id`, `nama`, `kategori`, `harga`, `stok`) dalam `ArrayList<Produk>`.
   - Menampilkan seluruh produk yang tersedia dalam format tabel konsol.
   - Mencari produk berdasarkan nama atau kategori (tidak peka huruf besar/kecil).
   - Menambah produk baru dan memperbarui/menambah stok manual, serta pengurangan stok otomatis setiap kali transaksi penjualan selesai.
2. **Pemrosesan Transaksi**
   - Membuat transaksi penjualan baru dengan banyak item (penambahan produk yang sama di keranjang digabung otomatis dan divalidasi terhadap stok tersedia).
   - Menghitung subtotal dan menerapkan diskon berjenjang otomatis:
     - Diskon **5%** untuk subtotal `>= Rp 100.000`
     - Diskon **10%** untuk subtotal `>= Rp 200.000`
   - Mendukung pembayaran **Tunai** (validasi nominal bayar dan hitung kembalian) serta **Transfer Bank** (wajib nomor referensi).
   - Mencetak struk/nota transaksi ke layar konsol (termasuk fitur cetak ulang struk).
   - Membatalkan transaksi yang sudah selesai sekaligus mengembalikan stok barang secara otomatis.
3. **Laporan & Analitik**
   - Menampilkan ringkasan penjualan harian (jumlah transaksi selesai dan dibatalkan, total unit terjual, total diskon, pendapatan tunai, pendapatan transfer, dan total pendapatan).
   - Menampilkan daftar produk dengan stok menipis (`stok < 10` unit), diurutkan dari stok terendah.
   - Menampilkan 3 produk terlaris berdasarkan total unit terjual dari transaksi yang aktif (tidak termasuk transaksi yang dibatalkan).

## 3. Desain Berorientasi Objek (Kelas, Field, dan Tipe Data)

Seluruh atribut model dienkapsulasi dengan modifier `private` dan diakses melalui getter/setter tervalidasi.

### Paket `tr.model`

| Kelas / Enum | Field | Tipe Data | Keterangan |
|---|---|---|---|
| `KategoriProduk` (enum) | `label` | `String` | Label kategori: `Makanan`, `Minuman`, `Alat Kebersihan`, `Elektronik` |
| `MetodePembayaran` (enum) | `label` | `String` | Label metode: `Tunai`, `Transfer Bank` |
| `Kasir` | `idKasir` | `String` | Kode unik kasir yang bertugas |
| | `nama` | `String` | Nama lengkap kasir |
| `Produk` | `id` | `String` | Kode produk (format `PRD-001`) |
| | `nama` | `String` | Nama produk |
| | `kategori` | `KategoriProduk` | Kategori produk |
| | `harga` | `double` | Harga satuan dalam Rupiah |
| | `stok` | `int` | Jumlah stok tersedia |
| `ItemTransaksi` | `produk` | `Produk` | Referensi objek produk yang dibeli |
| | `jumlah` | `int` | Kuantitas unit yang dibeli |
| | `hargaSatuan` | `double` | Snapshot harga saat transaksi dibuat |
| `Transaksi` | `nomorTransaksi` | `String` | Nomor nota unik (`TRX-YYYYMMDD-001`) |
| | `waktuTransaksi` | `LocalDateTime` | Tanggal dan jam pembuatan transaksi |
| | `kasir` | `Kasir` | Kasir yang memproses transaksi |
| | `daftarItem` | `ArrayList<ItemTransaksi>` | Daftar item dalam keranjang transaksi |
| | `subtotal` | `double` | Total harga sebelum diskon |
| | `persentaseDiskon` | `double` | Persentase diskon (`0.0`, `0.05`, atau `0.10`) |
| | `nilaiDiskon` | `double` | Nominal potongan harga |
| | `totalBayar` | `double` | Total akhir setelah diskon |
| | `metodePembayaran` | `MetodePembayaran` | Metode bayar (`TUNAI` atau `TRANSFER`) |
| | `uangDiterima` | `double` | Jumlah uang yang diterima dari pembeli |
| | `kembalian` | `double` | Nominal kembalian (khusus tunai) |
| | `nomorReferensi` | `String` | Nomor bukti transfer (khusus transfer) |
| | `dibatalkan` | `boolean` | Status apakah transaksi dibatalkan |

### Paket `tr.service`

| Kelas | Field | Tipe Data | Tanggung Jawab |
|---|---|---|---|
| `ManajemenProduk` | `daftarProduk` | `ArrayList<Produk>` | Penyimpanan katalog, seeding 12 produk awal, pencarian, tambah produk, dan pembaruan stok |
| | `nomorProdukBerikutnya` | `int` | Penghitung ID produk otomatis |
| `LayananTransaksi` | `manajemenProduk` | `ManajemenProduk` | Akses katalog untuk validasi produk dan stok |
| | `daftarTransaksi` | `ArrayList<Transaksi>` | Riwayat seluruh transaksi |
| | `nomorUrut` | `int` | Penghitung nomor nota harian |
| `LayananLaporan` | `manajemenProduk` | `ManajemenProduk` | Sumber data stok produk |
| | `layananTransaksi` | `LayananTransaksi` | Sumber data transaksi harian dan agregasi terlaris |

### Paket `tr.exception` & `tr.util`

- `ProdukTidakDitemukanException`: dilempar saat kode produk tidak ada di katalog.
- `StokTidakCukupException`: dilempar saat jumlah beli melebihi stok tersedia.
- `PembayaranTidakValidException`: dilempar saat keranjang kosong, uang tunai kurang, atau nomor referensi transfer kosong.
- `TransaksiTidakDitemukanException`: dilempar saat cetak ulang struk atau pembatalan memakai nomor transaksi yang tidak terdaftar.
- `InputHelper`: pembungkus `Scanner` yang menangkap `InputMismatchException` dan meminta input ulang.
- `FormatRupiah`: pemformat nilai `double` ke format Rupiah Indonesia (`Rp 15.000`).

## 4. Pemetaan Topik Mata Kuliah Java

- **Lingkungan Java & I/O**: `Scanner` (`InputHelper.java`), `System.out.println` / `System.out.printf` (`Main.java`), tipe dasar `int`, `double`, `boolean`, `String`.
- **Kelas dan Objek**: Pemisahan tanggung jawab menjadi `model`, `service`, `exception`, dan `util`, lengkap dengan konstruktor, enkapsulasi, serta override `toString()`.
- **Pernyataan Kendali**: Loop `while` pada menu utama dan setiap submenu, `switch` untuk navigasi pilihan menu, `if-else` untuk aturan diskon dan validasi, serta loop `for` untuk pencarian, pengurangan stok, dan agregasi laporan.
- **Array dan Koleksi**: `ArrayList<Produk>`, `ArrayList<Transaksi>`, `ArrayList<ItemTransaksi>` dengan operasi `.add()`, `.remove()`, `.get()`, serta `HashMap` dan `Collections.sort` pada analitik produk terlaris.
- **Penanganan Eksepsi**: Blok `try-catch` untuk `InputMismatchException`, empat kelas custom checked exception (`tr.exception.*`), serta blok `finally` di `Main.main()` untuk menutup `Scanner`.

## 5. Cara Kompilasi dan Menjalankan Program

Pastikan JDK (versi 8 atau lebih baru) sudah terpasang dan tersedia di `PATH` (`javac -version` dan `java -version`).

### Windows (PowerShell)

```powershell
cd sistem-toko-retail-tr
New-Item -ItemType Directory -Force -Path out | Out-Null
javac -encoding UTF-8 -d out (Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp out tr.Main
```

### macOS / Linux (Bash)

```bash
cd sistem-toko-retail-tr
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out tr.Main
```

### Menjalankan Pengujian Otomatis (`TestRunner`)

```powershell
java -cp out tr.TestRunner
```

## 6. Skenario Pengujian (Test Case)

Kelas `tr.TestRunner` menguji 28 asersi yang mencakup seluruh fitur utama:

| ID Uji | Skenario | Input Contoh | Output yang Diharapkan |
|---|---|---|---|
| TC-01..05 | Katalog & pencarian | Nama `"indomie"`, kategori `"elektronik"`, tambah `"Kopi Kapal Api 165g"` | 12 produk awal dimuat, filter nama/kategori tepat, produk baru mendapat ID `PRD-013` |
| TC-06..09 | Transaksi tunai tanpa diskon | `PRD-001` x4, `PRD-005` x2, tunai `Rp 30.000` | Subtotal `Rp 23.000`, diskon `Rp 0`, kembalian `Rp 7.000`, stok `PRD-001` turun dari 45 ke 41 |
| TC-10..12 | Transaksi transfer + diskon 5% | `PRD-002` x2 (`Rp 148.000`), ref `BCA-20261205-8891` | Diskon `Rp 7.400`, total bayar `Rp 140.600`, referensi tercatat |
| TC-13..15 | Gabung item duplikat + diskon 10% | `PRD-010` x2 lalu `PRD-010` x3, tunai `Rp 250.000` | Digabung menjadi 1 baris (5 unit), diskon `Rp 24.000`, total bayar `Rp 216.000` |
| TC-16..19 | Penanganan exception | ID `PRD-999`, beli 99 unit `PRD-009`, tunai kurang, batal `TRX-TIDAK-ADA` | Masing-masing melempar `ProdukTidakDitemukanException`, `StokTidakCukupException`, `PembayaranTidakValidException`, `TransaksiTidakDitemukanException` |
| TC-20..21 | Pembatalan transaksi | Batalkan transaksi `PRD-007` x5 | Status transaksi menjadi `DIBATALKAN` dan stok `PRD-007` kembali ke nilai awal |
| TC-22..28 | Laporan harian, stok menipis, top 3 | 2 transaksi aktif (total 25 unit) | Ringkasan harian mencatat 2 transaksi aktif, 4 produk stok `< 10` terdeteksi, top 3 berurutan `PRD-001` (11), `PRD-005` (10), `PRD-008` (3) |

### Catatan Bukti Screenshot untuk Laporan Tim

Setelah mengompilasi dan menjalankan `java -cp out tr.Main` serta `java -cp out tr.TestRunner` di komputer lokal yang terpasang JDK, ambil tangkapan layar untuk:
1. Tampilan menu utama dan daftar produk.
2. Proses transaksi multi-item beserta struk tercetak di konsol.
3. Penanganan input salah (huruf pada menu angka / kode produk tidak ditemukan).
4. Tampilan laporan penjualan harian, stok menipis, dan 3 produk terlaris.
5. Hasil eksekusi `tr.TestRunner`.
