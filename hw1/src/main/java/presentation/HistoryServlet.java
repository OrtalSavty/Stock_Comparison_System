package presentation;

import com.google.gson.Gson;
import model.SearchRecord;
import service.HistoryService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

// של היסטורית החיפושים URL מחלקה זו אחראית על הכתובת 
// מקשרת בין הבקשה של המשתמש לבין המידע שבשרת
public class HistoryServlet extends HttpServlet {

    // משתנים
    // צירת מופע של השירות כדי שנוכל להשתמש בו בהמשך
    private final HistoryService historyService = new HistoryService();
    // JSON-יצירת הכלי שמתרגם את הנתונים ל
    private final Gson gson = new Gson();

    @Override
    // כשמישהו מבקש את ההיסטוריה שולפים את הנתונים מהשירות
    // ושולחים למשתמש JSON הופכת אותם לטקסט מסוג
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // אומרים איזה קובץ אנחנו שוליחים ומה הפורמט
        resp.setContentType("application/json;charset=UTF-8");
        // ומבקשים ממנו את רשימת רשומות החיפוש historyService-פונים ל
        List<SearchRecord> history = historyService.getHistory();
        // ושליחה JSON-המרה ל
        resp.getWriter().write(gson.toJson(history));
    }
}
