package model;

// מחלקת חיפוש רשומות
public class SearchRecord {
    
    // משתנים 
    // תעודת זהות
    private int id;
    // תאריך חיפוש 
    private String searchDate;
    // טקסט חיפוש
    private String searchText;
    // סמל מניה
    private String stockSymbol;
    // שם החברה
    private String companyName;
    // מחיר מניה
    private double price;

    // בנאי ריק 
    public SearchRecord() {}

    // בנאי ברירת מחדל מאתחל
    public SearchRecord(String searchText, String stockSymbol, String companyName, double price) {
        this.searchText = searchText;
        this.stockSymbol = stockSymbol;
        this.companyName = companyName;
        this.price = price;
    }

    // get-ו set מתודות
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getSearchDate() { return searchDate; }
    public void setSearchDate(String searchDate) { this.searchDate = searchDate; }

    public String getSearchText() { return searchText; }
    public void setSearchText(String searchText) { this.searchText = searchText; }

    public String getStockSymbol() { return stockSymbol; }
    public void setStockSymbol(String stockSymbol) { this.stockSymbol = stockSymbol; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
}
