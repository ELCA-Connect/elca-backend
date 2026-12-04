ALTER TABLE elca.health_measurement
ALTER COLUMN heart_rate_bpm TYPE INTEGER
        USING heart_rate_bpm::INTEGER,
    ALTER COLUMN spo2_percent TYPE INTEGER
        USING spo2_percent::INTEGER;