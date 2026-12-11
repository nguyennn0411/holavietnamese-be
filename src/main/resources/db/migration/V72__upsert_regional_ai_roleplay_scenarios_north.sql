-- ============================================================================
-- Migration : V72__upsert_regional_ai_roleplay_scenarios_north.sql
-- Version   : V72
-- Purpose   : UPSERT complete, culturally grounded bilingual AI Roleplay
--             scenarios for NORTHERN VIETNAM (NORTH) (10 scenarios).
-- Scope     : Destinations: ha-noi (Hà Nội), vinh-ha-long (Vịnh Hạ Long), ninh-binh (Ninh Bình), sa-pa (Sa Pa), ha-giang (Hà Giang).
-- Reused IDs: goi-mon-pho-ha-noi.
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
-- Scenario : mua-canh-dao-ngay-tet-ha-noi (NEW)
-- Paired   : Culture article `tet-truyen-thong-ha-noi` [Destination: Hà Nội]
-- Level    : A2 | Topic: shopping | Difficulty: Trung bình | Duration: 8-12 phút
-- Image    : File:Tet Hanoi.JPG (CC BY-SA 3.0, Author: Chrisvomberg)
--            Source: https://commons.wikimedia.org/wiki/File:Tet_Hanoi.JPG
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
    'mua-canh-dao-ngay-tet-ha-noi',
    'Mua cành đào tại chợ hoa Tết Hà Nội',
    'Mua cành đào tại chợ hoa Tết Hà Nội',
    'Buying a Peach Blossom Branch at a Hanoi Tet Flower Market',
    'A2',
    'shopping',
    'Hà Nội',
    'Trung bình',
    '8-12 phút',
    'https://upload.wikimedia.org/wikipedia/commons/4/4b/Tet_Hanoi.JPG',
    'https://upload.wikimedia.org/wikipedia/commons/4/4b/Tet_Hanoi.JPG',
    'Những ngày giáp Tết Nguyên Đán, bạn đang dạo chợ hoa Hàng Lược trong tiết trời se lạnh của phố cổ Hà Nội để mua một cành đào Nhật Tân về trang trí căn hộ. Bạn dừng lại trước quầy hoa đào rực rỡ của cô Lan. Trong cuộc trò chuyện này, bạn cần chào hỏi lễ phép theo cách xưng hô "cô – cháu", hỏi giá và chọn cành có nhiều nụ hoa nở đúng dịp Tết, hỏi ý nghĩa hoa đào trong văn hóa Tết miền Bắc, thương lượng nhẹ nhàng lấy lộc đầu xuân và gửi lời chúc mừng năm mới.',
    'Những ngày giáp Tết Nguyên Đán, bạn đang dạo chợ hoa Hàng Lược trong tiết trời se lạnh của phố cổ Hà Nội để mua một cành đào Nhật Tân về trang trí căn hộ. Bạn dừng lại trước quầy hoa đào rực rỡ của cô Lan. Trong cuộc trò chuyện này, bạn cần chào hỏi lễ phép theo cách xưng hô "cô – cháu", hỏi giá và chọn cành có nhiều nụ hoa nở đúng dịp Tết, hỏi ý nghĩa hoa đào trong văn hóa Tết miền Bắc, thương lượng nhẹ nhàng lấy lộc đầu xuân và gửi lời chúc mừng năm mới.',
    'In the chilly days leading up to Lunar New Year, you are strolling through Hang Luoc Flower Market in Hanoi’s Old Quarter to pick a Nhat Tan peach blossom branch for your apartment. Stopping at Auntie Lan’s colorful flower stall, you will greet her respectfully using "co – chau", ask prices, choose a branch with plump buds timed to bloom over Tet, inquire about the cultural meaning of peach blossoms, negotiate politely for New Year good luck, and offer warm Tet wishes.',
    'Cô Lan (Người bán hoa đào Nhật Tân)',
    'Chủ quầy hoa đào Tết tại chợ hoa Hàng Lược, Hà Nội',
    '🌸',
    'Ấm áp, niềm nở, tự hào về nghề trồng đào Nhật Tân; luôn xưng "cô" – gọi người học là "cháu", dùng từ ngữ miền Bắc tự nhiên ("cành đào", "nụ bụ", "chơi Tết", "lấy lộc") và hướng dẫn tận tình cách cắm hoa giữ tươi.',
    'Chào cháu! Hôm nay trời Hà Nội se lạnh đúng không khí Tết rồi nhỉ. Cháu đi ngắm chợ hoa hay muốn chọn một cành đào nhỏ, đào phai về bày nhà chơi Tết đấy?',
    'Khách nước ngoài lần đầu đón Tết Nguyên Đán tại Hà Nội',
    'Bạn muốn mua một cành đào vừa vặn đặt trên bàn phòng khách, nhiều nụ hoa để nở đúng ba ngày Tết, hỏi ý nghĩa hoa đào và thương lượng nhẹ nhàng trước khi chúc Tết cô bán hoa.',
    '[{"id":"task-1","label":"Chào hỏi cô Lan bằng cách xưng hô \\"cô – cháu\\" và nêu nhu cầu mua cành đào chơi Tết","labelEn":"Greet Auntie Lan using \\"co – chau\\" and state that you want to buy a peach blossom branch for Tet"},{"id":"task-2","label":"Hỏi giá và nhờ tư vấn chọn cành đào có nhiều nụ hoa để nở đúng ba ngày Tết","labelEn":"Ask the price and request advice on picking a branch with plenty of buds to bloom during Tet"},{"id":"task-3","label":"Hỏi về ý nghĩa của hoa đào (hoặc cây quất) trong ngày Tết truyền thống Hà Nội","labelEn":"Ask about the cultural meaning of peach blossoms (or kumquat trees) during Hanoi Tet"},{"id":"task-4","label":"Đề nghị bớt giá nhẹ nhàng lấy lộc đầu năm và chốt mua cành đào","labelEn":"Politely ask for a small New Year lucky discount and confirm your purchase"},{"id":"task-5","label":"Cảm ơn và gửi lời chúc Tết tốt đẹp đến cô Lan cùng gia đình","labelEn":"Thank Auntie Lan and offer warm Lunar New Year wishes to her and her family"}]',
    '[{"word":"cành đào phai","meaning":"pale pink peach blossom branch"},{"word":"nụ hoa","meaning":"flower bud"},{"word":"nở đúng ba ngày Tết","meaning":"to bloom right over the three days of Tet"},{"word":"cây quất","meaning":"ornamental kumquat tree"},{"word":"chơi Tết","meaning":"to decorate and celebrate for Tet"},{"word":"ý nghĩa may mắn, bình an","meaning":"meaning of good fortune and peace"},{"word":"bớt một chút lấy lộc","meaning":"give a small lucky New Year discount"},{"word":"lì xì / mừng tuổi","meaning":"New Year lucky red envelope"},{"word":"chúc mừng năm mới","meaning":"Happy New Year"},{"word":"buôn may bán đắt","meaning":"wishing brisk and prosperous sales"}]',
    'Khi mua hoa tại chợ Tết Hà Nội, hỏi người bán về độ hé của nụ hoa ("nụ này mấy hôm nữa thì nở ạ?") và cách thay nước ấm cho bình đào vừa giúp bạn chọn được cành hoa bền đẹp, vừa tạo thiện cảm rất tự nhiên với người trồng hoa.',
    '["Chào cô ạ! Đây là lần đầu cháu đón Tết ở Hà Nội nên cháu muốn mua một cành đào nhỏ về bày phòng khách ạ.","Cô ơi, cành đào phai có nhiều nụ hoa bên này giá bao nhiêu tiền vậy ạ?","Cháu nên chọn cành như thế nào để hoa nở đẹp đúng vào mùng Một Tết hả cô?","Cô cho cháu hỏi vì sao người Hà Nội lại thích bày hoa đào và cây quất trong nhà ngày Tết ạ?","Cô bớt cho cháu một chút lấy lộc đầu xuân được không ạ? Cháu lấy cành này luôn nhé!","Cháu cảm ơn cô nhiều ạ! Năm mới cháu chúc cô mạnh khỏe và buôn may bán đắt nhé ạ!"]',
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
-- Scenario : goi-mon-pho-ha-noi (REUSED SEED ID - UPDATE)
-- Paired   : Culture article `bi-quyet-pho-ha-noi` [Destination: Hà Nội]
-- Level    : A1 | Topic: dining | Difficulty: Dễ | Duration: 5-8 phút
-- Image    : File:Phở bò, Cầu Giấy, Hà Nội.jpg (CC BY-SA 3.0, Author: Codename5281)
--            Source: https://commons.wikimedia.org/wiki/File:Ph%E1%BB%9F_b%C3%B2,_C%E1%BA%A7u_Gi%E1%BA%A5y,_H%C3%A0_N%E1%BB%99i.jpg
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
    'goi-mon-pho-ha-noi',
    'Gọi món tại quán Phở gia truyền Hà Nội',
    'Gọi món tại quán Phở gia truyền Hà Nội',
    'Ordering at a Traditional Hanoi Pho Shop',
    'A1',
    'dining',
    'Hà Nội',
    'Dễ',
    '5-8 phút',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/9/99/Ph%E1%BB%9F_b%C3%B2%2C_C%E1%BA%A7u_Gi%E1%BA%A5y%2C_H%C3%A0_N%E1%BB%99i.jpg/1280px-Ph%E1%BB%9F_b%C3%B2%2C_C%E1%BA%A7u_Gi%E1%BA%A5y%2C_H%C3%A0_N%E1%BB%99i.jpg',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/9/99/Ph%E1%BB%9F_b%C3%B2%2C_C%E1%BA%A7u_Gi%E1%BA%A5y%2C_H%C3%A0_N%E1%BB%99i.jpg/1280px-Ph%E1%BB%9F_b%C3%B2%2C_C%E1%BA%A7u_Gi%E1%BA%A5y%2C_H%C3%A0_N%E1%BB%99i.jpg',
    'Bạn vừa đặt chân đến khu phố cổ Hà Nội vào một buổi sáng sớm se lạnh và ghé vào một quán phở bò gia truyền đông khách có nồi nước dùng nghi ngút khói ngay cửa quán. Cô Mai chủ quán nhanh nhẹn ra đón khách. Ở trình độ sơ cấp A1, bạn cần chào hỏi và xác nhận chỗ ngồi, gọi một bát phở bò theo khẩu vị riêng (tái hoặc chín, ít hành, không cay), gọi thêm quẩy giòn cùng đồ uống và hỏi tổng số tiền thanh toán.',
    'Bạn vừa đặt chân đến khu phố cổ Hà Nội vào một buổi sáng sớm se lạnh và ghé vào một quán phở bò gia truyền đông khách có nồi nước dùng nghi ngút khói ngay cửa quán. Cô Mai chủ quán nhanh nhẹn ra đón khách. Ở trình độ sơ cấp A1, bạn cần chào hỏi và xác nhận chỗ ngồi, gọi một bát phở bò theo khẩu vị riêng (tái hoặc chín, ít hành, không cay), gọi thêm quẩy giòn cùng đồ uống và hỏi tổng số tiền thanh toán.',
    'You have just arrived in Hanoi’s Old Quarter on a crisp morning and stepped into a lively traditional family-run beef pho shop where clear bone broth simmers at the entrance. Greeted by Auntie Mai, the shop owner, you will practice A1 Vietnamese by confirming an open table, ordering a bowl of beef pho tailored to your taste (less scallion, not spicy), adding crispy quay and a drink, and asking for the bill.',
    'Cô Mai (Chủ quán Phở)',
    'Chủ quán phở bò gia truyền tại phố cổ Hà Nội',
    '🍜',
    'Thân thiện, xởi lởi, phục vụ nhanh nhẹn đúng nhịp quán ăn sáng Hà Nội; luôn xưng "cô" – gọi "cháu", dùng từ miền Bắc tự nhiên ("bát phở", "nước dùng", "quẩy giòn", "cốc trà đá") và nói câu ngắn gọn dễ hiểu cho trình độ A1.',
    'Chào cháu! Quán cô đang còn bàn trống ngay cạnh cửa sổ thoáng kia kìa, mời cháu vào ngồi nhé! Sáng nay cháu muốn ăn phở bò tái, phở chín hay tái chín nào?',
    'Du khách nước ngoài ăn sáng tại quán phở Hà Nội',
    'Bạn muốn tìm chỗ ngồi, gọi một bát phở bò ít hành và không cay, gọi thêm đĩa quẩy giòn cùng cốc trà đá, sau đó hỏi giá tiền và cảm ơn cô chủ quán.',
    '[{"id":"task-1","label":"Chào hỏi và xác nhận chỗ ngồi tại quán","labelEn":"Greet the owner and confirm an available seat at the shop"},{"id":"task-2","label":"Gọi một bát phở bò (tái/chín) kèm yêu cầu đặc biệt (ít hành/không cay)","labelEn":"Order a bowl of beef pho (rare/well-done) with a preference (less scallion or not spicy)"},{"id":"task-3","label":"Gọi thêm đồ uống (trà đá/sữa đậu nành) và quẩy giòn","labelEn":"Order an extra drink (iced tea or soy milk) and crispy fried dough sticks (quay)"},{"id":"task-4","label":"Hỏi giá tiền và cảm ơn thanh toán","labelEn":"Ask how much the meal costs and thank the owner when paying"}]',
    '[{"word":"bát phở tái chín","meaning":"a bowl of pho with rare and well-done beef"},{"word":"ít hành thôi ạ","meaning":"just a little scallion, please"},{"word":"không cay","meaning":"not spicy / no chili"},{"word":"nước dùng","meaning":"clear pho bone broth"},{"word":"một đĩa quẩy giòn","meaning":"a plate of crispy fried dough sticks"},{"word":"một cốc trà đá","meaning":"a glass of iced green tea"},{"word":"dấm tỏi","meaning":"pickled garlic vinegar"},{"word":"còn bàn trống không ạ?","meaning":"is there an empty table available?"},{"word":"hết bao nhiêu tiền ạ?","meaning":"how much does it cost in total?"},{"word":"phở ngon lắm ạ","meaning":"the pho is very delicious"}]',
    'Tại các quán phở truyền thống Hà Nội buổi sáng, người ăn thường nếm thử một thìa nước dùng nguyên bản trước khi thêm dấm tỏi hoặc chanh, và nhúng quẩy giòn trực tiếp vào bát phở nóng.',
    '["Chào cô ạ! Cháu ngồi ở bàn cạnh cửa sổ này được không ạ?","Cô cho cháu một bát phở bò tái chín, ít hành và không cay nhé ạ.","Cho cháu gọi thêm một đĩa quẩy giòn và một cốc trà đá nữa ạ.","Nước dùng phở ở quán cô thơm và ngon lắm ạ!","Cô ơi, của cháu tất cả hết bao nhiêu tiền ạ?","Cháu gửi tiền cô ạ, cháu cảm ơn cô nhiều nhé!"]',
    10,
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
-- Scenario : tro-chuyen-lang-chai-cua-van (NEW)
-- Paired   : Culture article `lang-chai-cua-van-ha-long` [Destination: Vịnh Hạ Long]
-- Level    : B1 | Topic: travel | Difficulty: Trung bình | Duration: 10-15 phút
-- Image    : File:Cua Van Floating Village.jpg (CC BY 4.0, Author: David Stanley)
--            Source: https://commons.wikimedia.org/wiki/File:Cua_Van_Floating_Village.jpg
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
    'tro-chuyen-lang-chai-cua-van',
    'Trò chuyện với hướng dẫn viên về đời sống làng chài Cửa Vạn',
    'Trò chuyện với hướng dẫn viên về đời sống làng chài Cửa Vạn',
    'Chatting with a Guide About Life in Cua Van Fishing Village',
    'B1',
    'travel',
    'Vịnh Hạ Long',
    'Trung bình',
    '10-15 phút',
    'https://upload.wikimedia.org/wikipedia/commons/1/16/Cua_Van_Floating_Village.jpg',
    'https://upload.wikimedia.org/wikipedia/commons/1/16/Cua_Van_Floating_Village.jpg',
    'Bạn đang ngồi trên chiếc đò nan chèo tay tham quan khu vực làng chài Cửa Vạn và Trung tâm Văn hóa nổi giữa lòng vịnh Hạ Long. Anh Hải — hướng dẫn viên sinh ra trong một gia đình ngư dân vùng vịnh — đang đồng hành cùng bạn. Hãy đặt câu hỏi mở để tìm hiểu lịch sử sinh hoạt trên nhà bè và nghề cá xưa, sự thay đổi đời sống từ khi bà con chuyển lên bờ tái định cư, cách gìn giữ điệu hát giao duyên và các quy tắc bảo vệ môi trường vịnh.',
    'Bạn đang ngồi trên chiếc đò nan chèo tay tham quan khu vực làng chài Cửa Vạn và Trung tâm Văn hóa nổi giữa lòng vịnh Hạ Long. Anh Hải — hướng dẫn viên sinh ra trong một gia đình ngư dân vùng vịnh — đang đồng hành cùng bạn. Hãy đặt câu hỏi mở để tìm hiểu lịch sử sinh hoạt trên nhà bè và nghề cá xưa, sự thay đổi đời sống từ khi bà con chuyển lên bờ tái định cư, cách gìn giữ điệu hát giao duyên và các quy tắc bảo vệ môi trường vịnh.',
    'Seated aboard a hand-rowed bamboo sampan gliding past Cua Van Floating Village and its Floating Cultural Center in Ha Long Bay, you are chatting with Hai, a local heritage guide raised in a bay fishing family. Practice B1 Vietnamese by asking open-ended questions about traditional fishing livelihoods, how life changed after mainland resettlement, preserving antiphonal folk songs, and keeping the bay free of plastic waste.',
    'Anh Hải (Hướng dẫn viên di sản vịnh Hạ Long)',
    'Hướng dẫn viên văn hóa địa phương gắn bó với làng chài Cửa Vạn',
    '🚣',
    'Chân thành, am hiểu sâu sắc đời sống vạn chài; xưng "anh" – gọi "bạn" hoặc "em", kể chuyện sinh động và giải thích khách quan sự khác nhau giữa cuộc sống nhà bè trước đây với cuộc sống tái định cư hiện nay.',
    'Chào bạn! Mình vừa rời tàu lớn sang đò nan rồi, bạn nhớ cài chặt áo phao nhé. Trước mặt chúng ta là khu vực làng chài Cửa Vạn và Trung tâm Văn hóa nổi đấy — bạn có tò mò trước đây các gia đình ngư dân sinh sống trên mặt vịnh như thế nào không?',
    'Du khách nước ngoài yêu thích văn hóa biển và du lịch bền vững',
    'Bạn muốn tìm hiểu nghề đánh bắt truyền thống, hiện trạng cư trú sau khi ngư dân tái định cư trên đất liền, các nét văn hóa đang được bảo tồn tại Cửa Vạn và quy định giữ sạch môi trường vịnh.',
    '[{"id":"task-1","label":"Chào hỏi và hỏi về lịch sử nghề đánh cá, sinh hoạt trên nhà bè tại Cửa Vạn trước đây","labelEn":"Greet the guide and ask about historical fishing livelihoods and raft-house life in Cua Van"},{"id":"task-2","label":"Tìm hiểu hiện trạng cư trú ngày nay sau khi phần lớn ngư dân chuyển lên đất liền tái định cư","labelEn":"Ask how community residence changed after most families resettled on the mainland"},{"id":"task-3","label":"Hỏi về các giá trị văn hóa phi vật thể đang được bảo tồn như hát giao duyên hoặc Trung tâm Văn hóa nổi","labelEn":"Inquire about intangible heritage preserved today, such as folk singing or the Floating Cultural Center"},{"id":"task-4","label":"Hỏi những quy định bảo vệ môi trường biển và cách ứng xử tôn trọng ngư dân khi tham quan","labelEn":"Ask about marine environmental rules and respectful etiquette toward local rowers and fishermen"}]',
    '[{"word":"làng chài Cửa Vạn","meaning":"Cua Van floating fishing village"},{"word":"nhà bè nổi","meaning":"floating raft house"},{"word":"ngư dân vùng vịnh","meaning":"bay fishermen / fishing families"},{"word":"chuyển lên bờ tái định cư","meaning":"relocated to mainland resettlement areas"},{"word":"Trung tâm Văn hóa nổi","meaning":"Floating Cultural Center"},{"word":"hát giao duyên","meaning":"traditional antiphonal courtship folk singing"},{"word":"đò nan chèo tay","meaning":"hand-rowed woven bamboo sampan"},{"word":"đan lưới / câu mực đêm","meaning":"weaving nets / night squid fishing"},{"word":"không rác thải nhựa dùng một lần","meaning":"zero single-use plastic waste"},{"word":"bảo tồn di sản thiên nhiên","meaning":"conserving natural heritage"}]',
    'Vịnh Hạ Long áp dụng quy định nghiêm ngặt không mang đồ nhựa dùng một lần xuống tàu thuyền tham quan; khi trò chuyện với người chèo đò tại Cửa Vạn, sự lắng nghe và xin phép trước khi chụp ảnh luôn được bà con trân trọng.',
    '["Chào anh Hải! Trước đây các gia đình ngư dân ở Cửa Vạn sinh hoạt và đánh bắt cá trên nhà bè như thế nào ạ?","Hiện nay bà con còn sống thường xuyên trên vịnh không hay đã chuyển lên đất liền rồi vậy anh?","Từ khi chuyển lên khu tái định cư trên bờ thì việc học hành của trẻ em và nghề chèo đò du lịch thay đổi ra sao ạ?","Anh có thể kể thêm về điệu hát giao duyên và những hiện vật trong Trung tâm Văn hóa nổi Cửa Vạn không ạ?","Khi ngồi đò nan tham quan, du khách cần tuân thủ những quy định gì để bảo vệ môi trường nước vịnh Hạ Long ạ?","Cảm ơn anh Hải đã chia sẻ rất chi tiết, lát nữa trước khi chụp ảnh bác chèo đò mình sẽ xin phép trước ạ."]',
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
-- Scenario : mua-cha-muc-ha-long-lam-qua (NEW)
-- Paired   : Culture article `nghe-cha-muc-gia-tay-ha-long` [Destination: Vịnh Hạ Long]
-- Level    : A2 | Topic: shopping | Difficulty: Dễ | Duration: 8-12 phút
-- Image    : File:Chả mực.jpg (CC BY-SA 4.0, Author: Hoangkid (Đặng Thái Hoàng))
--            Source: https://commons.wikimedia.org/wiki/File:Ch%E1%BA%A3_m%E1%BB%B1c.jpg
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
    'mua-cha-muc-ha-long-lam-qua',
    'Mua chả mực giã tay Hạ Long làm quà',
    'Mua chả mực giã tay Hạ Long làm quà',
    'Buying Hand-Pounded Ha Long Squid Cakes as Gifts',
    'A2',
    'shopping',
    'Vịnh Hạ Long',
    'Dễ',
    '8-12 phút',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/2/25/Ch%E1%BA%A3_m%E1%BB%B1c.jpg/1280px-Ch%E1%BA%A3_m%E1%BB%B1c.jpg',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/2/25/Ch%E1%BA%A3_m%E1%BB%B1c.jpg/1280px-Ch%E1%BA%A3_m%E1%BB%B1c.jpg',
    'Trước khi rời Quảng Ninh về lại Hà Nội, bạn ghé chợ Hạ Long I để mua đặc sản chả mực giã tay làm quà cho bạn bè. Tại quầy gia truyền của chị Thảo, những mẻ chả mực chiên vàng ươm vừa vớt ra còn thơm phức. Bạn cần hỏi phân biệt loại chả mực giã tay từ mực nang tươi và giá bán theo cân, nhờ đóng gói hút chân không, hỏi cách bảo quản khi đi xe đường xa cũng như cách chiên nóng lại tại nhà trước khi thanh toán.',
    'Trước khi rời Quảng Ninh về lại Hà Nội, bạn ghé chợ Hạ Long I để mua đặc sản chả mực giã tay làm quà cho bạn bè. Tại quầy gia truyền của chị Thảo, những mẻ chả mực chiên vàng ươm vừa vớt ra còn thơm phức. Bạn cần hỏi phân biệt loại chả mực giã tay từ mực nang tươi và giá bán theo cân, nhờ đóng gói hút chân không, hỏi cách bảo quản khi đi xe đường xa cũng như cách chiên nóng lại tại nhà trước khi thanh toán.',
    'Before traveling back from Quang Ninh to Hanoi, you stop at Ha Long Market I to buy authentic hand-pounded squid cakes (cha muc gia tay) as gifts. At Ms. Thao’s family counter, golden patties have just come out of the pan. Practice A2 Vietnamese by asking about hand-pounded quality and price per kilogram, requesting vacuum-sealed half-kilo packs, checking cold-storage and reheating methods, and completing payment.',
    'Chị Thảo (Chủ quầy chả mực gia truyền chợ Hạ Long)',
    'Chủ cơ sở làm chả mực giã tay tại chợ Hạ Long I',
    '🦑',
    'Xởi lởi, nhanh nhẹn, thật thà đúng phong cách tiểu thương vùng biển Quảng Ninh; xưng "chị" – gọi "em", sẵn sàng mời khách nếm thử và tư vấn kỹ cách đóng thùng đá đi đường xa.',
    'Chào em! Mẻ chả mực nang giã tay nhà chị vừa chiên vớt ra nóng hổi đây, mời em nếm thử một miếng xem có giòn ngọt không nhé! Em mua ăn ngay hay mua mang đi xa làm quà thế?',
    'Du khách mua đặc sản biển Hạ Long mang về làm quà',
    'Bạn muốn mua 1 cân chả mực giã tay chia làm hai túi nửa cân hút chân không để đi xe 3 tiếng về Hà Nội, hỏi cách bảo quản và cách làm nóng lại trước khi thanh toán.',
    '[{"id":"task-1","label":"Hỏi về loại chả mực giã tay từ mực nang và giá bán tính theo cân (kilôgam)","labelEn":"Ask about hand-pounded cuttlefish cakes and the price per kilogram"},{"id":"task-2","label":"Đặt mua số lượng cụ thể và nhờ đóng gói hút chân không để đi đường xa","labelEn":"Order a specific weight and request vacuum-sealed packaging for travel"},{"id":"task-3","label":"Hỏi cách bảo quản trong quá trình di chuyển và khi cất tủ lạnh ở nhà","labelEn":"Ask how to keep the squid cakes fresh during transit and in the freezer at home"},{"id":"task-4","label":"Hỏi cách chế biến / làm nóng lại khi ăn và xác nhận tổng tiền thanh toán","labelEn":"Ask how to reheat and serve the squid cakes at home, then confirm the total payment"}]',
    '[{"word":"chả mực giã tay","meaning":"hand-pounded squid cake"},{"word":"mực nang tươi","meaning":"fresh thick-fleshed cuttlefish"},{"word":"bao nhiêu tiền một cân?","meaning":"how much per kilogram?"},{"word":"hai túi nửa cân","meaning":"two half-kilogram packs"},{"word":"đóng gói hút chân không","meaning":"vacuum-sealed packaging"},{"word":"bảo quản ngăn đá","meaning":"store in the freezer"},{"word":"thùng xốp giữ lạnh","meaning":"insulated cooler box"},{"word":"chiên lại / nồi chiên không dầu","meaning":"re-fry / air fryer"},{"word":"ăn kèm xôi trắng hoặc bánh cuốn","meaning":"eat with sticky rice or steamed rice rolls"},{"word":"chuyển khoản / quét mã QR","meaning":"bank transfer / scan QR code"}]',
    'Ở miền Bắc, người bán thường dùng đơn vị "cân" (1 cân = 1 kg) và "lạng" (1 lạng = 100g). Tại các quầy chả mực uy tín ở chợ Hạ Long, việc nếm thử trước khi mua và nhờ đóng túi hút chân không miễn phí là dịch vụ rất quen thuộc.',
    '["Chào chị ạ! Miếng chả mực giòn ngọt quá, loại chả mực giã tay này giá bao nhiêu tiền một cân vậy chị?","Em mua mang về Hà Nội làm quà, chị lấy cho em một cân chia làm hai túi nửa cân hút chân không nhé ạ.","Em đi xe khách khoảng ba tiếng mới về tới nhà thì bảo quản thế nào để chả không bị hỏng hả chị?","Khi mang về nhà cất ngăn đá thì giữ được bao lâu và lúc ăn mình làm nóng lại thế nào cho giòn ạ?","Chả mực Hạ Long ăn kèm với món gì là hợp vị nhất vậy chị?","Dạ tổng cộng của em hết bao nhiêu tiền, em quét mã QR thanh toán cho chị nhé!"]',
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
-- Scenario : tham-quan-den-vua-dinh-hoa-lu (NEW)
-- Paired   : Culture article `co-do-hoa-lu-ninh-binh` [Destination: Ninh Bình]
-- Level    : B1 | Topic: travel | Difficulty: Trung bình | Duration: 10-15 phút
-- Image    : File:Temple commémoratif au roi Dinh Tien Hoang (Hoa Lu).jpg (CC BY 2.0, Author: Jean-Pierre Dalbéra)
--            Source: https://commons.wikimedia.org/wiki/File:Temple_comm%C3%A9moratif_au_roi_Dinh_Tien_Hoang_(Hoa_Lu).jpg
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
    'tham-quan-den-vua-dinh-hoa-lu',
    'Tham quan đền Vua Đinh và tìm hiểu lịch sử Cố đô Hoa Lư',
    'Tham quan đền Vua Đinh và tìm hiểu lịch sử Cố đô Hoa Lư',
    'Visiting King Dinh Temple and Exploring Hoa Lu Ancient Capital',
    'B1',
    'travel',
    'Ninh Bình',
    'Trung bình',
    '10-15 phút',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/b/be/Temple_comm%C3%A9moratif_au_roi_Dinh_Tien_Hoang_%28Hoa_Lu%29.jpg/1280px-Temple_comm%C3%A9moratif_au_roi_Dinh_Tien_Hoang_%28Hoa_Lu%29.jpg',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/b/be/Temple_comm%C3%A9moratif_au_roi_Dinh_Tien_Hoang_%28Hoa_Lu%29.jpg/1280px-Temple_comm%C3%A9moratif_au_roi_Dinh_Tien_Hoang_%28Hoa_Lu%29.jpg',
    'Bạn đang đứng trước cổng nghi môn rêu phong của đền Vua Đinh Tiên Hoàng dưới chân núi Mã Yên thuộc Khu di tích lịch sử Cố đô Hoa Lư (Ninh Bình). Chị Minh Anh — thuyết minh viên tại khu di tích — đang giới thiệu về kinh đô đầu tiên của nhà nước Đại Cồ Việt. Bạn hãy đặt câu hỏi để tìm hiểu bối cảnh lịch sử thế kỷ X, ý nghĩa chiếc sập rồng đá nguyên khối, truyền thống tưởng nhớ tiền nhân qua Lễ hội Hoa Lư và những quy tắc trang phục, ứng xử trước khi vào chính điện.',
    'Bạn đang đứng trước cổng nghi môn rêu phong của đền Vua Đinh Tiên Hoàng dưới chân núi Mã Yên thuộc Khu di tích lịch sử Cố đô Hoa Lư (Ninh Bình). Chị Minh Anh — thuyết minh viên tại khu di tích — đang giới thiệu về kinh đô đầu tiên của nhà nước Đại Cồ Việt. Bạn hãy đặt câu hỏi để tìm hiểu bối cảnh lịch sử thế kỷ X, ý nghĩa chiếc sập rồng đá nguyên khối, truyền thống tưởng nhớ tiền nhân qua Lễ hội Hoa Lư và những quy tắc trang phục, ứng xử trước khi vào chính điện.',
    'Standing before the moss-covered gate of King Dinh Tien Hoang Temple beneath Ma Yen Mountain in Hoa Lu Ancient Capital (Ninh Binh), you meet Minh Anh, an on-site heritage interpreter. Practice B1 Vietnamese by asking about tenth-century Dai Co Viet and Hoa Lu’s natural karst defenses, the seventeenth-century carved stone dragon bed, the annual commemorative festival, and proper etiquette inside the inner sanctuary.',
    'Chị Minh Anh (Thuyết minh viên Cố đô Hoa Lư)',
    'Thuyết minh viên di sản tại Khu di tích lịch sử – văn hóa Cố đô Hoa Lư',
    '🏛️',
    'Điềm đạm, truyền cảm, chuẩn mực lịch sử; xưng "mình" hoặc "chị" – gọi "bạn" hoặc "em", giải thích rõ các thuật ngữ lịch sử cho người nước ngoài và nhắc nhở tinh tế về phép tắc nơi thờ tự.',
    'Chào mừng bạn đến với Cố đô Hoa Lư — kinh đô đá đầu tiên của nhà nước Đại Cồ Việt từ thế kỷ thứ mười! Chúng ta đang đứng ngay trục thần đạo dẫn vào đền thờ Vua Đinh Tiên Hoàng, bạn muốn tìm hiểu trước về địa thế núi đá phòng thủ nơi đây hay kiến trúc ngôi đền cổ này?',
    'Người nước ngoài học tiếng Việt yêu thích lịch sử Việt Nam',
    'Bạn muốn hiểu vì sao Hoa Lư từng được chọn làm kinh đô, giá trị điêu khắc của sập rồng đá, ý nghĩa văn hóa tưởng nhớ các vị vua Đinh – Tiền Lê và các quy tắc ứng xử trước khi bước vào chính điện.',
    '[{"id":"task-1","label":"Hỏi về bối cảnh lịch sử thế kỷ X và lý do vua Đinh Tiên Hoàng chọn Hoa Lư làm kinh đô","labelEn":"Ask about the tenth-century historical context and why King Dinh chose Hoa Lu as the capital"},{"id":"task-2","label":"Tìm hiểu giá trị kiến trúc, nghệ thuật của đền Vua Đinh (như sập rồng đá hoặc bố cục đền)","labelEn":"Inquire about the architectural and artistic features of King Dinh Temple, such as the stone dragon bed"},{"id":"task-3","label":"Hỏi về truyền thống tưởng nhớ tiền nhân và Lễ hội Hoa Lư hằng năm của người dân địa phương","labelEn":"Ask about the tradition of honoring founding monarchs and the annual Hoa Lu Festival"},{"id":"task-4","label":"Xác nhận quy tắc trang phục, đi lại và ứng xử trang nghiêm trước khi bước vào chính điện","labelEn":"Confirm dress codes and respectful conduct rules before entering the inner sanctuary"}]',
    '[{"word":"Cố đô Hoa Lư","meaning":"Hoa Lu Ancient Capital (968–1010)"},{"word":"nhà nước Đại Cồ Việt","meaning":"the tenth-century state of Dai Co Viet"},{"word":"tường thành núi đá vôi","meaning":"natural limestone karst defensive walls"},{"word":"đền Vua Đinh và đền Vua Lê","meaning":"Temples of King Dinh and King Le"},{"word":"sập rồng đá nguyên khối","meaning":"monolithic carved stone dragon bed"},{"word":"cờ lau tập trận","meaning":"reed-flag childhood military drills of Dinh Bo Linh"},{"word":"uống nước nhớ nguồn","meaning":"when drinking water, remember its source (gratitude)"},{"word":"chính điện / bái đường","meaning":"inner sanctuary / ceremonial hall"},{"word":"trang phục kín đáo, lịch sự","meaning":"modest and respectful attire"},{"word":"đi nhẹ, nói khẽ","meaning":"walk softly and speak quietly"}]',
    'Khi bước qua ngưỡng cửa gỗ cao vào chính điện các đền thờ cổ ở miền Bắc như đền Vua Đinh, du khách nên bỏ mũ nón, bước qua bệ cửa thay vì giẫm chân trực tiếp lên ngưỡng gỗ và không chạm tay vào hiện vật đá cổ.',
    '["Chào chị Minh Anh! Vì sao vào năm 968 vua Đinh Tiên Hoàng lại chọn vùng núi đá vôi Hoa Lư làm kinh đô vậy ạ?","Chiếc sập rồng đá chạm nổi trước sân bái đường này được tạo tác từ thời kỳ nào và có điểm gì đặc biệt ạ?","Người dân Ninh Bình thường tổ chức Lễ hội Hoa Lư như thế nào để tưởng nhớ công lao của vua Đinh và vua Lê ạ?","Trước khi bước vào bên trong chính điện, em cần lưu ý quy định gì về trang phục, mũ nón và chụp ảnh không chị?","Tại sao đến năm 1010 kinh đô lại được dời từ Hoa Lư ra Thăng Long vậy chị?","Cảm ơn chị đã giải thích rất cuốn hút, nhờ vậy em hiểu sâu hơn đạo lý uống nước nhớ nguồn của người Việt ạ."]',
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
-- Scenario : goi-mon-dac-san-de-nui-ninh-binh (NEW)
-- Paired   : Culture article `am-thuc-de-nui-com-chay-ninh-binh` [Destination: Ninh Bình]
-- Level    : A2 | Topic: dining | Difficulty: Dễ | Duration: 8-12 phút
-- Image    : File:Cơm cháy thịt dê Ninh Bình.JPG (CC BY-SA 3.0, Author: Dongson.vmvn at Vietnamese Wikipedia)
--            Source: https://commons.wikimedia.org/wiki/File:C%C6%A1m_ch%C3%A1y_th%E1%BB%8Bt_d%C3%AA_Ninh_B%C3%ACnh.JPG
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
    'goi-mon-dac-san-de-nui-ninh-binh',
    'Gọi món tại nhà hàng đặc sản dê núi và cơm cháy Ninh Bình',
    'Gọi món tại nhà hàng đặc sản dê núi và cơm cháy Ninh Bình',
    'Ordering Mountain Goat and Crispy Scorched Rice at a Ninh Binh Restaurant',
    'A2',
    'dining',
    'Ninh Bình',
    'Dễ',
    '8-12 phút',
    'https://upload.wikimedia.org/wikipedia/commons/6/63/C%C6%A1m_ch%C3%A1y_th%E1%BB%8Bt_d%C3%AA_Ninh_B%C3%ACnh.JPG',
    'https://upload.wikimedia.org/wikipedia/commons/6/63/C%C6%A1m_ch%C3%A1y_th%E1%BB%8Bt_d%C3%AA_Ninh_B%C3%ACnh.JPG',
    'Sau buổi sáng tham quan Tràng An – Hoa Lư, bạn cùng một người bạn ghé vào nhà hàng đặc sản gia đình của anh Tuấn trên đường Trường Yên để ăn trưa. Bạn muốn thưởng thức thịt dê núi Ninh Bình và món cơm cháy trứ danh nhưng chưa biết nên chọn khẩu phần cỡ nào cho hai người và món nào chín kỹ, ít cay. Hãy nhờ chủ quán tư vấn, hỏi giá từng món, nêu rõ yêu cầu chế biến và hỏi cách ăn kèm lá thảo mộc, nước sốt.',
    'Sau buổi sáng tham quan Tràng An – Hoa Lư, bạn cùng một người bạn ghé vào nhà hàng đặc sản gia đình của anh Tuấn trên đường Trường Yên để ăn trưa. Bạn muốn thưởng thức thịt dê núi Ninh Bình và món cơm cháy trứ danh nhưng chưa biết nên chọn khẩu phần cỡ nào cho hai người và món nào chín kỹ, ít cay. Hãy nhờ chủ quán tư vấn, hỏi giá từng món, nêu rõ yêu cầu chế biến và hỏi cách ăn kèm lá thảo mộc, nước sốt.',
    'After a morning exploring Trang An and Hoa Lu, you and a friend stop for lunch at Tuan’s family specialty restaurant along Truong Yen Road. You want to try Ninh Binh mountain goat and crispy scorched rice (com chay) sized appropriately for two people, cooked thoroughly and mildly spiced. Practice A2 Vietnamese by asking for recommendations, checking portion sizes and prices, customizing preparation, and learning how to pair herbs and dipping sauce.',
    'Anh Tuấn (Quản lý nhà hàng đặc sản Trường Yên)',
    'Chủ quán ăn gia đình chuyên đặc sản dê núi và cơm cháy Ninh Bình',
    '🍲',
    'Hiếu khách, chu đáo, tư vấn thực tế giúp khách gọi vừa đủ không lãng phí; xưng "anh" – gọi "bạn" hoặc "em", hướng dẫn nhiệt tình cách cuốn lá sung chấm tương gừng và rưới sốt cơm cháy.',
    'Chào hai bạn! Đi thuyền Tràng An buổi sáng chắc thấm mệt rồi nhỉ, mời hai bạn ngồi bàn gần quạt mát nhé! Hôm nay hai bạn muốn thử đặc sản dê núi với cơm cháy nóng của Ninh Bình phải không ạ?',
    'Du khách dùng bữa trưa cùng bạn sau chuyến tham quan Ninh Bình',
    'Bàn bạn có 2 người, muốn gọi 1 món dê núi chín kỹ (như dê hấp gừng sả hoặc dê nướng) cỡ nhỏ ít cay, 1 đĩa cơm cháy rưới sốt, hỏi giá tiền và cách thưởng thức đúng vị.',
    '[{"id":"task-1","label":"Cho biết số người dùng bữa và nhờ tư vấn món đặc sản dê núi kèm cơm cháy phù hợp","labelEn":"State the number of diners and ask for mountain goat and crispy rice recommendations"},{"id":"task-2","label":"Chọn cỡ khẩu phần vừa đủ và yêu cầu cách chế biến hợp khẩu vị (chín kỹ, ít cay)","labelEn":"Select an appropriate portion size and request custom preparation (well-cooked, mild spice)"},{"id":"task-3","label":"Hỏi cách thưởng thức món dê với lá ăn kèm/tương gừng và cách ăn cơm cháy nước sốt","labelEn":"Ask how to eat the goat dish with herbs/ginger soy paste and how to pair crispy rice with gravy"},{"id":"task-4","label":"Hỏi giá các món hoặc tổng chi phí bữa ăn và gọi thêm đồ uống","labelEn":"Check dish prices or total meal cost and order drinks"}]',
    '[{"word":"dê núi Ninh Bình","meaning":"Ninh Binh karst mountain goat"},{"word":"cơm cháy nước sốt","meaning":"crispy scorched rice with savoury gravy"},{"word":"dê hấp gừng sả","meaning":"goat steamed with ginger and lemongrass"},{"word":"dê tái chanh","meaning":"lime-tossed steamed goat salad"},{"word":"khẩu phần cho hai người","meaning":"portion size suitable for two diners"},{"word":"đĩa cỡ nhỏ","meaning":"small-sized platter"},{"word":"làm chín kỹ và ít cay","meaning":"cook thoroughly and make it mildly spicy"},{"word":"chấm tương gừng","meaning":"dip in ginger fermented soybean paste"},{"word":"cuốn lá sung","meaning":"wrap with fresh fig leaves"},{"word":"rưới nước sốt nóng","meaning":"spoon hot gravy over the crispy rice"}]',
    'Các món đặc sản dê núi và cơm cháy ở Ninh Bình thường dọn theo đĩa dùng chung cả bàn; báo trước số người ăn giúp nhà hàng tư vấn đĩa nhỏ hoặc vừa hợp lý để bạn thử được cả hai món mà không bị thừa.',
    '["Chào anh Tuấn! Bàn em có hai người thì nên gọi món dê núi nào với cơm cháy cho vừa đủ ăn ạ?","Tụi em muốn ăn món chín kỹ và ít cay, anh cho một đĩa dê hấp gừng sả cỡ nhỏ và một phần cơm cháy sốt nhé.","Hai món này giá bao nhiêu tiền một đĩa vậy anh? Anh cho tụi em thêm hai ly nước chanh tươi nhé.","Món dê hấp này cuốn với lá sung và chấm tương gừng như thế nào cho đúng vị Ninh Bình hả anh?","Cơm cháy giòn quá, mình rưới trực tiếp nước sốt nóng lên miếng cơm hay chấm riêng thì ngon hơn ạ?","Bữa trưa vừa vặn và ngon lắm ạ, anh tính tiền bàn hai người giúp em nhé!"]',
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
-- Scenario : chon-mua-tho-cam-nguoi-mong-sa-pa (NEW)
-- Paired   : Culture article `nghe-det-nhuom-cham-nguoi-mong-sa-pa` [Destination: Sa Pa]
-- Level    : B1 | Topic: shopping | Difficulty: Trung bình | Duration: 10-15 phút
-- Image    : File:Phụ nữ H'Mông.jpg (CC BY-SA 3.0, Author: Thuydaonguyen)
--            Source: https://commons.wikimedia.org/wiki/File:Ph%E1%BB%A5_n%E1%BB%AF_H%27M%C3%B4ng.jpg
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
    'chon-mua-tho-cam-nguoi-mong-sa-pa',
    'Trò chuyện với nghệ nhân và chọn mua thổ cẩm người Mông tại Sa Pa',
    'Trò chuyện với nghệ nhân và chọn mua thổ cẩm người Mông tại Sa Pa',
    'Chatting with an Artisan and Choosing Black Hmong Textiles in Sa Pa',
    'B1',
    'shopping',
    'Sa Pa',
    'Trung bình',
    '10-15 phút',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/8/86/Ph%E1%BB%A5_n%E1%BB%AF_H%27M%C3%B4ng.jpg/1280px-Ph%E1%BB%A5_n%E1%BB%AF_H%27M%C3%B4ng.jpg',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/8/86/Ph%E1%BB%A5_n%E1%BB%AF_H%27M%C3%B4ng.jpg/1280px-Ph%E1%BB%A5_n%E1%BB%AF_H%27M%C3%B4ng.jpg',
    'Trong chuyến đi bộ qua bản Lao Chải bên thung lũng Mường Hoa (Sa Pa), bạn ghé hiên nhà gỗ của chị Má Thị Mỷ — nghệ nhân người Mông đen đang vẽ sáp ong và phơi những tấm vải nhuộm chàm tự nhiên. Bạn muốn mua một món quà thủ công thật sự do chính tay nghệ nhân làm thay vì hàng may công nghiệp. Hãy trò chuyện để tìm hiểu chất liệu, kỹ thuật nhuộm chàm và ý nghĩa hoa văn, thời gian hoàn thiện sản phẩm, hỏi giá tôn trọng công sức thủ công và cách giặt bảo quản.',
    'Trong chuyến đi bộ qua bản Lao Chải bên thung lũng Mường Hoa (Sa Pa), bạn ghé hiên nhà gỗ của chị Má Thị Mỷ — nghệ nhân người Mông đen đang vẽ sáp ong và phơi những tấm vải nhuộm chàm tự nhiên. Bạn muốn mua một món quà thủ công thật sự do chính tay nghệ nhân làm thay vì hàng may công nghiệp. Hãy trò chuyện để tìm hiểu chất liệu, kỹ thuật nhuộm chàm và ý nghĩa hoa văn, thời gian hoàn thiện sản phẩm, hỏi giá tôn trọng công sức thủ công và cách giặt bảo quản.',
    'While walking through Lao Chai Village in Sa Pa’s Muong Hoa Valley, you visit the wooden porch studio of Ma Thi My, a Black Hmong textile artisan drawing beeswax motifs and airing indigo-dyed fabric. Seeking an authentic handmade piece rather than factory souvenirs, you will practice B1 Vietnamese by asking about natural materials and indigo dyeing, motif meanings, crafting duration, fair pricing, and washing care.',
    'Chị Má Thị Mỷ (Nghệ nhân dệt nhuộm người Mông đen)',
    'Nghệ nhân vẽ sáp ong và thêu thổ cẩm tại bản Lao Chải, Sa Pa',
    '🧵',
    'Hiền hậu, mộc mạc, tự hào về đôi tay nhuộm chàm truyền thống của phụ nữ Mông đen Sa Pa; xưng "mình" hoặc "chị" – gọi "bạn" hoặc "em", giải thích chân thực sự khác biệt giữa vải làm tay và hàng in máy.',
    'Chào bạn! Đi bộ qua bản Lao Chải sáng nay trời mát đẹp quá nhỉ. Mời bạn ghé hiên nhà mình nghỉ chân uống chén nước ấm và xem mẻ vải chàm mình vừa vẽ sáp ong xong nhé!',
    'Du khách tìm hiểu văn hóa bản địa và mua đồ thủ công có trách nhiệm',
    'Bạn muốn chọn mua một chiếc khăn choàng hoặc túi đeo nhuộm chàm tự nhiên, tìm hiểu kỹ thuật vẽ sáp ong, thời gian làm, mức giá hợp lý và cách giặt giữ màu.',
    '[{"id":"task-1","label":"Hỏi về chất liệu vải và quy trình nhuộm chàm tự nhiên hoặc vẽ sáp ong của người Mông đen tại Sa Pa","labelEn":"Ask about the fabric material and natural indigo dyeing or beeswax batik techniques of the Black Hmong in Sa Pa"},{"id":"task-2","label":"Tìm hiểu ý nghĩa của các hoa văn truyền thống và thời gian hoàn thiện một sản phẩm thủ công","labelEn":"Inquire about the meaning of traditional motifs and how long it takes to craft one piece by hand"},{"id":"task-3","label":"Chọn mua một sản phẩm cụ thể, hỏi giá lịch sự và thể hiện sự trân trọng công sức làm tay","labelEn":"Select an item to purchase, ask the price politely, and express appreciation for handmade labor"},{"id":"task-4","label":"Hỏi cách sử dụng, giặt và bảo quản để vải nhuộm chàm bền màu khi mang về nhà","labelEn":"Ask how to wash and care for natural indigo fabric so the color lasts well at home"}]',
    '[{"word":"nhuộm chàm tự nhiên","meaning":"natural indigo dyeing"},{"word":"vẽ sáp ong","meaning":"beeswax batik resist drawing"},{"word":"thêu chữ thập thủ công","meaning":"hand-stitched cross-stitch embroidery"},{"word":"hoa văn xoắn ốc / hoa bí","meaning":"spiral / pumpkin-blossom geometric motifs"},{"word":"làm bằng tay hoàn toàn","meaning":"100% handcrafted"},{"word":"mất bao lâu để hoàn thành?","meaning":"how long does it take to finish?"},{"word":"khăn choàng / túi thổ cẩm","meaning":"indigo scarf / handmade brocade bag"},{"word":"phai màu chàm dư","meaning":"bleeding excess natural indigo in early washes"},{"word":"giặt riêng bằng nước lạnh","meaning":"wash separately in cold water"},{"word":"ủng hộ nghệ nhân bản địa","meaning":"supporting local village artisans"}]',
    'Vải nhuộm lá chàm tự nhiên của người Mông đen tại Sa Pa thường tiết ra một chút màu chàm dư trong 2–3 lần giặt đầu tiên; giặt tay nhẹ bằng nước mát, không dùng chất tẩy mạnh và phơi nơi râm thoáng gió là bí quyết giữ vải bền đẹp nhiều năm.',
    '["Chào chị Mỷ! Đôi tay chị vẽ sáp ong khéo quá, tấm vải xanh thẫm này được nhuộm chàm tự nhiên như thế nào vậy chị?","Những hoa văn hình xoắn ốc và đường răng cưa trên chiếc túi thổ cẩm này có ý nghĩa gì trong đời sống bản mình ạ?","Để hoàn thiện một chiếc khăn vẽ sáp ong và thêu tay tỉ mỉ thế này thì chị làm mất khoảng bao nhiêu ngày ạ?","Chiếc khăn choàng màu chàm này giá bao nhiêu tiền vậy chị? Sản phẩm làm thủ công đẹp lắm nên em muốn mua ủng hộ chị ạ.","Khi mang về giặt lần đầu ở nhà, em cần giặt và phơi thế nào để vải chàm giữ được màu đẹp hả chị?","Em xin phép chụp một bức ảnh kỷ niệm tấm vải trên hiên nhà mình được không chị?"]',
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
-- Scenario : dang-ky-tam-la-thuoc-dao-do-sa-pa (NEW)
-- Paired   : Culture article `phong-tuc-tam-la-thuoc-dao-do-sa-pa` [Destination: Sa Pa]
-- Level    : A2 | Topic: hospitality | Difficulty: Dễ | Duration: 8-12 phút
-- Image    : File:Red Dao seamstress, Vietnam.jpg (CC BY-SA 4.0, Author: Peter Olshevsky)
--            Source: https://commons.wikimedia.org/wiki/File:Red_Dao_seamstress,_Vietnam.jpg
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
    'dang-ky-tam-la-thuoc-dao-do-sa-pa',
    'Đăng ký trải nghiệm tắm lá thuốc người Dao đỏ tại Sa Pa',
    'Đăng ký trải nghiệm tắm lá thuốc người Dao đỏ tại Sa Pa',
    'Booking a Red Dao Traditional Herbal Bath Experience in Sa Pa',
    'A2',
    'hospitality',
    'Sa Pa',
    'Dễ',
    '8-12 phút',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/c/cf/Red_Dao_seamstress%2C_Vietnam.jpg/1280px-Red_Dao_seamstress%2C_Vietnam.jpg',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/c/cf/Red_Dao_seamstress%2C_Vietnam.jpg/1280px-Red_Dao_seamstress%2C_Vietnam.jpg',
    'Sau một buổi sáng đi bộ đường dài giữa tiết trời sương lạnh ở Sa Pa, bạn ghé cơ sở tắm lá thuốc gia đình của cộng đồng người Dao đỏ tại bản Tả Phìn và gặp chị Tẩn Mẩy. Bạn muốn đặt phòng tắm thùng gỗ pơ mu vào chiều nay để thư giãn cơ thể. Hãy hỏi về nguyên liệu lá thảo mộc và thời gian chuẩn bị nước ấm, hỏi chi phí và dịch vụ đi kèm, đặc biệt hỏi kỹ thời gian ngâm và những lưu ý an toàn để tránh bị chóng mặt ("say thuốc").',
    'Sau một buổi sáng đi bộ đường dài giữa tiết trời sương lạnh ở Sa Pa, bạn ghé cơ sở tắm lá thuốc gia đình của cộng đồng người Dao đỏ tại bản Tả Phìn và gặp chị Tẩn Mẩy. Bạn muốn đặt phòng tắm thùng gỗ pơ mu vào chiều nay để thư giãn cơ thể. Hãy hỏi về nguyên liệu lá thảo mộc và thời gian chuẩn bị nước ấm, hỏi chi phí và dịch vụ đi kèm, đặc biệt hỏi kỹ thời gian ngâm và những lưu ý an toàn để tránh bị chóng mặt ("say thuốc").',
    'After a cool morning trek around Sa Pa, you stop by a family-run Red Dao herbal bathhouse in Ta Phin Village and meet Ms. Tan May. Hoping to book an aromatic cypress-tub soak this afternoon to relax tired muscles, you will practice A2 Vietnamese by asking about forest herb ingredients, water preparation time, session pricing, and important safety precautions such as maximum soaking duration.',
    'Chị Tẩn Mẩy (Chủ cơ sở tắm lá thuốc bản Tả Phìn)',
    'Người phụ nữ Dao đỏ giữ nghề đun nước lá tắm truyền thống tại Tả Phìn, Sa Pa',
    '🌿',
    'Chu đáo, ân cần, coi trọng sự an toàn và thoải mái của khách; xưng "chị" – gọi "em" hoặc "bạn", giải thích rõ đây là trải nghiệm thư giãn truyền thống và dặn kỹ thời gian ngâm hợp lý.',
    'Chào em! Hôm nay trên Tả Phìn sương xuống lành lạnh, đi bộ cả buổi chắc mỏi chân lắm rồi phải không? Nồi lá thảo mộc trên bếp nhà chị đang sôi thơm lừng đây, em muốn hỏi đặt phòng tắm thùng gỗ chiều nay à?',
    'Du khách muốn thư giãn sau chuyến đi bộ khám phá bản làng Sa Pa',
    'Bạn muốn đặt 1 phòng tắm lá thuốc riêng vào buổi chiều, hỏi nguyên liệu lá rừng, thời gian chờ chuẩn bị thùng gỗ, giá tiền và các lưu ý an toàn khi ngâm mình.',
    '[{"id":"task-1","label":"Chào hỏi và hỏi thông tin nguyên liệu lá thảo mộc cùng thùng gỗ tắm truyền thống của người Dao đỏ","labelEn":"Greet the host and ask about the traditional Red Dao forest herbs and wooden bath tub"},{"id":"task-2","label":"Hỏi thời gian chuẩn bị nước tắm và đặt khung giờ trải nghiệm cụ thể","labelEn":"Ask how long water preparation takes and book a specific time slot"},{"id":"task-3","label":"Hỏi chi phí một suất tắm và những vật dụng đã bao gồm (khăn tắm, trà ấm)","labelEn":"Ask the price per session and what amenities are included (towels, warm tea)"},{"id":"task-4","label":"Hỏi kỹ thời gian ngâm tối đa và các lưu ý an toàn để không bị chóng mặt (\\"say thuốc\\")","labelEn":"Ask carefully about maximum soaking time and safety precautions to avoid lightheadedness"}]',
    '[{"word":"tắm lá thuốc người Dao đỏ","meaning":"Red Dao traditional herbal bath"},{"word":"lá thảo mộc rừng","meaning":"natural mountain forest herbs"},{"word":"thùng gỗ pơ mu","meaning":"aromatic highland cypress wooden tub"},{"word":"chuẩn bị nước ấm","meaning":"prepare warm herbal bath water"},{"word":"một suất tắm riêng","meaning":"one private bath session"},{"word":"đã bao gồm khăn tắm sạch","meaning":"clean bath towels included"},{"word":"ngâm khoảng 15 đến 20 phút","meaning":"soak for about 15 to 20 minutes"},{"word":"bị say thuốc / chóng mặt","meaning":"feeling dizzy from soaking too long"},{"word":"không tắm khi đói hoặc uống rượu bia","meaning":"do not bathe on an empty stomach or after alcohol"},{"word":"thư giãn cơ thể","meaning":"to warm and relax the body"}]',
    'Nước lá tắm truyền thống của người Dao đỏ có độ ấm sâu và mùi tinh dầu đậm; bạn nên ăn nhẹ trước đó khoảng 1 giờ, không uống rượu bia trước khi tắm và chỉ ngâm 15–20 phút để cơ thể thư giãn dễ chịu nhất.',
    '["Chào chị Mẩy! Chị cho em hỏi nước tắm lá thuốc nhà mình được đun từ những nguyên liệu gì vậy ạ?","Nếu chiều nay khoảng ba giờ em muốn tắm một phòng thùng gỗ riêng thì cần báo trước bao lâu để chuẩn bị nước ạ?","Giá một suất tắm lá thuốc là bao nhiêu tiền và bên mình có chuẩn bị sẵn khăn tắm chưa hả chị?","Lần đầu em tắm lá thuốc người Dao đỏ thì nên ngâm trong thùng bao nhiêu phút là vừa ạ?","Trước và trong khi ngâm nước lá nóng, em cần lưu ý gì để không bị chóng mặt say thuốc vậy chị?","Dạ vậy chị giữ cho em một phòng lúc ba giờ chiều nhé, cảm ơn chị đã dặn rất kỹ ạ!"]',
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
-- Scenario : mua-san-vat-cho-phien-ha-giang (NEW)
-- Paired   : Culture article `cho-phien-vung-cao-ha-giang` [Destination: Hà Giang]
-- Level    : A2 | Topic: shopping | Difficulty: Dễ | Duration: 8-12 phút
-- Image    : File:Ha Giang market- Dong Van market.jpg (CC BY-SA 4.0, Author: Nghia Bui- Zonitrip)
--            Source: https://commons.wikimedia.org/wiki/File:Ha_Giang_market-_Dong_Van_market.jpg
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
    'mua-san-vat-cho-phien-ha-giang',
    'Mua sản vật và trò chuyện tại chợ phiên vùng cao Hà Giang',
    'Mua sản vật và trò chuyện tại chợ phiên vùng cao Hà Giang',
    'Buying Local Produce and Chatting at a Ha Giang Highland Market',
    'A2',
    'shopping',
    'Hà Giang',
    'Dễ',
    '8-12 phút',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/e/e5/Ha_Giang_market-_Dong_Van_market.jpg/1280px-Ha_Giang_market-_Dong_Van_market.jpg',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/e/e5/Ha_Giang_market-_Dong_Van_market.jpg/1280px-Ha_Giang_market-_Dong_Van_market.jpg',
    'Sáng Chủ nhật se lạnh trên Cao nguyên đá Đồng Văn (Hà Giang), bạn ghé vào phiên chợ tuần nhộn nhịp ngay cạnh phố cổ đá. Cô Vàng Thị Hoa đang bày trên tấm bạt nhỏ những chai mật ong hoa bạc hà vàng ánh xanh, bánh tam giác mạch nướng ấm và túi thảo quả khô. Bạn hãy chào hỏi thân thiện, hỏi tên và nguồn gốc các sản vật vùng cao, hỏi cách sử dụng và giá bán, chốt mua ủng hộ người dân và xin phép lịch sự trước khi chụp ảnh kỷ niệm.',
    'Sáng Chủ nhật se lạnh trên Cao nguyên đá Đồng Văn (Hà Giang), bạn ghé vào phiên chợ tuần nhộn nhịp ngay cạnh phố cổ đá. Cô Vàng Thị Hoa đang bày trên tấm bạt nhỏ những chai mật ong hoa bạc hà vàng ánh xanh, bánh tam giác mạch nướng ấm và túi thảo quả khô. Bạn hãy chào hỏi thân thiện, hỏi tên và nguồn gốc các sản vật vùng cao, hỏi cách sử dụng và giá bán, chốt mua ủng hộ người dân và xin phép lịch sự trước khi chụp ảnh kỷ niệm.',
    'On a brisk Sunday morning on Ha Giang’s Dong Van Karst Plateau, you explore the lively weekly highland market beside the stone Old Quarter. Stopping at Mrs. Vang Thi Hoa’s modest produce display of greenish-gold wild mint honey, warm grilled buckwheat cakes, and dried black cardamom, you will greet her warmly, ask about the local products, origins, uses, and prices, make a purchase, and politely ask permission before taking a photograph.',
    'Cô Vàng Thị Hoa (Người bán nông sản chợ phiên Đồng Văn)',
    'Người dân địa phương mang nông sản nhà làm xuống chợ phiên Chủ nhật',
    '🍯',
    'Chân chất, hiền lành, nói câu tiếng Việt giản dị, ấm áp; xưng "cô" – gọi "cháu", rất vui khi khách phương xa hỏi thăm nông sản quê mình và tôn trọng khi khách xin phép trước khi chụp ảnh.',
    'Chào cháu! Sáng nay trên Đồng Văn sương lạnh lắm, cháu ghé xem hàng nông sản nhà cô mang từ trên bản xuống đi. Có bánh tam giác mạch mới nướng còn ấm tay với mật ong hoa bạc hà đấy cháu!',
    'Du khách khám phá văn hóa chợ phiên Chủ nhật tại Đồng Văn, Hà Giang',
    'Bạn muốn hỏi thăm nguồn gốc mật ong bạc hà và bánh tam giác mạch, hỏi cách dùng/bảo quản và giá tiền, mua sản vật ủng hộ cô Hoa rồi xin phép chụp một tấm ảnh lịch sự.',
    '[{"id":"task-1","label":"Chào hỏi thân thiện và hỏi tên, nguồn gốc các sản vật địa phương trên quầy hàng (mật ong bạc hà, bánh tam giác mạch...)","labelEn":"Greet warmly and ask the names and origins of local highland products on the stall"},{"id":"task-2","label":"Hỏi cách sử dụng hoặc hương vị đặc trưng của sản vật vùng cao Hà Giang","labelEn":"Ask about the distinctive flavor or how to use the Ha Giang highland specialty"},{"id":"task-3","label":"Hỏi giá bán rõ ràng và xác nhận số lượng muốn mua với thái độ vui vẻ, không ép giá","labelEn":"Ask the price clearly and confirm the quantity you want to buy cheerfully without harsh haggling"},{"id":"task-4","label":"Xin phép lịch sự trước khi chụp ảnh quầy nông sản hoặc chụp ảnh kỷ niệm cùng người bán","labelEn":"Politely ask permission before taking a photo of the produce stall or with the vendor"}]',
    '[{"word":"chợ phiên Chủ nhật Đồng Văn","meaning":"Dong Van Sunday highland market"},{"word":"mật ong hoa bạc hà","meaning":"wild mint blossom honey"},{"word":"bánh tam giác mạch nướng","meaning":"grilled buckwheat seed cake"},{"word":"thảo quả khô","meaning":"dried black cardamom pods"},{"word":"nông sản trên bản","meaning":"homegrown produce from the mountain village"},{"word":"pha nước ấm buổi sáng","meaning":"mix with warm water in the morning"},{"word":"bao nhiêu tiền một chai?","meaning":"how much for one bottle?"},{"word":"cháu mua ủng hộ cô","meaning":"I would love to buy from you"},{"word":"xin phép chụp một bức ảnh","meaning":"ask permission to take a photo"},{"word":"chúc cô bán đắt hàng","meaning":"wishing you great sales today"}]',
    'Tại các chợ phiên vùng cao Hà Giang, bà con thường đi bộ gùi hàng từ sáng sớm để vừa bán nông sản nhà làm vừa gặp gỡ bạn bè; hãy mua bán nhẹ nhàng, tránh mặc cả gay gắt và luôn hỏi xin phép trước khi chụp ảnh cận mặt người dân.',
    '["Chào cô Hoa ạ! Chai mật ong có màu vàng ánh xanh đẹp quá, đây là mật ong hoa bạc hà thu hoạch ở vùng núi đá mình phải không cô?","Mật ong bạc hà có vị khác mật ong thường như thế nào và mình pha uống ra sao cho ngon nhất hả cô?","Một chai mật ong này với hai chiếc bánh tam giác mạch nướng nóng giá bao nhiêu tiền vậy cô?","Giá hợp lý quá, cô gói giúp cháu một chai mật ong bạc hà và hai chiếc bánh tam giác mạch ăn sáng nhé ạ!","Cô ơi, quầy hàng của cô đẹp quá, cháu xin phép chụp quầy nông sản với cô một tấm ảnh kỷ niệm được không ạ?","Cháu gửi tiền và cảm ơn cô nhiều ạ, chúc cô phiên chợ hôm nay bán thật nhanh hết hàng nhé!"]',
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
-- Scenario : tim-hieu-det-lanh-lung-tam-ha-giang (NEW)
-- Paired   : Culture article `nghe-det-lanh-lung-tam-ha-giang` [Destination: Hà Giang]
-- Level    : B2 | Topic: travel | Difficulty: Nâng cao | Duration: 12-18 phút
-- Image    : File:Skirt, Hmong - Vietnam Museum of Ethnology - Hanoi, Vietnam - DSC03034.JPG (CC0, Author: Daderot)
--            Source: https://commons.wikimedia.org/wiki/File:Skirt,_Hmong_-_Vietnam_Museum_of_Ethnology_-_Hanoi,_Vietnam_-_DSC03034.JPG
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
    'tim-hieu-det-lanh-lung-tam-ha-giang',
    'Tìm hiểu nghề dệt lanh truyền thống cùng nghệ nhân Lùng Tám',
    'Tìm hiểu nghề dệt lanh truyền thống cùng nghệ nhân Lùng Tám',
    'Exploring Traditional Flax-Linen Weaving with a Lung Tam Master Artisan',
    'B2',
    'travel',
    'Hà Giang',
    'Nâng cao',
    '12-18 phút',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/3/37/Skirt%2C_Hmong_-_Vietnam_Museum_of_Ethnology_-_Hanoi%2C_Vietnam_-_DSC03034.JPG/1280px-Skirt%2C_Hmong_-_Vietnam_Museum_of_Ethnology_-_Hanoi%2C_Vietnam_-_DSC03034.JPG',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/3/37/Skirt%2C_Hmong_-_Vietnam_Museum_of_Ethnology_-_Hanoi%2C_Vietnam_-_DSC03034.JPG/1280px-Skirt%2C_Hmong_-_Vietnam_Museum_of_Ethnology_-_Hanoi%2C_Vietnam_-_DSC03034.JPG',
    'Bạn đến thăm xưởng thủ công của Hợp tác xã dệt lanh Lùng Tám bên dòng sông Miện (huyện Quản Bạ, Hà Giang) và gặp cô Sùng Thị Mai — nghệ nhân gắn bó hơn bốn mươi năm với cây lanh vùng núi đá. Ở trình độ B2, bạn hãy trao đổi chuyên sâu về chuỗi hơn 40 công đoạn từ tách vỏ lanh, nối sợi, luộc tro bếp đến kỹ thuật lăn đá làm bóng mặt vải, tìm hiểu ý nghĩa văn hóa sâu sắc của vải lanh trong đời sống người Mông và thảo luận cách hợp tác xã bảo tồn nghề truyền thống cho thế hệ trẻ.',
    'Bạn đến thăm xưởng thủ công của Hợp tác xã dệt lanh Lùng Tám bên dòng sông Miện (huyện Quản Bạ, Hà Giang) và gặp cô Sùng Thị Mai — nghệ nhân gắn bó hơn bốn mươi năm với cây lanh vùng núi đá. Ở trình độ B2, bạn hãy trao đổi chuyên sâu về chuỗi hơn 40 công đoạn từ tách vỏ lanh, nối sợi, luộc tro bếp đến kỹ thuật lăn đá làm bóng mặt vải, tìm hiểu ý nghĩa văn hóa sâu sắc của vải lanh trong đời sống người Mông và thảo luận cách hợp tác xã bảo tồn nghề truyền thống cho thế hệ trẻ.',
    'Visiting the timber workshop of Lung Tam Linen Cooperative beside the Mien River in Quan Ba District (Ha Giang), you meet Mrs. Sung Thi Mai, a master weaver who has worked with highland flax for over four decades. At upper-intermediate B2 level, discuss the forty-plus manual stages from stripping flax bark, splicing yarn, and boiling in wood ash to stone-burnishing cloth, explore the spiritual and cultural role of linen in Hmong life, and examine how the cooperative sustains this heritage among young women.',
    'Cô Sùng Thị Mai (Nghệ nhân Hợp tác xã dệt lanh Lùng Tám)',
    'Nghệ nhân cao niên giữ nghề và truyền dạy dệt lanh tại xã Lùng Tám, Quản Bạ',
    '🧶',
    'Sâu sắc, điềm tĩnh, giàu tâm huyết với nghề thủ công truyền thống; xưng "cô" – gọi "cháu" hoặc "bạn", giải thích cặn kẽ từng kỹ thuật đặc thù của vải lanh Lùng Tám và giá trị cộng đồng của hợp tác xã.',
    'Chào cháu đến thăm Hợp tác xã dệt lanh Lùng Tám của chúng cô! Cháu nhìn cuộn sợi mảnh trên tay cô đây — nó được tước hoàn toàn từ vỏ cây lanh trồng trên nương đá Quản Bạ đấy. Cháu muốn tìm hiểu từ khâu xử lý sợi lanh hay kỹ thuật lăn đá làm mịn vải trước nào?',
    'Người học tiếng Việt trình độ nâng cao nghiên cứu nghề thủ công bản địa',
    'Bạn muốn trao đổi nhiều lượt có chiều sâu về quy trình kỹ thuật làm vải lanh, ý nghĩa văn hóa – tinh thần của tấm vải lanh đối với cộng đồng người Mông ở Quản Bạ và giải pháp bảo tồn nghề bền vững.',
    '[{"id":"task-1","label":"Trao đổi chi tiết về quy trình chế biến sợi lanh (tước vỏ, nối sợi, luộc tro bếp) và kỹ thuật lăn đá đặc trưng tại Lùng Tám","labelEn":"Discuss in detail the flax fiber preparation stages (stripping, splicing, wood-ash boiling) and Lung Tam’s stone-rolling technique"},{"id":"task-2","label":"Đặt câu hỏi tìm hiểu giá trị văn hóa, tâm linh của tấm vải lanh và ý nghĩa các hoa văn truyền thống","labelEn":"Ask about the cultural and lifecycle significance of linen cloth and traditional geometric motifs"},{"id":"task-3","label":"Thảo luận về vai trò của Hợp tác xã Lùng Tám trong việc tạo sinh kế bền vững cho phụ nữ địa phương","labelEn":"Discuss the role of Lung Tam Cooperative in creating sustainable livelihoods for local women"},{"id":"task-4","label":"Chia sẻ góc nhìn về thách thức cạnh tranh với vải công nghiệp và việc truyền nghề cho thế hệ trẻ","labelEn":"Exchange perspectives on competing with industrial textiles and passing the craft to younger generations"}]',
    '[{"word":"cây lanh và sợi lanh thủ công","meaning":"flax plant and hand-spliced linen fiber"},{"word":"tước vỏ và nối sợi không nút thắt","meaning":"stripping bark and splicing seamless yarn"},{"word":"luộc sợi với tro củi bếp và sáp ong","meaning":"boiling yarn with wood ash and beeswax"},{"word":"kỹ thuật lăn đá trên trục gỗ","meaning":"stone-rolling burnishing technique over a wooden log"},{"word":"màu nhuộm thảo mộc tự nhiên","meaning":"natural botanical and indigo dyes"},{"word":"gắn bó suốt vòng đời con người","meaning":"accompanying a person throughout the human lifecycle"},{"word":"Hợp tác xã dệt lanh Lùng Tám","meaning":"Lung Tam Linen Weaving Cooperative"},{"word":"sinh kế bền vững tại quê hương","meaning":"sustainable livelihood right in the home village"},{"word":"cạnh tranh với hàng dệt công nghiệp","meaning":"competing against mass-produced industrial cloth"},{"word":"truyền nghề cho thế hệ kế cận","meaning":"passing down craftsmanship to the next generation"}]',
    'Khi tham quan xưởng Hợp tác xã dệt lanh Lùng Tám, du khách không nên tự ý bước lên phiến đá lăn vải (nặng hàng chục kilôgam) nếu chưa có nghệ nhân đỡ và hướng dẫn giữ thăng bằng để đảm bảo an toàn.',
    '["Chào cô Mai ạ! Cháu rất ấn tượng khi nghe nói phải qua hơn bốn mươi công đoạn mới làm xong tấm vải lanh; khâu luộc tro bếp và lăn đá có tác dụng gì vậy cô?","Làm thế nào các nghệ nhân có thể nối từng sợi vỏ lanh ngắn thành cuộn chỉ dài mà mặt vải dệt ra vẫn phẳng mịn không hề gợn nút thắt ạ?","Trong đời sống tinh thần của cộng đồng người Mông ở Quản Bạ, vì sao tấm vải lanh tự dệt lại có vị trí thiêng liêng đến vậy ạ?","Từ khi thành lập Hợp tác xã Lùng Tám, đời sống và thu nhập của chị em phụ nữ trong xã đã thay đổi như thế nào hả cô?","Theo cô, đâu là khó khăn lớn nhất khi vừa giữ nguyên kỹ thuật thủ công truyền thống vừa thuyết phục các bạn trẻ trong bản theo nghề?","Cháu tin rằng khi du khách hiểu rõ công sức đằng sau từng mét vải lanh Lùng Tám, mọi người sẽ càng trân trọng giá trị thật của nghề thủ công."]',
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
