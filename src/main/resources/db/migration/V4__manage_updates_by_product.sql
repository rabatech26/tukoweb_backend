ALTER TABLE updates ADD COLUMN IF NOT EXISTS product_slug VARCHAR(180);
ALTER TABLE updates ADD COLUMN IF NOT EXISTS published BOOLEAN NOT NULL DEFAULT TRUE;
UPDATE updates SET product_slug = 'wakala-guard'
WHERE slug IN (
  'wakala-guard-batch-01-enclosure-finalized',
  'real-time-swahili-sheng-scam-detection-running-offline',
  'calm-de-escalation-instead-of-loud-alarms'
);
ALTER TABLE updates
  ADD CONSTRAINT fk_updates_product
  FOREIGN KEY (product_slug) REFERENCES products (slug) ON DELETE SET NULL;
CREATE INDEX IF NOT EXISTS idx_updates_product_slug ON updates (product_slug);
