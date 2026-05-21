package com.finance.service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

@org.springframework.stereotype.Service
public class StockService {

    private static final String API_URL = "https://query1.finance.yahoo.com/v8/finance/chart/";

    public static class StockData {
        public String symbol;
        public double price;
        public double change;
        public double changePercent;
        public String currency;

        public StockData(String symbol, double price, double change, double changePercent, String currency) {
            this.symbol = symbol;
            this.price = price;
            this.change = change;
            this.changePercent = changePercent;
            this.currency = currency;
        }
    }

    public static class HistoricalStockData {
        public String symbol;
        public List<Long> timestamps;
        public List<Double> closePrices;

        public HistoricalStockData(String symbol, List<Long> timestamps, List<Double> closePrices) {
            this.symbol = symbol;
            this.timestamps = timestamps;
            this.closePrices = closePrices;
        }
    }

    public List<StockData> getBestStocks() {
        List<StockData> stocks = new ArrayList<>();
        String[] symbols = { "RELIANCE.NS", "TCS.NS", "HDFCBANK.NS", "INFY.NS", "ICICIBANK.NS", "SBIN.NS",
                "BHARTIARTL.NS", "ITC.NS" };

        for (String symbol : symbols) {
            StockData data = fetchStockData(symbol);
            if (data != null) {
                stocks.add(data);
            }
        }
        return stocks;
    }

    public StockData fetchStockData(String symbol) {
        try {
            URL url = new URL(API_URL + symbol + "?interval=1d&range=1d");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", "Mozilla/5.0"); // Important for Yahoo

            if (conn.getResponseCode() != 200) {
                System.err.println("Failed to fetch data for " + symbol + ": Code " + conn.getResponseCode());
                return null;
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            return parseJson(symbol, response.toString());
        } catch (Exception e) {
            System.err.println("Error fetching stock " + symbol + ": " + e.getMessage());
            return null;
        }
    }

    private StockData parseJson(String symbol, String json) {
        try {
            Gson gson = new Gson();
            JsonObject root = gson.fromJson(json, JsonObject.class);
            JsonObject chart = root.getAsJsonObject("chart");
            JsonArray result = chart.getAsJsonArray("result");

            if (result == null || result.size() == 0)
                return null;

            JsonObject meta = result.get(0).getAsJsonObject().getAsJsonObject("meta");
            double price = meta.get("regularMarketPrice").getAsDouble();
            double prevClose = meta.get("chartPreviousClose").getAsDouble();
            String currency = meta.get("currency").getAsString();

            double change = price - prevClose;
            double changePercent = (change / prevClose) * 100;

            return new StockData(symbol, price, change, changePercent, currency);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public HistoricalStockData fetchHistoricalStockData(String symbol, String range) {
        try {
            // Yahoo defaults: valid ranges include 1d, 5d, 1mo, 3mo, 6mo, 1y, 2y, 5y, 10y, ytd, max
            String urlRange = range != null && !range.isEmpty() ? range : "1mo";
            URL url = new URL(API_URL + symbol + "?interval=1d&range=" + urlRange);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");

            if (conn.getResponseCode() != 200) {
                System.err.println("Failed to fetch historical data for " + symbol + ": Code " + conn.getResponseCode());
                return null;
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            Gson gson = new Gson();
            JsonObject root = gson.fromJson(response.toString(), JsonObject.class);
            JsonObject chart = root.getAsJsonObject("chart");
            JsonArray result = chart.getAsJsonArray("result");

            if (result == null || result.size() == 0) return null;

            JsonObject resultObj = result.get(0).getAsJsonObject();
            JsonArray timestampArray = resultObj.getAsJsonArray("timestamp");
            
            JsonObject indicators = resultObj.getAsJsonObject("indicators");
            JsonArray quoteArray = indicators.getAsJsonArray("quote");
            JsonObject quoteObj = quoteArray.get(0).getAsJsonObject();
            JsonArray closeArray = quoteObj.getAsJsonArray("close");

            List<Long> timestamps = new ArrayList<>();
            List<Double> closePrices = new ArrayList<>();

            if (timestampArray != null && closeArray != null) {
                for (int i = 0; i < timestampArray.size(); i++) {
                    if (!closeArray.get(i).isJsonNull()) {
                        timestamps.add(timestampArray.get(i).getAsLong());
                        closePrices.add(closeArray.get(i).getAsDouble());
                    }
                }
            }

            return new HistoricalStockData(symbol, timestamps, closePrices);
        } catch (Exception e) {
            System.err.println("Error fetching historical stock " + symbol + ": " + e.getMessage());
            return null;
        }
    }
}
