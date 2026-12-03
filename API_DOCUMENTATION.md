# Enhanced CycleCare AI — Complete API Reference

All endpoints run on the PHP backend (`http://localhost/enhanced%20cyclecare%20ai_backend/` or `http://10.0.2.2/enhanced%20cyclecare%20ai_backend/`).

---

## 1. Authentication Module

### `POST auth/signup.php`
- **Method**: `POST`
- **Body**:
  ```json
  {
    "full_name": "Ananya Rao",
    "email": "ananya@example.com",
    "password": "Password123",
    "confirm_password": "Password123"
  }
  ```
- **Success (201)**:
  ```json
  { "success": true, "message": "Registration successful" }
  ```

### `POST auth/login.php`
- **Method**: `POST`
- **Body**:
  ```json
  {
    "email": "ananya@example.com",
    "password": "Password123"
  }
  ```
- **Success (200)**:
  ```json
  {
    "success": true,
    "message": "Login successful",
    "user": { "id": 1, "full_name": "Ananya Rao", "email": "ananya@example.com" }
  }
  ```

---

## 2. Profile & Preferences Module

### `GET profile/profile_fetch.php?user_id=1`
- **Method**: `GET`
- **Query**: `user_id=1`
- **Success (200)**: Returns user info, profile image path, and saved health & dietary attributes.

### `POST profile/profile_update_details.php`
- **Method**: `POST`
- **Body**:
  ```json
  {
    "user_id": 1,
    "full_name": "Ananya Rao",
    "age": "24 years",
    "cycle_length": "32 days",
    "period_length": "5 days",
    "dietary_preference": "Vegetarian",
    "food_allergies": "Peanuts",
    "preferred_meal_style": "Indian · Home-style"
  }
  ```
- **Success (200)**: Returns updated profile fields.

### `POST profile/account_delete.php`
- **Method**: `POST`
- **Body**:
  ```json
  {
    "user_id": 1,
    "password": "Password123",
    "confirm_phrase": "DELETE"
  }
  ```
- **Success (200)**: Permanently deletes user account, image files, and all historical health records.

---

## 3. Cycle Tracking Module

### `POST cycle/cycle_start.php`
- **Method**: `POST`
- **Body**:
  ```json
  {
    "user_id": 1,
    "period_start_date": "2026-10-25"
  }
  ```
- **Success (201)**: Starts a new cycle.

### `POST cycle/cycle_end.php`
- **Method**: `POST`
- **Body**:
  ```json
  {
    "user_id": 1,
    "cycle_id": 12,
    "period_end_date": "2026-10-30"
  }
  ```
- **Success (200)**: Records cycle conclusion.

### `GET cycle/cycle_history.php?user_id=1`
- **Method**: `GET`
- **Success (200)**: Returns chronological cycle records with start and end dates.

---

## 4. Symptom Tracking Module

### `POST symptoms/symptom_add.php`
- **Method**: `POST`
- **Body**:
  ```json
  {
    "user_id": 1,
    "symptom_name": "Cramps",
    "severity": "Moderate",
    "symptom_date": "2026-10-26",
    "notes": "Felt mild discomfort in the morning"
  }
  ```
- **Success (201)**: Saves symptom record.

### `GET symptoms/symptom_history.php?user_id=1`
- **Method**: `GET`
- **Success (200)**: Returns recent symptom logs.

### `POST symptoms/symptom_delete.php`
- **Method**: `POST`
- **Body**:
  ```json
  { "user_id": 1, "symptom_id": 5 }
  ```
- **Success (200)**: Deletes specific symptom log.

---

## 5. Analysis & Guidance Module

### `GET analysis/pattern_analysis.php?user_id=1`
- **Method**: `GET`
- **Success (200)**: Returns computed regularity metrics, interval statistics, and pattern insight cards.

### `GET guidance/personalized_recommendations.php?user_id=1`
- **Method**: `GET`
- **Success (200)**: Returns personalized action recommendations based on recorded symptoms and cycle rhythm.

### `GET reports/health_report.php?user_id=1`
- **Method**: `GET`
- **Success (200)**: Returns comprehensive report payload including cycle summary and risk observations.

---

## 6. Smart Reminders & Nutrition Module

### `GET reminders/reminder_preferences.php?user_id=1` & `POST reminders/reminder_preferences.php`
- **Method**: `GET` / `POST`
- **Body (POST)**:
  ```json
  {
    "user_id": 1,
    "period_tracking_enabled": true,
    "symptom_logging_enabled": true,
    "daily_wellness_enabled": false,
    "upcoming_period_enabled": true,
    "reminder_hour": 20,
    "reminder_minute": 0
  }
  ```

### `GET nutrition/meals.php?category={BREAKFAST|LUNCH|SNACK|DINNER}&search={query}`
- **Method**: `GET`
- **Success (200)**: Returns list of recipes with nutritional highlights, ingredients, instructions, and allergen substitutions.

### `GET nutrition/meal_details.php?title=Lentil`
- **Method**: `GET`
- **Success (200)**: Returns comprehensive recipe details.

### `GET nutrition/alternatives.php?category={Protein|Grains|Dairy}`
- **Method**: `GET`
- **Success (200)**: Returns ingredient substitutions and allergen safety notes.

### `POST nutrition/log_meal.php` & `GET nutrition/log_meal.php?user_id=1`
- **Method**: `POST` / `GET`
- **Body (POST)**:
  ```json
  {
    "user_id": 1,
    "meal_title": "Banana overnight oats",
    "meal_category": "BREAKFAST",
    "logged_date": "2026-10-26",
    "notes": "Followed as planned"
  }
  ```

