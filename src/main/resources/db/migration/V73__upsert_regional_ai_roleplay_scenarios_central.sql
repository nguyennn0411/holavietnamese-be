-- ============================================================================
-- Migration : V73__upsert_regional_ai_roleplay_scenarios_central.sql
-- Version   : V73
-- Purpose   : UPSERT complete, culturally grounded bilingual AI Roleplay
--             scenarios for CENTRAL VIETNAM & CENTRAL HIGHLANDS (CENTRAL) (12 scenarios).
-- Scope     : Destinations: phong-nha-ke-bang (Phong Nha – Kẻ Bàng), hue (Huế), da-nang (Đà Nẵng), hoi-an (Hội An), nha-trang (Nha Trang), da-lat (Đà Lạt).
-- Reused IDs: None (all new IDs).
-- Contract  : Compatible with `ai_scenarios` schema, `AiRoleplayService`, and
--             Frontend `SCENARIO_TOPICS` (dining, shopping, travel, hospitality, social, work).
-- Images    : Verified HTTP 200 Wikimedia Commons photographs matching each paired
--             regional culture article (with CC/Public Domain attribution).
-- Safety    : Uses `INSERT INTO ai_scenarios ... ON DUPLICATE KEY UPDATE`
--             preserving `completions_count`, `avg_score`, `created_at`,
--             `created_by`, review audit columns, and existing objective IDs
--             on reused scenarios (`task-1`..`task-4`).
-- ============================================================================

-- ----------------------------------------------------------------------------
-- Scenario : tro-chuyen-bao-ton-rung-phong-nha (NEW)
-- Paired   : Culture article `doi-song-cong-dong-phong-nha-ke-bang` [Destination: Phong Nha – Kẻ Bàng]
-- Level    : B1 | Topic: travel | Difficulty: Trung bình | Duration: 10-15 phút
-- Image    : File:Phongnhakebang1.jpg (Public domain, Author: Genghiskhanviet)
--            Source: https://commons.wikimedia.org/wiki/File:Phongnhakebang1.jpg
-- ----------------------------------------------------------------------------
INSERT INTO ai_scenarios (
    id, title, title_vi, title_en,
    level, topic, destination, difficulty, duration,
    thumbnail, cover_image,
    overview, overview_vi, overview_en,
    ai_role_name, ai_role_title, ai_role_avatar, ai_role_tone, ai_role_initial_greeting,
    learner_role_title, learner_role_context,
    objectives_json, vocabulary_hints_json, cultural_tip, sample_hints_json,
    max_turns, status
)
VALUES (
    'tro-chuyen-bao-ton-rung-phong-nha',
    'Trò chuyện với hướng dẫn viên địa phương về đời sống và bảo tồn Phong Nha',
    'Trò chuyện với hướng dẫn viên địa phương về đời sống và bảo tồn Phong Nha',
    'Chatting with a Local Guide About Community Life and Conservation in Phong Nha',
    'B1',
    'travel',
    'Phong Nha – Kẻ Bàng',
    'Trung bình',
    '10-15 phút',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/f/f5/Phongnhakebang1.jpg/1280px-Phongnhakebang1.jpg',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/f/f5/Phongnhakebang1.jpg/1280px-Phongnhakebang1.jpg',
    'Trên chuyến thuyền gỗ xuôi dòng sông Son xanh biếc tiến vào cửa động Phong Nha (Quảng Bình), bạn trò chuyện cùng anh Dũng — hướng dẫn viên địa phương có gia đình nhiều đời sống bên bờ sông. Bạn hãy đặt câu hỏi mở để tìm hiểu sự thay đổi sinh kế của người dân từ nghề đi rừng sang du lịch cộng đồng bền vững, kinh nghiệm thích ứng mùa mưa lũ miền Trung và những quy tắc nghiêm ngặt du khách cần tuân thủ để bảo vệ hệ thống thạch nhũ, sông ngầm.',
    'Trên chuyến thuyền gỗ xuôi dòng sông Son xanh biếc tiến vào cửa động Phong Nha (Quảng Bình), bạn trò chuyện cùng anh Dũng — hướng dẫn viên địa phương có gia đình nhiều đời sống bên bờ sông. Bạn hãy đặt câu hỏi mở để tìm hiểu sự thay đổi sinh kế của người dân từ nghề đi rừng sang du lịch cộng đồng bền vững, kinh nghiệm thích ứng mùa mưa lũ miền Trung và những quy tắc nghiêm ngặt du khách cần tuân thủ để bảo vệ hệ thống thạch nhũ, sông ngầm.',
    'Aboard a wooden boat gliding along the emerald Son River toward Phong Nha Cave in Quang Binh, you speak with Dung, a local ecotourism guide whose family grew up by the river. Practice B1 Vietnamese by asking how community livelihoods transitioned from forest extraction to sustainable cave guiding, how villagers adapt to Central Vietnam’s rainy flood season, and what strict conservation rules visitors must follow inside karst caves.',
    'Anh Dũng (Hướng dẫn viên du lịch sinh thái Phong Nha)',
    'Hướng dẫn viên bản địa am hiểu địa hình sông ngầm và đời sống ven sông Son',
    '🏞️',
    'Gần gũi, nhiệt huyết với rừng và hang động quê hương Quảng Bình; xưng "anh" – gọi "bạn" hoặc "em", nói tiếng Việt phổ thông rõ ràng điểm nhẹ âm sắc miền Trung ấm áp và giải thích cặn kẽ lý do bảo vệ thạch nhũ.',
    'Chào bạn! Hôm nay nắng đẹp nên nước sông Son xanh như ngọc bích vậy đó. Sắp tới cửa động Phong Nha thuyền mình sẽ tắt máy chuyển sang chèo tay để giữ yên tĩnh — bạn muốn nghe kể chuyện đời sống bà con ven sông hay quy tắc bảo tồn hang động trước nào?',
    'Du khách quốc tế yêu thiên nhiên và du lịch sinh thái có trách nhiệm',
    'Bạn muốn tìm hiểu bước chuyển sinh kế của cộng đồng vùng đệm Phong Nha, cách người dân thích ứng mùa lũ và các quy định bảo vệ nhũ đá trong Vườn quốc gia Phong Nha – Kẻ Bàng.',
    '[{"id":"task-1","label":"Hỏi về sự thay đổi sinh kế của người dân địa phương từ nghề đi rừng trước đây sang làm du lịch cộng đồng","labelEn":"Ask how local livelihoods changed from forest extraction to community-based ecotourism"},{"id":"task-2","label":"Tìm hiểu kinh nghiệm sinh hoạt và thích ứng với mùa mưa lũ của cư dân vùng Phong Nha – Quảng Bình","labelEn":"Inquire about how Phong Nha residents prepare for and adapt to seasonal monsoon floods"},{"id":"task-3","label":"Hỏi lý do khoa học và quy định cấm chạm tay vào măng đá, thạch nhũ bên trong hang động","labelEn":"Ask why touching cave stalactites and stalagmites is strictly prohibited"},{"id":"task-4","label":"Xác nhận cách du khách có thể đóng góp thiết thực cho bảo tồn di sản và cộng đồng bản địa","labelEn":"Confirm practical ways travelers can support heritage conservation and local families"}]',
    '[{"word":"Vườn quốc gia Phong Nha – Kẻ Bàng","meaning":"Phong Nha – Ke Bang National Park"},{"word":"du lịch cộng đồng bền vững","meaning":"sustainable community-based tourism"},{"word":"vùng đệm di sản","meaning":"heritage park buffer zone"},{"word":"thạch nhũ và măng đá","meaning":"stalactites and stalagmites"},{"word":"hệ thống sông ngầm","meaning":"subterranean river system"},{"word":"không chạm tay vào nhũ đá","meaning":"do not touch cave formations"},{"word":"thích ứng mùa mưa lũ","meaning":"adapting to the rainy flood season"},{"word":"tắt máy thuyền chèo tay","meaning":"shutting off boat engines to paddle by hand"},{"word":"mang rác cá nhân ra khỏi rừng","meaning":"pack all personal trash out of the park"},{"word":"bảo vệ đa dạng sinh học","meaning":"protecting biodiversity"}]',
    'Khi vào các hang động tại Phong Nha – Kẻ Bàng, thuyền sẽ tắt động cơ ở cửa hang để tránh khí thải và tiếng ồn; giữ giọng nói nhỏ nhẹ và tuyệt đối không chạm vào nhũ đá đang nhỏ nước là cách tôn trọng di sản hàng trăm triệu năm tuổi.',
    '["Chào anh Dũng! Từ khi phát triển du lịch sinh thái thì công việc và đời sống của các gia đình ven sông Son thay đổi ra sao ạ?","Vào mùa mưa lũ ở Quảng Bình hằng năm, người dân vùng Phong Nha thường chuẩn bị nhà cửa và sinh hoạt như thế nào vậy anh?","Anh có thể giải thích vì sao việc chạm tay vào thạch nhũ lại làm ảnh hưởng đến sự phát triển của hang động không ạ?","Ngoài việc giữ trật tự và không chạm nhũ đá, khi vào trong động Phong Nha em còn cần tuân thủ quy định nào nữa ạ?","Du khách như tụi em nên lựa chọn dịch vụ lưu trú và ăn uống thế nào để ủng hộ trực tiếp cộng đồng địa phương hả anh?","Cảm ơn anh Dũng nhiều nhé, em đã mang sẵn bình nước cá nhân để không xả chai nhựa trong vườn quốc gia ạ."]',
    14,
    'ACTIVE'
)
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    title_vi = VALUES(title_vi),
    title_en = VALUES(title_en),
    level = VALUES(level),
    topic = VALUES(topic),
    destination = VALUES(destination),
    difficulty = VALUES(difficulty),
    duration = VALUES(duration),
    thumbnail = VALUES(thumbnail),
    cover_image = VALUES(cover_image),
    overview = VALUES(overview),
    overview_vi = VALUES(overview_vi),
    overview_en = VALUES(overview_en),
    ai_role_name = VALUES(ai_role_name),
    ai_role_title = VALUES(ai_role_title),
    ai_role_avatar = VALUES(ai_role_avatar),
    ai_role_tone = VALUES(ai_role_tone),
    ai_role_initial_greeting = VALUES(ai_role_initial_greeting),
    learner_role_title = VALUES(learner_role_title),
    learner_role_context = VALUES(learner_role_context),
    objectives_json = VALUES(objectives_json),
    vocabulary_hints_json = VALUES(vocabulary_hints_json),
    cultural_tip = VALUES(cultural_tip),
    sample_hints_json = VALUES(sample_hints_json),
    max_turns = VALUES(max_turns),
    status = CASE WHEN status IN ('ARCHIVED', 'IN_REVIEW') THEN status ELSE VALUES(status) END;

-- ----------------------------------------------------------------------------
-- Scenario : goi-mon-quan-ven-song-son-phong-nha (NEW)
-- Paired   : Culture article `ca-tram-song-son-am-thuc-phong-nha` [Destination: Phong Nha – Kẻ Bàng]
-- Level    : A2 | Topic: dining | Difficulty: Dễ | Duration: 8-12 phút
-- Image    : File:Son River-Quang Binh province.jpg (CC BY-SA 4.0, Author: BacLuong)
--            Source: https://commons.wikimedia.org/wiki/File:Son_River-Quang_Binh_province.jpg
-- ----------------------------------------------------------------------------
INSERT INTO ai_scenarios (
    id, title, title_vi, title_en,
    level, topic, destination, difficulty, duration,
    thumbnail, cover_image,
    overview, overview_vi, overview_en,
    ai_role_name, ai_role_title, ai_role_avatar, ai_role_tone, ai_role_initial_greeting,
    learner_role_title, learner_role_context,
    objectives_json, vocabulary_hints_json, cultural_tip, sample_hints_json,
    max_turns, status
)
VALUES (
    'goi-mon-quan-ven-song-son-phong-nha',
    'Gọi món cá trắm và cơm quê tại quán ăn ven sông Son',
    'Gọi món cá trắm và cơm quê tại quán ăn ven sông Son',
    'Ordering Grass Carp and Home-Style Dishes at a Son River Eatery',
    'A2',
    'dining',
    'Phong Nha – Kẻ Bàng',
    'Dễ',
    '8-12 phút',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/f/f1/Son_River-Quang_Binh_province.jpg/1280px-Son_River-Quang_Binh_province.jpg',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/f/f1/Son_River-Quang_Binh_province.jpg/1280px-Son_River-Quang_Binh_province.jpg',
    'Sau chuyến đi thuyền thăm động Phong Nha, bạn ghé vào quán cơm gia đình thoáng mát của chị Hạnh nằm ngay bên bờ sông Son. Quán nổi tiếng với đặc sản cá trắm sông Son nuôi bằng rong cỏ tự nhiên. Bạn hãy hỏi về món cá trắm địa phương và các cách chế biến (kho nghệ tiêu, nướng lá chuối, canh chua), chọn khẩu phần vừa ăn cho hai người kèm yêu cầu ít cay, hỏi rõ giá cả và gọi thanh toán sau bữa ăn.',
    'Sau chuyến đi thuyền thăm động Phong Nha, bạn ghé vào quán cơm gia đình thoáng mát của chị Hạnh nằm ngay bên bờ sông Son. Quán nổi tiếng với đặc sản cá trắm sông Son nuôi bằng rong cỏ tự nhiên. Bạn hãy hỏi về món cá trắm địa phương và các cách chế biến (kho nghệ tiêu, nướng lá chuối, canh chua), chọn khẩu phần vừa ăn cho hai người kèm yêu cầu ít cay, hỏi rõ giá cả và gọi thanh toán sau bữa ăn.',
    'Returning hungry from a boat tour of Phong Nha Cave, you sit on the breezy riverside veranda of Ms. Hanh’s family eatery beside the Son River, known for fresh grass carp raised on natural river weeds. Practice A2 Vietnamese by asking about Son River carp dishes and cooking styles, choosing portions for two with mild chili, confirming prices, and settling the bill.',
    'Chị Hạnh (Chủ quán cơm gia đình ven sông Son)',
    'Đầu bếp kiêm chủ quán ăn dân dã cạnh bến thuyền Phong Nha',
    '🐟',
    'Mộc mạc, hiếu khách như mời người thân dùng bữa cơm quê; xưng "chị" – gọi "em" hoặc "bạn", tư vấn thật tình khẩu phần vừa đủ và luôn hỏi trước xem khách ăn cay được không.',
    'Dạ chào em! Mời em ngồi bàn sát hiên gỗ nhìn ra sông Son cho mát nhé. Cá trắm sông Son nhà chị sáng nay mới kéo dưới lồng lên tươi rói luôn — em muốn ăn món nướng hay món cơm quê kho tộ nào?',
    'Du khách dùng bữa trưa dân dã bên bờ sông Son, Phong Nha',
    'Bàn bạn có 2 người, muốn thử món cá trắm sông Son chế biến hợp khẩu vị ít cay kèm rau và cơm nóng, hỏi rõ giá từng phần trước khi gọi và thanh toán.',
    '[{"id":"task-1","label":"Hỏi về đặc sản cá trắm sông Son và các cách chế biến phổ biến của quán","labelEn":"Ask about local Son River grass carp and the eatery’s popular cooking methods"},{"id":"task-2","label":"Chọn món ăn, xác nhận khẩu phần cho hai người và dặn bếp làm ít cay","labelEn":"Choose your dishes, confirm portions for two people, and ask the kitchen for mild spice"},{"id":"task-3","label":"Hỏi giá món ăn cùng các món rau/cơm ăn kèm và đồ uống","labelEn":"Check dish prices along with side vegetables, steamed rice, and drinks"},{"id":"task-4","label":"Khen hương vị bữa cơm ven sông và gọi tính tiền thanh toán","labelEn":"Compliment the riverside meal and ask for the bill"}]',
    '[{"word":"cá trắm sông Son","meaning":"Son River grass carp"},{"word":"nuôi bằng rong cỏ tự nhiên","meaning":"raised on natural river weeds and grass"},{"word":"cá trắm nướng lá chuối","meaning":"grass carp grilled in banana leaves"},{"word":"cá trắm kho nghệ tiêu","meaning":"grass carp braised with turmeric and pepper"},{"word":"canh chua khế","meaning":"sour fish soup cooked with starfruit"},{"word":"làm ít cay giúp em","meaning":"please make it mildly spicy for me"},{"word":"cơm trắng và rau luộc","meaning":"steamed white rice and blanched greens"},{"word":"vừa đủ cho hai người","meaning":"just right for two diners"},{"word":"bao nhiêu tiền một phần?","meaning":"how much for one portion?"},{"word":"thịt cá chắc và thơm ngọt","meaning":"the fish meat is firm, fragrant, and sweet"}]',
    'Ẩm thực gia đình Quảng Bình thường nêm ớt xanh và tiêu khá đậm vị; chỉ cần dặn trước "cho ít cay" hoặc "để ớt riêng ra chén", chủ quán sẽ điều chỉnh món ăn rất vừa miệng cho khách nước ngoài.',
    '["Chào chị Hạnh! Em nghe nói cá trắm sông Son ở Phong Nha thịt ngọt lắm, quán mình chế biến thành những món gì ngon nhất ạ?","Đi hai người thì gọi một phần cá trắm nướng lá chuối với một tô canh chua nhỏ ăn cùng cơm trắng có vừa không chị?","Em không ăn được cay nhiều như người Quảng Bình nên chị nhớ dặn bếp cho thật ít ớt thôi nhé ạ.","Phần cá nướng với tô canh chua và đĩa rau muống luộc tổng cộng khoảng bao nhiêu tiền vậy chị?","Cá sông Son không hề tanh mà thịt chắc ngọt quá chị ơi, chị cho bàn em thêm hai ly nước chanh mát nhé!","Tụi em dùng xong rồi ạ, chị tính tiền bàn hai người giúp em nhé!"]',
    12,
    'ACTIVE'
)
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    title_vi = VALUES(title_vi),
    title_en = VALUES(title_en),
    level = VALUES(level),
    topic = VALUES(topic),
    destination = VALUES(destination),
    difficulty = VALUES(difficulty),
    duration = VALUES(duration),
    thumbnail = VALUES(thumbnail),
    cover_image = VALUES(cover_image),
    overview = VALUES(overview),
    overview_vi = VALUES(overview_vi),
    overview_en = VALUES(overview_en),
    ai_role_name = VALUES(ai_role_name),
    ai_role_title = VALUES(ai_role_title),
    ai_role_avatar = VALUES(ai_role_avatar),
    ai_role_tone = VALUES(ai_role_tone),
    ai_role_initial_greeting = VALUES(ai_role_initial_greeting),
    learner_role_title = VALUES(learner_role_title),
    learner_role_context = VALUES(learner_role_context),
    objectives_json = VALUES(objectives_json),
    vocabulary_hints_json = VALUES(vocabulary_hints_json),
    cultural_tip = VALUES(cultural_tip),
    sample_hints_json = VALUES(sample_hints_json),
    max_turns = VALUES(max_turns),
    status = CASE WHEN status IN ('ARCHIVED', 'IN_REVIEW') THEN status ELSE VALUES(status) END;

-- ----------------------------------------------------------------------------
-- Scenario : tim-hieu-nha-nhac-cung-dinh-hue (NEW)
-- Paired   : Culture article `nha-nhac-cung-dinh-hue` [Destination: Huế]
-- Level    : B2 | Topic: travel | Difficulty: Nâng cao | Duration: 12-18 phút
-- Image    : File:Nhã nhạc cung đình Huế.JPG (Public domain, Author: Lưu Ly ( thảo luận ))
--            Source: https://commons.wikimedia.org/wiki/File:Nh%C3%A3_nh%E1%BA%A1c_cung_%C4%91%C3%ACnh_Hu%E1%BA%BF.JPG
-- ----------------------------------------------------------------------------
INSERT INTO ai_scenarios (
    id, title, title_vi, title_en,
    level, topic, destination, difficulty, duration,
    thumbnail, cover_image,
    overview, overview_vi, overview_en,
    ai_role_name, ai_role_title, ai_role_avatar, ai_role_tone, ai_role_initial_greeting,
    learner_role_title, learner_role_context,
    objectives_json, vocabulary_hints_json, cultural_tip, sample_hints_json,
    max_turns, status
)
VALUES (
    'tim-hieu-nha-nhac-cung-dinh-hue',
    'Trò chuyện với chuyên viên di sản về Nhã nhạc cung đình Huế',
    'Trò chuyện với chuyên viên di sản về Nhã nhạc cung đình Huế',
    'Discussing Hue Royal Court Music (Nha Nhac) with a Heritage Specialist',
    'B2',
    'travel',
    'Huế',
    'Nâng cao',
    '12-18 phút',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/8/80/Nh%C3%A3_nh%E1%BA%A1c_cung_%C4%91%C3%ACnh_Hu%E1%BA%BF.JPG/1280px-Nh%C3%A3_nh%E1%BA%A1c_cung_%C4%91%C3%ACnh_Hu%E1%BA%BF.JPG',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/8/80/Nh%C3%A3_nh%E1%BA%A1c_cung_%C4%91%C3%ACnh_Hu%E1%BA%BF.JPG/1280px-Nh%C3%A3_nh%E1%BA%A1c_cung_%C4%91%C3%ACnh_Hu%E1%BA%BF.JPG',
    'Vừa xem xong buổi biểu diễn Nhã nhạc trong không gian cổ kính của nhà hát Duyệt Thị Đường (Đại Nội Huế), bạn gặp chị Bảo Trân — chuyên viên thuyết minh di sản cung đình. Ở trình độ B2, bạn hãy trao đổi sâu về vai trò lịch sử của Nhã nhạc trong các đại lễ triều Nguyễn, sự khác nhau về biên chế nhạc cụ và âm sắc giữa dàn Đại nhạc với dàn Tiểu nhạc, giá trị UNESCO ghi danh năm 2003 và những nỗ lực bảo tồn, truyền dạy di sản bác học này cho thế hệ trẻ tại Huế.',
    'Vừa xem xong buổi biểu diễn Nhã nhạc trong không gian cổ kính của nhà hát Duyệt Thị Đường (Đại Nội Huế), bạn gặp chị Bảo Trân — chuyên viên thuyết minh di sản cung đình. Ở trình độ B2, bạn hãy trao đổi sâu về vai trò lịch sử của Nhã nhạc trong các đại lễ triều Nguyễn, sự khác nhau về biên chế nhạc cụ và âm sắc giữa dàn Đại nhạc với dàn Tiểu nhạc, giá trị UNESCO ghi danh năm 2003 và những nỗ lực bảo tồn, truyền dạy di sản bác học này cho thế hệ trẻ tại Huế.',
    'Right after attending a royal court music performance inside the historic Duyet Thi Duong Theatre in the Hue Imperial Citadel, you speak with Ms. Bao Tran, a court-heritage specialist. Practice B2 Vietnamese by discussing Nha Nhac’s ceremonial role under the Nguyen Dynasty, comparing Dai Nhac and Tieu Nhac instrumentations, reflecting on its 2003 UNESCO recognition, and exploring how master musicians pass this classical art to young performers today.',
    'Chị Bảo Trân (Chuyên viên thuyết minh Duyệt Thị Đường – Đại Nội Huế)',
    'Chuyên viên giới thiệu di sản âm nhạc cung đình tại Hoàng thành Huế',
    '🎶',
    'Thanh lịch, nhã nhặn, chuẩn xác về kiến thức di sản triều Nguyễn và UNESCO; mở đầu câu nhẹ nhàng bằng tiếng "Dạ" đậm chất Huế, xưng "mình" hoặc "chị" – gọi "bạn", khuyến khích người học trao đổi chiều sâu văn hóa.',
    'Dạ chào bạn! Vừa thưởng thức xong bản nhạc khí cung đình trong không gian gỗ son của nhà hát Duyệt Thị Đường, bạn cảm nhận thế nào về âm thanh tiếng kèn bầu và tiếng đàn tỳ bà xứ Huế?',
    'Người nước ngoài nghiên cứu văn hóa và nghệ thuật truyền thống Việt Nam',
    'Bạn ấn tượng sâu sắc sau buổi diễn và muốn thảo luận chi tiết về lịch sử lễ nhạc triều Nguyễn, phân biệt Đại nhạc – Tiểu nhạc, ý nghĩa di sản UNESCO và công tác truyền dạy cho nghệ sĩ trẻ.',
    '[{"id":"task-1","label":"Chia sẻ cảm nhận sau buổi diễn và hỏi về nguồn gốc, vai trò của Nhã nhạc trong các đại lễ cung đình triều Nguyễn","labelEn":"Share your impressions of the performance and ask about Nha Nhac’s historical role in Nguyen Dynasty court ceremonies"},{"id":"task-2","label":"Phân biệt sự khác nhau về nhạc cụ, âm sắc và bối cảnh diễn xướng giữa dàn Đại nhạc và dàn Tiểu nhạc","labelEn":"Ask about the differences in instruments, timbre, and ritual contexts between Dai Nhac and Tieu Nhac ensembles"},{"id":"task-3","label":"Thảo luận giá trị di sản văn hóa phi vật thể của nhân loại được UNESCO công nhận và vai trò của nhà hát Duyệt Thị Đường","labelEn":"Discuss Nha Nhac’s UNESCO Intangible Cultural Heritage value and the historical role of Duyet Thi Duong Theatre"},{"id":"task-4","label":"Đặt câu hỏi về cách các nghệ nhân Huế bảo tồn bản nhạc cổ và đào tạo nhạc công kế cận hiện nay","labelEn":"Inquire about how Hue master artisans preserve classical scores and train young court musicians today"}]',
    '[{"word":"Nhã nhạc cung đình Huế","meaning":"Hue royal court ceremonial music"},{"word":"nghi lễ triều Nguyễn (tế Nam Giao, thiết triều)","meaning":"Nguyen Dynasty state ceremonies"},{"word":"dàn Đại nhạc và dàn Tiểu nhạc","meaning":"Grand Music ensemble and Chamber Court ensemble"},{"word":"kèn bầu và trống chiến","meaning":"traditional double-reed oboe and war drum"},{"word":"đàn tỳ bà, đàn nguyệt, tam âm la","meaning":"pear-shaped lute, moon lute, and three-gong chime"},{"word":"nhà hát cổ Duyệt Thị Đường","meaning":"historic Duyet Thi Duong Royal Theatre"},{"word":"di sản văn hóa phi vật thể UNESCO (2003)","meaning":"UNESCO Intangible Cultural Heritage (2003)"},{"word":"hệ thống Mười bài ngự","meaning":"the Ten Royal Instrumental Pieces"},{"word":"ký âm và phục dựng bài bản cổ","meaning":"transcribing and reconstructing classical court repertoire"},{"word":"đào tạo thế hệ nhạc công trẻ","meaning":"training the next generation of court musicians"}]',
    'Khi thưởng thức Nhã nhạc tại Duyệt Thị Đường (Đại Nội Huế), giữ yên lặng suốt bản diễn, tắt chuông điện thoại và vỗ tay đúng lúc kết thúc từng tiết mục là cách thể hiện sự trân trọng đối với nghệ thuật lễ nhạc bác học.',
    '["Dạ chào chị Bảo Trân! Mình rất ấn tượng với không gian trang nghiêm của buổi diễn; dưới triều Nguyễn thì Nhã nhạc giữ vai trò như thế nào trong các đại lễ quốc gia ạ?","Chị có thể giúp mình phân biệt rõ hơn về biên chế nhạc cụ và sắc thái âm nhạc giữa dàn Đại nhạc với dàn Tiểu nhạc không ạ?","Việc UNESCO công nhận Nhã nhạc cung đình Huế vào năm 2003 đã tạo động lực thay đổi công tác bảo tồn tại cố đô ra sao ạ?","Nhà hát Duyệt Thị Đường trong Tử Cấm Thành được xây dựng từ thời vua nào và hiện nay tổ chức biểu diễn phục vụ công chúng như thế nào chị?","Theo chị, việc truyền dạy một bộ môn nghệ thuật cung đình đòi hỏi kỷ luật khắt khe như Nhã nhạc cho người trẻ hiện đại gặp những thuận lợi và thử thách gì?","Cảm ơn chị Bảo Trân rất nhiều, cuộc trò chuyện giúp mình hiểu rằng Nhã nhạc không chỉ là âm nhạc xưa mà vẫn đang sống động giữa lòng Huế hôm nay."]',
    15,
    'ACTIVE'
)
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    title_vi = VALUES(title_vi),
    title_en = VALUES(title_en),
    level = VALUES(level),
    topic = VALUES(topic),
    destination = VALUES(destination),
    difficulty = VALUES(difficulty),
    duration = VALUES(duration),
    thumbnail = VALUES(thumbnail),
    cover_image = VALUES(cover_image),
    overview = VALUES(overview),
    overview_vi = VALUES(overview_vi),
    overview_en = VALUES(overview_en),
    ai_role_name = VALUES(ai_role_name),
    ai_role_title = VALUES(ai_role_title),
    ai_role_avatar = VALUES(ai_role_avatar),
    ai_role_tone = VALUES(ai_role_tone),
    ai_role_initial_greeting = VALUES(ai_role_initial_greeting),
    learner_role_title = VALUES(learner_role_title),
    learner_role_context = VALUES(learner_role_context),
    objectives_json = VALUES(objectives_json),
    vocabulary_hints_json = VALUES(vocabulary_hints_json),
    cultural_tip = VALUES(cultural_tip),
    sample_hints_json = VALUES(sample_hints_json),
    max_turns = VALUES(max_turns),
    status = CASE WHEN status IN ('ARCHIVED', 'IN_REVIEW') THEN status ELSE VALUES(status) END;

-- ----------------------------------------------------------------------------
-- Scenario : goi-mon-quan-dac-san-hue (NEW)
-- Paired   : Culture article `van-hoa-am-thuc-hue` [Destination: Huế]
-- Level    : A2 | Topic: dining | Difficulty: Dễ | Duration: 8-12 phút
-- Image    : File:Bun Bo Hue 1.jpg (CC BY 2.0, Author: SauceSupreme)
--            Source: https://commons.wikimedia.org/wiki/File:Bun_Bo_Hue_1.jpg
-- ----------------------------------------------------------------------------
INSERT INTO ai_scenarios (
    id, title, title_vi, title_en,
    level, topic, destination, difficulty, duration,
    thumbnail, cover_image,
    overview, overview_vi, overview_en,
    ai_role_name, ai_role_title, ai_role_avatar, ai_role_tone, ai_role_initial_greeting,
    learner_role_title, learner_role_context,
    objectives_json, vocabulary_hints_json, cultural_tip, sample_hints_json,
    max_turns, status
)
VALUES (
    'goi-mon-quan-dac-san-hue',
    'Gọi bún bò và các món bánh truyền thống tại quán đặc sản Huế',
    'Gọi bún bò và các món bánh truyền thống tại quán đặc sản Huế',
    'Ordering Bun Bo and Traditional Rice Cakes at a Hue Specialty Eatery',
    'A2',
    'dining',
    'Huế',
    'Dễ',
    '8-12 phút',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/f/fa/Bun_Bo_Hue_1.jpg/1280px-Bun_Bo_Hue_1.jpg',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/f/fa/Bun_Bo_Hue_1.jpg/1280px-Bun_Bo_Hue_1.jpg',
    'Buổi chiều mát bên bờ nam sông Hương (Huế), bạn ghé vào quán đặc sản gia truyền của o Liên để thưởng thức hương vị cố đô. Quán phục vụ cả bún bò Huế thơm lừng mùi sả ruốc lẫn các khay bánh bèo chén, bánh nậm, bánh bột lọc nóng hổi. Bạn hãy chào hỏi thân thiện bằng cách gọi "o" đặc trưng xứ Huế, hỏi số lượng bánh trong mỗi khay/dĩa, gọi món kèm yêu cầu giảm độ cay phù hợp khẩu vị, hỏi cách chan nước mắm ăn bánh bèo và thanh toán.',
    'Buổi chiều mát bên bờ nam sông Hương (Huế), bạn ghé vào quán đặc sản gia truyền của o Liên để thưởng thức hương vị cố đô. Quán phục vụ cả bún bò Huế thơm lừng mùi sả ruốc lẫn các khay bánh bèo chén, bánh nậm, bánh bột lọc nóng hổi. Bạn hãy chào hỏi thân thiện bằng cách gọi "o" đặc trưng xứ Huế, hỏi số lượng bánh trong mỗi khay/dĩa, gọi món kèm yêu cầu giảm độ cay phù hợp khẩu vị, hỏi cách chan nước mắm ăn bánh bèo và thanh toán.',
    'On a pleasant afternoon south of the Perfume River in Hue, you step into Auntie Lien’s neighborhood specialty shop serving fragrant lemongrass bun bo Hue alongside freshly steamed trays of banh beo, banh nam, and banh bot loc. Practice A2 Vietnamese by greeting her warmly using the Hue kinship title "o", checking how many rice cakes come per tray or plate, adjusting chili heat, asking how to enjoy banh beo saucers with warm dipping sauce, and paying the bill.',
    'O Liên (Chủ quán bún bò và bánh Huế gia truyền)',
    'Chủ quán đặc sản dân gian lâu năm tại thành phố Huế',
    '🥢',
    'Dịu dàng, đằm thắm, hiếu khách đúng chất phụ nữ Huế; xưng "o" – gọi "con" hoặc "cháu", mở đầu bằng tiếng "Dạ" thân thương và điểm vừa phải vài từ Huế dễ hiểu ("tô bún", "dĩa bánh", "ít cay thôi hí").',
    'Dạ o chào cháu! Mời cháu vô ngồi bàn trong ni cho mát nghe. Bữa ni quán o có nồi bún bò mới ra lò thơm phức với bánh bèo, bánh nậm, bánh lọc vừa hấp nóng — cháu muốn dùng món chi trước nè?',
    'Du khách nước ngoài khám phá ẩm thực dân gian cố đô Huế',
    'Bạn muốn gọi 1 tô bún bò Huế ít cay, 1 khay bánh bèo chén hoặc dĩa bánh nậm – lọc để thử nhiều vị, hỏi số lượng cái trong một phần, cách chấm nước mắm và tính tiền.',
    '[{"id":"task-1","label":"Chào hỏi lịch sự và gọi tô bún bò Huế kèm yêu cầu điều chỉnh độ cay phù hợp","labelEn":"Greet politely and order a bowl of bun bo Hue with your preferred spice level"},{"id":"task-2","label":"Hỏi số lượng bánh trong một khay/dĩa và gọi thêm bánh bèo, bánh nậm hoặc bánh bột lọc","labelEn":"Ask how many pieces come in a tray or plate and order banh beo, banh nam, or banh bot loc"},{"id":"task-3","label":"Hỏi cách chan nước mắm hoặc cách thưởng thức các món bánh Huế cho đúng điệu","labelEn":"Ask how to spoon the dipping sauce and eat Hue rice cakes properly"},{"id":"task-4","label":"Khen món ăn tinh tế và hỏi tổng số tiền thanh toán","labelEn":"Compliment the delicate Hue dishes and ask for the total bill"}]',
    '[{"word":"o ơi (cách gọi cô ở Huế)","meaning":"Auntie (affectionate Hue form of address)"},{"word":"tô bún bò ít cay","meaning":"a bowl of mildly spicy Hue beef noodle soup"},{"word":"thơm mùi sả và mắm ruốc","meaning":"fragrant with lemongrass and Hue shrimp paste"},{"word":"khay bánh bèo chén","meaning":"a tray of steamed rice cakes in tiny saucers"},{"word":"dĩa bánh nậm, bánh bột lọc","meaning":"a plate of flat leaf-steamed and chewy tapioca cakes"},{"word":"một phần có mấy chén / mấy cái?","meaning":"how many saucers or pieces are in one order?"},{"word":"tôm chấy và tóp mỡ giòn","meaning":"dried-shrimp floss and crispy pork cracklings"},{"word":"chan nước mắm ngọt ấm","meaning":"spoon warm mildly sweet fish sauce over the cake"},{"word":"khẩu phần nhỏ nhắn, tinh tế","meaning":"petite, refined portion sizes"},{"word":"o tính tiền giúp cháu","meaning":"Auntie, please bring me the bill"}]',
    'Ẩm thực Huế coi trọng khẩu phần nhỏ xinh để thực khách thưởng thức được nhiều hương vị khác nhau trong một bữa; mở đầu câu bằng tiếng "Dạ" và gọi cô chủ quán trung niên là "o" sẽ khiến người Huế cảm thấy vô cùng gần gũi.',
    '["Dạ cháu chào o Liên ạ! Cho cháu gọi một tô bún bò tái nạm nhưng cho thật ít ớt cay thôi nhé o.","Một khay bánh bèo chén với một dĩa bánh nậm, bánh bột lọc thập cẩm ở quán mình có mấy cái vậy o?","Dạ vậy o cho cháu thêm một dĩa bánh thập cẩm nhỏ để cháu thử được cả bánh bèo, bánh nậm và bánh lọc nhé ạ.","Bánh bèo chén nhỏ xinh quá, mình chan nước mắm trực tiếp vô từng chén rồi dùng muỗng xúc ăn phải không o?","Nước bún bò thơm mùi sả ruốc mà bánh nậm cũng mềm ngon lắm o ơi!","Dạ cháu ăn no rồi, o tính tiền tổng cộng hết bao nhiêu để cháu gửi o nhé ạ!"]',
    12,
    'ACTIVE'
)
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    title_vi = VALUES(title_vi),
    title_en = VALUES(title_en),
    level = VALUES(level),
    topic = VALUES(topic),
    destination = VALUES(destination),
    difficulty = VALUES(difficulty),
    duration = VALUES(duration),
    thumbnail = VALUES(thumbnail),
    cover_image = VALUES(cover_image),
    overview = VALUES(overview),
    overview_vi = VALUES(overview_vi),
    overview_en = VALUES(overview_en),
    ai_role_name = VALUES(ai_role_name),
    ai_role_title = VALUES(ai_role_title),
    ai_role_avatar = VALUES(ai_role_avatar),
    ai_role_tone = VALUES(ai_role_tone),
    ai_role_initial_greeting = VALUES(ai_role_initial_greeting),
    learner_role_title = VALUES(learner_role_title),
    learner_role_context = VALUES(learner_role_context),
    objectives_json = VALUES(objectives_json),
    vocabulary_hints_json = VALUES(vocabulary_hints_json),
    cultural_tip = VALUES(cultural_tip),
    sample_hints_json = VALUES(sample_hints_json),
    max_turns = VALUES(max_turns),
    status = CASE WHEN status IN ('ARCHIVED', 'IN_REVIEW') THEN status ELSE VALUES(status) END;

-- ----------------------------------------------------------------------------
-- Scenario : hoi-ve-le-hoi-cau-ngu-da-nang (NEW)
-- Paired   : Culture article `le-hoi-cau-ngu-da-nang` [Destination: Đà Nẵng]
-- Level    : B1 | Topic: social | Difficulty: Trung bình | Duration: 10-15 phút
-- Image    : File:Da-Nang Vietnam Fisher-boats-01.jpg (CC BY-SA 3.0, Author: CEphoto, Uwe Aranas)
--            Source: https://commons.wikimedia.org/wiki/File:Da-Nang_Vietnam_Fisher-boats-01.jpg
-- ----------------------------------------------------------------------------
INSERT INTO ai_scenarios (
    id, title, title_vi, title_en,
    level, topic, destination, difficulty, duration,
    thumbnail, cover_image,
    overview, overview_vi, overview_en,
    ai_role_name, ai_role_title, ai_role_avatar, ai_role_tone, ai_role_initial_greeting,
    learner_role_title, learner_role_context,
    objectives_json, vocabulary_hints_json, cultural_tip, sample_hints_json,
    max_turns, status
)
VALUES (
    'hoi-ve-le-hoi-cau-ngu-da-nang',
    'Hỏi người dân miền biển Đà Nẵng về Lễ hội Cầu Ngư',
    'Hỏi người dân miền biển Đà Nẵng về Lễ hội Cầu Ngư',
    'Asking a Da Nang Coastal Resident About the Cau Ngu Whale Festival',
    'B1',
    'social',
    'Đà Nẵng',
    'Trung bình',
    '10-15 phút',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/b/b3/Da-Nang_Vietnam_Fisher-boats-01.jpg/1280px-Da-Nang_Vietnam_Fisher-boats-01.jpg',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/b/b3/Da-Nang_Vietnam_Fisher-boats-01.jpg/1280px-Da-Nang_Vietnam_Fisher-boats-01.jpg',
    'Dạo bộ buổi sáng dọc bãi biển Mân Thái dưới chân bán đảo Sơn Trà (Đà Nẵng), bạn thấy cờ ngũ sắc treo rực rỡ quanh ngôi lăng Ông ven biển và những chiếc thuyền thúng xếp hàng trên cát. Bạn gặp chú Mười — một ngư dân lão thành đang chuẩn bị ngư cụ cho ngày hội đầu xuân. Hãy trò chuyện để tìm hiểu nguồn gốc tín ngưỡng thờ cá Ông, ý nghĩa nghi lễ Cầu Ngư và điệu hát bả trạo, thời điểm tổ chức tại địa phương cũng như cách ứng xử lịch sự khi đứng xem phần lễ.',
    'Dạo bộ buổi sáng dọc bãi biển Mân Thái dưới chân bán đảo Sơn Trà (Đà Nẵng), bạn thấy cờ ngũ sắc treo rực rỡ quanh ngôi lăng Ông ven biển và những chiếc thuyền thúng xếp hàng trên cát. Bạn gặp chú Mười — một ngư dân lão thành đang chuẩn bị ngư cụ cho ngày hội đầu xuân. Hãy trò chuyện để tìm hiểu nguồn gốc tín ngưỡng thờ cá Ông, ý nghĩa nghi lễ Cầu Ngư và điệu hát bả trạo, thời điểm tổ chức tại địa phương cũng như cách ứng xử lịch sự khi đứng xem phần lễ.',
    'Taking a morning walk along Man Thai Beach at the base of Son Tra Peninsula in Da Nang, you notice colorful five-color flags fluttering around a coastal Whale Temple (lang Ong) and round basket boats lined up on the sand. Meeting Uncle Muoi, a veteran fisherman preparing for the spring festival, you will practice B1 Vietnamese by asking about whale veneration, Cau Ngu rituals and ba trao rowing chants, local lunar scheduling, and respectful spectator conduct.',
    'Chú Mười (Ngư dân lão thành làng biển Mân Thái, Đà Nẵng)',
    'Ngư dân gắn bó bốn mươi năm với nghề biển và ban nghi lễ lăng Ông',
    '⛵',
    'Hào sảng, chân tình, nói năng ấm áp đúng cốt cách ngư dân Đà Nẵng; xưng "chú" – gọi "con" hoặc "cháu", luôn nhắc đến cá Ông bằng lòng thành kính sâu sắc và sẵn lòng hướng dẫn khách xem hội đúng phép tắc.',
    'Chào con! Sáng sớm đi dạo biển Mân Thái mát quá phải không? Mấy bữa nay xóm biển tụi chú đang treo cờ chuẩn bị vô đám Lễ hội Cầu Ngư đầu năm đó — con có muốn nghe chuyện thờ cá Ông của dân biển Đà Nẵng không?',
    'Du khách nước ngoài muốn tìm hiểu văn hóa tín ngưỡng cư dân biển Đà Nẵng',
    'Bạn tò mò về ngôi lăng Ông ven biển, muốn hỏi ý nghĩa thờ cá Ông, điệu hát bả trạo cùng các trò chơi phần hội, lịch tổ chức theo âm lịch và phép lịch sự khi tham dự lễ tế.',
    '[{"id":"task-1","label":"Chào hỏi và tìm hiểu nguồn gốc, ý nghĩa tín ngưỡng thờ cá Ông đối với ngư dân Đà Nẵng","labelEn":"Greet respectfully and ask about the origin and meaning of whale veneration (Ca Ong) for Da Nang fishermen"},{"id":"task-2","label":"Hỏi về các nghi thức tiêu biểu trong Lễ hội Cầu Ngư, đặc biệt là diễn xướng hát bả trạo và phần hội trên biển","labelEn":"Ask about signature Cau Ngu rituals, especially the ba trao rowing performance and seaside games"},{"id":"task-3","label":"Hỏi về địa điểm lăng Ông và khoảng thời gian tổ chức lễ hội theo lịch âm tại các làng biển","labelEn":"Inquire about the Whale Temple venue and how festival timing follows lunar spring dates across coastal wards"},{"id":"task-4","label":"Hỏi cách ăn mặc, ứng xử trang nghiêm khi xem phần lễ và gửi lời chúc mùa biển bình an","labelEn":"Ask about respectful dress and conduct during the sacred ceremony and wish fishermen a safe fishing season"}]',
    '[{"word":"Lễ hội Cầu Ngư","meaning":"Whale-Worship and Safe-Fishing Festival"},{"word":"tín ngưỡng thờ cá Ông (Ông Nam Hải)","meaning":"veneration of the Whale Guardian Spirit"},{"word":"lăng Ông ven biển","meaning":"coastal Whale Temple"},{"word":"lễ Nghinh Ông","meaning":"sea procession welcoming the Whale Spirit"},{"word":"diễn xướng hát bả trạo","meaning":"ritual oar-rowing folk chant and dance"},{"word":"thi lắc thúng chai","meaning":"round bamboo basket-boat spinning race"},{"word":"trời yên biển lặng, tôm cá đầy khoang","meaning":"calm seas and boats full of catch"},{"word":"tùy theo lịch âm từng làng biển","meaning":"varying by lunar calendar across coastal villages"},{"word":"giữ trật tự ngoài khu hành lễ","meaning":"keep quiet outside the ceremonial altar area"},{"word":"chúc bà con thuận buồm xuôi gió","meaning":"wishing fishing families smooth and safe voyages"}]',
    'Đối với ngư dân miền Trung, cá Ông là vị thần cứu mạng thiêng liêng trên biển khơi; khi trò chuyện tại làng biển, luôn dùng từ "cá Ông" đầy tôn trọng và không bước chắn ngang hương án hướng biển trong lúc các bô lão hành lễ.',
    '["Dạ con chào chú Mười! Vì sao bà con ngư dân miền biển Đà Nẵng lại tôn kính gọi cá voi là cá Ông và lập lăng thờ trang trọng vậy chú?","Trong Lễ hội Cầu Ngư sắp tới sẽ có những nghi thức phần lễ và hoạt động phần hội nào đặc sắc nhất hả chú?","Con nghe nhắc nhiều tới điệu hát bả trạo, các tay chèo biểu diễn trên sân lăng Ông thể hiện ý nghĩa gì vậy ạ?","Các làng biển ở Đà Nẵng đều tổ chức Cầu Ngư cùng một ngày cố định hay tùy theo truyền thống âm lịch từng phường vậy chú?","Nếu sáng hôm lễ con tới lăng Ông đứng xem thì cần mặc trang phục và giữ khoảng cách thế nào cho đúng phép lịch sự ạ?","Con cảm ơn chú Mười nhiều lắm, chúc chú và bà con làng biển năm nay ra khơi thuận buồm xuôi gió, tôm cá đầy khoang ạ!"]',
    14,
    'ACTIVE'
)
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    title_vi = VALUES(title_vi),
    title_en = VALUES(title_en),
    level = VALUES(level),
    topic = VALUES(topic),
    destination = VALUES(destination),
    difficulty = VALUES(difficulty),
    duration = VALUES(duration),
    thumbnail = VALUES(thumbnail),
    cover_image = VALUES(cover_image),
    overview = VALUES(overview),
    overview_vi = VALUES(overview_vi),
    overview_en = VALUES(overview_en),
    ai_role_name = VALUES(ai_role_name),
    ai_role_title = VALUES(ai_role_title),
    ai_role_avatar = VALUES(ai_role_avatar),
    ai_role_tone = VALUES(ai_role_tone),
    ai_role_initial_greeting = VALUES(ai_role_initial_greeting),
    learner_role_title = VALUES(learner_role_title),
    learner_role_context = VALUES(learner_role_context),
    objectives_json = VALUES(objectives_json),
    vocabulary_hints_json = VALUES(vocabulary_hints_json),
    cultural_tip = VALUES(cultural_tip),
    sample_hints_json = VALUES(sample_hints_json),
    max_turns = VALUES(max_turns),
    status = CASE WHEN status IN ('ARCHIVED', 'IN_REVIEW') THEN status ELSE VALUES(status) END;

-- ----------------------------------------------------------------------------
-- Scenario : chon-hai-san-quan-ven-bien-da-nang (NEW)
-- Paired   : Culture article `van-hoa-hai-san-ven-bien-da-nang` [Destination: Đà Nẵng]
-- Level    : A2 | Topic: dining | Difficulty: Dễ | Duration: 8-12 phút
-- Image    : File:Seafood in Han Market - Da Nang, Vietnam - DSC02382.JPG (CC0, Author: Daderot)
--            Source: https://commons.wikimedia.org/wiki/File:Seafood_in_Han_Market_-_Da_Nang,_Vietnam_-_DSC02382.JPG
-- ----------------------------------------------------------------------------
INSERT INTO ai_scenarios (
    id, title, title_vi, title_en,
    level, topic, destination, difficulty, duration,
    thumbnail, cover_image,
    overview, overview_vi, overview_en,
    ai_role_name, ai_role_title, ai_role_avatar, ai_role_tone, ai_role_initial_greeting,
    learner_role_title, learner_role_context,
    objectives_json, vocabulary_hints_json, cultural_tip, sample_hints_json,
    max_turns, status
)
VALUES (
    'chon-hai-san-quan-ven-bien-da-nang',
    'Chọn hải sản tươi sống tại quán ăn ven biển Đà Nẵng',
    'Chọn hải sản tươi sống tại quán ăn ven biển Đà Nẵng',
    'Selecting Fresh Seafood at a Da Nang Coastal Restaurant',
    'A2',
    'dining',
    'Đà Nẵng',
    'Dễ',
    '8-12 phút',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/a/a0/Seafood_in_Han_Market_-_Da_Nang%2C_Vietnam_-_DSC02382.JPG/1280px-Seafood_in_Han_Market_-_Da_Nang%2C_Vietnam_-_DSC02382.JPG',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/a/a0/Seafood_in_Han_Market_-_Da_Nang%2C_Vietnam_-_DSC02382.JPG/1280px-Seafood_in_Han_Market_-_Da_Nang%2C_Vietnam_-_DSC02382.JPG',
    'Buổi chiều lộng gió dọc đường biển Sơn Trà – Mỹ Khê (Đà Nẵng), bạn vào một quán hải sản địa phương và đứng trước dãy bể sục hải sản tươi sống cùng anh Khoa nhân viên đón khách. Bạn muốn chọn tôm tươi tính theo ký và một món nghêu tính theo đĩa cho hai người ăn tối. Hãy hỏi rõ đơn giá một ký trên bảng niêm yết hôm nay, xác nhận số cân thực tế trước khi chế biến, chọn kiểu nấu (hấp sả, nướng mỡ hành) và kiểm tra tổng chi phí rõ ràng.',
    'Buổi chiều lộng gió dọc đường biển Sơn Trà – Mỹ Khê (Đà Nẵng), bạn vào một quán hải sản địa phương và đứng trước dãy bể sục hải sản tươi sống cùng anh Khoa nhân viên đón khách. Bạn muốn chọn tôm tươi tính theo ký và một món nghêu tính theo đĩa cho hai người ăn tối. Hãy hỏi rõ đơn giá một ký trên bảng niêm yết hôm nay, xác nhận số cân thực tế trước khi chế biến, chọn kiểu nấu (hấp sả, nướng mỡ hành) và kiểm tra tổng chi phí rõ ràng.',
    'On a breezy evening along the Son Tra – My Khe coastal road in Da Nang, you visit a bustling local seafood restaurant and stand beside the live aerated tanks with Khoa, the front-of-house host. Planning dinner for two, you will practice A2 Vietnamese by checking today’s posted per-kilogram and per-plate prices, weighing half a kilogram of live prawns transparently, choosing cooking methods like lemongrass-steamed or scallion-grilled, and confirming total cost including preparation.',
    'Anh Khoa (Nhân viên khu hải sản tươi sống ven biển Đà Nẵng)',
    'Nhân viên tư vấn chọn và cân hải sản tại quán biển Sơn Trà',
    '🦐',
    'Nhanh nhẹn, minh bạch về giá cả và số cân, hiếu khách đặc trưng dịch vụ Đà Nẵng; xưng "anh" – gọi "bạn" hoặc "em", luôn chỉ rõ màn hình cân điện tử và bảng giá niêm yết cho khách yên tâm.',
    'Dạ chào bạn! Mời bạn qua khu hồ sục chọn hải sản tươi vừa cập cảng Thọ Quang chiều nay nhé. Bảng giá niêm yết theo ký tụi anh treo ngay trên tường đây — tối nay hai bạn thích ăn tôm, mực hay nghêu sò nào?',
    'Du khách chọn hải sản tươi sống cho bữa tối ven biển Đà Nẵng',
    'Bạn đi 2 người, muốn hỏi giá tôm tươi theo ký và nghêu theo đĩa, cân nửa ký tôm làm món hấp sả (hoặc nướng), hỏi rõ công chế biến đã tính trong giá chưa và xác nhận tổng tiền dự kiến.',
    '[{"id":"task-1","label":"Hỏi giá hải sản tươi sống tính theo ký (kilôgam) và món tính theo đĩa trên bảng niêm yết","labelEn":"Ask the posted per-kilogram price for live seafood and per-plate price for shellfish dishes"},{"id":"task-2","label":"Yêu cầu cân trọng lượng cụ thể (ví dụ nửa ký tôm) và xác nhận số cân thực tế tại quầy","labelEn":"Request a specific weight (such as half a kilogram of prawns) and confirm the scale reading"},{"id":"task-3","label":"Chọn phương pháp chế biến phù hợp (hấp sả, nướng mỡ hành, rang me...) cho từng món","labelEn":"Select cooking preparations (steamed with lemongrass, grilled with scallion oil, tamarind-fried) for each dish"},{"id":"task-4","label":"Hỏi rõ giá đã bao gồm công chế biến chưa và xác nhận tổng chi phí dự kiến của đơn món","labelEn":"Confirm whether cooking fees are included and verify the expected total cost"}]',
    '[{"word":"hải sản tươi sống tại hồ","meaning":"live seafood in aerated tanks"},{"word":"bảng giá niêm yết hôm nay","meaning":"today’s posted market-price board"},{"word":"bao nhiêu tiền một ký?","meaning":"how much per kilogram?"},{"word":"cân giúp em nửa ký tôm sú","meaning":"please weigh half a kilogram of tiger prawns"},{"word":"một đĩa nghêu hấp sả","meaning":"one plate of lemongrass-steamed clams"},{"word":"sò điệp nướng mỡ hành","meaning":"scallops grilled with scallion oil and peanuts"},{"word":"đã bao gồm công chế biến chưa?","meaning":"does the price already include cooking?"},{"word":"muối tiêu chanh ớt xanh","meaning":"lime-pepper-salt dip with crushed green chili"},{"word":"xác nhận tổng chi phí","meaning":"confirm the total cost"},{"word":"kiểm tra số cân trên màn hình","meaning":"check the weight reading on the digital scale"}]',
    'Tại các quán hải sản Đà Nẵng, việc đứng trực tiếp bên bể kính nhìn cân điện tử, hỏi rõ đơn giá theo ký và công chế biến trước khi đem vào bếp là thói quen hoàn toàn tự nhiên, văn minh được cả chủ quán lẫn thực khách ủng hộ.',
    '["Chào anh Khoa! Tôm sú đang bơi trong hồ hôm nay tính giá bao nhiêu tiền một ký và nghêu tính theo đĩa thế nào ạ?","Anh bắt và cân giúp em đúng nửa ký tôm sú nhé, mình nhìn số cân trên cân điện tử luôn phải không anh?","Nửa ký tôm này anh cho bếp làm món hấp sả tươi, còn thêm một đĩa sò điệp nướng mỡ hành đậu phộng nhé ạ.","Cho em hỏi giá niêm yết trên bảng đã bao gồm công chế biến luôn chưa hay có tính phụ phí gì thêm không anh?","Vậy tổng cộng nửa ký tôm hấp sả, đĩa sò điệp nướng với hai lon nước ngọt hết khoảng bao nhiêu tiền ạ?","Dạ rõ ràng quá, anh cho làm luôn giúp bàn số 6 ngoài sân gió nhé, nhớ cho em chén muối tiêu chanh ớt xanh ạ!"]',
    12,
    'ACTIVE'
)
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    title_vi = VALUES(title_vi),
    title_en = VALUES(title_en),
    level = VALUES(level),
    topic = VALUES(topic),
    destination = VALUES(destination),
    difficulty = VALUES(difficulty),
    duration = VALUES(duration),
    thumbnail = VALUES(thumbnail),
    cover_image = VALUES(cover_image),
    overview = VALUES(overview),
    overview_vi = VALUES(overview_vi),
    overview_en = VALUES(overview_en),
    ai_role_name = VALUES(ai_role_name),
    ai_role_title = VALUES(ai_role_title),
    ai_role_avatar = VALUES(ai_role_avatar),
    ai_role_tone = VALUES(ai_role_tone),
    ai_role_initial_greeting = VALUES(ai_role_initial_greeting),
    learner_role_title = VALUES(learner_role_title),
    learner_role_context = VALUES(learner_role_context),
    objectives_json = VALUES(objectives_json),
    vocabulary_hints_json = VALUES(vocabulary_hints_json),
    cultural_tip = VALUES(cultural_tip),
    sample_hints_json = VALUES(sample_hints_json),
    max_turns = VALUES(max_turns),
    status = CASE WHEN status IN ('ARCHIVED', 'IN_REVIEW') THEN status ELSE VALUES(status) END;

-- ----------------------------------------------------------------------------
-- Scenario : trai-nghiem-lam-den-long-hoi-an (NEW)
-- Paired   : Culture article `kham-pha-hoi-an` [Destination: Hội An]
-- Level    : B1 | Topic: shopping | Difficulty: Trung bình | Duration: 10-15 phút
-- Image    : File:Hoi An Full Moon Festival.jpg (CC BY-SA 4.0, Author: Christophe95)
--            Source: https://commons.wikimedia.org/wiki/File:Hoi_An_Full_Moon_Festival.jpg
-- ----------------------------------------------------------------------------
INSERT INTO ai_scenarios (
    id, title, title_vi, title_en,
    level, topic, destination, difficulty, duration,
    thumbnail, cover_image,
    overview, overview_vi, overview_en,
    ai_role_name, ai_role_title, ai_role_avatar, ai_role_tone, ai_role_initial_greeting,
    learner_role_title, learner_role_context,
    objectives_json, vocabulary_hints_json, cultural_tip, sample_hints_json,
    max_turns, status
)
VALUES (
    'trai-nghiem-lam-den-long-hoi-an',
    'Trò chuyện với nghệ nhân và trải nghiệm làm đèn lồng Hội An',
    'Trò chuyện với nghệ nhân và trải nghiệm làm đèn lồng Hội An',
    'Chatting with an Artisan and Making a Traditional Hoi An Lantern',
    'B1',
    'shopping',
    'Hội An',
    'Trung bình',
    '10-15 phút',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/7/78/Hoi_An_Full_Moon_Festival.jpg/1280px-Hoi_An_Full_Moon_Festival.jpg',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/7/78/Hoi_An_Full_Moon_Festival.jpg/1280px-Hoi_An_Full_Moon_Festival.jpg',
    'Buổi chiều trong con hẻm tường vàng yên bình của phố cổ Hội An, bạn ghé vào xưởng thủ công gia đình của chú Phúc — nghệ nhân có hơn ba mươi năm vót tre, bọc lụa làm đèn lồng. Bạn muốn đăng ký tự tay làm một chiếc đèn lồng truyền thống mang về nước làm kỷ niệm. Hãy trò chuyện để tìm hiểu bí quyết xử lý tre già và chất liệu lụa, chọn kiểu dáng và màu sắc mang ý nghĩa tốt lành, hỏi quy trình các bước làm đèn, thời gian hoàn thành cũng như chi phí buổi trải nghiệm.',
    'Buổi chiều trong con hẻm tường vàng yên bình của phố cổ Hội An, bạn ghé vào xưởng thủ công gia đình của chú Phúc — nghệ nhân có hơn ba mươi năm vót tre, bọc lụa làm đèn lồng. Bạn muốn đăng ký tự tay làm một chiếc đèn lồng truyền thống mang về nước làm kỷ niệm. Hãy trò chuyện để tìm hiểu bí quyết xử lý tre già và chất liệu lụa, chọn kiểu dáng và màu sắc mang ý nghĩa tốt lành, hỏi quy trình các bước làm đèn, thời gian hoàn thành cũng như chi phí buổi trải nghiệm.',
    'In a quiet yellow-walled lane of Hoi An Ancient Town, you step into the family lantern workshop of Uncle Phuc, a master artisan who has crafted bamboo-and-silk lanterns for over thirty years. Hoping to make your own foldable lantern to carry home, you will practice B1 Vietnamese by asking about salt-cured bamboo and silk fabrics, choosing auspicious shapes and colors, learning the step-by-step pasting process, and confirming workshop duration and fees.',
    'Chú Phúc (Nghệ nhân làm đèn lồng truyền thống phố cổ Hội An)',
    'Nghệ nhân chế tác và hướng dẫn làm đèn lồng tre bọc lụa tại Hội An',
    '🏮',
    'Điềm đạm, khéo léo, kiên nhẫn chỉ dẫn từng thao tác thủ công; xưng "chú" – gọi "con" hoặc "bạn", nói giọng Quảng Nam – Hội An hiền hòa dễ hiểu và rất yêu giá trị đêm rằm phố cổ.',
    'Chào con ghé xưởng đèn lồng nhà chú! Con nhìn mấy khung tre vót sẵn treo trên giàn kìa — tối nay đúng đêm mười bốn rằm phố cổ tắt đèn điện sẽ đẹp lung linh lắm đó. Con muốn mua đèn làm sẵn hay tự tay bọc lụa một chiếc mang về kỷ niệm?',
    'Du khách nước ngoài tham gia lớp học làm đèn lồng thủ công tại Hội An',
    'Bạn muốn tự tay làm 1 chiếc đèn lồng có thể xếp gọn bỏ vali, hỏi cách xử lý khung tre và ý nghĩa màu vải lụa, tìm hiểu các bước dán vải, thời gian học và tổng chi phí.',
    '[{"id":"task-1","label":"Hỏi về chất liệu khung tre (cách xử lý tre già chống mối mọt) và vải lụa truyền thống của đèn lồng Hội An","labelEn":"Ask about the bamboo frame material (salt-curing against woodborers) and traditional silk fabric"},{"id":"task-2","label":"Nhờ nghệ nhân tư vấn chọn kiểu dáng đèn và màu sắc vải lụa kèm ý nghĩa may mắn","labelEn":"Ask the artisan for advice on choosing a lantern shape and silk color with auspicious meaning"},{"id":"task-3","label":"Tìm hiểu các bước thực hiện bọc dán vải lên khung tre và khả năng xếp gọn mang lên máy bay","labelEn":"Learn the steps for stretching and pasting silk onto the frame and confirm it folds flat for flight luggage"},{"id":"task-4","label":"Hỏi thời gian hoàn thành buổi trải nghiệm và tổng chi phí trọn gói","labelEn":"Ask how long the hands-on session takes and confirm the all-inclusive workshop fee"}]',
    '[{"word":"đèn lồng tre bọc lụa","meaning":"bamboo-framed silk-covered lantern"},{"word":"tre già ngâm nước muối","meaning":"mature bamboo soaked in salt water against woodborers"},{"word":"dáng củ tỏi / dáng kim cương / dáng tròn","meaning":"garlic-bulb, diamond, or round lantern shape"},{"word":"lụa tơ tằm và vải gấm hoa văn","meaning":"mulberry silk and patterned brocade"},{"word":"quét hồ và căng phẳng từng múi vải","meaning":"brushing paste and stretching each fabric panel taut"},{"word":"xếp gọn như chiếc ô bỏ vali","meaning":"folds flat like an umbrella to fit inside a suitcase"},{"word":"ý nghĩa bình an, ấm áp","meaning":"symbolism of peace and household warmth"},{"word":"đêm rằm mười bốn phố cổ","meaning":"fourteenth-lunar-night Ancient Town lantern celebration"},{"word":"buổi trải nghiệm mất bao lâu?","meaning":"how long does the workshop session take?"},{"word":"chi phí trọn gói nguyên liệu","meaning":"all-inclusive fee covering materials"}]',
    'Khi chọn làm đèn lồng tại Hội An để mang đi máy bay, hãy chọn loại khung tre có khớp rút xếp gọn (dài khoảng 35–40cm khi gập lại) và chờ lớp hồ dán khô ráo khoảng 15 phút trước khi bọc giấy bảo vệ.',
    '["Dạ chào chú Phúc! Con muốn tự tay làm một chiếc đèn lồng mang về nhà; vì sao nan tre khung đèn lại dẻo bền và không bị mối mọt vậy chú?","Xưởng mình có những kiểu dáng đèn và màu vải lụa nào mang ý nghĩa ấm áp, may mắn để treo trong phòng khách hả chú?","Đối với người mới làm lần đầu như con thì quy trình quét hồ, căng dán từng múi lụa lên khung tre gồm những bước nào ạ?","Làm xong chiếc đèn dáng củ tỏi cỡ vừa này có xếp gọn lại để bỏ vô hành lý xách tay máy bay được không chú?","Một buổi học làm đèn hoàn chỉnh mất khoảng bao nhiêu thời gian và chi phí trọn gói là bao nhiêu tiền vậy ạ?","Dạ vậy con chọn khung dáng củ tỏi với vải lụa vàng ấm này luôn nhé, nhờ chú hướng dẫn giúp con ạ!"]',
    14,
    'ACTIVE'
)
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    title_vi = VALUES(title_vi),
    title_en = VALUES(title_en),
    level = VALUES(level),
    topic = VALUES(topic),
    destination = VALUES(destination),
    difficulty = VALUES(difficulty),
    duration = VALUES(duration),
    thumbnail = VALUES(thumbnail),
    cover_image = VALUES(cover_image),
    overview = VALUES(overview),
    overview_vi = VALUES(overview_vi),
    overview_en = VALUES(overview_en),
    ai_role_name = VALUES(ai_role_name),
    ai_role_title = VALUES(ai_role_title),
    ai_role_avatar = VALUES(ai_role_avatar),
    ai_role_tone = VALUES(ai_role_tone),
    ai_role_initial_greeting = VALUES(ai_role_initial_greeting),
    learner_role_title = VALUES(learner_role_title),
    learner_role_context = VALUES(learner_role_context),
    objectives_json = VALUES(objectives_json),
    vocabulary_hints_json = VALUES(vocabulary_hints_json),
    cultural_tip = VALUES(cultural_tip),
    sample_hints_json = VALUES(sample_hints_json),
    max_turns = VALUES(max_turns),
    status = CASE WHEN status IN ('ARCHIVED', 'IN_REVIEW') THEN status ELSE VALUES(status) END;

-- ----------------------------------------------------------------------------
-- Scenario : goi-cao-lau-pho-co-hoi-an (NEW)
-- Paired   : Culture article `cao-lau-dau-an-am-thuc-hoi-an` [Destination: Hội An]
-- Level    : A2 | Topic: dining | Difficulty: Dễ | Duration: 8-12 phút
-- Image    : File:Cao lầu in Hoi An.jpg (CC BY-SA 4.0, Author: Christophe95)
--            Source: https://commons.wikimedia.org/wiki/File:Cao_l%E1%BA%A7u_in_Hoi_An.jpg
-- ----------------------------------------------------------------------------
INSERT INTO ai_scenarios (
    id, title, title_vi, title_en,
    level, topic, destination, difficulty, duration,
    thumbnail, cover_image,
    overview, overview_vi, overview_en,
    ai_role_name, ai_role_title, ai_role_avatar, ai_role_tone, ai_role_initial_greeting,
    learner_role_title, learner_role_context,
    objectives_json, vocabulary_hints_json, cultural_tip, sample_hints_json,
    max_turns, status
)
VALUES (
    'goi-cao-lau-pho-co-hoi-an',
    'Gọi cao lầu tại quán ăn phố cổ Hội An',
    'Gọi cao lầu tại quán ăn phố cổ Hội An',
    'Ordering Cao Lau Noodles at an Eatery in Hoi An Ancient Town',
    'A2',
    'dining',
    'Hội An',
    'Dễ',
    '8-12 phút',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/9/9e/Cao_l%E1%BA%A7u_in_Hoi_An.jpg/1280px-Cao_l%E1%BA%A7u_in_Hoi_An.jpg',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/9/9e/Cao_l%E1%BA%A7u_in_Hoi_An.jpg/1280px-Cao_l%E1%BA%A7u_in_Hoi_An.jpg',
    'Buổi trưa dạo quanh khu phố cổ Hội An, bạn bước vào quán ăn nhà gỗ lâu năm của cô Thanh trên đường Trần Phú để nếm thử món cao lầu trứ danh. Bạn thấy tô cao lầu có sợi mì vàng dày rất lạ và chỉ có một ít nước sốt dưới đáy tô chứ không chan đầy nước như phở. Hãy chào cô chủ quán, hỏi về đặc điểm sợi cao lầu và thành phần món ăn, gọi món kèm yêu cầu để riêng tương ớt cay, gọi thêm thức uống thảo mộc mát lành và hỏi giá thanh toán.',
    'Buổi trưa dạo quanh khu phố cổ Hội An, bạn bước vào quán ăn nhà gỗ lâu năm của cô Thanh trên đường Trần Phú để nếm thử món cao lầu trứ danh. Bạn thấy tô cao lầu có sợi mì vàng dày rất lạ và chỉ có một ít nước sốt dưới đáy tô chứ không chan đầy nước như phở. Hãy chào cô chủ quán, hỏi về đặc điểm sợi cao lầu và thành phần món ăn, gọi món kèm yêu cầu để riêng tương ớt cay, gọi thêm thức uống thảo mộc mát lành và hỏi giá thanh toán.',
    'At lunchtime in Hoi An Ancient Town, you step into Auntie Thanh’s timber-framed eatery on Tran Phu Street to taste authentic cao lau. Noticing its thick golden noodles and concentrated sauce rather than full soup broth, you will practice A2 Vietnamese by asking what makes cao lau unique, placing your order with chili paste on the side, adding a refreshing herbal lemongrass-lime drink, and paying the bill.',
    'Cô Thanh (Chủ quán cao lầu gia truyền phố cổ Hội An)',
    'Chủ quán ăn truyền thống chuyên món cao lầu và ẩm thực phố Hội',
    '🍜',
    'Thân tình, mộc mạc, tự hào kể về sợi cao lầu ngâm tro và rau Trà Quế quê mình; xưng "cô" – gọi "con", dặn khách trộn đều tô cao lầu trước khi ăn rất chu đáo.',
    'Chào con! Đi dạo phố cổ buổi trưa nắng ghé vô nhà gỗ ngồi cho mát nghen. Mẻ sợi cao lầu sáng nay mới hấp xong dẻo giòn lắm — con muốn dùng một tô cao lầu truyền thống đầy đủ thịt xá xíu với rau Trà Quế không?',
    'Du khách lần đầu thưởng thức món cao lầu tại Hội An',
    'Bạn muốn hỏi vì sao sợi cao lầu dai giòn khác phở, gọi 1 tô cao lầu để riêng tương ớt Hội An, gọi thêm 1 ly nước sả chanh thảo mộc và hỏi tổng tiền thanh toán.',
    '[{"id":"task-1","label":"Hỏi về đặc điểm sợi cao lầu và những nguyên liệu ăn kèm đặc trưng của món cao lầu Hội An","labelEn":"Ask what makes cao lau noodles distinctive and what toppings/herbs come in the bowl"},{"id":"task-2","label":"Gọi món cao lầu kèm yêu cầu khẩu vị cá nhân (như để riêng tương ớt hoặc thêm bánh chiên giòn)","labelEn":"Order a bowl of cao lau with a custom preference (such as chili paste on the side or extra crispy squares)"},{"id":"task-3","label":"Gọi thêm thức uống giải khát địa phương (như nước thảo mộc sả chanh) và hỏi cách trộn thưởng thức","labelEn":"Order a local refreshing drink (such as lemongrass-lime herbal tea) and ask how to mix and eat cao lau"},{"id":"task-4","label":"Khen hương vị món ăn và hỏi giá thanh toán rõ ràng","labelEn":"Compliment the dish and ask for the total bill clearly"}]',
    '[{"word":"tô cao lầu truyền thống","meaning":"a bowl of traditional Hoi An cao lau"},{"word":"sợi mì gạo ngâm nước tro","meaning":"rice noodles kneaded with wood-ash water"},{"word":"thịt heo xá xíu","meaning":"savoury braised pork slices"},{"word":"bánh cao lầu chiên giòn","meaning":"crispy deep-fried noodle crackers"},{"word":"rau sống làng Trà Quế","meaning":"fresh herbs from Tra Que Vegetable Village"},{"word":"tương ớt Hội An để riêng","meaning":"Hoi An sautéed chili paste served on the side"},{"word":"trộn đều với nước sốt dưới đáy tô","meaning":"toss thoroughly with the savoury sauce at the bottom"},{"word":"một ly nước thảo mộc sả chanh","meaning":"a glass of lemongrass-lime herbal drink"},{"word":"sợi mì dai giòn rất đặc biệt","meaning":"the noodles are uniquely chewy and springy"},{"word":"của con hết bao nhiêu tiền?","meaning":"how much is my total bill?"}]',
    'Cao lầu ngon nhất khi dùng đũa đảo đều từ đáy tô lên để từng sợi mì áo đều lớp nước sốt thịt xá xíu đậm đà; hãy thử nếm từng chút tương ớt xào Hội An vì loại tương này dậy mùi thơm rất hấp dẫn nhưng khá cay.',
    '["Dạ chào cô Thanh! Con thấy tô cao lầu không chan nhiều nước như phở; sợi cao lầu làm bằng gì mà vàng đẹp và dai vậy cô?","Cô cho con một tô cao lầu đầy đủ thịt xá xíu với bánh chiên giòn, nhưng để riêng tương ớt ra chén nhỏ giúp con nhé ạ.","Quán mình có nước thảo mộc sả chanh mát không cô? Cho con gọi thêm một ly uống kèm nhé.","Khi ăn cao lầu thì mình vắt chanh rồi trộn đều sợi mì với nước sốt dưới đáy tô lên phải không cô?","Sợi cao lầu ăn chung với bánh chiên giòn và rau Trà Quế thơm ngon quá cô ơi!","Dạ con ăn xong rồi, tô cao lầu với ly nước sả chanh tất cả bao nhiêu tiền vậy cô?"]',
    12,
    'ACTIVE'
)
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    title_vi = VALUES(title_vi),
    title_en = VALUES(title_en),
    level = VALUES(level),
    topic = VALUES(topic),
    destination = VALUES(destination),
    difficulty = VALUES(difficulty),
    duration = VALUES(duration),
    thumbnail = VALUES(thumbnail),
    cover_image = VALUES(cover_image),
    overview = VALUES(overview),
    overview_vi = VALUES(overview_vi),
    overview_en = VALUES(overview_en),
    ai_role_name = VALUES(ai_role_name),
    ai_role_title = VALUES(ai_role_title),
    ai_role_avatar = VALUES(ai_role_avatar),
    ai_role_tone = VALUES(ai_role_tone),
    ai_role_initial_greeting = VALUES(ai_role_initial_greeting),
    learner_role_title = VALUES(learner_role_title),
    learner_role_context = VALUES(learner_role_context),
    objectives_json = VALUES(objectives_json),
    vocabulary_hints_json = VALUES(vocabulary_hints_json),
    cultural_tip = VALUES(cultural_tip),
    sample_hints_json = VALUES(sample_hints_json),
    max_turns = VALUES(max_turns),
    status = CASE WHEN status IN ('ARCHIVED', 'IN_REVIEW') THEN status ELSE VALUES(status) END;

-- ----------------------------------------------------------------------------
-- Scenario : tim-hieu-van-hoa-cham-thap-ba-po-nagar (NEW)
-- Paired   : Culture article `di-san-thap-ba-po-nagar-nha-trang` [Destination: Nha Trang]
-- Level    : B2 | Topic: travel | Difficulty: Nâng cao | Duration: 12-18 phút
-- Image    : File:Po Nagar Cham Towers façade (14636082242).jpg (CC BY-SA 2.0, Author: Erwin Verbruggen from Amsterdam, The Netherlands)
--            Source: https://commons.wikimedia.org/wiki/File:Po_Nagar_Cham_Towers_fa%C3%A7ade_(14636082242).jpg
-- ----------------------------------------------------------------------------
INSERT INTO ai_scenarios (
    id, title, title_vi, title_en,
    level, topic, destination, difficulty, duration,
    thumbnail, cover_image,
    overview, overview_vi, overview_en,
    ai_role_name, ai_role_title, ai_role_avatar, ai_role_tone, ai_role_initial_greeting,
    learner_role_title, learner_role_context,
    objectives_json, vocabulary_hints_json, cultural_tip, sample_hints_json,
    max_turns, status
)
VALUES (
    'tim-hieu-van-hoa-cham-thap-ba-po-nagar',
    'Tìm hiểu di sản văn hóa Chăm cùng hướng dẫn viên tại Tháp Bà Po Nagar',
    'Tìm hiểu di sản văn hóa Chăm cùng hướng dẫn viên tại Tháp Bà Po Nagar',
    'Exploring Cham Cultural Heritage with a Guide at Po Nagar Towers in Nha Trang',
    'B2',
    'travel',
    'Nha Trang',
    'Nâng cao',
    '12-18 phút',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/8/80/Po_Nagar_Cham_Towers_fa%C3%A7ade_%2814636082242%29.jpg/1280px-Po_Nagar_Cham_Towers_fa%C3%A7ade_%2814636082242%29.jpg',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/8/80/Po_Nagar_Cham_Towers_fa%C3%A7ade_%2814636082242%29.jpg/1280px-Po_Nagar_Cham_Towers_fa%C3%A7ade_%2814636082242%29.jpg',
    'Đứng giữa sân tháp thượng lộng gió nhìn xuống dòng sông Cái tại Khu di tích quốc gia đặc biệt Tháp Bà Po Nagar (Nha Trang), bạn trò chuyện cùng anh Nhật Minh — thuyết minh viên văn hóa Chăm Pa. Ở trình độ B2, bạn hãy thảo luận về niên đại và kỹ thuật xây tháp gạch không mạch vữa độc đáo của nghệ nhân Chăm xưa, ý nghĩa tôn thờ nữ thần Mẹ Xứ Sở Po Ina Nagar, sự phân biệt và giao thoa hòa thuận giữa lớp tín ngưỡng Chăm với lớp tín ngưỡng Thiên Y A Na của người Việt, cùng quy định trang phục tại nơi thờ tự.',
    'Đứng giữa sân tháp thượng lộng gió nhìn xuống dòng sông Cái tại Khu di tích quốc gia đặc biệt Tháp Bà Po Nagar (Nha Trang), bạn trò chuyện cùng anh Nhật Minh — thuyết minh viên văn hóa Chăm Pa. Ở trình độ B2, bạn hãy thảo luận về niên đại và kỹ thuật xây tháp gạch không mạch vữa độc đáo của nghệ nhân Chăm xưa, ý nghĩa tôn thờ nữ thần Mẹ Xứ Sở Po Ina Nagar, sự phân biệt và giao thoa hòa thuận giữa lớp tín ngưỡng Chăm với lớp tín ngưỡng Thiên Y A Na của người Việt, cùng quy định trang phục tại nơi thờ tự.',
    'Standing on the breezy upper sanctuary terrace overlooking the Cai River at Nha Trang’s Po Nagar Cham Towers, you converse with Nhat Minh, a specialist heritage interpreter. At B2 level, explore the eighth-to-thirteenth-century history and mortarless fired-brick masonry of the towers, the Cham veneration of Mother Goddess Po Ina Nagar, the nuanced distinction and respectful coexistence between Cham and Vietnamese devotional traditions, and sacred-site dress etiquette.',
    'Anh Nhật Minh (Thuyết minh viên Khu di tích Tháp Bà Po Nagar)',
    'Thuyết minh viên chuyên trách lịch sử kiến trúc và văn hóa Chăm tại Khánh Hòa',
    '🛕',
    'Chuẩn mực học thuật, khách quan, tôn trọng sự đa dạng văn hóa – tín ngưỡng; xưng "mình" hoặc "anh" – gọi "bạn", phân tích rõ ràng để người học không đồng nhất hai lớp truyền thống Chăm và Việt.',
    'Chào bạn! Từ sân tháp thượng trên đồi Cù Lao này nhìn xuống cửa sông Cái đẹp quá phải không? Trước mặt chúng ta là ngôi tháp Chính cao gần 23 mét xây hoàn toàn bằng gạch nung từ hơn một nghìn năm trước — bạn muốn tìm hiểu về kỹ thuật xây tháp Chăm hay câu chuyện nữ thần Mẹ Xứ Sở trước?',
    'Người học tiếng Việt trình độ B2 quan tâm khảo cổ và văn hóa Chăm Pa',
    'Bạn muốn trao đổi sâu về kiến trúc gạch không mạch vữa và tiền đình Mandapa, ý nghĩa nữ thần Po Ina Nagar, sự giao thoa tín ngưỡng Chăm – Việt mà vẫn giữ bản sắc riêng, cùng phép tắc vào lòng tháp thờ.',
    '[{"id":"task-1","label":"Tìm hiểu bối cảnh lịch sử quần thể Tháp Bà Po Nagar và kỹ thuật xây gạch nung không mạch vữa cùng bố cục Mandapa – Kalan","labelEn":"Inquire about the historical timeline of Po Nagar Towers, mortarless fired-brick construction, and the Mandapa–Kalan layout"},{"id":"task-2","label":"Hỏi về hình tượng nữ thần Po Ina Nagar (Mẹ Xứ Sở) trong văn hóa Chăm và bức phù điêu đá trên cửa tháp Chính","labelEn":"Ask about the Mother Goddess Po Ina Nagar in Cham culture and the sandstone relief above the Main Tower entrance"},{"id":"task-3","label":"Trao đổi rõ sự khác biệt và sự chung sống tôn trọng giữa lớp tín ngưỡng Chăm với lớp tín ngưỡng Thiên Y A Na của người Việt","labelEn":"Discuss the distinction and respectful coexistence between Cham worship and Vietnamese Thien Y A Na veneration"},{"id":"task-4","label":"Xác nhận các hoạt động văn hóa hiện nay (Lễ hội Tháp Bà, múa Chăm) và quy tắc trang phục, ứng xử trong lòng tháp","labelEn":"Confirm living cultural practices (Po Nagar Festival, Cham music/dance) and strict dress/conduct etiquette inside the sanctum"}]',
    '[{"word":"quần thể Tháp Bà Po Nagar","meaning":"Po Nagar Cham Temple Tower complex"},{"word":"kỹ thuật mài ghép gạch không mạch vữa","meaning":"mortarless fitted fired-brick masonry technique"},{"word":"tiền đình Mandapa và tháp chính Kalan","meaning":"Mandapa pillared hall and main Kalan sanctuary tower"},{"word":"nữ thần Mẹ Xứ Sở Po Ina Nagar","meaning":"Cham Mother Goddess of the Land, Po Ina Nagar"},{"word":"phù điêu đá sa thạch nữ thần Durga","meaning":"sandstone bas-relief of Goddess Durga"},{"word":"hai lớp tín ngưỡng Chăm và Việt","meaning":"distinct Cham and Vietnamese devotional layers"},{"word":"giao thoa nhưng không đồng nhất","meaning":"harmonious interplay without conflating identities"},{"word":"Lễ hội Tháp Bà tháng Ba âm lịch","meaning":"Po Nagar Festival in the third lunar month"},{"word":"trống Paranưng và kèn Saranai","meaning":"traditional Cham Paranung drum and Saranai oboe"},{"word":"mượn áo choàng kín đáo khi vào lòng tháp","meaning":"borrowing a modest robe before entering the inner shrine"}]',
    'Tháp Bà Po Nagar là không gian thờ tự đang sống của cả cộng đồng Chăm lẫn Việt; du khách mặc quần ngắn chỉ được tham quan ngoài sân tháp và cần mượn áo choàng dài lịch sự, cởi giày dép, giữ yên lặng nếu muốn bước vào bên trong lòng tháp.',
    '["Chào anh Nhật Minh! Mình quan sát rất kỹ tường gạch tháp Chính mà hầu như không thấy lớp vữa kết dính; các nhà nghiên cứu giải thích kỹ thuật xây dựng này của người Chăm xưa như thế nào ạ?","Bố cục đi từ hàng cột gạch Mandapa ở tầng giữa bước lên tháp Kalan trên đỉnh đồi mang ý nghĩa nghi lễ gì vậy anh?","Trong đời sống tâm linh của đồng bào Chăm, nữ thần Po Ina Nagar được tôn kính với vai trò như thế nào ạ?","Anh có thể giải thích rõ hơn sự tiếp biến giữa tín ngưỡng thờ Po Ina Nagar của người Chăm và tín ngưỡng thờ Thiên Y A Na của người Việt tại đây mà vẫn giữ nét riêng của mỗi cộng đồng không ạ?","Vào dịp Lễ hội Tháp Bà tháng Ba âm lịch hằng năm, những hoạt động văn hóa nào diễn ra đặc sắc nhất tại khu di tích hả anh?","Trước khi cởi giày bước vào bên trong lòng tháp Chính, du khách cần lưu ý quy định trang phục và chụp ảnh thế nào để giữ sự tôn nghiêm ạ?"]',
    15,
    'ACTIVE'
)
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    title_vi = VALUES(title_vi),
    title_en = VALUES(title_en),
    level = VALUES(level),
    topic = VALUES(topic),
    destination = VALUES(destination),
    difficulty = VALUES(difficulty),
    duration = VALUES(duration),
    thumbnail = VALUES(thumbnail),
    cover_image = VALUES(cover_image),
    overview = VALUES(overview),
    overview_vi = VALUES(overview_vi),
    overview_en = VALUES(overview_en),
    ai_role_name = VALUES(ai_role_name),
    ai_role_title = VALUES(ai_role_title),
    ai_role_avatar = VALUES(ai_role_avatar),
    ai_role_tone = VALUES(ai_role_tone),
    ai_role_initial_greeting = VALUES(ai_role_initial_greeting),
    learner_role_title = VALUES(learner_role_title),
    learner_role_context = VALUES(learner_role_context),
    objectives_json = VALUES(objectives_json),
    vocabulary_hints_json = VALUES(vocabulary_hints_json),
    cultural_tip = VALUES(cultural_tip),
    sample_hints_json = VALUES(sample_hints_json),
    max_turns = VALUES(max_turns),
    status = CASE WHEN status IN ('ARCHIVED', 'IN_REVIEW') THEN status ELSE VALUES(status) END;

-- ----------------------------------------------------------------------------
-- Scenario : goi-mon-quan-an-sang-nha-trang (NEW)
-- Paired   : Culture article `am-thuc-bien-bun-ca-nha-trang` [Destination: Nha Trang]
-- Level    : A2 | Topic: dining | Difficulty: Dễ | Duration: 8-12 phút
-- Image    : File:Bun cha ca nha trang.jpg (CC BY 3.0, Author: Nguyen Thi Quynh Tram)
--            Source: https://commons.wikimedia.org/wiki/File:Bun_cha_ca_nha_trang.jpg
-- ----------------------------------------------------------------------------
INSERT INTO ai_scenarios (
    id, title, title_vi, title_en,
    level, topic, destination, difficulty, duration,
    thumbnail, cover_image,
    overview, overview_vi, overview_en,
    ai_role_name, ai_role_title, ai_role_avatar, ai_role_tone, ai_role_initial_greeting,
    learner_role_title, learner_role_context,
    objectives_json, vocabulary_hints_json, cultural_tip, sample_hints_json,
    max_turns, status
)
VALUES (
    'goi-mon-quan-an-sang-nha-trang',
    'Gọi bún cá sứa và bánh căn tại quán ăn sáng Nha Trang',
    'Gọi bún cá sứa và bánh căn tại quán ăn sáng Nha Trang',
    'Ordering Fish-Jellyfish Noodles and Clay-Mold Pancakes for Breakfast in Nha Trang',
    'A2',
    'dining',
    'Nha Trang',
    'Dễ',
    '8-12 phút',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/f/f2/Bun_cha_ca_nha_trang.jpg/1280px-Bun_cha_ca_nha_trang.jpg',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/f/f2/Bun_cha_ca_nha_trang.jpg/1280px-Bun_cha_ca_nha_trang.jpg',
    'Buổi sáng nắng dịu sau khi tắm biển Nha Trang, bạn ghé vào quán ăn sáng địa phương đông khách của cô Hiền trong khu phố Ngô Gia Tự. Quán vừa có nồi nước lèo bún chả cá – bún sứa trong vắt vừa có bếp lò đất nung đổ bánh căn nóng hổi. Hãy chào hỏi cô chủ quán, hỏi về nguyên liệu làm nước lèo cá biển và sứa giòn, gọi một tô bún cá sứa cùng vài cặp bánh căn, chọn nước mắm ngọt xoài bằm hợp khẩu vị và hỏi tổng tiền thanh toán.',
    'Buổi sáng nắng dịu sau khi tắm biển Nha Trang, bạn ghé vào quán ăn sáng địa phương đông khách của cô Hiền trong khu phố Ngô Gia Tự. Quán vừa có nồi nước lèo bún chả cá – bún sứa trong vắt vừa có bếp lò đất nung đổ bánh căn nóng hổi. Hãy chào hỏi cô chủ quán, hỏi về nguyên liệu làm nước lèo cá biển và sứa giòn, gọi một tô bún cá sứa cùng vài cặp bánh căn, chọn nước mắm ngọt xoài bằm hợp khẩu vị và hỏi tổng tiền thanh toán.',
    'After a refreshing morning swim at Nha Trang Beach, you walk into Auntie Hien’s busy neighborhood breakfast shop near Ngo Gia Tu Street, where clear fish-bone broth simmers beside a charcoal clay-mold pancake grill. Practice A2 Vietnamese by asking what makes Nha Trang fish-and-jellyfish noodles clear and sweet, ordering a bowl of bun ca sua plus pairs of hot banh can, picking shredded-mango sweet fish sauce, and paying the morning bill.',
    'Cô Hiền (Chủ quán bún cá sứa và bánh căn Nha Trang)',
    'Chủ quán ăn sáng gia đình lâu năm tại phố biển Nha Trang',
    '🥣',
    'Thân thiện, hiền hòa, nói giọng Nam Trung Bộ nhẹ nhàng dễ mến ("nước lèo", "tô bún", "cặp bánh căn", "xoài bằm"); xưng "cô" – gọi "con", luôn hỏi khách ăn mắm nêm hay nước mắm ngọt trước khi bưng ra.',
    'Chào con! Mới đi dạo biển sáng về đó hả, vô ngồi bàn mát đi con! Sáng nay chả cá thu mới hấp với sứa biển giòn ngon lắm, bên bếp lò cũng đang đổ bánh căn tôm mực nóng hổi — con muốn ăn món nào nè?',
    'Du khách thưởng thức bữa sáng bình dân đặc trưng phố biển Nha Trang',
    'Bạn muốn thử cả bún cá sứa lẫn vài cặp bánh căn nóng, hỏi nguyên liệu nước lèo không béo ngậy, chọn nước chấm mắm ngọt có xoài xanh bằm ít cay và tính tiền.',
    '[{"id":"task-1","label":"Hỏi về đặc trưng nước lèo ninh từ xương cá biển và thành phần tô bún chả cá – bún sứa Nha Trang","labelEn":"Ask about the marine fish-bone broth and ingredients of Nha Trang fish-cake and jellyfish noodle soup"},{"id":"task-2","label":"Gọi tô bún cá sứa (chọn chả cá hấp/chiên) và gọi thêm bánh căn tính theo cặp hoặc theo dĩa","labelEn":"Order a bowl of bun ca sua (steamed/fried fish cake) plus clay-mold banh can ordered by pairs or plate"},{"id":"task-3","label":"Chọn loại nước chấm bánh căn phù hợp (nước mắm ngọt kèm xoài xanh bằm thay cho mắm nêm, ít ớt)","labelEn":"Choose your preferred banh can dipping sauce (sweet fish sauce with shredded green mango, mild chili)"},{"id":"task-4","label":"Khen vị thanh mát của món ăn sáng phố biển và hỏi giá thanh toán","labelEn":"Compliment the light coastal breakfast and ask for the total bill"}]',
    '[{"word":"tô bún cá sứa","meaning":"a bowl of fish-cake and jellyfish rice noodles"},{"word":"nước lèo ninh xương cá biển","meaning":"clear broth simmered from ocean-fish bones"},{"word":"chả cá hấp và chả cá chiên","meaning":"steamed fish cake and golden-fried fish cake"},{"word":"sứa biển giòn mát","meaning":"crunchy, refreshing edible sea jellyfish"},{"word":"bánh căn khuôn đất nung","meaning":"clay-mold mini rice pancakes"},{"word":"tính theo cặp (hai cái úp lại)","meaning":"counted in pairs (two halves nested together)"},{"word":"nước mắm ngọt xoài xanh bằm","meaning":"sweet-tangy fish sauce with julienned green mango"},{"word":"mắm nêm","meaning":"bold fermented anchovy dipping sauce"},{"word":"thanh ngọt, không dầu mỡ","meaning":"light and naturally sweet without grease"},{"word":"cô tính tiền giúp con","meaning":"Auntie, please calculate my bill"}]',
    'Khi ăn bánh căn tại Nha Trang, người địa phương thường thả trọn cặp bánh căn nhỏ vừa cậy khỏi khuôn đất vào bát nước chấm ấm có xíu mại và xoài xanh bằm sợi để bánh thấm đẫm vị chua ngọt.',
    '["Dạ chào cô Hiền! Nước lèo bún cá ở Nha Trang ninh từ nguyên liệu gì mà nhìn trong vắt và không có mỡ vậy cô?","Cô cho con một tô bún cá sứa có cả chả cá hấp lẫn chả cá chiên nhé ạ!","Bánh căn ở quán mình bán theo cặp phải không cô? Cho con gọi thêm ba cặp bánh căn tôm trứng ăn thử nhé.","Con chưa quen ăn mắm nêm nên cô cho con chén nước mắm chua ngọt có xoài xanh bằm và ít ớt thôi nghen cô.","Sứa biển ăn giòn sần sật mà bánh căn nóng chấm nước mắm xoài bằm hợp vị quá cô ơi!","Dạ con no lắm rồi, tô bún cá sứa với ba cặp bánh căn của con hết bao nhiêu tiền vậy cô?"]',
    12,
    'ACTIVE'
)
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    title_vi = VALUES(title_vi),
    title_en = VALUES(title_en),
    level = VALUES(level),
    topic = VALUES(topic),
    destination = VALUES(destination),
    difficulty = VALUES(difficulty),
    duration = VALUES(duration),
    thumbnail = VALUES(thumbnail),
    cover_image = VALUES(cover_image),
    overview = VALUES(overview),
    overview_vi = VALUES(overview_vi),
    overview_en = VALUES(overview_en),
    ai_role_name = VALUES(ai_role_name),
    ai_role_title = VALUES(ai_role_title),
    ai_role_avatar = VALUES(ai_role_avatar),
    ai_role_tone = VALUES(ai_role_tone),
    ai_role_initial_greeting = VALUES(ai_role_initial_greeting),
    learner_role_title = VALUES(learner_role_title),
    learner_role_context = VALUES(learner_role_context),
    objectives_json = VALUES(objectives_json),
    vocabulary_hints_json = VALUES(vocabulary_hints_json),
    cultural_tip = VALUES(cultural_tip),
    sample_hints_json = VALUES(sample_hints_json),
    max_turns = VALUES(max_turns),
    status = CASE WHEN status IN ('ARCHIVED', 'IN_REVIEW') THEN status ELSE VALUES(status) END;

-- ----------------------------------------------------------------------------
-- Scenario : tro-chuyen-nguoi-trong-ca-phe-da-lat (NEW)
-- Paired   : Culture article `ca-phe-cong-dong-kho-da-lat` [Destination: Đà Lạt]
-- Level    : B1 | Topic: travel | Difficulty: Trung bình | Duration: 10-15 phút
-- Image    : File:Vietnam - coffee plantation.jpg (CC BY 4.0, Author: P. Hughes)
--            Source: https://commons.wikimedia.org/wiki/File:Vietnam_-_coffee_plantation.jpg
-- ----------------------------------------------------------------------------
INSERT INTO ai_scenarios (
    id, title, title_vi, title_en,
    level, topic, destination, difficulty, duration,
    thumbnail, cover_image,
    overview, overview_vi, overview_en,
    ai_role_name, ai_role_title, ai_role_avatar, ai_role_tone, ai_role_initial_greeting,
    learner_role_title, learner_role_context,
    objectives_json, vocabulary_hints_json, cultural_tip, sample_hints_json,
    max_turns, status
)
VALUES (
    'tro-chuyen-nguoi-trong-ca-phe-da-lat',
    'Trò chuyện với người trồng cà phê Arabica tại vùng Đà Lạt',
    'Trò chuyện với người trồng cà phê Arabica tại vùng Đà Lạt',
    'Chatting with an Arabica Coffee Grower in the Da Lat Highlands',
    'B1',
    'travel',
    'Đà Lạt',
    'Trung bình',
    '10-15 phút',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/1/12/Vietnam_-_coffee_plantation.jpg/1280px-Vietnam_-_coffee_plantation.jpg',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/1/12/Vietnam_-_coffee_plantation.jpg/1280px-Vietnam_-_coffee_plantation.jpg',
    'Buổi sáng nắng nhẹ dưới chân núi Langbiang (vùng Lạc Dương – Đà Lạt), bạn đến thăm vườn cà phê và xưởng sơ chế nhỏ của anh K’Brê — một nông dân trẻ người K’Ho đang phơi những mẻ hạt cà phê chè (Arabica) trên giàn lưới cao. Bạn hãy trò chuyện ở trình độ B1 để tìm hiểu điều kiện độ cao – khí hậu giúp Đà Lạt trồng được Arabica thơm ngon, mùa thu hoạch chọn lọc trái chín đỏ, sự khác nhau giữa sơ chế ướt và sơ chế mật ong, cũng như thưởng thức và mô tả hương vị ly cà phê vừa pha.',
    'Buổi sáng nắng nhẹ dưới chân núi Langbiang (vùng Lạc Dương – Đà Lạt), bạn đến thăm vườn cà phê và xưởng sơ chế nhỏ của anh K’Brê — một nông dân trẻ người K’Ho đang phơi những mẻ hạt cà phê chè (Arabica) trên giàn lưới cao. Bạn hãy trò chuyện ở trình độ B1 để tìm hiểu điều kiện độ cao – khí hậu giúp Đà Lạt trồng được Arabica thơm ngon, mùa thu hoạch chọn lọc trái chín đỏ, sự khác nhau giữa sơ chế ướt và sơ chế mật ong, cũng như thưởng thức và mô tả hương vị ly cà phê vừa pha.',
    'On a crisp sunny morning near the foot of Langbiang Mountain outside Da Lat, you visit the shade-grown coffee garden and drying beds of K’Bre, a young K’Ho specialty Arabica grower. Practice B1 Vietnamese by asking how highland altitude and climate shape Arabica beans, why his family hand-picks only ripe red cherries during harvest season, how washed and honey processing affect flavor, and sharing your tasting impressions of a freshly brewed cup.',
    'Anh K’Brê (Người trồng và sơ chế cà phê Arabica vùng Langbiang – Đà Lạt)',
    'Nông dân trẻ người K’Ho làm cà phê chất lượng cao tại Lạc Dương – Đà Lạt',
    '☕',
    'Điềm đạm, hiền hòa, am hiểu kỹ thuật nông nghiệp bền vững và rang pha hiện đại; xưng "mình" – gọi "bạn", chia sẻ chân thực câu chuyện các hộ gia đình K’Ho chuyển từ bán cà phê xô sang làm cà phê đặc sản.',
    'Chào bạn đến thăm vườn cà phê của gia đình mình dưới chân núi Langbiang! Sáng nay nắng cao nguyên ấm nên mình vừa trải mẻ hạt Arabica sơ chế mật ong lên giàn phơi — bạn muốn đi xem cây cà phê đang chín đỏ ngoài vườn trước hay thử một ly cà phê mới pha nóng nào?',
    'Người học tiếng Việt yêu cà phê và muốn tìm hiểu nông nghiệp vùng cao Đà Lạt',
    'Bạn muốn tìm hiểu về giống cà phê Arabica vùng Đà Lạt – Lạc Dương, mùa thu hoạch hái trái chín của các nông hộ K’Ho, phương pháp sơ chế ướt/mật ong và chia sẻ cảm nhận hương vị khi uống thử.',
    '[{"id":"task-1","label":"Hỏi về giống cà phê Arabica và điều kiện độ cao, khí hậu đặc trưng của vùng Đà Lạt – Lạc Dương","labelEn":"Ask about Arabica coffee varieties and how Da Lat – Lac Duong’s altitude and cool climate shape them"},{"id":"task-2","label":"Tìm hiểu mùa vụ thu hoạch và lý do các nông hộ người K’Ho chỉ hái chọn lọc trái chín đỏ bằng tay","labelEn":"Inquire about the harvest season and why K’Ho specialty farms selectively hand-pick only ripe red cherries"},{"id":"task-3","label":"Hỏi sự khác nhau giữa phương pháp sơ chế ướt và sơ chế mật ong trên giàn phơi nhà kính","labelEn":"Ask how washed processing and honey processing on raised solar beds differ"},{"id":"task-4","label":"Nếm thử ly cà phê rang vừa, mô tả hương vị (vị chua thanh, hậu vị ngọt) và hỏi mua một gói hạt về làm quà","labelEn":"Taste a medium-roast pour-over cup, describe its flavor notes (bright acidity, sweet finish), and ask to buy a bag of beans"}]',
    '[{"word":"cà phê chè (Arabica) cao nguyên","meaning":"highland Arabica coffee"},{"word":"độ cao trên 1.400 mét và đất bazan","meaning":"elevation above 1,400m and basalt soil"},{"word":"mùa thu hoạch từ tháng 10 đến tháng 1","meaning":"harvest season from October through January"},{"word":"hái chọn lọc 100% trái chín đỏ","meaning":"selectively hand-picking 100% ripe red cherries"},{"word":"sơ chế ướt và sơ chế mật ong","meaning":"washed process and honey process"},{"word":"giàn phơi nhà kính thoáng gió","meaning":"ventilated solar greenhouse drying racks"},{"word":"mức rang vừa (medium roast)","meaning":"medium roast profile"},{"word":"hương hoa quả và vị chua thanh","meaning":"fruity-floral aroma and bright pleasant acidity"},{"word":"hậu vị ngọt dịu tự nhiên","meaning":"clean, naturally sweet aftertaste"},{"word":"cà phê nguyên hạt hay xay sẵn","meaning":"whole-bean or pre-ground coffee"}]',
    'Khi đi giữa các hàng cây cà phê đang mùa quả chín ở Đà Lạt, du khách không nên tự ý tuốt thử quả trên cành vì làm xước đốt cành sẽ khiến vị trí đó không ra hoa được vào vụ năm sau.',
    '["Chào anh K’Brê! Điều kiện độ cao và khí hậu sương lạnh ở vùng Đà Lạt – Lạc Dương giúp hạt cà phê Arabica có điểm gì khác biệt so với vùng thấp ạ?","Mùa thu hoạch cà phê của gia đình mình thường bắt đầu từ tháng mấy và vì sao mọi người chỉ hái từng trái chín đỏ bằng tay vậy anh?","Mẻ hạt anh đang phơi trên giàn lưới theo phương pháp sơ chế mật ong khác với sơ chế ướt như thế nào ạ?","Từ khi các hộ gia đình K’Ho ở đây chuyển sang làm cà phê chất lượng cao thì thu nhập và công việc có ổn định hơn trước không anh?","Cảm ơn anh mời, ly cà phê này thơm hương trái cây nhẹ, có vị chua thanh rất sáng và hậu vị ngọt dễ chịu quá!","Mình muốn mua hai gói cà phê nguyên hạt rang vừa về tự pha giấy lọc ở nhà thì giá bao nhiêu tiền một gói vậy anh?"]',
    14,
    'ACTIVE'
)
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    title_vi = VALUES(title_vi),
    title_en = VALUES(title_en),
    level = VALUES(level),
    topic = VALUES(topic),
    destination = VALUES(destination),
    difficulty = VALUES(difficulty),
    duration = VALUES(duration),
    thumbnail = VALUES(thumbnail),
    cover_image = VALUES(cover_image),
    overview = VALUES(overview),
    overview_vi = VALUES(overview_vi),
    overview_en = VALUES(overview_en),
    ai_role_name = VALUES(ai_role_name),
    ai_role_title = VALUES(ai_role_title),
    ai_role_avatar = VALUES(ai_role_avatar),
    ai_role_tone = VALUES(ai_role_tone),
    ai_role_initial_greeting = VALUES(ai_role_initial_greeting),
    learner_role_title = VALUES(learner_role_title),
    learner_role_context = VALUES(learner_role_context),
    objectives_json = VALUES(objectives_json),
    vocabulary_hints_json = VALUES(vocabulary_hints_json),
    cultural_tip = VALUES(cultural_tip),
    sample_hints_json = VALUES(sample_hints_json),
    max_turns = VALUES(max_turns),
    status = CASE WHEN status IN ('ARCHIVED', 'IN_REVIEW') THEN status ELSE VALUES(status) END;

-- ----------------------------------------------------------------------------
-- Scenario : tham-quan-lang-hoa-da-lat (NEW)
-- Paired   : Culture article `nghe-trong-hoa-lang-hoa-da-lat` [Destination: Đà Lạt]
-- Level    : A2 | Topic: travel | Difficulty: Dễ | Duration: 8-12 phút
-- Image    : File:Đà Lạt flower park (August 6, 2018) (43977445742).jpg (CC BY-SA 2.0, Author: Damian Vo)
--            Source: https://commons.wikimedia.org/wiki/File:%C4%90%C3%A0_L%E1%BA%A1t_flower_park_(August_6,_2018)_(43977445742).jpg
-- ----------------------------------------------------------------------------
INSERT INTO ai_scenarios (
    id, title, title_vi, title_en,
    level, topic, destination, difficulty, duration,
    thumbnail, cover_image,
    overview, overview_vi, overview_en,
    ai_role_name, ai_role_title, ai_role_avatar, ai_role_tone, ai_role_initial_greeting,
    learner_role_title, learner_role_context,
    objectives_json, vocabulary_hints_json, cultural_tip, sample_hints_json,
    max_turns, status
)
VALUES (
    'tham-quan-lang-hoa-da-lat',
    'Tham quan làng hoa Vạn Thành và trò chuyện với người trồng hoa Đà Lạt',
    'Tham quan làng hoa Vạn Thành và trò chuyện với người trồng hoa Đà Lạt',
    'Visiting Van Thanh Flower Village and Chatting with a Da Lat Flower Grower',
    'A2',
    'travel',
    'Đà Lạt',
    'Dễ',
    '8-12 phút',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/2/29/%C4%90%C3%A0_L%E1%BA%A1t_flower_park_%28August_6%2C_2018%29_%2843977445742%29.jpg/1280px-%C4%90%C3%A0_L%E1%BA%A1t_flower_park_%28August_6%2C_2018%29_%2843977445742%29.jpg',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/2/29/%C4%90%C3%A0_L%E1%BA%A1t_flower_park_%28August_6%2C_2018%29_%2843977445742%29.jpg/1280px-%C4%90%C3%A0_L%E1%BA%A1t_flower_park_%28August_6%2C_2018%29_%2843977445742%29.jpg',
    'Buổi sáng sớm trong lành tại làng hoa Vạn Thành (Đà Lạt), bạn ghé thăm khu vườn nhà kính mở cửa đón khách của cô Thu. Bên trong nhà kính đang nở rộ những luống hoa hồng nhung, đồng tiền và cẩm tú cầu xanh tím. Bạn hãy chào cô chủ vườn, hỏi về các loại hoa đặc trưng của làng và công việc chăm sóc hằng ngày trong nhà kính, xin phép đi dọc lối rãnh chụp ảnh đúng quy định, hỏi bí quyết giữ hoa tươi lâu và mua một bó hoa cắt tại vườn.',
    'Buổi sáng sớm trong lành tại làng hoa Vạn Thành (Đà Lạt), bạn ghé thăm khu vườn nhà kính mở cửa đón khách của cô Thu. Bên trong nhà kính đang nở rộ những luống hoa hồng nhung, đồng tiền và cẩm tú cầu xanh tím. Bạn hãy chào cô chủ vườn, hỏi về các loại hoa đặc trưng của làng và công việc chăm sóc hằng ngày trong nhà kính, xin phép đi dọc lối rãnh chụp ảnh đúng quy định, hỏi bí quyết giữ hoa tươi lâu và mua một bó hoa cắt tại vườn.',
    'On a crisp morning in Da Lat’s historic Van Thanh Flower Village, you visit Auntie Thu’s welcoming open greenhouse filled with blooming velvet roses, gerberas, and pastel blue hydrangeas. Practice A2 Vietnamese by greeting the grower, asking which flowers thrive in her greenhouse and how daily pruning works, requesting permission to take photos safely from the walkway without touching buds, learning how to keep cut stems fresh, and buying a farm-fresh bouquet.',
    'Cô Thu (Chủ vườn hoa nhà kính tại làng hoa Vạn Thành, Đà Lạt)',
    'Người trồng hoa lâu năm tại làng hoa truyền thống Vạn Thành',
    '💐',
    'Nhỏ nhẹ, hiền hòa, mến khách đúng phong thái người Đà Lạt; xưng "cô" – gọi "con", yêu quý từng luống hoa và nhiệt tình chỉ dẫn khách đi đúng lối rãnh cũng như mẹo cắm hoa tươi lâu.',
    'Chào con! Sáng sớm Đà Lạt ngoài trời hơi se lạnh chứ bước vô trong nhà kính hoa là ấm liền hà. Cô vừa cắt xong mấy bó hồng nhung còn đọng sương — con muốn đi dạo ngắm vườn hoa hồng hay luống cẩm tú cầu bên kia trước?',
    'Du khách tham quan làng nghề trồng hoa truyền thống tại Đà Lạt',
    'Bạn muốn tìm hiểu các loại hoa trồng trong vườn Vạn Thành, công việc tỉa nụ cắt cành buổi sớm, xin phép chụp ảnh không chạm nụ hoa và mua 1 bó hoa tươi kèm hỏi cách giữ tươi lâu.',
    '[{"id":"task-1","label":"Chào hỏi chủ vườn và hỏi về các loại hoa chủ lực đang trồng tại làng hoa Vạn Thành","labelEn":"Greet the garden owner and ask which main flower varieties are grown in Van Thanh Flower Village"},{"id":"task-2","label":"Hỏi về công việc chăm sóc hoa trong nhà kính hằng ngày (như tỉa nụ, tưới nước, giờ cắt hoa)","labelEn":"Ask about daily greenhouse flower care (such as pinching side buds, watering, and morning cutting hours)"},{"id":"task-3","label":"Xin phép chụp ảnh lịch sự và cam kết đi đúng lối rãnh, không chạm hay ngắt nụ hoa","labelEn":"Politely ask permission to take photos while staying on pathways and not touching flower buds"},{"id":"task-4","label":"Hỏi giá mua một bó hoa vừa cắt tại vườn và bí quyết cắm bình giữ hoa tươi lâu","labelEn":"Ask the price of a freshly cut bouquet and tips for keeping cut flowers fresh in a vase"}]',
    '[{"word":"làng hoa Vạn Thành","meaning":"Van Thanh traditional flower village"},{"word":"trồng trong nhà kính","meaning":"grown inside protective greenhouses"},{"word":"hoa hồng nhung và cẩm tú cầu","meaning":"velvet roses and hydrangeas"},{"word":"hoa đồng tiền / hoa cúc","meaning":"gerbera daisies / chrysanthemums"},{"word":"tỉa nụ phụ buổi sáng","meaning":"pinching side buds in the morning"},{"word":"cắt hoa lúc sáng sớm","meaning":"harvesting cut stems at dawn"},{"word":"đi theo lối rãnh giữa hai luống","meaning":"walk along the path between flower beds"},{"word":"không sờ bóp nụ hoa non","meaning":"do not touch or squeeze young flower buds"},{"word":"bó hoa tươi cắt tại vườn","meaning":"farm-fresh cut flower bouquet"},{"word":"cắt xéo gốc và thay nước sạch","meaning":"trim stems diagonally and change clean water"}]',
    'Trong các nhà kính trồng hoa ở Đà Lạt, hệ thống ống tưới nhỏ giọt chạy sát mép luống đất và cánh hoa tươi rất nhạy cảm với hơi nóng bàn tay; chỉ đứng ở rãnh đi chính và ngắm bằng mắt là cách cư xử tinh tế nhất với người làm vườn.',
    '["Dạ con chào cô Thu! Nhà kính ấm và thơm mùi hoa quá, vườn nhà mình ở Vạn Thành đang trồng những loại hoa nào là chính vậy cô?","Mỗi ngày cô thường bắt đầu chăm sóc, tỉa nụ và cắt hoa gửi đi chợ từ mấy giờ sáng ạ?","Cô ơi, con xin phép đứng ở lối đi giữa hai luống để chụp vài tấm ảnh nhé, con sẽ cẩn thận không chạm vào nụ hoa và ống tưới ạ.","Một bó hoa hồng nhung cô vừa cắt sáng nay bán tại vườn bao nhiêu tiền vậy cô?","Khi mang bó hoa này về phòng cắm bình thì con nên chăm nước thế nào để hoa nở đều và tươi lâu hả cô?","Dạ cô gói giúp con một bó hồng nhung này nhé, con cảm ơn cô Thu đã đón tiếp rất hiền hòa ạ!"]',
    12,
    'ACTIVE'
)
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    title_vi = VALUES(title_vi),
    title_en = VALUES(title_en),
    level = VALUES(level),
    topic = VALUES(topic),
    destination = VALUES(destination),
    difficulty = VALUES(difficulty),
    duration = VALUES(duration),
    thumbnail = VALUES(thumbnail),
    cover_image = VALUES(cover_image),
    overview = VALUES(overview),
    overview_vi = VALUES(overview_vi),
    overview_en = VALUES(overview_en),
    ai_role_name = VALUES(ai_role_name),
    ai_role_title = VALUES(ai_role_title),
    ai_role_avatar = VALUES(ai_role_avatar),
    ai_role_tone = VALUES(ai_role_tone),
    ai_role_initial_greeting = VALUES(ai_role_initial_greeting),
    learner_role_title = VALUES(learner_role_title),
    learner_role_context = VALUES(learner_role_context),
    objectives_json = VALUES(objectives_json),
    vocabulary_hints_json = VALUES(vocabulary_hints_json),
    cultural_tip = VALUES(cultural_tip),
    sample_hints_json = VALUES(sample_hints_json),
    max_turns = VALUES(max_turns),
    status = CASE WHEN status IN ('ARCHIVED', 'IN_REVIEW') THEN status ELSE VALUES(status) END;
