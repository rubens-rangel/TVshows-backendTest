CREATE TYPE role_enum AS ENUM ('ADMIN', 'USER');

CREATE TABLE users (
  id VARCHAR(36) PRIMARY KEY,
  username VARCHAR(100) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  role role_enum NOT NULL,
  enabled BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
  NEW.updated_at = NOW();
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_users_updated_at
BEFORE UPDATE ON users
FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- Admin (password: admin)
INSERT INTO users (id,username, password, role, enabled)
VALUES (
  '08b5a3a9-8874-4fd7-b79a-45c877a65f6e',
  'admin',
  '$2b$10$QNaKUnrKe7urU6gD4cmNc.7KRwX/M9JdQr0h2nqGTWA8ydwjbIruu',
  'ADMIN',
  TRUE
) ON CONFLICT DO NOTHING;

-- Usuário comum (senha: postman123)
INSERT INTO users (id, username, password, role, enabled)
VALUES (
  '6f0c5a2b-1d4e-4a9c-9f88-9b7c6d5e4a3f',
  'postman_user',
  '$2a$10$0TrtICcA2qd5i0YcoSvmsePmEoElja2zeTxO8Xf3bdA1XkOQ98Z/W',
  'USER',
  TRUE
) ON CONFLICT (username) DO NOTHING;