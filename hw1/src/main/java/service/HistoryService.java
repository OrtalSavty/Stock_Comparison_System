package service;

import data.SearchHistoryDAO;
import model.SearchRecord;

import java.util.List;

// מחלקה זו אחראית על ניהול המידע הקיים במסד הנתונים
public class HistoryService {

    // SearchHistoryDAO מחזיק מופע של
    private final SearchHistoryDAO historyDAO = new SearchHistoryDAO();

    // ומחזירה את התוצאה DAO- היא פשוט "צינור" שמעביר את הבקשה הלאה ל  
    public List<SearchRecord> getHistory() {
        return historyDAO.getAll();
    }
}
