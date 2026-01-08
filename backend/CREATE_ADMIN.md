# How to Create an Admin Account

## ✅ AUTOMATIC METHOD (Easiest - Already Implemented!)

**The system now automatically creates an admin account on startup!**

1. **Restart your backend server**
2. **Check the console** - you should see:
   ```
   ========================================
   ADMIN ACCOUNT CREATED!
   Email: admin@nextride.com
   Password: admin123
   ========================================
   ```
3. **Login with**:
   - Email: `admin@nextride.com`
   - Password: `admin123`
4. You'll see the **"Admin"** link in the navigation bar
5. Click it to access the admin dashboard and approve cars!

---

## Method 1: Create Admin via H2 Database Console (Manual)

1. **Start your backend server**
2. **Open H2 Console**: http://localhost:8080/h2-console
3. **Connect to database**:
   - JDBC URL: `jdbc:h2:file:./data/car_rental_db`
   - Username: `sa`
   - Password: (leave empty)
4. **Run this SQL** to create an admin account:
   ```sql
   INSERT INTO users (email, password, role) 
   VALUES ('admin@nextride.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN');
   ```
   (Password is: `admin123` - you can change it later)

5. **Login with**:
   - Email: `admin@nextride.com`
   - Password: `admin123`

## Method 2: Update Existing User to Admin

If you already have a user account, you can make it admin:

1. Open H2 Console (same as above)
2. Find your user's email in the `users` table
3. Run:
   ```sql
   UPDATE users SET role = 'ADMIN' WHERE email = 'your-email@example.com';
   ```

## Method 3: Use the API Endpoint

You can create an admin account via API:

**POST** `http://localhost:8080/api/auth/create-admin`
```json
{
  "email": "admin@nextride.com",
  "password": "admin123"
}
```

This will create a new admin account (if email doesn't exist).

## After Creating Admin Account

1. **Logout** from your current account (if logged in)
2. **Login** with the admin credentials
3. You'll see the **"Admin"** link in the navigation bar
4. Click **"Admin"** to access the admin dashboard
5. You can now **approve or reject** pending car listings

## Notes
- Admin role must be exactly "ADMIN" (uppercase)
- Only users with role="ADMIN" can see the Admin link in navigation
- Admin dashboard shows all cars waiting for approval
