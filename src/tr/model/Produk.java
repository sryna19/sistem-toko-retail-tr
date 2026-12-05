package tr.model;

import tr.exception.StokTidakCukupException;
import tr.util.FormatRupiah;

public class Produk {
    private final String id;
    private String nama;
    private KategoriProduk kategori;
    private double harga;
    private int stok;

    public Produk(String id, String nama, KategoriProduk kategori, double harga, int stok) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID produk tidak boleh kosong.");
        }
        this.id = id.trim().toUpperCase();
        setNama(nama);
        setKategori(kategori);
        setHarga(harga);
        setStok(stok);
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama produk tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public KategoriProduk getKategori() {
        return kategori;
    }

    public void setKategori(KategoriProduk kategori) {
        if (kategori == null) {
            throw new IllegalArgumentException("Kategori produk tidak boleh kosong.");
        }
        this.kategori = kategori;
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        if (harga < 0) {
            throw new IllegalArgumentException("Harga produk tidak boleh negatif.");
        }
        this.harga = harga;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok produk tidak boleh negatif.");
        }
        this.stok = stok;
    }

    public void kurangiStok(int jumlah) throws StokTidakCukupException {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pengurangan stok harus lebih dari 0.");
        }
        if (jumlah > stok) {
            throw new StokTidakCukupException(
                    "Stok " + nama + " tidak mencukupi (tersedia: " + stok + ", diminta: " + jumlah + ").");
        }
        stok -= jumlah;
    }

    public void tambahStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah penambahan stok harus lebih dari 0.");
        }
        stok += jumlah;
    }

    public boolean isStokMenipis(int batasMinimum) {
        return stok < batasMinimum;
    }

    @Override
    public String toString() {
        return String.format("%-8s | %-30s | %-16s | %12s | Stok: %d",
                id, nama, kategori.getLabel(), FormatRupiah.format(harga), stok);
    }
}
