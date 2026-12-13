-- Blog and Listening are no longer part of the product: drop their feature flags.
-- Deleting a flag sets feature_key to NULL on rows that still use it (ON DELETE SET NULL),
-- which would make them always visible: hide those rows first.
UPDATE site_menu_items SET enabled = FALSE WHERE feature_key IN ('BLOG', 'LISTENING');
UPDATE site_banners SET enabled = FALSE WHERE feature_key IN ('BLOG', 'LISTENING');
DELETE FROM site_feature_flags WHERE feature_key IN ('BLOG', 'LISTENING');
