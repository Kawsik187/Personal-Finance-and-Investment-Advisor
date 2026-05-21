package com.finance.model;

import java.time.LocalDate;

public class Insight {
    private int insightId;
    private int userId;
    private String insightType;
    private String message;
    private String actionItem;
    private LocalDate dateGenerated;
    private boolean isRead;

    public Insight() {}

    public Insight(int insightId, int userId, String insightType, String message, String actionItem, LocalDate dateGenerated, boolean isRead) {
        this.insightId = insightId;
        this.userId = userId;
        this.insightType = insightType;
        this.message = message;
        this.actionItem = actionItem;
        this.dateGenerated = dateGenerated;
        this.isRead = isRead;
    }

    // Getters and Setters
    public int getInsightId() { return insightId; }
    public void setInsightId(int insightId) { this.insightId = insightId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getInsightType() { return insightType; }
    public void setInsightType(String insightType) { this.insightType = insightType; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getActionItem() { return actionItem; }
    public void setActionItem(String actionItem) { this.actionItem = actionItem; }

    public LocalDate getDateGenerated() { return dateGenerated; }
    public void setDateGenerated(LocalDate dateGenerated) { this.dateGenerated = dateGenerated; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean isRead) { this.isRead = isRead; }
}
