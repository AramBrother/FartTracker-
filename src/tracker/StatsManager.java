package tracker;

import java.sql.*;
import java.time.LocalDate;

public class StatsManager {

    private DatabaseManager db;

    public StatsManager(DatabaseManager db) {
        this.db = db;
    }

    // --- Класс для хранения статистики ---
    public static class Counts {
        public int farts = 0;
        public int dumps = 0;
    }

    // --- Получение статистики за любой период ---
    public Counts getStats(LocalDate start, LocalDate end) {
        Counts counts = new Counts();
        String sql = """
            SELECT type, SUM(count) AS total
            FROM events
            WHERE date BETWEEN ? AND ?
            GROUP BY type
        """;

        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, start.toString());
            ps.setString(2, end.toString());

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String type = rs.getString("type");
                int total = rs.getInt("total");
                if ("fart".equals(type)) counts.farts = total;
                if ("dump".equals(type)) counts.dumps = total;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return counts;
    }

    // --- Метод для выбранной даты и периода ---
    public Counts getStatsForDate(LocalDate date, String period) {
        switch (period) {
            case "День":
                return getStats(date, date);
            case "Неделя":
                return getStats(date.minusDays(6), date);
            case "Месяц":
                return getStats(date.withDayOfMonth(1), date);
            case "Год":
                return getStats(date.withDayOfYear(1), date);
            case "Все время":
                return getStats(LocalDate.of(1970, 1, 1), date);
            default:
                return getStats(date, date);
        }
    }

    // --- Методы для совместимости со старым кодом (если нужны) ---
    public Counts getToday() {
        return getStats(LocalDate.now(), LocalDate.now());
    }

    public Counts getWeek() {
        LocalDate end = LocalDate.now();
        return getStats(end.minusDays(6), end);
    }

    public Counts getMonth() {
        LocalDate end = LocalDate.now();
        return getStats(end.withDayOfMonth(1), end);
    }

    public Counts getYear() {
        LocalDate end = LocalDate.now();
        return getStats(end.withDayOfYear(1), end);
    }

    public Counts getAllTime() {
        return getStats(LocalDate.of(1970, 1, 1), LocalDate.now());
    }
}