package presentation;

import com.google.gson.Gson;
import model.StockInfo;
import service.StockService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

// מחלקה זו משתמש כשער כניסה של השרת עבור בקשות להשוואת מניות
public class CompareServlet extends HttpServlet {
    
    // stockService מופע מסוג
    private final StockService stockService = new StockService();
    //  משתנה זה אחראי על תרגום מגאבה לגיסון
    private final Gson gson = new Gson();

    @Override
    // (שליפת נתונים) נתונים Get מתודה המטפלת בבקשות מסוג
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // הגדרת סוג התשובה שתחזור לדפדפן כפורמט
        resp.setContentType("application/json;charset=UTF-8");
        String symbolsParam = req.getParameter("symbols");
        // בודק אם הפרמטר לא נשלח או שהוא ריק
        if (symbolsParam == null || symbolsParam.trim().isEmpty()) {
            // החזרת קוד שגיאה 400 (בקשה לא תקינה) והודעת שגיאה
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"Missing parameter symbols\"}");
            return;
        }
        // קבלה של רשימה ופיצול של במניות
        List<String> symbols = Arrays.stream(symbolsParam.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
         // בדיקה שיש לפחות 2 מניות להשוואה (מינימום נדרש להשוואה)
        if (symbols.size() < 2) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"At least 2 symbols required\"}");
            return;
        }
        try {
            List<StockInfo> results = stockService.compareStocks(symbols);
            resp.getWriter().write(gson.toJson(results));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
        }
    }

    
// מתודת עזר לניקוי תווים מיוחדים בהודעת השגיאה כדי שלא ישברו את מבנה 
    private String escapeJson(String s) {
        if (s == null) return "Internal server error";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
