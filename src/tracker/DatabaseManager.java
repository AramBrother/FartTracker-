package tracker;

import java.sql.*;

public class DatabaseManager {

    // --- Относительный путь к базе (новая строка)
    private static final String DB_URL = "jdbc:sqlite:fart_dump.db"; // база создаётся рядом с EXE

    private Connection conn;

    public DatabaseManager() {
        connect();
        createTable();
    }

    // --- Подключение к базе
    public void connect() {
        try {
            conn = DriverManager.getConnection(DB_URL);
            System.out.println("База подключена");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // --- Создание таблицы
    public void createTable() {
        String sql = """
            CREATE TABLE IF NOT EXISTS events (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                date TEXT NOT NULL,
                type TEXT NOT NULL,
                count INTEGER NOT NULL,
                UNIQUE(date, type)
            );
        """;

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
     
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // --- Добавление пука
    public void addFart(String date) {
        addEvent(date, "fart");
    }

    // --- Добавление дефекации
    public void addDump(String date) {
        addEvent(date, "dump");
    }

    // --- Общий метод добавления события
    private void addEvent(String date, String type) {
        String sql = """
            INSERT INTO events(date, type, count) 
            VALUES(?, ?, 1)
            ON CONFLICT(date, type) DO UPDATE SET count = count + 1;
        """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, date);
            ps.setString(2, type);
            ps.executeUpdate();
            // System.out.println(type + " inserted/updated"); // убрали вывод в консоль
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // --- Метод для полного сброса всех данных (новая строка)
    public void resetAll() {
        String sql = "DELETE FROM events;";
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
    
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // --- Получение соединения (для StatsManager)
    public Connection getConnection() {
        return conn;
    }
}