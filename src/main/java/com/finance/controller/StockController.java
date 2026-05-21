package com.finance.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.finance.service.StockService;

@RestController
@RequestMapping("/api/stocks")
@CrossOrigin(origins = "*")
public class StockController {

    @Autowired
    private StockService stockService;

    @GetMapping("/{symbol}/history")
    public ResponseEntity<?> getHistoricalData(@PathVariable String symbol, @RequestParam(defaultValue = "1mo") String range) {
        StockService.HistoricalStockData data = stockService.fetchHistoricalStockData(symbol, range);
        if (data != null) {
            return ResponseEntity.ok(data);
        }
        return ResponseEntity.badRequest().body("Failed to fetch historical data for " + symbol);
    }
}
