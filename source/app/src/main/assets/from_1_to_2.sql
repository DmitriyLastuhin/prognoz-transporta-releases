CREATE TABLE listsforfavs (
    st_id INTEGER,
    st_type TEXT,
    rl_id INTEGER,
    UNIQUE(st_id, st_type, rl_id) ON CONFLICT REPLACE
    );