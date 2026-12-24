CREATE TABLE users (
                       id             bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                       email          varchar(255) NOT NULL UNIQUE CHECK (email = lower(email)),
                       password_hash  varchar(255) NOT NULL,
                       first_name      varchar(150) NOT NULL,
                       last_name      varchar(150) NOT NULL,
                       role           varchar(20)  NOT NULL CHECK (role IN ('ADMIN', 'OPERATOR', 'VIEWER')),
                       active         boolean      NOT NULL DEFAULT true,
                       last_login_at  timestamptz,
                       created_at     timestamptz  NOT NULL DEFAULT now(),
                       updated_at     timestamptz
);
