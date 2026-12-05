package tr;

import java.time.LocalDate;
import java.util.ArrayList;
import tr.exception.PembayaranTidakValidException;
import tr.exception.ProdukTidakDitemukanException;
import tr.exception.StokTidakCukupException;
import tr.exception.TransaksiTidakDitemukanException;
import tr.model.Kasir;
import tr.model.KategoriProduk;
import tr.model.Produk;
import tr.model.Transaksi;
import tr.service.LayananLaporan;
import tr.service.LayananTransaksi;
import tr.service.ManajemenProduk;

public class TestRunner {
    private static int lulus = 0;
    private static int gagal = 0;

    public static void main(String[] args) {
        ujiKatalogDanPencarian();
        ujiTransaksiTunaiTanpaDiskon();
        ujiTransaksiTransferDenganDiskon();
        ujiDuplikasiItemDanDiskonSepuluhPersen();
        ujiPenangananException();
        ujiPembatalanDanPengembalianStok();
        ujiLaporanHarianStokMenipisDanTerlaris();

        System.out.println();
        System.out.println("Ringkasan pengujian: " + lulus + " lulus, " + gagal + " gagal.");
        if (gagal > 0) {
            System.exit(1);
        }
    }

    private static void ujiKatalogDanPencarian() {
        ManajemenProduk manajemen = new ManajemenProduk();
        periksa("TC-01: Data awal berisi 12 produk", manajemen.getSemuaProduk().size() == 12);
        periksa("TC-02: Pencarian nama 'Indomie' menemukan 1 produk",
                manajemen.cariBerdasarkanNama("indomie").size() == 1);
        periksa("TC-03: Pencarian kategori 'Elektronik' menemukan 3 produk",
                manajemen.cariBerdasarkanKategori("elektronik").size() == 3);
        periksa("TC-04: Pencarian nama tidak ada mengembalikan daftar kosong",
                manajemen.cariBerdasarkanNama("produk-khayalan").isEmpty());

        Produk baru = manajemen.tambahProduk("Kopi Kapal Api 165g", KategoriProduk.MINUMAN, 14500, 15);
        periksa("TC-05: ID produk baru terurut PRD-013", "PRD-013".equals(baru.getId()));
    }

    private static void ujiTransaksiTunaiTanpaDiskon() {
        ManajemenProduk manajemen = new ManajemenProduk();
        LayananTransaksi layanan = new LayananTransaksi(manajemen);
        Kasir kasir = new Kasir("KSR-01", "Rani");

        try {
            Transaksi trx = layanan.buatTransaksiBaru(kasir);
            layanan.tambahItemKeKeranjang(trx, "PRD-001", 4);
            layanan.tambahItemKeKeranjang(trx, "PRD-005", 2);
            layanan.selesaikanTransaksiTunai(trx, 30000);

            periksa("TC-06: Subtotal tunai tepat Rp 23.000", Math.abs(trx.getSubtotal() - 23000.0) < 0.01);
            periksa("TC-07: Diskon 0% untuk belanja di bawah Rp 100.000",
                    Math.abs(trx.getNilaiDiskon()) < 0.01);
            periksa("TC-08: Kembalian tepat Rp 7.000", Math.abs(trx.getKembalian() - 7000.0) < 0.01);
            periksa("TC-09: Stok PRD-001 berkurang dari 45 menjadi 41",
                    manajemen.cariBerdasarkanId("PRD-001").getStok() == 41);
        } catch (Exception e) {
            catatGagal("TC-06..09 tidak seharusnya melempar exception: " + e.getMessage());
        }
    }

    private static void ujiTransaksiTransferDenganDiskon() {
        ManajemenProduk manajemen = new ManajemenProduk();
        LayananTransaksi layanan = new LayananTransaksi(manajemen);
        Kasir kasir = new Kasir("KSR-01", "Rani");

        try {
            Transaksi trx = layanan.buatTransaksiBaru(kasir);
            layanan.tambahItemKeKeranjang(trx, "PRD-002", 2);
            layanan.selesaikanTransaksiTransfer(trx, "BCA-20261205-8891");

            periksa("TC-10: Subtotal Rp 148.000 mendapat diskon 5%",
                    Math.abs(trx.getNilaiDiskon() - 7400.0) < 0.01);
            periksa("TC-11: Total bayar setelah diskon 5% adalah Rp 140.600",
                    Math.abs(trx.getTotalBayar() - 140600.0) < 0.01);
            periksa("TC-12: Nomor referensi transfer tersimpan",
                    "BCA-20261205-8891".equals(trx.getNomorReferensi()));
        } catch (Exception e) {
            catatGagal("TC-10..12 gagal: " + e.getMessage());
        }
    }

    private static void ujiDuplikasiItemDanDiskonSepuluhPersen() {
        ManajemenProduk manajemen = new ManajemenProduk();
        LayananTransaksi layanan = new LayananTransaksi(manajemen);
        Kasir kasir = new Kasir("KSR-01", "Rani");

        try {
            Transaksi trx = layanan.buatTransaksiBaru(kasir);
            layanan.tambahItemKeKeranjang(trx, "PRD-010", 2);
            layanan.tambahItemKeKeranjang(trx, "PRD-010", 3);
            layanan.selesaikanTransaksiTunai(trx, 250000);

            periksa("TC-13: Penambahan item sama digabung jadi 1 baris dengan jumlah 5",
                    trx.getDaftarItem().size() == 1 && trx.getDaftarItem().get(0).getJumlah() == 5);
            periksa("TC-14: Subtotal Rp 240.000 mendapat diskon 10% (Rp 24.000)",
                    Math.abs(trx.getNilaiDiskon() - 24000.0) < 0.01);
            periksa("TC-15: Total bayar setelah diskon 10% adalah Rp 216.000",
                    Math.abs(trx.getTotalBayar() - 216000.0) < 0.01);
        } catch (Exception e) {
            catatGagal("TC-13..15 gagal: " + e.getMessage());
        }
    }

    private static void ujiPenangananException() {
        ManajemenProduk manajemen = new ManajemenProduk();
        LayananTransaksi layanan = new LayananTransaksi(manajemen);
        Kasir kasir = new Kasir("KSR-01", "Rani");

        boolean produkTidakAdaTertangkap = false;
        try {
            manajemen.cariBerdasarkanId("PRD-999");
        } catch (ProdukTidakDitemukanException e) {
            produkTidakAdaTertangkap = true;
        }
        periksa("TC-16: ProdukTidakDitemukanException dilempar untuk ID tidak dikenal", produkTidakAdaTertangkap);

        boolean stokKurangTertangkap = false;
        try {
            Transaksi trx = layanan.buatTransaksiBaru(kasir);
            layanan.tambahItemKeKeranjang(trx, "PRD-009", 99);
        } catch (StokTidakCukupException e) {
            stokKurangTertangkap = true;
        } catch (Exception e) {
            catatGagal("Exception tidak sesuai pada TC-17: " + e.getMessage());
        }
        periksa("TC-17: StokTidakCukupException dilempar saat jumlah melebihi stok", stokKurangTertangkap);

        boolean bayarKurangTertangkap = false;
        try {
            Transaksi trx = layanan.buatTransaksiBaru(kasir);
            layanan.tambahItemKeKeranjang(trx, "PRD-002", 1);
            layanan.selesaikanTransaksiTunai(trx, 10000);
        } catch (PembayaranTidakValidException e) {
            bayarKurangTertangkap = true;
        } catch (Exception e) {
            catatGagal("Exception tidak sesuai pada TC-18: " + e.getMessage());
        }
        periksa("TC-18: PembayaranTidakValidException dilempar saat uang tunai kurang", bayarKurangTertangkap);

        boolean transaksiTidakAdaTertangkap = false;
        try {
            layanan.batalkanTransaksi("TRX-TIDAK-ADA");
        } catch (TransaksiTidakDitemukanException e) {
            transaksiTidakAdaTertangkap = true;
        }
        periksa("TC-19: TransaksiTidakDitemukanException dilempar saat nomor transaksi salah",
                transaksiTidakAdaTertangkap);
    }

    private static void ujiPembatalanDanPengembalianStok() {
        ManajemenProduk manajemen = new ManajemenProduk();
        LayananTransaksi layanan = new LayananTransaksi(manajemen);
        Kasir kasir = new Kasir("KSR-01", "Rani");

        try {
            int stokAwal = manajemen.cariBerdasarkanId("PRD-007").getStok();
            Transaksi trx = layanan.buatTransaksiBaru(kasir);
            layanan.tambahItemKeKeranjang(trx, "PRD-007", 5);
            layanan.selesaikanTransaksiTunai(trx, 150000);

            layanan.batalkanTransaksi(trx.getNomorTransaksi());
            periksa("TC-20: Status transaksi berubah menjadi dibatalkan", trx.isDibatalkan());
            periksa("TC-21: Stok PRD-007 kembali ke nilai awal setelah pembatalan",
                    manajemen.cariBerdasarkanId("PRD-007").getStok() == stokAwal);
        } catch (Exception e) {
            catatGagal("TC-20..21 gagal: " + e.getMessage());
        }
    }

    private static void ujiLaporanHarianStokMenipisDanTerlaris() {
        ManajemenProduk manajemen = new ManajemenProduk();
        LayananTransaksi layanan = new LayananTransaksi(manajemen);
        LayananLaporan laporan = new LayananLaporan(manajemen, layanan);
        Kasir kasir = new Kasir("KSR-01", "Rani");

        try {
            Transaksi t1 = layanan.buatTransaksiBaru(kasir);
            layanan.tambahItemKeKeranjang(t1, "PRD-005", 10);
            layanan.tambahItemKeKeranjang(t1, "PRD-001", 6);
            layanan.selesaikanTransaksiTunai(t1, 100000);

            Transaksi t2 = layanan.buatTransaksiBaru(kasir);
            layanan.tambahItemKeKeranjang(t2, "PRD-001", 5);
            layanan.tambahItemKeKeranjang(t2, "PRD-008", 3);
            layanan.tambahItemKeKeranjang(t2, "PRD-012", 1);
            layanan.selesaikanTransaksiTransfer(t2, "MANDIRI-5512");

            LayananLaporan.RingkasanHarian ringkasan = laporan.hitungRingkasanHarian(LocalDate.now());
            periksa("TC-22: Ringkasan harian mencatat 2 transaksi selesai",
                    ringkasan.getJumlahTransaksiAktif() == 2);
            periksa("TC-23: Total unit terjual harian adalah 25 unit",
                    ringkasan.getTotalUnitTerjual() == 25);

            ArrayList<Produk> menipis = laporan.ambilProdukStokMenipis();
            periksa("TC-24: Laporan stok menipis menemukan 4 produk (< 10 unit)", menipis.size() == 4);

            ArrayList<LayananLaporan.ProdukTerlaris> top3 = laporan.ambilProdukTerlaris(3);
            periksa("TC-25: Laporan produk terlaris membatasi hasil maksimal 3 produk", top3.size() == 3);
            periksa("TC-26: Peringkat 1 terlaris adalah PRD-001 (11 unit)",
                    "PRD-001".equals(top3.get(0).getProduk().getId()) && top3.get(0).getTotalUnitTerjual() == 11);
            periksa("TC-27: Peringkat 2 terlaris adalah PRD-005 (10 unit)",
                    "PRD-005".equals(top3.get(1).getProduk().getId()) && top3.get(1).getTotalUnitTerjual() == 10);
            periksa("TC-28: Peringkat 3 terlaris adalah PRD-008 (3 unit)",
                    "PRD-008".equals(top3.get(2).getProduk().getId()) && top3.get(2).getTotalUnitTerjual() == 3);
        } catch (Exception e) {
            catatGagal("TC-22..28 gagal: " + e.getMessage());
        }
    }

    private static void periksa(String deskripsi, boolean kondisi) {
        if (kondisi) {
            lulus++;
            System.out.println("[LULUS] " + deskripsi);
        } else {
            catatGagal(deskripsi);
        }
    }

    private static void catatGagal(String deskripsi) {
        gagal++;
        System.out.println("[GAGAL] " + deskripsi);
    }
}
