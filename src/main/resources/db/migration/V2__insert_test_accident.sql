INSERT INTO accidents (
    name, address, postcode, occupation,
    filler_name, filler_address, filler_postcode, filler_occupation,
    date, time, location, description, injury, signature, sign_date,
    consent, employee_signature, employee_date,
    employer_signature, employer_date,
    action_taken, reported_by
)
SELECT
    'John Smith', '1 High Street, London', 'SW1A 1AA', 'Warehouse operative',
    'Jane Doe', '2 Park Road, London', 'SW1A 2BB', 'Supervisor',
    DATE '2026-12-01', TIME '10:30:00', 'Warehouse, loading bay',
    'Test record: slipped on a wet floor while carrying a box.', 'Bruised knee', 'J. Smith', DATE '2026-12-01',
    TRUE, 'J. Smith', DATE '2026-12-01',
    'J. Brown', DATE '2026-12-02',
    '', ''
WHERE NOT EXISTS (SELECT 1 FROM accidents);
