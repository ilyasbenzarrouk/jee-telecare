ALTER TABLE tc_alerts ADD CONSTRAINT IF NOT EXISTS fk_alerts_owner
    FOREIGN KEY (protocol_id) REFERENCES tc_protocols(id);
