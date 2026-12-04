
# SecurePay – Secure Digital Wallet Application

## 1. Project Overview
The SecurePay application is built to demonstrate digital wallet security challenges to make a secure transactions. this application supports customer to customer transactions not compromising security aspects on the payment transactions

## 2. Project Objectives
the main objective of the project

## 3. Key Features
- Customer registration and login
- Customer-to-customer payments
- Wallet balance management
- Transaction history
- Debit and credit ledger
- Deposit ledger
- Admin user management

## 4. Technology Stack
### Frontend
REACT
### Backend
Java spring boot
### Database
PostgreSQL
### Security and Testing tools
OWASP ZAP
Burpsuite
Postman
GitHub CodeQL
```
+---------------------+-----------------------------+
| Component           | Technology                  |
+=====================+=============================+
| Frontend            | React 19.3.1                |
+---------------------+-----------------------------+
| Frontend build tool | Vite 8.4.0                  |
+---------------------+-----------------------------+
| Backend             | Java 21, Spring Boot        |
+---------------------+-----------------------------+
| Backend build tool  | Maven                       |
+---------------------+-----------------------------+
| Database            | PostgreSQL 17               |
+---------------------+-----------------------------+
| ORM                 | Spring Data JPA / Hibernate |
+---------------------+-----------------------------+
| Database migrations | Flyway                      |
+---------------------+-----------------------------+
| Authentication      | Spring Security             |
+---------------------+-----------------------------+
| Frontend routing    | React Router 7              |
+---------------------+-----------------------------+
```
## 5. Application Architecture

## 6. Security Features
- BCrypt password hashing
- Session-based authentication
- Role-Based Access Control
- CSRF protection
- HTTPS
- Payment idempotency
- Transaction integrity

## 7. Project Structure
```
SecurePay/
│
├── backend/
│   └── securepay-api/
│       ├── src/
│       ├── pom.xml
│       └── mvnw.cmd
│
├── frontend/
│   ├── public/
│   ├── src/
│   ├── package.json
│   └── vite.config.js
│
└── README.md
```
## 8. Prerequisites

## 9. Database Configuration

## 10. Backend Setup Instructions
```
cd backend\securepay-api
.\mvnw.cmd clean install
.\mvnw.cmd spring-boot:run
```

## 11. Frontend Setup Instructions

```
cd frontend
npm install
npm run dev
```
## 12. Running the Application

## 13. API Endpoints

## 14. Testing
- Integration testing
- Postman API testing
- GitHub CodeQL analysis

## 15. Test Accounts

## 16. Known Limitations

## 17. Future Enhancements

## 18. Author
  
