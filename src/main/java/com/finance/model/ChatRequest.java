package com.finance.model;

public class ChatRequest {
    private int userId;
    private String prompt;

    public ChatRequest() {}

    public ChatRequest(int userId, String prompt) {
        this.userId = userId;
        this.prompt = prompt;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }
}