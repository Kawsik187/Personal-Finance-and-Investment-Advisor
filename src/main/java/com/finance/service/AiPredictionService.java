package com.finance.service;

import com.finance.dao.AccountDAO;
import com.finance.dao.AssetDAO;
import com.finance.model.Account;
import com.finance.model.Asset;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AiPredictionService {

    private final AccountDAO accountDAO;
    private final AssetDAO assetDAO;

    @Autowired
    public AiPredictionService(AccountDAO accountDAO, AssetDAO assetDAO) {
        this.accountDAO = accountDAO;
        this.assetDAO = assetDAO;
    }

    /**
     * Innovate: Net Worth Prediction Engine
     * Projects the user's net worth over the next 10 years assuming a conservative 6% annual asset growth
     * and estimating compound savings based on current liquidity balance.
     */
    public List<Map<String, Object>> predictNetWorth(int userId) {
        List<Map<String, Object>> projections = new ArrayList<>();
        try {
            List<Account> accounts = accountDAO.getAccountsByUserId(userId);
            List<Asset> assets = assetDAO.getAssetsByUserId(userId);

            double currentCash = accounts.stream().mapToDouble(Account::getBalance).sum();
            double currentAssets = assets.stream().mapToDouble(Asset::getValue).sum();
            double totalNetWorth = currentCash + currentAssets;

            // Simple ML placeholder formula for compound growth
            double assumedAnnualGrowthRate = 0.06; // 6% compounding growth
            double assumedAnnualSavingsAddition = currentCash * 0.10; // Assume 10% cash savings injected yearly

            int currentYear = java.time.Year.now().getValue();

            for (int i = 0; i <= 10; i++) {
                Map<String, Object> yearlyData = new HashMap<>();
                yearlyData.put("year", currentYear + i);
                
                if (i == 0) {
                    yearlyData.put("predictedNetWorth", Math.round(totalNetWorth));
                } else {
                    totalNetWorth = (totalNetWorth + assumedAnnualSavingsAddition) * (1 + assumedAnnualGrowthRate);
                    yearlyData.put("predictedNetWorth", Math.round(totalNetWorth));
                }
                projections.add(yearlyData);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return projections;
    }
}
