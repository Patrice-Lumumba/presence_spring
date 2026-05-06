CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE IF NOT EXISTS qr_tokens (
  id           UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  session_id   UUID NOT NULL,
  token_hmac   VARCHAR(512) NOT NULL UNIQUE,
  expire_a     TIMESTAMPTZ NOT NULL,
  utilise      BOOLEAN DEFAULT FALSE,
  utilise_a    TIMESTAMPTZ,
  utilise_par  UUID,
  created_at   TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS presences (
  id             UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  utilisateur_id UUID NOT NULL,
  session_id     UUID NOT NULL,
  pointe_a       TIMESTAMPTZ DEFAULT NOW(),
  methode        VARCHAR(20) DEFAULT 'qr_scan'
                 CHECK (methode IN ('qr_scan','manuel_admin','rattrapage')),
  valide_par     UUID,
  note           TEXT,
  created_at     TIMESTAMPTZ DEFAULT NOW(),
  UNIQUE(utilisateur_id, session_id)
);

CREATE INDEX idx_qr_session  ON qr_tokens(session_id);
CREATE INDEX idx_qr_hmac     ON qr_tokens(token_hmac);
CREATE INDEX idx_qr_expire   ON qr_tokens(expire_a);
CREATE INDEX idx_pres_user   ON presences(utilisateur_id);
CREATE INDEX idx_pres_session ON presences(session_id);
CREATE INDEX idx_pres_date   ON presences(pointe_a);
