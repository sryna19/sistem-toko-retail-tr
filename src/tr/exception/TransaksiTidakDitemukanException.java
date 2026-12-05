package tr.exception;

public class TransaksiTidakDitemukanException extends Exception {
    public TransaksiTidakDitemukanException(String pesan) {
        super(pesan);
    }
}
