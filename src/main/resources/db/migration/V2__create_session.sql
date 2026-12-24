CREATE TABLE session (
                         id                 bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                         created_at         timestamptz NOT NULL DEFAULT now(),
                         updated_at         timestamptz NOT NULL DEFAULT now(),
                         user_id            bigint NOT NULL REFERENCES users (id) ON DELETE CASCADE,
                         refresh_token_hash varchar(64) NOT NULL UNIQUE,
                         user_agent         varchar(500),
                         ip                 varchar(45),
                         expires_at         timestamptz NOT NULL,
                         revoked_at         timestamptz
);

CREATE INDEX idx_session_user_id ON session (user_id);