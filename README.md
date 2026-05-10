# Stock Comparison System

A Java/Tomcat web application for searching, comparing, and tracking stocks using live data from Yahoo Finance. Search results and comparisons are persisted locally in SQLite.

## Tech Stack

| Component | Technology |
|---|---|
| Server | Java 21 + Apache Tomcat 10.x |
| Servlets | javax.servlet 4.0 |
| External data | Yahoo Finance via RapidAPI |
| Database | SQLite (sqlite-jdbc) |
| JSON | Gson |
| Build | Maven (WAR packaging) |
| Frontend | HTML + CSS + JavaScript (fetch API) |

## Prerequisites

- JDK 21
- Apache Maven
- Apache Tomcat 10.x
- RapidAPI account with access to the `yahoo-finance15` API (by Sparior)

## Setup

**1. Add your API key**

Open `src/main/java/external/YahooFinanceClient.java` and replace:
```java
private static final String API_KEY = "YOUR_API_KEY_HERE";
```

**2. Build**

```bash
cd hw1
mvn package
```

This produces `target/hw1.war`.

**3. Deploy**

Copy `hw1.war` into Tomcat's `webapps/` directory, then start Tomcat:
```bash
# Linux/Mac
bin/startup.sh

# Windows
bin\startup.bat
```

**4. Open the app**

```
http://localhost:8080/hw1/index.html
```

The SQLite database (`stocks_history.db`) is created automatically on the first request.

## API Endpoints

| Endpoint | Example |
|---|---|
| `GET /api/search?q=` | `/api/search?q=Apple` |
| `GET /api/stock?symbol=` | `/api/stock?symbol=AAPL` |
| `GET /api/compare?symbols=` | `/api/compare?symbols=AAPL,MSFT` |
| `GET /api/history` | `/api/history` |

## Project Structure

```
hw1/
├── pom.xml
└── src/main/
    ├── java/
    │   ├── model/          # StockInfo, SearchRecord
    │   ├── data/           # DatabaseManager (Singleton), SearchHistoryDAO
    │   ├── external/       # YahooFinanceClient
    │   ├── service/        # StockService, HistoryService
    │   └── presentation/   # SearchServlet, StockServlet, CompareServlet, HistoryServlet
    └── webapp/
        ├── index.html
        └── WEB-INF/web.xml
```

## Common Issues

| Error | Fix |
|---|---|
| `ClassNotFoundException: org.xerial.sqlite` | Ensure `sqlite-jdbc` in `pom.xml` has no `<scope>provided</scope>` |
| HTTP 403 from Yahoo Finance | Verify your RapidAPI key in `YahooFinanceClient.java` |
| HTTP 404 on API endpoints | Check that servlet names match exactly in `web.xml` |
| `NullPointerException` on `getConnection()` | Check Tomcat logs; the DB path may not be writable |
| `NoSuchMethodError` / `IncompatibleClassChange` | Ensure `javax.servlet-api` is `<scope>provided</scope>` |
