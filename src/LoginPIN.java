import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class LoginPIN {

    public static boolean prosesLogin(Scanner scanner) {
        System.out.println("\n=== Login PIN ATM ===");
        System.out.print("Masukkan Nomor Kartu : ");
        String nomorKartu = scanner.nextLine().trim();

        System.out.print("Masukkan PIN         : ");
        String pinATM = scanner.nextLine().trim();

        String sql = """
            SELECT u.user_id, u.full_name, a.account_id, a.account_number, a.balance,
                   c.card_id, c.pin_hash, c.is_active
            FROM cards c
            JOIN accounts a ON c.account_id = a.account_id
            JOIN users u ON a.user_id = u.user_id
            WHERE c.card_number = ?
            """;

        try (Connection conn = DatabaseConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nomorKartu);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Nomor kartu tidak terdaftar.");
                    return false;
                }

                if (!rs.getBoolean("is_active")) {
                    System.out.println("Kartu sedang tidak aktif.");
                    return false;
                }

                String pinTersimpan = rs.getString("pin_hash");
                if (!pinTersimpan.equals(pinATM)) {
                    System.out.println("PIN salah untuk kartu ini.");
                    return false;
                }

                System.out.println("Login berhasil! Halo, " + rs.getString("full_name"));
                System.out.println("No. Rekening : " + rs.getString("account_number"));
                System.out.println("Saldo        : Rp" + rs.getBigDecimal("balance"));
                return true;
            }
        } catch (SQLException e) {
            System.out.println("Terjadi kesalahan saat verifikasi PIN: " + e.getMessage());
            return false;
        }
    }
}