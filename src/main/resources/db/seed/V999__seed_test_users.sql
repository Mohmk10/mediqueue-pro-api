-- ============================================
-- SEED DATA - TEST USERS
-- Password for all users: Test123!
-- BCrypt hash generated with cost factor 10
-- ============================================

-- Admin User
INSERT INTO users (id, email, phone, password_hash, role, email_verified, phone_verified, is_active, created_at, updated_at)
VALUES (
    'a0000000-0000-0000-0000-000000000001',
    'admin@mediqueue.com',
    '+221770000001',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZqQBrkHx5gv1IdPLqy3kKFsJv1Uu.',
    'ADMIN',
    true,
    true,
    true,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (email) DO NOTHING;

-- Doctor User
INSERT INTO users (id, email, phone, password_hash, role, email_verified, phone_verified, is_active, created_at, updated_at)
VALUES (
    'd0000000-0000-0000-0000-000000000001',
    'doctor@mediqueue.com',
    '+221770000002',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZqQBrkHx5gv1IdPLqy3kKFsJv1Uu.',
    'DOCTOR',
    true,
    true,
    true,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (email) DO NOTHING;

-- Patient User
INSERT INTO users (id, email, phone, password_hash, role, email_verified, phone_verified, is_active, created_at, updated_at)
VALUES (
    'p0000000-0000-0000-0000-000000000001',
    'patient@mediqueue.com',
    '+221770000003',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZqQBrkHx5gv1IdPLqy3kKFsJv1Uu.',
    'PATIENT',
    true,
    true,
    true,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (email) DO NOTHING;

-- Secretary User
INSERT INTO users (id, email, phone, password_hash, role, email_verified, phone_verified, is_active, created_at, updated_at)
VALUES (
    's0000000-0000-0000-0000-000000000001',
    'secretary@mediqueue.com',
    '+221770000004',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZqQBrkHx5gv1IdPLqy3kKFsJv1Uu.',
    'SECRETARY',
    true,
    true,
    true,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (email) DO NOTHING;

-- Clinic
INSERT INTO clinics (id, name, address, city, phone, email, is_active, created_at, updated_at)
VALUES (
    'c0000000-0000-0000-0000-000000000001',
    'Clinique MediQueue Demo',
    '123 Avenue Cheikh Anta Diop',
    'Dakar',
    '+221338001234',
    'contact@clinique-demo.sn',
    true,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT DO NOTHING;

-- Doctor Profile
INSERT INTO doctors (id, user_id, clinic_id, first_name, last_name, speciality, license_number, bio, consultation_duration_minutes, is_accepting_patients, created_at, updated_at)
VALUES (
    'd0000000-0000-0000-0000-000000000001',
    'd0000000-0000-0000-0000-000000000001',
    'c0000000-0000-0000-0000-000000000001',
    'Amadou',
    'Diallo',
    'Medecine Generale',
    'SN-MED-2024-001',
    'Medecin generaliste avec 10 ans d''experience.',
    30,
    true,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT DO NOTHING;

-- Patient Profile
INSERT INTO patients (id, user_id, first_name, last_name, birth_date, gender, city, created_at, updated_at)
VALUES (
    'p0000000-0000-0000-0000-000000000001',
    'p0000000-0000-0000-0000-000000000001',
    'Fatou',
    'Ndiaye',
    '1990-05-15',
    'FEMALE',
    'Dakar',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT DO NOTHING;

-- Secretary Profile
INSERT INTO secretaries (id, user_id, clinic_id, first_name, last_name, created_at, updated_at)
VALUES (
    's0000000-0000-0000-0000-000000000001',
    's0000000-0000-0000-0000-000000000001',
    'c0000000-0000-0000-0000-000000000001',
    'Aissatou',
    'Ba',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT DO NOTHING;
