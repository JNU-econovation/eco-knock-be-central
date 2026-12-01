WITH shortcut_icon (normalized_target_url, icon_url) AS (
    VALUES
        ('eeos.econovation.kr', 'https://seaweedfs.surang.dev/buckets/eco-knock/uploads/default-shortcuts/eeos.png'),
        ('econovation.kr', 'https://seaweedfs.surang.dev/buckets/eco-knock/uploads/default-shortcuts/homepage.png'),
        ('jnu-econovation.github.io', 'https://seaweedfs.surang.dev/buckets/eco-knock/uploads/default-shortcuts/news.png'),
        ('band.us/band/67354065', 'https://seaweedfs.surang.dev/buckets/eco-knock/uploads/default-shortcuts/band.png'),
        ('github.com/jnu-econovation', 'https://seaweedfs.surang.dev/buckets/eco-knock/uploads/default-shortcuts/github.png'),
        ('zep.us/play/9pe7vx', 'https://seaweedfs.surang.dev/buckets/eco-knock/uploads/default-shortcuts/zep.png'),
        ('whozin.econovation.kr', 'https://seaweedfs.surang.dev/buckets/eco-knock/uploads/0/4cc20023-14ca-4f0a-852d-aec87d006759.png')
)
UPDATE default_overview_shortcut AS shortcut
SET icon_url   = shortcut_icon.icon_url,
    updated_at = NOW()
FROM shortcut_icon
WHERE REGEXP_REPLACE(REGEXP_REPLACE(LOWER(shortcut.target_url), '^https?://(www\.)?', ''), '/+$', '')
          = shortcut_icon.normalized_target_url;

WITH shortcut_icon (normalized_target_url, icon_url) AS (
    VALUES
        ('eeos.econovation.kr', 'https://seaweedfs.surang.dev/buckets/eco-knock/uploads/default-shortcuts/eeos.png'),
        ('econovation.kr', 'https://seaweedfs.surang.dev/buckets/eco-knock/uploads/default-shortcuts/homepage.png'),
        ('jnu-econovation.github.io', 'https://seaweedfs.surang.dev/buckets/eco-knock/uploads/default-shortcuts/news.png'),
        ('band.us/band/67354065', 'https://seaweedfs.surang.dev/buckets/eco-knock/uploads/default-shortcuts/band.png'),
        ('github.com/jnu-econovation', 'https://seaweedfs.surang.dev/buckets/eco-knock/uploads/default-shortcuts/github.png'),
        ('zep.us/play/9pe7vx', 'https://seaweedfs.surang.dev/buckets/eco-knock/uploads/default-shortcuts/zep.png'),
        ('whozin.econovation.kr', 'https://seaweedfs.surang.dev/buckets/eco-knock/uploads/0/4cc20023-14ca-4f0a-852d-aec87d006759.png')
)
UPDATE overview_shortcut AS shortcut
SET icon_url   = shortcut_icon.icon_url,
    updated_at = NOW()
FROM shortcut_icon
WHERE REGEXP_REPLACE(REGEXP_REPLACE(LOWER(shortcut.target_url), '^https?://(www\.)?', ''), '/+$', '')
          = shortcut_icon.normalized_target_url;
