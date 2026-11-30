import java.util.Scanner;

public class MainATM {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== MENU SISTEM ATM ===");
            System.out.println("1. Tambah Nasabah");
            System.out.println("2. Lihat Daftar Nasabah");
            System.out.println("3. Masukkan Kartu & PIN");
            System.out.println("0. Keluar");
            System.out.print("Pilih menu: ");

            String pilihan = scanner.nextLine().trim();
            switch (pilihan) {
                case "1" -> Daftar.tambahNasabah(scanner);
                case "2" -> Daftar.tampilkanDaftarNasabah();
                case "3" -> LoginPIN.prosesLogin(scanner);
                case "0" -> {
                    System.out.println("Program selesai.");
                    return;
                }
                default -> System.out.println("Pilihan tidak valid.");
            }
        }
    }
}