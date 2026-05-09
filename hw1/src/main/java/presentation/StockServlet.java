package presentation;

import com.google.gson.Gson;
import model.StockInfo;
import service.StockService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

// מחלקה זו היא דף המניות
// אחראית לספק מידע על מניה לפי הסימול שלה
public class StockServlet extends HttpServlet {

    // stockService מופע מסוג
    private final StockService stockService = new StockService();
    //  משתנה זה אחראי על תרגום מגאבה לגיסון
    private final Gson gson = new Gson();

    @Override
    // מחלצת את נתוני המניה
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // הגדרת הכותרת של התשובה
        resp.setContentType("application/json;charset=UTF-8");
        // ניגשים לבקשה ושולפים ממנה פרמטר מסויים 
        String symbol = req.getParameter("symbol");
        // בודקים אם המשתמש שכח לכתוב סימול או שלח טקסט ריק
        if (symbol == null || symbol.trim().isEmpty()) {
            // שולח קוד שגיאה 400
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"Missing parameter symbol\"}");
            return;
        }
        // שגיאה כרשת ביטחון
        try {
            StockInfo info = stockService.getStockQuote(symbol.trim().toUpperCase());
            resp.getWriter().write(gson.toJson(info));
        } catch (Exception e) {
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
