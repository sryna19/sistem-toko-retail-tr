package tr.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import tr.exception.PembayaranTidakValidException;
import tr.util.FormatRupiah;

public class Transaksi {
    // Aturan diskon toko: 10% untuk subtotal >= Rp 200.000, 5% untuk >= Rp 100.000.
    public static final double BATAS_DISKON_TINGGI = 200000.0;
    public static final double PERSEN_DISKON_TINGGI = 0.10;
    public static final double BATAS_DISKON_SEDANG = 100000.0;
    public static final double PERSEN_DISKON_SEDANG = 0.05;

    private static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final String nomorTransaksi;
    private final LocalDateTime waktuTransaksi;
    private final Kasir kasir;
    private final ArrayList<ItemTransaksi> daftarItem;
    private double subtotal;
    private double persentaseDiskon;
    private double nilaiDiskon;
    private double totalBayar;
    private MetodePembayaran metodePembayaran;
    private double uangDiterima;
    private double kembalian;
    private String nomorReferensi;
    private boolean dibatalkan;

    public Transaksi(String nomorTransaksi, Kasir kasir) {
        if (nomorTransaksi == null || nomorTransaksi.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor transaksi tidak boleh kosong.");
        }
        if (kasir == null) {
            throw new IllegalArgumentException("Data kasir tidak boleh kosong.");
        }
        this.nomorTransaksi = nomorTransaksi.trim();
        this.waktuTransaksi = LocalDateTime.now();
        this.kasir = kasir;
        this.daftarItem = new ArrayList<>();
        this.dibatalkan = false;
    }

    public void tambahItem(Produk produk, int jumlah) {
        if (produk == null) {
            throw new IllegalArgumentException("Produk tidak boleh kosong.");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah item harus lebih dari 0.");
        }
        for (int i = 0; i < daftarItem.size(); i++) {
            ItemTransaksi item = daftarItem.get(i);
            if (item.getProduk().getId().equalsIgnoreCase(produk.getId())) {
                item.tambahJumlah(jumlah);
                hitungTotal();
                return;
            }
        }
        daftarItem.add(new ItemTransaksi(produk, jumlah));
        hitungTotal();
    }

    public boolean hapusItem(String idProduk) {
        if (idProduk == null) {
            return false;
        }
        for (int i = 0; i < daftarItem.size(); i++) {
            if (daftarItem.get(i).getProduk().getId().equalsIgnoreCase(idProduk.trim())) {
                daftarItem.remove(i);
                hitungTotal();
                return true;
            }
        }
        return false;
    }

    public int getJumlahItemDiKeranjang(String idProduk) {
        for (int i = 0; i < daftarItem.size(); i++) {
            ItemTransaksi item = daftarItem.get(i);
            if (item.getProduk().getId().equalsIgnoreCase(idProduk)) {
                return item.getJumlah();
            }
        }
        return 0;
    }

    public void hitungTotal() {
        double totalSementara = 0.0;
        for (int i = 0; i < daftarItem.size(); i++) {
            totalSementara += daftarItem.get(i).hitungSubtotal();
        }
        this.subtotal = totalSementara;

        if (subtotal >= BATAS_DISKON_TINGGI) {
            this.persentaseDiskon = PERSEN_DISKON_TINGGI;
        } else if (subtotal >= BATAS_DISKON_SEDANG) {
            this.persentaseDiskon = PERSEN_DISKON_SEDANG;
        } else {
            this.persentaseDiskon = 0.0;
        }

        this.nilaiDiskon = subtotal * persentaseDiskon;
        this.totalBayar = subtotal - nilaiDiskon;
    }

    public void selesaikanPembayaranTunai(double uangDiterima) throws PembayaranTidakValidException {
        hitungTotal();
        if (daftarItem.isEmpty()) {
            throw new PembayaranTidakValidException("Keranjang belanja masih kosong.");
        }
        if (uangDiterima < totalBayar) {
            throw new PembayaranTidakValidException(
                    "Uang tunai kurang. Total yang harus dibayar: " + FormatRupiah.format(totalBayar) + ".");
        }
        this.metodePembayaran = MetodePembayaran.TUNAI;
        this.uangDiterima = uangDiterima;
        this.kembalian = uangDiterima - totalBayar;
        this.nomorReferensi = null;
    }

    public void selesaikanPembayaranTransfer(String nomorReferensi) throws PembayaranTidakValidException {
        hitungTotal();
        if (daftarItem.isEmpty()) {
            throw new PembayaranTidakValidException("Keranjang belanja masih kosong.");
        }
        if (nomorReferensi == null || nomorReferensi.trim().isEmpty()) {
            throw new PembayaranTidakValidException("Nomor referensi transfer wajib diisi.");
        }
        this.metodePembayaran = MetodePembayaran.TRANSFER;
        this.uangDiterima = totalBayar;
        this.kembalian = 0.0;
        this.nomorReferensi = nomorReferensi.trim();
    }

    public void batalkan() {
        this.dibatalkan = true;
    }

    public String getNomorTransaksi() {
        return nomorTransaksi;
    }

    public LocalDateTime getWaktuTransaksi() {
        return waktuTransaksi;
    }

    public Kasir getKasir() {
        return kasir;
    }

    public ArrayList<ItemTransaksi> getDaftarItem() {
        return new ArrayList<>(daftarItem);
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getPersentaseDiskon() {
        return persentaseDiskon;
    }

    public double getNilaiDiskon() {
        return nilaiDiskon;
    }

    public double getTotalBayar() {
        return totalBayar;
    }

    public MetodePembayaran getMetodePembayaran() {
        return metodePembayaran;
    }

    public double getUangDiterima() {
        return uangDiterima;
    }

    public double getKembalian() {
        return kembalian;
    }

    public String getNomorReferensi() {
        return nomorReferensi;
    }

    public boolean isDibatalkan() {
        return dibatalkan;
    }

    public int getTotalUnit() {
        int total = 0;
        for (int i = 0; i < daftarItem.size(); i++) {
            total += daftarItem.get(i).getJumlah();
        }
        return total;
    }

    public String formatStruk() {
        StringBuilder sb = new StringBuilder();
        sb.append("==========================================================\n");
        sb.append("                    TOKO RETAIL (TR)\n");
        sb.append("                     Kota Bandung\n");
        sb.append("==========================================================\n");
        sb.append(String.format("No. Transaksi : %s\n", nomorTransaksi));
        sb.append(String.format("Waktu         : %s\n", waktuTransaksi.format(FORMAT_WAKTU)));
        sb.append(String.format("Kasir         : %s\n", kasir.toString()));
        if (dibatalkan) {
            sb.append("Status        : DIBATALKAN\n");
        }
        sb.append("----------------------------------------------------------\n");
        for (int i = 0; i < daftarItem.size(); i++) {
            sb.append(daftarItem.get(i).toString()).append("\n");
        }
        sb.append("----------------------------------------------------------\n");
        sb.append(String.format("%-38s %18s\n", "Subtotal", FormatRupiah.format(subtotal)));
        if (nilaiDiskon > 0) {
            int persenBulat = (int) Math.round(persentaseDiskon * 100);
            sb.append(String.format("%-38s %18s\n",
                    "Diskon (" + persenBulat + "%)", "-" + FormatRupiah.format(nilaiDiskon)));
        } else {
            sb.append(String.format("%-38s %18s\n", "Diskon (0%)", FormatRupiah.format(0)));
        }
        sb.append(String.format("%-38s %18s\n", "TOTAL BAYAR", FormatRupiah.format(totalBayar)));
        sb.append("----------------------------------------------------------\n");
        if (metodePembayaran != null) {
            sb.append(String.format("%-38s %18s\n", "Metode Pembayaran", metodePembayaran.getLabel()));
            if (metodePembayaran == MetodePembayaran.TUNAI) {
                sb.append(String.format("%-38s %18s\n", "Tunai Diterima", FormatRupiah.format(uangDiterima)));
                sb.append(String.format("%-38s %18s\n", "Kembalian", FormatRupiah.format(kembalian)));
            } else {
                sb.append(String.format("%-38s %18s\n", "No. Referensi", nomorReferensi));
            }
        }
        sb.append("==========================================================\n");
        sb.append("       Terima kasih telah berbelanja di Toko Retail TR\n");
        sb.append("==========================================================");
        return sb.toString();
    }

    @Override
    public String toString() {
        String status = dibatalkan ? "DIBATALKAN" : "SELESAI";
        String metode = metodePembayaran != null ? metodePembayaran.getLabel() : "-";
        return String.format("%-17s | %s | %2d unit | %12s | %-13s | %s",
                nomorTransaksi,
                waktuTransaksi.format(FORMAT_WAKTU),
                getTotalUnit(),
                FormatRupiah.format(totalBayar),
                metode,
                status);
    }
}
