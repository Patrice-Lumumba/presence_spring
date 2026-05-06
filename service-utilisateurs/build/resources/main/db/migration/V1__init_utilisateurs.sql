CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE IF NOT EXISTS utilisateurs (
  id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  fm_id       VARCHAR(50) UNIQUE,
  auth_id     UUID UNIQUE NOT NULL,
  nom         VARCHAR(100) NOT NULL,
  prenom      VARCHAR(100) NOT NULL,
  email       VARCHAR(255) NOT NULL UNIQUE,
  telephone   VARCHAR(20),
  whatsapp    VARCHAR(20),
  role        VARCHAR(20)  NOT NULL DEFAULT 'etudiant'
              CHECK (role IN ('etudiant','enseignant','benevole','admin','superadmin')),
  actif       BOOLEAN DEFAULT TRUE,
  created_at  TIMESTAMPTZ DEFAULT NOW(),
  updated_at  TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX idx_util_role  ON utilisateurs(role);
CREATE INDEX idx_util_email ON utilisateurs(email);
CREATE INDEX idx_util_fm    ON utilisateurs(fm_id);
