# SecureBank

SecureBank is an educational desktop-based online banking simulation developed using Java Swing, JDBC, MySQL and Maven.

The application provides separate customer and administrator modules for user registration, account approval, balance management, fund transfers, transaction history and audit logging.

## Project Information

- Developer: Bishal Jaiswal
- Program: B.Tech Computer Science and Engineering
- Specialization: Cybersecurity
- Project Type: College Mini Project
- Application Type: Java Desktop Application

## Features

### Customer Features

- Customer registration
- Secure customer login
- View account information
- View available balance
- Deposit money
- Withdraw money
- Transfer money to another customer
- View transaction history
- Update profile information
- Change account password
- Logout securely

### Administrator Features

- Administrator login
- View pending customer registrations
- Approve customer registrations
- Reject customer registrations
- Automatic bank account creation
- View registered customers
- Block customer accounts
- Unblock customer accounts
- View all banking transactions
- View administrative audit logs

## Security Features

- Password hashing using BCrypt
- PreparedStatement for SQL queries
- Role-based customer and administrator access
- Customer approval before account activation
- Blocked customer login restriction
- Database transaction management
- Commit and rollback support
- Row locking during fund transfer
- Audit logging for administrative actions
- Input validation and error handling

## Technology Stack

- Java 21
- Java Swing
- JDBC
- MySQL 8
- Maven
- BCrypt
- VS Code
- Git and GitHub

## Project Architecture

The project follows a layered architecture:

```text
User Interface
      |
      v
Service Layer
      |
      v
DAO Layer
      |
      v
JDBC
      |
      v
MySQL Database
```

### Main Packages

```text
com.bishal.bank
├── config
├── dao
├── exception
├── model
├── service
├── ui
└── util
```

## Project Structure

```text
securebank-college
├── database
│   └── setup_database.sql
├── src
│   └── main
│       ├── java
│       │   └── com
│       │       └── bishal
│       │           └── bank
│       └── resources
│           ├── db.properties
│           └── db.properties.example
├── pom.xml
├── README.md
└── .gitignore
```

## Database Tables

The project uses the following MySQL tables:

- `users`
- `accounts`
- `transactions`
- `login_logs`
- `audit_logs`

## Database Configuration

The actual database configuration file is not uploaded to GitHub because it may contain local credentials.

A sample configuration file is provided:

```text
src/main/resources/db.properties.example
```

Create a copy of this file and rename it to:

```text
db.properties
```

Then update the values:

```properties
db.driver=com.mysql.cj.jdbc.Driver
db.url=jdbc:mysql://localhost:3306/college_banking_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
db.username=YOUR_MYSQL_USERNAME
db.password=YOUR_MYSQL_PASSWORD
```

## Database Setup

1. Open MySQL Workbench or MySQL Command Line.
2. Create the database using:

```sql
CREATE DATABASE college_banking_db;
```

3. Select the database:

```sql
USE college_banking_db;
```

4. Run the SQL file:

```text
database/setup_database.sql
```

5. Update the local `db.properties` file with your MySQL username and password.

## Default Administrator Login

For demonstration purposes, the application contains a default administrator account.

```text
Email: admin@securebank.com
Password: Admin@123
```

These credentials are intended only for local educational testing.

## Build the Project

Open the terminal inside the project root folder and run:

```powershell
mvn clean package
```

A successful build generates the executable JAR file inside:

```text
target
```

## Run the Application

Run the generated JAR using:

```powershell
java -jar .\target\securebank-college.jar
```

## Main Application Workflow

```text
Customer Registration
        |
        v
Pending Administrator Approval
        |
        v
Administrator Approves Customer
        |
        v
Bank Account Automatically Created
        |
        v
Customer Login
        |
        v
Deposit / Withdrawal / Transfer
        |
        v
Transaction History and Audit Logs
```

## Fund Transfer Process

The transfer operation uses database transaction management.

```text
Start Database Transaction
        |
        v
Lock Sender and Receiver Accounts
        |
        v
Validate Sender Balance
        |
        v
Debit Sender Account
        |
        v
Credit Receiver Account
        |
        v
Create Transaction Records
        |
        v
Commit Transaction
```

If any operation fails, the complete transaction is rolled back.

## Tested Functionalities

The following functionalities were manually tested:

- Successful customer registration
- Duplicate registration validation
- Login restriction before administrator approval
- Customer approval
- Customer rejection
- Automatic account creation
- Successful customer login
- Successful administrator login
- Deposit transaction
- Withdrawal transaction
- Insufficient balance validation
- Customer-to-customer fund transfer
- Transaction history
- Profile update
- Password change
- Customer blocking
- Blocked customer login restriction
- Customer unblocking
- Administrator transaction monitoring
- Audit-log creation

## Screenshots

Project screenshots are included in the college project report and submission package.

Screenshots demonstrate:

- Login screen
- Registration screen
- Administrator dashboard
- Customer dashboard
- Deposit operation
- Withdrawal operation
- Fund transfer
- Transaction history
- Customer management
- Block and unblock operations
- Audit logs
- MySQL database records

## Future Enhancements

- Spring Boot REST API
- React frontend
- JWT authentication
- Email verification
- OTP-based transaction verification
- Beneficiary management
- Daily transfer limits
- PDF account statements
- Docker deployment
- Unit and integration testing
- Cloud deployment

## Disclaimer

SecureBank is an educational banking simulation developed for academic purposes.

It does not:

- Process real money
- Connect to a real banking network
- Provide real banking services
- Perform real KYC verification
- Store real financial credentials

Only dummy data should be used while testing the application.

## Author

**Bishal Jaiswal**