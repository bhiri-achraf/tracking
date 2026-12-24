CREATE TABLE trolley
(
    id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code         varchar(50)  NOT NULL UNIQUE,
    name         varchar(150) NOT NULL,
    active       boolean      NOT NULL DEFAULT TRUE,
    last_seen_at timestamptz,
    created_at   timestamptz  NOT NULL DEFAULT now(),
    updated_at   timestamptz

);