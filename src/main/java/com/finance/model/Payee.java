package com.finance.model;

public class Payee {
    private int payeeId;
    private int userId;
    private String name;
    private String notes;

    public Payee() {}

    public Payee(int payeeId, int userId, String name, String notes) {
        this.payeeId = payeeId;
        this.userId = userId;
        this.name = name;
        this.notes = notes;
    }

    public int getPayeeId() { return payeeId; }
    public void setPayeeId(int payeeId) { this.payeeId = payeeId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
