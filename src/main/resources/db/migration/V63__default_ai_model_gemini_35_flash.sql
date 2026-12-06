-- gemini-3.8-flash is often overloaded (503 / very slow replies); use gemini-3.5-flash as the default.
-- Admins can still pick gemini-3.8-flash again in AI Settings.
UPDATE ai_settings
SET active_model = 'gemini-3.5-flash'
WHERE active_model = 'gemini-3.8-flash';
