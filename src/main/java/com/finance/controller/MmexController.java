package com.finance.controller;

import com.finance.dao.*;
import com.finance.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mmex")
@CrossOrigin(origins = "*") // Allows React frontend to access API
public class MmexController {

    private final AccountDAO accountDAO;
    private final CategoryDAO categoryDAO;
    private final PayeeDAO payeeDAO;
    private final AssetDAO assetDAO;
    private final ScheduledTransactionDAO scheduledTransactionDAO;
    private final AttachmentDAO attachmentDAO;
    private final MmexTransactionDAO mmexTransactionDAO;
    private final com.finance.service.GeminiChatService geminiChatService;
    private final com.finance.service.AiPredictionService aiPredictionService;
    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    @Autowired
    public MmexController(AccountDAO accountDAO, CategoryDAO categoryDAO, PayeeDAO payeeDAO,
                          AssetDAO assetDAO, ScheduledTransactionDAO scheduledTransactionDAO, AttachmentDAO attachmentDAO, MmexTransactionDAO mmexTransactionDAO, com.finance.service.GeminiChatService geminiChatService, com.finance.service.AiPredictionService aiPredictionService, org.springframework.jdbc.core.JdbcTemplate jdbcTemplate) {
        this.accountDAO = accountDAO;
        this.categoryDAO = categoryDAO;
        this.payeeDAO = payeeDAO;
        this.assetDAO = assetDAO;
        this.scheduledTransactionDAO = scheduledTransactionDAO;
        this.attachmentDAO = attachmentDAO;
        this.mmexTransactionDAO = mmexTransactionDAO;
        this.geminiChatService = geminiChatService;
        this.aiPredictionService = aiPredictionService;
        this.jdbcTemplate = jdbcTemplate;
    }

    // Accounts
    @GetMapping("/accounts")
    public ResponseEntity<?> getAccounts(@RequestParam int userId) {
        try {
            List<Account> accounts = accountDAO.getAccountsByUserId(userId);
            return ResponseEntity.ok(accounts);
        } catch (SQLException e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/accounts")
    public ResponseEntity<?> addAccount(@RequestBody Account account) {
        try {
            boolean success = accountDAO.addAccount(account);
            return success ? ResponseEntity.ok(Map.of("message", "Account added")) : ResponseEntity.badRequest().body(Map.of("error", "Failed to add account"));
        } catch (SQLException e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    // Categories
    @GetMapping("/categories")
    public ResponseEntity<?> getCategories(@RequestParam int userId) {
        try {
            List<Category> categories = categoryDAO.getCategoriesByUserId(userId);
            return ResponseEntity.ok(categories);
        } catch (SQLException e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/categories")
    public ResponseEntity<?> addCategory(@RequestBody Category category) {
        try {
            boolean success = categoryDAO.addCategory(category);
            return success ? ResponseEntity.ok(Map.of("message", "Category added")) : ResponseEntity.badRequest().body(Map.of("error", "Failed to add category"));
        } catch (SQLException e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    // Payees
    @GetMapping("/payees")
    public ResponseEntity<?> getPayees(@RequestParam int userId) {
        try {
            List<Payee> payees = payeeDAO.getPayeesByUserId(userId);
            return ResponseEntity.ok(payees);
        } catch (SQLException e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/payees")
    public ResponseEntity<?> addPayee(@RequestBody Payee payee) {
        try {
            boolean success = payeeDAO.addPayee(payee);
            return success ? ResponseEntity.ok(Map.of("message", "Payee added")) : ResponseEntity.badRequest().body(Map.of("error", "Failed to add payee"));
        } catch (SQLException e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    // Assets
    @GetMapping("/assets")
    public ResponseEntity<?> getAssets(@RequestParam int userId) {
        try {
            List<Asset> assets = assetDAO.getAssetsByUserId(userId);
            return ResponseEntity.ok(assets);
        } catch (SQLException e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/assets")
    public ResponseEntity<?> addAsset(@RequestBody Asset asset) {
        try {
            boolean success = assetDAO.addAsset(asset);
            return success ? ResponseEntity.ok(Map.of("message", "Asset added")) : ResponseEntity.badRequest().body(Map.of("error", "Failed to add asset"));
        } catch (SQLException e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    // Scheduled Transactions
    @GetMapping("/scheduled-transactions")
    public ResponseEntity<?> getScheduledTransactions(@RequestParam int userId) {
        try {
            List<ScheduledTransaction> ts = scheduledTransactionDAO.getScheduledTransactionsByUserId(userId);
            return ResponseEntity.ok(ts);
        } catch (SQLException e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/scheduled-transactions")
    public ResponseEntity<?> addScheduledTransaction(@RequestBody ScheduledTransaction ts) {
        try {
            boolean success = scheduledTransactionDAO.addScheduledTransaction(ts);
            return success ? ResponseEntity.ok(Map.of("message", "Scheduled Transaction added")) : ResponseEntity.badRequest().body(Map.of("error", "Failed to add scheduled transaction"));
        } catch (SQLException e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }
    // Transactions
    @GetMapping("/transactions")
    public ResponseEntity<?> getTransactions(@RequestParam int userId) {
        try {
            List<MmexTransaction> txs = mmexTransactionDAO.getTransactionsByUserId(userId);
            return ResponseEntity.ok(txs);
        } catch (SQLException e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/transactions")
    public ResponseEntity<?> addTransaction(@RequestBody MmexTransaction tx) {
        try {
            boolean success = mmexTransactionDAO.addTransaction(tx);
            return success ? ResponseEntity.ok(Map.of("message", "Transaction added")) : ResponseEntity.badRequest().body(Map.of("error", "Failed to add transaction"));
        } catch (SQLException e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    // AI Advisor
    @PostMapping("/ai-advisor")
    public ResponseEntity<?> askAiAdvisor(@RequestBody com.finance.model.ChatRequest request) {
        try {
            int userId = request.getUserId() != 0 ? request.getUserId() : 1;
            String response = geminiChatService.getAiResponse(userId, request.getPrompt());
            return ResponseEntity.ok(Map.of("reply", response));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "AI Service Error: " + e.getMessage()));
        }
    }

    // AI Prediction Engine
    @GetMapping("/predict-net-worth")
    public ResponseEntity<?> getNetWorthPrediction(@RequestParam int userId) {
        try {
            List<Map<String, Object>> predictions = aiPredictionService.predictNetWorth(userId);
            return ResponseEntity.ok(predictions);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    // Universal Edit / Delete Endpoints
    @DeleteMapping("/{module}/{id}")
    public ResponseEntity<?> deleteRecord(@PathVariable String module, @PathVariable int id) {
        String[] meta = getTableMeta(module);
        if (meta == null) return ResponseEntity.badRequest().body(Map.of("error","Unknown module"));
        try {
            jdbcTemplate.update("DELETE FROM " + meta[0] + " WHERE " + meta[1] + " = ?", id);
            return ResponseEntity.ok(Map.of("message", "Deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{module}/{id}")
    public ResponseEntity<?> updateRecord(@PathVariable String module, @PathVariable int id, @RequestBody Map<String, Object> payload) {
        String[] meta = getTableMeta(module);
        if (meta == null) return ResponseEntity.badRequest().body(Map.of("error","Unknown module"));
        
        try {
            payload.remove(meta[1]);
            payload.remove(camelToSnake(meta[1]));
            
            StringBuilder sql = new StringBuilder("UPDATE " + meta[0] + " SET ");
            java.util.List<Object> args = new java.util.ArrayList<>();
            for (Map.Entry<String, Object> entry : payload.entrySet()) {
                 sql.append(camelToSnake(entry.getKey())).append(" = ?, ");
                 args.add(entry.getValue());
            }
            if(args.isEmpty()) return ResponseEntity.ok(Map.of("message", "Nothing to update"));
            
            sql.setLength(sql.length() - 2); 
            sql.append(" WHERE ").append(meta[1]).append(" = ?");
            args.add(id);

            jdbcTemplate.update(sql.toString(), args.toArray());
            return ResponseEntity.ok(Map.of("message", "Updated successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    private String[] getTableMeta(String module) {
        switch (module) {
            case "accounts": return new String[]{"accounts", "account_id"};
            case "categories": return new String[]{"categories", "category_id"};
            case "payees": return new String[]{"payees", "payee_id"};
            case "assets": return new String[]{"assets", "asset_id"};
            case "scheduled-transactions": return new String[]{"scheduled_transactions", "schedule_id"};
            case "transactions": return new String[]{"mmex_transactions", "transaction_id"};
            default: return null;
        }
    }
    
    private String camelToSnake(String str) {
        return str.replaceAll("([a-z])([A-Z]+)", "$1_$2").toLowerCase();
    }
}
