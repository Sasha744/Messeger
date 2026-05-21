package storage;// storage/storage.DatabaseManager.java
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class DatabaseManager {
    private static final String URL = "jdbc:sqlite:messenger.db";

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL);
    }

    public static void initializeTables() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            // Таблица сообщений
            stmt.execute("CREATE TABLE IF NOT EXISTS messages (" +
                    "id TEXT PRIMARY KEY, sender_id TEXT, receiver_id TEXT, " +
                    "content TEXT, timestamp DATETIME, status TEXT, " +
                    "deleted_for_sender BOOLEAN, deleted_for_everyone BOOLEAN, is_edited BOOLEAN)");

            // Таблица аудита (только вставка, неизменяемая история)
            stmt.execute("CREATE TABLE IF NOT EXISTS audit_logs (" +
                    "id TEXT PRIMARY KEY, message_id TEXT, action TEXT, " +
                    "old_content TEXT, timestamp DATETIME)");

            // Таблица пользователей
            stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "id TEXT PRIMARY KEY, username TEXT, is_online BOOLEAN)");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}