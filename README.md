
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
![Application Architecture](./Architeture_diagram.png)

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
Ensure below following software's are installed and running
* java
* nodeJS and np
* postgreSQL

## 9. Database Configuration
Ensure PostgreSQL is installed and running.

```
CREATE USER securepay_app WITH PASSWORD 'your_password';

CREATE DATABASE securepay_db
OWNER securepay_app;
```

configure the credentials in the environment variables in powershell/bash or terminal for the application easy access
```
$env:DB_PASSWORD="your_password"
```
Flyway automatically takes care of schema migrations when the backend application starts

## 10. Backend Setup Instructions
```
# navigate to backend
cd backend\securepay-api

# run the below command to generate self signed certificate for HTTPS protocol
keytool -genkeypair -alias securepay-local -keyalg RSA -keysize 2048 -storetype PKCS12 -keystore .\src\main\resources\securepay-local.p12 -validity 365 -dname "CN=localhost, OU=Development, O=SecurePay, L=Dublin, ST=Leinster, C=IE" -ext "SAN=dns:localhost,ip:127.0.0.1" -storepass changeit -keypass changeit

# run below commands to start the application
.\mvnw.cmd clean install
.\mvnw.cmd spring-boot:run
```

## 11. Frontend Setup Instructions

```
# navigate to frontend
cd frontend

npm install
npm run dev
```

## 12. Running the Application
1. open the application in browser
2. register the customer
3. login to registered customer with valid credentials
4. access customer dashboard
5. view the wallet balance
6. view transaction history and ledger records
7. make a customer-to-customer payment
8. verify corresponding debit and credit transaction records.
9. Log in using administrator to access admin features 

## 13. API Endpoints
```
+---------------+------------------------------+------------------------------+
| HTTP Method   | Endpoint                     | Description                  |
+===============+==============================+==============================+
| GET           | /api/auth/csrf               | Retrieve CSRF token          |
+---------------+------------------------------+------------------------------+
| POST          | /api/auth/register           | Register a customer          |
+---------------+------------------------------+------------------------------+
| POST          | /api/auth/login              | Authenticate a user          |
+---------------+------------------------------+------------------------------+
| POST          | /api/auth/logout             | Log out                      |
+---------------+------------------------------+------------------------------+
| GET           | /api/auth/me                 | Retrieve authenticated user  |
+---------------+------------------------------+------------------------------+
| GET           | /api/wallets/me/balance      | Retrieve wallet balance      |
+---------------+------------------------------+------------------------------+
| GET           | /api/wallets/me/transactions | Retrieve transaction history |
+---------------+------------------------------+------------------------------+
| GET           | /api/wallets/me/ledger       | Retrieve wallet ledger       |
+---------------+------------------------------+------------------------------+
| POST          | /api/payments                | Initiate a payment           |
+---------------+------------------------------+------------------------------+
| GET           | /api/admin/users             | Retrieve users (Admin only)  |
+---------------+------------------------------+------------------------------+
```

## 14. Testing
- Integration testing
- Postman API testing
- GitHub CodeQL analysis

## 15. Test Accounts
ROLES      
CUSTOMER    Access to dashboard, wallet, balance, transaction and customer payments
ADMIN       Admin user management

## 16. Known Limitations
* The application is designed as an academic and local development project
* Self signed HTTPS certificate
* Application is not intended for financial transactions
  
  
