package Utils;

import java.util.ArrayList;
import java.util.Scanner;

// Semua input dari user divalidasi di sini supaya program tidak berhenti karena salah ketik
public class InputHelper {
    public static String readText(Scanner sc, String message) {
        while (true) {
            System.out.print(message);
            String text = sc.nextLine().trim();
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("Input tidak boleh kosong.");
        }
    }

    public static int readInt(Scanner sc, String message, int min, int max) {
        while (true) {
            try {
                int number = Integer.parseInt(readText(sc, message));
                if (number >= min && number <= max) {
                    return number;
                }
                System.out.println("Masukkan angka " + min + " sampai " + max + ".");
            } catch (NumberFormatException ex) {
                System.out.println("Input harus berupa angka bulat.");
            }
        }
    }

    public static double readDouble(Scanner sc, String message, double min, double max) {
        while (true) {
            try {
                double number = Double.parseDouble(readText(sc, message));
                if (number >= min && number <= max) {
                    return number;
                }
                System.out.println("Masukkan angka " + min + " sampai " + max + ".");
            } catch (NumberFormatException ex) {
                System.out.println("Input harus berupa angka, contoh: 7.5");
            }
        }
    }

    public static boolean readYesNo(Scanner sc, String message) {
        while (true) {
            String answer = readText(sc, message + " (y/n): ");
            if (answer.equalsIgnoreCase("y")) {
                return true;
            }
            if (answer.equalsIgnoreCase("n")) {
                return false;
            }
            System.out.println("Jawab dengan y atau n.");
        }
    }

    public static String readDate(Scanner sc) {
        while (true) {
            String date = readText(sc, "Tanggal (dd-mm-yyyy): ");
            String[] parts = date.split("-");
            try {
                if (date.length() == 10 && parts.length == 3) {
                    int day = Integer.parseInt(parts[0]);
                    int month = Integer.parseInt(parts[1]);
                    int year = Integer.parseInt(parts[2]);
                    if (day >= 1 && day <= 31 && month >= 1 && month <= 12 && year >= 2000) {
                        return date;
                    }
                }
                System.out.println("Tanggal tidak valid, contoh: 05-01-2027");
            } catch (NumberFormatException ex) {
                System.out.println("Tanggal harus berupa angka, contoh: 05-01-2027");
            }
        }
    }

    // Generic method: bisa menampilkan list apa saja (Session, Member, Workout, dll)
    public static <E> void printList(ArrayList<E> list) {
        if (list.isEmpty()) {
            System.out.println("(tidak ada data)");
        }
        for (int i = 0; i < list.size(); i++) {
            System.out.println("[" + (i + 1) + "] " + list.get(i));
        }
    }

    // Menampilkan list lalu mengembalikan data yang dipilih, null kalau batal atau kosong
    public static <E> E choose(Scanner sc, ArrayList<E> list) {
        printList(list);
        if (list.isEmpty()) {
            return null;
        }
        int index = readInt(sc, "Pilih nomor (0: kembali): ", 0, list.size());
        if (index == 0) {
            return null;
        }
        return list.get(index - 1);
    }
}
