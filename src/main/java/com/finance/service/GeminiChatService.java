package com.finance.service;

import com.finance.dao.AccountDAO;
import com.finance.dao.MmexTransactionDAO;
import com.finance.model.Account;
import com.finance.model.MmexTransaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class GeminiChatService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    private final RestTemplate restTemplate;
    private final AccountDAO accountDAO;
    private final MmexTransactionDAO transactionDAO;

    @Autowired
    public GeminiChatService(AccountDAO accountDAO, MmexTransactionDAO transactionDAO) {
        this.restTemplate = new RestTemplate();
        this.accountDAO = accountDAO;
        this.transactionDAO = transactionDAO;
    }

    public String getAiResponse(int userId, String userPrompt) {
        if (apiKey == null || apiKey.isEmpty() || apiKey.equals("YOUR_API_KEY_HERE")) {
            return "Please configure your Gemini API Key in application.properties to enable the AI Advisor.";
        }

        try {
            // Build Context Data
            List<Account> accounts = accountDAO.getAccountsByUserId(userId);
            List<MmexTransaction> txs = transactionDAO.getTransactionsByUserId(userId);
            
            // Generate a summary (limit transactions to save prompt tokens)
            String accountSummary = accounts.stream()
                .map(a -> a.getAccountName() + " (" + a.getAccountType() + ", Bank: " + (a.getBankName() != null ? a.getBankName() : "N/A") + "): " + a.getCurrency() + " " + a.getBalance())
                .collect(Collectors.joining(", "));
                
            String txSummary = txs.stream().limit(20) // send only last 20
                .map(t -> t.getDate() + " | " + t.getType() + " | amount: " + t.getAmount() + " " + (t.getCurrency() != null ? t.getCurrency() : ""))
                .collect(Collectors.joining("\n"));

            String systemContext = "You are a professional Financial Planner and Investment Advisor AI for an advanced FinTech platform. " +
                "Be concise, insightful, and act as a financial expert providing personalized advice. Start by briefly addressing their current context if relevant. " +
                "\n\nHere is the user's current live financial context from the database:\n" +
                "Accounts: " + (accountSummary.isEmpty() ? "None" : accountSummary) + "\n" +
                "Recent Transactions:\n" + (txSummary.isEmpty() ? "None" : txSummary) + "\n\n" +
                "Please answer the user's query: ";

            String fullUrl = apiUrl + "?key=" + apiKey;

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Build Gemini Request Payload
            Map<String, Object> requestBody = new HashMap<>();
            
            Map<String, Object> part = new HashMap<>();
            part.put("text", systemContext + "\nUser: " + userPrompt);

            Map<String, Object> contentList = new HashMap<>();
            contentList.put("parts", new Object[]{part});

            requestBody.put("contents", new Object[]{contentList});

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(fullUrl, entity, Map.class);

            // Parse response
            if (response.getBody() != null && response.getBody().containsKey("candidates")) {
                List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.getBody().get("candidates");
                if (!candidates.isEmpty()) {
                    Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
                    if (content != null && content.containsKey("parts")) {
                        List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
                        if (!parts.isEmpty()) {
                            return (String) parts.get(0).get("text");
                        }
                    }
                }
            }
            return "Could not parse a valid response from the AI.";

        } catch (Exception e) {
            e.printStackTrace();
            return "Error communicating with AI: " + e.getMessage();
        }
    }
}
