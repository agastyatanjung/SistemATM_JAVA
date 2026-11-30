import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;


public class Daftar {
    
    
    public static void tambahNasabah(Scanner scanner) {
        Scanner input = new Scanner(System.in);


        System.out.println("\n=== Tambah Nasabah Baru ===");
        // memasukkan nama
        System.out.print("Nama Lengkap : ");
        String namaLengkap = input.nextLine();

        System.out.print("Nomor Rekening : ");
        String nomorRekening = input.nextLine();

        System.out.print("Nomor Kartu : ");
        String nomorKartu = input.nextLine();

        System.out.print("Masukkan PIN : ");
        String pinATM = input.nextLine();

        System.out.println("Minimal saldo Rp 100.000");
        System.out.print("Masukkan saldo awal : ");
        long saldoAwal = input.nextLong();

        if (namaLengkap.isEmpty() || nomorRekening.isEmpty() || nomorKartu.isEmpty() || pinATM.isEmpty() || saldoAwal >= 99000) {
            System.out.println("Semua data harus diisi secara lengkap");
        } 

        // insert ke database
        String insertUserSql = "INSERT INTO users (full_name) VALUES (?)";
        String insertAccountSql = "INSERT INTO accounts (user_id, account_number, balance) VALUES (?, ?, ?)";
        String insertCardSql = "INSERT INTO cards (account_id, card_number, pin_hash, is_active) VALUES (?, ?, ?, TRUE)";
        try (Connection conn =  DatabaseConnect.getConnection()) {
            conn.setAutoCommit(false);

            try {
                long userId;
                try (PreparedStatement psUser = conn.prepareStatement(insertUserSql, Statement.RETURN_GENERATED_KEYS)) {
                    psUser.setString(1, namaLengkap);
                    psUser.executeUpdate();
                    try (ResultSet keys = psUser.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Gagal mengambil user_id baru.");
                        }
                        userId = keys.getLong(1);
                    }
                }

                long accountId;
                try (PreparedStatement psAcc = conn.prepareStatement(insertAccountSql, Statement.RETURN_GENERATED_KEYS)) {
                    psAcc.setLong(1, userId);
                    psAcc.setString(2, nomorRekening);
                    psAcc.executeUpdate();
                    try (ResultSet keys = psAcc.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Gagal mengambil account_id baru.");
                        }
                        accountId = keys.getLong(1);
                    }
                }

                try (PreparedStatement psCard = conn.prepareStatement(insertCardSql)) {
                    psCard.setLong(1, accountId);
                    psCard.setString(2, nomorKartu);
                    psCard.setString(3, pinATM);
                    psCard.executeUpdate();
                }

                conn.commit();
                System.out.println("Nasabah " + namaLengkap + " berhasil ditambahkan.");
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Gagal menambah nasabah (kemungkinan no. rekening/kartu sudah dipakai): " + e.getMessage());
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.out.println("Gagal terhubung ke database: " + e.getMessage());
        }
    }

    public static void tampilkanDaftarNasabah() {
        String sql = """
            SELECT u.user_id, u.full_name, a.account_number, a.balance, c.card_number, c.is_active
            FROM users u
            JOIN accounts a ON u.user_id = a.user_id
            JOIN cards c ON a.account_id = c.account_id
            ORDER BY u.user_id ASC
            """;

        System.out.println("\n=== Daftar Nasabah ===");
        try (Connection conn = DatabaseConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean adaData = false;
            while (rs.next()) {
                adaData = true;
                System.out.printf("ID: %d | Nama: %s | Rek: %s | Kartu: %s | Saldo: Rp%s | Aktif: %s%n",
                        rs.getLong("user_id"),
                        rs.getString("full_name"),
                        rs.getString("account_number"),
                        rs.getString("card_number"),
                        rs.getBigDecimal("balance"),
                        rs.getBoolean("is_active") ? "Ya" : "Tidak");
            }
            if (!adaData) {
                System.out.println("Belum ada data nasabah.");
            }
        } catch (SQLException e) {
            System.out.println("Gagal mengambil daftar nasabah: " + e.getMessage());
        }
        






        
    }    
    




}