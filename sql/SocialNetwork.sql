CREATE TABLE IF NOT EXISTS users (
                                     id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                     first_name VARCHAR NOT NULL,
                                     last_name  VARCHAR NOT NULL
);


CREATE TABLE IF NOT EXISTS friendships (
                                           id1          BIGINT REFERENCES users (id) ON DELETE CASCADE,
                                           id2          BIGINT REFERENCES users (id) ON DELETE CASCADE,
                                           friends_from TIMESTAMP NOT NULL,
                                           PRIMARY KEY (id1, id2),
                                           CHECK (id1 < id2)
);


CREATE TABLE IF NOT EXISTS friend_requests(
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    from_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    to_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    status VARCHAR(20) NOT NULL,
    date TIMESTAMP NOT NULL
);

INSERT INTO users (first_name, last_name)
SELECT v.first_name, v.last_name
FROM (VALUES ('Ana', 'Pop'), ('Mihai', 'Ionescu'), ('Ioana', 'Marin'),
             ('Ion', 'Pop'), ('Irina', 'Pop'), ('Dan', 'Matei'),
             ('Gabriel', 'Ivascu'), ('Maria', 'Harabagiu')) AS v(first_name, last_name)
WHERE NOT EXISTS (SELECT 1 FROM users u
                  WHERE u.first_name = v.first_name AND u.last_name = v.last_name);


INSERT INTO friendships (id1, id2, friends_from)
SELECT LEAST(a.id, b.id), GREATEST(a.id, b.id), CURRENT_TIMESTAMP
FROM (VALUES ('Ana', 'Pop', 'Mihai', 'Ionescu'),
             ('Ana', 'Pop', 'Ioana', 'Marin'),
             ('Ana', 'Pop', 'Ion', 'Pop'),
             ('Mihai', 'Ionescu', 'Ioana', 'Marin'),
             ('Ion', 'Pop', 'Irina', 'Pop')) AS p(f1, l1, f2, l2)
         JOIN users a ON a.first_name = p.f1 AND a.last_name = p.l1
         JOIN users b ON b.first_name = p.f2 AND b.last_name = p.l2
ON CONFLICT (id1, id2) DO NOTHING;


SELECT * FROM users ORDER BY id;
SELECT * FROM friendships ORDER BY id1, id2;
SELECT * FROM friend_requests;

TRUNCATE users RESTART IDENTITY CASCADE;