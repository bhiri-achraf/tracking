CREATE TABLE trolley_zone (
                              trolley_id  bigint NOT NULL REFERENCES trolley (id) ON DELETE CASCADE,
                              zone_id     bigint NOT NULL REFERENCES zone (id) ON DELETE CASCADE,

                              PRIMARY KEY (trolley_id, zone_id)
);

CREATE INDEX idx_trolley_zone_zone_id ON trolley_zone (zone_id);