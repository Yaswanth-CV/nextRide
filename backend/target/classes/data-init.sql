-- Initialize default admin account
-- This will run automatically on first startup if no admin exists
-- Default Admin Credentials:
-- Email: admin@nextride.com
-- Password: admin123

-- Note: This uses BCrypt hash for password "admin123"
-- If this doesn't work, use the /api/auth/create-admin endpoint instead

INSERT INTO users (email, password, role) 
SELECT 'admin@nextride.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'admin@nextride.com');
