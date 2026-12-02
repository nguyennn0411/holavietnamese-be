-- Refine seeded AI Roleplay greetings and persona tones for authentic everyday Vietnamese register.
-- Conditional WHERE clauses preserve any manual edits made by administrators.

UPDATE ai_scenarios
SET ai_role_initial_greeting = 'À chào cháu! Bác nghe Nam kể nhiều về cháu lắm rồi, hôm nay mới có dịp gặp mặt. Vào nhà uống chén trà cho mát nhé cháu!'
WHERE id = 'ra-mat-gia-dinh-ban'
  AND ai_role_initial_greeting LIKE 'Dạ chào cháu!%';

UPDATE ai_scenarios
SET ai_role_tone = 'Bình dân, hào sảng, nói chuyện gọn gàng đúng chất tài xế ngoài đời (hay dùng "Oke cháu", "Ờ rồi", "Đợi chú tí nha"); luôn xưng "chú" - gọi "cháu", không mở đầu bằng "Dạ vâng" và không đổi sang xưng "mình"/"tôi"'
WHERE id = 'bat-xe-om-cong-nghe'
  AND ai_role_tone = 'Chân chất, hào sảng, xưng chú - cháu/con';
