package tr.util;

import java.util.InputMismatchException;
import java.util.Scanner;

public class InputHelper {
    private final Scanner scanner;

    public InputHelper(Scanner scanner) {
        this.scanner = scanner;
    }

    public int bacaInteger(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int nilai = scanner.nextInt();
                // Buang sisa newline agar pemanggilan nextLine berikutnya tidak membaca string kosong.
                scanner.nextLine();
                if (nilai < min || nilai > max) {
                    System.out.println("Input harus berada antara " + min + " dan " + max + ".");
                    continue;
                }
                return nilai;
            } catch (InputMismatchException e) {
                scanner.nextLine();
                System.out.println("Input tidak valid. Masukkan angka bulat.");
            }
        }
    }

    public double bacaDoubleMinimal(String prompt, double min) {
        while (true) {
            System.out.print(prompt);
            try {
                double nilai = scanner.nextDouble();
                scanner.nextLine();
                if (nilai < min) {
                    System.out.println("Nilai tidak boleh kurang dari " + FormatRupiah.format(min) + ".");
                    continue;
                }
                return nilai;
            } catch (InputMismatchException e) {
                scanner.nextLine();
                System.out.println("Input tidak valid. Masukkan angka yang benar.");
            }
        }
    }

    public String bacaTeksWajib(String prompt) {
        while (true) {
            System.out.print(prompt);
            String teks = scanner.nextLine().trim();
            if (teks.isEmpty()) {
                System.out.println("Input tidak boleh kosong.");
                continue;
            }
            return teks;
        }
    }

    public boolean bacaKonfirmasi(String prompt) {
        while (true) {
            System.out.print(prompt + " (y/n): ");
            String jawaban = scanner.nextLine().trim().toLowerCase();
            if (jawaban.equals("y") || jawaban.equals("ya")) {
                return true;
            }
            if (jawaban.equals("n") || jawaban.equals("tidak")) {
                return false;
            }
            System.out.println("Masukkan 'y' untuk ya atau 'n' untuk tidak.");
        }
    }

    public void tutup() {
        scanner.close();
    }
}
