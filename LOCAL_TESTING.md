# 🚀 FinTrack Local Testing Guide

## ✅ Server Status
**Server is running on: `http://localhost:8080`**

## 📋 Quick Start

### 1. **Access the Web Interface**
Open your browser and navigate to:
```
http://localhost:8080
```

### 2. **Three Main Tabs**
The web interface provides three sections:

#### **Tab 1: Transactions**
- Create individual transactions
- List all transactions for a user
- Get specific transaction by ID
- Delete all transactions (soft-delete)

#### **Tab 2: Expense Splitting**
- Create shared expenses with equal or custom splits
- List all shared expenses (creator or participant)
- Get pending balances for cost settlement

#### **Tab 3: API Info**
- View all available endpoints
- See response formats
- Get sample test scenarios

---

## 📝 Sample Test Scenarios

### **Scenario 1: Basic Transaction**
1. Go to **Transactions** tab
2. Click "Create Transaction"
3. Enter:
   - User ID: `1`
   - Description: `Coffee purchase`
   - Amount: `5.50`
   - Status: `COMPLETED`
4. Click **Create Transaction**
5. See the response with transaction ID and timestamp

### **Scenario 2: Shared Expense (Equal Split)**
1. Go to **Expense Splitting** tab
2. Click "Create Shared Expense"
3. Enter:
   - Creator User ID: `1`
   - Description: `Dinner with friends`
   - Total Amount: `90.00`
   - Split Type: `EQUAL Split`
   - Participant IDs: `2,3`
4. Click **Create Expense**
5. The expense is split equally: $30 each for users 2 and 3

### **Scenario 3: Shared Expense (Custom Split)**
1. Go to **Expense Splitting** tab
2. Click "Create Shared Expense"
3. Enter:
   - Creator User ID: `1`
   - Description: `Movie tickets and snacks`
   - Total Amount: `50.00`
   - Split Type: `CUSTOM Split`
   - Participant IDs: `2,3`
   - Custom Split Amounts: `30.00,20.00`
4. Click **Create Expense**
5. User 2 pays $30, User 3 pays $20

### **Scenario 4: Check Balances**
1. Create an expense (as shown above)
2. Go to **Expense Splitting** tab
3. Click "Get Balances"
4. Enter User ID: `2`
5. View pending balance calculations

---

## 🔌 API Endpoints (Direct Access)

### **Transaction Endpoints**
```
POST   /api/v1/transactions
GET    /api/v1/transactions
GET    /api/v1/transactions/{id}
DELETE /api/v1/transactions
```

**Header Required:**
```
X-User-ID: {userId}
```

### **Expense Splitting Endpoints**
```
POST   /api/v1/expenses
GET    /api/v1/expenses
GET    /api/v1/expenses/{id}
GET    /api/v1/expenses/balances
```

**Header Required:**
```
X-User-ID: {userId}
```

---

## 📊 Sample Data for Testing

### Create Transaction (POST)
```json
{
  "description": "Coffee",
  "amount": "5.50",
  "status": "COMPLETED"
}
```

### Create Shared Expense - Equal Split (POST)
```json
{
  "description": "Dinner",
  "totalAmount": "120.00",
  "splitType": "EQUAL",
  "participants": [
    { "userId": 2 },
    { "userId": 3 },
    { "userId": 4 }
  ]
}
```

### Create Shared Expense - Custom Split (POST)
```json
{
  "description": "Trip",
  "totalAmount": "300.00",
  "splitType": "CUSTOM",
  "participants": [
    { "userId": 2, "shareAmount": "150.00" },
    { "userId": 3, "shareAmount": "100.00" },
    { "userId": 4, "shareAmount": "50.00" }
  ]
}
```

---

## 💡 User IDs for Testing

- **User 1**: Creator/Owner
- **User 2**: Regular participant
- **User 3**: Regular participant
- **User 4**: Optional additional participant

---

## 🧪 Testing Flow

### **Test Flow 1: Multi-user Transactions**
```
1. Create transaction for User 1 → $100
2. Create transaction for User 1 → $50
3. List transactions (User 1) → See both
4. List transactions (User 2) → See nothing (authorization check)
5. Get specific transaction (User 1) → Success
6. Get specific transaction (User 2) → Forbidden (403)
```

### **Test Flow 2: Complex Expense Splitting**
```
1. User 1 creates $120 expense split 3 ways (Users 2, 3, 4)
   → Each owes $40
2. User 1 creates $90 expense custom split (User 2: $60, User 3: $30)
3. User 2 gets balances:
   → From Expense 1: owes $40
   → From Expense 2: owes $60
   → Total owed to User 1: $100
4. User 3 gets balances:
   → From Expense 1: owes $40
   → From Expense 2: owes $30
   → Total owed to User 1: $70
```

---

## 🔒 Security Features Demonstrated

### **Authorization Checks**
- Users can only access their own transactions
- Users can only see expenses they created or participated in
- Attempting cross-user access returns 403 Forbidden

### **Validation**
- Amount must be positive
- Description required
- Split amounts must sum to total
- Minimum 2 participants for equal split

### **Data Integrity**
- BigDecimal for currency (precision: 19 digits, scale: 4)
- Soft deletes (marked with deletedAt timestamp)
- Audit trails (createdAt, updatedAt)

---

## 📱 Response Format

### Success Response (200 OK)
```json
{
  "id": 1,
  "userId": 1,
  "description": "Coffee",
  "amount": "5.50",
  "status": "COMPLETED",
  "createdAt": 1693200000000,
  "updatedAt": 1693200000000
}
```

### Error Response (4xx/5xx)
```json
{
  "status": 400,
  "message": "Invalid transaction amount",
  "timestamp": 1693200000000
}
```

---

## 🐛 Troubleshooting

| Issue | Solution |
|-------|----------|
| Cannot connect to localhost:8080 | Ensure Spring Boot server is running in terminal |
| Empty response | Check X-User-ID header is included |
| 403 Forbidden | User doesn't own resource - use correct User ID |
| Validation error | Check amount format (use decimal, e.g., 50.00) |
| Browser cache issues | Clear browser cache or use Incognito window |

---

## 📚 Technology Stack

| Component | Version | Purpose |
|-----------|---------|---------|
| Java | 21 (LTS) | Language runtime |
| Spring Boot | 4.1.1 | Web framework |
| Spring Data JPA | 7.0.9 | Database abstraction |
| Hibernate | 7.4.5.Final | ORM |
| H2 Database | 2.4.240 | In-memory database |
| Tomcat | 11.0.24 | Web server |

---

## 🎯 Next Steps

1. **Test the UI**: Try the scenarios above
2. **Explore the API**: Use browser DevTools to see requests/responses
3. **Review the Code**: Check the source code to understand architecture
4. **Extend the Features**: Add new endpoints or modify existing ones
5. **Deploy**: Configure for production with PostgreSQL, JWT, etc.

---

## 📞 Support

- Check [README.md](README.md) for technology stack overview
- See [ARCHITECTURE.md](ARCHITECTURE.md) for system design
- Review [REVIEW.md](REVIEW.md) for code audit findings
- Explore [TOOL_STRATEGY.md](TOOL_STRATEGY.md) for development insights

---

**Happy Testing! 🚀**
