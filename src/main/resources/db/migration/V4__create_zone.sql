CREATE TABLE zone (
                      id                bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                      name              varchar(150)     NOT NULL UNIQUE,
                      center_latitude   double precision NOT NULL CHECK (center_latitude BETWEEN -90 AND 90),
                      center_longitude  double precision NOT NULL CHECK (center_longitude BETWEEN -180 AND 180),
                      radius_meters     integer          NOT NULL CHECK (radius_meters > 0),
                      active            boolean          NOT NULL DEFAULT true,
                      created_at        timestamptz      NOT NULL DEFAULT now(),
                      updated_at        timestamptz
);