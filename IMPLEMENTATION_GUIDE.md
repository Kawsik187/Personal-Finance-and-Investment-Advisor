# Implementation Guide
## Personal Finance & AI Investment Advisor Platform

---

## Project Structure

```
finance-advisor/
├── src/main/java/com/finance/
│   ├── FinanceApplication.java (Main Spring Boot Application)
│   ├── config/
│   │   ├── SecurityConfig.java
│   │   ├── JwtConfig.java
│   │   ├── DatabaseConfig.java
│   │   └── CorsConfig.java
│   ├── model/
│   │   ├── entity/ (JPA Entities)
│   │   │   ├── UserEntity.java
│   │   │   ├── TransactionEntity.java
│   │   │   ├── BudgetEntity.java
│   │   │   ├── Portfolio.java
│   │   │   ├── Holding.java
│   │   │   └── ...
│   │   └── dto/ (Data Transfer Objects)
│   │       ├── request/
│   │       │   ├── UserRegistrationRequest.java
│   │       │   ├── TransactionRequest.java
│   │       │   └── ...
│   │       └── response/
│   │           ├── ApiResponse.java
│   │           ├── UserResponse.java
│   │           └── ...
│   ├── repository/ (Spring Data JPA Repositories)
│   │   ├── UserRepository.java
│   │   ├── TransactionRepository.java
│   │   ├── BudgetRepository.java
│   │   └── ...
│   ├── service/
│   │   ├── UserService.java
│   │   ├── TransactionService.java
│   │   ├── BudgetService.java
│   │   ├── InvestmentService.java
│   │   ├── AIService.java
│   │   └── ...
│   ├── controller/ (REST API Controllers)
│   │   ├── AuthController.java
│   │   ├── TransactionController.java
│   │   ├── BudgetController.java
│   │   ├── PortfolioController.java
│   │   ├── AIController.java
│   │   └── ...
│   ├── security/
│   │   ├── JwtTokenProvider.java
│   │   ├── JwtAuthenticationFilter.java
│   │   └── CustomUserDetailsService.java
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java
│   │   ├── ResourceNotFoundException.java
│   │   ├── ValidationException.java
│   │   └── ...
│   ├── util/
│   │   ├── FinancialCalculator.java
│   │   ├── DateUtil.java
│   │   └── ...
│   └── ai/
│       ├── ExpensePredictionModel.java
│       ├── FraudDetectionModel.java
│       ├── CashflowForecastModel.java
│       └── InvestmentRecommendationEngine.java
├── src/main/resources/
│   ├── application.properties
│   ├── application-dev.properties
│   ├── application-prod.properties
│   └── DatabaseSchema.sql
└── pom.xml
```

---

## Key Dependencies (pom.xml)

```xml
<!-- Spring Boot 3.2.2 -->
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.2.2</version>
</parent>

<dependencies>
    <!-- Web & REST API -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <!-- JPA & PostgreSQL -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
    </dependency>
    
    <!-- Security & JWT -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-api</artifactId>
        <version>0.11.5</version>
    </dependency>
    
    <!-- Validation -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    
    <!-- Lombok (Reduce Boilerplate) -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
    
    <!-- JSON Processing -->
    <dependency>
        <groupId>com.fasterxml.jackson.core</groupId>
        <artifactId>jackson-databind</artifactId>
    </dependency>
    
    <!-- Hypersistence Utils (JSON Support) -->
    <dependency>
        <groupId>io.hypersistence</groupId>
        <artifactId>hypersistence-utils-hibernate-60</artifactId>
        <version>3.5.1</version>
    </dependency>
    
    <!-- Apache Commons Math (Financial Calculations) -->
    <dependency>
        <groupId>org.apache.commons</groupId>
        <artifactId>commons-math3</artifactId>
        <version>3.6.1</version>
    </dependency>
    
    <!-- ML Libraries -->
    <dependency>
        <groupId>org.deeplearning4j</groupId>
        <artifactId>deeplearning4j-core</artifactId>
        <version>1.0.0-M2.1</version>
    </dependency>
    
    <!-- Redis Cache -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-redis</artifactId>
    </dependency>
    
    <!-- Monitoring & Metrics -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>
    
    <!-- Testing -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

---

## Configuration Files

### application.properties

```properties
# Application Name
spring.application.name=finance-advisor

# Server Configuration
server.port=8080
server.servlet.context-path=/api/v1

# Database Configuration (PostgreSQL)
spring.datasource.url=jdbc:postgresql://localhost:5432/finance_db
spring.datasource.username=postgres
spring.datasource.password=your_password
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA Configuration
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.jdbc.batch_size=20
spring.jpa.properties.hibernate.order_inserts=true
spring.jpa.properties.hibernate.order_updates=true

# Connection Pool (HikariCP)
spring.datasource.hikari.maximum-pool-size=10
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=20000

# JWT Configuration
jwt.secret=your-256-bit-secret-key-here-change-in-production
jwt.expiration=3600000
jwt.refresh-expiration=86400000

# Redis Configuration
spring.redis.host=localhost
spring.redis.port=6379
spring.cache.type=redis
spring.cache.redis.time-to-live=600000

# File Upload
spring.servlet.multipart.enabled=true
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB

# Logging
logging.level.root=INFO
logging.level.com.finance=DEBUG
logging.file.name=logs/finance-advisor.log

# Actuator Endpoints
management.endpoints.web.exposure.include=health,info,metrics
management.endpoint.health.show-details=always

# API Documentation (Swagger/OpenAPI)
springdoc.api-docs.path=/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
```

---

## Example Implementations

### 1. Repository Layer

**UserRepository.java**
```java
package com.finance.repository;

import com.finance.model.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {
    
    Optional<UserEntity> findByEmail(String email);
    
    boolean existsByEmail(String email);
    
    Optional<UserEntity> findByEmailAndIsActive(String email, Boolean isActive);
    
    @Query("SELECT u FROM UserEntity u LEFT JOIN FETCH u.profile WHERE u.userId = :userId")
    Optional<UserEntity> findByIdWithProfile(Long userId);
}
```

**TransactionRepository.java**
```java
package com.finance.repository;

import com.finance.model.TransactionEntity;
import com.finance.model.TransactionEntity.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<TransactionEntity, Long> {
    
    Page<TransactionEntity> findByUserUserId(Long userId, Pageable pageable);
    
    List<TransactionEntity> findByUserUserIdAndTransactionDateBetween(
        Long userId, LocalDateTime startDate, LocalDateTime endDate);
    
    List<TransactionEntity> findByUserUserIdAndTransactionType(
        Long userId, TransactionType type);
    
    @Query("SELECT t FROM TransactionEntity t WHERE t.user.userId = :userId " +
           "AND t.transactionDate >= :startDate AND t.transactionDate <= :endDate " +
           "AND t.transactionType = :type")
    List<TransactionEntity> findTransactionsByUserAndDateRangeAndType(
        @Param("userId") Long userId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        @Param("type") TransactionType type);
    
    @Query("SELECT SUM(t.amount) FROM TransactionEntity t WHERE t.user.userId = :userId " +
           "AND t.transactionType = :type AND t.transactionDate >= :startDate " +
           "AND t.transactionDate <= :endDate")
    BigDecimal sumAmountByUserAndTypeAndDateRange(
        @Param("userId") Long userId,
        @Param("type") TransactionType type,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT t.category, SUM(t.amount) FROM TransactionEntity t " +
           "WHERE t.user.userId = :userId AND t.transactionType = 'EXPENSE' " +
           "AND t.transactionDate >= :startDate AND t.transactionDate <= :endDate " +
           "GROUP BY t.category ORDER BY SUM(t.amount) DESC")
    List<Object[]> findExpensesByCategory(
        @Param("userId") Long userId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate);
}
```

---

### 2. Service Layer

**UserService.java**
```java
package com.finance.service;

import com.finance.dto.request.UserRegistrationRequest;
import com.finance.dto.response.UserResponse;
import com.finance.exception.ResourceNotFoundException;
import com.finance.exception.ValidationException;
import com.finance.model.UserEntity;
import com.finance.model.UserProfile;
import com.finance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Transactional
    public UserResponse registerUser(UserRegistrationRequest request) {
        log.info("Registering new user with email: {}", request.getEmail());
        
        // Validate email doesn't exist
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ValidationException("Email already registered");
        }
        
        // Create user entity
        UserEntity user = UserEntity.builder()
            .email(request.getEmail())
            .passwordHash(passwordEncoder.encode(request.getPassword()))
            .firstName(request.getFirstName())
            .lastName(request.getLastName())
            .mobile(request.getMobile())
            .dateOfBirth(request.getDateOfBirth())
            .countryCode(request.getCountryCode())
            .currency(request.getCurrency())
            .isActive(true)
            .isVerified(false)
            .build();
        
        // Create user profile
        UserProfile profile = UserProfile.builder()
            .user(user)
            .dependents(0)
            .build();
        
        user.setProfile(profile);
        
        // Save user
        UserEntity savedUser = userRepository.save(user);
        
        log.info("User registered successfully with ID: {}", savedUser.getUserId());
        
        return mapToResponse(savedUser);
    }
    
    @Transactional(readOnly = true)
    public UserResponse getUserProfile(Long userId) {
        UserEntity user = userRepository.findByIdWithProfile(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        return mapToResponse(user);
    }
    
    @Transactional
    public void updateLastLogin(String email) {
        userRepository.findByEmail(email).ifPresent(user -> {
            user.setLastLoginAt(LocalDateTime.now());
            userRepository.save(user);
        });
    }
    
    private UserResponse mapToResponse(UserEntity user) {
        return UserResponse.builder()
            .userId(user.getUserId())
            .email(user.getEmail())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .mobile(user.getMobile())
            .isVerified(user.getIsVerified())
            .profilePictureUrl(user.getProfilePictureUrl())
            .createdAt(user.getCreatedAt())
            .build();
    }
}
```

**TransactionService.java**
```java
package com.finance.service;

import com.finance.dto.request.TransactionRequest;
import com.finance.dto.response.TransactionResponse;
import com.finance.dto.response.TransactionSummary;
import com.finance.exception.ResourceNotFoundException;
import com.finance.model.TransactionEntity;
import com.finance.model.TransactionEntity.TransactionType;
import com.finance.model.UserEntity;
import com.finance.repository.TransactionRepository;
import com.finance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {
    
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final AICategorizationService aiCategorizationService;
    
    @Transactional
    public TransactionResponse createTransaction(Long userId, TransactionRequest request) {
        log.info("Creating transaction for user: {}", userId);
        
        UserEntity user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        // AI-based categorization if category not provided
        String category = request.getCategory();
        BigDecimal confidence = BigDecimal.ZERO;
        
        if (category == null || category.isEmpty()) {
            var categorization = aiCategorizationService.categorizeTransaction(
                request.getMerchantName(), request.getDescription());
            category = categorization.getCategory();
            confidence = categorization.getConfidence();
        }
        
        TransactionEntity transaction = TransactionEntity.builder()
            .user(user)
            .transactionType(request.getTransactionType())
            .amount(request.getAmount())
            .currency(request.getCurrency())
            .category(category)
            .merchantName(request.getMerchantName())
            .description(request.getDescription())
            .transactionDate(request.getTransactionDate())
            .paymentMethod(request.getPaymentMethod())
            .tags(request.getTags())
            .notes(request.getNotes())
            .categorizationConfidence(confidence)
            .build();
        
        TransactionEntity savedTransaction = transactionRepository.save(transaction);
        
        log.info("Transaction created with ID: {}", savedTransaction.getTransactionId());
        
        return mapToResponse(savedTransaction);
    }
    
    @Transactional(readOnly = true)
    public Page<TransactionResponse> getUserTransactions(
            Long userId, int page, int size, LocalDateTime startDate, LocalDateTime endDate) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("transactionDate").descending());
        Page<TransactionEntity> transactions = transactionRepository.findByUserUserId(userId, pageable);
        
        return transactions.map(this::mapToResponse);
    }
    
    @Transactional(readOnly = true)
    public TransactionSummary getTransactionSummary(
            Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        
        BigDecimal totalIncome = transactionRepository.sumAmountByUserAndTypeAndDateRange(
            userId, TransactionType.INCOME, startDate, endDate);
        
        BigDecimal totalExpenses = transactionRepository.sumAmountByUserAndTypeAndDateRange(
            userId, TransactionType.EXPENSE, startDate, endDate);
        
        totalIncome = totalIncome != null ? totalIncome : BigDecimal.ZERO;
        totalExpenses = totalExpenses != null ? totalExpenses : BigDecimal.ZERO;
        
        return TransactionSummary.builder()
            .totalIncome(totalIncome)
            .totalExpenses(totalExpenses)
            .netCashflow(totalIncome.subtract(totalExpenses))
            .build();
    }
    
    private TransactionResponse mapToResponse(TransactionEntity transaction) {
        return TransactionResponse.builder()
            .transactionId(transaction.getTransactionId())
            .transactionType(transaction.getTransactionType())
            .amount(transaction.getAmount())
            .currency(transaction.getCurrency())
            .category(transaction.getCategory())
            .merchantName(transaction.getMerchantName())
            .description(transaction.getDescription())
            .transactionDate(transaction.getTransactionDate())
            .paymentMethod(transaction.getPaymentMethod())
            .tags(transaction.getTags())
            .categorizationConfidence(transaction.getCategorizationConfidence())
            .build();
    }
}
```

---

### 3. Controller Layer

**TransactionController.java**
```java
package com.finance.controller;

import com.finance.dto.request.TransactionRequest;
import com.finance.dto.response.ApiResponse;
import com.finance.dto.response.TransactionResponse;
import com.finance.dto.response.TransactionSummary;
import com.finance.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
@Slf4j
public class TransactionController {
    
    private final TransactionService transactionService;
    
    @PostMapping
    public ResponseEntity<ApiResponse<TransactionResponse>> createTransaction(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody TransactionRequest request) {
        
        Long userId = extractUserId(userDetails);
        TransactionResponse response = transactionService.createTransaction(userId, request);
        
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(response, "Transaction created successfully"));
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTransactions(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        Long userId = extractUserId(userDetails);
        
        // Set default dates if not provided
        if (startDate == null) {
            startDate = LocalDateTime.now().minusMonths(1);
        }
        if (endDate == null) {
            endDate = LocalDateTime.now();
        }
        
        Page<TransactionResponse> transactions = transactionService.getUserTransactions(
            userId, page, size, startDate, endDate);
        
        TransactionSummary summary = transactionService.getTransactionSummary(
            userId, startDate, endDate);
        
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("transactions", transactions.getContent());
        responseData.put("pagination", Map.of(
            "currentPage", transactions.getNumber(),
            "totalPages", transactions.getTotalPages(),
            "totalItems", transactions.getTotalElements(),
            "itemsPerPage", transactions.getSize()
        ));
        responseData.put("summary", summary);
        
        return ResponseEntity.ok(ApiResponse.success(responseData));
    }
    
    @GetMapping("/{transactionId}")
    public ResponseEntity<ApiResponse<TransactionResponse>> getTransaction(
            @PathVariable Long transactionId) {
        
        TransactionResponse response = transactionService.getTransactionById(transactionId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @PatchMapping("/{transactionId}")
    public ResponseEntity<ApiResponse<TransactionResponse>> updateTransaction(
            @PathVariable Long transactionId,
            @Valid @RequestBody TransactionRequest request) {
        
        TransactionResponse response = transactionService.updateTransaction(transactionId, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Transaction updated successfully"));
    }
    
    @DeleteMapping("/{transactionId}")
    public ResponseEntity<ApiResponse<Void>> deleteTransaction(@PathVariable Long transactionId) {
        transactionService.deleteTransaction(transactionId);
        return ResponseEntity.ok(ApiResponse.success(null, "Transaction deleted successfully"));
    }
    
    private Long extractUserId(UserDetails userDetails) {
        // Extract user ID from JWT token or custom UserDetails implementation
        // This is a placeholder - implement based on your security setup
        return 1L; // Replace with actual implementation
    }
}
```

---

### 4. DTO Classes

**ApiResponse.java** (Generic Response Wrapper)
```java
package com.finance.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    
    private Boolean success;
    private T data;
    private String message;
    private ErrorDetails error;
    private LocalDateTime timestamp;
    
    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
            .success(true)
            .data(data)
            .timestamp(LocalDateTime.now())
            .build();
    }
    
    public static <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder()
            .success(true)
            .data(data)
            .message(message)
            .timestamp(LocalDateTime.now())
            .build();
    }
    
    public static <T> ApiResponse<T> error(String message, ErrorDetails error) {
        return ApiResponse.<T>builder()
            .success(false)
            .message(message)
            .error(error)
            .timestamp(LocalDateTime.now())
            .build();
    }
    
    @Data
    @Builder
    public static class ErrorDetails {
        private String code;
        private String message;
        private Object details;
    }
}
```

---

## Next Steps for Full Implementation

1. **Complete all entity classes** for remaining modules
2. **Implement all repository interfaces**
3. **Develop comprehensive service layer** with business logic
4. **Create all REST controllers** for API endpoints
5. **Implement JWT security** with Spring Security
6. **Develop AI/ML services**:
   - Expense prediction model
   - Cashflow forecasting
   - Fraud detection
   - Investment recommendations
7. **Implement external integrations**:
   - Plaid/Yodlee for bank connections
   - Market data APIs
   - SMS parsing service
8. **Create frontend application**
9. **Set up CI/CD pipeline**
10. **Deploy to cloud** (AWS/Azure/GCP)

---

This implementation guide provides the foundation for building the complete platform. Each component follows industry best practices and scalable architecture patterns.
