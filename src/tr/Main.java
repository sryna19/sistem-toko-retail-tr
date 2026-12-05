package tr;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;
import tr.exception.PembayaranTidakValidException;
import tr.exception.ProdukTidakDitemukanException;
import tr.exception.StokTidakCukupException;
import tr.exception.TransaksiTidakDitemukanException;
import tr.model.ItemTransaksi;
import tr.model.Kasir;
import tr.model.KategoriProduk;
import tr.model.Produk;
import tr.model.Transaksi;
import tr.service.LayananLaporan;
import tr.service.LayananTransaksi;
import tr.service.ManajemenProduk;
import tr.util.FormatRupiah;
import tr.util.InputHelper;

public class Main {
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final InputHelper input;
    private final ManajemenProduk manajemenProduk;
    private final LayananTransaksi layananTransaksi;
    private final LayananLaporan layananLaporan;
    private final Kasir kasirAktif;

    public Main(InputHelper input, Kasir kasirAktif) {
        this.input = input;
        this.kasirAktif = kasirAktif;
        this.manajemenProduk = new ManajemenProduk();
        this.layananTransaksi = new LayananTransaksi(manajemenProduk);
        this.layananLaporan = new LayananLaporan(manajemenProduk, layananTransaksi);
    }

    public static void main(String[] args) {
        InputHelper input = new InputHelper(new Scanner(System.in));
        try {
            System.out.println("==========================================================");
            System.out.println("        SISTEM MANAJEMEN TOKO RETAIL (TR) BANDUNG");
            System.out.println("==========================================================");
            String namaKasir = input.bacaTeksWajib("Masukkan nama kasir: ");
            Kasir kasir = new Kasir("KSR-01", namaKasir);
            Main aplikasi = new Main(input, kasir);
            aplikasi.jalankan();
        } finally {
            input.tutup();
        }
    }

    public void jalankan() {
        boolean berjalan = true;
        while (berjalan) {
            System.out.println();
            System.out.println("=== MENU UTAMA (Kasir: " + kasirAktif.getNama() + ") ===");
            System.out.println("1. Manajemen Produk");
            System.out.println("2. Pemrosesan Transaksi");
            System.out.println("3. Laporan & Analitik");
            System.out.println("0. Keluar");

            int pilihan = input.bacaInteger("Pilih menu (0-3): ", 0, 3);
            switch (pilihan) {
                case 1:
                    menuManajemenProduk();
                    break;
                case 2:
                    menuTransaksi();
                    break;
                case 3:
                    menuLaporan();
                    break;
                case 0:
                    System.out.println("Terima kasih. Sesi kasir " + kasirAktif.getNama() + " ditutup.");
                    berjalan = false;
                    break;
                default:
                    System.out.println("Pilihan tidak dikenali.");
                    break;
            }
        }
    }

    private void menuManajemenProduk() {
        boolean kembali = false;
        while (!kembali) {
            System.out.println();
            System.out.println("--- MANAJEMEN PRODUK ---");
            System.out.println("1. Tampilkan Semua Produk");
            System.out.println("2. Cari Produk (Nama / Kategori)");
            System.out.println("3. Tambah Produk Baru");
            System.out.println("4. Perbarui / Tambah Stok Produk");
            System.out.println("0. Kembali ke Menu Utama");

            int pilihan = input.bacaInteger("Pilih submenu (0-4): ", 0, 4);
            switch (pilihan) {
                case 1:
                    tampilkanTabelProduk("DAFTAR SEMUA PRODUK TR", manajemenProduk.getSemuaProduk());
                    break;
                case 2:
                    cariProduk();
                    break;
                case 3:
                    tambahProdukBaru();
                    break;
                case 4:
                    perbaruiStokProduk();
                    break;
                case 0:
                    kembali = true;
                    break;
                default:
                    System.out.println("Pilihan tidak dikenali.");
                    break;
            }
        }
    }

    private void cariProduk() {
        System.out.println();
        System.out.println("Cari berdasarkan:");
        System.out.println("1. Nama Produk");
        System.out.println("2. Kategori Produk");
        int metode = input.bacaInteger("Pilih metode pencarian (1-2): ", 1, 2);

        ArrayList<Produk> hasil;
        if (metode == 1) {
            String kataKunci = input.bacaTeksWajib("Masukkan kata kunci nama produk: ");
            hasil = manajemenProduk.cariBerdasarkanNama(kataKunci);
            tampilkanTabelProduk("HASIL PENCARIAN NAMA: " + kataKunci, hasil);
        } else {
            String kataKunci = input.bacaTeksWajib(
                    "Masukkan kategori (Makanan / Minuman / Alat Kebersihan / Elektronik): ");
            hasil = manajemenProduk.cariBerdasarkanKategori(kataKunci);
            tampilkanTabelProduk("HASIL PENCARIAN KATEGORI: " + kataKunci, hasil);
        }
    }

    private void tambahProdukBaru() {
        System.out.println();
        String nama = input.bacaTeksWajib("Masukkan nama produk baru: ");
        KategoriProduk kategori = pilihKategori();
        double harga = input.bacaDoubleMinimal("Masukkan harga satuan (Rp): ", 0);
        int stok = input.bacaInteger("Masukkan stok awal: ", 0, 100000);

        try {
            Produk produkBaru = manajemenProduk.tambahProduk(nama, kategori, harga, stok);
            System.out.println("Produk berhasil ditambahkan: " + produkBaru);
        } catch (IllegalArgumentException e) {
            System.out.println("Gagal menambah produk: " + e.getMessage());
        }
    }

    private void perbaruiStokProduk() {
        tampilkanTabelProduk("DAFTAR PRODUK SAAT INI", manajemenProduk.getSemuaProduk());
        String idProduk = input.bacaTeksWajib("Masukkan ID produk (misal PRD-001): ");

        try {
            Produk produk = manajemenProduk.cariBerdasarkanId(idProduk);
            System.out.println("Produk dipilih: " + produk);
            System.out.println("1. Tambah stok (restock)");
            System.out.println("2. Atur stok baru secara langsung");
            int mode = input.bacaInteger("Pilih aksi stok (1-2): ", 1, 2);

            if (mode == 1) {
                int tambahan = input.bacaInteger("Masukkan jumlah tambahan stok: ", 1, 100000);
                manajemenProduk.tambahStokProduk(produk.getId(), tambahan);
            } else {
                int stokBaru = input.bacaInteger("Masukkan jumlah stok baru: ", 0, 100000);
                manajemenProduk.perbaruiStok(produk.getId(), stokBaru);
            }
            System.out.println("Stok berhasil diperbarui. Data terbaru: " + produk);
        } catch (ProdukTidakDitemukanException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void menuTransaksi() {
        boolean kembali = false;
        while (!kembali) {
            System.out.println();
            System.out.println("--- PEMROSESAN TRANSAKSI ---");
            System.out.println("1. Buat Transaksi Penjualan Baru");
            System.out.println("2. Lihat Riwayat Transaksi");
            System.out.println("3. Cetak Ulang Struk Transaksi");
            System.out.println("4. Batalkan Transaksi");
            System.out.println("0. Kembali ke Menu Utama");

            int pilihan = input.bacaInteger("Pilih submenu (0-4): ", 0, 4);
            switch (pilihan) {
                case 1:
                    prosesTransaksiBaru();
                    break;
                case 2:
                    tampilkanRiwayatTransaksi();
                    break;
                case 3:
                    cetakUlangStruk();
                    break;
                case 4:
                    batalkanTransaksi();
                    break;
                case 0:
                    kembali = true;
                    break;
                default:
                    System.out.println("Pilihan tidak dikenali.");
                    break;
            }
        }
    }

    private void prosesTransaksiBaru() {
        Transaksi transaksi = layananTransaksi.buatTransaksiBaru(kasirAktif);
        System.out.println();
        System.out.println("Memulai transaksi baru: " + transaksi.getNomorTransaksi());
        System.out.println("Info diskon: 5% untuk belanja >= Rp 100.000, 10% untuk >= Rp 200.000.");

        boolean sedangBelanja = true;
        while (sedangBelanja) {
            tampilkanKeranjang(transaksi);
            System.out.println("1. Tambah item ke keranjang");
            System.out.println("2. Hapus item dari keranjang");
            System.out.println("3. Lihat daftar produk");
            System.out.println("4. Lanjut ke pembayaran");
            System.out.println("0. Batalkan keranjang");

            int aksi = input.bacaInteger("Pilih aksi keranjang (0-4): ", 0, 4);
            switch (aksi) {
                case 1:
                    tambahItemKeranjang(transaksi);
                    break;
                case 2:
                    hapusItemKeranjang(transaksi);
                    break;
                case 3:
                    tampilkanTabelProduk("KATALOG PRODUK TR", manajemenProduk.getSemuaProduk());
                    break;
                case 4:
                    if (transaksi.getDaftarItem().isEmpty()) {
                        System.out.println("Keranjang masih kosong. Tambahkan minimal 1 produk.");
                    } else if (prosesPembayaran(transaksi)) {
                        sedangBelanja = false;
                    }
                    break;
                case 0:
                    System.out.println("Transaksi " + transaksi.getNomorTransaksi() + " dibatalkan sebelum bayar.");
                    sedangBelanja = false;
                    break;
                default:
                    System.out.println("Pilihan tidak dikenali.");
                    break;
            }
        }
    }

    private void tambahItemKeranjang(Transaksi transaksi) {
        String idProduk = input.bacaTeksWajib("Masukkan kode produk (misal PRD-001): ");
        int jumlah = input.bacaInteger("Masukkan jumlah beli: ", 1, 10000);
        try {
            layananTransaksi.tambahItemKeKeranjang(transaksi, idProduk, jumlah);
            System.out.println("Item berhasil ditambahkan ke keranjang.");
        } catch (ProdukTidakDitemukanException | StokTidakCukupException | IllegalArgumentException e) {
            System.out.println("Gagal menambah item: " + e.getMessage());
        }
    }

    private void hapusItemKeranjang(Transaksi transaksi) {
        if (transaksi.getDaftarItem().isEmpty()) {
            System.out.println("Keranjang belanja masih kosong.");
            return;
        }
        String idProduk = input.bacaTeksWajib("Masukkan kode produk yang ingin dihapus dari keranjang: ");
        boolean terhapus = transaksi.hapusItem(idProduk);
        if (terhapus) {
            System.out.println("Item " + idProduk.toUpperCase() + " dihapus dari keranjang.");
        } else {
            System.out.println("Produk " + idProduk.toUpperCase() + " tidak ada di keranjang.");
        }
    }

    private boolean prosesPembayaran(Transaksi transaksi) {
        transaksi.hitungTotal();
        System.out.println();
        System.out.println("Ringkasan Pembayaran:");
        System.out.println("Subtotal    : " + FormatRupiah.format(transaksi.getSubtotal()));
        System.out.println("Diskon      : " + FormatRupiah.format(transaksi.getNilaiDiskon())
                + " (" + Math.round(transaksi.getPersentaseDiskon() * 100) + "%)");
        System.out.println("Total Bayar : " + FormatRupiah.format(transaksi.getTotalBayar()));
        System.out.println("Pilih metode pembayaran:");
        System.out.println("1. Tunai");
        System.out.println("2. Transfer Bank");
        System.out.println("0. Kembali ke keranjang");

        int metode = input.bacaInteger("Metode pembayaran (0-2): ", 0, 2);
        if (metode == 0) {
            return false;
        }

        try {
            if (metode == 1) {
                double uangDiterima = input.bacaDoubleMinimal("Masukkan jumlah uang tunai (Rp): ", 0);
                layananTransaksi.selesaikanTransaksiTunai(transaksi, uangDiterima);
            } else {
                String nomorReferensi = input.bacaTeksWajib("Masukkan nomor referensi transfer bank: ");
                layananTransaksi.selesaikanTransaksiTransfer(transaksi, nomorReferensi);
            }
            System.out.println();
            System.out.println("Transaksi berhasil diproses dan stok diperbarui.");
            System.out.println(transaksi.formatStruk());
            return true;
        } catch (PembayaranTidakValidException | StokTidakCukupException e) {
            System.out.println("Pembayaran gagal: " + e.getMessage());
            return false;
        }
    }

    private void tampilkanRiwayatTransaksi() {
        ArrayList<Transaksi> daftar = layananTransaksi.getSemuaTransaksi();
        System.out.println();
        System.out.println("=== RIWAYAT TRANSAKSI ===");
        if (daftar.isEmpty()) {
            System.out.println("Belum ada transaksi yang tercatat.");
            return;
        }
        for (int i = 0; i < daftar.size(); i++) {
            System.out.println(daftar.get(i).toString());
        }
    }

    private void cetakUlangStruk() {
        String nomor = input.bacaTeksWajib("Masukkan nomor transaksi (misal TRX-20261205-001): ");
        try {
            Transaksi transaksi = layananTransaksi.cariTransaksi(nomor);
            System.out.println();
            System.out.println(transaksi.formatStruk());
        } catch (TransaksiTidakDitemukanException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void batalkanTransaksi() {
        tampilkanRiwayatTransaksi();
        String nomor = input.bacaTeksWajib("Masukkan nomor transaksi yang akan dibatalkan: ");
        if (!input.bacaKonfirmasi("Yakin membatalkan transaksi " + nomor + " dan mengembalikan stok?")) {
            System.out.println("Pembatalan transaksi diurungkan.");
            return;
        }
        try {
            Transaksi dibatalkan = layananTransaksi.batalkanTransaksi(nomor);
            System.out.println("Transaksi " + dibatalkan.getNomorTransaksi()
                    + " berhasil dibatalkan dan stok barang telah dikembalikan.");
        } catch (TransaksiTidakDitemukanException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void menuLaporan() {
        boolean kembali = false;
        while (!kembali) {
            System.out.println();
            System.out.println("--- LAPORAN & ANALITIK ---");
            System.out.println("1. Ringkasan Penjualan Harian");
            System.out.println("2. Daftar Produk Stok Menipis (< 10 unit)");
            System.out.println("3. 3 Produk Terlaris");
            System.out.println("0. Kembali ke Menu Utama");

            int pilihan = input.bacaInteger("Pilih submenu (0-3): ", 0, 3);
            switch (pilihan) {
                case 1:
                    tampilkanRingkasanHarian();
                    break;
                case 2:
                    tampilkanStokMenipis();
                    break;
                case 3:
                    tampilkanProdukTerlaris();
                    break;
                case 0:
                    kembali = true;
                    break;
                default:
                    System.out.println("Pilihan tidak dikenali.");
                    break;
            }
        }
    }

    private void tampilkanRingkasanHarian() {
        LocalDate hariIni = LocalDate.now();
        LayananLaporan.RingkasanHarian ringkasan = layananLaporan.hitungRingkasanHarian(hariIni);
        System.out.println();
        System.out.println("==========================================================");
        System.out.println("        RINGKASAN PENJUALAN HARIAN (" + hariIni.format(FORMAT_TANGGAL) + ")");
        System.out.println("==========================================================");
        System.out.printf("%-30s : %d transaksi%n", "Jumlah Transaksi Selesai", ringkasan.getJumlahTransaksiAktif());
        System.out.printf("%-30s : %d transaksi%n", "Jumlah Transaksi Dibatalkan",
                ringkasan.getJumlahTransaksiDibatalkan());
        System.out.printf("%-30s : %d unit%n", "Total Unit Terjual", ringkasan.getTotalUnitTerjual());
        System.out.printf("%-30s : %s%n", "Total Diskon Diberikan",
                FormatRupiah.format(ringkasan.getTotalDiskonDiberikan()));
        System.out.printf("%-30s : %s%n", "Pendapatan Tunai", FormatRupiah.format(ringkasan.getPendapatanTunai()));
        System.out.printf("%-30s : %s%n", "Pendapatan Transfer",
                FormatRupiah.format(ringkasan.getPendapatanTransfer()));
        System.out.println("----------------------------------------------------------");
        System.out.printf("%-30s : %s%n", "TOTAL PENDAPATAN HARIAN",
                FormatRupiah.format(ringkasan.getTotalPendapatan()));
        System.out.println("==========================================================");
    }

    private void tampilkanStokMenipis() {
        ArrayList<Produk> menipis = layananLaporan.ambilProdukStokMenipis();
        tampilkanTabelProduk("PRODUK DENGAN STOK MENIPIS (< 10 UNIT)", menipis);
        if (!menipis.isEmpty()) {
            System.out.println("Total " + menipis.size() + " produk perlu segera di-restock.");
        }
    }

    private void tampilkanProdukTerlaris() {
        ArrayList<LayananLaporan.ProdukTerlaris> terlaris = layananLaporan.ambilProdukTerlaris(3);
        System.out.println();
        System.out.println("==========================================================");
        System.out.println("                 3 PRODUK TERLARIS TR");
        System.out.println("==========================================================");
        if (terlaris.isEmpty()) {
            System.out.println("Belum ada data penjualan untuk menghitung produk terlaris.");
            return;
        }
        for (int i = 0; i < terlaris.size(); i++) {
            LayananLaporan.ProdukTerlaris data = terlaris.get(i);
            System.out.printf("%d. %-8s | %-28s | %3d unit | %s%n",
                    i + 1,
                    data.getProduk().getId(),
                    data.getProduk().getNama(),
                    data.getTotalUnitTerjual(),
                    FormatRupiah.format(data.getTotalPendapatan()));
        }
        System.out.println("==========================================================");
    }

    private KategoriProduk pilihKategori() {
        System.out.println("Pilih kategori produk:");
        KategoriProduk[] daftar = KategoriProduk.values();
        for (int i = 0; i < daftar.length; i++) {
            System.out.println((i + 1) + ". " + daftar[i].getLabel());
        }
        int nomor = input.bacaInteger("Nomor kategori (1-" + daftar.length + "): ", 1, daftar.length);
        return KategoriProduk.fromNomor(nomor);
    }

    private void tampilkanKeranjang(Transaksi transaksi) {
        System.out.println();
        System.out.println("--- KERANJANG BELANJA (" + transaksi.getNomorTransaksi() + ") ---");
        ArrayList<ItemTransaksi> daftarItem = transaksi.getDaftarItem();
        if (daftarItem.isEmpty()) {
            System.out.println("(Keranjang masih kosong)");
            return;
        }
        for (int i = 0; i < daftarItem.size(); i++) {
            ItemTransaksi item = daftarItem.get(i);
            System.out.printf("%d. [%s] %s%n", i + 1, item.getProduk().getId(), item.toString());
        }
        System.out.println("Subtotal : " + FormatRupiah.format(transaksi.getSubtotal())
                + " | Estimasi Diskon: " + FormatRupiah.format(transaksi.getNilaiDiskon())
                + " | Total: " + FormatRupiah.format(transaksi.getTotalBayar()));
    }

    private void tampilkanTabelProduk(String judul, ArrayList<Produk> daftar) {
        System.out.println();
        System.out.println("=== " + judul + " ===");
        if (daftar.isEmpty()) {
            System.out.println("Tidak ada produk yang ditemukan.");
            return;
        }
        System.out.println("--------------------------------------------------------------------------------------");
        System.out.printf("%-8s | %-30s | %-16s | %12s | %s%n",
                "ID", "Nama Produk", "Kategori", "Harga", "Stok");
        System.out.println("--------------------------------------------------------------------------------------");
        for (int i = 0; i < daftar.size(); i++) {
            System.out.println(daftar.get(i).toString());
        }
        System.out.println("--------------------------------------------------------------------------------------");
    }
}
