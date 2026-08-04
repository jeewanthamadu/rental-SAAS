# Quick Start Guide - Spring Boot with MySQL

## 🚀 Super Quick Start (3 Steps)

### 1. Install & Start MySQL
```bash
# macOS
brew install mysql
brew services start mysql

# Ubuntu/Linux
sudo apt install mysql-server
sudo systemctl start mysql

# Windows: Download and install from mysql.com
```

### 2. Configure (Optional - Default works!)
The application uses these defaults:
- **Database**: `springdb` (auto-created)
- **Username**: `root`
- **Password**: `root`

If your MySQL has different credentials, edit:
`src/main/resources/application.properties`

### 3. Run the Application
```bash
./gradlew bootRun
```

**That's it!** 🎉

The application will:
- ✅ Connect to MySQL
- ✅ Create the `springdb` database
- ✅ Create tables (`articles` and `users`)
- ✅ Populate with 10 articles and 8 users
- ✅ Start on http://localhost:8080

---

## ✅ Verify It's Working

### Check API endpoints:
```bash
# Get all articles
curl http://localhost:8080/api/articles

# Get all users  
curl http://localhost:8080/api/users
```

### Or open in browser:
- http://localhost:8080/api/articles
- http://localhost:8080/api/users

---

## 📊 View Database Data

```bash
mysql -u root -p
# Enter password: root

USE springdb;
SELECT * FROM articles;
SELECT * FROM users;
EXIT;
```

---

## 🔧 Common Issues

**Can't connect?**
```bash
# Make sure MySQL is running
brew services list | grep mysql        # macOS
sudo systemctl status mysql            # Linux
```

**Wrong password?**
- Update password in `application.properties`
- Or reset MySQL root password

**Need detailed help?**
- See `../MYSQL_SETUP_GUIDE.md` for complete instructions

---

## 🎯 What You Get

After starting:
- **10 Articles** about tech topics (Next.js, React, Spring Boot, etc.)
- **8 Users** with sample data
- **Full REST API** at `/api/articles` and `/api/users`
- **Automatic database creation** - no manual setup needed!

---

## 📱 Test with Frontend

Start the Next.js frontend:
```bash
cd ../NextJsProject
npm install
npm run dev
```

Open http://localhost:3000 and click "Go to Page Two" to see articles from MySQL!

---

**Happy Coding! 🚀**
