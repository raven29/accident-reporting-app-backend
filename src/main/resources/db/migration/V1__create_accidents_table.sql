CREATE SEQUENCE IF NOT EXISTS accident_record_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE IF NOT EXISTS accidents (
    id                    VARCHAR(36) PRIMARY KEY,
    record_number         BIGINT NOT NULL UNIQUE CHECK (record_number > 0),

    -- 1. Person who had the accident
    accident_person_role  VARCHAR(50)  NOT NULL,
    first_name            VARCHAR(255) NOT NULL,
    surname               VARCHAR(255) NOT NULL,
    address               VARCHAR(255) NOT NULL,
    postcode              VARCHAR(255) NOT NULL,
    contact_number        VARCHAR(255) NOT NULL,

    -- 2. Person logging the accident
    filler_first_name     VARCHAR(255) NOT NULL,
    filler_surname        VARCHAR(255) NOT NULL,
    filler_address        VARCHAR(255) NOT NULL,
    filler_postcode       VARCHAR(255) NOT NULL,
    filler_contact_number VARCHAR(255) NOT NULL,

    -- 3. About the accident
    date                  DATE NOT NULL,
    time                  TIME NOT NULL,
    location              VARCHAR(255) NOT NULL,
    visit_purpose         VARCHAR(255),
    description           VARCHAR(4000) NOT NULL,
    injury                VARCHAR(255),
    treatment_type        VARCHAR(100) NOT NULL,
    action_taken          VARCHAR(255),
    signature             VARCHAR(255) NOT NULL,
    sign_date             DATE NOT NULL,

    -- 5. Person/Employee involved
    person_signature      VARCHAR(255) NOT NULL,
    person_date           DATE,

    -- 6. Employer
    employer_signature    VARCHAR(255),
    employer_date         DATE,

    -- Other
    consent               BOOLEAN DEFAULT FALSE,
    reported_by           VARCHAR(255) DEFAULT ''
);

-- 7. Additional supporting information (append-only)
CREATE TABLE IF NOT EXISTS accident_additional_information (
    seq          BIGINT GENERATED ALWAYS AS IDENTITY,
    id           VARCHAR(36) PRIMARY KEY,
    accident_id  VARCHAR(36) NOT NULL REFERENCES accidents (id),
    information  VARCHAR(4000),
    signature    VARCHAR(255) NOT NULL,
    date         DATE NOT NULL
);

-- 4. Photos (entry_id is NULL for main accident photos)
CREATE TABLE IF NOT EXISTS accident_photos (
    id           VARCHAR(36) PRIMARY KEY,
    accident_id  VARCHAR(36) NOT NULL REFERENCES accidents (id),
    entry_id     VARCHAR(36) REFERENCES accident_additional_information (id),
    name         VARCHAR(255),
    type         VARCHAR(100),
    size         BIGINT CHECK (size <= 2097152),
    content      BYTEA NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_photos_accident ON accident_photos (accident_id);
CREATE INDEX IF NOT EXISTS idx_info_accident ON accident_additional_information (accident_id);
