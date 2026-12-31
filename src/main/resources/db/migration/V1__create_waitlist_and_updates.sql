CREATE TABLE IF NOT EXISTS waitlist (
  id BIGSERIAL PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(150) NOT NULL,
  phone VARCHAR(16) NOT NULL,
  consented_at TIMESTAMPTZ NOT NULL,
  policy_version VARCHAR(32) NOT NULL,
  CONSTRAINT uk_waitlist_email UNIQUE (email)
);

ALTER TABLE waitlist ADD COLUMN IF NOT EXISTS consented_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE waitlist ADD COLUMN IF NOT EXISTS policy_version VARCHAR(32) NOT NULL DEFAULT '2026-12';
CREATE UNIQUE INDEX IF NOT EXISTS uk_waitlist_email ON waitlist (email);

CREATE TABLE IF NOT EXISTS updates (
  slug VARCHAR(180) PRIMARY KEY,
  title_en VARCHAR(300) NOT NULL,
  title_sw VARCHAR(300) NOT NULL,
  excerpt_en TEXT NOT NULL,
  excerpt_sw TEXT NOT NULL,
  body_en TEXT NOT NULL,
  body_sw TEXT NOT NULL
);

INSERT INTO updates (slug, title_en, title_sw, excerpt_en, excerpt_sw, body_en, body_sw) VALUES
('wakala-guard-batch-01-enclosure-finalized', 'Wakala Guard Batch 01 Enclosure Finalized for Dar es Salaam', 'Kasha la Wakala Guard Batch 01 limekamilika kwa Dar es Salaam', 'Testing far-field Swahili microphone pickup inside high-noise street kiosks with zero internet dependency.', 'Tunajaribu kunasa sauti ya Kiswahili kutoka mbali ndani ya vibanda vyenye kelele nyingi bila kutegemea intaneti.', 'Content coming soon', 'Maudhui yanakuja hivi karibuni'),
('real-time-swahili-sheng-scam-detection-running-offline', 'Real-Time Swahili & Sheng Scam Detection Running Offline', 'Utambuzi wa utapeli kwa Kiswahili na Sheng unaendelea bila intaneti', 'Our local edge model spots urgent social-engineering scripts in milliseconds before PIN entry.', 'Mfumo wetu wa ndani hutambua mbinu za udanganyifu wa kijamii kabla ya kuweka PIN.', 'Content coming soon', 'Maudhui yanakuja hivi karibuni'),
('calm-de-escalation-instead-of-loud-alarms', 'Why Tuko Uses Calm De-escalation Instead of Loud Alarms', 'Kwa nini Tuko hutumia utulivu badala ya ving’ora vikubwa', 'Discreet agent-only warnings let mobile money operators decline fraudulent transactions safely.', 'Tahadhari za siri kwa wakala husaidia kukataa miamala ya udanganyifu kwa utulivu.', 'Content coming soon', 'Maudhui yanakuja hivi karibuni'),
('why-tuko-ai-exists', 'Why Tuko AI Exists: “Tuko Kwa Ajili Yako”', 'Kwa nini Tuko AI ipo: “Tuko Kwa Ajili Yako”', 'Building bank-grade security credibility for everyday East African commerce without cloud surveillance.', 'Tunajenga ulinzi unaoaminika kwa biashara za kila siku Afrika Mashariki bila ufuatiliaji wa wingu.', 'Content coming soon', 'Maudhui yanakuja hivi karibuni')
ON CONFLICT (slug) DO NOTHING;
