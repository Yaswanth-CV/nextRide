# Database Schema Fix

## Issue
The database has a NOT NULL constraint on the `ENGINE_CC` column, but the application model allows NULL values.

## Solution

### Option 1: Recreate Database (Recommended for Development)
1. Stop the backend server
2. Delete the database files:
   - `backend/data/car_rental_db.mv.db`
   - `backend/data/car_rental_db.trace.db`
3. Restart the server - Hibernate will recreate the schema with correct constraints

### Option 2: Fix via H2 Console (Production)
1. Start the backend server
2. Open H2 Console: http://localhost:8080/h2-console
3. Connect with:
   - JDBC URL: `jdbc:h2:file:./data/car_rental_db`
   - Username: `sa`
   - Password: (empty)
4. Run this SQL:
   ```sql
   ALTER TABLE cars ALTER COLUMN engine_cc INTEGER NULL;
   ```

After fixing, restart the server.
