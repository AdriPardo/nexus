CREATE TABLE prompts (
    id UUID PRIMARY KEY,
    type VARCHAR(40) NOT NULL,
    category VARCHAR(40) NOT NULL,
    text TEXT NOT NULL,
    adult_only BOOLEAN NOT NULL,
    min_participants INTEGER NOT NULL,
    max_participants INTEGER NOT NULL,
    content_rating VARCHAR(20) NOT NULL,
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE content_packs (
    id UUID PRIMARY KEY,
    slug VARCHAR(80) NOT NULL,
    name VARCHAR(120) NOT NULL,
    description TEXT NOT NULL,
    content_rating VARCHAR(20) NOT NULL,
    premium BOOLEAN NOT NULL,
    price_product_id VARCHAR(120),
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE UNIQUE INDEX uq_content_packs_slug ON content_packs (slug);

CREATE TABLE content_pack_context_types (
    pack_id UUID NOT NULL REFERENCES content_packs(id) ON DELETE CASCADE,
    context_type VARCHAR(20) NOT NULL,
    PRIMARY KEY (pack_id, context_type)
);

CREATE TABLE pack_prompts (
    pack_id UUID NOT NULL REFERENCES content_packs(id) ON DELETE CASCADE,
    prompt_id UUID NOT NULL REFERENCES prompts(id) ON DELETE CASCADE,
    position INTEGER NOT NULL,
    weight INTEGER NOT NULL,
    PRIMARY KEY (pack_id, prompt_id)
);

CREATE UNIQUE INDEX uq_pack_prompts_position ON pack_prompts (pack_id, position);

INSERT INTO prompts (
    id, type, category, text, adult_only, min_participants, max_participants, content_rating, metadata, status, created_at
) VALUES
(
    '4f816d00-0e0e-47df-8b07-d0ffbbd4c001',
    'DIRECT_QUESTION',
    'CONNECTION',
    'What is something small that makes you feel loved?',
    FALSE,
    2,
    8,
    'GENERAL',
    '{}'::jsonb,
    'ACTIVE',
    NOW()
),
(
    '4f816d00-0e0e-47df-8b07-d0ffbbd4c002',
    'SECRET_MATCH',
    'SPICY',
    'Choose the ideas you would genuinely want to try together.',
    TRUE,
    2,
    2,
    'ADULT',
    '{"options":["Weekend away","Role play","Late-night date","Spa night"]}'::jsonb,
    'ACTIVE',
    NOW()
);

INSERT INTO content_packs (
    id, slug, name, description, content_rating, premium, price_product_id, status, created_at
) VALUES
(
    'e51f73c8-eec3-4630-b7fd-18a8bf3d1001',
    'deep-connection',
    'Deep Connection',
    'Questions designed to deepen emotional connection in couples and close friendships.',
    'GENERAL',
    FALSE,
    NULL,
    'ACTIVE',
    NOW()
),
(
    'e51f73c8-eec3-4630-b7fd-18a8bf3d1002',
    'spicy',
    'Spicy',
    'Opt-in adult pack for couples who explicitly want a more provocative dynamic.',
    'ADULT',
    TRUE,
    NULL,
    'ACTIVE',
    NOW()
);

INSERT INTO content_pack_context_types (pack_id, context_type) VALUES
('e51f73c8-eec3-4630-b7fd-18a8bf3d1001', 'COUPLE'),
('e51f73c8-eec3-4630-b7fd-18a8bf3d1001', 'GROUP'),
('e51f73c8-eec3-4630-b7fd-18a8bf3d1001', 'PARTY'),
('e51f73c8-eec3-4630-b7fd-18a8bf3d1002', 'COUPLE');

INSERT INTO pack_prompts (pack_id, prompt_id, position, weight) VALUES
('e51f73c8-eec3-4630-b7fd-18a8bf3d1001', '4f816d00-0e0e-47df-8b07-d0ffbbd4c001', 1, 100),
('e51f73c8-eec3-4630-b7fd-18a8bf3d1002', '4f816d00-0e0e-47df-8b07-d0ffbbd4c002', 1, 100);
