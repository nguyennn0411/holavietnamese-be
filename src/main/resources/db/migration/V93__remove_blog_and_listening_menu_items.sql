-- Blog and Listening are no longer part of the product: drop their sidebar entries.
DELETE FROM site_menu_items WHERE code IN ('GUEST_BLOG', 'LEARNER_BLOG', 'LEARNER_LISTENING');
