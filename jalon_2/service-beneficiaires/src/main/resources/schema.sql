ALTER TABLE tc_contacts ADD CONSTRAINT IF NOT EXISTS fk_contacts_owner
    FOREIGN KEY (beneficiary_id) REFERENCES tc_beneficiaries(id);
