package tr.model;

import tr.util.FormatRupiah;

public class ItemTransaksi {
    private final Produk produk;
    private int jumlah;
    // Simpan harga saat transaksi dibuat agar perubahan katalog tidak mengubah struk lama.
    private final double hargaSatuan;

    public ItemTransaksi(Produk produk, int jumlah) {
        if (produk == null) {
            throw new IllegalArgumentException("Produk tidak boleh kosong.");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pembelian harus lebih dari 0.");
        }
        this.produk = produk;
        this.jumlah = jumlah;
        this.hargaSatuan = produk.getHarga();
    }

    public Produk getProduk() {
        return produk;
    }

    public int getJumlah() {
        return jumlah;
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    public void tambahJumlah(int tambahan) {
        if (tambahan <= 0) {
            throw new IllegalArgumentException("Tambahan jumlah harus lebih dari 0.");
        }
        jumlah += tambahan;
    }

    public double hitungSubtotal() {
        return hargaSatuan * jumlah;
    }

    @Override
    public String toString() {
        return String.format("%-26s %3d x %-11s = %12s",
                produk.getNama(),
                jumlah,
                FormatRupiah.format(hargaSatuan),
                FormatRupiah.format(hitungSubtotal()));
    }
}
