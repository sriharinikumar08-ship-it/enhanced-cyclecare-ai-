# Enhanced CycleCare AI — Setup & Deployment Guide

This guide details how to set up, configure, run, and test **Enhanced CycleCare AI** (Android App & PHP/MySQL Backend).

---

## 1. Prerequisites
- **Android Studio** (Ladybug or newer)
- **JDK 17 or JDK 21** (bundled JBR in Android Studio)
- **XAMPP** (Apache and MySQL)
- **Git** & **Postman** (optional, for direct API verification)

---

## 2. Backend Setup (XAMPP Apache & MySQL)

1. **Start XAMPP Control Panel**:
   - Start **Apache** service.
   - Start **MySQL** service.

2. **Verify Project Folder**:
   The backend files should reside in:
   ```
   C:\xampp\htdocs\enhanced cyclecare ai_backend\
   ```

3. **Import Database Schema**:
   - Open browser at `http://localhost/phpmyadmin/`
   - Click **Import**
   - Choose the master SQL script:
     ```
     C:\xampp\htdocs\enhanced cyclecare ai_backend\database\master_schema.sql
     ```
   - Click **Go**. This creates the `enhanced cyclecare ai_backend` database with all 9 normalized tables.

4. **Database Configuration (`config/config.php`)**:
   Ensure `C:\xampp\htdocs\enhanced cyclecare ai_backend\config\config.php` has:
   ```php
   $servername = "localhost";
   $username   = "root";
   $password   = "";
   $dbname     = "enhanced cyclecare ai_backend";
   ```

---

## 3. Android App Configuration

1. **Open Project**:
   - Launch Android Studio.
   - Choose **Open** -> `C:\Users\SCAD\AndroidStudioProjects\enhancedcyclecareai`.

2. **Configure API Base URL (`ApiConfig.kt`)**:
   File: `app/src/main/java/com/simats/enhancedcyclecareai/data/api/ApiConfig.kt`
   - For **Android Emulator**:
     ```kotlin
     const val BASE_URL = "http://10.0.2.2/enhanced%20cyclecare%20ai_backend/"
     ```
   - For **Physical Android Device (via Wi-Fi)**:
     Replace `10.0.2.2` with your PC's local LAN IP (e.g. `192.168.1.5`):
     ```kotlin
     const val BASE_URL = "http://192.168.1.5/enhanced%20cyclecare%20ai_backend/"
     ```

3. **Sync & Build**:
   In Android Studio, click **Sync Project with Gradle Files**.

4. **Run Application**:
   Select an active Android Emulator or physical device (USB Debugging enabled) and click **Run 'app'** (`Shift + F10`).

---

## 4. Running Verification Commands

Run from project root in terminal:

```powershell
# Run all unit tests
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'; .\gradlew.bat testDebugUnitTest

# Compile Kotlin code
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'; .\gradlew.bat compileDebugKotlin

# Build Debug APK
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'; .\gradlew.bat assembleDebug
```

Output APK will be located at:
```
app/build/outputs/apk/debug/app-debug.apk
```

