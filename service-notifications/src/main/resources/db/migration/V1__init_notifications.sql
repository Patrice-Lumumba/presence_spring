CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE IF NOT EXISTS rappels (
  id             UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  utilisateur_id UUID NOT NULL,
  type           VARCHAR(30) NOT NULL
                 CHECK (type IN ('absence','fin_inscription','renouvellement')),
  canal          VARCHAR(20) DEFAULT 'whatsapp'
                 CHECK (canal IN ('whatsapp','sms','les_deux')),
  statut         VARCHAR(20) DEFAULT 'en_attente'
                 CHECK (statut IN ('en_attente','envoye','echec','ignore')),
  reference_id   UUID,
  contenu        TEXT,
  envoye_a       TIMESTAMPTZ,
  tentatives     INT DEFAULT 0,
  created_at     TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX idx_rappel_user   ON rappels(utilisateur_id);
CREATE INDEX idx_rappel_statut ON rappels(statut);
CREATE INDEX idx_rappel_type   ON rappels(type);
