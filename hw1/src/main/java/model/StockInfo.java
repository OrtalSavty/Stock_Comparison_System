package model;

//  מחלקת מידע נוסף על מניה 
public class StockInfo {

    // משתנים
    // סמל
    private String symbol;
    // שם חברה
    private String companyName;
    // מחיר נוכחי
    private double currentPrice;
    // שינוי
    private double change;
    // שינוי באחוזים
    private double changePercent;
    // שיווי השוק 
    private long marketCap;

    // בנאי ברירת מחדל ריק 
    public StockInfo() {}

    // get-ו set מתודות
    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public double getCurrentPrice() { return currentPrice; }
    public void setCurrentPrice(double currentPrice) { this.currentPrice = currentPrice; }

    public double getChange() { return change; }
    public void setChange(double change) { this.change = change; }

    public double getChangePercent() { return changePercent; }
    public void setChangePercent(double changePercent) { this.changePercent = changePercent; }

    public long getMarketCap() { return marketCap; }
    public void setMarketCap(long marketCap) { this.marketCap = marketCap; }
}
