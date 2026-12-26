CREATE EXTENSION IF NOT EXISTS postgis;

-- the center of the zone as one point on the Earth: PostgreSQL fills it by itself
-- careful: longitude comes first, then latitude
ALTER TABLE zone
    ADD COLUMN center geography(Point, 4326)
        GENERATED ALWAYS AS (ST_Point(center_longitude, center_latitude, 4326)::geography) STORED;