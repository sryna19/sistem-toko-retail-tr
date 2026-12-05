package tr.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

public final class FormatRupiah {
    private FormatRupiah() {
    }

    public static String format(double nilai) {
        // Simbol eksplisit menjaga format Rupiah tetap konsisten di semua locale sistem operasi.
        DecimalFormatSymbols simbol = new DecimalFormatSymbols();
        simbol.setGroupingSeparator('.');
        simbol.setDecimalSeparator(',');
        DecimalFormat formatter = new DecimalFormat("#,##0", simbol);
        return "Rp " + formatter.format(Math.round(nilai));
    }
}
