package com.finance.controller;

import com.finance.model.entity.Investment;
import com.finance.model.entity.UserEntity;
import com.finance.repository.InvestmentRepository;
import com.finance.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/investments")
@CrossOrigin(origins = "*")
public class InvestmentController {

    @Autowired
    private InvestmentRepository investmentRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    public ResponseEntity<?> createInvestment(@RequestBody Map<String, Object> payload) {
        try {
            Long userId = Long.valueOf(payload.get("userId").toString());
            Optional<UserEntity> userOpt = userRepository.findById(userId);
            if (!userOpt.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "User not found"));
            }

            Investment investment = new Investment();
            investment.setUser(userOpt.get());
            investment.setAssetName((String) payload.getOrDefault("name", ""));
            investment.setInvestmentType((String) payload.getOrDefault("type", "STOCK"));
            investment.setQuantity(new BigDecimal(payload.getOrDefault("quantity", "0").toString()));
            investment.setPurchasePrice(new BigDecimal(payload.getOrDefault("purchasePrice", "0").toString()));
            investment.setCurrentPrice(new BigDecimal(payload.getOrDefault("currentPrice", "0").toString()));
            investment.setTotalInvested(investment.getPurchasePrice().multiply(investment.getQuantity()));
            investment.setAssetClass((String) payload.getOrDefault("assetClass", "EQUITY"));
            investment.setCurrency((String) payload.getOrDefault("currency", "USD"));
            
            String purchaseDateStr = (String) payload.get("purchaseDate");
            if (purchaseDateStr != null) {
                if (purchaseDateStr.contains("T")) {
                    purchaseDateStr = purchaseDateStr.split("T")[0];
                }
                investment.setPurchaseDate(LocalDate.parse(purchaseDateStr));
            } else {
                investment.setPurchaseDate(LocalDate.now());
            }

            Investment saved = investmentRepository.save(investment);
            return new ResponseEntity<>(saved, HttpStatus.CREATED);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserInvestments(@PathVariable Long userId) {
        try {
            List<Investment> investments = investmentRepository.findByUser_UserIdOrderByCreatedAtDesc(userId);
            return ResponseEntity.ok(investments);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getInvestmentById(@PathVariable Long id) {
        return investmentRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteInvestment(@PathVariable Long id) {
        try {
            investmentRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }
}
