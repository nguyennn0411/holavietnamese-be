-- Guest vocabulary search and the virtual typing card are not part of the approved demo flow.
-- Keep the learner vocabulary module unchanged; only hide the guest navigation entry.
UPDATE site_menu_items
SET enabled = FALSE
WHERE code = 'GUEST_VOCABULARY';
