ALTER TABLE tasks ADD COLUMN user_id UUID;

ALTER TABLE tasks ADD CONSTRAINT tasks_user_fk
    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE SET NULL;

-- Postgres does not index foreign key columns automatically
CREATE INDEX tasks_user_id_idx ON tasks (user_id);
