-- Existing accounts keep their credentials and join the original development team.
ALTER TABLE sec_users
    ADD COLUMN team_id UUID;
INSERT INTO teams(id, name, description)
SELECT '11111111-1111-1111-1111-111111111111', 'Команда разработки', 'Команда для существующих пользователей'
WHERE EXISTS (SELECT 1 FROM sec_users)
ON CONFLICT (id) DO NOTHING;
UPDATE sec_users
SET team_id = '11111111-1111-1111-1111-111111111111';
ALTER TABLE sec_users
    ALTER COLUMN team_id SET NOT NULL;
ALTER TABLE sec_users
    ADD CONSTRAINT fk_users_team FOREIGN KEY (team_id) REFERENCES teams (id);
CREATE INDEX idx_users_team ON sec_users (team_id);

ALTER TABLE tasks
    ADD COLUMN assignee_id UUID;
ALTER TABLE tasks
    ADD CONSTRAINT fk_tasks_assignee FOREIGN KEY (assignee_id) REFERENCES sec_users (id);
CREATE INDEX idx_tasks_assignee ON tasks (assignee_id);
