package service;

import data.SearchHistoryDAO;
import external.YahooFinanceClient;
import model.SearchRecord;
import model.StockInfo;

import java.util.ArrayList;
import java.util.List;

// מחלקת המוח של הפרוייקט
// מחלקות אחרות לא  פונות ישירות אל מסד הנתונים הם פונות למחלקה הזו והיא מתאמת את העבודה
public class StockService {

    // משמש למשיכת נתונים חיים מהאינטרנט
    private final YahooFinanceClient apiClient = new YahooFinanceClient();
    // משמש לשמירת רשומות במסד הנתונים המקומי
    private final SearchHistoryDAO historyDAO = new SearchHistoryDAO();


    // מופעל כאשר משתמש מחפש מניה לפי סמל
    public List<StockInfo> searchStocks(String query) throws Exception {
        List<StockInfo> results = apiClient.searchStocks(query);
        for (StockInfo info : results) {
            historyDAO.save(new SearchRecord(query, info.getSymbol(), info.getCompanyName(), info.getCurrentPrice()));
        }
        return results;
    }

    // מקבלת נתונים מפורטים על מניה ספיציפית ומושכת את המחיר והנתונים
    public StockInfo getStockQuote(String symbol) throws Exception {
        StockInfo info = apiClient.getStockQuote(symbol);
        historyDAO.save(new SearchRecord(symbol, info.getSymbol(), info.getCompanyName(), info.getCurrentPrice()));
        return info;
    }

    // מטפלת בהשוואה של מספר מניות
    public List<StockInfo> compareStocks(List<String> symbols) throws Exception {
        List<StockInfo> results = new ArrayList<>();
        // יצירת טקסט חיפוש
        String searchText = "compare:" + String.join(",", symbols);
        for (String symbol : symbols) {
            StockInfo info = apiClient.getStockQuote(symbol.trim());
            historyDAO.save(new SearchRecord(searchText, info.getSymbol(), info.getCompanyName(), info.getCurrentPrice()));
            results.add(info);
        }
        return results;
    }
}
