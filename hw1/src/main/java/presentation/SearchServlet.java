package presentation;

import com.google.gson.Gson;
import model.StockInfo;
import service.StockService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

// מחלקה זו מקבלת מילת חיפוש ופונה לשירותי המניות כדי למצוא תוצאות ומחזירה אותם
public class SearchServlet extends HttpServlet {

    // stockService מופע מסוג
    private final StockService stockService = new StockService();
    //  משתנה זה אחראי על תרגום מגאבה לגיסון
    private final Gson gson = new Gson();

    @Override
    //  ניהול של תהליך החיפוש
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        // היא בודקת אם המשתמש בכלל שלח מילת חיפוש
        String query = req.getParameter("q");
        if (query == null || query.trim().isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"Missing parameter q\"}");
            return;
        }
        try {
            // מחפשת מניות רלוונטיות
            List<StockInfo> results = stockService.searchStocks(query.trim());
            resp.getWriter().write(gson.toJson(results));
        }
        // נזרקת שגיאה אם קרתה תקלה בתהליך  
        catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
        }
    }

    // לא יישבר JSON-מנקה תווים בעייתיים מהודעת השגיאה כדי ש
    private String escapeJson(String s) {
        if (s == null) return "Internal server error";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
