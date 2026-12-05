package tr.model;

public enum MetodePembayaran {
    TUNAI("Tunai"),
    TRANSFER("Transfer Bank");

    private final String label;

    MetodePembayaran(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
