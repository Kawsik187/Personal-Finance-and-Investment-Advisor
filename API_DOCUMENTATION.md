# REST API Endpoints Documentation
## Personal Finance & AI Investment Advisor Platform

**Base URL**: `https://api.financeadvisor.com/api/v1`  
**Authentication**: Bearer Token (JWT)  
**API Version**: 1.0

---

## Table of Contents

1. [Authentication & User Management](#authentication--user-management)
2. [Bank & Account Management](#bank--account-management)
3. [Transactions](#transactions)
4. [Budget Management](#budget-management)
5. [Investment & Portfolio](#investment--portfolio)
6. [Financial Goals](#financial-goals)
7. [AI & Analytics](#ai--analytics)
8. [Reports & Insights](#reports--insights)
9. [Notifications](#notifications)
10. [Documents](#documents)

---

## Authentication & User Management

### 1.1 User Registration
```
POST /auth/register
```

**Request Body:**
```json
{
  "email": "user@example.com",
  "password": "SecurePassword123!",
  "firstName": "John",
  "lastName": "Doe",
  "mobile": "+919876543210",
  "dateOfBirth": "1990-05-15",
  "countryCode": "IN",
  "currency": "INR"
}
```

**Response (201 Created):**
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "userId": 12345,
    "email": "user@example.com",
    "verificationEmailSent": true
  }
}
```

### 1.2 User Login
```
POST /auth/login
```

**Request Body:**
```json
{
  "email": "user@example.com",
  "password": "SecurePassword123!"
}
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 3600,
    "user": {
      "userId": 12345,
      "email": "user@example.com",
      "firstName": "John",
      "lastName": "Doe",
      "isVerified": true,
      "profilePictureUrl": "https://cdn.example.com/profile/12345.jpg"
    }
  }
}
```

### 1.3 Enable Two-Factor Authentication
```
POST /auth/2fa/enable
Authorization: Bearer {token}
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "secret": "JBSWY3DPEHPK3PXP",
    "qrCodeUrl": "data:image/png;base64,iVBORw0KGgoAAAANSUhEUg...",
    "backupCodes": [
      "A1B2C3D4",
      "E5F6G7H8",
      "I9J0K1L2"
    ]
  }
}
```

### 1.4 Get User Profile
```
GET /users/profile
Authorization: Bearer {token}
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "userId": 12345,
    "email": "user@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "mobile": "+919876543210",
    "dateOfBirth": "1990-05-15",
    "profilePictureUrl": "https://cdn.example.com/profile/12345.jpg",
    "currency": "INR",
    "timezone": "Asia/Kolkata",
    "profile": {
      "occupation": "Software Engineer",
      "employer": "Tech Corp",
      "annualIncome": 1200000,
      "maritalStatus": "Single",
      "dependents": 0,
      "riskToleranceScore": 65
    },
    "createdAt": "2024-01-15T10:30:00Z",
    "lastLoginAt": "2024-03-12T08:15:00Z"
  }
}
```

### 1.5 Update User Profile
```
PATCH /users/profile
Authorization: Bearer {token}
```

**Request Body:**
```json
{
  "firstName": "John",
  "lastName": "Smith",
  "mobile": "+919876543210",
  "occupation": "Senior Software Engineer",
  "annualIncome": 1500000
}
```

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Profile updated successfully"
}
```

---

## Bank & Account Management

### 2.1 Connect Bank Account (Plaid/Yodlee)
```
POST /banks/connect
Authorization: Bearer {token}
```

**Request Body:**
```json
{
  "provider": "plaid",
  "publicToken": "public-sandbox-xxx-xxx",
  "institutionId": "ins_109508",
  "institutionName": "HDFC Bank"
}
```

**Response (201 Created):**
```json
{
  "success": true,
  "data": {
    "connectionId": 789,
    "institutionName": "HDFC Bank",
    "accountsConnected": 2,
    "accounts": [
      {
        "accountId": 1001,
        "accountName": "Savings Account",
        "accountType": "savings",
        "accountNumberMasked": "XXXX5678",
        "currentBalance": 125000.00,
        "currency": "INR"
      },
      {
        "accountId": 1002,
        "accountName": "Credit Card",
        "accountType": "credit_card",
        "accountNumberMasked": "XXXX1234",
        "currentBalance": -15000.00,
        "creditLimit": 200000.00,
        "currency": "INR"
      }
    ]
  }
}
```

### 2.2 Get All Bank Accounts
```
GET /banks/accounts
Authorization: Bearer {token}
```

**Query Parameters:**
- `includeInactive` (boolean): Include inactive accounts (default: false)

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "totalAccounts": 3,
    "totalBalance": 350000.00,
    "accounts": [
      {
        "accountId": 1001,
        "accountName": "HDFC Savings",
        "accountType": "savings",
        "bankName": "HDFC Bank",
        "accountNumberMasked": "XXXX5678",
        "currentBalance": 125000.00,
        "availableBalance": 125000.00,
        "isPrimary": true,
        "lastSyncedAt": "2024-03-12T09:00:00Z"
      },
      {
        "accountId": 1002,
        "accountName": "HDFC Credit Card",
        "accountType": "credit_card",
        "bankName": "HDFC Bank",
        "accountNumberMasked": "XXXX1234",
        "currentBalance": -15000.00,
        "creditLimit": 200000.00,
        "dueDate": "2024-03-20",
        "minPaymentDue": 750.00,
        "lastSyncedAt": "2024-03-12T09:00:00Z"
      },
      {
        "accountId": 1003,
        "accountName": "ICICI Savings",
        "accountType": "savings",
        "bankName": "ICICI Bank",
        "accountNumberMasked": "XXXX9012",
        "currentBalance": 240000.00,
        "isPrimary": false,
        "lastSyncedAt": "2024-03-12T08:45:00Z"
      }
    ]
  }
}
```

### 2.3 Sync Bank Accounts
```
POST /banks/accounts/sync
Authorization: Bearer {token}
```

**Request Body:**
```json
{
  "accountIds": [1001, 1002] // Optional: sync specific accounts
}
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "accountsSynced": 2,
    "newTransactions": 15,
    "lastSyncedAt": "2024-03-12T10:30:00Z"
  }
}
```

---

## Transactions

### 3.1 Get All Transactions
```
GET /transactions
Authorization: Bearer {token}
```

**Query Parameters:**
- `page` (integer): Page number (default: 1)
- `limit` (integer): Items per page (default: 50, max: 200)
- `startDate` (date): Filter by start date (YYYY-MM-DD)
- `endDate` (date): Filter by end date (YYYY-MM-DD)
- `type` (string): Filter by type (income, expense, transfer)
- `category` (string): Filter by category
- `minAmount` (decimal): Minimum amount
- `maxAmount` (decimal): Maximum amount
- `accountId` (integer): Filter by account
- `search` (string): Search in description/merchant

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "transactions": [
      {
        "transactionId": 50001,
        "transactionType": "expense",
        "amount": 1250.00,
        "currency": "INR",
        "category": "Food & Dining",
        "subcategory": "Restaurant",
        "merchantName": "Barbeque Nation",
        "description": "Dinner with friends",
        "transactionDate": "2024-03-11T19:30:00Z",
        "paymentMethod": "credit_card",
        "accountName": "HDFC Credit Card",
        "location": "Koramangala, Bangalore",
        "tags": ["dining", "social"],
        "receiptUrls": ["https://cdn.example.com/receipts/50001.jpg"],
        "isRecurring": false,
        "categorizationConfidence": 0.95
      },
      {
        "transactionId": 50002,
        "transactionType": "income",
        "amount": 120000.00,
        "currency": "INR",
        "category": "Salary",
        "merchantName": "Tech Corp Pvt Ltd",
        "description": "Monthly Salary - March 2024",
        "transactionDate": "2024-03-01T00:00:00Z",
        "paymentMethod": "bank_transfer",
        "accountName": "HDFC Savings",
        "isRecurring": true,
        "recurringPatternId": 123
      }
    ],
    "pagination": {
      "currentPage": 1,
      "totalPages": 10,
      "totalItems": 487,
      "itemsPerPage": 50
    },
    "summary": {
      "totalIncome": 120000.00,
      "totalExpenses": 45250.00,
      "netCashflow": 74750.00
    }
  }
}
```

### 3.2 Create Manual Transaction
```
POST /transactions
Authorization: Bearer {token}
```

**Request Body:**
```json
{
  "transactionType": "expense",
  "amount": 850.00,
  "currency": "INR",
  "category": "Groceries",
  "merchantName": "BigBazaar",
  "description": "Monthly grocery shopping",
  "transactionDate": "2024-03-12T10:00:00Z",
  "paymentMethod": "cash",
  "accountId": 1001,
  "tags": ["groceries", "monthly"],
  "notes": "Bulk purchase"
}
```

**Response (201 Created):**
```json
{
  "success": true,
  "data": {
    "transactionId": 50003,
    "message": "Transaction created successfully"
  }
}
```

### 3.3 Update Transaction
```
PATCH /transactions/{transactionId}
Authorization: Bearer {token}
```

**Request Body:**
```json
{
  "category": "Shopping",
  "merchantName": "Corrected Merchant Name",
  "tags": ["shopping", "online"],
  "notes": "Updated notes"
}
```

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Transaction updated successfully"
}
```

### 3.4 Get Transaction Categories
```
GET /transactions/categories
Authorization: Bearer {token}
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "income": [
      {"categoryId": 1, "name": "Salary", "icon": "salary"},
      {"categoryId": 2, "name": "Business Income", "icon": "business"},
      {"categoryId": 3, "name": "Freelance", "icon": "freelance"}
    ],
    "expense": [
      {"categoryId": 10, "name": "Food & Dining", "icon": "restaurant"},
      {"categoryId": 11, "name": "Groceries", "icon": "shopping_cart"},
      {"categoryId": 12, "name": "Transportation", "icon": "directions_car"}
    ]
  }
}
```

### 3.5 Split Transaction
```
POST /transactions/{transactionId}/split
Authorization: Bearer {token}
```

**Request Body:**
```json
{
  "splits": [
    {
      "amount": 500.00,
      "category": "Food & Dining",
      "description": "Dinner portion"
    },
    {
      "amount": 750.00,
      "category": "Entertainment",
      "description": "Movie tickets"
    }
  ]
}
```

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Transaction split successfully",
  "data": {
    "parentTransactionId": 50001,
    "childTransactionIds": [50004, 50005]
  }
}
```

---

## Budget Management

### 4.1 Create Budget
```
POST /budgets
Authorization: Bearer {token}
```

**Request Body:**
```json
{
  "budgetName": "March 2024 Budget",
  "budgetType": "monthly",
  "startDate": "2024-03-01",
  "endDate": "2024-03-31",
  "categories": [
    {
      "category": "Food & Dining",
      "allocatedAmount": 15000.00,
      "alertThreshold": 80
    },
    {
      "category": "Transportation",
      "allocatedAmount": 8000.00,
      "alertThreshold": 85
    },
    {
      "category": "Entertainment",
      "allocatedAmount": 5000.00,
      "alertThreshold": 75
    },
    {
      "category": "Shopping",
      "allocatedAmount": 10000.00
    }
  ],
  "rolloverEnabled": true
}
```

**Response (201 Created):**
```json
{
  "success": true,
  "data": {
    "budgetId": 456,
    "budgetName": "March 2024 Budget",
    "totalAmount": 38000.00,
    "message": "Budget created successfully"
  }
}
```

### 4.2 Get Current Budget
```
GET /budgets/current
Authorization: Bearer {token}
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "budgetId": 456,
    "budgetName": "March 2024 Budget",
    "budgetType": "monthly",
    "startDate": "2024-03-01",
    "endDate": "2024-03-31",
    "totalAmount": 38000.00,
    "spentAmount": 21450.00,
    "remainingAmount": 16550.00,
    "percentageUsed": 56.45,
    "daysRemaining": 19,
    "categories": [
      {
        "category": "Food & Dining",
        "allocatedAmount": 15000.00,
        "spentAmount": 8750.00,
        "remainingAmount": 6250.00,
        "percentageUsed": 58.33,
        "status": "on_track",
        "alertThreshold": 80
      },
      {
        "category": "Transportation",
        "allocatedAmount": 8000.00,
        "spentAmount": 7200.00,
        "remainingAmount": 800.00,
        "percentageUsed": 90.00,
        "status": "warning",
        "alertThreshold": 85
      },
      {
        "category": "Entertainment",
        "allocatedAmount": 5000.00,
        "spentAmount": 3500.00,
        "remainingAmount": 1500.00,
        "percentageUsed": 70.00,
        "status": "on_track"
      },
      {
        "category": "Shopping",
        "allocatedAmount": 10000.00,
        "spentAmount": 2000.00,
        "remainingAmount": 8000.00,
        "percentageUsed": 20.00,
        "status": "under_budget"
      }
    ],
    "rolloverAmount": 1250.00
  }
}
```

### 4.3 Get Budget Insights
```
GET /budgets/{budgetId}/insights
Authorization: Bearer {token}
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "insights": [
      {
        "type": "warning",
        "category": "Transportation",
        "message": "You've used 90% of your Transportation budget with 19 days remaining",
        "recommendation": "Consider reducing daily commute costs or using public transport",
        "potentialSavings": 1500.00
      },
      {
        "type": "success",
        "category": "Shopping",
        "message": "Great job! You're well under budget in Shopping category",
        "savingsAchieved": 8000.00
      },
      {
        "type": "alert",
        "category": "Overall",
        "message": "You're spending at a rate of ₹1,129/day with ₹871/day budget pace",
        "recommendation": "Reduce daily spending by ₹258 to stay on track"
      }
    ],
    "projectedEndOfMonthSpending": 43450.00,
    "projectedOverage": 5450.00,
    "savingsOpportunities": [
      {
        "category": "Subscriptions",
        "unusedServices": ["Netflix", "Amazon Prime"],
        "potentialSavings": 1200.00
      }
    ]
  }
}
```

---

## Investment & Portfolio

### 5.1 Create Portfolio
```
POST /portfolios
Authorization: Bearer {token}
```

**Request Body:**
```json
{
  "portfolioName": "Retirement Fund",
  "portfolioType": "retirement",
  "targetAmount": 50000000.00,
  "targetDate": "2050-12-31",
  "riskLevel": "moderate"
}
```

**Response (201 Created):**
```json
{
  "success": true,
  "data": {
    "portfolioId": 789,
    "portfolioName": "Retirement Fund",
    "message": "Portfolio created successfully"
  }
}
```

### 5.2 Get All Portfolios
```
GET /portfolios
Authorization: Bearer {token}
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "portfolios": [
      {
        "portfolioId": 789,
        "portfolioName": "Retirement Fund",
        "portfolioType": "retirement",
        "targetAmount": 50000000.00,
        "targetDate": "2050-12-31",
        "currentValue": 2545000.00,
        "investedAmount": 2100000.00,
        "returnsAmount": 445000.00,
        "returnPercentage": 21.19,
        "xirr": 12.45,
        "assetAllocation": {
          "equity": 60.5,
          "debt": 25.3,
          "gold": 10.2,
          "crypto": 4.0
        }
      }
    ],
    "summary": {
      "totalPortfolios": 1,
      "totalInvested": 2100000.00,
      "totalCurrentValue": 2545000.00,
      "totalReturns": 445000.00,
      "overallReturnPercentage": 21.19
    }
  }
}
```

### 5.3 Add Holding
```
POST /holdings
Authorization: Bearer {token}
```

**Request Body:**
```json
{
  "portfolioId": 789,
  "assetType": "stock",
  "assetSymbol": "RELIANCE.NS",
  "assetName": "Reliance Industries Ltd",
  "quantity": 50,
  "averageBuyPrice": 2450.00,
  "buyDate": "2024-01-15",
  "brokerName": "Zerodha"
}
```

**Response (201 Created):**
```json
{
  "success": true,
  "data": {
    "holdingId": 5001,
    "message": "Holding added successfully",
    "currentValue": 122500.00,
    "investedAmount": 122500.00
  }
}
```

### 5.4 Get Portfolio Holdings
```
GET /portfolios/{portfolioId}/holdings
Authorization: Bearer {token}
```

**Query Parameters:**
- `assetType` (string): Filter by asset type

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "holdings": [
      {
        "holdingId": 5001,
        "assetType": "stock",
        "assetSymbol": "RELIANCE.NS",
        "assetName": "Reliance Industries Ltd",
        "quantity": 50,
        "averageBuyPrice": 2450.00,
        "currentPrice": 2680.00,
        "investedAmount": 122500.00,
        "currentValue": 134000.00,
        "unrealizedGainLoss": 11500.00,
        "returnPercentage": 9.39,
        "dayChange": 45.00,
        "dayChangePercentage": 1.71
      }
    ],
    "assetAllocation": {
      "stocks": 40.5,
      "mutualFunds": 35.2,
      "gold": 15.0,
      "crypto": 9.3
    }
  }
}
```

### 5.5 Get Investment Performance
```
GET /portfolios/{portfolioId}/performance
Authorization: Bearer {token}
```

**Query Parameters:**
- `period` (string): 1D, 1W, 1M, 3M, 6M, 1Y, 3Y, 5Y, ALL

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "period": "1Y",
    "startValue": 1800000.00,
    "endValue": 2545000.00,
    "absoluteReturn": 745000.00,
    "returnPercentage": 41.39,
    "xirr": 38.25,
    "sharpeRatio": 1.85,
    "volatility": 18.5,
    "maxDrawdown": -12.3,
    "benchmarkComparison": {
      "benchmarkName": "NIFTY 50",
      "benchmarkReturn": 28.5,
      "alpha": 12.89,
      "beta": 1.15
    },
    "historicalValues": [
      {"date": "2023-03-12", "value": 1800000.00},
      {"date": "2023-06-12", "value": 1950000.00},
      {"date": "2023-09-12", "value": 2100000.00},
      {"date": "2023-12-12", "value": 2300000.00},
      {"date": "2024-03-12", "value": 2545000.00}
    ]
  }
}
```

### 5.6 Create SIP
```
POST /sips
Authorization: Bearer {token}
```

**Request Body:**
```json
{
  "fundName": "HDFC Equity Fund",
  "amount": 10000.00,
  "frequency": "monthly",
  "startDate": "2024-04-01",
  "sipDay": 5,
  "autoDebitEnabled": true,
  "portfolioId": 789
}
```

**Response (201 Created):**
```json
{
  "success": true,
  "data": {
    "sipId": 301,
    "nextInstallmentDate": "2024-04-05",
    "message": "SIP created successfully"
  }
}
```

---

## Financial Goals

### 6.1 Create Financial Goal
```
POST /goals
Authorization: Bearer {token}
```

**Request Body:**
```json
{
  "goalName": "House Down Payment",
  "goalType": "house",
  "targetAmount": 2000000.00,
  "targetDate": "2027-12-31",
  "currentAmount": 500000.00,
  "priority": 1,
  "monthlyContribution": 25000.00
}
```

**Response (201 Created):**
```json
{
  "success": true,
  "data": {
    "goalId": 101,
    "goalName": "House Down Payment",
    "probabilityOfSuccess": 85,
    "recommendedMonthlyContribution": 25000.00,
    "projectedShortfall": 0,
    "message": "Goal created successfully"
  }
}
```

### 6.2 Get All Goals
```
GET /goals
Authorization: Bearer {token}
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "goals": [
      {
        "goalId": 101,
        "goalName": "House Down Payment",
        "goalType": "house",
        "targetAmount": 2000000.00,
        "currentAmount": 500000.00,
        "targetDate": "2027-12-31",
        "priority": 1,
        "progressPercentage": 25.00,
        "monthlyContribution": 25000.00,
        "monthsRemaining": 45,
        "probabilityOfSuccess": 85,
        "status": "active",
        "recommendedActions": [
          "On track to meet your goal",
          "Consider increasing contribution if income rises"
        ]
      },
      {
        "goalId": 102,
        "goalName": "Child Education Fund",
        "goalType": "education",
        "targetAmount": 5000000.00,
        "currentAmount": 800000.00,
        "targetDate": "2039-06-30",
        "priority": 2,
        "progressPercentage": 16.00,
        "monthlyContribution": 15000.00,
        "monthsRemaining": 184,
        "probabilityOfSuccess": 92,
        "status": "active"
      }
    ]
  }
}
```

### 6.3 Get Goal Analysis
```
GET /goals/{goalId}/analysis
Authorization: Bearer {token}
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "goalId": 101,
    "goalName": "House Down Payment",
    "targetAmount": 2000000.00,
    "currentAmount": 500000.00,
    "gapAmount": 1500000.00,
    "monthsRemaining": 45,
    "analysis": {
      "currentTrajectory": {
        "monthlyContribution": 25000.00,
        "expectedReturn": 12.0,
        "projectedAmount": 2050000.00,
        "surplus": 50000.00,
        "probabilityOfSuccess": 85
      },
      "bestCaseScenario": {
        "expectedReturn": 15.0,
        "projectedAmount": 2250000.00,
        "surplus": 250000.00
      },
      "worstCaseScenario": {
        "expectedReturn": 8.0,
        "projectedAmount": 1850000.00,
        "shortfall": 150000.00
      },
      "recommendations": [
        "Your current plan has 85% probability of success",
        "To increase certainty to 95%, increase monthly SIP by ₹3,000",
        "Recommended asset allocation: 70% Equity, 30% Debt"
      ],
      "milestones": [
        {
          "milestoneName": "25% Complete",
          "targetAmount": 500000.00,
          "achieved": true,
          "achievedDate": "2024-03-01"
        },
        {
          "milestoneName": "50% Complete",
          "targetAmount": 1000000.00,
          "achieved": false,
          "projectedDate": "2025-12-15"
        }
      ]
    }
  }
}
```

---

## AI & Analytics

### 7.1 Get AI Financial Insights
```
GET /ai/insights
Authorization: Bearer {token}
```

**Query Parameters:**
- `type` (string): Filter by type (spending, savings, investment, goal)
- `priority` (string): Filter by priority (high, medium, low)
- `unreadOnly` (boolean): Show only unread insights

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "insights": [
      {
        "insightId": 7001,
        "type": "savings_opportunity",
        "category": "Subscriptions",
        "title": "Unused Subscription Detected",
        "description": "You haven't used Netflix in 3 months. Canceling could save ₹2,388 annually.",
        "priority": 4,
        "potentialSavings": 2388.00,
        "impactScore": 7.5,
        "actionableItems": [
          "Cancel Netflix subscription",
          "Alternative: Switch to annual plan for 20% discount"
        ],
        "isRead": false,
        "validUntil": "2024-03-31",
        "createdAt": "2024-03-10T08:00:00Z"
      },
      {
        "insightId": 7002,
        "type": "overspending",
        "category": "Food & Dining",
        "title": "Dining Out Increased 45%",
        "description": "Your restaurant spending increased 45% this quarter compared to last quarter.",
        "priority": 3,
        "potentialSavings": 6750.00,
        "impactScore": 8.2,
        "actionableItems": [
          "Set a weekly dining budget of ₹3,000",
          "Cook at home 2 more days per week"
        ],
        "isRead": false,
        "createdAt": "2024-03-11T10:00:00Z"
      },
      {
        "insightId": 7003,
        "type": "investment_advice",
        "category": "Portfolio",
        "title": "Rebalancing Recommended",
        "description": "Your portfolio has drifted 8% from target allocation due to equity gains.",
        "priority": 2,
        "actionableItems": [
          "Sell ₹75,000 from equity funds",
          "Move to debt funds to restore 60:40 allocation"
        ],
        "isRead": false,
        "createdAt": "2024-03-09T07:00:00Z"
      }
    ],
    "summary": {
      "totalInsights": 3,
      "unreadInsights": 3,
      "totalPotentialSavings": 9138.00
    }
  }
}
```

### 7.2 Get Expense Prediction
```
GET /ai/predictions/expenses
Authorization: Bearer {token}
```

**Query Parameters:**
- `horizon` (string): next_month, next_quarter, next_year

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "predictionHorizon": "next_month",
    "predictionDate": "2024-04- 01",
    "predictedExpenses": 52000.00,
    "confidenceInterval": {
      "lower": 48000.00,
      "upper": 56000.00
    },
    "confidenceScore": 92.5,
    "categoryBreakdown": {
      "Food & Dining": 14500.00,
      "Transportation": 8200.00,
      "Utilities": 5000.00,
      "Shopping": 8000.00,
      "Entertainment": 4500.00,
      "Healthcare": 3800.00,
      "Other": 8000.00
    },
    "comparison": {
      "currentMonth": 45250.00,
      "predictedChange": 6750.00,
      "changePercentage": 14.9,
      "reason": "Expected increase due to upcoming festival season"
    },
    "recommendations": [
      "Budget an extra ₹7,000 for April",
      "Festival expenses expected - plan accordingly",
      "Consider prepaying bills to manage cashflow"
    ]
  }
}
```

### 7.3 Get Cashflow Forecast
```
GET /ai/predictions/cashflow
Authorization: Bearer {token}
```

**Query Parameters:**
- `days` (integer): Number of days to forecast (default: 90, max: 365)

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "forecastDays": 90,
    "currentBalance": 125000.00,
    "dailyForecasts": [
      {"date": "2024-03-13", "predictedBalance": 124500.00},
      {"date": "2024-03-14", "predictedBalance": 123800.00},
      {"date": "2024-03-15", "predictedBalance": 123200.00},
      // ... more days
      {"date": "2024-06-10", "predictedBalance": 156000.00}
    ],
    "criticalDates": [
      {
        "date": "2024-03-25",
        "event": "Credit Card Payment Due",
        "amount": -15000.00,
        "balanceAfter": 98500.00
      },
      {
        "date": "2024-04-01",
        "event": "Salary Credit",
        "amount": 120000.00,
        "balanceAfter": 218500.00
      },
      {
        "date": "2024-04-05",
        "event": "SIP Deduction",
        "amount": -10000.00,
        "balanceAfter": 208500.00
      }
    ],
    "minimumBalance": {
      "date": "2024-03-28",
      "amount": 92000.00
    },
    "overdraftRisk": {
      "probability": 2.5,
      "riskLevel": "low"
    },
    "recommendations": [
      "Maintain minimum balance of ₹90,000 for safety buffer",
      "Consider moving ₹50,000 to liquid fund for better returns"
    ]
  }
}
```

### 7.4 Get Investment Recommendations
```
POST /ai/recommendations/investments
Authorization: Bearer {token}
```

**Request Body:**
```json
{
  "investmentAmount": 50000.00,
  "investmentHorizon": 60, // months
  "riskProfile": "moderate",
  "goalType": "wealth_creation"
}
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "recommendedPortfolio": {
      "totalAmount": 50000.00,
      "assetAllocation": {
        "equity": 60,
        "debt": 30,
        "gold": 10
      },
      "recommendations": [
        {
          "assetType": "equity_mutual_fund",
          "fundName": "HDFC Flexi Cap Fund",
          "amount": 15000.00,
          "percentage": 30,
          "expectedReturn": 13.5,
          "riskRating": "moderately_high",
          "expenseRatio": 0.85,
          "rating": 5,
          "reason": "Consistent performer across market cycles, good diversification"
        },
        {
          "assetType": "equity_index_fund",
          "fundName": "UTI Nifty 50 Index Fund",
          "amount": 15000.00,
          "percentage": 30,
          "expectedReturn": 12.0,
          "riskRating": "moderate",
          "expenseRatio": 0.20,
          "rating": 4,
          "reason": "Low-cost index fund for core portfolio allocation"
        },
        {
          "assetType": "debt_mutual_fund",
          "fundName": "ICICI Prudential Corporate Bond Fund",
          "amount": 15000.00,
          "percentage": 30,
          "expectedReturn": 7.5,
          "riskRating": "low",
          "expenseRatio": 0.55,
          "rating": 4,
          "reason": "Stable returns with low volatility for debt allocation"
        },
        {
          "assetType": "gold_etf",
          "fundName": "SBI Gold ETF",
          "amount": 5000.00,
          "percentage": 10,
          "expectedReturn": 8.0,
          "riskRating": "moderate",
          "expenseRatio": 0.50,
          "rating": 4,
          "reason": "Inflation hedge and portfolio diversification"
        }
      ],
      "expectedPortfolioReturn": 11.25,
      "expectedFinalValue": 96500.00,
      "projectedGain": 46500.00
    },
    "alternativeStrategies": [
      {
        "strategyName": "Aggressive Growth",
        "assetAllocation": {"equity": 80, "debt": 15, "gold": 5},
        "expectedReturn": 13.0,
        "riskScore": 75
      },
      {
        "strategyName": "Conservative",
        "assetAllocation": {"equity": 40, "debt": 50, "gold": 10},
        "expectedReturn": 9.0,
        "riskScore": 35
      }
    ]
  }
}
```

### 7.5 Detect Fraud/Anomalies
```
GET /ai/fraud-detection
Authorization: Bearer {token}
```

**Query Parameters:**
- `days` (integer): Number of days to analyze (default: 30)

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "suspiciousTransactions": [
      {
        "transactionId": 50045,
        "amount": 25000.00,
        "merchantName": "Unknown Merchant",
        "transactionDate": "2024-03-11T02:30:00Z",
        "fraudScore": 85.5,
        "riskLevel": "high",
        "reasons": [
          "Transaction at unusual hour (2:30 AM)",
          "New merchant - never transacted before",
          "Amount 3x higher than average",
          "Geographic location anomaly detected"
        ],
        "recommendedAction": "Review and verify this transaction"
      }
    ],
    "overallRiskScore": 25.5,
    "riskLevel": "low",
    "accountHealthScore": 92.0
  }
}
```

### 7.6 Get Financial Health Score
```
GET /ai/financial-health
Authorization: Bearer {token}
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "overallScore": 78,
    "scoreGrade": "Good",
    "scoreBreakdown": {
      "savingsRate": {
        "score": 85,
        "weight": 25,
        "value": "22% of income",
        "benchmark": "20% or higher",
        "status": "excellent"
      },
      "debtToIncomeRatio": {
        "score": 80,
        "weight": 20,
        "value": "15%",
        "benchmark": "Below 30%",
        "status": "good"
      },
      "emergencyFund": {
        "score": 70,
        "weight": 15,
        "value": "4.2 months",
        "benchmark": "6 months",
        "status": "needs_improvement"
      },
      "investmentDiversification": {
        "score": 75,
        "weight": 15,
        "value": "4 asset classes",
        "benchmark": "5+ asset classes",
        "status": "good"
      },
      "creditUtilization": {
        "score": 90,
        "weight": 10,
        "value": "18%",
        "benchmark": "Below 30%",
        "status": "excellent"
      },
      "goalProgress": {
        "score": 68,
        "weight": 15,
        "value": "On track for 2/3 goals",
        "benchmark": "On track for all goals",
        "status": "needs_improvement"
      }
    },
    "recommendations": [
      {
        "priority": "high",
        "area": "Emergency Fund",
        "action": "Increase emergency fund by ₹1,50,000",
        "impact": "+8 points",
        "timeframe": "6 months"
      },
      {
        "priority": "medium",
        "area": "Investment Diversification",
        "action": "Add international equity exposure",
        "impact": "+5 points",
        "timeframe": "3 months"
      },
      {
        "priority": "medium",
        "area": "Goal Progress",
        "action": "Increase monthly contribution to education goal by ₹5,000",
        "impact": "+7 points",
        "timeframe": "Immediate"
      }
    ],
    "peerComparison": {
      "yourScore": 78,
      "peerAverageScore": 65,
      "percentile": 72,
      "message": "You're doing better than 72% of users in your demographic"
    },
    "scoreHistory": [
      {"month": "2023-12", "score": 72},
      {"month": "2024-01", "score": 74},
      {"month": "2024-02", "score": 76},
      {"month": "2024-03", "score": 78}
    ]
  }
}
```

---

## Reports & Insights

### 8.1 Generate Net Worth Report
```
POST /reports/net-worth
Authorization: Bearer {token}
```

**Request Body:**
```json
{
  "reportFormat": "pdf",
  "includePeriod": "yearly",
  "includeProjections": true
}
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "reportId": "NW-2024-03-12-1234",
    "reportUrl": "https://cdn.example.com/reports/networth-12345.pdf",
    "expiresAt": "2024-03-19T00:00:00Z"
  }
}
```

### 8.2 Get Spending Analysis
```
GET /analytics/spending
Authorization: Bearer {token}
```

**Query Parameters:**
- `period` (string): monthly, quarterly, yearly
- `startDate` (date): YYYY-MM-DD
- `endDate` (date): YYYY-MM-DD
- `groupBy` (string): category, merchant, payment_method, day_of_week

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "period": "monthly",
    "startDate": "2024-03-01",
    "endDate": "2024-03-31",
    "totalSpending": 45250.00,
    "averageDailySpending": 1508.33,
    "categoryBreakdown": [
      {
        "category": "Food & Dining",
        "amount": 12450.00,
        "percentage": 27.51,
        "transactionCount": 45,
        "averageTransaction": 276.67,
        "trend": "up",
        "changeFromLastPeriod": 15.5
      },
      {
        "category": "Transportation",
        "amount": 8200.00,
        "percentage": 18.12,
        "transactionCount": 62,
        "averageTransaction": 132.26,
        "trend": "stable"
      }
    ],
    "topMerchants": [
      {
        "merchantName": "Swiggy",
        "amount": 3450.00,
        "transactionCount": 18,
        "category": "Food & Dining"
      },
      {
        "merchantName": "Uber",
        "amount": 2800.00,
        "transactionCount": 24,
        "category": "Transportation"
      }
    ],
    "spendingPattern": {
      "byDayOfWeek": {
        "Monday": 5200.00,
        "Tuesday": 4800.00,
        "Wednesday": 5500.00,
        "Thursday": 6100.00,
        "Friday": 8200.00,
        "Saturday": 9500.00,
        "Sunday": 5950.00
      },
      "byTimeOfDay": {
        "morning": 8500.00,
        "afternoon": 15200.00,
        "evening": 18550.00,
        "night": 3000.00
      }
    },
    "insights": [
      "Weekend spending is 35% higher than weekdays",
      "Evening transactions account for 41% of total spending",
      "Food delivery increased 45% compared to last month"
    ]
  }
}
```

### 8.3 Get Investment Performance Report
```
GET /reports/investment-performance
Authorization: Bearer {token}
```

**Query Parameters:**
- `portfolioId` (integer): Specific portfolio ID
- `period` (string): 1M, 3M, 6M, 1Y, 3Y, 5Y, ALL

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "period": "1Y",
    "summary": {
      "totalInvested": 2100000.00,
      "currentValue": 2545000.00,
      "absoluteReturns": 445000.00,
      "returnPercentage": 21.19,
      "xirr": 19.85,
      "dividendIncome": 25000.00,
      "capitalGains": 420000.00
    },
    "assetClassPerformance": [
      {
        "assetClass": "Equity",
        "invested": 1260000.00,
        "currentValue": 1585000.00,
        "returns": 325000.00,
        "returnPercentage": 25.79,
        "allocation": 62.28
      },
      {
        "assetClass": "Debt",
        "invested": 630000.00,
        "currentValue": 675000.00,
        "returns": 45000.00,
        "returnPercentage": 7.14,
        "allocation": 26.52
      },
      {
        "assetClass": "Gold",
        "invested": 210000.00,
        "currentValue": 285000.00,
        "returns": 75000.00,
        "returnPercentage": 35.71,
        "allocation": 11.20
      }
    ],
    "topPerformers": [
      {
        "assetName": "Reliance Industries",
        "assetType": "stock",
        "returns": 85000.00,
        "returnPercentage": 42.5
      },
      {
        "assetName": "HDFC Flexi Cap Fund",
        "assetType": "mutual_fund",
        "returns": 65000.00,
        "returnPercentage": 32.5
      }
    ],
    "worstPerformers": [
      {
        "assetName": "Paytm",
        "assetType": "stock",
        "returns": -15000.00,
        "returnPercentage": -25.0
      }
    ],
    "benchmarkComparison": {
      "portfolioReturn": 21.19,
      "nifty50Return": 18.5,
      "sensexReturn": 17.8,
      "outperformance": 2.69
    }
  }
}
```

---

## Notifications

### 9.1 Get All Notifications
```
GET /notifications
Authorization: Bearer {token}
```

**Query Parameters:**
- `unreadOnly` (boolean): Filter unread notifications
- `type` (string): Filter by notification type
- `page` (integer): Page number
- `limit` (integer): Items per page

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "notifications": [
      {
        "notificationId": 9001,
        "type": "budget_alert",
        "title": "Transportation Budget Alert",
        "message": "You've reached 90% of your Transportation budget for March",
        "priority": "high",
        "isRead": false,
        "actionUrl": "/budgets/456",
        "createdAt": "2024-03-12T10:00:00Z"
      },
      {
        "notificationId": 9002,
        "type": "bill_reminder",
        "title": "Credit Card Payment Due",
        "message": "Your HDFC Credit Card payment of ₹15,000 is due on March 20",
        "priority": "high",
        "isRead": false,
        "actionUrl": "/bills/789",
        "createdAt": "2024-03-12T08:00:00Z"
      },
      {
        "notificationId": 9003,
        "type": "investment_alert",
        "title": "Market Opportunity",
        "message": "Reliance stock is at your target buy price of ₹2,450",
        "priority": "medium",
        "isRead": true,
        "readAt": "2024-03-11T15:30:00Z",
        "createdAt": "2024-03-11T14:00:00Z"
      }
    ],
    "unreadCount": 2,
    "pagination": {
      "currentPage": 1,
      "totalPages": 5,
      "totalItems": 47
    }
  }
}
```

### 9.2 Mark Notification as Read
```
PATCH /notifications/{notificationId}/read
Authorization: Bearer {token}
```

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Notification marked as read"
}
```

### 9.3 Get Notification Preferences
```
GET /notifications/preferences
Authorization: Bearer {token}
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "emailNotifications": true,
    "pushNotifications": true,
    "smsNotifications": false,
    "preferences": {
      "budget_alerts": {
        "enabled": true,
        "channels": ["push", "email"],
        "threshold": 80
      },
      "bill_reminders": {
        "enabled": true,
        "channels": ["push", "email", "sms"],
        "daysBefore": 3
      },
      "investment_alerts": {
        "enabled": true,
        "channels": ["push"]
      },
      "goal_milestones": {
        "enabled": true,
        "channels": ["push", "email"]
      },
      "security_alerts": {
        "enabled": true,
        "channels": ["push", "email", "sms"]
      }
    }
  }
}
```

---

## Documents

### 10.1 Upload Document
```
POST /documents/upload
Authorization: Bearer {token}
Content-Type: multipart/form-data
```

**Request Body (Form Data):**
- `file`: File (binary)
- `documentType`: string (receipt, invoice, tax_document, statement, policy)
- `documentName`: string
- `relatedEntityType`: string (optional)
- `relatedEntityId`: integer (optional)
- `tags`: string[] (optional)

**Response (201 Created):**
```json
{
  "success": true,
  "data": {
    "documentId": 3001,
    "documentName": "Restaurant Receipt",
    "storageUrl": "https://cdn.example.com/docs/user-12345/3001.pdf",
    "ocrProcessing": true,
    "message": "Document uploaded successfully"
  }
}
```

### 10.2 Get OCR Result
```
GET /documents/{documentId}/ocr
Authorization: Bearer {token}
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "documentId": 3001,
    "ocrCompleted": true,
    "extractedData": {
      "merchantName": "Barbeque Nation",
      "amount": 1250.00,
      "date": "2024-03-11",
      "category": "Food & Dining",
      "items": [
        {"item": "Buffet x2", "price": 1000.00},
        {"item": "Beverages", "price": 200.00},
        {"item": "Tax", "price": 50.00}
      ],
      "paymentMethod": "Credit Card",
      "confidence": 0.95
    },
    "rawText": "BARBEQUE NATION....",
    "suggestedTransaction": {
      "amount": 1250.00,
      "merchantName": "Barbeque Nation",
      "category": "Food & Dining",
      "transactionDate": "2024-03-11"
    }
  }
}
```

---

## Error Responses

All API endpoints follow a consistent error response format:

```json
{
  "success": false,
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Invalid input data",
    "details": [
      {
        "field": "email",
        "message": "Email is required"
      },
      {
        "field": "amount",
        "message": "Amount must be greater than 0"
      }
    ]
  },
  "timestamp": "2024-03-12T10:30:00Z",
  "path": "/api/v1/transactions"
}
```

### Common Error Codes

| Code | HTTP Status | Description |
|------|-------------|-------------|
| `VALIDATION_ERROR` | 400 | Invalid request data |
| `UNAUTHORIZED` | 401 | Authentication required |
| `FORBIDDEN` | 403 | Insufficient permissions |
| `NOT_FOUND` | 404 | Resource not found |
| `CONFLICT` | 409 | Resource conflict (e.g., duplicate email) |
| `RATE_LIMIT_EXCEEDED` | 429 | Too many requests |
| `INTERNAL_SERVER_ERROR` | 500 | Server error |
| `SERVICE_UNAVAILABLE` | 503 | Service temporarily unavailable |

---

## Rate Limiting

- **Authenticated Requests**: 1000 requests per hour per user
- **Unauthenticated Requests**: 100 requests per hour per IP
- **Bulk Operations**: 100 requests per hour per user

Rate limit headers are included in all responses:
```
X-RateLimit-Limit: 1000
X-RateLimit-Remaining: 987
X-RateLimit-Reset: 1710244800
```

---

## Pagination

List endpoints support pagination with the following query parameters:
- `page`: Page number (default: 1)
- `limit`: Items per page (default: 50, max: 200)

Pagination metadata is included in responses:
```json
{
  "pagination": {
    "currentPage": 1,
    "totalPages": 10,
    "totalItems": 487,
    "itemsPerPage": 50,
    "hasNextPage": true,
    "hasPreviousPage": false
  }
}
```

---

## Webhooks

Configure webhooks to receive real-time notifications:

### Supported Events
- `transaction.created`
- `budget.exceeded`
- `goal.milestone_reached`
- `investment.alert`
- `bill.due_soon`
- `fraud.detected`

### Webhook Payload Example
```json
{
  "event": "budget.exceeded",
  "timestamp": "2024-03-12T10:30:00Z",
  "data": {
    "budgetId": 456,
    "category": "Transportation",
    "allocatedAmount": 8000.00,
    "spentAmount": 8200.00,
    "exceedAmount": 200.00
  },
  "userId": 12345
}
```

---

**End of API Documentation**
