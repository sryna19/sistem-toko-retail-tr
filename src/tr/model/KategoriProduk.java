package tr.model;

public enum KategoriProduk {
    MAKANAN("Makanan"),
    MINUMAN("Minuman"),
    ALAT_KEBERSIHAN("Alat Kebersihan"),
    ELEKTRONIK("Elektronik");

    private final String label;

    KategoriProduk(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static KategoriProduk fromNomor(int nomor) {
        KategoriProduk[] daftar = values();
        if (nomor < 1 || nomor > daftar.length) {
            throw new IllegalArgumentException("Nomor kategori harus antara 1 sampai " + daftar.length + ".");
        }
        return daftar[nomor - 1];
    }

    public boolean cocokDengan(String kataKunci) {
        if (kataKunci == null) {
            return false;
        }
        String bersih = kataKunci.trim().toLowerCase();
        return label.toLowerCase().contains(bersih)
                || name().toLowerCase().replace('_', ' ').contains(bersih);
    }

    @Override
    public String toString() {
        return label;
    }
}
