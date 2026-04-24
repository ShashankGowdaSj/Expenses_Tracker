# 💰 Expense Tracker Dashboard

A full-stack Expense Management System built using **Java (JDBC), MySQL, and HTML/CSS/JavaScript**.
This project allows users to **add, view, update, delete, and analyze expenses** through a modern dashboard interface.

---

## 🚀 Features

* ➕ Add new expenses
* 📋 View all expenses in a table
* ✏️ Edit existing expenses
* 🗑️ Delete expenses
* 📊 Dashboard with **Total Amount & Entry Count**
* 📈 Visual analytics using **Charts (Pie & Bar)**
* 🔄 Real-time sync with MySQL database

---

## 🧠 Tech Stack

| Layer         | Technology            |
| ------------- | --------------------- |
| Frontend      | HTML, CSS, JavaScript |
| Backend       | Java (JDBC)           |
| Database      | MySQL                 |
| Visualization | Chart.js              |

---

## ⚙️ How It Works

```text
Frontend (HTML/JS)
        ↓ fetch()
Java Backend (Server.java using JDBC)
        ↓
MySQL Database
```

---

## 📂 Project Structure

```
Expenses_Tracker/
│
├── backend/
│   ├── Server.java
│   └── mysql-connector.jar
│
├── web/
│   └── index.html
│
└── src/
    └── ExpenseUI.java (CLI/Swing version)
```

---

## 🛠️ Setup Instructions

### 1. Clone the repository

```
git clone https://github.com/ShashankGowdaSj/Expenses_Tracker.git
```

---

### 2. Setup MySQL Database

```sql
CREATE DATABASE expense_manager;

USE expense_manager;

CREATE TABLE expenses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    amount DOUBLE,
    category VARCHAR(50),
    description VARCHAR(100),
    date DATE
);
```

---

### 3. Run Backend Server

Navigate to backend folder:

```
cd backend
```

Compile:

```
javac -cp ".;mysql-connector-j-9.7.0.jar" Server.java
```

Run:

```
java -cp ".;mysql-connector-j-9.7.0.jar" Server
```

---

### 4. Open Frontend

Open `index.html` in browser

---

## 🌐 API Endpoints

| Endpoint       | Description      |
| -------------- | ---------------- |
| `/expenses`    | Get all expenses |
| `/add`         | Add new expense  |
| `/delete?id=1` | Delete expense   |
| `/update`      | Update expense   |

---

## 📊 Screenshots

*Add your dashboard screenshots here*

---

## 🎯 Key Concepts Learned

* JDBC connectivity (Driver, Connection, PreparedStatement, ResultSet)
* CRUD operations in MySQL
* REST-like API handling using Java sockets
* Frontend-backend integration using Fetch API
* Data visualization with Chart.js

---

## 🚀 Future Improvements

* Convert backend to **Spring Boot (REST API)**
* Add **user authentication**
* Deploy project online
* Improve UI with **React / Tailwind**

---

## 👨‍💻 Author

Shashank SJ
GitHub: https://github.com/ShashankGowdaSj

---

## ⭐ If you like this project

Give it a star ⭐ on GitHub!
