package tr.service;

import java.util.ArrayList;
import tr.exception.ProdukTidakDitemukanException;
import tr.exception.StokTidakCukupException;
import tr.model.KategoriProduk;
import tr.model.Produk;

public class ManajemenProduk {
    private final ArrayList<Produk> daftarProduk;
    private int nomorProdukBerikutnya;

    public ManajemenProduk() {
        this.daftarProduk = new ArrayList<>();
        this.nomorProdukBerikutnya = 1;
        muatDataAwal();
    }

    private void muatDataAwal() {
        // Data awal mencakup empat kategori sekaligus menyertakan produk stok < 10 untuk uji peringatan.
        tambahProduk("Indomie Goreng 85g", KategoriProduk.MAKANAN, 3500, 45);
        tambahProduk("Beras Pandan Wangi 5kg", KategoriProduk.MAKANAN, 74000, 18);
        tambahProduk("Minyak Goreng SunCo 2L", KategoriProduk.MAKANAN, 38500, 7);

        tambahProduk("Aqua Galon Isi Ulang 19L", KategoriProduk.MINUMAN, 21000, 25);
        tambahProduk("Teh Pucuk Harum 350ml", KategoriProduk.MINUMAN, 4500, 60);
        tambahProduk("Susu UHT Ultra Milk 1L", KategoriProduk.MINUMAN, 19500, 8);

        tambahProduk("Rinso Anti Noda 770g", KategoriProduk.ALAT_KEBERSIHAN, 26000, 22);
        tambahProduk("Sunlight Jeruk Nipis 650ml", KategoriProduk.ALAT_KEBERSIHAN, 16500, 30);
        tambahProduk("Super Pell Pembersih Lantai", KategoriProduk.ALAT_KEBERSIHAN, 15000, 5);

        tambahProduk("Lampu LED Philips 12W", KategoriProduk.ELEKTRONIK, 48000, 16);
        tambahProduk("Stop Kontak Broco 4 Lubang", KategoriProduk.ELEKTRONIK, 65000, 9);
        tambahProduk("Baterai Alkaline AA Isi 4", KategoriProduk.ELEKTRONIK, 32000, 24);
    }

    public Produk tambahProduk(String nama, KategoriProduk kategori, double harga, int stok) {
        String idBaru = String.format("PRD-%03d", nomorProdukBerikutnya);
        nomorProdukBerikutnya++;
        Produk produkBaru = new Produk(idBaru, nama, kategori, harga, stok);
        daftarProduk.add(produkBaru);
        return produkBaru;
    }

    public ArrayList<Produk> getSemuaProduk() {
        return new ArrayList<>(daftarProduk);
    }

    public Produk cariBerdasarkanId(String id) throws ProdukTidakDitemukanException {
        if (id == null || id.trim().isEmpty()) {
            throw new ProdukTidakDitemukanException("ID produk tidak boleh kosong.");
        }
        String target = id.trim();
        for (int i = 0; i < daftarProduk.size(); i++) {
            Produk produk = daftarProduk.get(i);
            if (produk.getId().equalsIgnoreCase(target)) {
                return produk;
            }
        }
        throw new ProdukTidakDitemukanException("Produk dengan ID '" + target + "' tidak ditemukan.");
    }

    public ArrayList<Produk> cariBerdasarkanNama(String kataKunci) {
        ArrayList<Produk> hasil = new ArrayList<>();
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return hasil;
        }
        String bersih = kataKunci.trim().toLowerCase();
        for (int i = 0; i < daftarProduk.size(); i++) {
            Produk produk = daftarProduk.get(i);
            if (produk.getNama().toLowerCase().contains(bersih)) {
                hasil.add(produk);
            }
        }
        return hasil;
    }

    public ArrayList<Produk> cariBerdasarkanKategori(String kataKunci) {
        ArrayList<Produk> hasil = new ArrayList<>();
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return hasil;
        }
        for (int i = 0; i < daftarProduk.size(); i++) {
            Produk produk = daftarProduk.get(i);
            if (produk.getKategori().cocokDengan(kataKunci)) {
                hasil.add(produk);
            }
        }
        return hasil;
    }

    public ArrayList<Produk> cariBerdasarkanKategori(KategoriProduk kategori) {
        ArrayList<Produk> hasil = new ArrayList<>();
        if (kategori == null) {
            return hasil;
        }
        for (int i = 0; i < daftarProduk.size(); i++) {
            Produk produk = daftarProduk.get(i);
            if (produk.getKategori() == kategori) {
                hasil.add(produk);
            }
        }
        return hasil;
    }

    public void perbaruiStok(String id, int stokBaru) throws ProdukTidakDitemukanException {
        Produk produk = cariBerdasarkanId(id);
        produk.setStok(stokBaru);
    }

    public void tambahStokProduk(String id, int tambahan) throws ProdukTidakDitemukanException {
        Produk produk = cariBerdasarkanId(id);
        produk.tambahStok(tambahan);
    }

    public void kurangiStokProduk(String id, int jumlah)
            throws ProdukTidakDitemukanException, StokTidakCukupException {
        Produk produk = cariBerdasarkanId(id);
        produk.kurangiStok(jumlah);
    }
}
