ALTER TABLE tasks ADD CONSTRAINT tasks_title_unique UNIQUE (title);
ALTER TABLE tasks ADD CONSTRAINT tasks_title_not_blank CHECK (length(trim(title)) > 0);
