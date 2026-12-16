-- 255 leaves room for other hash algorithms and a {prefix}, e.g. Argon2
ALTER TABLE users ALTER COLUMN password_hash TYPE VARCHAR(255);
