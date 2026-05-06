CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE IF NOT EXISTS cours (
  id             UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  fm_id          VARCHAR(50) UNIQUE,
  langue         VARCHAR(50) NOT NULL,
  niveau         VARCHAR(10) NOT NULL CHECK (niveau IN ('A1','A2','B1','B2','C1','C2')),
  salle          VARCHAR(50),
  heure_debut    TIME NOT NULL,
  heure_fin      TIME NOT NULL,
  jours_semaine  VARCHAR(100) NOT NULL,
  enseignant_id  UUID,
  actif          BOOLEAN DEFAULT TRUE,
  created_at     TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS inscriptions (
  id             UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  fm_id          VARCHAR(50) UNIQUE,
  utilisateur_id UUID NOT NULL,
  cours_id       UUID NOT NULL REFERENCES cours(id) ON DELETE CASCADE,
  date_debut     DATE NOT NULL,
  date_fin       DATE NOT NULL,
  statut         VARCHAR(20) DEFAULT 'actif'
                 CHECK (statut IN ('actif','suspendu','termine','annule')),
  created_at     TIMESTAMPTZ DEFAULT NOW(),
  UNIQUE(utilisateur_id, cours_id, date_debut)
);

CREATE TABLE IF NOT EXISTS sessions_cours (
  id           UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  cours_id     UUID NOT NULL REFERENCES cours(id) ON DELETE CASCADE,
  date_session DATE NOT NULL,
  statut       VARCHAR(20) DEFAULT 'planifie'
               CHECK (statut IN ('planifie','en_cours','termine','annule')),
  created_at   TIMESTAMPTZ DEFAULT NOW(),
  UNIQUE(cours_id, date_session)
);

CREATE INDEX idx_cours_actif     ON cours(actif);
CREATE INDEX idx_insc_utilisateur ON inscriptions(utilisateur_id);
CREATE INDEX idx_insc_cours       ON inscriptions(cours_id);
CREATE INDEX idx_insc_date_fin    ON inscriptions(date_fin);
CREATE INDEX idx_session_cours    ON sessions_cours(cours_id, date_session);
