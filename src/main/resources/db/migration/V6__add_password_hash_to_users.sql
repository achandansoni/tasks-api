-- Nullable on purpose: users who sign in through an external provider (Okta) have no local password
ALTER TABLE users ADD COLUMN password_hash VARCHAR(100);
