package tr.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import tr.exception.PembayaranTidakValidException;
import tr.exception.ProdukTidakDitemukanException;
import tr.exception.StokTidakCukupException;
import tr.exception.TransaksiTidakDitemukanException;
import tr.model.ItemTransaksi;
import tr.model.Kasir;
import tr.model.Produk;
import tr.model.Transaksi;

public class LayananTransaksi {
    private static final DateTimeFormatter FORMAT_TANGGAL_ID = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final ManajemenProduk manajemenProduk;
    private final ArrayList<Transaksi> daftarTransaksi;
    private int nomorUrut;

    public LayananTransaksi(ManajemenProduk manajemenProduk) {
        this.manajemenProduk = manajemenProduk;
        this.daftarTransaksi = new ArrayList<>();
        this.nomorUrut = 1;
    }

    public Transaksi buatTransaksiBaru(Kasir kasir) {
        String tanggal = LocalDate.now().format(FORMAT_TANGGAL_ID);
        String nomor = String.format("TRX-%s-%03d", tanggal, nomorUrut);
        nomorUrut++;
        return new Transaksi(nomor, kasir);
    }

    public void tambahItemKeKeranjang(Transaksi transaksi, String idProduk, int jumlah)
            throws ProdukTidakDitemukanException, StokTidakCukupException {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah item harus lebih dari 0.");
        }
        Produk produk = manajemenProduk.cariBerdasarkanId(idProduk);
        // Hitung bersama unit yang sudah ada di keranjang agar penambahan berulang tidak melebihi stok.
        int sudahDiKeranjang = transaksi.getJumlahItemDiKeranjang(produk.getId());
        int totalDiminta = sudahDiKeranjang + jumlah;
        if (totalDiminta > produk.getStok()) {
            throw new StokTidakCukupException(
                    "Stok " + produk.getNama() + " tidak mencukupi (tersedia: " + produk.getStok()
                            + ", total diminta: " + totalDiminta + ").");
        }
        transaksi.tambahItem(produk, jumlah);
    }

    public void selesaikanTransaksiTunai(Transaksi transaksi, double uangDiterima)
            throws StokTidakCukupException, PembayaranTidakValidException {
        validasiStokKeranjang(transaksi);
        transaksi.selesaikanPembayaranTunai(uangDiterima);
        potongStokKeranjang(transaksi);
        daftarTransaksi.add(transaksi);
    }

    public void selesaikanTransaksiTransfer(Transaksi transaksi, String nomorReferensi)
            throws StokTidakCukupException, PembayaranTidakValidException {
        validasiStokKeranjang(transaksi);
        transaksi.selesaikanPembayaranTransfer(nomorReferensi);
        potongStokKeranjang(transaksi);
        daftarTransaksi.add(transaksi);
    }

    public Transaksi cariTransaksi(String nomorTransaksi) throws TransaksiTidakDitemukanException {
        if (nomorTransaksi == null || nomorTransaksi.trim().isEmpty()) {
            throw new TransaksiTidakDitemukanException("Nomor transaksi tidak boleh kosong.");
        }
        String target = nomorTransaksi.trim();
        for (int i = 0; i < daftarTransaksi.size(); i++) {
            Transaksi transaksi = daftarTransaksi.get(i);
            if (transaksi.getNomorTransaksi().equalsIgnoreCase(target)) {
                return transaksi;
            }
        }
        throw new TransaksiTidakDitemukanException(
                "Transaksi dengan nomor '" + target + "' tidak ditemukan.");
    }

    public Transaksi batalkanTransaksi(String nomorTransaksi) throws TransaksiTidakDitemukanException {
        Transaksi transaksi = cariTransaksi(nomorTransaksi);
        if (transaksi.isDibatalkan()) {
            throw new IllegalStateException(
                    "Transaksi '" + transaksi.getNomorTransaksi() + "' sudah berstatus dibatalkan.");
        }
        ArrayList<ItemTransaksi> daftarItem = transaksi.getDaftarItem();
        for (int i = 0; i < daftarItem.size(); i++) {
            ItemTransaksi item = daftarItem.get(i);
            item.getProduk().tambahStok(item.getJumlah());
        }
        transaksi.batalkan();
        return transaksi;
    }

    public ArrayList<Transaksi> getSemuaTransaksi() {
        return new ArrayList<>(daftarTransaksi);
    }

    private void validasiStokKeranjang(Transaksi transaksi) throws StokTidakCukupException {
        ArrayList<ItemTransaksi> daftarItem = transaksi.getDaftarItem();
        for (int i = 0; i < daftarItem.size(); i++) {
            ItemTransaksi item = daftarItem.get(i);
            Produk produk = item.getProduk();
            if (item.getJumlah() > produk.getStok()) {
                throw new StokTidakCukupException(
                        "Stok " + produk.getNama() + " berubah dan tidak mencukupi (tersedia: "
                                + produk.getStok() + ", diminta: " + item.getJumlah() + ").");
            }
        }
    }

    private void potongStokKeranjang(Transaksi transaksi) throws StokTidakCukupException {
        ArrayList<ItemTransaksi> daftarItem = transaksi.getDaftarItem();
        for (int i = 0; i < daftarItem.size(); i++) {
            ItemTransaksi item = daftarItem.get(i);
            item.getProduk().kurangiStok(item.getJumlah());
        }
    }
}
