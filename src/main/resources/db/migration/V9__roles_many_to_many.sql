-- Replace the single users.role column (V8) with a many-to-many role model
ALTER TABLE users DROP COLUMN IF EXISTS role;

CREATE TABLE roles (
    name VARCHAR(30) PRIMARY KEY
);

INSERT INTO roles (name) VALUES ('USER'), ('ADMIN'), ('SUPER_ADMIN');

CREATE TABLE user_roles (
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role    VARCHAR(30) NOT NULL REFERENCES roles(name),
    PRIMARY KEY (user_id, role)
);

-- Every existing user keeps working as a plain USER
INSERT INTO user_roles (user_id, role) SELECT id, 'USER' FROM users;
