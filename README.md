# ActivityTracker

Activity tracking application with sessions, statistics, and PDF reports.

---

## Requirements

- **Java 21+** (download: https://adoptium.net/temurin/releases/?version=21)
- Windows, macOS, or Linux

---

## Quick Start

### 1. Install Java

1. Download Java 21 from link above
2. During installation: ✅ Set JAVA_HOME + ✅ Add to PATH
3. Verify:
   ```cmd
   java -version
   ```
   Should show version 21+

### 2. Extract Project

Extract `ActivityTracker.zip` to any folder (e.g., `C:\ActivityTracker`)

### 3. Compile

**Windows:**
```cmd
cd C:\ActivityTracker
compile.bat
```

**Linux/macOS:**
```bash
cd ActivityTracker
chmod +x compile.sh run.sh
./compile.sh
```

### 4. Run

**Windows:**
```cmd
run.bat
```

**Linux/macOS:**
```bash
./run.sh
```

---

## Alternative: Run as JAR File

### Build JAR (requires Apache Ant)

```cmd
ant fatjar
```

Creates: `build/dist/ActivityTracker-all.jar`

### Run JAR

**Console mode:**
```cmd
java -jar build\dist\ActivityTracker-all.jar
```

**Background mode (Windows):**
```cmd
javaw -jar build\dist\ActivityTracker-all.jar
```

**Note:** JAR file is ~30MB (includes all libraries)

---

## Features

- ✅ User registration with email verification
- ✅ Activity management (CRUD)
- ✅ Session tracking with 8 metrics (mood, energy, productivity, etc.)
- ✅ Duration tracking (MM:SS format)
- ✅ Statistics with filtering
- ✅ PDF report generation
- ✅ PostgreSQL sync (optional)

---

## Configuration

### Email Settings

Edit `resources/app.properties`:

```properties
smtp.host=smtp.gmail.com
smtp.port=587
smtp.username=your-email@gmail.com
smtp.password=your-app-password
```

**For Gmail:** Enable 2FA and generate App Password

### Console Email Mode (no SMTP)

**Windows:**
```cmd
set activitytracker.email.mode=console
run.bat
```

**Linux/macOS:**
```bash
export activitytracker.email.mode=console
./run.sh
```

---

## PostgreSQL Integration (Optional)

### Why PostgreSQL?

- Analytics and SQL queries
- Data backup
- **Optional** - app works without it

### Setup with Docker

#### 1. Install Docker Desktop

Download: https://www.docker.com/products/docker-desktop

#### 2. Start PostgreSQL

**Windows:**
```cmd
cd ActivityTracker\sonarqube
docker-compose up -d postgres
```

**Linux/macOS:**
```bash
cd ActivityTracker/sonarqube
docker-compose up -d postgres
```

#### 3. Verify Container

```cmd
docker ps
```

Should show: `activitytracker-postgres`

#### 4. Sync Data

1. Run application: `run.bat`
2. Log in
3. Menu option: **12. Database sync**
4. Select: **1. Sync activities to PostgreSQL**

### PostgreSQL Configuration

In `resources/app.properties`:

```properties
db.enabled=true
db.host=localhost
db.port=5432
db.name=activitytracker
db.user=postgres
db.password=postgres123
```

### View Data

**Option 1: DataGrip**
- Download: https://www.jetbrains.com/datagrip/
- Connect to: `localhost:5432`, database: `activitytracker`, user: `postgres`, password: `postgres123`

**Option 2: Command Line**
```cmd
docker exec -it activitytracker-postgres psql -U postgres -d activitytracker
```

Run SQL:
```sql
SELECT * FROM activities;
```

### Stop PostgreSQL

```cmd
cd sonarqube
docker-compose down
```

---

## Application Menu

```
ACTIVITIES
 ➤ 1. Create activity
 ➤ 2. List my activities
 ➤ 3. Edit activity
 ➤ 4. Delete activity

SESSIONS
 ➤ 5. Start session
 ➤ 6. Finish session
 ➤ 7. My sessions history

ANALYTICS
 ➤ 8. Statistics
 ➤ 9. Track productivity

REPORTS
 ➤ 10. Export PDF reports

ACCOUNT
 ➤ 11. Edit profile
 ➤ 12. Database sync
 ➤ 13. Log out
```

---

## Usage Example

1. **Register**: Option 1 → Enter email and password
2. **Verify email**: Option 2 → Enter 6-digit code
3. **Log in**: Option 3
4. **Create activity**: Option 1 → Enter name, description, type
5. **Start session**: Option 5 → Select activity
6. **Finish session**: Option 6 → Enter metrics (1-10) and duration (MM:SS)
7. **View statistics**: Option 8 → Filter by activity type
8. **Export PDF**: Option 10 → Choose report type

---

## Troubleshooting

### "java is not recognized"

Install Java 21+ and add to PATH (see Quick Start section)

### Compilation failed

1. Check Java version: `java -version` (must be 21+)
2. Check all JAR files exist in `lib/` folder (7 files)
3. Re-run: `compile.bat`

### Email not working

Use console mode (see Configuration section) or configure SMTP settings

### PostgreSQL connection failed

1. Check Docker is running: `docker ps`
2. Restart container: `docker-compose restart postgres`
3. Check credentials in `app.properties`

---

## Project Structure

```
ActivityTracker/
├── src/              # Source code
├── resources/        # Configuration (app.properties)
├── lib/              # Dependencies (7 JAR files)
├── db/               # PostgreSQL schema (init.sql)
├── sonarqube/        # Docker config (docker-compose.yml)
├── build/            # Compiled classes (auto-generated)
├── data/             # User data JSON files (auto-generated)
├── reports/          # PDF reports (auto-generated)
├── compile.bat       # Compilation script (Windows)
├── compile.sh        # Compilation script (Linux/Mac)
├── run.bat           # Run script (Windows)
├── run.sh            # Run script (Linux/Mac)
├── build.xml         # Ant build file
└── README.md         # This file
```

---

## Data Storage

All data stored in JSON files (`data/db/`):
- `users.json` - User accounts
- `activities.json` - Activities
- `sessions.json` - Sessions with metrics
- `email_tokens.json` - Verification codes

**Backup:** Copy `data/` folder regularly

---

**Enjoy tracking your activities!**