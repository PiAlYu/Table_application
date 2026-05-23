CREATE TABLE IF NOT EXISTS schedule_entries (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    group_name TEXT NOT NULL,
    day_of_week INTEGER NOT NULL CHECK(day_of_week BETWEEN 0 AND 6),
    start_time TEXT NOT NULL,
    subject TEXT NOT NULL,
    importance REAL NOT NULL DEFAULT 0.5 CHECK(importance BETWEEN 0.0 AND 1.0),
    notify INTEGER NOT NULL DEFAULT 0 CHECK(notify IN (0, 1))
);

CREATE INDEX IF NOT EXISTS idx_schedule_group_day_time
    ON schedule_entries (group_name, day_of_week, start_time);
