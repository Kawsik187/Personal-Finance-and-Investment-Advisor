package com.finance.model;

import java.time.LocalDate;

public class Asset {
    private int assetId;
    private int userId;
    private String assetName;
    private String assetType;
    private double value;
    private double changeRate;
    private LocalDate purchaseDate;
    private String currency;

    public Asset() {}

    public Asset(int assetId, int userId, String assetName, String assetType, double value, double changeRate, LocalDate purchaseDate, String currency) {
        this.assetId = assetId;
        this.userId = userId;
        this.assetName = assetName;
        this.assetType = assetType;
        this.value = value;
        this.changeRate = changeRate;
        this.purchaseDate = purchaseDate;
        this.currency = currency;
    }

    public int getAssetId() { return assetId; }
    public void setAssetId(int assetId) { this.assetId = assetId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getAssetName() { return assetName; }
    public void setAssetName(String assetName) { this.assetName = assetName; }

    public String getAssetType() { return assetType; }
    public void setAssetType(String assetType) { this.assetType = assetType; }

    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }

    public double getChangeRate() { return changeRate; }
    public void setChangeRate(double changeRate) { this.changeRate = changeRate; }

    public LocalDate getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(LocalDate purchaseDate) { this.purchaseDate = purchaseDate; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
}
