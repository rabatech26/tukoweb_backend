CREATE TABLE products (
  slug VARCHAR(180) PRIMARY KEY,
  name_en VARCHAR(160) NOT NULL,
  name_sw VARCHAR(160) NOT NULL,
  description_en TEXT NOT NULL,
  description_sw TEXT NOT NULL,
  image_path VARCHAR(500),
  published BOOLEAN NOT NULL DEFAULT TRUE
);

INSERT INTO products (slug, name_en, name_sw, description_en, description_sw, image_path, published) VALUES
('wakala-guard', 'Wakala Guard', 'Wakala Guard', 'Protect your kiosk against scams.', 'Linda kibanda chako dhidi ya utapeli.', '/images/wakala-guard.webp', TRUE),
('tuko-watoto', 'Tuko Watoto', 'Tuko Watoto', 'Designed with family safety in mind.', 'Imeundwa kwa kuzingatia usalama wa familia.', NULL, TRUE);
