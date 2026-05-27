# CARED — Caretaker Booking Platform

## Folder Structure
```
cared_final/
├── frontend/     ← Open index.html directly in browser
└── backend/      ← Spring Boot (Java 17 + MySQL)
```

---

## ▶ How to Run Frontend
Just open `frontend/index.html` in any browser.  
No server needed. Connects to backend at `http://localhost:8081`.  
If backend is offline → app runs in **demo mode** (login/OTP bypassed).

---

## ▶ How to Run Backend

### Step 1 — Install requirements
- Java 17+ → https://adoptium.net
- MySQL 8+ → https://dev.mysql.com/downloads/

### Step 2 — Create MySQL database
Open MySQL and run:
```sql
CREATE DATABASE cared_db;
```

### Step 3 — Configure database password
Open `backend/src/main/resources/application.properties`  
Change line 5 to your MySQL password:
```
spring.datasource.password=YOUR_MYSQL_PASSWORD_HERE
```

### Step 4 — Run the backend
Open terminal in the `backend/` folder:
```bash
# Windows:
mvnw.cmd spring-boot:run

# Mac/Linux:
chmod +x mvnw
./mvnw spring-boot:run
```
Backend starts at: **http://localhost:8081**  
Tables are created automatically on first run.

---

## 📧 Email / OTP Setup (Optional)
Without email config, OTP prints in the **terminal** — you can use it to verify manually.

To enable real email:
1. Go to your Google Account → Security → 2-Step Verification → **App Passwords**
2. Generate a password for "Mail"
3. In `application.properties`, fill in:
```
spring.mail.username=youremail@gmail.com
spring.mail.password=your_16_char_app_password
```

---

## 🔄 User Flow
```
Landing
  ├── "I Need a Caretaker" → Login/Signup Modal → OTP → Find Care → Caretakers → Profile
  │                                                          ↓ Price locked
  │                                                     Get Premium (₹199) → Payment
  │                                                          ↓
  │                                                     Chat + Book unlocked ✅
  │
  └── "I Am a Caretaker" → Login/Signup Modal → OTP → 4-step Apply Form → Dashboard
```

---

## 🔌 API Endpoints
| Method | URL | What it does |
|--------|-----|-------------|
| POST | /api/auth/register | Register new user |
| POST | /api/auth/login | Login → returns JWT |
| POST | /api/auth/send-otp?email= | Send OTP to email |
| POST | /api/auth/verify-otp?email=&otp= | Verify OTP |
| POST | /api/caretakers/apply-step1 | Save caretaker basic info |
| POST | /api/caretakers/apply | Full caretaker application |
| GET  | /api/caretakers?careType=&location= | Search caretakers |
| GET  | /api/caretakers/{id} | Get single caretaker |
| POST | /api/bookings | Create booking |
| GET  | /api/bookings/family/{id} | Family's bookings |
| GET  | /api/bookings/caretaker/{id} | Caretaker's bookings |
| POST | /api/reviews | Submit review |

---

## ⚠️ Common Issues

**"Port 8081 already in use"**  
Kill the process: `netstat -ano | findstr :8081` then `taskkill /PID <pid> /F`

**"Communications link failure" (MySQL)**  
Make sure MySQL service is running and password in `application.properties` is correct.

**OTP not received in email**  
Check terminal — OTP is printed there when email is not configured.
