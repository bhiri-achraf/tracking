CREATE TABLE trolley_position (
                                  id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                  trolley_id   bigint           NOT NULL REFERENCES trolley (id) ON DELETE CASCADE,
                                  latitude     double precision NOT NULL CHECK (latitude BETWEEN -90 AND 90),
                                  longitude    double precision NOT NULL CHECK (longitude BETWEEN -180 AND 180),
                                  recorded_at  timestamptz      NOT NULL,
                                  received_at  timestamptz      NOT NULL DEFAULT now()
);

CREATE INDEX idx_trolley_position_trolley_recorded
    ON trolley_position (trolley_id, recorded_at DESC);