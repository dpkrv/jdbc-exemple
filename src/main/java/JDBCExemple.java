import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class JDBCExemple {

    private static final String URL = "jdbc:postgresql://localhost:5432/counterparties_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "12345";

    public static void main(String[] args) {

        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Драйвер PostgreSQL не найден: " + e.getMessage());
            return;
        }

        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD)) {

            int totalCounterparties = getTotalCounterparties(connection);
            System.out.println("Общее количество контрагентов: " + totalCounterparties);


            System.out.println("\nТаблица сгруппированных по типу контрагентов:");
            System.out.println("Тип юрлица | Количество | Сумма гонораров");
            System.out.println("-----------------------------------------");
            printGroupedCounterparties(connection);


            System.out.println("\nТаблица всех контрагентов:");
            System.out.println("Наименование | Тип | Страна | Город | Адрес | Налоговый номер | Email | Телефон");
            System.out.println("--------------------------------------------------------------------------------");
            printAllCounterparties(connection);
        } catch (SQLException e) {
            System.err.println("Ошибка подключения к БД: " + e.getMessage());
        }
    }

    private static int getTotalCounterparties(Connection connection) throws SQLException {
        String sql = "SELECT COUNT(*) FROM counterparties";
        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    private static void printGroupedCounterparties(Connection connection) throws SQLException {
        String sql = """
                SELECT c.type, COUNT(c.id) AS count, COALESCE(SUM(con.royalty_amount), 0) AS total_royalty
                FROM counterparties c
                LEFT JOIN contracts con ON c.id = con.counterparty_id
                GROUP BY c.type
                """;
        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                String type = rs.getString("type");
                int count = rs.getInt("count");
                double totalRoyalty = rs.getDouble("total_royalty");
                System.out.printf("%s | %d | %.2f%n", type, count, totalRoyalty);
            }
        }
    }

    private static void printAllCounterparties(Connection connection) throws SQLException {
        String sql = "SELECT name, type, country, city, address, tax_number, email, phone FROM counterparties";
        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                String name = rs.getString("name");
                String type = rs.getString("type");
                String country = rs.getString("country");
                String city = rs.getString("city");
                String address = rs.getString("address");
                String taxNumber = rs.getString("tax_number");
                String email = rs.getString("email");
                String phone = rs.getString("phone");
                System.out.printf("%s | %s | %s | %s | %s | %s | %s | %s%n",
                        name, type, country, city, address, taxNumber, email, phone);
            }
        }
    }
}