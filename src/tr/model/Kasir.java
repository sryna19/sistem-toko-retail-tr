package tr.model;

public class Kasir {
    private final String idKasir;
    private String nama;

    public Kasir(String idKasir, String nama) {
        if (idKasir == null || idKasir.trim().isEmpty()) {
            throw new IllegalArgumentException("ID kasir tidak boleh kosong.");
        }
        this.idKasir = idKasir.trim();
        setNama(nama);
    }

    public String getIdKasir() {
        return idKasir;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama kasir tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    @Override
    public String toString() {
        return nama + " (" + idKasir + ")";
    }
}
