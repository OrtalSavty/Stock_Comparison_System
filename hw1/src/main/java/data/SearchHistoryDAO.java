package data;

import model.SearchRecord;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// מחלקת היסטוריה חיפוש
public class SearchHistoryDAO {

    // שמירת רשומת חיפוש חדשה במסד הנתונים
    // synchronized - אומר שרק אחד יוכל לכתוב למסד הנתונים בכל רגע 
    public synchronized void save(SearchRecord record) {
        String sql = "INSERT INTO search_history (search_text, stock_symbol, company_name, price) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            pstmt.setString(1, record.getSearchText());
            pstmt.setString(2, record.getStockSymbol());
            pstmt.setString(3, record.getCompanyName());
            pstmt.setDouble(4, record.getPrice());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    //  שולפת את כל היסטוריית החיפושים ומציגה אותה למשתמש
    public List<SearchRecord> getAll() {
        // רשימה ריקה שתתמלא בנתונים שנשלוף מהטבלה
        List<SearchRecord> records = new ArrayList<>();
        String sql = "SELECT id, search_date, search_text, stock_symbol, company_name, price " +
                     "FROM search_history ORDER BY search_date DESC";
        try (Statement stmt = DatabaseManager.getInstance().getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                SearchRecord r = new SearchRecord();
                r.setId(rs.getInt("id"));
                r.setSearchDate(rs.getString("search_date"));
                r.setSearchText(rs.getString("search_text"));
                r.setStockSymbol(rs.getString("stock_symbol"));
                r.setCompanyName(rs.getString("company_name"));
                r.setPrice(rs.getDouble("price"));
                records.add(r);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return records;
    }
}
