ALTER TABLE tasks ALTER COLUMN user_id SET NOT NULL;

-- V4 used ON DELETE SET NULL, which cannot work on a NOT NULL column
ALTER TABLE tasks DROP CONSTRAINT tasks_user_fk;
ALTER TABLE tasks ADD CONSTRAINT tasks_user_fk
    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE;
