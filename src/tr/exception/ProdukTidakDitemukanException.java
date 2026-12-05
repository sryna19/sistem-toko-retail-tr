package tr.exception;

public class ProdukTidakDitemukanException extends Exception {
    public ProdukTidakDitemukanException(String pesan) {
        super(pesan);
    }
}
