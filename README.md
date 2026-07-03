# Money Tracker

A clean, modern, and lightweight Java Swing desktop application for personal finance management. Built with Java 1.8 and backed by a MySQL database, this application allows users to register, log in, track their income and expenses, and view interactive financial breakdowns.

## 🚀 Features

- **User Authentication**: Secure registration and login flow for personal financial data security.
- **Financial Dashboard**: Real-time display of total balance, total income, and total expenses.
- **Transaction Tracker**: Log new income and expense entries with descriptions, custom categories, and dates.
- **Pagination**: View recent transactions list in a clean paginated view.
- **Statistics**: Visual category-wise breakdown of both income and expenses.
- **Auto DB Setup**: Automatic schema and database generation on first launch.

## 🛠️ Technology Stack

- **Language**: Java 1.8 (compatible with JDK 8+)
- **UI Framework**: Java Swing (strictly using JFrames for layout)
- **Database**: MySQL 8.x
- **Driver**: JDBC (MySQL Connector/J 9.7.0)

## 🔧 Prerequisites & Installation

### 1. Database Configuration
Make sure you have MySQL server running on your system (default port `3306`).
* The default database connection credentials are:
  - **Username**: `root`
  - **Password**: `root`
* *(Optional)* If your MySQL credentials are different, edit lines 22-23 in `src/moneytracker/db/DatabaseConnection.java` to match your system.

### 2. How to Run
#### Run in VS Code:
1. Open the project folder in VS Code.
2. Ensure you have the **Extension Pack for Java** installed.
3. Open `src/moneytracker/MoneyTracker.java` and click **Run**.

#### Run via Terminal (PowerShell):
```powershell
# Compile the files
$files = Get-ChildItem -Path src -Filter *.java -Recurse | Select-Object -ExpandProperty FullName
javac -d build -cp lib/mysql-connector-j-9.7.0.jar $files

# Launch the program
java -cp "build;lib/mysql-connector-j-9.7.0.jar" moneytracker.MoneyTracker
```

---

## 👩‍💻 Developer

**Palak Agarwal**
* Email: [agarwalpalak2005@gmail.com](mailto:agarwalpalak2005@gmail.com)
* GitHub: [Palak2005agarwal](https://github.com/Palak2005agarwal)
