-- ============================================================================
-- Migration : V74__upsert_regional_ai_roleplay_scenarios_south.sql
-- Version   : V74
-- Purpose   : UPSERT complete, culturally grounded bilingual AI Roleplay
--             scenarios for SOUTHERN VIETNAM (SOUTH) (8 scenarios).
-- Scope     : Destinations: thanh-pho-ho-chi-minh (Thành phố Hồ Chí Minh), can-tho (Cần Thơ), phu-quoc (Phú Quốc), con-dao (Côn Đảo).
-- Reused IDs: tra-gia-cho-ben-thanh.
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
-- Scenario : chuc-tet-gia-dinh-sai-gon (NEW)
-- Paired   : Culture article `tet-truyen-thong-sai-gon` [Destination: TP. Hồ Chí Minh]
-- Level    : A2 | Topic: social | Difficulty: Dễ | Duration: 8-12 phút
-- Image    : File:2017-02-06, HCM, Nguyuen Hue Street, Tet I.jpg (CC BY-SA 4.0, Author: Riadchikova)
--            Source: https://commons.wikimedia.org/wiki/File:2017-02-06,_HCM,_Nguyuen_Hue_Street,_Tet_I.jpg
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
    'chuc-tet-gia-dinh-sai-gon',
    'Đến nhà người bạn ở Sài Gòn chúc Tết',
    'Đến nhà người bạn ở Sài Gòn chúc Tết',
    'Visiting a Friend’s Family in Saigon for Tet Greetings',
    'A2',
    'social',
    'TP. Hồ Chí Minh',
    'Dễ',
    '8-12 phút',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/e/e3/2017-02-06%2C_HCM%2C_Nguyuen_Hue_Street%2C_Tet_I.jpg/1280px-2017-02-06%2C_HCM%2C_Nguyuen_Hue_Street%2C_Tet_I.jpg',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/e/e3/2017-02-06%2C_HCM%2C_Nguyuen_Hue_Street%2C_Tet_I.jpg/1280px-2017-02-06%2C_HCM%2C_Nguyuen_Hue_Street%2C_Tet_I.jpg',
    'Sáng mùng Hai Tết nắng ấm tại Thành phố Hồ Chí Minh, bạn được Minh — một người bạn thân người Việt — mời ghé nhà chúc Tết gia đình. Vừa bước qua cổng sân có chậu bông mai vàng nở rực rỡ, bạn gặp dì Năm là mẹ của Minh đang bày bánh tét và nồi thịt kho hột vịt thơm phức. Bạn hãy chào hỏi lễ phép bằng cách xưng hô "dì – con", gửi lời chúc Tết và trao món quà đầu xuân, hỏi về ý nghĩa các món Tết Nam Bộ (bánh tét, thịt kho hột vịt, canh khổ qua) và đáp lại lời mời ở lại dùng bữa thật tự nhiên.',
    'Sáng mùng Hai Tết nắng ấm tại Thành phố Hồ Chí Minh, bạn được Minh — một người bạn thân người Việt — mời ghé nhà chúc Tết gia đình. Vừa bước qua cổng sân có chậu bông mai vàng nở rực rỡ, bạn gặp dì Năm là mẹ của Minh đang bày bánh tét và nồi thịt kho hột vịt thơm phức. Bạn hãy chào hỏi lễ phép bằng cách xưng hô "dì – con", gửi lời chúc Tết và trao món quà đầu xuân, hỏi về ý nghĩa các món Tết Nam Bộ (bánh tét, thịt kho hột vịt, canh khổ qua) và đáp lại lời mời ở lại dùng bữa thật tự nhiên.',
    'On a sunny morning on the second day of Lunar New Year in Ho Chi Minh City, your close friend Minh invites you home to exchange Tet greetings with family. Stepping past a blooming yellow apricot blossom tree in the courtyard, you are welcomed by Auntie Nam ("Di Nam"), Minh’s mother, who is slicing cylindrical banh tet beside coconut-braised pork and duck eggs. Practice A2 Vietnamese using "di – con", offering Tet wishes and a small gift, asking about Southern holiday dishes, and responding warmly to an invitation to stay for lunch.',
    'Dì Năm (Mẹ của người bạn ở Sài Gòn)',
    'Chủ nhà hiếu khách, ấm áp đón bạn của con đến chơi Tết tại TP. Hồ Chí Minh',
    '🌼',
    'Nồng hậu, xởi lởi, thương khách như con cháu trong nhà; luôn xưng "dì" – gọi người học là "con", dùng từ ngữ Nam Bộ tự nhiên vừa phải ("bông mai", "vô nhà", "khoanh bánh tét", "thịt kho hột vịt", "nghen").',
    'Chào con! Vô nhà chơi đi con, Minh mới nhắc con hoài từ sáng tới giờ đó! Bữa nay mùng Hai Tết dì có cắt bánh tét với nấu nồi thịt kho hột vịt, canh khổ qua nóng hổi, lát nữa con ở lại ăn cơm Tết với gia đình dì nghen!',
    'Người bạn nước ngoài đến thăm và chúc Tết gia đình bạn tại Sài Gòn',
    'Bạn mang theo một hộp trà/giỏ trái cây nhỏ biếu dì Năm, chúc Tết đầu năm, hỏi thăm về chậu bông mai vàng cùng các món bánh tét, thịt kho hột vịt, canh khổ qua và nhận lời mời dùng bữa.',
    '[{"id":"task-1","label":"Chào hỏi lễ phép bằng cách xưng hô \\"dì – con\\" và gửi lời chúc Tết sức khỏe, may mắn đến dì Năm cùng gia đình","labelEn":"Greet politely using \\"di – con\\" and offer New Year health and good-fortune wishes to Auntie Nam and her family"},{"id":"task-2","label":"Trao món quà nhỏ đầu xuân và khen chậu bông mai vàng ngày Tết của gia đình","labelEn":"Present a small New Year gift and compliment the family’s blooming yellow apricot blossom tree"},{"id":"task-3","label":"Hỏi về các món ăn Tết truyền thống Nam Bộ trên bàn (bánh tét, thịt kho hột vịt, canh khổ qua)","labelEn":"Ask about the traditional Southern Tet dishes on the table (banh tet, braised pork with eggs, stuffed bitter melon soup)"},{"id":"task-4","label":"Cảm ơn khi nhận phong bao lì xì lấy may (hoặc bánh mứt) và vui vẻ đáp lại lời mời ở lại dùng bữa cơm Tết","labelEn":"Thank Auntie Nam warmly for a lucky li xi envelope (or Tet treats) and accept her invitation to stay for the meal"}]',
    '[{"word":"bông mai vàng","meaning":"yellow apricot blossom (Southern Tet emblem)"},{"word":"bánh tét và khoanh bánh","meaning":"cylindrical sticky rice cake and a round slice"},{"word":"thịt kho hột vịt nước dừa","meaning":"pork belly braised with duck eggs in coconut water"},{"word":"canh khổ qua nhồi thịt","meaning":"pork-stuffed bitter melon soup (\\"hardship passes\\")"},{"word":"củ kiệu chua ngọt","meaning":"sweet-sour pickled scallions"},{"word":"lì xì lấy hên đầu năm","meaning":"red lucky envelope for New Year good fortune"},{"word":"chúc Tết / vạn sự như ý","meaning":"pay a Tet visit / may all wishes come true"},{"word":"biếu dì chút quà đầu xuân","meaning":"offer Auntie a small New Year gift"},{"word":"vô nhà chơi / ở lại ăn cơm nghen","meaning":"come on inside / stay for a meal (Southern)"},{"word":"nhận bằng hai tay","meaning":"receive respectfully with both hands"}]',
    'Khi đến chúc Tết gia đình ở TP. Hồ Chí Minh và miền Nam, xưng "con" với cô, chú, dì lớn tuổi tạo cảm giác rất thân thương; nếu được gia chủ mời ở lại ăn khoanh bánh tét, chén thịt kho nước dừa, vui vẻ nhận lời là cách hòa nhập ấm áp nhất.',
    '["Dạ con chào dì Năm! Đầu năm mới con chúc dì và gia đình thật nhiều sức khỏe, bình an và vạn sự như ý ạ!","Con có mang hộp trà sen nhỏ biếu dì uống ngày xuân ạ. Chậu bông mai vàng trước sân nhà mình nở rực rỡ quá dì ơi!","Dì Năm ơi, món bánh tét với nồi thịt kho hột vịt và canh khổ qua trong mâm cơm Tết Sài Gòn có ý nghĩa gì vậy dì?","Dạ con cảm ơn dì lì xì lấy hên đầu năm cho con, con xin nhận bằng hai tay và chúc dì năm mới luôn vui khỏe ạ!","Bánh tét dì cắt từng khoanh tròn nhìn hấp dẫn quá, ăn kèm với củ kiệu chua ngọt hả dì?","Dạ dì mời nhiệt tình quá nên con xin phép ở lại dùng bữa cơm Tết cùng gia đình mình cho vui nghen dì!"]',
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
-- Scenario : tra-gia-cho-ben-thanh (REUSED SEED ID - UPDATE)
-- Paired   : Culture article `van-hoa-mua-ban-cho-ben-thanh` [Destination: TP. Hồ Chí Minh]
-- Level    : A2 | Topic: shopping | Difficulty: Trung bình | Duration: 8-12 phút
-- Image    : File:Ben Thanh, Ciudad Ho Chi Minh, Vietnam, 2013-08-14, DD 01.JPG (CC BY-SA 3.0, Author: Diego Delso)
--            Source: https://commons.wikimedia.org/wiki/File:Ben_Thanh,_Ciudad_Ho_Chi_Minh,_Vietnam,_2013-08-14,_DD_01.JPG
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
    'tra-gia-cho-ben-thanh',
    'Trả giá quà lưu niệm tại Chợ Bến Thành',
    'Trả giá quà lưu niệm tại Chợ Bến Thành',
    'Bargaining for Souvenirs at Ben Thanh Market',
    'A2',
    'shopping',
    'TP. Hồ Chí Minh',
    'Trung bình',
    '8-12 phút',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/f/f5/Ben_Thanh%2C_Ciudad_Ho_Chi_Minh%2C_Vietnam%2C_2013-08-14%2C_DD_01.JPG/1280px-Ben_Thanh%2C_Ciudad_Ho_Chi_Minh%2C_Vietnam%2C_2013-08-14%2C_DD_01.JPG',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/f/f5/Ben_Thanh%2C_Ciudad_Ho_Chi_Minh%2C_Vietnam%2C_2013-08-14%2C_DD_01.JPG/1280px-Ben_Thanh%2C_Ciudad_Ho_Chi_Minh%2C_Vietnam%2C_2013-08-14%2C_DD_01.JPG',
    'Bạn ghé thăm chợ Bến Thành ở trung tâm Quận 1 (TP. Hồ Chí Minh) để mua quà lưu niệm tặng bạn bè trước chuyến bay về nước, gồm nón lá vẽ tay và gói cà phê rang xay thơm nồng. Tại sạp thủ công mỹ nghệ của chị Bích gần Cửa Nam, hàng hóa rất phong phú và có thể thương lượng nhẹ nhàng khi mua nhiều món. Hãy hỏi giá bằng tiếng Việt rõ ràng, khen sản phẩm đẹp và đề xuất giảm giá lịch sự, đàm phán mua gộp 2 món để có giá ưu đãi rồi chốt giá vui vẻ, thanh toán.',
    'Bạn ghé thăm chợ Bến Thành ở trung tâm Quận 1 (TP. Hồ Chí Minh) để mua quà lưu niệm tặng bạn bè trước chuyến bay về nước, gồm nón lá vẽ tay và gói cà phê rang xay thơm nồng. Tại sạp thủ công mỹ nghệ của chị Bích gần Cửa Nam, hàng hóa rất phong phú và có thể thương lượng nhẹ nhàng khi mua nhiều món. Hãy hỏi giá bằng tiếng Việt rõ ràng, khen sản phẩm đẹp và đề xuất giảm giá lịch sự, đàm phán mua gộp 2 món để có giá ưu đãi rồi chốt giá vui vẻ, thanh toán.',
    'Visiting historic Ben Thanh Market in District 1 (Ho Chi Minh City) to pick up souvenirs for friends—hand-painted conical hats and fragrant roasted coffee—you stop at Ms. Bich’s handicraft booth near the South Gate. Practice A2 Vietnamese by asking prices clearly, complimenting the craftsmanship while politely proposing a modest discount, negotiating a two-item bundle deal, and sealing the purchase cheerfully.',
    'Chị Bích (Tiểu thương sạp quà lưu niệm Chợ Bến Thành)',
    'Chủ sạp thủ công mỹ nghệ và đặc sản tại Chợ Bến Thành, Quận 1',
    '👒',
    'Nhanh nhẹn, vui vẻ, buôn bán linh hoạt đúng chất tiểu thương Sài Gòn; xưng "chị" – gọi "em" hoặc "cưng", phân biệt rõ món nào sát giá và luôn sẵn lòng bớt thêm chút lộc khi khách nước ngoài nói tiếng Việt dễ thương hoặc mua từ hai món trở lên.',
    'Chào em! Ghé sạp chị coi quà lưu niệm Sài Gòn đi em ơi! Nón lá vẽ tay hoa sen với cà phê rang mộc mới về thơm phức luôn nè — em muốn kiếm quà gì tặng bạn bè để chị lựa cho?',
    'Du khách nước ngoài mua quà lưu niệm tại Chợ Bến Thành',
    'Bạn muốn mua nón lá vẽ tay và cà phê rang xay làm quà, hỏi giá lịch sự, khen món đồ và thương lượng nhẹ nhàng khi mua gộp 2 món để được bớt thêm trước khi thanh toán.',
    '[{"id":"task-1","label":"Hỏi giá món đồ lưu niệm bằng tiếng Việt","labelEn":"Ask the price of a souvenir item in Vietnamese"},{"id":"task-2","label":"Khen món đồ và đưa ra đề xuất giảm giá lịch sự","labelEn":"Compliment the item and politely propose a modest discount"},{"id":"task-3","label":"Đàm phán mua số lượng 2 món để được bớt thêm","labelEn":"Negotiate buying two items together for an extra bundle discount"},{"id":"task-4","label":"Chốt giá thân thiện và hoàn tất thanh toán","labelEn":"Agree on the final price amicably and complete payment"}]',
    '[{"word":"nón lá vẽ tay","meaning":"hand-painted conical palm hat"},{"word":"cà phê rang xay thơm nồng","meaning":"fragrant roasted and ground coffee"},{"word":"bao nhiêu tiền một cái?","meaning":"how much for one piece?"},{"word":"sạp bán giá niêm yết hay bớt được?","meaning":"is it a fixed price or negotiable?"},{"word":"nét vẽ đẹp và tỉ mỉ quá","meaning":"the painting is so pretty and detailed"},{"word":"chị bớt cho em chút xíu nghen","meaning":"could you give me a small discount, please?"},{"word":"mua hai món cùng lúc","meaning":"buying two items together"},{"word":"giá hữu nghị / giá ưu đãi","meaning":"friendly bundle price"},{"word":"gói kỹ để mang lên máy bay","meaning":"wrap securely to carry onto an airplane"},{"word":"em đồng ý giá này luôn","meaning":"I happily agree to this price"}]',
    'Tại chợ Bến Thành, khu ăn uống và các quầy ghi "Giá niêm yết" bán đúng giá công khai; còn ở các sạp quà lưu niệm thủ công, giữ nụ cười tươi, khen sản phẩm thật lòng và hỏi giá gộp khi mua 2–3 món là cách trả giá văn minh, dễ thành công nhất.',
    '["Chào chị Bích! Chiếc nón lá vẽ hoa sen này đẹp quá, giá bao nhiêu tiền một cái vậy chị?","Nét vẽ tay trên nón tỉ mỉ ghê, sạp mình có bớt cho em một chút xíu làm kỷ niệm được không chị?","Nếu em mua luôn hai món gồm chiếc nón lá này với thêm một gói cà phê rang xay nửa ký thì chị tính giá ưu đãi bao nhiêu ạ?","Chị bớt thêm cho em một chút nữa cho chẵn tiền nghen, khách nói tiếng Việt dễ thương mà chị!","Dạ thôi em đồng ý mức giá đó luôn cho vui vẻ cả hai bên, chị gói kỹ giúp em để mang lên máy bay nhé!","Em gửi tiền mặt cho chị đây ạ, cảm ơn chị Bích nhiều và chúc chị bán đắt hàng nghen!"]',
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
-- Scenario : mua-trai-cay-cho-noi-cai-rang (NEW)
-- Paired   : Culture article `cho-noi-mientay` [Destination: Cần Thơ]
-- Level    : A2 | Topic: shopping | Difficulty: Dễ | Duration: 8-12 phút
-- Image    : File:Can Tho, Vietnam, Floating Market 2.jpg (CC BY 4.0, Author: Vyacheslav Argenberg)
--            Source: https://commons.wikimedia.org/wiki/File:Can_Tho,_Vietnam,_Floating_Market_2.jpg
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
    'mua-trai-cay-cho-noi-cai-rang',
    'Mua trái cây trên ghe tại chợ nổi Cái Răng',
    'Mua trái cây trên ghe tại chợ nổi Cái Răng',
    'Buying Fresh Fruit Aboard a Boat at Cai Rang Floating Market',
    'A2',
    'shopping',
    'Cần Thơ',
    'Dễ',
    '8-12 phút',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/c/cb/Can_Tho%2C_Vietnam%2C_Floating_Market_2.jpg/1280px-Can_Tho%2C_Vietnam%2C_Floating_Market_2.jpg',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/c/cb/Can_Tho%2C_Vietnam%2C_Floating_Market_2.jpg/1280px-Can_Tho%2C_Vietnam%2C_Floating_Market_2.jpg',
    'Lúc 6 giờ sáng bình minh trên sông Cần Thơ, chiếc xuồng nhỏ chở bạn ghé vào giữa chợ nổi Cái Răng tấp nập. Trước mặt bạn là chiếc ghe bầu lớn của chú Tư có dựng một cây sào tre cao ("cây bẹo") treo lủng lẳng trái khóm vàng và chùm chôm chôm đỏ. Bạn hãy chào hỏi chú Tư, hỏi ý nghĩa thú vị của cây bẹo trên mũi ghe, hỏi xem ghe lớn có bán lẻ trái cây không, hỏi giá theo ký/theo trái và chốt mua an toàn khi hai mạn thuyền đang cặp sát nhau.',
    'Lúc 6 giờ sáng bình minh trên sông Cần Thơ, chiếc xuồng nhỏ chở bạn ghé vào giữa chợ nổi Cái Răng tấp nập. Trước mặt bạn là chiếc ghe bầu lớn của chú Tư có dựng một cây sào tre cao ("cây bẹo") treo lủng lẳng trái khóm vàng và chùm chôm chôm đỏ. Bạn hãy chào hỏi chú Tư, hỏi ý nghĩa thú vị của cây bẹo trên mũi ghe, hỏi xem ghe lớn có bán lẻ trái cây không, hỏi giá theo ký/theo trái và chốt mua an toàn khi hai mạn thuyền đang cặp sát nhau.',
    'At 6:00 a.m. as dawn breaks over the Can Tho River, your small excursion sampan pulls into bustling Cai Rang Floating Market alongside Uncle Tu’s wooden cargo boat, where a tall bamboo pole (*cay beo*) displays golden pineapples and red rambutans. Practice A2 Vietnamese by greeting Uncle Tu, asking how the bamboo advertising pole works, checking whether his boat sells small retail quantities, asking prices per fruit or kilogram, and completing your purchase safely boat-to-boat.',
    'Chú Tư (Thương hồ ghe trái cây chợ nổi Cái Răng)',
    'Chủ ghe nông sản miệt vườn lâu năm trên sông Cần Thơ',
    '🍍',
    'Chất phác, hào sảng, vui tính đúng điệu thương hồ miền Tây; xưng "chú" – gọi "con", dùng từ Nam Bộ gần gũi ("trái khóm", "cây bẹo", "cặp mạn ghe", "ngọt ngay") và sẵn sàng gọt sẵn trái khóm mời khách.',
    'Chào con nghen! Đi chợ nổi sớm dữ thần hôn, mặt sông mới hửng nắng mát rượi hà! Xuồng cặp sát mạn ghe chú cẩn thận kẻo chòng chành nghen — con nhìn lên cây bẹo đầu ghe là biết bữa nay ghe chú chở trái gì liền phải không?',
    'Du khách đi thuyền buổi sớm trải nghiệm mua trái cây tại chợ nổi Cái Răng',
    'Bạn muốn hỏi chú Tư về quy ước treo hàng trên cây bẹo, hỏi mua lẻ vài trái khóm gọt sẵn và 2 ký chôm chôm tươi, hỏi tổng số tiền và nhận túi trái cây cẩn thận trên thuyền.',
    '[{"id":"task-1","label":"Chào hỏi thân thiện và hỏi về ý nghĩa, cách nhận biết hàng hóa trên \\"cây bẹo\\" trước mũi ghe","labelEn":"Greet warmly and ask about the meaning and signaling rules of the bamboo \\"cay beo\\" pole at the boat’s bow"},{"id":"task-2","label":"Hỏi lịch sự xem ghe của chú Tư có bán lẻ trái cây ăn liền không và hôm nay có những loại trái nào ngon","labelEn":"Politely ask whether Uncle Tu’s cargo boat sells retail quantities and which fresh fruits are sweetest today"},{"id":"task-3","label":"Hỏi giá bán cụ thể (theo trái hoặc theo ký) và đặt mua số lượng mong muốn","labelEn":"Ask exact prices (per fruit or per kilogram) and order your desired quantities"},{"id":"task-4","label":"Xác nhận tổng tiền, nhận túi trái cây an toàn qua mạn thuyền và cảm ơn lòng hiếu khách của chú Tư","labelEn":"Confirm the total cost, receive the fruit bag safely across the gunwale, and thank Uncle Tu warmly"}]',
    '[{"word":"cây bẹo trước mũi ghe","meaning":"bamboo sample-advertising pole at the boat’s bow"},{"word":"treo gì bán nấy","meaning":"whatever is hung on the pole is what the boat sells"},{"word":"thương hồ miền Tây","meaning":"Mekong Delta riverine boat merchants"},{"word":"trái khóm (trái dứa) gọt sẵn","meaning":"freshly peeled pineapple (Southern term)"},{"word":"chôm chôm chín cây","meaning":"tree-ripened rambutans"},{"word":"có bán lẻ không chú?","meaning":"do you sell small retail amounts, Uncle?"},{"word":"bao nhiêu tiền một ký / một trái?","meaning":"how much per kilogram / per fruit?"},{"word":"ngọt ngay, mọng nước","meaning":"delightfully sweet and juicy"},{"word":"ngồi vững và mặc áo phao","meaning":"stay seated steadily and wear a life jacket"},{"word":"đưa qua mạn ghe từ từ","meaning":"pass carefully across the boat gunwales"}]',
    'Khi mua hàng giữa hai thuyền đang cặp mạn trên chợ nổi Cái Răng, bạn hãy ngồi thấp trọng tâm giữa lòng xuồng, không đứng bật dậy ở mũi thuyền khi sóng ghe lớn chạy ngang và giữ lại vỏ trái cây trong túi rác trên xuồng thay vì bỏ xuống sông.',
    '["Dạ con chào chú Tư! Cây sào tre treo trái khóm trước mũi ghe mình gọi là cây bẹo phải không chú, có phải ghe nào treo gì là bán nấy không ạ?","Ghe lớn của chú chuyên bỏ sỉ hay có bán lẻ vài trái khóm với vài ký chôm chôm cho khách đi xuồng ăn thử không chú?","Trái khóm Cầu Đúc gọt sẵn để ăn liền với chôm chôm nhãn hôm nay chú tính giá bao nhiêu vậy ạ?","Dạ vậy chú gọt giúp con hai trái khóm và cân cho con hai ký chôm chôm chín đỏ này nghen chú!","Tổng cộng của con hết bao nhiêu tiền để con gửi tiền mặt cho chú luôn ạ?","Chú đưa túi trái cây qua từ từ giúp con kẻo sóng chòng chành nghen, con cảm ơn chú Tư nhiều lắm!"]',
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
-- Scenario : tham-vuon-trai-cay-can-tho (NEW)
-- Paired   : Culture article `van-hoa-miet-vuon-can-tho` [Destination: Cần Thơ]
-- Level    : B1 | Topic: travel | Difficulty: Trung bình | Duration: 10-15 phút
-- Image    : File:Miệt vườn Phong Điền Cần Thơ - panoramio.jpg (CC BY 3.0, Author: Tuderna)
--            Source: https://commons.wikimedia.org/wiki/File:Mi%E1%BB%87t_v%C6%B0%E1%BB%9Dn_Phong_%C4%90i%E1%BB%81n_C%E1%BA%A7n_Th%C6%A1_-_panoramio.jpg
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
    'tham-vuon-trai-cay-can-tho',
    'Thăm vườn trái cây miệt vườn và trò chuyện cùng chủ vườn Cần Thơ',
    'Thăm vườn trái cây miệt vườn và trò chuyện cùng chủ vườn Cần Thơ',
    'Visiting a Mekong Fruit Orchard and Chatting with a Can Tho Host',
    'B1',
    'travel',
    'Cần Thơ',
    'Trung bình',
    '10-15 phút',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/e/eb/Mi%E1%BB%87t_v%C6%B0%E1%BB%9Dn_Phong_%C4%90i%E1%BB%81n_C%E1%BA%A7n_Th%C6%A1_-_panoramio.jpg/1280px-Mi%E1%BB%87t_v%C6%B0%E1%BB%9Dn_Phong_%C4%90i%E1%BB%81n_C%E1%BA%A7n_Th%C6%A1_-_panoramio.jpg',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/e/eb/Mi%E1%BB%87t_v%C6%B0%E1%BB%9Dn_Phong_%C4%90i%E1%BB%81n_C%E1%BA%A7n_Th%C6%A1_-_panoramio.jpg/1280px-Mi%E1%BB%87t_v%C6%B0%E1%BB%9Dn_Phong_%C4%90i%E1%BB%81n_C%E1%BA%A7n_Th%C6%A1_-_panoramio.jpg',
    'Rời chợ nổi buổi sáng, bạn về thăm khu vườn cây ăn trái xanh mát rộng hơn một mẫu đất của gia đình chú Ba tại huyện Phong Điền (Cần Thơ). Giữa những liếp dâu Hạ Châu vàng óng và vòm chôm chôm soi bóng xuống mương nước phù sa, chú Ba mời bạn ngồi uống trà nóng và thưởng thức rổ trái cây vừa hái. Ở trình độ B1, hãy trò chuyện về kỹ thuật "đào mương lên liếp" gắn với con nước sông Hậu, hỏi mùa trái cây đặc sản địa phương, đáp lại lòng hiếu khách miền Tây và hỏi cách tự hái trái đúng kỹ thuật không làm gãy nhánh cây.',
    'Rời chợ nổi buổi sáng, bạn về thăm khu vườn cây ăn trái xanh mát rộng hơn một mẫu đất của gia đình chú Ba tại huyện Phong Điền (Cần Thơ). Giữa những liếp dâu Hạ Châu vàng óng và vòm chôm chôm soi bóng xuống mương nước phù sa, chú Ba mời bạn ngồi uống trà nóng và thưởng thức rổ trái cây vừa hái. Ở trình độ B1, hãy trò chuyện về kỹ thuật "đào mương lên liếp" gắn với con nước sông Hậu, hỏi mùa trái cây đặc sản địa phương, đáp lại lòng hiếu khách miền Tây và hỏi cách tự hái trái đúng kỹ thuật không làm gãy nhánh cây.',
    'After the morning floating market, you visit Uncle Ba’s lush canal-laced family fruit orchard in Phong Dien District, Can Tho. Beneath shady rows of golden Ha Chau berries and crimson rambutans reflected in irrigation ditches, Uncle Ba pours hot tea and sets out freshly picked fruit on his veranda. Practice B1 Vietnamese by asking about Mekong ditch-and-ridge (*dao muong len liep*) farming, seasonal local fruits, responding warmly to Southern porch hospitality, and learning how to pick ripe fruit gently without damaging fruiting twigs.',
    'Chú Ba (Chủ vườn trái cây sinh thái tại Phong Điền, Cần Thơ)',
    'Nhà vườn lâu năm gìn giữ mô hình miệt vườn truyền thống bên nhánh sông Hậu',
    '🌳',
    'Hiền hậu, phóng khoáng, mến khách bậc nhất miền Tây; xưng "chú" – gọi "con", thích kể chuyện phù sa mùa nước nổi, luôn gọt trái cây mời khách ăn thử thiệt tình trước khi dẫn đi tham quan vườn.',
    'Chào con tới thăm nhà vườn Phong Điền của chú Ba! Đi ngoài nắng vô dưới tán cây dâu Hạ Châu là thấy mát rượi liền phải hôn? Ngồi xuống uống chén trà nóng, ăn thử trái chôm chôm với chùm dâu chú mới hái ngoài cây vô đi con!',
    'Người học tiếng Việt trải nghiệm đời sống miệt vườn sông nước Cần Thơ',
    'Bạn muốn cảm ơn lời mời trà và trái cây của chú Ba, tìm hiểu cách xẻ mương lên liếp bồi phù sa của nhà vườn miền Tây, hỏi về mùa trái dâu Hạ Châu và xin hướng dẫn tự tay hái trái không làm hại cây.',
    '[{"id":"task-1","label":"Đáp lại lời mời trà, trái cây của chủ vườn một cách lịch sự và khen hương vị trái chín tại vườn","labelEn":"Respond warmly to the host’s offer of tea and fresh fruit, complimenting the tree-ripened flavor"},{"id":"task-2","label":"Hỏi về cách canh tác \\"đào mương lên liếp\\" và vai trò của nguồn nước, phù sa sông Hậu đối với khu vườn","labelEn":"Ask about the Mekong \\"ditch-and-raised-bed\\" orchard layout and how Hau River silt nourishes the trees"},{"id":"task-3","label":"Tìm hiểu mùa vụ các loại trái cây đặc trưng của Phong Điền – Cần Thơ (như dâu Hạ Châu, chôm chôm, măng cụt)","labelEn":"Inquire about the seasonal calendar of Phong Dien’s signature fruits (such as Ha Chau berries, rambutan, mangosteen)"},{"id":"task-4","label":"Hỏi quy tắc đi qua cầu ván và cách hái trái chín đúng kỹ thuật để bảo vệ nhánh non cho mùa sau","labelEn":"Ask about walking safely across orchard footbridges and picking ripe fruit properly without snapping young twigs"}]',
    '[{"word":"văn hóa miệt vườn Nam Bộ","meaning":"Southern Mekong riverine orchard culture"},{"word":"đào mương lên liếp","meaning":"digging irrigation ditches and mounding raised tree beds"},{"word":"bồi đắp bùn phù sa sông Hậu","meaning":"enriching beds with fertile Hau River alluvial silt"},{"word":"dâu Hạ Châu Phong Điền","meaning":"Phong Dien’s signature sweet-tart golden Ha Chau berry"},{"word":"chôm chôm, măng cụt, vú sữa","meaning":"rambutan, mangosteen, and star apple"},{"word":"trái chín cây ngọt ngay","meaning":"tree-ripened fruit that tastes delightfully sweet"},{"word":"cầu ván bắc ngang mương vườn","meaning":"wooden plank footbridge spanning an orchard ditch"},{"word":"dùng kéo cắt cuống nhẹ nhàng","meaning":"use clippers to snip stems gently"},{"word":"không bẻ gãy nhánh non","meaning":"do not snap young fruiting twigs"},{"word":"hiếu khách và chân tình","meaning":"hospitable and warmhearted"}]',
    'Khi vào thăm nhà vườn ở Cần Thơ, gia chủ mời trái cây bên bàn trà là tấm lòng hiếu khách truyền thống chứ không phải ép mua; vui vẻ thưởng thức và tuân thủ hướng dẫn chỉ cắt trái chín bằng kéo giúp giữ gìn vườn cây bền lâu.',
    '["Dạ con cảm ơn chú Ba đón tiếp nồng hậu quá! Chùm dâu Hạ Châu với trái chôm chôm mới hái vô mọng nước và ngọt ngay chú ơi!","Con đi từ đầu ngõ vô thấy liếp cây nào cũng có mương nước xen kẽ; cách đào mương lên liếp như vầy giúp ích thế nào cho cây ăn trái vậy chú?","Hằng năm chú chăm sóc và lấy bùn phù sa dưới mương bồi lên gốc cây vào thời điểm nào ạ?","Ở vùng Phong Điền – Cần Thơ mình thì dâu Hạ Châu và các loại trái cây khác thường chín rộ vào những tháng nào trong năm hả chú?","Lát nữa chú dẫn con đi qua cầu ván vô vườn tham quan, khi hái trái chín con cần lưu ý cắt cuống thế nào để không ảnh hưởng mùa hoa năm sau ạ?","Con rất thích không gian yên bình và tấm lòng hiếu khách của người miền Tây, lát về chú để cho con mua vài ký dâu Hạ Châu làm quà nghen!"]',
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
-- Scenario : tham-quan-nha-thung-nuoc-mam-phu-quoc (NEW)
-- Paired   : Culture article `nghe-nuoc-mam-truyen-thong-phu-quoc` [Destination: Phú Quốc]
-- Level    : B1 | Topic: shopping | Difficulty: Trung bình | Duration: 10-15 phút
-- Image    : File:Vats at a Fish Sauce Factory on Phu Quoc Island in Vietnam 01.jpg (CC BY-SA 4.0, Author: Frank Fox)
--            Source: https://commons.wikimedia.org/wiki/File:Vats_at_a_Fish_Sauce_Factory_on_Phu_Quoc_Island_in_Vietnam_01.jpg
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
    'tham-quan-nha-thung-nuoc-mam-phu-quoc',
    'Tham quan nhà thùng và đặt mua nước mắm truyền thống Phú Quốc',
    'Tham quan nhà thùng và đặt mua nước mắm truyền thống Phú Quốc',
    'Touring a Wooden-Vat Facility and Ordering Traditional Phu Quoc Fish Sauce',
    'B1',
    'shopping',
    'Phú Quốc',
    'Trung bình',
    '10-15 phút',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/5/5d/Vats_at_a_Fish_Sauce_Factory_on_Phu_Quoc_Island_in_Vietnam_01.jpg/1280px-Vats_at_a_Fish_Sauce_Factory_on_Phu_Quoc_Island_in_Vietnam_01.jpg',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/5/5d/Vats_at_a_Fish_Sauce_Factory_on_Phu_Quoc_Island_in_Vietnam_01.jpg/1280px-Vats_at_a_Fish_Sauce_Factory_on_Phu_Quoc_Island_in_Vietnam_01.jpg',
    'Bạn đang tham quan một nhà thùng nước mắm truyền thống hơn trăm năm tuổi bên bờ sông Dương Đông (đảo Phú Quốc) với hàng chục thùng gỗ bời lời khổng lồ niềng dây mây. Anh Hoàng — đại diện gia đình giữ nghề nhà thùng — vừa mời bạn xem giọt nước mắm nhỉ màu cánh gián trong vắt. Ở trình độ B1, hãy tìm hiểu quy trình ướp cá cơm than ngoài khơi và ủ chượp 12–15 tháng, hỏi cách phân biệt độ đạm tự nhiên để chọn loại chấm sống hoặc nấu ăn, và đặt dịch vụ đóng thùng gửi chuyển phát về đất liền do quy định hành lý máy bay.',
    'Bạn đang tham quan một nhà thùng nước mắm truyền thống hơn trăm năm tuổi bên bờ sông Dương Đông (đảo Phú Quốc) với hàng chục thùng gỗ bời lời khổng lồ niềng dây mây. Anh Hoàng — đại diện gia đình giữ nghề nhà thùng — vừa mời bạn xem giọt nước mắm nhỉ màu cánh gián trong vắt. Ở trình độ B1, hãy tìm hiểu quy trình ướp cá cơm than ngoài khơi và ủ chượp 12–15 tháng, hỏi cách phân biệt độ đạm tự nhiên để chọn loại chấm sống hoặc nấu ăn, và đặt dịch vụ đóng thùng gửi chuyển phát về đất liền do quy định hành lý máy bay.',
    'Inside a century-old traditional fish sauce hall (*nha thung*) beside the Duong Dong River on Phu Quoc Island, you stand before rows of towering rattan-bound wooden vats with Hoang, a third-generation producer holding up a bottle of mahogany first-press fish sauce. Practice B1 Vietnamese by asking about offshore anchovy salting and 12-to-15-month fermentation, comparing natural protein degrees (°N) for table dipping versus cooking, and arranging overland courier shipping home in compliance with airline liquid restrictions.',
    'Anh Hoàng (Đại diện nhà thùng nước mắm truyền thống Dương Đông, Phú Quốc)',
    'Nghệ nhân thế hệ thứ ba gìn giữ quy trình ủ chượp nước mắm chỉ dẫn địa lý Phú Quốc',
    '🏺',
    'Chuyên nghiệp, tự hào về nghề truyền thống 200 năm của đảo và chứng nhận Chỉ dẫn địa lý; xưng "mình" hoặc "anh" – gọi "bạn" hoặc "em", tư vấn trung thực về độ đạm tự nhiên và thủ tục vận chuyển hàng không.',
    'Chào mừng bạn ghé thăm nhà thùng nước mắm gia truyền bên sông Dương Đông của gia đình mình! Những chiếc thùng gỗ bời lời niềng mây trước mặt bạn đang ủ chượp cá cơm than suốt hơn một năm rồi đấy — bạn muốn tìm hiểu quy trình ủ mắm trước hay nếm thử sự khác biệt giữa nước mắm nhỉ 35 độ đạm và 40 độ đạm?',
    'Du khách tìm hiểu nghề truyền thống Phú Quốc và đặt mua nước mắm làm quà',
    'Bạn muốn hiểu quy trình ủ cá cơm và muối trong thùng gỗ bời lời, phân biệt độ đạm tự nhiên để chọn mua hộp quà phù hợp, và nhờ nhà thùng gửi chuyển phát về địa chỉ ở TP.HCM vì bạn bay về bằng máy bay.',
    '[{"id":"task-1","label":"Hỏi về nguồn nguyên liệu cá cơm than, tỷ lệ muối và quy trình ủ chượp 12–15 tháng trong thùng gỗ bời lời niềng mây","labelEn":"Ask about black anchovies, the sea-salt ratio, and the 12-to-15-month fermentation inside rattan-hooped wooden vats"},{"id":"task-2","label":"Tìm hiểu ý nghĩa của độ đạm tự nhiên (35°N, 40°N...) và cách chọn loại nước mắm để chấm trực tiếp hay kho nấu","labelEn":"Inquire about natural protein degrees (35°N vs 40°N) and how to choose grades for table dipping versus cooking"},{"id":"task-3","label":"Hỏi về cách bảo quản chai nước mắm cốt tự nhiên sau khi mở nắp (hiện tượng sẫm màu tự nhiên)","labelEn":"Ask how to store pure traditional fish sauce after opening and why natural darkening occurs"},{"id":"task-4","label":"Chọn mua hộp quà nước mắm và đặt dịch vụ gửi chuyển phát về địa chỉ ở đất liền do không mang lên máy bay được","labelEn":"Order a gift box of fish sauce and arrange overland courier shipping because airlines restrict fish sauce in luggage"}]',
    '[{"word":"nhà thùng nước mắm Phú Quốc","meaning":"Phu Quoc wooden-vat fish sauce house"},{"word":"cá cơm than ướp muối ngay trên tàu","meaning":"black anchovies salted fresh aboard fishing boats"},{"word":"thùng gỗ bời lời niềng dây mây","meaning":"boi-loi wooden vats bound with braided rattan hoops"},{"word":"ủ chượp tự nhiên 12 đến 15 tháng","meaning":"natural enzymatic fermentation for 12 to 15 months"},{"word":"nước mắm nhỉ / nước mắm cốt","meaning":"pure first-press / first-draw fish sauce"},{"word":"độ đạm tự nhiên (35–40 độ đạm)","meaning":"natural nitrogen protein degree (35–40°N)"},{"word":"màu nâu đỏ cánh gián và ngọt hậu","meaning":"mahogany-amber color and deep sweet umami finish"},{"word":"chỉ dẫn địa lý Phú Quốc","meaning":"Phu Quoc Protected Geographical Indication"},{"word":"không mang lên hành lý máy bay","meaning":"prohibited in airplane carry-on/checked luggage"},{"word":"đóng thùng gửi chuyển phát về nhà","meaning":"pack and ship overland via courier to home address"}]',
    'Nước mắm truyền thống Phú Quốc nguyên chất có lượng muối và đạm tự nhiên cao nên khi mở nắp tiếp xúc không khí lâu ngày sẽ sẫm màu nhẹ tự nhiên (không phải bị hỏng); luôn vặn kín nắp nơi thoáng mát và đặt gửi đường tàu biển – xe tải về nhà khi đi máy bay.',
    '["Chào anh Hoàng! Vì sao ngư dân Phú Quốc phải trộn muối với cá cơm than ngay trên tàu ngoài khơi và ủ trong thùng gỗ bời lời suốt hơn một năm vậy ạ?","Anh giải thích giúp em sự khác nhau giữa nước mắm nhỉ 40 độ đạm và loại 35 độ đạm để em chọn mua vừa chấm sống vừa nấu ăn nhé ạ.","Nước mắm truyền thống không chất bảo quản khi mở nắp dùng ở nhà thì cần bảo quản thế nào để giữ mùi thơm ngon hả anh?","Ngày mai em bay từ Phú Quốc về lại TP. Hồ Chí Minh, hãng hàng không không cho mang nước mắm lên máy bay thì nhà thùng mình hỗ trợ vận chuyển ra sao ạ?","Dạ tiện quá, vậy anh cho em đặt một hộp quà bốn chai thủy tinh 40 độ đạm gửi chuyển phát về địa chỉ Quận 1 giúp em nhé!","Tổng tiền hộp nước mắm cộng phí vận chuyển về đất liền là bao nhiêu và khoảng mấy ngày thì em nhận được hàng vậy anh?"]',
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
-- Scenario : goi-ghe-lang-chai-ham-ninh-phu-quoc (NEW)
-- Paired   : Culture article `lang-chai-ham-ninh-phu-quoc` [Destination: Phú Quốc]
-- Level    : A2 | Topic: dining | Difficulty: Dễ | Duration: 8-12 phút
-- Image    : File:Fishignet.jpg (Public domain, Author: No machine-readable author provided. Plicata assumed (based on copyright claims).)
--            Source: https://commons.wikimedia.org/wiki/File:Fishignet.jpg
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
    'goi-ghe-lang-chai-ham-ninh-phu-quoc',
    'Trò chuyện với người dân và gọi ghẹ tươi tại làng chài Hàm Ninh',
    'Trò chuyện với người dân và gọi ghẹ tươi tại làng chài Hàm Ninh',
    'Chatting with Locals and Ordering Fresh Flower Crabs at Ham Ninh Village',
    'A2',
    'dining',
    'Phú Quốc',
    'Dễ',
    '8-12 phút',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/2/2f/Fishignet.jpg/1280px-Fishignet.jpg',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/2/2f/Fishignet.jpg/1280px-Fishignet.jpg',
    'Buổi chiều mát gió dưới chân núi Hàm Ninh bên bờ đông đảo Phú Quốc, bạn ghé vào quán hải sản gia đình ven biển của cô Sáu — gia đình có ghe nhỏ chuyên đánh lưới ghẹ vùng bãi triều nông. Bạn hãy trò chuyện ngắn hỏi thăm nghề gỡ lưới ghẹ buổi sáng của làng chài, nhờ cô Sáu tư vấn cách chọn ghẹ Hàm Ninh cỡ vừa chắc thịt (ghẹ đực hoặc ghẹ cái), hỏi giá theo ký, gọi món ghẹ hấp sả chấm muối tiêu chanh Phú Quốc kèm thêm một món đặc sản đảo và xác nhận hóa đơn.',
    'Buổi chiều mát gió dưới chân núi Hàm Ninh bên bờ đông đảo Phú Quốc, bạn ghé vào quán hải sản gia đình ven biển của cô Sáu — gia đình có ghe nhỏ chuyên đánh lưới ghẹ vùng bãi triều nông. Bạn hãy trò chuyện ngắn hỏi thăm nghề gỡ lưới ghẹ buổi sáng của làng chài, nhờ cô Sáu tư vấn cách chọn ghẹ Hàm Ninh cỡ vừa chắc thịt (ghẹ đực hoặc ghẹ cái), hỏi giá theo ký, gọi món ghẹ hấp sả chấm muối tiêu chanh Phú Quốc kèm thêm một món đặc sản đảo và xác nhận hóa đơn.',
    'On a breezy afternoon beneath Ham Ninh Mountain on Phu Quoc’s eastern coast, you visit Auntie Sau’s family seaside eatery, supplied by her household’s morning crabbing nets. Practice A2 Vietnamese by chatting briefly about village crabbing life, asking how to pick firm palm-sized Ham Ninh flower crabs, checking per-kilogram prices, ordering lemongrass-steamed crabs with Phu Quoc black-pepper lime salt plus herring salad, and confirming the bill.',
    'Cô Sáu (Chủ quán hải sản gia đình tại làng chài Hàm Ninh, Phú Quốc)',
    'Người dân làng chài Hàm Ninh lâu năm phục vụ hải sản đánh bắt trong ngày',
    '🦀',
    'Thật thà, mộc mạc, nhiệt tình chỉ cho khách bí quyết bấm yếm chọn ghẹ ngon; xưng "cô" – gọi "con", nói giọng miền Nam biển đảo gần gũi và tự hào về ghẹ Hàm Ninh cùng tiêu Phú Quốc.',
    'Chào con! Ghé bàn sát mép biển ngồi hóng gió đông cho mát đi con! Mẻ ghẹ hoa Hàm Ninh này ông nhà cô mới gỡ lưới hồi sáng sớm còn bơi khỏe re trong chậu đây — con muốn lựa ghẹ hấp ăn liền phải hôn?',
    'Du khách khám phá làng chài Hàm Ninh và thưởng thức ghẹ biển Phú Quốc',
    'Bạn muốn hỏi thăm nghề bắt ghẹ của làng chài, nhờ cô Sáu chọn giúp 1 ký ghẹ Hàm Ninh cỡ vừa chắc thịt đem hấp sả, gọi thêm 1 phần gỏi cá trích cho 2 người và xác nhận giá tiền.',
    '[{"id":"task-1","label":"Chào hỏi thân thiện và hỏi thăm về nghề đánh lưới ghẹ buổi sớm tại làng chài Hàm Ninh","labelEn":"Greet warmly and ask briefly about early-morning flower-crab fishing in Ham Ninh Village"},{"id":"task-2","label":"Hỏi giá ghẹ Hàm Ninh theo ký và nhờ cô Sáu tư vấn chọn những con ghẹ cỡ vừa chắc thịt","labelEn":"Ask the per-kilogram crab price and request Auntie Sau’s help selecting firm-fleshed medium crabs"},{"id":"task-3","label":"Yêu cầu chế biến món ghẹ hấp sả chấm muối tiêu chanh Phú Quốc và gọi thêm một món ăn kèm (như gỏi cá trích)","labelEn":"Ask for the crabs steamed with lemongrass and Phu Quoc pepper-lime dip, plus one side specialty like herring salad"},{"id":"task-4","label":"Xác nhận số cân, hỏi tổng tiền bữa ăn và gửi lời cảm ơn","labelEn":"Confirm the weighed amount, check the total bill, and thank the host"}]',
    '[{"word":"ghẹ hoa Hàm Ninh","meaning":"Ham Ninh coastal flower crab"},{"word":"đánh lưới vùng biển nông sáng sớm","meaning":"netting crabs in shallow seagrass waters at dawn"},{"word":"cỡ vừa nhưng chắc thịt","meaning":"medium-sized yet firm-fleshed (not watery)"},{"word":"ghẹ đực nhiều thịt / ghẹ cái có gạch","meaning":"meaty male crab / roe-filled female crab"},{"word":"bao nhiêu tiền một ký?","meaning":"how much per kilogram?"},{"word":"hấp sả tươi giữ vị ngọt","meaning":"steamed with fresh lemongrass to preserve natural sweetness"},{"word":"muối tiêu chanh hồ tiêu Phú Quốc","meaning":"Phu Quoc black-pepper and fresh lime salt dip"},{"word":"một dĩa gỏi cá trích cuốn bánh tráng","meaning":"a plate of Phu Quoc herring salad with rice paper"},{"word":"cân đủ một ký cho hai người","meaning":"weigh one full kilogram for two diners"},{"word":"tính tiền bàn con nghen cô","meaning":"please bring the bill for our table, Auntie"}]',
    'Kinh nghiệm của người dân Hàm Ninh là chọn ghẹ cỡ vừa khoảng 5–6 con một ký, ấn nhẹ phần yếm dưới bụng thấy cứng chắc chứ không lún mềm — đó là những con ghẹ vừa lột xong đã đầy thịt, hấp lên ngọt lịm.',
    '["Dạ con chào cô Sáu! Sáng nào ghe nhà mình ở làng chài Hàm Ninh cũng ra vùng biển nông gỡ lưới ghẹ tươi về sớm vậy hả cô?","Ghẹ Hàm Ninh hôm nay tính bao nhiêu tiền một ký và mình nên chọn con thật to hay cỡ vừa thì thịt chắc ngọt hơn ạ?","Dạ vậy cô lựa giúp con đúng một ký ghẹ chắc thịt, có cả ghẹ đực lẫn ghẹ cái rồi đem hấp sả tươi nhé cô!","Cô nhớ cho con chén muối tiêu chanh làm từ tiêu Phú Quốc và thêm một dĩa gỏi cá trích nhỏ cho hai người ăn thử nghen.","Thịt ghẹ Hàm Ninh mới bắt ngọt và thơm quá cô Sáu ơi, khác hẳn ghẹ đông lạnh luôn ạ!","Dạ tụi con ăn no rồi, một ký ghẹ hấp với dĩa gỏi cá trích và hai trái dừa tươi tổng cộng hết bao nhiêu tiền vậy cô?"]',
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
-- Scenario : tham-quan-bao-tang-di-tich-con-dao (NEW)
-- Paired   : Culture article `van-hoa-tri-an-di-tich-con-dao` [Destination: Côn Đảo]
-- Level    : B2 | Topic: travel | Difficulty: Nâng cao | Duration: 12-18 phút
-- Image    : File:Nghĩa Trang Hàng Dương Võ Thị Sáu Côn Đảo Vũng Tàu (02-09-2014) - panoramio (2).jpg (CC BY-SA 3.0, Author: Lam Tr Th)
--            Source: https://commons.wikimedia.org/wiki/File:Ngh%C4%A9a_Trang_H%C3%A0ng_D%C6%B0%C6%A1ng_V%C3%B5_Th%E1%BB%8B_S%C3%A1u_C%C3%B4n_%C4%90%E1%BA%A3o_V%C5%A9ng_T%C3%A0u_(02-09-2014)_-_panoramio_(2).jpg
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
    'tham-quan-bao-tang-di-tich-con-dao',
    'Tham quan Bảo tàng và tìm hiểu Khu di tích lịch sử Côn Đảo',
    'Tham quan Bảo tàng và tìm hiểu Khu di tích lịch sử Côn Đảo',
    'Visiting Con Dao Museum and Learning About the Island’s Historic Sites',
    'B2',
    'travel',
    'Côn Đảo',
    'Nâng cao',
    '12-18 phút',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/2/2d/Ngh%C4%A9a_Trang_H%C3%A0ng_D%C6%B0%C6%A1ng_V%C3%B5_Th%E1%BB%8B_S%C3%A1u_C%C3%B4n_%C4%90%E1%BA%A3o_V%C5%A9ng_T%C3%A0u_%2802-09-2014%29_-_panoramio_%282%29.jpg/1280px-Ngh%C4%A9a_Trang_H%C3%A0ng_D%C6%B0%C6%A1ng_V%C3%B5_Th%E1%BB%8B_S%C3%A1u_C%C3%B4n_%C4%90%E1%BA%A3o_V%C5%A9ng_T%C3%A0u_%2802-09-2014%29_-_panoramio_%282%29.jpg',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/2/2d/Ngh%C4%A9a_Trang_H%C3%A0ng_D%C6%B0%C6%A1ng_V%C3%B5_Th%E1%BB%8B_S%C3%A1u_C%C3%B4n_%C4%90%E1%BA%A3o_V%C5%A9ng_T%C3%A0u_%2802-09-2014%29_-_panoramio_%282%29.jpg/1280px-Ngh%C4%A9a_Trang_H%C3%A0ng_D%C6%B0%C6%A1ng_V%C3%B5_Th%E1%BB%8B_S%C3%A1u_C%C3%B4n_%C4%90%E1%BA%A3o_V%C5%A9ng_T%C3%A0u_%2802-09-2014%29_-_panoramio_%282%29.jpg',
    'Bạn đang có mặt tại sảnh trưng bày chính của Bảo tàng Côn Đảo trước khi bắt đầu lộ trình tìm hiểu Khu di tích quốc gia đặc biệt Côn Đảo (gồm Trại Phú Hải, khu Chuồng Cọp, Cầu Tàu 914 và Nghĩa trang Hàng Dương). Chị Ngọc Trâm — thuyết minh viên bảo tàng — đón tiếp bạn. Ở trình độ B2 với thái độ trang trọng, bạn hãy trao đổi về bối cảnh lịch sử 113 năm (1862–1975) và các chủ đề trưng bày của bảo tàng, ý nghĩa giáo dục hòa bình và truyền thống tri ân của người Việt, cùng những quy tắc bắt buộc về trang phục, lời nói và chương trình "Giỏ lễ xanh" bảo vệ môi trường đảo.',
    'Bạn đang có mặt tại sảnh trưng bày chính của Bảo tàng Côn Đảo trước khi bắt đầu lộ trình tìm hiểu Khu di tích quốc gia đặc biệt Côn Đảo (gồm Trại Phú Hải, khu Chuồng Cọp, Cầu Tàu 914 và Nghĩa trang Hàng Dương). Chị Ngọc Trâm — thuyết minh viên bảo tàng — đón tiếp bạn. Ở trình độ B2 với thái độ trang trọng, bạn hãy trao đổi về bối cảnh lịch sử 113 năm (1862–1975) và các chủ đề trưng bày của bảo tàng, ý nghĩa giáo dục hòa bình và truyền thống tri ân của người Việt, cùng những quy tắc bắt buộc về trang phục, lời nói và chương trình "Giỏ lễ xanh" bảo vệ môi trường đảo.',
    'Inside the main exhibition hall of Con Dao Museum before touring the Con Dao Special National Historic Site (Phu Hai Prison, the Tiger Cages, Pier 914, and Hang Duong Cemetery), you meet Ms. Ngoc Tram, a museum docent. Using respectful B2 Vietnamese, inquire about the 113-year historical timeline (1862–1975) and museum themes, discuss the educational meaning of remembrance and peace in Vietnamese culture, and confirm strict dress, photography, and plastic-free Green Offering Basket etiquette.',
    'Chị Ngọc Trâm (Thuyết minh viên Bảo tàng Côn Đảo)',
    'Thuyết minh viên chuyên môn tại Bảo tàng và Khu di tích lịch sử Côn Đảo',
    '🏛️',
    'Trang trọng, điềm đạm, chuẩn xác tư liệu lịch sử, truyền tải tinh thần tri ân nhân văn và trân trọng hòa bình; xưng "tôi" hoặc "mình" – gọi "bạn", hướng dẫn tận tình quy tắc trang phục và chương trình Giỏ lễ xanh.',
    'Xin chào bạn đến với Bảo tàng Côn Đảo — điểm khởi đầu của Khu di tích lịch sử quốc gia đặc biệt trên quần đảo. Hệ thống gần hai nghìn tư liệu và hiện vật gốc tại đây sẽ giúp bạn có cái nhìn toàn diện trước khi sang thăm các trại giam di tích. Bạn muốn tìm hiểu tổng quan các giai đoạn lịch sử hay lộ trình tham quan phù hợp trước ạ?',
    'Người nước ngoài học tiếng Việt trình độ B2 tìm hiểu lịch sử và văn hóa tri ân Việt Nam',
    'Bạn muốn tiếp cận lịch sử Côn Đảo bằng thái độ trang nghiêm, hỏi về cấu trúc trưng bày và giai đoạn 1862–1975, ý nghĩa giáo dục đối với thế hệ hôm nay, quy tắc ứng xử tại trại giam/Nghĩa trang Hàng Dương và sáng kiến Giỏ lễ xanh.',
    '[{"id":"task-1","label":"Đặt câu hỏi trang trọng về bối cảnh lịch sử giai đoạn 1862–1975 và bố cục các chủ đề trưng bày tại Bảo tàng Côn Đảo","labelEn":"Ask respectfully about the 1862–1975 historical context and the thematic exhibition layout of Con Dao Museum"},{"id":"task-2","label":"Trao đổi về giá trị giáo dục lịch sử, tinh thần trân trọng hòa bình và văn hóa tri ân tiền nhân của người Việt tại Côn Đảo","labelEn":"Discuss the historical education value, appreciation for peace, and Vietnam’s culture of remembrance at Con Dao"},{"id":"task-3","label":"Hỏi kỹ các quy tắc trang phục, thái độ đi đứng và chụp ảnh tại các điểm di tích trại giam cũng như Nghĩa trang Hàng Dương","labelEn":"Inquire carefully about dress codes, quiet conduct, and photography rules at prison monuments and Hang Duong Cemetery"},{"id":"task-4","label":"Tìm hiểu ý nghĩa thực tế của chương trình \\"Giỏ lễ xanh\\" (không nhựa xốp, không đốt vàng mã) tại các điểm tưởng niệm trên đảo","labelEn":"Ask about the island’s \\"Green Offering Basket\\" initiative (no plastic foam, no burning votive paper) at memorial sites"}]',
    '[{"word":"Khu di tích quốc gia đặc biệt Côn Đảo","meaning":"Con Dao Special National Historic Site"},{"word":"giai đoạn lịch sử 113 năm (1862–1975)","meaning":"the 113-year penal history (1862–1975)"},{"word":"Bảo tàng Côn Đảo, Trại Phú Hải, Cầu Tàu 914","meaning":"Con Dao Museum, Phu Hai Prison, and Historic Pier 914"},{"word":"Nghĩa trang Hàng Dương","meaning":"Hang Duong Memorial Cemetery"},{"word":"văn hóa tri ân và giáo dục hòa bình","meaning":"culture of gratitude and peace education"},{"word":"tư liệu và hiện vật lịch sử gốc","meaning":"archival documents and authentic historical artifacts"},{"word":"trang phục chỉnh tề, kín đáo","meaning":"formal, modest, and respectful attire"},{"word":"đi nhẹ, nói khẽ, giữ sự tôn nghiêm","meaning":"walk softly, speak quietly, and maintain solemnity"},{"word":"chương trình Giỏ lễ xanh","meaning":"the Green Offering Basket sustainability initiative"},{"word":"không dùng mút xốp nhựa và không đốt vàng mã","meaning":"no plastic floral foam and no burning votive paper"}]',
    'Khi đến Bảo tàng, các trại giam di tích và Nghĩa trang Hàng Dương tại Côn Đảo, luôn mặc quần dài hoặc váy dài qua gối, áo có tay nhã nhặn, tuyệt đối không cười đùa hay tạo dáng chụp ảnh thiếu trang nghiêm và chỉ dâng hoa tươi theo quy định "Giỏ lễ xanh".',
    '["Thưa chị Ngọc Trâm, trước khi sang tham quan các điểm di tích ngoài trời, chị có thể giới thiệu tổng quan bốn chủ đề trưng bày chính của Bảo tàng Côn Đảo và giai đoạn 1862–1975 được không ạ?","Đối với các thế hệ người Việt Nam ngày nay, hành trình về thăm Côn Đảo mang ý nghĩa tri ân và giáo dục lịch sử như thế nào ạ?","Khi vào bên trong Trại Phú Hải, khu Chuồng Cọp và Nghĩa trang Hàng Dương, du khách nước ngoài cần tuân thủ những quy định gì về trang phục và chụp ảnh để giữ sự trang nghiêm?","Tôi có thấy bảng hướng dẫn về chương trình \\"Giỏ lễ xanh\\" trước cổng di tích; sáng kiến không nhựa xốp và không đốt vàng mã này được thực hiện như thế nào vậy chị?","Theo chị, sự kết hợp giữa gìn giữ ký ức lịch sử trang trọng và bảo vệ môi trường sinh thái đã tạo nên bản sắc riêng của Côn Đảo hôm nay ra sao?","Xin cảm ơn chị Ngọc Trâm đã chia sẻ rất sâu sắc và chuẩn mực; những lưu ý này giúp tôi tham quan di tích với sự kính trọng trọn vẹn nhất."]',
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
-- Scenario : trao-doi-bao-ton-rua-bien-con-dao (NEW)
-- Paired   : Culture article `bao-ton-bien-rua-bien-con-dao` [Destination: Côn Đảo]
-- Level    : B1 | Topic: travel | Difficulty: Trung bình | Duration: 10-15 phút
-- Image    : File:Côn Đảo National Park.jpg (CC BY-SA 3.0, Author: [Tycho] talk , http://shansov.net)
--            Source: https://commons.wikimedia.org/wiki/File:C%C3%B4n_%C4%90%E1%BA%A3o_National_Park.jpg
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
    'trao-doi-bao-ton-rua-bien-con-dao',
    'Trao đổi với nhân viên bảo tồn về bảo vệ rùa biển Côn Đảo',
    'Trao đổi với nhân viên bảo tồn về bảo vệ rùa biển Côn Đảo',
    'Speaking with a Conservation Ranger About Protecting Con Dao Sea Turtles',
    'B1',
    'travel',
    'Côn Đảo',
    'Trung bình',
    '10-15 phút',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/3/3d/C%C3%B4n_%C4%90%E1%BA%A3o_National_Park.jpg/1280px-C%C3%B4n_%C4%90%E1%BA%A3o_National_Park.jpg',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/3/3d/C%C3%B4n_%C4%90%E1%BA%A3o_National_Park.jpg/1280px-C%C3%B4n_%C4%90%E1%BA%A3o_National_Park.jpg',
    'Bạn đã đăng ký giấy phép tham quan sinh thái tại Vườn quốc gia Côn Đảo và vừa đặt chân đến Trạm kiểm lâm đảo Hòn Bảy Cạnh vào buổi chiều mùa hè. Anh Minh Quân — nhân viên bảo tồn biển trực tại trạm — đang phổ biến nội quy trước chương trình quan sát rùa xanh (vích) sinh sản và thả rùa con vào sáng sớm hôm sau. Ở trình độ B1, hãy hỏi về mùa rùa biển lên bãi đẻ trứng và công việc cứu hộ ổ trứng của kiểm lâm, hỏi kỹ các quy định bắt buộc (tắt đèn flash, giữ im lặng, không chạm tay vào rùa con) và cách du khách bảo vệ môi trường biển đảo.',
    'Bạn đã đăng ký giấy phép tham quan sinh thái tại Vườn quốc gia Côn Đảo và vừa đặt chân đến Trạm kiểm lâm đảo Hòn Bảy Cạnh vào buổi chiều mùa hè. Anh Minh Quân — nhân viên bảo tồn biển trực tại trạm — đang phổ biến nội quy trước chương trình quan sát rùa xanh (vích) sinh sản và thả rùa con vào sáng sớm hôm sau. Ở trình độ B1, hãy hỏi về mùa rùa biển lên bãi đẻ trứng và công việc cứu hộ ổ trứng của kiểm lâm, hỏi kỹ các quy định bắt buộc (tắt đèn flash, giữ im lặng, không chạm tay vào rùa con) và cách du khách bảo vệ môi trường biển đảo.',
    'Holding an advance ecotourism permit from Con Dao National Park, you arrive at the Bay Canh Island Ranger Station on a summer afternoon and meet Minh Quan, a marine conservation ranger leading the pre-visit briefing. Practice B1 Vietnamese by asking about the green sea turtle nesting season and hatchery protection work, confirming strict observation rules (no white lights or flashes, complete silence, never picking up hatchlings by hand), and checking how visitors keep the marine sanctuary plastic-free.',
    'Anh Minh Quân (Nhân viên kiểm lâm bảo tồn biển Hòn Bảy Cạnh – Côn Đảo)',
    'Kiểm lâm viên phụ trách cứu hộ rùa biển và hướng dẫn du lịch sinh thái Vườn quốc gia Côn Đảo',
    '🐢',
    'Nhiệt tâm, kỷ luật cao về an toàn sinh thái nhưng giải thích rất thân thiện, dễ hiểu; xưng "anh" hoặc "mình" – gọi "bạn" hoặc "em", nhấn mạnh rõ đây là công tác bảo tồn khoa học đương đại đòi hỏi sự hợp tác nghiêm túc của du khách.',
    'Chào mừng bạn ra tới Trạm kiểm lâm đảo Hòn Bảy Cạnh thuộc Vườn quốc gia Côn Đảo! Tối nay thủy triều lên cao rất thuận lợi cho rùa mẹ lên bãi Cát Lớn làm ổ, và sáng mai cũng có một ổ rùa con tới ngày nở — trước khi xuất phát, mình cùng trao đổi kỹ các quy định bảo vệ rùa biển nhé!',
    'Du khách đăng ký chương trình du lịch sinh thái có trách nhiệm tại Côn Đảo',
    'Bạn muốn tìm hiểu mùa sinh sản của rùa xanh và công việc ấp trứng của trạm, xác nhận rõ những việc được phép và tuyệt đối không được phép làm vào ban đêm lẫn lúc thả rùa con sáng sớm, và cam kết không mang rác nhựa ra đảo.',
    '[{"id":"task-1","label":"Hỏi về mùa sinh sản của loài rùa xanh (vích) tại Côn Đảo và công việc tuần tra, di dời ổ trứng của kiểm lâm","labelEn":"Ask about the green sea turtle nesting season in Con Dao and how rangers patrol and protect egg clutches"},{"id":"task-2","label":"Xác nhận các quy định nghiêm ngặt khi quan sát rùa mẹ ban đêm (giữ im lặng, khoảng cách an toàn, tắt đèn trắng/đèn flash)","labelEn":"Confirm strict nighttime observation rules (staying silent, safe distance behind the turtle, zero white lights or camera flashes)"},{"id":"task-3","label":"Hỏi lý do không được cầm trực tiếp rùa con trên tay hay thả thẳng xuống nước sâu vào buổi sáng","labelEn":"Ask why visitors must not pick up hatchlings barehanded or drop them directly into deep water during morning releases"},{"id":"task-4","label":"Hỏi và cam kết thực hiện quy định bảo vệ môi trường đảo (không nhựa dùng một lần, mang rác về đất liền)","labelEn":"Ask about and commit to marine park rules (zero single-use plastics and carrying back all personal items)"}]',
    '[{"word":"Vườn quốc gia Côn Đảo / Hòn Bảy Cạnh","meaning":"Con Dao National Park / Bay Canh Island sanctuary"},{"word":"loài rùa xanh (vích)","meaning":"green sea turtle (Chelonia mydas)"},{"word":"mùa rùa đẻ trứng (tháng 4 – tháng 10)","meaning":"sea turtle nesting season (April to October)"},{"word":"hồ ấp trứng bán tự nhiên","meaning":"semi-natural protected sand hatchery"},{"word":"tắt đèn pin trắng và đèn flash máy ảnh","meaning":"switch off white flashlights and camera flashes"},{"word":"giữ im lặng và đứng phía sau rùa mẹ","meaning":"remain silent and stand safely behind the nesting mother"},{"word":"thả rùa con tự bò xuống biển lúc bình minh","meaning":"let hatchlings crawl naturally across the beach at dawn"},{"word":"ghi nhớ từ trường bãi cát","meaning":"imprinting the natal beach’s geomagnetic cues"},{"word":"không mang đồ nhựa dùng một lần ra đảo","meaning":"bring zero single-use plastics onto sanctuary islands"},{"word":"du lịch sinh thái có giấy phép giới hạn","meaning":"strictly capacity-limited permitted ecotourism"}]',
    'Tại Vườn quốc gia Côn Đảo, mọi hoạt động xem rùa đẻ trứng và thả rùa con đều đặt sự an toàn sinh học của rùa biển lên trên nhu cầu chụp ảnh của du khách; tuân thủ tuyệt đối hiệu lệnh đèn đỏ của kiểm lâm viên là cách đóng góp trực tiếp cho công tác bảo tồn.',
    '["Chào anh Minh Quân! Mùa rùa xanh lên bãi Cát Lớn ở Hòn Bảy Cạnh đẻ trứng thường tập trung vào những tháng nào và mỗi đêm các anh tuần tra cứu hộ ổ trứng ra sao ạ?","Tối nay khi đi theo kiểm lâm ra bãi cát quan sát rùa mẹ làm ổ, tụi em cần tuân thủ quy định gì về ánh sáng đèn điện thoại, khoảng cách và âm thanh ạ?","Sáng mai khi ổ trứng nở và thả rùa con về đại dương, du khách được phép hỗ trợ việc gì và vì sao không nên bốc rùa con lên tay chụp ảnh vậy anh?","Thật kỳ diệu khi biết rùa con tự bò qua bãi cát để ghi nhớ từ trường và quay lại đúng vùng biển này sau hàng chục năm!","Để bảo vệ rạn san hô và thảm cỏ biển quanh Hòn Bảy Cạnh, tụi em cần tuân thủ quy định về bình nước và rác thải nhựa như thế nào hả anh?","Cảm ơn anh Minh Quân đã phổ biến rất rõ ràng, em đã tắt sẵn đèn flash điện thoại và chỉ mang theo bình nước inox cá nhân thôi ạ."]',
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
