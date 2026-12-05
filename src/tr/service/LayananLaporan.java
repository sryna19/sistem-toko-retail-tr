package tr.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import tr.model.ItemTransaksi;
import tr.model.MetodePembayaran;
import tr.model.Produk;
import tr.model.Transaksi;

public class LayananLaporan {
    public static final int BATAS_STOK_MENIPIS = 10;

    private final ManajemenProduk manajemenProduk;
    private final LayananTransaksi layananTransaksi;

    public LayananLaporan(ManajemenProduk manajemenProduk, LayananTransaksi layananTransaksi) {
        this.manajemenProduk = manajemenProduk;
        this.layananTransaksi = layananTransaksi;
    }

    public RingkasanHarian hitungRingkasanHarian(LocalDate tanggal) {
        int transaksiAktif = 0;
        int transaksiDibatalkan = 0;
        double totalPendapatan = 0.0;
        double totalDiskon = 0.0;
        int totalUnit = 0;
        double pendapatanTunai = 0.0;
        double pendapatanTransfer = 0.0;

        ArrayList<Transaksi> semuaTransaksi = layananTransaksi.getSemuaTransaksi();
        for (int i = 0; i < semuaTransaksi.size(); i++) {
            Transaksi transaksi = semuaTransaksi.get(i);
            if (!transaksi.getWaktuTransaksi().toLocalDate().equals(tanggal)) {
                continue;
            }
            if (transaksi.isDibatalkan()) {
                transaksiDibatalkan++;
                continue;
            }
            transaksiAktif++;
            totalPendapatan += transaksi.getTotalBayar();
            totalDiskon += transaksi.getNilaiDiskon();
            totalUnit += transaksi.getTotalUnit();
            if (transaksi.getMetodePembayaran() == MetodePembayaran.TUNAI) {
                pendapatanTunai += transaksi.getTotalBayar();
            } else if (transaksi.getMetodePembayaran() == MetodePembayaran.TRANSFER) {
                pendapatanTransfer += transaksi.getTotalBayar();
            }
        }

        return new RingkasanHarian(
                tanggal,
                transaksiAktif,
                transaksiDibatalkan,
                totalPendapatan,
                totalDiskon,
                totalUnit,
                pendapatanTunai,
                pendapatanTransfer);
    }

    public ArrayList<Produk> ambilProdukStokMenipis() {
        ArrayList<Produk> hasil = new ArrayList<>();
        ArrayList<Produk> semuaProduk = manajemenProduk.getSemuaProduk();
        for (int i = 0; i < semuaProduk.size(); i++) {
            Produk produk = semuaProduk.get(i);
            if (produk.isStokMenipis(BATAS_STOK_MENIPIS)) {
                hasil.add(produk);
            }
        }

        Collections.sort(hasil, new Comparator<Produk>() {
            @Override
            public int compare(Produk a, Produk b) {
                int bandingStok = Integer.compare(a.getStok(), b.getStok());
                if (bandingStok != 0) {
                    return bandingStok;
                }
                return a.getId().compareTo(b.getId());
            }
        });
        return hasil;
    }

    public ArrayList<ProdukTerlaris> ambilProdukTerlaris(int batas) {
        HashMap<String, ProdukTerlaris> agregasi = new HashMap<>();
        ArrayList<Transaksi> semuaTransaksi = layananTransaksi.getSemuaTransaksi();

        // Transaksi yang dibatalkan dikecualikan agar tidak menggelembungkan peringkat terlaris.
        for (int i = 0; i < semuaTransaksi.size(); i++) {
            Transaksi transaksi = semuaTransaksi.get(i);
            if (transaksi.isDibatalkan()) {
                continue;
            }
            ArrayList<ItemTransaksi> daftarItem = transaksi.getDaftarItem();
            for (int j = 0; j < daftarItem.size(); j++) {
                ItemTransaksi item = daftarItem.get(j);
                String idProduk = item.getProduk().getId();
                ProdukTerlaris catatan = agregasi.get(idProduk);
                if (catatan == null) {
                    catatan = new ProdukTerlaris(item.getProduk(), 0, 0.0);
                    agregasi.put(idProduk, catatan);
                }
                catatan.tambahPenjualan(item.getJumlah(), item.hitungSubtotal());
            }
        }

        ArrayList<ProdukTerlaris> daftarTerurut = new ArrayList<>(agregasi.values());
        Collections.sort(daftarTerurut, new Comparator<ProdukTerlaris>() {
            @Override
            public int compare(ProdukTerlaris a, ProdukTerlaris b) {
                int bandingUnit = Integer.compare(b.getTotalUnitTerjual(), a.getTotalUnitTerjual());
                if (bandingUnit != 0) {
                    return bandingUnit;
                }
                int bandingNilai = Double.compare(b.getTotalPendapatan(), a.getTotalPendapatan());
                if (bandingNilai != 0) {
                    return bandingNilai;
                }
                return a.getProduk().getId().compareTo(b.getProduk().getId());
            }
        });

        int jumlahAmbil = Math.min(Math.max(batas, 0), daftarTerurut.size());
        return new ArrayList<>(daftarTerurut.subList(0, jumlahAmbil));
    }

    public static class RingkasanHarian {
        private final LocalDate tanggal;
        private final int jumlahTransaksiAktif;
        private final int jumlahTransaksiDibatalkan;
        private final double totalPendapatan;
        private final double totalDiskonDiberikan;
        private final int totalUnitTerjual;
        private final double pendapatanTunai;
        private final double pendapatanTransfer;

        public RingkasanHarian(
                LocalDate tanggal,
                int jumlahTransaksiAktif,
                int jumlahTransaksiDibatalkan,
                double totalPendapatan,
                double totalDiskonDiberikan,
                int totalUnitTerjual,
                double pendapatanTunai,
                double pendapatanTransfer) {
            this.tanggal = tanggal;
            this.jumlahTransaksiAktif = jumlahTransaksiAktif;
            this.jumlahTransaksiDibatalkan = jumlahTransaksiDibatalkan;
            this.totalPendapatan = totalPendapatan;
            this.totalDiskonDiberikan = totalDiskonDiberikan;
            this.totalUnitTerjual = totalUnitTerjual;
            this.pendapatanTunai = pendapatanTunai;
            this.pendapatanTransfer = pendapatanTransfer;
        }

        public LocalDate getTanggal() {
            return tanggal;
        }

        public int getJumlahTransaksiAktif() {
            return jumlahTransaksiAktif;
        }

        public int getJumlahTransaksiDibatalkan() {
            return jumlahTransaksiDibatalkan;
        }

        public double getTotalPendapatan() {
            return totalPendapatan;
        }

        public double getTotalDiskonDiberikan() {
            return totalDiskonDiberikan;
        }

        public int getTotalUnitTerjual() {
            return totalUnitTerjual;
        }

        public double getPendapatanTunai() {
            return pendapatanTunai;
        }

        public double getPendapatanTransfer() {
            return pendapatanTransfer;
        }
    }

    public static class ProdukTerlaris {
        private final Produk produk;
        private int totalUnitTerjual;
        private double totalPendapatan;

        public ProdukTerlaris(Produk produk, int totalUnitTerjual, double totalPendapatan) {
            this.produk = produk;
            this.totalUnitTerjual = totalUnitTerjual;
            this.totalPendapatan = totalPendapatan;
        }

        private void tambahPenjualan(int unit, double nilai) {
            this.totalUnitTerjual += unit;
            this.totalPendapatan += nilai;
        }

        public Produk getProduk() {
            return produk;
        }

        public int getTotalUnitTerjual() {
            return totalUnitTerjual;
        }

        public double getTotalPendapatan() {
            return totalPendapatan;
        }
    }
}
