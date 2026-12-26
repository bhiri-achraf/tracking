CREATE TABLE alert (
                       id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                       trolley_id   bigint           NOT NULL REFERENCES trolley (id) ON DELETE CASCADE,
                       latitude     double precision NOT NULL CHECK (latitude BETWEEN -90 AND 90),
                       longitude    double precision NOT NULL CHECK (longitude BETWEEN -180 AND 180),
                       left_at      timestamptz      NOT NULL,
                       returned_at  timestamptz
);

-- a trolley can have only one open alert
CREATE UNIQUE INDEX idx_alert_open_trolley
    ON alert (trolley_id) WHERE returned_at IS NULL;

CREATE INDEX idx_alert_left_at ON alert (left_at DESC);