INSERT INTO accidents (
    id, record_number,
    accident_person_role, first_name, surname, address, postcode, contact_number,
    filler_first_name, filler_surname, filler_address, filler_postcode, filler_contact_number,
    date, time, location, visit_purpose, description, injury, treatment_type, action_taken,
    signature, sign_date,
    person_signature, person_date,
    employer_signature, employer_date,
    consent, reported_by
)
SELECT
    '00000000-0000-4000-8000-000000000001', nextval('accident_record_seq'),
    'Employee of Apexon', 'John', 'Smith', '1 High Street, London', 'SW1A 1AA', '+44 7700 900001',
    'Jane', 'Doe', '2 Park Road, London', 'SW1A 2BB', '+44 7700 900002',
    DATE '2026-12-01', TIME '10:30:00', 'Warehouse, loading bay, 3 Dock Lane, London', NULL,
    'Test record: slipped on a wet floor while carrying a box.', 'Bruised knee',
    'First aid provided at the workplace', NULL,
    'Jane Doe', DATE '2026-12-01',
    'John Smith', DATE '2026-12-01',
    'J. Brown', DATE '2026-12-02',
    FALSE, ''
WHERE NOT EXISTS (SELECT 1 FROM accidents);
