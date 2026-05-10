package external;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import model.StockInfo;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

//מחברת את השרתים החיצוניים לפרוייקט 
// משם מגיע כל המידע 
public class YahooFinanceClient {

    // משתנים
    // RapidAPI הסיסמה האישית מול
    private static final String API_KEY = "ENTER_YOUR_API_KEY";
    private static final String API_HOST = "yahoo-finance15.p.rapidapi.com";
    // הגתובת המדוייקת בשרת שאנו פונים אליה לחיפוש מניה או קבלת נתונים
    private static final String BASE_URL = "https://yahoo-finance15.p.rapidapi.com";
    private static final String SEARCH_ENDPOINT = "/api/v1/markets/search?search=";
    private static final String QUOTE_ENDPOINT = "/api/v1/markets/quote?ticker=%s&type=STOCKS";
    // HTTP כלי לביצוע בקשות 
    private final HttpClient httpClient = HttpClient.newHttpClient();

    // קבלת נתוני מניה
    public StockInfo getStockQuote(String symbol) throws Exception {
        String normalizedSymbol = symbol.toUpperCase();
        String json = sendGet(BASE_URL + String.format(QUOTE_ENDPOINT, normalizedSymbol));
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        JsonObject body = root.getAsJsonObject("body");
        if (body == null || body.isJsonNull()) {
            throw new RuntimeException("No data found for symbol: " + normalizedSymbol);
        }
        JsonObject primaryData = getObject(body, "primaryData");
        JsonObject keyStats = getObject(body, "keyStats");
        StockInfo info = new StockInfo();
        info.setSymbol(getString(body, "symbol", normalizedSymbol));
        info.setCompanyName(getString(body, "companyName", normalizedSymbol));
        info.setCurrentPrice(parseNumericString(getString(primaryData, "lastSalePrice", "0")));
        info.setChange(parseNumericString(getString(primaryData, "netChange", "0")));
        info.setChangePercent(parseNumericString(getString(primaryData, "percentageChange", "0")));
        info.setMarketCap(parseLongNumericString(getString(keyStats, "marketCap", "0")));
        return info;
    }

    // חיפוש מניה
    public List<StockInfo> searchStocks(String query) throws Exception {
        // הופך תתוים מיוחדים או רווחים לפורמט שהדפדפן יכול להבין
        String encoded = URLEncoder.encode(query, StandardCharsets.UTF_8);
        String json = sendGet(BASE_URL + SEARCH_ENDPOINT + encoded);
        List<StockInfo> results = new ArrayList<>();
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        JsonArray body = root.getAsJsonArray("body");
        if (body == null || body.isEmpty()) return results;
        for (JsonElement el : body) {
            JsonObject q = el.getAsJsonObject();
            if (!"EQUITY".equals(getString(q, "quoteType", ""))) continue;
            StockInfo info = new StockInfo();
            info.setSymbol(getString(q, "symbol", ""));
            info.setCompanyName(getString(q, "longname", getString(q, "shortname", "")));
            results.add(info);
        }
        return results;
    }

    // התשתית הטכנית
    private String sendGet(String url) throws Exception {
        // בונה את הבקשה
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("X-RapidAPI-Key", API_KEY)
                .header("X-RapidAPI-Host", API_HOST)
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        // אם חזר 200 הכל תקין statusCode בודקת את
        if (response.statusCode() == 200) {
            return response.body();
        } // אחרת זוקרת שגיאה
        throw new RuntimeException("Yahoo Finance API error: HTTP " + response.statusCode());
    }


    private String getString(JsonObject obj, String key, String def) {
        JsonElement el = obj.get(key);
        return (el != null && !el.isJsonNull()) ? el.getAsString() : def;
    }

    private double getDouble(JsonObject obj, String key, double def) {
        JsonElement el = obj.get(key);
        return (el != null && !el.isJsonNull()) ? el.getAsDouble() : def;
    }

    private long getLong(JsonObject obj, String key, long def) {
        JsonElement el = obj.get(key);
        return (el != null && !el.isJsonNull()) ? el.getAsLong() : def;
    }

    private JsonObject getObject(JsonObject obj, String key) {
        JsonElement el = obj.get(key);
        return (el != null && el.isJsonObject()) ? el.getAsJsonObject() : new JsonObject();
    }

    private double parseNumericString(String value) {
        if (value == null || value.isBlank()) {
            return 0;
        }
        // ניקוי תווים לא רלוונטיים
        String normalized = value.replace("$", "")
                .replace(",", "")
                .replace("%", "")
                .trim();

        if (normalized.isEmpty() || "N/A".equalsIgnoreCase(normalized)) {
            return 0;
        }
        return Double.parseDouble(normalized);
    }

    private long parseLongNumericString(String value) {
        return Math.round(parseNumericString(value));
    }
}
