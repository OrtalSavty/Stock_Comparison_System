package data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    
// מופע יחיד של המחלקה 
    // משתנים 
    // משתנה סטטי ששומר מופע את המופע היחיד של המחלקה
    private static DatabaseManager instance;
    // מייצג את הצינור שדרכו עוברת התקשורת למסד הנתונים 
    private Connection connection;
    // של מסד הנתונים URL כתובת
    private final String url = "jdbc:sqlite:stocks_history.db";

    // בנאי  
    private DatabaseManager() {
        try {
            // (SQLite טעינת הדרייב (מתרגם שמאפשר לגאבה לדבר עם 
            Class.forName("org.sqlite.JDBC");
            // יצירת החיבור לקובל הנתונים
            this.connection = DriverManager.getConnection(url);
            // יצירת הטבלה הראשונית
            // קריאה למתודה חיצונים
            createTable(); 
        } catch (Exception e) {
            // זורקת שגיאה אם החיבור נכשל 
            throw new IllegalStateException("Failed to initialize SQLite connection", e);
        }
    }

    // נקודת הכניסה שבודקת האם קיים מופע ואם לא היא יוצרת אותו
    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    // לחיבור get  מתודת 
    public Connection getConnection() {
        if (connection == null) {
            throw new IllegalStateException("Database connection was not initialized");
        }
        return connection;
    }

    // יצירת טבלה חדשה 
    private void createTable() {
        // יוצר את הטבלה רק אם היא לא קיימת
        String sql = "CREATE TABLE IF NOT EXISTS search_history (" +
                     "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                     "search_date DATETIME DEFAULT CURRENT_TIMESTAMP," +
                     "search_text TEXT," +
                     "stock_symbol TEXT," +
                     "company_name TEXT," +
                     "price REAL" +
                     ");";
            // יצירת אובייקט שדרכו שולחים פקודות חמסד הנתונים
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}