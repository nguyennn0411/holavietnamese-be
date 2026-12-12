-- ============================================================================
-- Migration : V70__upsert_regional_culture_articles_central.sql
-- Version   : V70
-- Purpose   : UPSERT complete, verified bilingual regional Vietnamese culture
--             articles for CENTRAL VIETNAM & CENTRAL HIGHLANDS (CENTRAL) (12 articles).
-- Scope     : Destinations: phong-nha-ke-bang (Phong Nha – Kẻ Bàng), hue (Huế), da-nang (Đà Nẵng), hoi-an (Hội An), nha-trang (Nha Trang), da-lat (Đà Lạt).
-- Reused IDs: kham-pha-hoi-an.
-- Authoring : Honest editorial attribution ("Ban biên tập HolaVietnamese").
--             All historical, ethnographic, culinary, and ecological facts
--             cross-checked against VNAT (vietnam.travel / vietnamtourism.gov.vn),
--             UNESCO ICH, Ministry of Culture (bvhttdl.gov.vn / dsvh.gov.vn),
--             and verified encyclopedic sources (accessed 2026-12-12).
-- Images    : 100% real Wikimedia Commons photographs verified HTTP 200 image/jpeg
--             with explicit author & CC/Public Domain license attribution.
-- IPA Rule  : `pronunciation` in `useful_phrases` is left empty ("") unless verified
--             linguistic IPA exists; zero fabricated pseudo-IPA strings.
-- Safety    : Uses `INSERT INTO culture_articles ... ON DUPLICATE KEY UPDATE`
--             preserving `views`, `created_at`, `created_by`, review audit columns,
--             and protecting `ARCHIVED`/`IN_REVIEW` workflow states.
-- ============================================================================

-- ----------------------------------------------------------------------------
-- Article : doi-song-cong-dong-phong-nha-ke-bang (NEW)
-- Dest    : Phong Nha – Kẻ Bàng [slug: phong-nha-ke-bang, filter: phong-nha-ke-bang]
-- Words   : VI=965 words | EN=668 words | Phrases=10
-- Sources : https://vietnam.travel/place-to-go/north-central-coast/phong-nha/ | https://dsvh.gov.vn/ | https://vi.wikipedia.org/wiki/V%C6%B0%E1%BB%9Dn_qu%E1%BB%91c_gia_Phong_Nha_%E2%80%93_K%E1%BA%BB_B%C3%A0ng
-- Image   : File:Phongnhakebang1.jpg (Public domain, Author: Genghiskhanviet)
--           File page: https://commons.wikimedia.org/wiki/File:Phongnhakebang1.jpg
--           Direct   : https://upload.wikimedia.org/wikipedia/commons/thumb/f/f5/Phongnhakebang1.jpg/1280px-Phongnhakebang1.jpg
-- ----------------------------------------------------------------------------
INSERT INTO culture_articles (
    id, title, title_vi, title_en,
    subtitle, subtitle_vi, subtitle_en,
    summary, summary_vi, summary_en,
    content, content_vi, content_en,
    category_id, category_name,
    region, destination, destination_id,
    author, author_role, author_role_vi, author_role_en,
    read_time, read_time_vi, read_time_en,
    cover_image, recommended_level, topic,
    status, is_featured, views, published_at,
    useful_phrases, related_article_ids
)
VALUES (
    'doi-song-cong-dong-phong-nha-ke-bang',
    'Đời sống cộng đồng ven sông Son và hành trình gìn giữ rừng đá Phong Nha – Kẻ Bàng',
    'Đời sống cộng đồng ven sông Son và hành trình gìn giữ rừng đá Phong Nha – Kẻ Bàng',
    'Riverside Community Life and Heritage Conservation in Phong Nha – Ke Bang',
    'Bước chuyển sinh kế từ khai thác rừng sang du lịch cộng đồng bền vững của người dân vùng đệm di sản Quảng Bình.',
    'Bước chuyển sinh kế từ khai thác rừng sang du lịch cộng đồng bền vững của người dân vùng đệm di sản Quảng Bình.',
    'How families around the Son River shifted from forest extraction to sustainable cave guiding and community ecotourism.',
    'Tìm hiểu mối gắn kết giữa cư dân thị trấn Phong Nha cùng các cộng đồng vùng đệm với hệ thống núi đá vôi, sông ngầm Vườn quốc gia Phong Nha – Kẻ Bàng. Bài viết giới thiệu mô hình du lịch cộng đồng, tri thức bản địa ứng phó mùa lũ miền Trung và nguyên tắc bảo tồn hang động nghiêm ngặt.',
    'Tìm hiểu mối gắn kết giữa cư dân thị trấn Phong Nha cùng các cộng đồng vùng đệm với hệ thống núi đá vôi, sông ngầm Vườn quốc gia Phong Nha – Kẻ Bàng. Bài viết giới thiệu mô hình du lịch cộng đồng, tri thức bản địa ứng phó mùa lũ miền Trung và nguyên tắc bảo tồn hang động nghiêm ngặt.',
    'Explore how local residents along the Son River and buffer-zone communities coexist with Phong Nha – Ke Bang National Park through boat cooperatives, cave-expedition porterage, flood-adaptive living, and strict karst conservation.',
    '## Nguồn gốc và bối cảnh văn hóa

Nằm ở huyện Bố Trạch và Minh Hóa (tỉnh Quảng Bình), Vườn quốc gia Phong Nha – Kẻ Bàng là một trong những khối núi đá vôi cổ nhất châu Á, được UNESCO hai lần vinh danh là Di sản thiên nhiên thế giới nhờ giá trị địa chất, địa mạo và đa dạng sinh học đặc biệt. Bao quanh vùng lõi rừng nguyên sinh và hàng trăm hang động lớn nhỏ là không gian sinh sống lâu đời của cư dân ven sông Son (thị trấn Phong Nha) cùng đồng bào các dân tộc Chứt và Bru – Vân Kiều tại các xã vùng đệm.

Trước khi di sản được bảo vệ nghiêm ngặt và phát triển du lịch sinh thái, đời sống nhiều hộ gia đình vùng đệm phụ thuộc nặng nề vào nghề đi rừng, lấy củi, khai thác gỗ hoặc đánh bắt nhỏ lẻ trên sông, đồng thời thường xuyên đối mặt với những đợt mưa lũ dâng nhanh đặc trưng của dải đất Bắc Trung Bộ.

## Đặc trưng văn hóa địa phương

Hai thập niên gần đây chứng kiến bước chuyển biến sâu sắc trong sinh kế và nhận thức cộng đồng tại Phong Nha. Hàng trăm người dân địa phương vốn thông thuộc từng khe suối, vách đá và luồng nước ngầm đã trở thành đội ngũ lái thuyền du lịch trên sông Son, hướng dẫn viên an toàn, đầu bếp và nhân viên hỗ trợ kỹ thuật (porter) cho các tuyến thám hiểm hang động theo quy chuẩn bảo tồn quốc tế.

Bên cạnh đó, các mô hình homestay ven sông, trang trại nông nghiệp sạch và nhà nổi chống lũ của người dân vùng Tân Hóa – Phong Nha đã biến kiến thức thích ứng thiên nhiên thành nét văn hóa đặc sắc. Người dân hiểu rõ rằng từng nhũ đá cần hàng vạn năm kết tinh từ giọt nước vôi, nên bảo vệ rừng và hệ thống sông ngầm chính là bảo vệ tương lai lâu dài của cả cộng đồng.

## Trải nghiệm thực tế tại Phong Nha – Kẻ Bàng

Khi ngồi trên thuyền máy xuôi dòng sông Son xanh ngọc bích vào cửa động Phong Nha — nơi thuyền tắt máy và chuyển sang chèo tay trong lòng hang tĩnh lặng — du khách có cơ hội trò chuyện trực tiếp với những người lái thuyền là cư dân bản địa. Nhiều người sẵn sàng kể về mùa nước lũ miền Trung, cách họ nhận biết thời tiết qua màu nước sông hay niềm tự hào khi con em trong làng học ngoại ngữ để làm du lịch ngay trên quê hương.

Buổi chiều, đạp xe qua các xóm nhỏ yên bình quanh thung lũng Bồng Lai hoặc bờ sông Son giúp người học quan sát nhịp sống giản dị của vùng quê Quảng Bình giữa vách đá hùng vĩ.

## Văn hóa giao tiếp và ứng xử

Khi tham quan Vườn quốc gia Phong Nha – Kẻ Bàng, tuân thủ quy định bảo tồn là thước đo văn hóa quan trọng nhất. Trong hang động, du khách tuyệt đối **không chạm tay vào măng đá, nhũ đá** (vì mồ hôi và dầu tự nhiên trên da làm ngừng quá trình kết tinh canxi cacbonat), không chiếu đèn công suất quá mức ngoài hướng dẫn, không gây tiếng ồn lớn và mang toàn bộ rác cá nhân ra khỏi rừng.

Trong giao tiếp với người dân Quảng Bình — nơi giọng nói miền Trung giàu âm sắc địa phương — nếu chưa nghe kịp một vài từ, bạn hãy mỉm cười nhờ nhắc lại chậm rãi ("Dạ anh/chị nói chậm lại một chút giúp tôi được không ạ?"), người dân luôn nhiệt tình giải thích rất cởi mở.

## Mẫu câu giao tiếp thực tế

• **Anh ơi, từ khi phát triển du lịch sinh thái thì cuộc sống của người dân ven sông Son thay đổi như thế nào ạ?** — *Excuse me, how has daily life changed for residents along the Son River since ecotourism developed?*
• **Vì sao du khách tuyệt đối không được chạm tay vào thạch nhũ bên trong hang động vậy anh?** — *Why must visitors strictly avoid touching the stalactites inside the caves?*
• **Vào mùa mưa lũ ở Quảng Bình, người dân địa phương thường chuẩn bị và thích ứng ra sao ạ?** — *During the rainy flood season in Quang Binh, how do local families prepare and adapt?*
• **Cảm ơn anh đã chia sẻ rất chân thực về công việc bảo vệ rừng và hang động ở Phong Nha ạ.** — *Thank you for sharing such genuine insights into forest and cave conservation in Phong Nha.*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy thực hành trao đổi ở trình độ B1 về mối quan hệ giữa con người và thiên nhiên trong kịch bản luyện nói AI **Trò chuyện với hướng dẫn viên địa phương về đời sống và bảo tồn Phong Nha**, cùng tìm hiểu sự thay đổi sinh kế người dân và các quy tắc bảo vệ hệ sinh thái hang động.

---

*Ảnh: [Genghiskhanviet](https://commons.wikimedia.org/wiki/File:Phongnhakebang1.jpg) · Public domain.*',
    '## Nguồn gốc và bối cảnh văn hóa

Nằm ở huyện Bố Trạch và Minh Hóa (tỉnh Quảng Bình), Vườn quốc gia Phong Nha – Kẻ Bàng là một trong những khối núi đá vôi cổ nhất châu Á, được UNESCO hai lần vinh danh là Di sản thiên nhiên thế giới nhờ giá trị địa chất, địa mạo và đa dạng sinh học đặc biệt. Bao quanh vùng lõi rừng nguyên sinh và hàng trăm hang động lớn nhỏ là không gian sinh sống lâu đời của cư dân ven sông Son (thị trấn Phong Nha) cùng đồng bào các dân tộc Chứt và Bru – Vân Kiều tại các xã vùng đệm.

Trước khi di sản được bảo vệ nghiêm ngặt và phát triển du lịch sinh thái, đời sống nhiều hộ gia đình vùng đệm phụ thuộc nặng nề vào nghề đi rừng, lấy củi, khai thác gỗ hoặc đánh bắt nhỏ lẻ trên sông, đồng thời thường xuyên đối mặt với những đợt mưa lũ dâng nhanh đặc trưng của dải đất Bắc Trung Bộ.

## Đặc trưng văn hóa địa phương

Hai thập niên gần đây chứng kiến bước chuyển biến sâu sắc trong sinh kế và nhận thức cộng đồng tại Phong Nha. Hàng trăm người dân địa phương vốn thông thuộc từng khe suối, vách đá và luồng nước ngầm đã trở thành đội ngũ lái thuyền du lịch trên sông Son, hướng dẫn viên an toàn, đầu bếp và nhân viên hỗ trợ kỹ thuật (porter) cho các tuyến thám hiểm hang động theo quy chuẩn bảo tồn quốc tế.

Bên cạnh đó, các mô hình homestay ven sông, trang trại nông nghiệp sạch và nhà nổi chống lũ của người dân vùng Tân Hóa – Phong Nha đã biến kiến thức thích ứng thiên nhiên thành nét văn hóa đặc sắc. Người dân hiểu rõ rằng từng nhũ đá cần hàng vạn năm kết tinh từ giọt nước vôi, nên bảo vệ rừng và hệ thống sông ngầm chính là bảo vệ tương lai lâu dài của cả cộng đồng.

## Trải nghiệm thực tế tại Phong Nha – Kẻ Bàng

Khi ngồi trên thuyền máy xuôi dòng sông Son xanh ngọc bích vào cửa động Phong Nha — nơi thuyền tắt máy và chuyển sang chèo tay trong lòng hang tĩnh lặng — du khách có cơ hội trò chuyện trực tiếp với những người lái thuyền là cư dân bản địa. Nhiều người sẵn sàng kể về mùa nước lũ miền Trung, cách họ nhận biết thời tiết qua màu nước sông hay niềm tự hào khi con em trong làng học ngoại ngữ để làm du lịch ngay trên quê hương.

Buổi chiều, đạp xe qua các xóm nhỏ yên bình quanh thung lũng Bồng Lai hoặc bờ sông Son giúp người học quan sát nhịp sống giản dị của vùng quê Quảng Bình giữa vách đá hùng vĩ.

## Văn hóa giao tiếp và ứng xử

Khi tham quan Vườn quốc gia Phong Nha – Kẻ Bàng, tuân thủ quy định bảo tồn là thước đo văn hóa quan trọng nhất. Trong hang động, du khách tuyệt đối **không chạm tay vào măng đá, nhũ đá** (vì mồ hôi và dầu tự nhiên trên da làm ngừng quá trình kết tinh canxi cacbonat), không chiếu đèn công suất quá mức ngoài hướng dẫn, không gây tiếng ồn lớn và mang toàn bộ rác cá nhân ra khỏi rừng.

Trong giao tiếp với người dân Quảng Bình — nơi giọng nói miền Trung giàu âm sắc địa phương — nếu chưa nghe kịp một vài từ, bạn hãy mỉm cười nhờ nhắc lại chậm rãi ("Dạ anh/chị nói chậm lại một chút giúp tôi được không ạ?"), người dân luôn nhiệt tình giải thích rất cởi mở.

## Mẫu câu giao tiếp thực tế

• **Anh ơi, từ khi phát triển du lịch sinh thái thì cuộc sống của người dân ven sông Son thay đổi như thế nào ạ?** — *Excuse me, how has daily life changed for residents along the Son River since ecotourism developed?*
• **Vì sao du khách tuyệt đối không được chạm tay vào thạch nhũ bên trong hang động vậy anh?** — *Why must visitors strictly avoid touching the stalactites inside the caves?*
• **Vào mùa mưa lũ ở Quảng Bình, người dân địa phương thường chuẩn bị và thích ứng ra sao ạ?** — *During the rainy flood season in Quang Binh, how do local families prepare and adapt?*
• **Cảm ơn anh đã chia sẻ rất chân thực về công việc bảo vệ rừng và hang động ở Phong Nha ạ.** — *Thank you for sharing such genuine insights into forest and cave conservation in Phong Nha.*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy thực hành trao đổi ở trình độ B1 về mối quan hệ giữa con người và thiên nhiên trong kịch bản luyện nói AI **Trò chuyện với hướng dẫn viên địa phương về đời sống và bảo tồn Phong Nha**, cùng tìm hiểu sự thay đổi sinh kế người dân và các quy tắc bảo vệ hệ sinh thái hang động.

---

*Ảnh: [Genghiskhanviet](https://commons.wikimedia.org/wiki/File:Phongnhakebang1.jpg) · Public domain.*',
    '## Cultural Origins and Context

Spanning Bo Trach and Minh Hoa districts in Quang Binh Province, Phong Nha – Ke Bang National Park shelters one of Asia''s oldest karst landscapes and has been twice recognized by UNESCO as a World Natural Heritage site for geology, geomorphology, and biodiversity. Surrounding its core primary forests and underground rivers live riverside families of Phong Nha Town alongside Chut and Bru – Van Kieu ethnic communities in the park''s buffer-zone communes.

Before strict heritage protection and regulated ecotourism took shape, many buffer-zone households relied heavily on timber cutting, forest foraging, and small-scale river fishing while enduring sudden seasonal floods typical of North-Central Vietnam.

## Distinct Local Characteristics

Over the past two decades, Phong Nha''s communities have undergone a remarkable livelihood transformation. Hundreds of residents who once navigated forest trails for subsistence now work as licensed Son River boat operators, safety assistants, camp cooks, and cave-expedition porters adhering to rigorous international conservation standards.

At the same time, riverside homestays, village cycling routes, and flood-adaptive floating houses in neighboring valleys have turned local resilience into respected community tourism. Residents know firsthand that a single centimetre of cave stalactite takes thousands of years to form, making forest and subterranean river protection inseparable from community prosperity.

## Real-Life Experiences in Phong Nha – Ke Bang

Boarding a wooden boat down the emerald Son River toward Phong Nha Cave—where engines shut off at the cavern mouth and boatmen switch peacefully to hand paddles—visitors can converse directly with local families who run the community boat cooperative. Guides and rowers readily share stories of monsoon flood seasons, reading river clarity, and watching younger villagers build careers in sustainable tourism at home.

In the late afternoon, cycling along quiet village lanes beside cornfields and grazing water buffalo offers an intimate view of rural Quang Binh framed by towering karst walls.

## Communication Etiquette and Addressing

Inside Phong Nha – Ke Bang National Park, conservation discipline is paramount. When exploring caves, **never touch stalactites or stalagmites** (skin oils halt natural mineral deposition), stay strictly on marked pathways, keep voices low inside echoing chambers, and pack out every piece of trash.

Because central Quang Binh speech features distinctive regional intonation and vocabulary, learners who miss a word should simply smile and ask politely for slower repetition ("Da anh/chi noi cham lai mot chut giup toi duoc khong a?")—local hosts respond with genuine warmth.

## Practical Conversational Sentences

• **Anh ơi, từ khi phát triển du lịch sinh thái thì cuộc sống của người dân ven sông Son thay đổi như thế nào ạ?** — *Excuse me, how has daily life changed for residents along the Son River since ecotourism developed?*
• **Vì sao du khách tuyệt đối không được chạm tay vào thạch nhũ bên trong hang động vậy anh?** — *Why must visitors strictly avoid touching the stalactites inside the caves?*
• **Vào mùa mưa lũ ở Quảng Bình, người dân địa phương thường chuẩn bị và thích ứng ra sao ạ?** — *During the rainy flood season in Quang Binh, how do local families prepare and adapt?*
• **Cảm ơn anh đã chia sẻ rất chân thực về công việc bảo vệ rừng và hang động ở Phong Nha ạ.** — *Thank you for sharing such genuine insights into forest and cave conservation in Phong Nha.*

## Practice with the AI Roleplay Scenario

Practice discussing community livelihoods and heritage stewardship at B1 level in the AI roleplay scenario **Chatting with a Local Guide About Community Life and Conservation in Phong Nha**, exploring how villagers transitioned to ecotourism and how visitors protect fragile caves.

---

*Image: [Genghiskhanviet](https://commons.wikimedia.org/wiki/File:Phongnhakebang1.jpg) · Public domain.*',
    'daily-life',
    'Đời sống thường nhật',
    'Miền Trung',
    'Phong Nha – Kẻ Bàng',
    'phong-nha-ke-bang',
    'Ban biên tập HolaVietnamese',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Culture & Language Editorial Team',
    '9 phút đọc',
    '9 phút đọc',
    '9 min read',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/f/f5/Phongnhakebang1.jpg/1280px-Phongnhakebang1.jpg',
    'B1',
    'community',
    'PUBLISHED',
    0,
    0,
    CURRENT_TIMESTAMP(6),
    '[{"word":"vườn quốc gia","pronunciation":"","meaning":"national park","context":"Khu vực bảo tồn rừng và hệ sinh thái hang động Phong Nha – Kẻ Bàng."},{"word":"thạch nhũ / măng đá","pronunciation":"","meaning":"stalactite / stalagmite","context":"Cấu trúc đá vôi kết tinh hàng vạn năm trong hang động, tuyệt đối không chạm tay vào."},{"word":"sông ngầm","pronunciation":"","meaning":"underground / subterranean river","context":"Dòng sông chảy xuyên qua lòng núi đá vôi đặc trưng của hệ thống động Phong Nha."},{"word":"vùng đệm","pronunciation":"","meaning":"buffer zone","context":"Khu vực các xã bao quanh vùng lõi vườn quốc gia nơi cộng đồng dân cư sinh sống."},{"word":"du lịch cộng đồng","pronunciation":"","meaning":"community-based tourism","context":"Mô hình du lịch do người dân địa phương trực tiếp tham gia vận hành và hưởng lợi."},{"word":"bảo tồn thiên nhiên","pronunciation":"","meaning":"nature conservation","context":"Hoạt động giữ gìn nguyên trạng rừng, nguồn nước và đa dạng sinh học."},{"word":"sinh kế","pronunciation":"","meaning":"livelihood / means of living","context":"Công việc mang lại thu nhập nuôi sống gia đình như chèo thuyền, làm homestay."},{"word":"mùa mưa lũ","pronunciation":"","meaning":"rainy flood season","context":"Giai đoạn khoảng tháng 9 đến tháng 11 hằng năm tại dải đất miền Trung."},{"word":"hệ sinh thái","pronunciation":"","meaning":"ecosystem","context":"Môi trường gắn kết giữa rừng đá vôi, sông suối và động thực vật quý hiếm."},{"word":"du lịch có trách nhiệm","pronunciation":"","meaning":"responsible tourism","context":"Tham quan không xả rác, tuân thủ lộ trình an toàn và tôn trọng văn hóa bản địa."}]',
    '["ca-tram-song-son-am-thuc-phong-nha"]'
)
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    title_vi = VALUES(title_vi),
    title_en = VALUES(title_en),
    subtitle = VALUES(subtitle),
    subtitle_vi = VALUES(subtitle_vi),
    subtitle_en = VALUES(subtitle_en),
    summary = VALUES(summary),
    summary_vi = VALUES(summary_vi),
    summary_en = VALUES(summary_en),
    content = VALUES(content),
    content_vi = VALUES(content_vi),
    content_en = VALUES(content_en),
    category_id = VALUES(category_id),
    category_name = VALUES(category_name),
    region = VALUES(region),
    destination = VALUES(destination),
    destination_id = VALUES(destination_id),
    author = VALUES(author),
    author_role = VALUES(author_role),
    author_role_vi = VALUES(author_role_vi),
    author_role_en = VALUES(author_role_en),
    read_time = VALUES(read_time),
    read_time_vi = VALUES(read_time_vi),
    read_time_en = VALUES(read_time_en),
    cover_image = VALUES(cover_image),
    recommended_level = VALUES(recommended_level),
    topic = VALUES(topic),
    status = CASE WHEN status IN ('ARCHIVED', 'IN_REVIEW') THEN status ELSE VALUES(status) END,
    is_featured = VALUES(is_featured),
    published_at = COALESCE(published_at, VALUES(published_at)),
    useful_phrases = VALUES(useful_phrases),
    related_article_ids = VALUES(related_article_ids);

-- ----------------------------------------------------------------------------
-- Article : ca-tram-song-son-am-thuc-phong-nha (NEW)
-- Dest    : Phong Nha – Kẻ Bàng [slug: phong-nha-ke-bang, filter: phong-nha-ke-bang]
-- Words   : VI=842 words | EN=665 words | Phrases=10
-- Sources : https://vietnam.travel/place-to-go/north-central-coast/phong-nha/ | https://vietnamtourism.gov.vn/ | https://vi.wikipedia.org/wiki/S%C3%B4ng_Son
-- Image   : File:Son River-Quang Binh province.jpg (CC BY-SA 4.0, Author: BacLuong)
--           File page: https://commons.wikimedia.org/wiki/File:Son_River-Quang_Binh_province.jpg
--           Direct   : https://upload.wikimedia.org/wikipedia/commons/thumb/f/f1/Son_River-Quang_Binh_province.jpg/1280px-Son_River-Quang_Binh_province.jpg
-- ----------------------------------------------------------------------------
INSERT INTO culture_articles (
    id, title, title_vi, title_en,
    subtitle, subtitle_vi, subtitle_en,
    summary, summary_vi, summary_en,
    content, content_vi, content_en,
    category_id, category_name,
    region, destination, destination_id,
    author, author_role, author_role_vi, author_role_en,
    read_time, read_time_vi, read_time_en,
    cover_image, recommended_level, topic,
    status, is_featured, views, published_at,
    useful_phrases, related_article_ids
)
VALUES (
    'ca-tram-song-son-am-thuc-phong-nha',
    'Cá trắm sông Son và nét mộc mạc của bữa cơm ven sông Phong Nha',
    'Cá trắm sông Son và nét mộc mạc của bữa cơm ven sông Phong Nha',
    'Son River Grass Carp and Rustic Riverside Dining in Phong Nha',
    'Vị cá sông thịt chắc ngọt nuôi bằng rong cỏ tự nhiên và không gian quán ăn gia đình thoáng gió bên bến thuyền.',
    'Vị cá sông thịt chắc ngọt nuôi bằng rong cỏ tự nhiên và không gian quán ăn gia đình thoáng gió bên bến thuyền.',
    'Firm, clean-tasting grass carp raised in emerald karst waters and shared family meals beside Phong Nha boat landings.',
    'Khám phá đặc sản cá trắm sông Son tại Phong Nha (Quảng Bình): điều kiện nguồn nước trong lành chảy ra từ núi đá vôi giúp thịt cá thơm ngọt, các món chế biến dân dã như cá trắm kho nghệ tiêu, cá nướng lá chuối, canh chua và cách gọi món theo khẩu phần tại quán ăn ven sông.',
    'Khám phá đặc sản cá trắm sông Son tại Phong Nha (Quảng Bình): điều kiện nguồn nước trong lành chảy ra từ núi đá vôi giúp thịt cá thơm ngọt, các món chế biến dân dã như cá trắm kho nghệ tiêu, cá nướng lá chuối, canh chua và cách gọi món theo khẩu phần tại quán ăn ven sông.',
    'Discover Phong Nha’s beloved freshwater specialty—Son River grass carp raised on natural river weeds in clear karst water—along with home-style braised and grilled preparations and practical ordering phrases.',
    '## Nguồn gốc và bối cảnh văn hóa

Dòng sông Son chảy qua thị trấn Phong Nha bắt nguồn từ hệ thống suối ngầm trong lòng khối núi đá vôi Kẻ Bàng nên nước sông quanh năm trong xanh màu ngọc bích, mát lành và giàu khoáng chất tự nhiên. Tận dụng điều kiện mặt nước sạch và dòng chảy lưu thông đều đặn, nhiều hộ gia đình ven sông tại Bố Trạch đã phát triển nghề nuôi cá trắm cỏ trong lồng gỗ và lưới dọc bờ sông.

Khác với cá nuôi ao tù bằng thức ăn công nghiệp, cá trắm sông Son được người dân cắt cỏ non ven bãi bồi, lá ngô, lá chuối và vớt rong rêu tự nhiên dưới đáy sông cho ăn hằng ngày. Nhờ vận động ngược dòng nước mát, cá lớn chậm nhưng thịt trắng, săn chắc, thơm ngọt và hầu như không có mùi tanh bùn.

## Đặc trưng văn hóa địa phương

Từ nguyên liệu cá trắm tươi vớt trực tiếp dưới bến sông, người dân Quảng Bình chế biến thành nhiều món ăn đậm chất cơm nhà miền Trung. Quen thuộc nhất là **cá trắm kho nghệ tiêu** (hoặc kho riềng, khế chua) trong nồi đất cho thớ thịt săn đậm đà ăn cùng cơm trắng nóng; **cá trắm nướng giấy bạc hoặc lá chuối** ướp sả, ớt, lá chanh giữ trọn vị ngọt tự nhiên; và **canh chua cá trắm** nấu khế, cà chua, dọc mùng thanh mát ngày hè.

Bữa cơm tại các quán ven sông Son thường dọn trên mâm giản dị kèm rau muống luộc, cà muối giòn, chén nước mắm nguyên chất dầm ớt xanh miền Trung cay thơm, mang lại cảm giác ấm cúng như dùng bữa tại nhà người quen ở quê.

## Trải nghiệm thực tế tại Phong Nha – Kẻ Bàng

Sau buổi sáng đi thuyền khám phá động Phong Nha hoặc động Tiên Sơn, dừng chân ở một quán ăn gia đình có hiên gỗ nhìn thẳng ra dòng sông Son xanh biếc là trải nghiệm thư thái được nhiều du khách yêu thích. Nhiều quán cho phép khách chọn con cá vừa sức ăn của nhóm rồi chế biến làm hai món (ví dụ phần thân nướng hoặc kho, phần đầu và đuôi nấu canh chua).

Trong lúc chờ món ăn chín tươi trên bếp, bạn có thể vừa nhâm nhi ly nước chanh mát vừa ngắm những chiếc thuyền du lịch chầm chậm xuôi dòng dưới chân núi đá vôi.

## Văn hóa giao tiếp và ứng xử

Ẩm thực Quảng Bình truyền thống thường thiên về vị đậm đà và khá cay do thói quen dùng nhiều ớt tươi và hạt tiêu. Vì vậy, khi gọi món tại quán ven sông Son, người nước ngoài nên chủ động dặn trước chủ quán mức độ cay mong muốn ("Chị cho em ít cay thôi nhé ạ").

Nếu gọi cá tươi tính theo cân để làm hai món, hãy hỏi rõ trọng lượng con cá, đơn giá một cân đã bao gồm công chế biến chưa và lưu ý cẩn thận xương dăm khi thưởng thức cá sông. Sự thân thiện và lời khen thật lòng dành cho món cơm quê luôn khiến chủ quán rất vui.

## Mẫu câu giao tiếp thực tế

• **Chị ơi, quán mình hôm nay có món cá trắm sông Son tươi không ạ?** — *Excuse me, do you have fresh Son River grass carp today?*
• **Hai người ăn thì nên gọi một phần cá trắm nướng sả ớt hay cá kho nghệ vừa đủ ạ?** — *For two diners, would a portion of lemongrass-grilled carp or turmeric-braised carp be the right amount?*
• **Chị nhớ dặn bếp làm ít cay giúp em nhé vì bạn em không ăn được ớt cay ạ.** — *Please remind the kitchen to make it mild because my friend cannot eat spicy chili.*
• **Thịt cá trắm sông Son chắc và thơm quá, chị tính tiền bàn em nhé ạ!** — *The Son River grass carp is so firm and flavorful—could we have the bill for our table, please?*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy luyện tập tình huống thực tế này trong kịch bản luyện nói AI **Gọi món tại quán ăn ven sông Son** (trình độ A2) để hỏi đặc sản cá trắm sông Son, chọn cách chế biến ít cay, xác nhận khẩu phần, giá tiền và thanh toán.

---

*Ảnh: [BacLuong](https://commons.wikimedia.org/wiki/File:Son_River-Quang_Binh_province.jpg) · [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).*',
    '## Nguồn gốc và bối cảnh văn hóa

Dòng sông Son chảy qua thị trấn Phong Nha bắt nguồn từ hệ thống suối ngầm trong lòng khối núi đá vôi Kẻ Bàng nên nước sông quanh năm trong xanh màu ngọc bích, mát lành và giàu khoáng chất tự nhiên. Tận dụng điều kiện mặt nước sạch và dòng chảy lưu thông đều đặn, nhiều hộ gia đình ven sông tại Bố Trạch đã phát triển nghề nuôi cá trắm cỏ trong lồng gỗ và lưới dọc bờ sông.

Khác với cá nuôi ao tù bằng thức ăn công nghiệp, cá trắm sông Son được người dân cắt cỏ non ven bãi bồi, lá ngô, lá chuối và vớt rong rêu tự nhiên dưới đáy sông cho ăn hằng ngày. Nhờ vận động ngược dòng nước mát, cá lớn chậm nhưng thịt trắng, săn chắc, thơm ngọt và hầu như không có mùi tanh bùn.

## Đặc trưng văn hóa địa phương

Từ nguyên liệu cá trắm tươi vớt trực tiếp dưới bến sông, người dân Quảng Bình chế biến thành nhiều món ăn đậm chất cơm nhà miền Trung. Quen thuộc nhất là **cá trắm kho nghệ tiêu** (hoặc kho riềng, khế chua) trong nồi đất cho thớ thịt săn đậm đà ăn cùng cơm trắng nóng; **cá trắm nướng giấy bạc hoặc lá chuối** ướp sả, ớt, lá chanh giữ trọn vị ngọt tự nhiên; và **canh chua cá trắm** nấu khế, cà chua, dọc mùng thanh mát ngày hè.

Bữa cơm tại các quán ven sông Son thường dọn trên mâm giản dị kèm rau muống luộc, cà muối giòn, chén nước mắm nguyên chất dầm ớt xanh miền Trung cay thơm, mang lại cảm giác ấm cúng như dùng bữa tại nhà người quen ở quê.

## Trải nghiệm thực tế tại Phong Nha – Kẻ Bàng

Sau buổi sáng đi thuyền khám phá động Phong Nha hoặc động Tiên Sơn, dừng chân ở một quán ăn gia đình có hiên gỗ nhìn thẳng ra dòng sông Son xanh biếc là trải nghiệm thư thái được nhiều du khách yêu thích. Nhiều quán cho phép khách chọn con cá vừa sức ăn của nhóm rồi chế biến làm hai món (ví dụ phần thân nướng hoặc kho, phần đầu và đuôi nấu canh chua).

Trong lúc chờ món ăn chín tươi trên bếp, bạn có thể vừa nhâm nhi ly nước chanh mát vừa ngắm những chiếc thuyền du lịch chầm chậm xuôi dòng dưới chân núi đá vôi.

## Văn hóa giao tiếp và ứng xử

Ẩm thực Quảng Bình truyền thống thường thiên về vị đậm đà và khá cay do thói quen dùng nhiều ớt tươi và hạt tiêu. Vì vậy, khi gọi món tại quán ven sông Son, người nước ngoài nên chủ động dặn trước chủ quán mức độ cay mong muốn ("Chị cho em ít cay thôi nhé ạ").

Nếu gọi cá tươi tính theo cân để làm hai món, hãy hỏi rõ trọng lượng con cá, đơn giá một cân đã bao gồm công chế biến chưa và lưu ý cẩn thận xương dăm khi thưởng thức cá sông. Sự thân thiện và lời khen thật lòng dành cho món cơm quê luôn khiến chủ quán rất vui.

## Mẫu câu giao tiếp thực tế

• **Chị ơi, quán mình hôm nay có món cá trắm sông Son tươi không ạ?** — *Excuse me, do you have fresh Son River grass carp today?*
• **Hai người ăn thì nên gọi một phần cá trắm nướng sả ớt hay cá kho nghệ vừa đủ ạ?** — *For two diners, would a portion of lemongrass-grilled carp or turmeric-braised carp be the right amount?*
• **Chị nhớ dặn bếp làm ít cay giúp em nhé vì bạn em không ăn được ớt cay ạ.** — *Please remind the kitchen to make it mild because my friend cannot eat spicy chili.*
• **Thịt cá trắm sông Son chắc và thơm quá, chị tính tiền bàn em nhé ạ!** — *The Son River grass carp is so firm and flavorful—could we have the bill for our table, please?*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy luyện tập tình huống thực tế này trong kịch bản luyện nói AI **Gọi món tại quán ăn ven sông Son** (trình độ A2) để hỏi đặc sản cá trắm sông Son, chọn cách chế biến ít cay, xác nhận khẩu phần, giá tiền và thanh toán.

---

*Ảnh: [BacLuong](https://commons.wikimedia.org/wiki/File:Son_River-Quang_Binh_province.jpg) · [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).*',
    '## Cultural Origins and Context

Flowing past Phong Nha Town straight out of subterranean streams inside the Ke Bang limestone massif, the Son River stays remarkably clear, cool, and emerald-green for much of the year. Taking advantage of clean, gently moving water, riverside households in Bo Trach District raise grass carp (ca tram) in floating cages tethered along the riverbanks.

Unlike pond-farmed fish fed solely on pellets, Son River grass carp are fed daily bundles of fresh riverbank grass, young corn leaves, banana fronds, and aquatic river weeds gathered by local families. Swimming constantly against cool currents makes the fish grow slowly, producing firm, sweet white flesh free of muddy aftertaste.

## Distinct Local Characteristics

Using fresh carp lifted straight from riverside cages, Quang Binh cooks prepare comforting North-Central home-style dishes. Favorites include **ca tram kho nghe tieu** (carp braised in a clay pot with fresh turmeric, black pepper, and sour starfruit) served with steamed rice; **herb-grilled carp** wrapped in banana leaves or foil with lemongrass and lime leaves; and **canh chua ca tram**, a bright sour fish soup simmered with starfruit, tomatoes, and herbs.

Meals at Son River eateries typically arrive on a shared tray accompanied by blanched morning glory, crisp pickled eggplant, and pure fish sauce with fragrant central green chilies—evoking an unpretentious countryside family lunch.

## Real-Life Experiences in Phong Nha – Ke Bang

After a morning boat excursion into Phong Nha or Tien Son Cave, settling onto a breezy wooden veranda overlooking the Son River is a highlight for hungry travelers. Larger groups can ask the kitchen to prepare a single fresh carp two ways—grilling or braising the fillets while simmering the head and tail in sour soup—whereas solo or pair diners can order individual clay-pot or grilled portions.

While dishes are cooked fresh to order, guests can sip chilled lime juice and watch wooden excursion boats glide beneath sheer karst cliffs.

## Communication Etiquette and Addressing

Traditional Quang Binh cooking tends to be savoury and noticeably spicy thanks to generous fresh chili and pepper. Foreign learners should state their spice preference early when ordering ("Chi cho em it cay thoi nhe a" — only mildly spicy, please).

When ordering whole fresh fish priced by weight, politely confirm the approximate weight, whether the per-kilogram rate includes cooking two ways, and take care with small intramuscular bones natural to freshwater carp. Complimenting a home-cooked dish warmly always delights family restaurant hosts.

## Practical Conversational Sentences

• **Chị ơi, quán mình hôm nay có món cá trắm sông Son tươi không ạ?** — *Excuse me, do you have fresh Son River grass carp today?*
• **Hai người ăn thì nên gọi một phần cá trắm nướng sả ớt hay cá kho nghệ vừa đủ ạ?** — *For two diners, would a portion of lemongrass-grilled carp or turmeric-braised carp be the right amount?*
• **Chị nhớ dặn bếp làm ít cay giúp em nhé vì bạn em không ăn được ớt cay ạ.** — *Please remind the kitchen to make it mild because my friend cannot eat spicy chili.*
• **Thịt cá trắm sông Son chắc và thơm quá, chị tính tiền bàn em nhé ạ!** — *The Son River grass carp is so firm and flavorful—could we have the bill for our table, please?*

## Practice with the AI Roleplay Scenario

Try ordering your own riverside lunch in Vietnamese through the A2 AI roleplay scenario **Ordering at a Son River Eatery in Phong Nha**, where you will ask about local Son River grass carp, select cooking methods and mild seasoning, check portion sizes and prices, and settle the bill.

---

*Image: [BacLuong](https://commons.wikimedia.org/wiki/File:Son_River-Quang_Binh_province.jpg) · [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).*',
    'culinary',
    'Ẩm thực',
    'Miền Trung',
    'Phong Nha – Kẻ Bàng',
    'phong-nha-ke-bang',
    'Ban biên tập HolaVietnamese',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Culture & Language Editorial Team',
    '8 phút đọc',
    '8 phút đọc',
    '8 min read',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/f/f1/Son_River-Quang_Binh_province.jpg/1280px-Son_River-Quang_Binh_province.jpg',
    'A2',
    'food',
    'PUBLISHED',
    0,
    0,
    CURRENT_TIMESTAMP(6),
    '[{"word":"cá trắm sông Son","pronunciation":"","meaning":"Son River grass carp","context":"Đặc sản cá nước ngọt nuôi lồng bằng cỏ và rong tự nhiên trên sông Son, Phong Nha."},{"word":"nuôi lồng","pronunciation":"","meaning":"river-cage aquaculture","context":"Hình thức nuôi cá ven dòng nước chảy tự nhiên giúp thịt cá săn ngọt."},{"word":"cá kho nghệ","pronunciation":"","meaning":"fish braised with fresh turmeric","context":"Cách kho cá truyền thống miền Trung thơm ấm và đậm vị ăn cùng cơm nóng."},{"word":"nướng lá chuối","pronunciation":"","meaning":"grilled in banana leaves","context":"Cách nướng giữ độ ẩm và hương thơm thảo mộc cho miếng cá sông."},{"word":"canh chua cá","pronunciation":"","meaning":"sour fish soup","context":"Món canh thanh mát nấu đầu và đuôi cá với khế chua, cà chua, rau thơm."},{"word":"cơm dân dã","pronunciation":"","meaning":"rustic home-style meal","context":"Bữa cơm giản dị với các món rau, cá địa phương đúng hương vị gia đình."},{"word":"quán ven sông","pronunciation":"","meaning":"riverside eatery","context":"Không gian quán ăn thoáng mát nhìn ra bến thuyền sông Son."},{"word":"ít cay","pronunciation":"","meaning":"mildly spicy / less spicy","context":"Lưu ý rất quan trọng khi gọi món tại Quảng Bình và Bắc Trung Bộ."},{"word":"xương cá","pronunciation":"","meaning":"fish bones","context":"Cá nước ngọt thường có xương nhỏ nên cần gắp chậm và cẩn thận khi ăn."},{"word":"chế biến hai món","pronunciation":"","meaning":"prepared two ways","context":"Cách gọi một con cá tươi để vừa nướng/kho phần thân vừa nấu canh."}]',
    '["doi-song-cong-dong-phong-nha-ke-bang"]'
)
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    title_vi = VALUES(title_vi),
    title_en = VALUES(title_en),
    subtitle = VALUES(subtitle),
    subtitle_vi = VALUES(subtitle_vi),
    subtitle_en = VALUES(subtitle_en),
    summary = VALUES(summary),
    summary_vi = VALUES(summary_vi),
    summary_en = VALUES(summary_en),
    content = VALUES(content),
    content_vi = VALUES(content_vi),
    content_en = VALUES(content_en),
    category_id = VALUES(category_id),
    category_name = VALUES(category_name),
    region = VALUES(region),
    destination = VALUES(destination),
    destination_id = VALUES(destination_id),
    author = VALUES(author),
    author_role = VALUES(author_role),
    author_role_vi = VALUES(author_role_vi),
    author_role_en = VALUES(author_role_en),
    read_time = VALUES(read_time),
    read_time_vi = VALUES(read_time_vi),
    read_time_en = VALUES(read_time_en),
    cover_image = VALUES(cover_image),
    recommended_level = VALUES(recommended_level),
    topic = VALUES(topic),
    status = CASE WHEN status IN ('ARCHIVED', 'IN_REVIEW') THEN status ELSE VALUES(status) END,
    is_featured = VALUES(is_featured),
    published_at = COALESCE(published_at, VALUES(published_at)),
    useful_phrases = VALUES(useful_phrases),
    related_article_ids = VALUES(related_article_ids);

-- ----------------------------------------------------------------------------
-- Article : nha-nhac-cung-dinh-hue (NEW)
-- Dest    : Huế [slug: hue, filter: hue]
-- Words   : VI=1006 words | EN=701 words | Phrases=10
-- Sources : https://ich.unesco.org/en/RL/nha-nhac-vietnamese-court-music-00074 | https://vietnam.travel/place-to-go/north-central-coast/hue/ | https://vi.wikipedia.org/wiki/Nh%C3%A3_nh%E1%BA%A1c_cung_%C4%91%C3%ACnh_Hu%E1%BA%BF
-- Image   : File:Nhã nhạc cung đình Huế.JPG (Public domain, Author: Lưu Ly ( thảo luận ))
--           File page: https://commons.wikimedia.org/wiki/File:Nh%C3%A3_nh%E1%BA%A1c_cung_%C4%91%C3%ACnh_Hu%E1%BA%BF.JPG
--           Direct   : https://upload.wikimedia.org/wikipedia/commons/thumb/8/80/Nh%C3%A3_nh%E1%BA%A1c_cung_%C4%91%C3%ACnh_Hu%E1%BA%BF.JPG/1280px-Nh%C3%A3_nh%E1%BA%A1c_cung_%C4%91%C3%ACnh_Hu%E1%BA%BF.JPG
-- ----------------------------------------------------------------------------
INSERT INTO culture_articles (
    id, title, title_vi, title_en,
    subtitle, subtitle_vi, subtitle_en,
    summary, summary_vi, summary_en,
    content, content_vi, content_en,
    category_id, category_name,
    region, destination, destination_id,
    author, author_role, author_role_vi, author_role_en,
    read_time, read_time_vi, read_time_en,
    cover_image, recommended_level, topic,
    status, is_featured, views, published_at,
    useful_phrases, related_article_ids
)
VALUES (
    'nha-nhac-cung-dinh-hue',
    'Nhã nhạc cung đình Huế: Thanh âm lễ nhạc triều Nguyễn được UNESCO vinh danh',
    'Nhã nhạc cung đình Huế: Thanh âm lễ nhạc triều Nguyễn được UNESCO vinh danh',
    'Nha Nhac of Hue Royal Court: Imperial Ceremonial Music Recognized by UNESCO',
    'Từ nghi lễ thiết triều trang nghiêm dưới vương triều Nguyễn đến không gian biểu diễn sống động tại Duyệt Thị Đường.',
    'Từ nghi lễ thiết triều trang nghiêm dưới vương triều Nguyễn đến không gian biểu diễn sống động tại Duyệt Thị Đường.',
    'From grand Nguyen Dynasty state ceremonies to living conservation inside the historic Duyet Thi Duong Royal Theatre.',
    'Khám phá Nhã nhạc Việt Nam (âm nhạc cung đình Huế) — di sản văn hóa phi vật thể đầu tiên của Việt Nam được UNESCO ghi danh năm 2003: vai trò trong đại lễ triều Nguyễn, sự phối hợp giữa Đại nhạc và Tiểu nhạc, các nhạc cụ tiêu biểu và cách thưởng thức trang trọng tại Hoàng thành Huế ngày nay.',
    'Khám phá Nhã nhạc Việt Nam (âm nhạc cung đình Huế) — di sản văn hóa phi vật thể đầu tiên của Việt Nam được UNESCO ghi danh năm 2003: vai trò trong đại lễ triều Nguyễn, sự phối hợp giữa Đại nhạc và Tiểu nhạc, các nhạc cụ tiêu biểu và cách thưởng thức trang trọng tại Hoàng thành Huế ngày nay.',
    'Explore Nha Nhac (Vietnamese court music of Hue), proclaimed by UNESCO in 2003: its ceremonial role under the Nguyen Dynasty, the distinction between Dai Nhac and Tieu Nhac ensembles, traditional instruments, and contemporary performances at Duyet Thi Duong.',
    '## Nguồn gốc và bối cảnh văn hóa

Nhã nhạc — theo nghĩa chữ Hán Việt là "âm nhạc tao nhã, chuẩn mực" — là thể loại âm nhạc chính thống gắn liền với các nghi lễ quốc gia và sinh hoạt hoàng cung Việt Nam qua nhiều triều đại phong kiến, phát triển đến độ hoàn chỉnh, quy củ nhất dưới triều Nguyễn (1802–1945) tại kinh đô Phú Xuân – Huế. Năm 2003, Nhã nhạc cung đình Huế trở thành di sản văn hóa phi vật thể đầu tiên của Việt Nam được UNESCO công nhận là Kiệt tác truyền khẩu và phi vật thể của nhân loại (sau đó ghi danh vào Danh sách đại diện năm 2008).

Dưới thời các vua triều Nguyễn, Nhã nhạc không phải âm nhạc giải trí đơn thuần mà là biểu tượng của sự hòa hợp giữa trời đất và trật tự vương triều, vang lên trong các đại lễ trọng thể như lễ tế đàn Nam Giao, lễ đăng quang, lễ Vạn Thọ (mừng thọ nhà vua), lễ thiết triều tại điện Thái Hòa và các buổi đón tiếp sứ thần.

## Đặc trưng văn hóa địa phương

Hệ thống dàn nhạc cung đình Huế được tổ chức chặt chẽ theo từng không gian nghi lễ, tiêu biểu nhất là hai biên chế **Đại nhạc** và **Tiểu nhạc**. Đại nhạc mang âm hưởng hùng tráng, uy nghiêm phục vụ nghi lễ ngoài trời hoặc rước ngự đạo, nổi bật với tiếng kèn bầu (kèn bóp) lảnh lót hòa cùng trống chiến, trống bồng, chiêng, chũm chọe và mõ sừng trâu.

Ngược lại, Tiểu nhạc mang sắc thái thanh tao, thâm trầm biểu diễn trong điện đường hoặc yến tiệc cung đình với các nhạc cụ dây và gõ tinh tế như đàn tỳ bà, đàn nguyệt (đàn kìm), đàn nhị, đàn tam, sáo trúc, sinh tiền và tam âm la (bộ ba thanh la đồng nhỏ). Nhiều bản nhạc khí kinh điển như "Mười bài ngự" (Phẩm tuyết, Nguyên tiêu, Hồ quảng, Liên hoàn, Bình bán, Tây mai, Kim tiền, Xuân phong, Long hổ, Tẩu mã) kết hợp cùng các điệu múa cung đình như múa Lục cúng hoa đăng hay múa Lân mẫu xuất lân nhi tạo nên tổng thể nghệ thuật vừa bác học vừa giàu mỹ cảm phương Đông.

## Trải nghiệm thực tế tại Huế

Ngày nay, Trung tâm Bảo tồn Di tích Cố đô Huế và Nhà hát Nghệ thuật Truyền thống Cung đình Huế vẫn duy trì nghiên cứu, truyền dạy và biểu diễn định kỳ Nhã nhạc ngay tại **Duyệt Thị Đường** — nhà hát cổ nhất còn tồn tại ở Việt Nam nằm bên trong Tử Cấm Thành Huế, được xây dựng từ thời vua Minh Mạng.

Ngồi trong không gian gỗ son cổ kính của Duyệt Thị Đường, người học tiếng Việt và du khách quốc tế có thể quan sát cận cảnh trang phục áo tấc, mão cánh chuồn của các nhạc công, lắng nghe sự đối đáp tinh vi giữa tiếng đàn tỳ bà với nhịp phách gỗ và tham quan phòng trưng bày nhạc cụ, mặt nạ tuồng cung đình ngay bên hành lang nhà hát.

## Văn hóa giao tiếp và ứng xử

Thưởng thức Nhã nhạc cung đình tại Hoàng thành Huế là trải nghiệm văn hóa bác học đòi hỏi thái độ trang trọng. Trước khi buổi diễn bắt đầu tại Duyệt Thị Đường, du khách nên chuyển điện thoại sang chế độ im lặng, hạn chế trò chuyện riêng hoặc đi lại trước sân khấu, và kiểm tra quy định về đèn flash khi quay phim, chụp ảnh.

Khi trao đổi cùng hướng dẫn viên hoặc nghệ sĩ sau buổi diễn ở trình độ B2, sử dụng các từ ngữ trân trọng như "di sản", "biên chế dàn nhạc", "nghệ nhân truyền dạy" giúp cuộc trò chuyện vừa sâu sắc vừa đúng tinh thần văn hóa cố đô.

## Mẫu câu giao tiếp thực tế

• **Chị ơi, dưới triều Nguyễn thì Nhã nhạc cung đình thường được biểu diễn trong những nghi lễ trọng đại nào ạ?** — *Excuse me, under the Nguyen Dynasty, during which major state ceremonies was Nha Nhac royal music performed?*
• **Dàn Đại nhạc và dàn Tiểu nhạc khác nhau như thế nào về nhạc cụ và không gian diễn xướng vậy chị?** — *How do the Dai Nhac and Tieu Nhac ensembles differ in instruments and performance spaces?*
• **Du khách muốn xem biểu diễn Nhã nhạc trực tiếp tại nhà hát Duyệt Thị Đường thì cần lưu ý những quy định gì ạ?** — *What etiquette rules should visitors keep in mind when attending a live Nha Nhac performance at Duyet Thi Duong Theatre?*
• **Hiện nay các nghệ nhân ở Huế đang truyền dạy Nhã nhạc cho thế hệ nhạc công trẻ theo hình thức nào ạ?** — *How are master artisans in Hue currently passing Nha Nhac down to younger generations of musicians?*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy bước vào kịch bản luyện nói AI trình độ B2 **Trò chuyện với hướng dẫn viên về Nhã nhạc cung đình Huế** để thảo luận sâu về lịch sử triều Nguyễn, sự khác nhau giữa Đại nhạc và Tiểu nhạc, các nhạc cụ tiêu biểu tại Duyệt Thị Đường và công tác truyền dạy cho nghệ sĩ trẻ.

---

*Ảnh: [Lưu Ly](https://commons.wikimedia.org/wiki/File:Nh%C3%A3_nh%E1%BA%A1c_cung_%C4%91%C3%ACnh_Hu%E1%BA%BF.JPG) · Public domain.*',
    '## Nguồn gốc và bối cảnh văn hóa

Nhã nhạc — theo nghĩa chữ Hán Việt là "âm nhạc tao nhã, chuẩn mực" — là thể loại âm nhạc chính thống gắn liền với các nghi lễ quốc gia và sinh hoạt hoàng cung Việt Nam qua nhiều triều đại phong kiến, phát triển đến độ hoàn chỉnh, quy củ nhất dưới triều Nguyễn (1802–1945) tại kinh đô Phú Xuân – Huế. Năm 2003, Nhã nhạc cung đình Huế trở thành di sản văn hóa phi vật thể đầu tiên của Việt Nam được UNESCO công nhận là Kiệt tác truyền khẩu và phi vật thể của nhân loại (sau đó ghi danh vào Danh sách đại diện năm 2008).

Dưới thời các vua triều Nguyễn, Nhã nhạc không phải âm nhạc giải trí đơn thuần mà là biểu tượng của sự hòa hợp giữa trời đất và trật tự vương triều, vang lên trong các đại lễ trọng thể như lễ tế đàn Nam Giao, lễ đăng quang, lễ Vạn Thọ (mừng thọ nhà vua), lễ thiết triều tại điện Thái Hòa và các buổi đón tiếp sứ thần.

## Đặc trưng văn hóa địa phương

Hệ thống dàn nhạc cung đình Huế được tổ chức chặt chẽ theo từng không gian nghi lễ, tiêu biểu nhất là hai biên chế **Đại nhạc** và **Tiểu nhạc**. Đại nhạc mang âm hưởng hùng tráng, uy nghiêm phục vụ nghi lễ ngoài trời hoặc rước ngự đạo, nổi bật với tiếng kèn bầu (kèn bóp) lảnh lót hòa cùng trống chiến, trống bồng, chiêng, chũm chọe và mõ sừng trâu.

Ngược lại, Tiểu nhạc mang sắc thái thanh tao, thâm trầm biểu diễn trong điện đường hoặc yến tiệc cung đình với các nhạc cụ dây và gõ tinh tế như đàn tỳ bà, đàn nguyệt (đàn kìm), đàn nhị, đàn tam, sáo trúc, sinh tiền và tam âm la (bộ ba thanh la đồng nhỏ). Nhiều bản nhạc khí kinh điển như "Mười bài ngự" (Phẩm tuyết, Nguyên tiêu, Hồ quảng, Liên hoàn, Bình bán, Tây mai, Kim tiền, Xuân phong, Long hổ, Tẩu mã) kết hợp cùng các điệu múa cung đình như múa Lục cúng hoa đăng hay múa Lân mẫu xuất lân nhi tạo nên tổng thể nghệ thuật vừa bác học vừa giàu mỹ cảm phương Đông.

## Trải nghiệm thực tế tại Huế

Ngày nay, Trung tâm Bảo tồn Di tích Cố đô Huế và Nhà hát Nghệ thuật Truyền thống Cung đình Huế vẫn duy trì nghiên cứu, truyền dạy và biểu diễn định kỳ Nhã nhạc ngay tại **Duyệt Thị Đường** — nhà hát cổ nhất còn tồn tại ở Việt Nam nằm bên trong Tử Cấm Thành Huế, được xây dựng từ thời vua Minh Mạng.

Ngồi trong không gian gỗ son cổ kính của Duyệt Thị Đường, người học tiếng Việt và du khách quốc tế có thể quan sát cận cảnh trang phục áo tấc, mão cánh chuồn của các nhạc công, lắng nghe sự đối đáp tinh vi giữa tiếng đàn tỳ bà với nhịp phách gỗ và tham quan phòng trưng bày nhạc cụ, mặt nạ tuồng cung đình ngay bên hành lang nhà hát.

## Văn hóa giao tiếp và ứng xử

Thưởng thức Nhã nhạc cung đình tại Hoàng thành Huế là trải nghiệm văn hóa bác học đòi hỏi thái độ trang trọng. Trước khi buổi diễn bắt đầu tại Duyệt Thị Đường, du khách nên chuyển điện thoại sang chế độ im lặng, hạn chế trò chuyện riêng hoặc đi lại trước sân khấu, và kiểm tra quy định về đèn flash khi quay phim, chụp ảnh.

Khi trao đổi cùng hướng dẫn viên hoặc nghệ sĩ sau buổi diễn ở trình độ B2, sử dụng các từ ngữ trân trọng như "di sản", "biên chế dàn nhạc", "nghệ nhân truyền dạy" giúp cuộc trò chuyện vừa sâu sắc vừa đúng tinh thần văn hóa cố đô.

## Mẫu câu giao tiếp thực tế

• **Chị ơi, dưới triều Nguyễn thì Nhã nhạc cung đình thường được biểu diễn trong những nghi lễ trọng đại nào ạ?** — *Excuse me, under the Nguyen Dynasty, during which major state ceremonies was Nha Nhac royal music performed?*
• **Dàn Đại nhạc và dàn Tiểu nhạc khác nhau như thế nào về nhạc cụ và không gian diễn xướng vậy chị?** — *How do the Dai Nhac and Tieu Nhac ensembles differ in instruments and performance spaces?*
• **Du khách muốn xem biểu diễn Nhã nhạc trực tiếp tại nhà hát Duyệt Thị Đường thì cần lưu ý những quy định gì ạ?** — *What etiquette rules should visitors keep in mind when attending a live Nha Nhac performance at Duyet Thi Duong Theatre?*
• **Hiện nay các nghệ nhân ở Huế đang truyền dạy Nhã nhạc cho thế hệ nhạc công trẻ theo hình thức nào ạ?** — *How are master artisans in Hue currently passing Nha Nhac down to younger generations of musicians?*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy bước vào kịch bản luyện nói AI trình độ B2 **Trò chuyện với hướng dẫn viên về Nhã nhạc cung đình Huế** để thảo luận sâu về lịch sử triều Nguyễn, sự khác nhau giữa Đại nhạc và Tiểu nhạc, các nhạc cụ tiêu biểu tại Duyệt Thị Đường và công tác truyền dạy cho nghệ sĩ trẻ.

---

*Ảnh: [Lưu Ly](https://commons.wikimedia.org/wiki/File:Nh%C3%A3_nh%E1%BA%A1c_cung_%C4%91%C3%ACnh_Hu%E1%BA%BF.JPG) · Public domain.*',
    '## Cultural Origins and Context

Nha Nhac—literally meaning "elegant, canonical music"—served as the official ceremonial court music of Vietnam''s monarchies across centuries and reached its highest codification under the Nguyen Dynasty (1802–1945) in the imperial capital of Hue. In 2003, Nha Nhac of Hue became Vietnam''s very first heritage element proclaimed by UNESCO as a Masterpiece of the Oral and Intangible Heritage of Humanity (inscribed on the Representative List in 2008).

Within the Nguyen court, Nha Nhac was far more than royal entertainment: it embodied cosmic harmony and dynastic order, resounding across solemn state rituals including the Nam Giao Heaven-and-Earth Sacrifice, coronations, royal longevity celebrations (Le Van Tho), grand audiences at Thai Hoa Palace, and diplomatic receptions.

## Distinct Local Characteristics

Hue''s imperial ensembles were organized carefully according to ritual setting, most notably into **Dai Nhac** (Grand Music) and **Tieu Nhac** (Chamber Court Music). Dai Nhac delivers a majestic, resonant sound suited to open-air processions and courtyard ceremonies, led by the piercing double-reed ken bau oboe alongside barrel war drums (trong chien), gongs, cymbals, and buffalo-horn clappers.

By contrast, Tieu Nhac creates a refined, chamber-like texture inside palace halls and royal banquets using plucked and bowed strings and delicate percussion: the pear-shaped lute (dan ty ba), moon lute (dan nguyet), two-string fiddle (dan nhi), bamboo flute, coin clapper, and three-gong chime frame (tam am la). Classic instrumental suites such as the "Ten Royal Pieces" (Muoi bai ngu) and court dances like the Six-Offering Lantern Dance (Luc cung hoa dang) unite rigorous musical structure with visual grace.

## Real-Life Experiences in Hue

Today, the Hue Monuments Conservation Center and the Hue Royal Traditional Art Theatre sustain systematic research, apprenticeship, and live performances inside **Duyet Thi Duong**—Vietnam''s oldest surviving royal theatre, built under Emperor Minh Mang inside the Imperial Citadel.

Seated beneath Duyet Thi Duong''s crimson-and-gold timber pillars, visitors observe musicians attired in traditional court tunics up close, hear the subtle dialogue between silk-and-nylon lutes and wooden clappers, and inspect historical instruments and royal opera masks displayed along the theatre gallery.

## Communication Etiquette and Addressing

Attending a Nha Nhac performance inside the Hue Imperial Citadel calls for attentive theatre etiquette. Silence mobile phones before the ensemble begins, avoid speaking or walking across the viewing aisle mid-piece, and respect rules prohibiting flash photography.

For B2 learners conversing with heritage guides or performers afterward, using precise cultural terms—such as ceremonial context, ensemble instrumentation, and intergenerational conservation—creates rewarding, respectful dialogue.

## Practical Conversational Sentences

• **Chị ơi, dưới triều Nguyễn thì Nhã nhạc cung đình thường được biểu diễn trong những nghi lễ trọng đại nào ạ?** — *Excuse me, under the Nguyen Dynasty, during which major state ceremonies was Nha Nhac royal music performed?*
• **Dàn Đại nhạc và dàn Tiểu nhạc khác nhau như thế nào về nhạc cụ và không gian diễn xướng vậy chị?** — *How do the Dai Nhac and Tieu Nhac ensembles differ in instruments and performance spaces?*
• **Du khách muốn xem biểu diễn Nhã nhạc trực tiếp tại nhà hát Duyệt Thị Đường thì cần lưu ý những quy định gì ạ?** — *What etiquette rules should visitors keep in mind when attending a live Nha Nhac performance at Duyet Thi Duong Theatre?*
• **Hiện nay các nghệ nhân ở Huế đang truyền dạy Nhã nhạc cho thế hệ nhạc công trẻ theo hình thức nào ạ?** — *How are master artisans in Hue currently passing Nha Nhac down to younger generations of musicians?*

## Practice with the AI Roleplay Scenario

Engage in an upper-intermediate B2 cultural discussion in the AI roleplay scenario **Discussing Hue Royal Court Music (Nha Nhac) with a Heritage Guide**, exploring Nguyen Dynasty ceremonies, Dai Nhac versus Tieu Nhac instruments, Duyet Thi Duong performances, and UNESCO preservation efforts.

---

*Image: [Lưu Ly](https://commons.wikimedia.org/wiki/File:Nh%C3%A3_nh%E1%BA%A1c_cung_%C4%91%C3%ACnh_Hu%E1%BA%BF.JPG) · Public domain.*',
    'art',
    'Nghệ thuật & Di sản',
    'Miền Trung',
    'Huế',
    'hue',
    'Ban biên tập HolaVietnamese',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Culture & Language Editorial Team',
    '9 phút đọc',
    '9 phút đọc',
    '9 min read',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/8/80/Nh%C3%A3_nh%E1%BA%A1c_cung_%C4%91%C3%ACnh_Hu%E1%BA%BF.JPG/1280px-Nh%C3%A3_nh%E1%BA%A1c_cung_%C4%91%C3%ACnh_Hu%E1%BA%BF.JPG',
    'B2',
    'heritage',
    'PUBLISHED',
    1,
    0,
    CURRENT_TIMESTAMP(6),
    '[{"word":"Nhã nhạc cung đình","pronunciation":"","meaning":"royal court ceremonial music","context":"Thể loại âm nhạc lễ nghi chính thống triều Nguyễn được UNESCO ghi danh năm 2003."},{"word":"di sản văn hóa phi vật thể","pronunciation":"","meaning":"intangible cultural heritage","context":"Giá trị nghệ thuật, tri thức và tập quán được lưu truyền qua con người."},{"word":"Đại nhạc / Tiểu nhạc","pronunciation":"","meaning":"Grand Music / Chamber Court Music ensembles","context":"Hai biên chế dàn nhạc tiêu biểu phục vụ đại lễ ngoài trời và yến tiệc trong điện."},{"word":"kèn bầu","pronunciation":"","meaning":"traditional Vietnamese double-reed oboe","context":"Nhạc cụ hơi chủ đạo tạo âm sắc uy nghiêm trong dàn Đại nhạc Huế."},{"word":"đàn tỳ bà / đàn nguyệt","pronunciation":"","meaning":"pear-shaped lute / moon-shaped lute","context":"Hai nhạc cụ dây gảy thanh tao giữ vai trò quan trọng trong dàn Tiểu nhạc."},{"word":"Duyệt Thị Đường","pronunciation":"","meaning":"Duyet Thi Duong Royal Theatre","context":"Nhà hát cổ thời Minh Mạng trong Hoàng thành Huế, nơi biểu diễn Nhã nhạc ngày nay."},{"word":"nghi lễ triều đình","pronunciation":"","meaning":"imperial court ceremony / state ritual","context":"Các đại lễ như tế Nam Giao, thiết triều điện Thái Hòa, lễ Vạn Thọ."},{"word":"Mười bài ngự","pronunciation":"","meaning":"the Ten Royal Instrumental Pieces","context":"Hệ thống mười bản nhạc khí cung đình kinh điển của dàn Tiểu nhạc Huế."},{"word":"nhạc công","pronunciation":"","meaning":"traditional ensemble musician","context":"Người nghệ sĩ biểu diễn các nhạc cụ cung đình trên sân khấu."},{"word":"bảo tồn và truyền dạy","pronunciation":"","meaning":"conservation and apprenticeship transmission","context":"Công tác gìn giữ kỹ thuật diễn tấu chuẩn mực cho thế hệ kế cận."}]',
    '["van-hoa-am-thuc-hue"]'
)
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    title_vi = VALUES(title_vi),
    title_en = VALUES(title_en),
    subtitle = VALUES(subtitle),
    subtitle_vi = VALUES(subtitle_vi),
    subtitle_en = VALUES(subtitle_en),
    summary = VALUES(summary),
    summary_vi = VALUES(summary_vi),
    summary_en = VALUES(summary_en),
    content = VALUES(content),
    content_vi = VALUES(content_vi),
    content_en = VALUES(content_en),
    category_id = VALUES(category_id),
    category_name = VALUES(category_name),
    region = VALUES(region),
    destination = VALUES(destination),
    destination_id = VALUES(destination_id),
    author = VALUES(author),
    author_role = VALUES(author_role),
    author_role_vi = VALUES(author_role_vi),
    author_role_en = VALUES(author_role_en),
    read_time = VALUES(read_time),
    read_time_vi = VALUES(read_time_vi),
    read_time_en = VALUES(read_time_en),
    cover_image = VALUES(cover_image),
    recommended_level = VALUES(recommended_level),
    topic = VALUES(topic),
    status = CASE WHEN status IN ('ARCHIVED', 'IN_REVIEW') THEN status ELSE VALUES(status) END,
    is_featured = VALUES(is_featured),
    published_at = COALESCE(published_at, VALUES(published_at)),
    useful_phrases = VALUES(useful_phrases),
    related_article_ids = VALUES(related_article_ids);

-- ----------------------------------------------------------------------------
-- Article : van-hoa-am-thuc-hue (NEW)
-- Dest    : Huế [slug: hue, filter: hue]
-- Words   : VI=940 words | EN=727 words | Phrases=10
-- Sources : https://vietnam.travel/place-to-go/north-central-coast/hue/ | https://dsvh.gov.vn/ | https://vi.wikipedia.org/wiki/B%C3%BAn_b%C3%B2_Hu%E1%BA%BF
-- Image   : File:Bun Bo Hue 1.jpg (CC BY 2.0, Author: SauceSupreme)
--           File page: https://commons.wikimedia.org/wiki/File:Bun_Bo_Hue_1.jpg
--           Direct   : https://upload.wikimedia.org/wikipedia/commons/thumb/f/fa/Bun_Bo_Hue_1.jpg/1280px-Bun_Bo_Hue_1.jpg
-- ----------------------------------------------------------------------------
INSERT INTO culture_articles (
    id, title, title_vi, title_en,
    subtitle, subtitle_vi, subtitle_en,
    summary, summary_vi, summary_en,
    content, content_vi, content_en,
    category_id, category_name,
    region, destination, destination_id,
    author, author_role, author_role_vi, author_role_en,
    read_time, read_time_vi, read_time_en,
    cover_image, recommended_level, topic,
    status, is_featured, views, published_at,
    useful_phrases, related_article_ids
)
VALUES (
    'van-hoa-am-thuc-hue',
    'Văn hóa ẩm thực Huế: Từ tô bún bò thơm hương sả ruốc đến những chén bánh tinh tế',
    'Văn hóa ẩm thực Huế: Từ tô bún bò thơm hương sả ruốc đến những chén bánh tinh tế',
    'Hue Culinary Culture: Lemongrass Beef Noodle Soup and Delicate Steamed Rice Cakes',
    'Triết lý ăn bằng cả thị giác lẫn vị giác, nơi ẩm thực cung đình và quà bánh dân gian giao thoa bên dòng sông Hương.',
    'Triết lý ăn bằng cả thị giác lẫn vị giác, nơi ẩm thực cung đình và quà bánh dân gian giao thoa bên dòng sông Hương.',
    'Where imperial artistry meets everyday street delicacies, uniting fragrant broth, dainty rice cakes, and gentle Hue speech.',
    'Khám phá tinh hoa ẩm thực cố đô Huế qua tô bún bò Huế đậm vị sả và mắm ruốc, các món bánh bèo chén, bánh nậm, bánh bột lọc nhỏ nhắn, sự khác biệt và giao thoa giữa ẩm thực cung đình với ẩm thực dân gian, cùng từ vựng gọi món, dặn độ cay tự nhiên tại quán Huế.',
    'Khám phá tinh hoa ẩm thực cố đô Huế qua tô bún bò Huế đậm vị sả và mắm ruốc, các món bánh bèo chén, bánh nậm, bánh bột lọc nhỏ nhắn, sự khác biệt và giao thoa giữa ẩm thực cung đình với ẩm thực dân gian, cùng từ vựng gọi món, dặn độ cay tự nhiên tại quán Huế.',
    'Explore Hue’s celebrated culinary heritage through bun bo Hue simmered with lemongrass and shrimp paste, petite banh beo, banh nam, and banh bot loc rice cakes, royal versus folk dining traditions, and friendly Hue ordering expressions.',
    '## Nguồn gốc và bối cảnh văn hóa

Từng là kinh đô của các chúa Nguyễn ở Đàng Trong và vương triều Nguyễn suốt hơn một thế kỷ, vùng đất Thuận Hóa – Phú Xuân (Huế) hội tụ sản vật sông Hương, núi Ngự, hệ đầm phá Tam Giang – Cầu Hai cùng bàn tay khéo léo của các nghệ nhân bếp ngự thiện và người phụ nữ nội trợ kinh kỳ. Từ bối cảnh lịch sử ấy, ẩm thực Huế phát triển thành hai mạch nguồn bổ sung cho nhau: **ẩm thực cung đình** cầu kỳ về tuyển chọn nguyên liệu, tỉa hoa trang trí, dọn thành nhiều món nhỏ thanh cảnh và **ẩm thực dân gian** mộc mạc, đậm đà từ các gánh hàng rong, chợ Đông Ba đến những quán nhỏ trong hẻm.

Dù ở bàn tiệc sang trọng hay quán vỉa hè, người Huế đều giữ quan niệm thưởng thức món ăn bằng cả mắt nhìn, hương thơm và sự hài hòa âm dương – ngũ vị, ưu tiên khẩu phần vừa vặn để người ăn cảm thấy thòm thèm, thanh nhã chứ không quá no nặng.

## Đặc trưng văn hóa địa phương

Nhắc đến món nước tiêu biểu của cố đô là nhắc tới **bún bò Huế** (người Huế tại chỗ thường gọi giản dị là "bún bò" hoặc "bún bò giò heo"). Khác hẳn với nước dùng phở Bắc thơm mùi quế hồi, linh hồn của nồi nước bún bò Huế là xương bò, giò heo ninh kỹ hòa cùng cây sả đập dập và chút **mắm ruốc Huế** lắng trong, điểm màu cam đỏ ấm áp từ dầu điều và sa tế ớt chưng, ăn kèm rau sống thái nhỏ, bắp chuối bào giòn.

Song hành với bún bò là thế giới các loại bánh Huế dân dã nhưng chăm chút tỉ mỉ: **bánh bèo** đổ trong từng chiếc chén sành nhỏ xíu rắc tôm chấy vàng cam, tóp mỡ giòn và mỡ hành; **bánh nậm** bột gạo tráng mỏng gói phẳng trong lá dong hoặc lá chuối thanh nhẹ dễ tiêu; và **bánh bột lọc** trong suốt bọc con tôm sông rim thịt ba chỉ đậm đà. Mỗi loại bánh đều có chén nước mắm pha hơi ngọt dịu, ấm nóng cùng lát ớt xanh thái khoanh riêng biệt.

## Trải nghiệm thực tế tại Huế

Ghé một quán đặc sản Huế vào buổi sáng hoặc xế chiều, du khách sẽ ấn tượng với khung cảnh chồng mười, mười lăm chén bánh bèo nhỏ đặt trên mâm tròn và tiếng hỏi thăm nhẹ nhàng mang âm hưởng giọng Huế đặc trưng với những từ như *"dạ"*, *"răng"* (sao), *"rứa"* (thế), *"mô"* (đâu).

Khi ăn bánh bèo chén, người địa phương thường chan một thìa nhỏ nước mắm trực tiếp vào từng chén rồi dùng chiếc muỗng nhỏ (hoặc que tre dẹt truyền thống) xoay nhẹ quanh viền chén để thưởng thức trọn vẹn miếng bánh mềm mịn.

## Văn hóa giao tiếp và ứng xử

Món ăn Huế truyền thống có vị cay nồng rất đặc trưng từ ớt tươi và sa tế sả ớt. Nếu chưa quen ăn cay, bạn nên dặn chủ quán ngay từ lúc gọi món: *"O ơi / Chị ơi, cho em tô bún bò ít cay thôi nhé ạ"* (tại Huế, từ **"o"** thường dùng thân mật để gọi cô, dì bên nội hoặc cô bán hàng trạc tuổi trung niên).

Vì các món bánh Huế được dọn theo khay nhiều chén nhỏ hoặc theo đĩa, bạn hãy hỏi rõ một phần có bao nhiêu chén/cái để gọi vừa sức ăn của nhóm, tránh bỏ phí thức ăn và luôn mở đầu hoặc đáp lời bằng tiếng "Dạ" nhẹ nhàng đúng nét lịch thiệp đất cố đô.

## Mẫu câu giao tiếp thực tế

• **O ơi, cho cháu một tô bún bò tái giò ít cay và một khay bánh bèo chén nhé ạ!** — *Auntie, please give me one bowl of mildly spicy beef-and-pork-hock bun bo and one tray of banh beo saucers!*
• **Một dĩa bánh thập cẩm gồm bánh nậm và bánh bột lọc có mấy cái vậy o?** — *How many pieces come on a mixed plate of banh nam and banh bot loc, Auntie?*
• **Nước dùng bún bò ở quán mình thơm mùi sả với mắm ruốc Huế đậm đà quá ạ.** — *The bun bo broth at your shop has such a wonderful aroma of lemongrass and Hue shrimp paste.*
• **Dạ o tính tiền bàn cháu với ạ, bánh nậm mềm và dễ ăn lắm o ơi!** — *Could we have the bill for our table, Auntie? The banh nam was so soft and delicious!*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy luyện ngay cách gọi tô bún bò, khay bánh bèo – nậm – lọc, điều chỉnh độ cay và làm quen với cách xưng hô thân thiện xứ Huế trong kịch bản luyện nói AI **Gọi món tại quán đặc sản Huế** (trình độ A2).

---

*Ảnh: [SauceSupreme](https://commons.wikimedia.org/wiki/File:Bun_Bo_Hue_1.jpg) · [CC BY 2.0](https://creativecommons.org/licenses/by/2.0/).*',
    '## Nguồn gốc và bối cảnh văn hóa

Từng là kinh đô của các chúa Nguyễn ở Đàng Trong và vương triều Nguyễn suốt hơn một thế kỷ, vùng đất Thuận Hóa – Phú Xuân (Huế) hội tụ sản vật sông Hương, núi Ngự, hệ đầm phá Tam Giang – Cầu Hai cùng bàn tay khéo léo của các nghệ nhân bếp ngự thiện và người phụ nữ nội trợ kinh kỳ. Từ bối cảnh lịch sử ấy, ẩm thực Huế phát triển thành hai mạch nguồn bổ sung cho nhau: **ẩm thực cung đình** cầu kỳ về tuyển chọn nguyên liệu, tỉa hoa trang trí, dọn thành nhiều món nhỏ thanh cảnh và **ẩm thực dân gian** mộc mạc, đậm đà từ các gánh hàng rong, chợ Đông Ba đến những quán nhỏ trong hẻm.

Dù ở bàn tiệc sang trọng hay quán vỉa hè, người Huế đều giữ quan niệm thưởng thức món ăn bằng cả mắt nhìn, hương thơm và sự hài hòa âm dương – ngũ vị, ưu tiên khẩu phần vừa vặn để người ăn cảm thấy thòm thèm, thanh nhã chứ không quá no nặng.

## Đặc trưng văn hóa địa phương

Nhắc đến món nước tiêu biểu của cố đô là nhắc tới **bún bò Huế** (người Huế tại chỗ thường gọi giản dị là "bún bò" hoặc "bún bò giò heo"). Khác hẳn với nước dùng phở Bắc thơm mùi quế hồi, linh hồn của nồi nước bún bò Huế là xương bò, giò heo ninh kỹ hòa cùng cây sả đập dập và chút **mắm ruốc Huế** lắng trong, điểm màu cam đỏ ấm áp từ dầu điều và sa tế ớt chưng, ăn kèm rau sống thái nhỏ, bắp chuối bào giòn.

Song hành với bún bò là thế giới các loại bánh Huế dân dã nhưng chăm chút tỉ mỉ: **bánh bèo** đổ trong từng chiếc chén sành nhỏ xíu rắc tôm chấy vàng cam, tóp mỡ giòn và mỡ hành; **bánh nậm** bột gạo tráng mỏng gói phẳng trong lá dong hoặc lá chuối thanh nhẹ dễ tiêu; và **bánh bột lọc** trong suốt bọc con tôm sông rim thịt ba chỉ đậm đà. Mỗi loại bánh đều có chén nước mắm pha hơi ngọt dịu, ấm nóng cùng lát ớt xanh thái khoanh riêng biệt.

## Trải nghiệm thực tế tại Huế

Ghé một quán đặc sản Huế vào buổi sáng hoặc xế chiều, du khách sẽ ấn tượng với khung cảnh chồng mười, mười lăm chén bánh bèo nhỏ đặt trên mâm tròn và tiếng hỏi thăm nhẹ nhàng mang âm hưởng giọng Huế đặc trưng với những từ như *"dạ"*, *"răng"* (sao), *"rứa"* (thế), *"mô"* (đâu).

Khi ăn bánh bèo chén, người địa phương thường chan một thìa nhỏ nước mắm trực tiếp vào từng chén rồi dùng chiếc muỗng nhỏ (hoặc que tre dẹt truyền thống) xoay nhẹ quanh viền chén để thưởng thức trọn vẹn miếng bánh mềm mịn.

## Văn hóa giao tiếp và ứng xử

Món ăn Huế truyền thống có vị cay nồng rất đặc trưng từ ớt tươi và sa tế sả ớt. Nếu chưa quen ăn cay, bạn nên dặn chủ quán ngay từ lúc gọi món: *"O ơi / Chị ơi, cho em tô bún bò ít cay thôi nhé ạ"* (tại Huế, từ **"o"** thường dùng thân mật để gọi cô, dì bên nội hoặc cô bán hàng trạc tuổi trung niên).

Vì các món bánh Huế được dọn theo khay nhiều chén nhỏ hoặc theo đĩa, bạn hãy hỏi rõ một phần có bao nhiêu chén/cái để gọi vừa sức ăn của nhóm, tránh bỏ phí thức ăn và luôn mở đầu hoặc đáp lời bằng tiếng "Dạ" nhẹ nhàng đúng nét lịch thiệp đất cố đô.

## Mẫu câu giao tiếp thực tế

• **O ơi, cho cháu một tô bún bò tái giò ít cay và một khay bánh bèo chén nhé ạ!** — *Auntie, please give me one bowl of mildly spicy beef-and-pork-hock bun bo and one tray of banh beo saucers!*
• **Một dĩa bánh thập cẩm gồm bánh nậm và bánh bột lọc có mấy cái vậy o?** — *How many pieces come on a mixed plate of banh nam and banh bot loc, Auntie?*
• **Nước dùng bún bò ở quán mình thơm mùi sả với mắm ruốc Huế đậm đà quá ạ.** — *The bun bo broth at your shop has such a wonderful aroma of lemongrass and Hue shrimp paste.*
• **Dạ o tính tiền bàn cháu với ạ, bánh nậm mềm và dễ ăn lắm o ơi!** — *Could we have the bill for our table, Auntie? The banh nam was so soft and delicious!*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy luyện ngay cách gọi tô bún bò, khay bánh bèo – nậm – lọc, điều chỉnh độ cay và làm quen với cách xưng hô thân thiện xứ Huế trong kịch bản luyện nói AI **Gọi món tại quán đặc sản Huế** (trình độ A2).

---

*Ảnh: [SauceSupreme](https://commons.wikimedia.org/wiki/File:Bun_Bo_Hue_1.jpg) · [CC BY 2.0](https://creativecommons.org/licenses/by/2.0/).*',
    '## Cultural Origins and Context

As the former seat of the Nguyen Lords and later the imperial capital of the Nguyen Dynasty for over a century, Hue drew together abundant ingredients from the Perfume River, surrounding hills, and the vast Tam Giang – Cau Hai lagoon system alongside refined culinary craftsmanship. Out of this heritage grew two intertwined streams: **imperial court cuisine (am thuc cung dinh)**—celebrated for meticulous ingredient selection, vegetable carving, and multi-course miniature presentation—and **folk cuisine (am thuc dan gian)** thriving in market stalls at Dong Ba and quiet garden-lane eateries.

Across both royal banquets and modest street shops, Hue dining shares a clear aesthetic philosophy: people "eat first with the eyes," favoring petite, balanced portions that harmonize fragrance, color, and flavor rather than overwhelming the palate.

## Distinct Local Characteristics

Hue''s iconic noodle soup is **bun bo Hue** (often called simply "bun bo" by locals). Distinct from cinnamon-and-star-anise Northern pho, authentic Hue beef noodle broth gets its unmistakable depth from beef shanks and pork knuckles simmered with bruised lemongrass stalks and clarified **Hue fermented shrimp paste (mam ruoc)**, topped with aromatic chili-annatto oil and served beside shredded banana blossom and fresh herbs.

Equally beloved are Hue''s artisanal savoury rice cakes: **banh beo chen** steamed in tiny porcelain saucers topped with fluffy dried-shrimp floss, scallions, and crispy pork cracklings; rectangular **banh nam** steamed flat inside fragrant dong or banana leaves; and translucent, chewy tapioca **banh bot loc** encasing caramelized river shrimp and pork belly. Each cake arrives with its own delicately warmed sweet-savoury chili fish sauce.

## Real-Life Experiences in Hue

Stepping into a neighborhood specialty shop in Hue in the morning or mid-afternoon, visitors are greeted by trays stacked with ten or fifteen miniature banh beo saucers and soft-spoken Central Vietnamese hospitality peppered with endearing local words like *"da"* (polite yes), *"rang"* (why/how), *"rua"* (so/like that), and *"mo"* (where).

To eat banh beo like a Hue local, spoon a little warm dipping sauce straight into each saucer and scoop gently around the rim so rice cake, shrimp floss, and scallion oil blend in one bite.

## Communication Etiquette and Addressing

Traditional Hue dishes carry bold chili heat. Travelers sensitive to spice should mention their preference right when ordering: *"O oi / Chi oi, cho em to bun bo it cay thoi nhe a"* (in Hue, **"o"** is a warm, respectful local form of address for a middle-aged auntie or female shopkeeper).

Because Hue rice cakes come in sets of small saucers or mixed platters, ask how many pieces are in one order so your table orders comfortably without waste, and preface replies with a gentle "Da" in keeping with Hue''s famously courteous conversational style.

## Practical Conversational Sentences

• **O ơi, cho cháu một tô bún bò tái giò ít cay và một khay bánh bèo chén nhé ạ!** — *Auntie, please give me one bowl of mildly spicy beef-and-pork-hock bun bo and one tray of banh beo saucers!*
• **Một dĩa bánh thập cẩm gồm bánh nậm và bánh bột lọc có mấy cái vậy o?** — *How many pieces come on a mixed plate of banh nam and banh bot loc, Auntie?*
• **Nước dùng bún bò ở quán mình thơm mùi sả với mắm ruốc Huế đậm đà quá ạ.** — *The bun bo broth at your shop has such a wonderful aroma of lemongrass and Hue shrimp paste.*
• **Dạ o tính tiền bàn cháu với ạ, bánh nậm mềm và dễ ăn lắm o ơi!** — *Could we have the bill for our table, Auntie? The banh nam was so soft and delicious!*

## Practice with the AI Roleplay Scenario

Put your Hue culinary vocabulary to work in the A2 AI roleplay scenario **Ordering at a Hue Specialty Eatery**, where you will order bun bo Hue and a sampler platter of banh beo, banh nam, and banh bot loc, customize spice levels, and ask for the check politely.

---

*Image: [SauceSupreme](https://commons.wikimedia.org/wiki/File:Bun_Bo_Hue_1.jpg) · [CC BY 2.0](https://creativecommons.org/licenses/by/2.0/).*',
    'culinary',
    'Ẩm thực',
    'Miền Trung',
    'Huế',
    'hue',
    'Ban biên tập HolaVietnamese',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Culture & Language Editorial Team',
    '9 phút đọc',
    '9 phút đọc',
    '9 min read',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/f/fa/Bun_Bo_Hue_1.jpg/1280px-Bun_Bo_Hue_1.jpg',
    'A2',
    'food',
    'PUBLISHED',
    1,
    0,
    CURRENT_TIMESTAMP(6),
    '[{"word":"bún bò Huế","pronunciation":"","meaning":"Hue lemongrass beef noodle soup","context":"Món bún trứ danh xứ Huế nấu từ xương bò, giò heo, sả tươi và mắm ruốc."},{"word":"mắm ruốc Huế","pronunciation":"","meaning":"Hue fermented krill / shrimp paste","context":"Gia vị truyền thống lắng lấy nước trong tạo vị ngọt hậu đặc trưng cho bún bò."},{"word":"bánh bèo chén","pronunciation":"","meaning":"steamed savoury rice cakes in small saucers","context":"Bánh bột gạo mềm đổ trong chén nhỏ, rắc tôm chấy, mỡ hành và tóp mỡ."},{"word":"bánh nậm","pronunciation":"","meaning":"flat banana-leaf steamed rice cake","context":"Bánh bột gạo mỏng nhân tôm thịt băm gói lá dong hoặc lá chuối thanh nhẹ."},{"word":"bánh bột lọc","pronunciation":"","meaning":"chewy translucent tapioca shrimp dumpling","context":"Bánh làm từ tinh bột sắn lọc có vỏ dẻo trong nhìn rõ nhân tôm thịt bên trong."},{"word":"ẩm thực cung đình","pronunciation":"","meaning":"imperial royal court cuisine","context":"Phong cách chế biến và trình bày tinh xảo phục vụ hoàng cung triều Nguyễn xưa."},{"word":"tôm chấy","pronunciation":"","meaning":"toasted dried-shrimp floss","context":"Tôm tươi luộc giã bông, chà tơi trên chảo nhỏ lửa để rắc lên mặt bánh bèo."},{"word":"o (phương ngữ Huế)","pronunciation":"","meaning":"auntie (warm Hue regional address)","context":"Từ xưng hô thân thiện ở Huế dùng gọi cô ruột hoặc cô bán hàng trung niên."},{"word":"nước mắm ngọt dịu","pronunciation":"","meaning":"mildly sweet-savoury dipping fish sauce","context":"Nước chấm pha ấm đặc trưng dành riêng cho các món bánh Huế."},{"word":"khay bánh / dĩa bánh","pronunciation":"","meaning":"tray of saucer cakes / plate of cakes","context":"Đơn vị gọi phần bánh bèo chén hoặc bánh thập cẩm tại quán Huế."}]',
    '["nha-nhac-cung-dinh-hue"]'
)
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    title_vi = VALUES(title_vi),
    title_en = VALUES(title_en),
    subtitle = VALUES(subtitle),
    subtitle_vi = VALUES(subtitle_vi),
    subtitle_en = VALUES(subtitle_en),
    summary = VALUES(summary),
    summary_vi = VALUES(summary_vi),
    summary_en = VALUES(summary_en),
    content = VALUES(content),
    content_vi = VALUES(content_vi),
    content_en = VALUES(content_en),
    category_id = VALUES(category_id),
    category_name = VALUES(category_name),
    region = VALUES(region),
    destination = VALUES(destination),
    destination_id = VALUES(destination_id),
    author = VALUES(author),
    author_role = VALUES(author_role),
    author_role_vi = VALUES(author_role_vi),
    author_role_en = VALUES(author_role_en),
    read_time = VALUES(read_time),
    read_time_vi = VALUES(read_time_vi),
    read_time_en = VALUES(read_time_en),
    cover_image = VALUES(cover_image),
    recommended_level = VALUES(recommended_level),
    topic = VALUES(topic),
    status = CASE WHEN status IN ('ARCHIVED', 'IN_REVIEW') THEN status ELSE VALUES(status) END,
    is_featured = VALUES(is_featured),
    published_at = COALESCE(published_at, VALUES(published_at)),
    useful_phrases = VALUES(useful_phrases),
    related_article_ids = VALUES(related_article_ids);

-- ----------------------------------------------------------------------------
-- Article : le-hoi-cau-ngu-da-nang (NEW)
-- Dest    : Đà Nẵng [slug: da-nang, filter: danang]
-- Words   : VI=1006 words | EN=741 words | Phrases=10
-- Sources : https://vietnam.travel/place-to-go/south-central-coast-central-highlands/da-nang/ | https://dsvh.gov.vn/ | https://en.wikipedia.org/wiki/Whale_worship
-- Image   : File:Da-Nang Vietnam Fisher-boats-01.jpg (CC BY-SA 3.0, Author: CEphoto, Uwe Aranas)
--           File page: https://commons.wikimedia.org/wiki/File:Da-Nang_Vietnam_Fisher-boats-01.jpg
--           Direct   : https://upload.wikimedia.org/wikipedia/commons/thumb/b/b3/Da-Nang_Vietnam_Fisher-boats-01.jpg/1280px-Da-Nang_Vietnam_Fisher-boats-01.jpg
-- ----------------------------------------------------------------------------
INSERT INTO culture_articles (
    id, title, title_vi, title_en,
    subtitle, subtitle_vi, subtitle_en,
    summary, summary_vi, summary_en,
    content, content_vi, content_en,
    category_id, category_name,
    region, destination, destination_id,
    author, author_role, author_role_vi, author_role_en,
    read_time, read_time_vi, read_time_en,
    cover_image, recommended_level, topic,
    status, is_featured, views, published_at,
    useful_phrases, related_article_ids
)
VALUES (
    'le-hoi-cau-ngu-da-nang',
    'Lễ hội Cầu Ngư và tín ngưỡng thờ cá Ông của cư dân miền biển Đà Nẵng',
    'Lễ hội Cầu Ngư và tín ngưỡng thờ cá Ông của cư dân miền biển Đà Nẵng',
    'Cau Ngu Whale-Worship Festival and Maritime Beliefs of Da Nang Coastal Villages',
    'Lời cầu mưa thuận gió hòa, điệu hát bả trạo chèo thuyền trên cạn và tinh thần gắn kết của ngư dân Đà Nẵng.',
    'Lời cầu mưa thuận gió hòa, điệu hát bả trạo chèo thuyền trên cạn và tinh thần gắn kết của ngư dân Đà Nẵng.',
    'Prayers for calm seas, rhythmic ba trao rowing chants, and enduring solidarity across Da Nang’s historic fishing wards.',
    'Tìm hiểu Lễ hội Cầu Ngư tại Đà Nẵng — Di sản văn hóa phi vật thể quốc gia gắn với tín ngưỡng thờ thần Nam Hải (cá Ông) của các làng biển Mân Thái, Thọ Quang, Thanh Khê, Xuân Hà. Bài viết giải thích ý nghĩa phần lễ, điệu hát bả trạo, lịch tổ chức đầu xuân tùy từng làng biển và phép ứng xử tôn trọng khi tham dự.',
    'Tìm hiểu Lễ hội Cầu Ngư tại Đà Nẵng — Di sản văn hóa phi vật thể quốc gia gắn với tín ngưỡng thờ thần Nam Hải (cá Ông) của các làng biển Mân Thái, Thọ Quang, Thanh Khê, Xuân Hà. Bài viết giải thích ý nghĩa phần lễ, điệu hát bả trạo, lịch tổ chức đầu xuân tùy từng làng biển và phép ứng xử tôn trọng khi tham dự.',
    'Explore Da Nang’s Cau Ngu Festival—a National Intangible Cultural Heritage honoring the Whale Spirit (Ca Ong) across coastal communities like Man Thai, Tho Quang, and Thanh Khe—covering sacred rituals, ba trao folk performance, flexible lunar scheduling, and respectful visitor conduct.',
    '## Nguồn gốc và bối cảnh văn hóa

Dọc theo dải bờ biển Đà Nẵng từ chân bán đảo Sơn Trà (Mân Thái, Thọ Quang) qua vịnh Đà Nẵng (Thanh Khê, Xuân Hà) đến Hòa Hiệp, nhiều thế hệ cư dân đã sinh sống bằng nghề ra khơi đánh bắt hải sản trên biển Đông. Giữa đại dương rộng lớn tiềm ẩn sóng gió bất trắc, ngư dân miền Trung hình thành tín ngưỡng thờ **cá Ông** (cá voi) với danh hiệu tôn kính "Đức Ngư Ông" hay "Thần Nam Hải" — vị thần biển hiền từ được tin là thường nâng đỡ thuyền bè gặp nạn trong giông bão.

Khi có cá Ông "lụy" (trôi dạt vào bờ và qua đời), cả vạn chài tổ chức an táng trang nghiêm và rước ngọc cốt về thờ tại **lăng Ông** của làng. Từ tín ngưỡng nhân văn ấy, **Lễ hội Cầu Ngư tại Đà Nẵng** ra đời và đã được Bộ Văn hóa, Thể thao và Du lịch công nhận là Di sản văn hóa phi vật thể quốc gia vào năm 2016.

## Đặc trưng văn hóa địa phương

Lễ hội Cầu Ngư ở Đà Nẵng thường diễn ra vào dịp đầu xuân âm lịch (phổ biến trong khoảng tháng Giêng đến tháng Ba âm lịch trước mùa ra khơi mới), tuy nhiên **thời điểm cụ thể thay đổi linh hoạt tùy theo truyền thống từng làng biển và từng năm** chứ không ấn định vào một ngày dương lịch cố định duy nhất. Cấu trúc lễ hội gồm hai phần gắn kết chặt chẽ: **phần Lễ** trang nghiêm và **phần Hội** sôi nổi.

Trong phần Lễ, các bậc cao niên trong ban nghi lễ của vạn chài mặc áo dài truyền thống thực hiện lễ Nghinh Ông trên biển và tại lăng Ông, đọc văn tế tri ân thần Nam Hải và cầu mong một năm "trời yên biển lặng, tôm cá đầy khoang". Điểm nhấn nghệ thuật đặc sắc nhất nối liền lễ và hội là diễn xướng **hát bả trạo** ("bả" là nắm chắc, "trạo" là mái chèo): đội hình khoảng mười mấy tay trạo cầm mái chèo sơn màu thực hiện động tác chèo thuyền nhịp nhàng trên sân lăng theo tiếng hát kết hợp âm hưởng tuồng và hò biển. Tiếp đến, phần Hội rộn rã ngoài bãi biển với đua thuyền, lắc thúng chai, đan lưới và kéo co thu hút đông đảo người dân cùng du khách.

## Trải nghiệm thực tế tại Đà Nẵng

Nếu có dịp đến Đà Nẵng đúng mùa Cầu Ngư đầu xuân tại bãi biển Mân Thái hoặc khu vực đường Nguyễn Tất Thành (Thanh Khê), du khách sẽ thấy hàng trăm con tàu đánh cá treo cờ ngũ sắc rực rỡ hướng mũi ra khơi và nghe tiếng trống chiêng vang vọng từ sáng sớm.

Bạn có thể đứng quanh sân lăng Ông quan sát đội hát bả trạo xếp hình con thuyền vượt sóng, sau đó ra bãi cát cổ vũ các ngư dân trổ tài lắc thúng chai tròn xoay thoăn thoắt trên mặt sóng và trò chuyện cùng người dân địa phương về nghề đi biển.

## Văn hóa giao tiếp và ứng xử

Khi tham dự hoặc quan sát Lễ hội Cầu Ngư, người học cần phân biệt rõ không gian phần Lễ và phần Hội để ứng xử phù hợp. Trong lúc các vị bô lão đang hành lễ tế thần tại lăng Ông hoặc bàn hương án hướng biển, du khách nên mặc trang phục lịch sự, đứng bên ngoài khu vực hành lễ, giữ trật tự và không chen ngang trước hương án để chụp ảnh.

Trong giao tiếp với ngư dân miền biển, hãy luôn gọi cá voi bằng từ tôn kính là **"cá Ông"** hoặc **"Ông Nam Hải"** thay vì cách gọi thiếu trang trọng, đồng thời gửi lời chúc bình an, thuận buồm xuôi gió cho mùa biển mới.

## Mẫu câu giao tiếp thực tế

• **Chú ơi, lễ hội Cầu Ngư ở làng biển mình có ý nghĩa như thế nào đối với bà con ngư dân ạ?** — *Uncle, what does the Cau Ngu Festival in your coastal village mean to local fishing families?*
• **Điệu hát bả trạo với các tay chèo trên sân lăng Ông thể hiện câu chuyện gì vậy chú?** — *What story does the ba trao singing and oar performance in the Whale Temple courtyard portray?*
• **Lễ hội Cầu Ngư ở Đà Nẵng thường được tổ chức vào khoảng thời gian nào trong năm âm lịch ạ?** — *Around what time of the lunar year is the Cau Ngu Festival usually held across Da Nang’s coastal wards?*
• **Khi đứng xem phần lễ tế tại lăng Ông, du khách nước ngoài cần lưu ý điều gì để giữ sự trang nghiêm ạ?** — *When watching the ceremonial rites at the Whale Temple, what should foreign visitors keep in mind to stay respectful?*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy thực hành kỹ năng đặt câu hỏi văn hóa ở trình độ B1 trong kịch bản luyện nói AI **Hỏi người dân về lễ hội Cầu Ngư Đà Nẵng** để tìm hiểu nguồn gốc thờ cá Ông, ý nghĩa điệu hát bả trạo, thời điểm tổ chức tại địa phương và quy tắc ứng xử lịch thiệp khi dự lễ.

---

*Ảnh: [CEphoto, Uwe Aranas](https://commons.wikimedia.org/wiki/File:Da-Nang_Vietnam_Fisher-boats-01.jpg) · [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).*',
    '## Nguồn gốc và bối cảnh văn hóa

Dọc theo dải bờ biển Đà Nẵng từ chân bán đảo Sơn Trà (Mân Thái, Thọ Quang) qua vịnh Đà Nẵng (Thanh Khê, Xuân Hà) đến Hòa Hiệp, nhiều thế hệ cư dân đã sinh sống bằng nghề ra khơi đánh bắt hải sản trên biển Đông. Giữa đại dương rộng lớn tiềm ẩn sóng gió bất trắc, ngư dân miền Trung hình thành tín ngưỡng thờ **cá Ông** (cá voi) với danh hiệu tôn kính "Đức Ngư Ông" hay "Thần Nam Hải" — vị thần biển hiền từ được tin là thường nâng đỡ thuyền bè gặp nạn trong giông bão.

Khi có cá Ông "lụy" (trôi dạt vào bờ và qua đời), cả vạn chài tổ chức an táng trang nghiêm và rước ngọc cốt về thờ tại **lăng Ông** của làng. Từ tín ngưỡng nhân văn ấy, **Lễ hội Cầu Ngư tại Đà Nẵng** ra đời và đã được Bộ Văn hóa, Thể thao và Du lịch công nhận là Di sản văn hóa phi vật thể quốc gia vào năm 2016.

## Đặc trưng văn hóa địa phương

Lễ hội Cầu Ngư ở Đà Nẵng thường diễn ra vào dịp đầu xuân âm lịch (phổ biến trong khoảng tháng Giêng đến tháng Ba âm lịch trước mùa ra khơi mới), tuy nhiên **thời điểm cụ thể thay đổi linh hoạt tùy theo truyền thống từng làng biển và từng năm** chứ không ấn định vào một ngày dương lịch cố định duy nhất. Cấu trúc lễ hội gồm hai phần gắn kết chặt chẽ: **phần Lễ** trang nghiêm và **phần Hội** sôi nổi.

Trong phần Lễ, các bậc cao niên trong ban nghi lễ của vạn chài mặc áo dài truyền thống thực hiện lễ Nghinh Ông trên biển và tại lăng Ông, đọc văn tế tri ân thần Nam Hải và cầu mong một năm "trời yên biển lặng, tôm cá đầy khoang". Điểm nhấn nghệ thuật đặc sắc nhất nối liền lễ và hội là diễn xướng **hát bả trạo** ("bả" là nắm chắc, "trạo" là mái chèo): đội hình khoảng mười mấy tay trạo cầm mái chèo sơn màu thực hiện động tác chèo thuyền nhịp nhàng trên sân lăng theo tiếng hát kết hợp âm hưởng tuồng và hò biển. Tiếp đến, phần Hội rộn rã ngoài bãi biển với đua thuyền, lắc thúng chai, đan lưới và kéo co thu hút đông đảo người dân cùng du khách.

## Trải nghiệm thực tế tại Đà Nẵng

Nếu có dịp đến Đà Nẵng đúng mùa Cầu Ngư đầu xuân tại bãi biển Mân Thái hoặc khu vực đường Nguyễn Tất Thành (Thanh Khê), du khách sẽ thấy hàng trăm con tàu đánh cá treo cờ ngũ sắc rực rỡ hướng mũi ra khơi và nghe tiếng trống chiêng vang vọng từ sáng sớm.

Bạn có thể đứng quanh sân lăng Ông quan sát đội hát bả trạo xếp hình con thuyền vượt sóng, sau đó ra bãi cát cổ vũ các ngư dân trổ tài lắc thúng chai tròn xoay thoăn thoắt trên mặt sóng và trò chuyện cùng người dân địa phương về nghề đi biển.

## Văn hóa giao tiếp và ứng xử

Khi tham dự hoặc quan sát Lễ hội Cầu Ngư, người học cần phân biệt rõ không gian phần Lễ và phần Hội để ứng xử phù hợp. Trong lúc các vị bô lão đang hành lễ tế thần tại lăng Ông hoặc bàn hương án hướng biển, du khách nên mặc trang phục lịch sự, đứng bên ngoài khu vực hành lễ, giữ trật tự và không chen ngang trước hương án để chụp ảnh.

Trong giao tiếp với ngư dân miền biển, hãy luôn gọi cá voi bằng từ tôn kính là **"cá Ông"** hoặc **"Ông Nam Hải"** thay vì cách gọi thiếu trang trọng, đồng thời gửi lời chúc bình an, thuận buồm xuôi gió cho mùa biển mới.

## Mẫu câu giao tiếp thực tế

• **Chú ơi, lễ hội Cầu Ngư ở làng biển mình có ý nghĩa như thế nào đối với bà con ngư dân ạ?** — *Uncle, what does the Cau Ngu Festival in your coastal village mean to local fishing families?*
• **Điệu hát bả trạo với các tay chèo trên sân lăng Ông thể hiện câu chuyện gì vậy chú?** — *What story does the ba trao singing and oar performance in the Whale Temple courtyard portray?*
• **Lễ hội Cầu Ngư ở Đà Nẵng thường được tổ chức vào khoảng thời gian nào trong năm âm lịch ạ?** — *Around what time of the lunar year is the Cau Ngu Festival usually held across Da Nang’s coastal wards?*
• **Khi đứng xem phần lễ tế tại lăng Ông, du khách nước ngoài cần lưu ý điều gì để giữ sự trang nghiêm ạ?** — *When watching the ceremonial rites at the Whale Temple, what should foreign visitors keep in mind to stay respectful?*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy thực hành kỹ năng đặt câu hỏi văn hóa ở trình độ B1 trong kịch bản luyện nói AI **Hỏi người dân về lễ hội Cầu Ngư Đà Nẵng** để tìm hiểu nguồn gốc thờ cá Ông, ý nghĩa điệu hát bả trạo, thời điểm tổ chức tại địa phương và quy tắc ứng xử lịch thiệp khi dự lễ.

---

*Ảnh: [CEphoto, Uwe Aranas](https://commons.wikimedia.org/wiki/File:Da-Nang_Vietnam_Fisher-boats-01.jpg) · [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).*',
    '## Cultural Origins and Context

Along Da Nang''s coastline—from the foot of Son Tra Peninsula in Man Thai and Tho Quang across Da Nang Bay in Thanh Khe, Xuan Ha, and Hoa Hiep—generations of fishing families have earned their living out on the open sea. Facing unpredictable offshore storms, Central Vietnamese seafarers developed a deeply humane veneration of whales, respectfully addressed as **Ca Ong** ("Lord Fish") or **Than Nam Hai** (Deity of the Southern Sea), believed to shelter distressed boats through rough waters.

Whenever a whale washes ashore and passes away (traditionally termed *ca Ong luy*), the fishing community holds solemn funeral rites and enshrines its bones inside a coastal **Whale Temple (lang Ong)**. Rooted in this maritime gratitude, the **Cau Ngu Festival in Da Nang** was inscribed on Vietnam''s National List of Intangible Cultural Heritage in 2016.

## Distinct Local Characteristics

In Da Nang, Cau Ngu festivals take place during early lunar spring before the main offshore fishing season—typically between the first and third lunar months—though **exact dates vary by individual coastal ward and lunar year rather than falling on a single fixed calendar day**. Every celebration weaves together two complementary halves: the solemn **Ceremony (phan Le)** and the festive **Community Games (phan Hoi)**.

During the Ceremony, village elders dressed in formal traditional robes lead the Sea-Welcoming Procession (Le Nghinh Ong) and recite classical invocations at the Whale Temple praying for calm seas and full nets ("troi yen bien lang, tom ca day khoang"). Bridging ritual and art is **hat ba trao** ("gripping the oar"): a troupe of performers holding painted wooden oars choreographs rhythmic dry-land rowing formations accompanied by operatic and maritime work chants. Afterward, the beach comes alive with round-basket-boat races (lac thung chai), net-weaving contests, and tug-of-war.

## Real-Life Experiences in Da Nang

Travelers visiting Da Nang during an early-spring Cau Ngu morning along Man Thai Beach or Nguyen Tat Thanh coastal road encounter fleets of wooden trawlers decked in five-color festival flags and ceremonial drums echoing across the surf.

Visitors can watch the ba trao ensemble mime steering a vessel over ocean swells in the temple courtyard, then walk down to the sand to cheer fishermen spinning round bamboo basket boats effortlessly across the waves.

## Communication Etiquette and Addressing

Observing Cau Ngu respectfully requires distinguishing sacred liturgy from beach festivities. While elders conduct incense offerings inside the Whale Temple or before seaside altars, wear modest clothing, stand quietly outside the ritual boundary, and never step in front of officiants for close-up photos.

When conversing with local fishing families, always use the respectful term **"ca Ong"** rather than casual phrasing when referring to revered whales, and wish fishermen safe voyages ("thuan buom xuoi gio") for the new fishing season.

## Practical Conversational Sentences

• **Chú ơi, lễ hội Cầu Ngư ở làng biển mình có ý nghĩa như thế nào đối với bà con ngư dân ạ?** — *Uncle, what does the Cau Ngu Festival in your coastal village mean to local fishing families?*
• **Điệu hát bả trạo với các tay chèo trên sân lăng Ông thể hiện câu chuyện gì vậy chú?** — *What story does the ba trao singing and oar performance in the Whale Temple courtyard portray?*
• **Lễ hội Cầu Ngư ở Đà Nẵng thường được tổ chức vào khoảng thời gian nào trong năm âm lịch ạ?** — *Around what time of the lunar year is the Cau Ngu Festival usually held across Da Nang’s coastal wards?*
• **Khi đứng xem phần lễ tế tại lăng Ông, du khách nước ngoài cần lưu ý điều gì để giữ sự trang nghiêm ạ?** — *When watching the ceremonial rites at the Whale Temple, what should foreign visitors keep in mind to stay respectful?*

## Practice with the AI Roleplay Scenario

Practice inquiring about living coastal traditions at B1 level in the AI roleplay scenario **Asking a Local Resident About Da Nang’s Cau Ngu Festival**, exploring whale veneration, ba trao rowing performances, village festival timing, and respectful spectator etiquette.

---

*Image: [CEphoto, Uwe Aranas](https://commons.wikimedia.org/wiki/File:Da-Nang_Vietnam_Fisher-boats-01.jpg) · [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).*',
    'tradition',
    'Lễ hội & Phong tục',
    'Miền Trung',
    'Đà Nẵng',
    'danang',
    'Ban biên tập HolaVietnamese',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Culture & Language Editorial Team',
    '9 phút đọc',
    '9 phút đọc',
    '9 min read',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/b/b3/Da-Nang_Vietnam_Fisher-boats-01.jpg/1280px-Da-Nang_Vietnam_Fisher-boats-01.jpg',
    'B1',
    'festivals',
    'PUBLISHED',
    0,
    0,
    CURRENT_TIMESTAMP(6),
    '[{"word":"lễ hội Cầu Ngư","pronunciation":"","meaning":"Whale-Worship & Safe-Fishing Festival","context":"Lễ hội truyền thống đầu xuân cầu bình an và mùa biển bội thu của ngư dân miền Trung."},{"word":"tín ngưỡng thờ cá Ông","pronunciation":"","meaning":"whale veneration belief","context":"Tục tôn kính cá voi như vị thần hộ mệnh cứu giúp thuyền bè ngoài khơi."},{"word":"lăng Ông","pronunciation":"","meaning":"Whale Temple / coastal shrine","context":"Nơi thờ phụng ngọc cốt cá Ông và tổ chức nghi lễ của cộng đồng vạn chài."},{"word":"hát bả trạo","pronunciation":"","meaning":"ritual oar-rowing folk chant and dance","context":"Nghệ thuật diễn xướng mô phỏng đoàn thuyền vượt sóng đặc trưng trong lễ Cầu Ngư."},{"word":"thúng chai","pronunciation":"","meaning":"traditional round bamboo basket boat","context":"Thuyền tròn đan tre quét nhựa dùng đi gần bờ và thi lắc thúng trong phần hội."},{"word":"ra khơi","pronunciation":"","meaning":"to set out to sea for fishing","context":"Hành trình tàu thuyền rời bến mở đầu chuyến đánh bắt hải sản."},{"word":"mưa thuận gió hòa","pronunciation":"","meaning":"favorable rain and gentle winds","context":"Ước vọng thời tiết êm ả, bình an của cư dân nông nghiệp và ngư nghiệp."},{"word":"thuận buồm xuôi gió","pronunciation":"","meaning":"smooth sailing / safe and successful voyage","context":"Lời chúc may mắn rất ý nghĩa dành cho người đi biển và người làm ăn."},{"word":"phần lễ và phần hội","pronunciation":"","meaning":"the sacred ceremony and the festive games","context":"Hai cấu phần truyền thống trong các lễ hội dân gian Việt Nam."},{"word":"cư dân miền biển","pronunciation":"","meaning":"coastal residents / seafaring community","context":"Cộng đồng gắn bó đời sống, văn hóa và sinh kế với biển cả."}]',
    '["van-hoa-hai-san-ven-bien-da-nang"]'
)
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    title_vi = VALUES(title_vi),
    title_en = VALUES(title_en),
    subtitle = VALUES(subtitle),
    subtitle_vi = VALUES(subtitle_vi),
    subtitle_en = VALUES(subtitle_en),
    summary = VALUES(summary),
    summary_vi = VALUES(summary_vi),
    summary_en = VALUES(summary_en),
    content = VALUES(content),
    content_vi = VALUES(content_vi),
    content_en = VALUES(content_en),
    category_id = VALUES(category_id),
    category_name = VALUES(category_name),
    region = VALUES(region),
    destination = VALUES(destination),
    destination_id = VALUES(destination_id),
    author = VALUES(author),
    author_role = VALUES(author_role),
    author_role_vi = VALUES(author_role_vi),
    author_role_en = VALUES(author_role_en),
    read_time = VALUES(read_time),
    read_time_vi = VALUES(read_time_vi),
    read_time_en = VALUES(read_time_en),
    cover_image = VALUES(cover_image),
    recommended_level = VALUES(recommended_level),
    topic = VALUES(topic),
    status = CASE WHEN status IN ('ARCHIVED', 'IN_REVIEW') THEN status ELSE VALUES(status) END,
    is_featured = VALUES(is_featured),
    published_at = COALESCE(published_at, VALUES(published_at)),
    useful_phrases = VALUES(useful_phrases),
    related_article_ids = VALUES(related_article_ids);

-- ----------------------------------------------------------------------------
-- Article : van-hoa-hai-san-ven-bien-da-nang (NEW)
-- Dest    : Đà Nẵng [slug: da-nang, filter: danang]
-- Words   : VI=898 words | EN=673 words | Phrases=10
-- Sources : https://vietnam.travel/place-to-go/south-central-coast-central-highlands/da-nang/ | https://vietnamtourism.gov.vn/ | https://vi.wikipedia.org/wiki/%C4%90%C3%A0_N%E1%BA%B5ng
-- Image   : File:Seafood in Han Market - Da Nang, Vietnam - DSC02382.JPG (CC0, Author: Daderot)
--           File page: https://commons.wikimedia.org/wiki/File:Seafood_in_Han_Market_-_Da_Nang,_Vietnam_-_DSC02382.JPG
--           Direct   : https://upload.wikimedia.org/wikipedia/commons/thumb/a/a0/Seafood_in_Han_Market_-_Da_Nang%2C_Vietnam_-_DSC02382.JPG/1280px-Seafood_in_Han_Market_-_Da_Nang%2C_Vietnam_-_DSC02382.JPG
-- ----------------------------------------------------------------------------
INSERT INTO culture_articles (
    id, title, title_vi, title_en,
    subtitle, subtitle_vi, subtitle_en,
    summary, summary_vi, summary_en,
    content, content_vi, content_en,
    category_id, category_name,
    region, destination, destination_id,
    author, author_role, author_role_vi, author_role_en,
    read_time, read_time_vi, read_time_en,
    cover_image, recommended_level, topic,
    status, is_featured, views, published_at,
    useful_phrases, related_article_ids
)
VALUES (
    'van-hoa-hai-san-ven-bien-da-nang',
    'Văn hóa thưởng thức hải sản ven biển Đà Nẵng: Chọn tươi tại hồ và hỏi giá rõ ràng',
    'Văn hóa thưởng thức hải sản ven biển Đà Nẵng: Chọn tươi tại hồ và hỏi giá rõ ràng',
    'Coastal Seafood Dining in Da Nang: Selecting Fresh Catch and Ordering Transparently',
    'Nhịp sống ẩm thực chiều muộn dọc biển Mỹ Khê – Sơn Trà và kinh nghiệm chọn hải sản theo cân, theo cách chế biến.',
    'Nhịp sống ẩm thực chiều muộn dọc biển Mỹ Khê – Sơn Trà và kinh nghiệm chọn hải sản theo cân, theo cách chế biến.',
    'Breezy evening seafood eateries along My Khe and Son Tra beaches, plus practical Vietnamese for weighing and cooking orders.',
    'Khám phá nét sinh hoạt ẩm thực hải sản ven biển Đà Nẵng: cách người địa phương trực tiếp chọn tôm, mực, nghêu, cá tươi tại khu bể sục, quy ước hỏi giá niêm yết theo cân hoặc theo đĩa, các kiểu chế biến phổ biến như hấp sả, nướng mỡ hành, rang me và giao tiếp xác nhận chi phí minh bạch.',
    'Khám phá nét sinh hoạt ẩm thực hải sản ven biển Đà Nẵng: cách người địa phương trực tiếp chọn tôm, mực, nghêu, cá tươi tại khu bể sục, quy ước hỏi giá niêm yết theo cân hoặc theo đĩa, các kiểu chế biến phổ biến như hấp sả, nướng mỡ hành, rang me và giao tiếp xác nhận chi phí minh bạch.',
    'Learn how locals dine at Da Nang’s open-air coastal seafood restaurants—selecting live catch from aerated tanks, checking per-kilogram market prices before weighing, choosing cooking styles like lemongrass-steamed or tamarind-glazed, and confirming totals clearly.',
    '## Nguồn gốc và bối cảnh văn hóa

Nhờ sở hữu đường bờ biển dài từ bán đảo Sơn Trà kéo qua Mỹ Khê, Non Nước cùng cảng cá Thọ Quang tấp nập tàu thuyền cập bến mỗi sớm, Đà Nẵng từ lâu đã phát triển văn hóa thưởng thức hải sản tươi sống ngay gần bờ biển. Khi nắng chiều dịu xuống và gió biển thổi mát dọc các tuyến đường Võ Nguyên Giáp, Hoàng Sa hay Trường Sa, các quán hải sản bình dân lẫn nhà hàng gia đình lại sáng đèn đón người dân địa phương và du khách.

Điểm thú vị của văn hóa quán hải sản Đà Nẵng không nằm ở thực đơn đóng khung sẵn trong bếp mà ở khu bể kính và chậu sục khí đặt ngay mặt tiền quán, nơi thực khách tự tay nhìn, chọn nguyên liệu tươi rồi mới quyết định cách nấu.

## Đặc trưng văn hóa địa phương

Tại hầu hết các quán hải sản ven biển Đà Nẵng, giá cả được chia thành hai nhóm rất rõ ràng. Một số món quen thuộc như nghêu hấp sả, mực cơm hấp gừng, sò điệp nướng mỡ hành hay cháo hải sản thường được bán **theo đĩa hoặc theo phần** với mức giá cố định trên thực đơn. Trong khi đó, các loại hải sản lớn hoặc cao cấp như tôm sú, tôm hùm, cua, ghẹ, cá mú, mực lá tươi sống lại được tính **theo cân (kilôgam)** hoặc theo lạng (100 gram) dựa trên bảng giá niêm yết hằng ngày ("giá thời giá").

Sau khi khách chọn số lượng và cùng nhân viên nhìn cân điện tử trực tiếp tại quầy, đầu bếp mới đem đi chế biến theo khẩu vị yêu cầu: **hấp sả ớt** hoặc **hấp gừng** để giữ trọn vị ngọt nguyên bản của biển; **nướng mọi** hoặc **nướng mỡ hành đậu phộng** thơm bùi; **rang me** chua ngọt hay **rang muối** đậm đà. Hầu hết các quán uy tín tại Đà Nẵng đều tính sẵn công chế biến cơ bản vào giá niêm yết hoặc thông báo rõ phụ phí nếu làm món cầu kỳ.

## Trải nghiệm thực tế tại Đà Nẵng

Đối với người nước ngoài học tiếng Việt, đứng tại quầy bể hải sản cùng nhân viên chọn nửa cân tôm, một đĩa nghêu hấp sả và nhìn màn hình cân báo đúng số gam là bài thực hành giao tiếp đời thực vô cùng sinh động. Nhân viên quán biển Đà Nẵng thường nhanh nhẹn, nhiệt tình tư vấn con ghẹ nào chắc thịt hoặc loại cá nào ít xương dễ ăn.

Khi món ăn dọn ra bàn cùng chén muối tiêu chanh ớt xanh thơm nồng và rổ rau răm tươi, mọi người vừa trò chuyện thoải mái trong gió biển vừa bóc tôm, chấm hải sản rất gần gũi.

## Văn hóa giao tiếp và ứng xử

Thói quen giao tiếp văn minh và chủ động tại quán hải sản giúp cả thực khách lẫn nhà hàng đều thoải mái. Trước khi nhân viên bắt hải sản ra cân, bạn nên hỏi rõ đơn giá một cân hôm nay là bao nhiêu, cân xong xác nhận lại trọng lượng và hỏi xem giá đó đã bao gồm công chế biến chưa ("Giá này đã tính công chế biến chưa em?").

Trước khi thanh toán, việc kiểm tra nhanh hóa đơn từng món theo đúng số cân đã xác nhận ban đầu là thói quen bình thường, lịch sự của cả người dân địa phương tại Đà Nẵng.

## Mẫu câu giao tiếp thực tế

• **Anh ơi, tôm sú bơi trong hồ hôm nay tính giá bao nhiêu tiền một ký vậy ạ?** — *Excuse me, how much per kilogram are the live tiger prawns in the tank today?*
• **Anh cân giúp em nửa ký tôm sú làm món hấp sả và một đĩa nghêu hấp nhé ạ.** — *Please weigh half a kilogram of tiger prawns steamed with lemongrass, plus one plate of steamed clams.*
• **Giá niêm yết này đã bao gồm công chế biến chưa anh, và tổng cộng hai món khoảng bao nhiêu tiền ạ?** — *Does this posted price already include cooking, and roughly how much will the two dishes cost in total?*
• **Cho bàn em xin thêm hai chén muối tiêu chanh ớt xanh nhé ạ!** — *Could our table please have two more small saucers of lime-pepper-salt with green chili?*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy áp dụng ngay vốn từ về cân nặng, cách chế biến hấp sả – nướng mỡ hành và xác nhận tổng tiền vào kịch bản luyện nói AI **Chọn hải sản tại quán ăn ven biển Đà Nẵng** (trình độ A2).

---

*Ảnh: [Daderot](https://commons.wikimedia.org/wiki/File:Seafood_in_Han_Market_-_Da_Nang,_Vietnam_-_DSC02382.JPG) · CC0.*',
    '## Nguồn gốc và bối cảnh văn hóa

Nhờ sở hữu đường bờ biển dài từ bán đảo Sơn Trà kéo qua Mỹ Khê, Non Nước cùng cảng cá Thọ Quang tấp nập tàu thuyền cập bến mỗi sớm, Đà Nẵng từ lâu đã phát triển văn hóa thưởng thức hải sản tươi sống ngay gần bờ biển. Khi nắng chiều dịu xuống và gió biển thổi mát dọc các tuyến đường Võ Nguyên Giáp, Hoàng Sa hay Trường Sa, các quán hải sản bình dân lẫn nhà hàng gia đình lại sáng đèn đón người dân địa phương và du khách.

Điểm thú vị của văn hóa quán hải sản Đà Nẵng không nằm ở thực đơn đóng khung sẵn trong bếp mà ở khu bể kính và chậu sục khí đặt ngay mặt tiền quán, nơi thực khách tự tay nhìn, chọn nguyên liệu tươi rồi mới quyết định cách nấu.

## Đặc trưng văn hóa địa phương

Tại hầu hết các quán hải sản ven biển Đà Nẵng, giá cả được chia thành hai nhóm rất rõ ràng. Một số món quen thuộc như nghêu hấp sả, mực cơm hấp gừng, sò điệp nướng mỡ hành hay cháo hải sản thường được bán **theo đĩa hoặc theo phần** với mức giá cố định trên thực đơn. Trong khi đó, các loại hải sản lớn hoặc cao cấp như tôm sú, tôm hùm, cua, ghẹ, cá mú, mực lá tươi sống lại được tính **theo cân (kilôgam)** hoặc theo lạng (100 gram) dựa trên bảng giá niêm yết hằng ngày ("giá thời giá").

Sau khi khách chọn số lượng và cùng nhân viên nhìn cân điện tử trực tiếp tại quầy, đầu bếp mới đem đi chế biến theo khẩu vị yêu cầu: **hấp sả ớt** hoặc **hấp gừng** để giữ trọn vị ngọt nguyên bản của biển; **nướng mọi** hoặc **nướng mỡ hành đậu phộng** thơm bùi; **rang me** chua ngọt hay **rang muối** đậm đà. Hầu hết các quán uy tín tại Đà Nẵng đều tính sẵn công chế biến cơ bản vào giá niêm yết hoặc thông báo rõ phụ phí nếu làm món cầu kỳ.

## Trải nghiệm thực tế tại Đà Nẵng

Đối với người nước ngoài học tiếng Việt, đứng tại quầy bể hải sản cùng nhân viên chọn nửa cân tôm, một đĩa nghêu hấp sả và nhìn màn hình cân báo đúng số gam là bài thực hành giao tiếp đời thực vô cùng sinh động. Nhân viên quán biển Đà Nẵng thường nhanh nhẹn, nhiệt tình tư vấn con ghẹ nào chắc thịt hoặc loại cá nào ít xương dễ ăn.

Khi món ăn dọn ra bàn cùng chén muối tiêu chanh ớt xanh thơm nồng và rổ rau răm tươi, mọi người vừa trò chuyện thoải mái trong gió biển vừa bóc tôm, chấm hải sản rất gần gũi.

## Văn hóa giao tiếp và ứng xử

Thói quen giao tiếp văn minh và chủ động tại quán hải sản giúp cả thực khách lẫn nhà hàng đều thoải mái. Trước khi nhân viên bắt hải sản ra cân, bạn nên hỏi rõ đơn giá một cân hôm nay là bao nhiêu, cân xong xác nhận lại trọng lượng và hỏi xem giá đó đã bao gồm công chế biến chưa ("Giá này đã tính công chế biến chưa em?").

Trước khi thanh toán, việc kiểm tra nhanh hóa đơn từng món theo đúng số cân đã xác nhận ban đầu là thói quen bình thường, lịch sự của cả người dân địa phương tại Đà Nẵng.

## Mẫu câu giao tiếp thực tế

• **Anh ơi, tôm sú bơi trong hồ hôm nay tính giá bao nhiêu tiền một ký vậy ạ?** — *Excuse me, how much per kilogram are the live tiger prawns in the tank today?*
• **Anh cân giúp em nửa ký tôm sú làm món hấp sả và một đĩa nghêu hấp nhé ạ.** — *Please weigh half a kilogram of tiger prawns steamed with lemongrass, plus one plate of steamed clams.*
• **Giá niêm yết này đã bao gồm công chế biến chưa anh, và tổng cộng hai món khoảng bao nhiêu tiền ạ?** — *Does this posted price already include cooking, and roughly how much will the two dishes cost in total?*
• **Cho bàn em xin thêm hai chén muối tiêu chanh ớt xanh nhé ạ!** — *Could our table please have two more small saucers of lime-pepper-salt with green chili?*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy áp dụng ngay vốn từ về cân nặng, cách chế biến hấp sả – nướng mỡ hành và xác nhận tổng tiền vào kịch bản luyện nói AI **Chọn hải sản tại quán ăn ven biển Đà Nẵng** (trình độ A2).

---

*Ảnh: [Daderot](https://commons.wikimedia.org/wiki/File:Seafood_in_Han_Market_-_Da_Nang,_Vietnam_-_DSC02382.JPG) · CC0.*',
    '## Cultural Origins and Context

Blessed with sweeping beaches from Son Tra Peninsula past My Khe and Non Nuoc—and supplied daily by fishing boats docking early at Tho Quang Fishing Port—Da Nang has cultivated a vibrant open-air coastal seafood culture. As afternoon heat softens and sea breezes sweep along Vo Nguyen Giap and Hoang Sa boulevards, neighborhood seafood spots and family restaurants light up for evening gatherings.

What makes Da Nang''s seaside dining distinctive is that ordering rarely happens solely from a printed menu at the table; instead, guests walk up to front-of-house aerated tanks and basins to choose live catch in person before picking how each dish will be cooked.

## Distinct Local Characteristics

Pricing at Da Nang seafood restaurants typically follows two transparent formats. Everyday favorites—such as lemongrass-steamed clams (ngheu hap sa), ginger-steamed baby squid, scallop shells grilled with scallion oil and peanuts, or seafood rice porridge—are often priced **per plate or portion** on the menu. Larger live items—such as tiger prawns, crabs, grouper, or thick cuttlefish—are sold **by weight** per kilogram (mot ky / mot can) or per 100 grams (mot lang) posted on a daily market-price board.

Once diners choose their catch and watch the digital scale reading right at the tank counter, the kitchen prepares it to order: **steamed with lemongrass or ginger** to highlight natural briny sweetness, **charcoal-grilled plain (nuong moi)** or **with scallion oil (nuong mo hanh)**, or **wok-tossed in tangy tamarind glaze (rang me)**. Reputable Da Nang eateries normally include standard cooking in the posted price or state any extra preparation fee upfront.

## Real-Life Experiences in Da Nang

For foreign learners of Vietnamese, standing beside the seafood tanks with a server—picking half a kilogram of prawns and a bowl of steamed clams while confirming the weight on the scale—turns numbers, units, and culinary verbs into an engaging real-world conversation. Local staff gladly advise how to spot firm-fleshed crabs or boneless fish fillets.

Back at the table, dishes arrive with small saucers of lime-pepper-salt dip accented with crushed green chili, creating a relaxed, social meal beside the sound of ocean waves.

## Communication Etiquette and Addressing

Clear upfront confirmation keeps coastal seafood dining pleasant for everyone. Before the staff nets live seafood onto the scale, ask politely for today''s per-kilogram price, verify the weighed amount together, and ask whether preparation is included ("Gia nay da tinh cong che bien chua anh/chi?").

Reviewing the itemized bill against the agreed weights before paying is standard, courteous practice among Da Nang locals and visitors alike.

## Practical Conversational Sentences

• **Anh ơi, tôm sú bơi trong hồ hôm nay tính giá bao nhiêu tiền một ký vậy ạ?** — *Excuse me, how much per kilogram are the live tiger prawns in the tank today?*
• **Anh cân giúp em nửa ký tôm sú làm món hấp sả và một đĩa nghêu hấp nhé ạ.** — *Please weigh half a kilogram of tiger prawns steamed with lemongrass, plus one plate of steamed clams.*
• **Giá niêm yết này đã bao gồm công chế biến chưa anh, và tổng cộng hai món khoảng bao nhiêu tiền ạ?** — *Does this posted price already include cooking, and roughly how much will the two dishes cost in total?*
• **Cho bàn em xin thêm hai chén muối tiêu chanh ớt xanh nhé ạ!** — *Could our table please have two more small saucers of lime-pepper-salt with green chili?*

## Practice with the AI Roleplay Scenario

Practice weighing, choosing cooking styles, and confirming total costs in Vietnamese with the A2 AI roleplay scenario **Selecting Fresh Seafood at a Da Nang Coastal Restaurant**.

---

*Image: [Daderot](https://commons.wikimedia.org/wiki/File:Seafood_in_Han_Market_-_Da_Nang,_Vietnam_-_DSC02382.JPG) · CC0.*',
    'culinary',
    'Ẩm thực',
    'Miền Trung',
    'Đà Nẵng',
    'danang',
    'Ban biên tập HolaVietnamese',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Culture & Language Editorial Team',
    '9 phút đọc',
    '9 phút đọc',
    '9 min read',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/a/a0/Seafood_in_Han_Market_-_Da_Nang%2C_Vietnam_-_DSC02382.JPG/1280px-Seafood_in_Han_Market_-_Da_Nang%2C_Vietnam_-_DSC02382.JPG',
    'A2',
    'food',
    'PUBLISHED',
    0,
    0,
    CURRENT_TIMESTAMP(6),
    '[{"word":"hải sản tươi sống","pronunciation":"","meaning":"live / fresh seafood","context":"Tôm, cua, ghẹ, mực, nghêu còn bơi hoặc tươi nguyên trong bể sục khí tại quán."},{"word":"tính theo ký / theo cân","pronunciation":"","meaning":"priced per kilogram","context":"Cách tính giá phổ biến đối với tôm, cua, ghẹ, cá lớn tại quán hải sản."},{"word":"bảng giá niêm yết","pronunciation":"","meaning":"posted price board","context":"Bảng ghi rõ đơn giá từng loại hải sản trong ngày đặt cạnh khu bể chọn món."},{"word":"hấp sả","pronunciation":"","meaning":"steamed with lemongrass","context":"Cách chế biến thanh nhẹ giữ nguyên độ ngọt tự nhiên của tôm, nghêu, mực."},{"word":"nướng mỡ hành","pronunciation":"","meaning":"grilled with scallion oil and crushed peanuts","context":"Kiểu nướng thơm bùi rất được ưa chuộng cho sò điệp, hàu, ốc biển."},{"word":"rang me","pronunciation":"","meaning":"wok-fried in sweet-sour tamarind sauce","context":"Cách chế biến sốt chua ngọt đậm đà thường dùng cho cua, ghẹ hoặc tôm."},{"word":"công chế biến","pronunciation":"","meaning":"cooking / preparation fee","context":"Khoản phí cần hỏi rõ xem đã gộp trong giá cân hải sản hay tính riêng."},{"word":"muối tiêu chanh","pronunciation":"","meaning":"salt, black pepper, and fresh lime dip","context":"Đồ chấm kinh điển không thể thiếu khi ăn hải sản hấp hoặc nướng tại miền Trung."},{"word":"nửa ký (500 gram)","pronunciation":"","meaning":"half a kilogram (500g)","context":"Khẩu phần hải sản vừa vặn thường gọi cho bàn từ hai đến ba người."},{"word":"kiểm tra hóa đơn","pronunciation":"","meaning":"to check the itemized bill","context":"Thói quen đối chiếu số cân và đơn giá lịch sự trước khi thanh toán."}]',
    '["le-hoi-cau-ngu-da-nang"]'
)
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    title_vi = VALUES(title_vi),
    title_en = VALUES(title_en),
    subtitle = VALUES(subtitle),
    subtitle_vi = VALUES(subtitle_vi),
    subtitle_en = VALUES(subtitle_en),
    summary = VALUES(summary),
    summary_vi = VALUES(summary_vi),
    summary_en = VALUES(summary_en),
    content = VALUES(content),
    content_vi = VALUES(content_vi),
    content_en = VALUES(content_en),
    category_id = VALUES(category_id),
    category_name = VALUES(category_name),
    region = VALUES(region),
    destination = VALUES(destination),
    destination_id = VALUES(destination_id),
    author = VALUES(author),
    author_role = VALUES(author_role),
    author_role_vi = VALUES(author_role_vi),
    author_role_en = VALUES(author_role_en),
    read_time = VALUES(read_time),
    read_time_vi = VALUES(read_time_vi),
    read_time_en = VALUES(read_time_en),
    cover_image = VALUES(cover_image),
    recommended_level = VALUES(recommended_level),
    topic = VALUES(topic),
    status = CASE WHEN status IN ('ARCHIVED', 'IN_REVIEW') THEN status ELSE VALUES(status) END,
    is_featured = VALUES(is_featured),
    published_at = COALESCE(published_at, VALUES(published_at)),
    useful_phrases = VALUES(useful_phrases),
    related_article_ids = VALUES(related_article_ids);

-- ----------------------------------------------------------------------------
-- Article : kham-pha-hoi-an (REUSED SEED ID - UPDATE)
-- Dest    : Hội An [slug: hoi-an, filter: hoian]
-- Words   : VI=921 words | EN=707 words | Phrases=10
-- Sources : https://vietnam.travel/things-to-do/the-best-ways-to-explore-the-ancient-town-of-hoi-an/ | https://dsvh.gov.vn/ | https://vi.wikipedia.org/wiki/Ph%E1%BB%91_c%E1%BB%95_H%E1%BB%99i_An
-- Image   : File:Hoi An Full Moon Festival.jpg (CC BY-SA 4.0, Author: Christophe95)
--           File page: https://commons.wikimedia.org/wiki/File:Hoi_An_Full_Moon_Festival.jpg
--           Direct   : https://upload.wikimedia.org/wikipedia/commons/thumb/7/78/Hoi_An_Full_Moon_Festival.jpg/1280px-Hoi_An_Full_Moon_Festival.jpg
-- ----------------------------------------------------------------------------
INSERT INTO culture_articles (
    id, title, title_vi, title_en,
    subtitle, subtitle_vi, subtitle_en,
    summary, summary_vi, summary_en,
    content, content_vi, content_en,
    category_id, category_name,
    region, destination, destination_id,
    author, author_role, author_role_vi, author_role_en,
    read_time, read_time_vi, read_time_en,
    cover_image, recommended_level, topic,
    status, is_featured, views, published_at,
    useful_phrases, related_article_ids
)
VALUES (
    'kham-pha-hoi-an',
    'Đêm rằm phố cổ Hội An: Nghề làm đèn lồng truyền thống và ánh hoa đăng sông Hoài',
    'Đêm rằm phố cổ Hội An: Nghề làm đèn lồng truyền thống và ánh hoa đăng sông Hoài',
    'Full-Moon Nights in Hoi An Ancient Town: Traditional Lantern Craft and River Lanterns',
    'Từ thương cảng quốc tế thế kỷ XVII đến khung tre bọc lụa thủ công thắp sáng đôi bờ sông Hoài mỗi tối mười bốn âm lịch.',
    'Từ thương cảng quốc tế thế kỷ XVII đến khung tre bọc lụa thủ công thắp sáng đôi bờ sông Hoài mỗi tối mười bốn âm lịch.',
    'From a seventeenth-century maritime port to bamboo-and-silk lanterns illuminating the Hoai River every fourteenth lunar evening.',
    'Tìm hiểu chiều sâu di sản thương cảng cổ Hội An, quy trình chế tác đèn lồng tre bọc lụa của các nghệ nhân phố Hội, nét sinh hoạt văn hóa Đêm phố cổ tắt đèn điện mỗi rằm âm lịch và cách thả hoa đăng, tham quan có trách nhiệm với môi trường sông Hoài.',
    'Tìm hiểu chiều sâu di sản thương cảng cổ Hội An, quy trình chế tác đèn lồng tre bọc lụa của các nghệ nhân phố Hội, nét sinh hoạt văn hóa Đêm phố cổ tắt đèn điện mỗi rằm âm lịch và cách thả hoa đăng, tham quan có trách nhiệm với môi trường sông Hoài.',
    'Explore Hoi An’s historic trading-port heritage, the bamboo-and-silk artistry behind traditional Hoi An lanterns, the monthly fourteenth-lunar-night Old Town celebration, and eco-conscious participation along the Hoai River.',
    '## Nguồn gốc và bối cảnh văn hóa

Từ thế kỷ XVI đến thế kỷ XVIII, Hội An (Quảng Nam) từng là thương cảng quốc tế sầm uất bậc nhất vùng Đông Nam Á, nơi thuyền buôn Việt Nam giao thương tơ lụa, gốm sứ, trầm hương cùng thương nhân Nhật Bản, Trung Hoa và phương Tây. Quần thể kiến trúc nhà gỗ mái ngói âm dương, hội quán và Chùa Cầu bên nhánh sông Thu Bồn đã được UNESCO công nhận là Di sản văn hóa thế giới vào năm 1999.

Trong dòng chảy giao thoa văn hóa ấy, chiếc **đèn lồng Hội An** hình thành và được các thế hệ nghệ nhân bản địa cải tiến thành sản phẩm thủ công mang hồn cốt riêng của phố Hội. Từ năm 1998, chính quyền và cộng đồng cư dân địa phương khởi xướng chương trình tái hiện **"Đêm phố cổ"** vào tối ngày 14 âm lịch hằng tháng, biến ánh sáng đèn lồng thành biểu tượng văn hóa sống động của đô thị di sản.

## Đặc trưng văn hóa địa phương

Một chiếc đèn lồng Hội An truyền thống đòi hỏi sự phối hợp khéo léo giữa hai nguyên liệu bản địa là **tre già** và **vải lụa**. Tre phải chọn loại tre già, ngâm nước muối nhiều ngày rồi phơi khô để chống mối mọt và giữ độ dẻo dai khi uốn thành các dáng đèn tỏi, đèn tròn, đèn kim cương hay đèn lục giác, đồng thời có thể xếp gọn lại như chiếc ô khi vận chuyển đi xa.

Khung tre sau đó được nghệ nhân cắt dán từng múi vải lụa tơ tằm hoặc gấm dệt hoa văn căng phẳng, khi thắp sáng bên trong tỏa ra ánh vàng cam, đỏ thẫm hoặc xanh ngọc dịu ấm chứ không chói gắt. Vào tối 14 âm lịch hằng tháng, các tuyến phố quanh Chùa Cầu, Bạch Đằng, Nguyễn Thái Học đồng loạt tắt đèn huỳnh quang hiện đại, dành không gian cho người đi bộ nghe hát bài chòi, thưởng trà và thả những chiếc **hoa đăng bằng giấy** nhỏ trên dòng sông Hoài gửi gắm ước nguyện bình an.

## Trải nghiệm thực tế tại Hội An

Ban ngày tại Hội An, người nước ngoài có thể đăng ký buổi học ngắn từ 1 đến 2 giờ tại xưởng của nghệ nhân làm đèn lồng để tự tay chọn màu lụa, quét hồ dán từng múi vải lên khung tre và gấp gọn chiếc đèn mang về làm kỷ niệm.

Khi màn đêm buông xuống, tản bộ chậm rãi qua dãy nhà tường vàng rêu phong lung linh ánh lồng đèn và lắng nghe tiếng hô thai bài chòi rộn rã bên bờ sông Hoài tạo nên trải nghiệm văn hóa rất khó quên.

## Văn hóa giao tiếp và ứng xử

Phố cổ Hội An là khu di sản sống nơi hàng nghìn hộ gia đình vẫn sinh hoạt hằng ngày chứ không phải phim trường khép kín. Khi tham quan đêm rằm hoặc ghé xưởng đèn lồng, du khách nên giữ giọng nói vừa phải, tôn trọng khung giờ đi bộ không xe cơ giới và tránh đứng chắn lối ra vào các cửa hiệu nhỏ để chụp ảnh quá lâu.

Nếu tham gia thả hoa đăng trên sông Hoài, hãy chỉ chọn loại **hoa đăng giấy truyền thống không chứa xốp nhựa** và mua từ những người bán được quy hoạch để góp phần bảo vệ dòng sông sạch đẹp.

## Mẫu câu giao tiếp thực tế

• **Chú ơi, vì sao nan tre làm khung đèn lồng phải được ngâm nước muối trước khi uốn vậy ạ?** — *Uncle, why do the bamboo ribs for lantern frames need to be soaked in salt water before bending?*
• **Con muốn đăng ký tự tay dán một chiếc đèn lồng dáng củ tỏi bọc lụa màu vàng ấm thì mất khoảng bao lâu ạ?** — *If I sign up to paste a garlic-shaped lantern in warm yellow silk myself, roughly how long will it take?*
• **Chiếc đèn lồng này sau khi làm xong có thể xếp gọn lại để mang lên máy bay được không chú?** — *Once finished, can this lantern be folded flat so I can carry it onto an airplane?*
• **Vào đêm mười bốn âm lịch, mình nên chọn hoa đăng bằng giấy như thế nào để không gây ô nhiễm sông Hoài ạ?** — *On the fourteenth lunar night, what kind of paper river lantern should we choose so we do not pollute the Hoai River?*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy vận dụng ngay nhóm từ vựng về khung tre, vải lụa, dáng đèn và quy trình dán đèn vào kịch bản luyện nói AI **Trò chuyện với nghệ nhân và trải nghiệm làm đèn lồng Hội An** (trình độ B1).

---

*Ảnh: [Christophe95](https://commons.wikimedia.org/wiki/File:Hoi_An_Full_Moon_Festival.jpg) · [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).*',
    '## Nguồn gốc và bối cảnh văn hóa

Từ thế kỷ XVI đến thế kỷ XVIII, Hội An (Quảng Nam) từng là thương cảng quốc tế sầm uất bậc nhất vùng Đông Nam Á, nơi thuyền buôn Việt Nam giao thương tơ lụa, gốm sứ, trầm hương cùng thương nhân Nhật Bản, Trung Hoa và phương Tây. Quần thể kiến trúc nhà gỗ mái ngói âm dương, hội quán và Chùa Cầu bên nhánh sông Thu Bồn đã được UNESCO công nhận là Di sản văn hóa thế giới vào năm 1999.

Trong dòng chảy giao thoa văn hóa ấy, chiếc **đèn lồng Hội An** hình thành và được các thế hệ nghệ nhân bản địa cải tiến thành sản phẩm thủ công mang hồn cốt riêng của phố Hội. Từ năm 1998, chính quyền và cộng đồng cư dân địa phương khởi xướng chương trình tái hiện **"Đêm phố cổ"** vào tối ngày 14 âm lịch hằng tháng, biến ánh sáng đèn lồng thành biểu tượng văn hóa sống động của đô thị di sản.

## Đặc trưng văn hóa địa phương

Một chiếc đèn lồng Hội An truyền thống đòi hỏi sự phối hợp khéo léo giữa hai nguyên liệu bản địa là **tre già** và **vải lụa**. Tre phải chọn loại tre già, ngâm nước muối nhiều ngày rồi phơi khô để chống mối mọt và giữ độ dẻo dai khi uốn thành các dáng đèn tỏi, đèn tròn, đèn kim cương hay đèn lục giác, đồng thời có thể xếp gọn lại như chiếc ô khi vận chuyển đi xa.

Khung tre sau đó được nghệ nhân cắt dán từng múi vải lụa tơ tằm hoặc gấm dệt hoa văn căng phẳng, khi thắp sáng bên trong tỏa ra ánh vàng cam, đỏ thẫm hoặc xanh ngọc dịu ấm chứ không chói gắt. Vào tối 14 âm lịch hằng tháng, các tuyến phố quanh Chùa Cầu, Bạch Đằng, Nguyễn Thái Học đồng loạt tắt đèn huỳnh quang hiện đại, dành không gian cho người đi bộ nghe hát bài chòi, thưởng trà và thả những chiếc **hoa đăng bằng giấy** nhỏ trên dòng sông Hoài gửi gắm ước nguyện bình an.

## Trải nghiệm thực tế tại Hội An

Ban ngày tại Hội An, người nước ngoài có thể đăng ký buổi học ngắn từ 1 đến 2 giờ tại xưởng của nghệ nhân làm đèn lồng để tự tay chọn màu lụa, quét hồ dán từng múi vải lên khung tre và gấp gọn chiếc đèn mang về làm kỷ niệm.

Khi màn đêm buông xuống, tản bộ chậm rãi qua dãy nhà tường vàng rêu phong lung linh ánh lồng đèn và lắng nghe tiếng hô thai bài chòi rộn rã bên bờ sông Hoài tạo nên trải nghiệm văn hóa rất khó quên.

## Văn hóa giao tiếp và ứng xử

Phố cổ Hội An là khu di sản sống nơi hàng nghìn hộ gia đình vẫn sinh hoạt hằng ngày chứ không phải phim trường khép kín. Khi tham quan đêm rằm hoặc ghé xưởng đèn lồng, du khách nên giữ giọng nói vừa phải, tôn trọng khung giờ đi bộ không xe cơ giới và tránh đứng chắn lối ra vào các cửa hiệu nhỏ để chụp ảnh quá lâu.

Nếu tham gia thả hoa đăng trên sông Hoài, hãy chỉ chọn loại **hoa đăng giấy truyền thống không chứa xốp nhựa** và mua từ những người bán được quy hoạch để góp phần bảo vệ dòng sông sạch đẹp.

## Mẫu câu giao tiếp thực tế

• **Chú ơi, vì sao nan tre làm khung đèn lồng phải được ngâm nước muối trước khi uốn vậy ạ?** — *Uncle, why do the bamboo ribs for lantern frames need to be soaked in salt water before bending?*
• **Con muốn đăng ký tự tay dán một chiếc đèn lồng dáng củ tỏi bọc lụa màu vàng ấm thì mất khoảng bao lâu ạ?** — *If I sign up to paste a garlic-shaped lantern in warm yellow silk myself, roughly how long will it take?*
• **Chiếc đèn lồng này sau khi làm xong có thể xếp gọn lại để mang lên máy bay được không chú?** — *Once finished, can this lantern be folded flat so I can carry it onto an airplane?*
• **Vào đêm mười bốn âm lịch, mình nên chọn hoa đăng bằng giấy như thế nào để không gây ô nhiễm sông Hoài ạ?** — *On the fourteenth lunar night, what kind of paper river lantern should we choose so we do not pollute the Hoai River?*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy vận dụng ngay nhóm từ vựng về khung tre, vải lụa, dáng đèn và quy trình dán đèn vào kịch bản luyện nói AI **Trò chuyện với nghệ nhân và trải nghiệm làm đèn lồng Hội An** (trình độ B1).

---

*Ảnh: [Christophe95](https://commons.wikimedia.org/wiki/File:Hoi_An_Full_Moon_Festival.jpg) · [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).*',
    '## Cultural Origins and Context

Between the sixteenth and eighteenth centuries, Hoi An (Quang Nam Province) flourished as one of Southeast Asia''s busiest international maritime trading ports, where Vietnamese merchants exchanged silk, ceramics, and agarwood with Japanese, Chinese, and European traders. Its remarkably intact timber shophouses, assembly halls, and Japanese Covered Bridge beside the Thu Bon River earned UNESCO World Heritage inscription in 1999.

Out of centuries of cultural exchange, local craftspeople refined the **Hoi An lantern** into a signature folk art distinct in structure and warmth. Since 1998, residents and heritage authorities have celebrated **"Ancient Town Night" (Dem pho co)** every 14th evening of the lunar month, dimming modern streetlights so traditional lanterns illuminate the historic quarter.

## Distinct Local Characteristics

Crafting a traditional Hoi An lantern unites two classic materials: **mature bamboo (tre gia)** and **woven silk (vai lua)**. Artisans soak mature bamboo strips in salt water for days before drying them to prevent woodborers while giving the ribs enough flexibility to bend into garlic-bulb, round, diamond, or hexagonal silhouettes—cleverly engineered to fold flat like an umbrella for travel.

Segments of silk or brocade are stretched taut across each bamboo rib with natural adhesive so internal light diffuses in warm amber, crimson, or jade tones. On the 14th lunar night each month, streets along Bach Dang and Nguyen Thai Hoc switch off harsh electric signage and close to motor traffic, inviting pedestrians to enjoy folk *bai choi* singing and float small folded **paper river lanterns (hoa dang)** upon the Hoai River with wishes for family peace.

## Real-Life Experiences in Hoi An

During the daytime, foreign learners can join a one- to two-hour hands-on workshop at a family lantern studio in Hoi An, choosing silk colors, brushing paste carefully along bamboo ribs, trimming edges, and folding their own handmade lantern into luggage.

After dusk, strolling past ochre-yellow walls glowing beneath clusters of silk lanterns while listening to riverside folk melodies offers one of Central Vietnam''s most atmospheric cultural moments.

## Communication Etiquette and Addressing

Hoi An Ancient Town is a living residential neighborhood rather than a closed museum set. When walking through lantern-lit lanes or visiting workshops, keep voices considerate near private doorways, observe pedestrian-only hours, and avoid blocking narrow shopfronts for extended photo shoots.

If releasing a river lantern on the Hoai River, choose **biodegradable paper lanterns free of foam or plastic bases** to help local boat crews keep the waterway clean.

## Practical Conversational Sentences

• **Chú ơi, vì sao nan tre làm khung đèn lồng phải được ngâm nước muối trước khi uốn vậy ạ?** — *Uncle, why do the bamboo ribs for lantern frames need to be soaked in salt water before bending?*
• **Con muốn đăng ký tự tay dán một chiếc đèn lồng dáng củ tỏi bọc lụa màu vàng ấm thì mất khoảng bao lâu ạ?** — *If I sign up to paste a garlic-shaped lantern in warm yellow silk myself, roughly how long will it take?*
• **Chiếc đèn lồng này sau khi làm xong có thể xếp gọn lại để mang lên máy bay được không chú?** — *Once finished, can this lantern be folded flat so I can carry it onto an airplane?*
• **Vào đêm mười bốn âm lịch, mình nên chọn hoa đăng bằng giấy như thế nào để không gây ô nhiễm sông Hoài ạ?** — *On the fourteenth lunar night, what kind of paper river lantern should we choose so we do not pollute the Hoai River?*

## Practice with the AI Roleplay Scenario

Put your craft vocabulary into conversation in the B1 AI roleplay scenario **Chatting with an Artisan and Making a Hoi An Lantern**, where you will ask about salt-cured bamboo frames, silk color meanings, workshop steps, duration, and folding your lantern to take home.

---

*Image: [Christophe95](https://commons.wikimedia.org/wiki/File:Hoi_An_Full_Moon_Festival.jpg) · [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).*',
    'tradition',
    'Lễ hội & Phong tục',
    'Miền Trung',
    'Hội An',
    'hoian',
    'Ban biên tập HolaVietnamese',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Culture & Language Editorial Team',
    '9 phút đọc',
    '9 phút đọc',
    '9 min read',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/7/78/Hoi_An_Full_Moon_Festival.jpg/1280px-Hoi_An_Full_Moon_Festival.jpg',
    'B1',
    'heritage',
    'PUBLISHED',
    1,
    0,
    CURRENT_TIMESTAMP(6),
    '[{"word":"đèn lồng Hội An","pronunciation":"","meaning":"traditional Hoi An bamboo-and-silk lantern","context":"Sản phẩm thủ công biểu tượng của phố cổ với khung tre xếp gọn được."},{"word":"đêm rằm phố cổ","pronunciation":"","meaning":"Ancient Town full-moon night","context":"Hoạt động văn hóa tối 14 âm lịch hằng tháng khi phố cổ tắt đèn điện và dành cho người đi bộ."},{"word":"hoa đăng","pronunciation":"","meaning":"floating paper river lantern","context":"Đèn giấy nhỏ thắp nến thả trên sông Hoài gửi gắm lời cầu chúc bình an."},{"word":"thương cảng cổ","pronunciation":"","meaning":"historic trading port","context":"Vai trò giao thương quốc tế sầm uất của Hội An từ thế kỷ XVI đến XVIII."},{"word":"khung tre","pronunciation":"","meaning":"bamboo lantern frame","context":"Phần xương đèn vót từ tre già đã ngâm nước muối chống mối mọt."},{"word":"vải lụa tơ tằm","pronunciation":"","meaning":"mulberry silk fabric","context":"Chất liệu bọc ngoài giúp ánh sáng đèn lồng tỏa ra dịu ấm và sang trọng."},{"word":"xếp gọn","pronunciation":"","meaning":"collapsible / foldable flat","context":"Thiết kế thông minh giúp du khách dễ dàng xếp đèn lồng vào hành lý."},{"word":"hát bài chòi","pronunciation":"","meaning":"Bai Choi folk singing game","context":"Di sản diễn xướng dân gian miền Trung thường tổ chức bên bờ sông Hoài buổi tối."},{"word":"phố đi bộ","pronunciation":"","meaning":"pedestrian-only street zone","context":"Khu vực trung tâm phố cổ hạn chế xe máy, ô tô theo khung giờ quy định."},{"word":"thân thiện môi trường","pronunciation":"","meaning":"eco-friendly / environmentally friendly","context":"Ưu tiên dùng hoa đăng giấy truyền thống không có đế xốp nhựa."}]',
    '["cao-lau-dau-an-am-thuc-hoi-an"]'
)
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    title_vi = VALUES(title_vi),
    title_en = VALUES(title_en),
    subtitle = VALUES(subtitle),
    subtitle_vi = VALUES(subtitle_vi),
    subtitle_en = VALUES(subtitle_en),
    summary = VALUES(summary),
    summary_vi = VALUES(summary_vi),
    summary_en = VALUES(summary_en),
    content = VALUES(content),
    content_vi = VALUES(content_vi),
    content_en = VALUES(content_en),
    category_id = VALUES(category_id),
    category_name = VALUES(category_name),
    region = VALUES(region),
    destination = VALUES(destination),
    destination_id = VALUES(destination_id),
    author = VALUES(author),
    author_role = VALUES(author_role),
    author_role_vi = VALUES(author_role_vi),
    author_role_en = VALUES(author_role_en),
    read_time = VALUES(read_time),
    read_time_vi = VALUES(read_time_vi),
    read_time_en = VALUES(read_time_en),
    cover_image = VALUES(cover_image),
    recommended_level = VALUES(recommended_level),
    topic = VALUES(topic),
    status = CASE WHEN status IN ('ARCHIVED', 'IN_REVIEW') THEN status ELSE VALUES(status) END,
    is_featured = VALUES(is_featured),
    published_at = COALESCE(published_at, VALUES(published_at)),
    useful_phrases = VALUES(useful_phrases),
    related_article_ids = VALUES(related_article_ids);

-- ----------------------------------------------------------------------------
-- Article : cao-lau-dau-an-am-thuc-hoi-an (NEW)
-- Dest    : Hội An [slug: hoi-an, filter: hoian]
-- Words   : VI=925 words | EN=712 words | Phrases=10
-- Sources : https://vietnam.travel/things-to-do/the-best-ways-to-explore-the-ancient-town-of-hoi-an/ | https://vietnamtourism.gov.vn/ | https://vi.wikipedia.org/wiki/Cao_l%E1%BA%A7u
-- Image   : File:Cao lầu in Hoi An.jpg (CC BY-SA 4.0, Author: Christophe95)
--           File page: https://commons.wikimedia.org/wiki/File:Cao_l%E1%BA%A7u_in_Hoi_An.jpg
--           Direct   : https://upload.wikimedia.org/wikipedia/commons/thumb/9/9e/Cao_l%E1%BA%A7u_in_Hoi_An.jpg/1280px-Cao_l%E1%BA%A7u_in_Hoi_An.jpg
-- ----------------------------------------------------------------------------
INSERT INTO culture_articles (
    id, title, title_vi, title_en,
    subtitle, subtitle_vi, subtitle_en,
    summary, summary_vi, summary_en,
    content, content_vi, content_en,
    category_id, category_name,
    region, destination, destination_id,
    author, author_role, author_role_vi, author_role_en,
    read_time, read_time_vi, read_time_en,
    cover_image, recommended_level, topic,
    status, is_featured, views, published_at,
    useful_phrases, related_article_ids
)
VALUES (
    'cao-lau-dau-an-am-thuc-hoi-an',
    'Cao lầu và dấu ấn ẩm thực riêng có của phố cổ Hội An',
    'Cao lầu và dấu ấn ẩm thực riêng có của phố cổ Hội An',
    'Cao Lau Noodles: The Unmistakable Culinary Signature of Hoi An Ancient Town',
    'Sợi mì gạo ngâm nước tro giòn dai, thịt xá xíu đậm vị và đĩa rau sống Trà Quế trong tô cao lầu phố Hội.',
    'Sợi mì gạo ngâm nước tro giòn dai, thịt xá xíu đậm vị và đĩa rau sống Trà Quế trong tô cao lầu phố Hội.',
    'Ash-kneaded golden rice noodles, savoury braised pork, crispy crackers, and Tra Que herbs found uniquely in Hoi An.',
    'Khám phá món cao lầu Hội An: sự khác biệt rõ rệt với phở hay mì Quảng, quy trình làm sợi cao lầu từ gạo ngâm nước tro củi và câu chuyện dân gian về giếng cổ Bá Lễ, cách trộn thịt xá xíu cùng tép bánh chiên giòn, rau Trà Quế và mẫu câu gọi món thực tế.',
    'Khám phá món cao lầu Hội An: sự khác biệt rõ rệt với phở hay mì Quảng, quy trình làm sợi cao lầu từ gạo ngâm nước tro củi và câu chuyện dân gian về giếng cổ Bá Lễ, cách trộn thịt xá xíu cùng tép bánh chiên giòn, rau Trà Quế và mẫu câu gọi món thực tế.',
    'Discover what sets Hoi An’s cao lau apart from pho and mi Quang—from rice flour kneaded with wood-ash water and folklore surrounding Ba Le Well to braised pork, crispy noodle squares, Tra Que herbs, and practical ordering phrases.',
    '## Nguồn gốc và bối cảnh văn hóa

Giữa kho tàng ẩm thực miền Trung phong phú, **cao lầu** là món ăn gắn chặt đến mức gần như chỉ gắn liền với riêng phố cổ Hội An. Theo các câu chuyện truyền miệng tại địa phương, cái tên "cao lầu" gợi nhớ thời thương cảng thế kỷ XVII–XVIII khi thực khách và thương nhân ngồi trên tầng lầu cao của các quán ăn phố cổ vừa thưởng thức tô mì đặc biệt vừa trông coi hàng hóa và ngắm thuyền bè dưới bến sông.

Về nguồn gốc lịch sử, dù có nhiều giả thuyết dân gian liên hệ hình thức món ăn với dấu ấn giao lưu thương nhân Hoa kiều hay Nhật Bản tại thương cảng xưa, các nhà nghiên cứu ẩm thực đều xác nhận cao lầu không phải bản sao của mì Trung Hoa hay mì Udon Nhật Bản mà là sáng tạo bản địa độc lập của người Hội An từ hạt gạo xứ Quảng.

## Đặc trưng văn hóa địa phương

Điểm làm nên linh hồn không thể trộn lẫn của cao lầu nằm ở **sợi mì màu vàng ngà, dày và có độ giòn dai sần sật** rất khác sợi phở mềm hay sợi mì Quảng. Theo nghề làm mì truyền thống tại Hội An, gạo thơm địa phương được ngâm với nước tro củi đốt từ cây tràm (tương truyền lấy từ Cù Lao Chàm) lọc kỹ, xay bột bằng nước ngọt mát — trong dân gian thường nhắc tới nước giếng cổ Bá Lễ như biểu tượng của nguồn nước ngầm sạch ít phèn tại phố Hội — rồi nhồi dẻo, cắt sợi và hấp chín nhiều lửa.

Khác với món nước chan ngập tô, một tô cao lầu đúng điệu chỉ rưới **vài muỗng nước sốt rim thịt đậm đà** vừa đủ thấm sợi mì. Phía trên xếp những lát thịt heo xá xíu rim ngũ vị mềm thơm, miếng cao lầu khô thái vuông chiên phồng giòn rụm (hoặc da heo chiên giòn), giá trụng và rau sống thơm mát từ làng rau Trà Quế như húng lủi, cải con, diếp cá. Khi ăn, thực khách vắt thêm lát chanh, dầm chút tương ớt Hội An xào cay thơm rồi trộn đều từ dưới lên.

## Trải nghiệm thực tế tại Hội An

Tại Hội An, du khách có thể thưởng thức cao lầu ở cả những gánh hàng lâu đời trong khu ẩm thực chợ Hội An lẫn các quán ăn nhà cổ trên đường Trần Phú, Phan Châu Trinh. Cảm giác gắp đũa sợi cao lầu dai nhẹ quyện miếng bánh chiên giòn tan và vị thơm nồng của tương ớt rim phố Hội tạo nên ấn tượng vị giác rất khác biệt.

Nhiều quán còn dọn kèm chén tương ớt xào riêng để khách tự nêm theo sức ăn cay của mình.

## Văn hóa giao tiếp và ứng xử

Khi gọi cao lầu tại quán phố cổ, bạn chỉ cần nêu rõ số lượng tô và các lưu ý cá nhân như không ăn rau diếp cá, thêm bánh chiên giòn hoặc để riêng tương ớt. Tương ớt Hội An xào tỏi sả rất thơm nhưng khá cay, vì vậy người mới thử lần đầu chỉ nên cho từng đầu đũa nhỏ rồi trộn đều.

Tại khu ẩm thực chợ Hội An, các quầy đều có bảng giá niêm yết công khai cho từng tô nên bạn hoàn toàn yên tâm hỏi giá và gọi thêm nước sả chanh hoặc nước thảo mộc Mót mát lành.

## Mẫu câu giao tiếp thực tế

• **Cô ơi, cho con một tô cao lầu truyền thống và để riêng tương ớt ra chén nhỏ giúp con nhé ạ.** — *Auntie, please give me one bowl of traditional cao lau and put the chili paste on the side in a small saucer.*
• **Sợi cao lầu ở Hội An làm từ nguyên liệu gì mà dai và có màu vàng đẹp vậy cô?** — *What are Hoi An cao lau noodles made from that gives them such a chewy texture and golden color, Auntie?*
• **Cô cho con gọi thêm một phần bánh chiên giòn và một ly nước sả chanh mát nhé ạ.** — *Could I also order an extra serving of crispy fried squares and a cold glass of lemongrass-lime tea?*
• **Cao lầu trộn đều với rau Trà Quế thơm ngon quá cô ơi, của con hết bao nhiêu tiền ạ?** — *The cao lau tossed with Tra Que herbs is delicious, Auntie—how much is my bill?*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy thực hành gọi món đặc sản phố Hội ngay trong kịch bản luyện nói AI **Gọi cao lầu tại quán ăn phố cổ Hội An** (trình độ A2) để luyện hỏi thành phần món ăn, dặn để riêng tương ớt, gọi thêm thức uống thảo mộc và thanh toán.

---

*Ảnh: [Christophe95](https://commons.wikimedia.org/wiki/File:Cao_l%E1%BA%A7u_in_Hoi_An.jpg) · [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).*',
    '## Nguồn gốc và bối cảnh văn hóa

Giữa kho tàng ẩm thực miền Trung phong phú, **cao lầu** là món ăn gắn chặt đến mức gần như chỉ gắn liền với riêng phố cổ Hội An. Theo các câu chuyện truyền miệng tại địa phương, cái tên "cao lầu" gợi nhớ thời thương cảng thế kỷ XVII–XVIII khi thực khách và thương nhân ngồi trên tầng lầu cao của các quán ăn phố cổ vừa thưởng thức tô mì đặc biệt vừa trông coi hàng hóa và ngắm thuyền bè dưới bến sông.

Về nguồn gốc lịch sử, dù có nhiều giả thuyết dân gian liên hệ hình thức món ăn với dấu ấn giao lưu thương nhân Hoa kiều hay Nhật Bản tại thương cảng xưa, các nhà nghiên cứu ẩm thực đều xác nhận cao lầu không phải bản sao của mì Trung Hoa hay mì Udon Nhật Bản mà là sáng tạo bản địa độc lập của người Hội An từ hạt gạo xứ Quảng.

## Đặc trưng văn hóa địa phương

Điểm làm nên linh hồn không thể trộn lẫn của cao lầu nằm ở **sợi mì màu vàng ngà, dày và có độ giòn dai sần sật** rất khác sợi phở mềm hay sợi mì Quảng. Theo nghề làm mì truyền thống tại Hội An, gạo thơm địa phương được ngâm với nước tro củi đốt từ cây tràm (tương truyền lấy từ Cù Lao Chàm) lọc kỹ, xay bột bằng nước ngọt mát — trong dân gian thường nhắc tới nước giếng cổ Bá Lễ như biểu tượng của nguồn nước ngầm sạch ít phèn tại phố Hội — rồi nhồi dẻo, cắt sợi và hấp chín nhiều lửa.

Khác với món nước chan ngập tô, một tô cao lầu đúng điệu chỉ rưới **vài muỗng nước sốt rim thịt đậm đà** vừa đủ thấm sợi mì. Phía trên xếp những lát thịt heo xá xíu rim ngũ vị mềm thơm, miếng cao lầu khô thái vuông chiên phồng giòn rụm (hoặc da heo chiên giòn), giá trụng và rau sống thơm mát từ làng rau Trà Quế như húng lủi, cải con, diếp cá. Khi ăn, thực khách vắt thêm lát chanh, dầm chút tương ớt Hội An xào cay thơm rồi trộn đều từ dưới lên.

## Trải nghiệm thực tế tại Hội An

Tại Hội An, du khách có thể thưởng thức cao lầu ở cả những gánh hàng lâu đời trong khu ẩm thực chợ Hội An lẫn các quán ăn nhà cổ trên đường Trần Phú, Phan Châu Trinh. Cảm giác gắp đũa sợi cao lầu dai nhẹ quyện miếng bánh chiên giòn tan và vị thơm nồng của tương ớt rim phố Hội tạo nên ấn tượng vị giác rất khác biệt.

Nhiều quán còn dọn kèm chén tương ớt xào riêng để khách tự nêm theo sức ăn cay của mình.

## Văn hóa giao tiếp và ứng xử

Khi gọi cao lầu tại quán phố cổ, bạn chỉ cần nêu rõ số lượng tô và các lưu ý cá nhân như không ăn rau diếp cá, thêm bánh chiên giòn hoặc để riêng tương ớt. Tương ớt Hội An xào tỏi sả rất thơm nhưng khá cay, vì vậy người mới thử lần đầu chỉ nên cho từng đầu đũa nhỏ rồi trộn đều.

Tại khu ẩm thực chợ Hội An, các quầy đều có bảng giá niêm yết công khai cho từng tô nên bạn hoàn toàn yên tâm hỏi giá và gọi thêm nước sả chanh hoặc nước thảo mộc Mót mát lành.

## Mẫu câu giao tiếp thực tế

• **Cô ơi, cho con một tô cao lầu truyền thống và để riêng tương ớt ra chén nhỏ giúp con nhé ạ.** — *Auntie, please give me one bowl of traditional cao lau and put the chili paste on the side in a small saucer.*
• **Sợi cao lầu ở Hội An làm từ nguyên liệu gì mà dai và có màu vàng đẹp vậy cô?** — *What are Hoi An cao lau noodles made from that gives them such a chewy texture and golden color, Auntie?*
• **Cô cho con gọi thêm một phần bánh chiên giòn và một ly nước sả chanh mát nhé ạ.** — *Could I also order an extra serving of crispy fried squares and a cold glass of lemongrass-lime tea?*
• **Cao lầu trộn đều với rau Trà Quế thơm ngon quá cô ơi, của con hết bao nhiêu tiền ạ?** — *The cao lau tossed with Tra Que herbs is delicious, Auntie—how much is my bill?*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy thực hành gọi món đặc sản phố Hội ngay trong kịch bản luyện nói AI **Gọi cao lầu tại quán ăn phố cổ Hội An** (trình độ A2) để luyện hỏi thành phần món ăn, dặn để riêng tương ớt, gọi thêm thức uống thảo mộc và thanh toán.

---

*Ảnh: [Christophe95](https://commons.wikimedia.org/wiki/File:Cao_l%E1%BA%A7u_in_Hoi_An.jpg) · [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).*',
    '## Cultural Origins and Context

Among Central Vietnam''s many noodle dishes, **cao lau** stands out as a culinary emblem tied almost exclusively to Hoi An Ancient Town. Local oral tradition recalls seventeenth- and eighteenth-century port days when merchants dined on the upper floors (*cao lau* literally means "high story/pavilion") of timber shophouses so they could enjoy a savoury bowl while keeping watch over their goods and boats below.

While popular folklore often notes visual echoes of Chinese char-siu pork or Japanese udon from Hoi An''s cosmopolitan port era, culinary historians emphasize that cao lau is neither a Chinese nor a Japanese dish—it is an authentic indigenous creation crafted from Quang Nam rice and local seasoning techniques.

## Distinct Local Characteristics

Cao lau''s defining feature is its **golden-ivory rice noodle with a springy, chewy bite** unlike soft pho or flat mi Quang ribbons. Traditional Hoi An noodle makers soak fragrant local rice in filtered wood-ash lye water (historically associated in local lore with melaleuca ash from the Cham Islands) and grind the paste with pure, low-alum well water—famously symbolized in town tradition by ancient Ba Le Well—before kneading, slicing, and steaming the strands multiple times.

Unlike broth-filled noodle soups, cao lau is served with **only a few spoonfuls of concentrated savoury braising jus** at the bottom of the bowl. Toppings include fragrant five-spice braised pork slices (thit xa xiu), crispy deep-fried squares of dried cao lau dough, blanched bean sprouts, and aromatic greens from nearby Tra Que Vegetable Village. Diners squeeze fresh lime, add a dab of Hoi An sautéed chili paste, and toss thoroughly before eating.

## Real-Life Experiences in Hoi An

Visitors in Hoi An can savor cao lau everywhere from heritage stalls inside Hoi An Central Market''s food hall to timber-framed family eateries along Tran Phu and Phan Chau Trinh streets. Every bite contrasts chewy ash-steamed noodles with shattering crisp crackers, fresh herbs, and smoky-sweet chili paste.

Most shops place the jar of house-made sautéed chili sauce on the table so guests can season their bowl gradually.

## Communication Etiquette and Addressing

Ordering cao lau is simple and welcoming: specify the number of bowls along with any customization—such as chili on the side, extra crispy crackers, or omitting strong herbs like fish-mint leaves. Because Hoi An''s sautéed chili paste packs concentrated heat, add just a tiny tip of a chopstick first before tossing.

Inside Hoi An Market and Old Town eateries, per-bowl prices are clearly posted, making it easy to pair your cao lau with a refreshing glass of lemongrass-lime herbal tea.

## Practical Conversational Sentences

• **Cô ơi, cho con một tô cao lầu truyền thống và để riêng tương ớt ra chén nhỏ giúp con nhé ạ.** — *Auntie, please give me one bowl of traditional cao lau and put the chili paste on the side in a small saucer.*
• **Sợi cao lầu ở Hội An làm từ nguyên liệu gì mà dai và có màu vàng đẹp vậy cô?** — *What are Hoi An cao lau noodles made from that gives them such a chewy texture and golden color, Auntie?*
• **Cô cho con gọi thêm một phần bánh chiên giòn và một ly nước sả chanh mát nhé ạ.** — *Could I also order an extra serving of crispy fried squares and a cold glass of lemongrass-lime tea?*
• **Cao lầu trộn đều với rau Trà Quế thơm ngon quá cô ơi, của con hết bao nhiêu tiền ạ?** — *The cao lau tossed with Tra Que herbs is delicious, Auntie—how much is my bill?*

## Practice with the AI Roleplay Scenario

Practice ordering Hoi An''s signature bowl in the A2 AI roleplay scenario **Ordering Cao Lau in Hoi An Ancient Town**, where you will ask what goes into cao lau, customize herbs and chili sauce, add a local herbal drink, and pay the bill.

---

*Image: [Christophe95](https://commons.wikimedia.org/wiki/File:Cao_l%E1%BA%A7u_in_Hoi_An.jpg) · [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).*',
    'culinary',
    'Ẩm thực',
    'Miền Trung',
    'Hội An',
    'hoian',
    'Ban biên tập HolaVietnamese',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Culture & Language Editorial Team',
    '9 phút đọc',
    '9 phút đọc',
    '9 min read',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/9/9e/Cao_l%E1%BA%A7u_in_Hoi_An.jpg/1280px-Cao_l%E1%BA%A7u_in_Hoi_An.jpg',
    'A2',
    'food',
    'PUBLISHED',
    0,
    0,
    CURRENT_TIMESTAMP(6),
    '[{"word":"cao lầu","pronunciation":"","meaning":"Hoi An specialty ash-steamed rice noodles","context":"Món mì trộn ít nước dùng đặc trưng riêng của phố cổ Hội An."},{"word":"nước tro củi","pronunciation":"","meaning":"filtered wood-ash lye water","context":"Nước ngâm gạo truyền thống tạo màu vàng ngà và độ dai giòn cho sợi cao lầu."},{"word":"thịt xá xíu","pronunciation":"","meaning":"five-spice braised pork slices","context":"Phần thịt heo nạc vai rim đậm đà thái lát mỏng xếp trên mặt tô cao lầu."},{"word":"bánh chiên giòn (da chiên)","pronunciation":"","meaning":"crispy fried noodle crackers","context":"Miếng bột cao lầu khô cắt vuông chiên phồng ăn kèm tạo độ giòn vui miệng."},{"word":"rau sống Trà Quế","pronunciation":"","meaning":"fresh herbs from Tra Que Vegetable Village","context":"Các loại rau thơm trồng hữu cơ nổi tiếng ngoại ô Hội An ăn kèm cao lầu."},{"word":"tương ớt Hội An","pronunciation":"","meaning":"Hoi An sautéed chili paste","context":"Loại tương ớt rim cà chua, tỏi, sả thơm nồng đặc sản của phố Hội."},{"word":"trộn đều","pronunciation":"","meaning":"to toss / mix thoroughly","context":"Thao tác đảo đều sợi mì với nước sốt dưới đáy tô và rau sống trước khi ăn."},{"word":"nước sốt đậm đà","pronunciation":"","meaning":"rich, savoury braising sauce","context":"Phần nước rim thịt chan vừa đủ thấm sợi cao lầu chứ không chan ngập như phở."},{"word":"để riêng ớt","pronunciation":"","meaning":"put chili on the side","context":"Yêu cầu hữu ích giúp người nước ngoài tự điều chỉnh độ cay vừa miệng."},{"word":"nước thảo mộc sả chanh","pronunciation":"","meaning":"lemongrass-lime herbal drink","context":"Thức uống thanh mát rất phổ biến trên các con phố đi bộ Hội An."}]',
    '["kham-pha-hoi-an"]'
)
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    title_vi = VALUES(title_vi),
    title_en = VALUES(title_en),
    subtitle = VALUES(subtitle),
    subtitle_vi = VALUES(subtitle_vi),
    subtitle_en = VALUES(subtitle_en),
    summary = VALUES(summary),
    summary_vi = VALUES(summary_vi),
    summary_en = VALUES(summary_en),
    content = VALUES(content),
    content_vi = VALUES(content_vi),
    content_en = VALUES(content_en),
    category_id = VALUES(category_id),
    category_name = VALUES(category_name),
    region = VALUES(region),
    destination = VALUES(destination),
    destination_id = VALUES(destination_id),
    author = VALUES(author),
    author_role = VALUES(author_role),
    author_role_vi = VALUES(author_role_vi),
    author_role_en = VALUES(author_role_en),
    read_time = VALUES(read_time),
    read_time_vi = VALUES(read_time_vi),
    read_time_en = VALUES(read_time_en),
    cover_image = VALUES(cover_image),
    recommended_level = VALUES(recommended_level),
    topic = VALUES(topic),
    status = CASE WHEN status IN ('ARCHIVED', 'IN_REVIEW') THEN status ELSE VALUES(status) END,
    is_featured = VALUES(is_featured),
    published_at = COALESCE(published_at, VALUES(published_at)),
    useful_phrases = VALUES(useful_phrases),
    related_article_ids = VALUES(related_article_ids);

-- ----------------------------------------------------------------------------
-- Article : di-san-thap-ba-po-nagar-nha-trang (NEW)
-- Dest    : Nha Trang [slug: nha-trang, filter: nha-trang]
-- Words   : VI=1055 words | EN=758 words | Phrases=10
-- Sources : https://ich.unesco.org/en/RL/art-of-pottery-making-of-cham-people-01574 | https://vietnam.travel/place-to-go/south-central-coast-central-highlands/nha-trang/ | https://vi.wikipedia.org/wiki/Th%C3%A1p_Po_Nagar
-- Image   : File:Po Nagar Cham Towers façade (14636082242).jpg (CC BY-SA 2.0, Author: Erwin Verbruggen from Amsterdam, The Netherlands)
--           File page: https://commons.wikimedia.org/wiki/File:Po_Nagar_Cham_Towers_fa%C3%A7ade_(14636082242).jpg
--           Direct   : https://upload.wikimedia.org/wikipedia/commons/thumb/8/80/Po_Nagar_Cham_Towers_fa%C3%A7ade_%2814636082242%29.jpg/1280px-Po_Nagar_Cham_Towers_fa%C3%A7ade_%2814636082242%29.jpg
-- ----------------------------------------------------------------------------
INSERT INTO culture_articles (
    id, title, title_vi, title_en,
    subtitle, subtitle_vi, subtitle_en,
    summary, summary_vi, summary_en,
    content, content_vi, content_en,
    category_id, category_name,
    region, destination, destination_id,
    author, author_role, author_role_vi, author_role_en,
    read_time, read_time_vi, read_time_en,
    cover_image, recommended_level, topic,
    status, is_featured, views, published_at,
    useful_phrases, related_article_ids
)
VALUES (
    'di-san-thap-ba-po-nagar-nha-trang',
    'Di sản văn hóa Chăm qua quần thể Tháp Bà Po Nagar bên cửa sông Cái Nha Trang',
    'Di sản văn hóa Chăm qua quần thể Tháp Bà Po Nagar bên cửa sông Cái Nha Trang',
    'Cham Cultural Heritage at the Po Nagar Temple Towers Overlooking Nha Trang’s Cai River',
    'Nghệ thuật xây tháp gạch không mạch vữa thế kỷ VIII–XIII và sự giao thoa tín ngưỡng Mẹ Xứ Sở tại Khánh Hòa.',
    'Nghệ thuật xây tháp gạch không mạch vữa thế kỷ VIII–XIII và sự giao thoa tín ngưỡng Mẹ Xứ Sở tại Khánh Hòa.',
    'Eighth-to-thirteenth-century mortarless brick architecture and layered Cham–Viet Mother Goddess veneration in Khanh Hoa.',
    'Tìm hiểu lịch sử và kỹ thuật kiến trúc gạch nung tinh xảo của quần thể Tháp Bà Po Nagar (Di tích quốc gia đặc biệt tại Nha Trang), hình tượng nữ thần Po Ina Nagar của người Chăm cùng lớp tiếp biến tín ngưỡng Thiên Y A Na trong cộng đồng người Việt mà không đồng nhất hai truyền thống, kèm quy tắc ứng xử trang nghiêm.',
    'Tìm hiểu lịch sử và kỹ thuật kiến trúc gạch nung tinh xảo của quần thể Tháp Bà Po Nagar (Di tích quốc gia đặc biệt tại Nha Trang), hình tượng nữ thần Po Ina Nagar của người Chăm cùng lớp tiếp biến tín ngưỡng Thiên Y A Na trong cộng đồng người Việt mà không đồng nhất hai truyền thống, kèm quy tắc ứng xử trang nghiêm.',
    'Explore the history and mortarless fired-brick architecture of Nha Trang’s Po Nagar Cham Towers, carefully distinguishing indigenous Cham veneration of Po Ina Nagar from later Vietnamese Thien Y A Na worship, alongside sacred-site etiquette.',
    '## Nguồn gốc và bối cảnh văn hóa

Tọa lạc trên đồi Cù Lao nhìn ra cửa sông Cái đổ về vịnh Nha Trang (Khánh Hòa), quần thể **Tháp Bà Po Nagar** là một trong những di tích kiến trúc – tín ngưỡng tiêu biểu và nguyên vẹn bậc nhất của nền văn hóa Chăm Pa tại miền Trung Việt Nam. Các tư liệu khảo cổ và bia ký cho thấy khu đền tháp được kiến tạo, trùng tu qua nhiều giai đoạn từ khoảng thế kỷ VIII đến thế kỷ XIII, thời kỳ vùng đất Kauthara phát triển hưng thịnh.

Ngôi tháp chính được xây dựng để tôn thờ **Po Ina Nagar** — vị nữ thần Mẹ Xứ Sở theo truyền thống bản địa kết hợp ảnh hưởng Ấn Độ giáo của người Chăm, người được tôn kính là đấng tạo lập đất đai, ban giống lúa và che chở muôn dân. Năm 2025, Tháp Bà Po Nagar tiếp tục được vinh danh là Di tích quốc gia đặc biệt, song hành cùng Lễ hội Tháp Bà Po Nagar là Di sản văn hóa phi vật thể quốc gia.

## Đặc trưng văn hóa địa phương

Tổng thể kiến trúc Tháp Bà Po Nagar phân bố theo ba tầng từ thấp lên cao. Ở tầng giữa là khu **Mandapa** (tiền đình) với những hàng cột gạch bát giác lớn nơi khách hành hương chuẩn bị lễ vật và chỉnh trang y phục trước khi bước lên bậc đá dốc dẫn tới tầng thượng. Trên đỉnh đồi hiện còn bốn ngôi tháp gạch đỏ cam rực rỡ dưới nắng biển, nổi bật nhất là tháp Chính (Kalan Po Nagar) cao khoảng 23 mét với bức phù điêu đá sa thạch chạm nữ thần Durga múa trên lưng trâu Mahishasura tinh xảo ngay vòm cửa chính.

Điểm làm giới nghiên cứu kiến trúc khâm phục là kỹ thuật **xây gạch nung mài khít hầu như không thấy mạch vữa** đặc trưng của nghệ nhân Chăm xưa. Về mặt văn hóa – tôn giáo, người học cần phân biệt rõ hai lớp truyền thống cùng hiện diện hòa thuận tại di tích: đối với cộng đồng người Chăm, đây là thánh địa linh thiêng thờ nữ thần Po Ina Nagar với nghi lễ múa bóng, tiếng trống Paranưng và kèn Saranai; trong khi từ thế kỷ XVII về sau, cộng đồng người Việt định cư tại Khánh Hòa đã tiếp nhận và Việt hóa truyền thuyết thành tín ngưỡng thờ **Thiên Y A Na Thánh Mẫu** — hai lớp tín ngưỡng giao thoa tôn trọng lẫn nhau nhưng vẫn giữ nghi thức và bản sắc riêng.

## Trải nghiệm thực tế tại Nha Trang

Khi bước qua hàng cột gạch cổ Mandapa lên sân tháp thượng vào buổi sáng sớm, du khách vừa được ngắm toàn cảnh cầu Xóm Bóng và thuyền đánh cá neo đậu trên sông Cái, vừa có thể thưởng thức tiết mục múa Chăm truyền thống uyển chuyển bên chân tháp gạch đỏ và tham quan nhà trưng bày bia ký, hiện vật gốm đá Chăm Pa.

Vào dịp Lễ hội Tháp Bà diễn ra từ khoảng ngày 20 đến 23 tháng Ba âm lịch hằng năm, đồng bào Chăm từ Ninh Thuận, Bình Thuận cùng người dân Việt ở Khánh Hòa và miền Trung cùng hội tụ dâng hương trong bầu không khí giao lưu văn hóa rất trang trọng.

## Văn hóa giao tiếp và ứng xử

Tháp Bà Po Nagar là nơi hành hương tâm linh đang hoạt động hằng ngày của cả đồng bào Chăm và người Việt, không chỉ là điểm tham quan khảo cổ. Du khách bắt buộc mặc trang phục dài kín vai và quá đầu gối (ban quản lý di tích có quầy mượn áo choàng lịch sự miễn phí cho khách lỡ mặc quần ngắn khi muốn vào bên trong lòng tháp thờ).

Khi bước vào bên trong tháp chính, hãy cởi giày dép, bỏ mũ nón, không quay lưng sát vào bệ thờ để chụp ảnh tự sướng và giữ giọng nói nhỏ nhẹ khi trao đổi cùng thuyết minh viên.

## Mẫu câu giao tiếp thực tế

• **Anh ơi, các nghệ nhân Chăm xưa đã xây dựng những ngôi tháp gạch đỏ ở Po Nagar theo kỹ thuật đặc biệt như thế nào ạ?** — *Excuse me, what special masonry techniques did ancient Cham artisans use to build the red-brick towers at Po Nagar?*
• **Trong văn hóa của đồng bào Chăm, hình tượng nữ thần Po Ina Nagar mang ý nghĩa gì vậy anh?** — *In Cham culture, what significance does the Mother Goddess Po Ina Nagar hold?*
• **Tín ngưỡng thờ Po Ina Nagar của người Chăm và tín ngưỡng thờ Thiên Y A Na của người Việt tại đây giao thoa với nhau ra sao ạ?** — *How do Cham veneration of Po Ina Nagar and Vietnamese worship of Thien Y A Na interact respectfully at this site?*
• **Trước khi bước từ khu cột Mandapa lên vào bên trong tháp chính, du khách cần tuân thủ những quy định trang phục nào ạ?** — *Before climbing from the Mandapa pillars to enter the main tower shrine, what dress rules must visitors follow?*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy rèn luyện tiếng Việt học thuật – văn hóa trình độ B2 trong kịch bản luyện nói AI **Tìm hiểu văn hóa Chăm cùng hướng dẫn viên tại Tháp Bà Po Nagar**, cùng thảo luận về kiến trúc tháp gạch không mạch vữa, ý nghĩa nữ thần Mẹ Xứ Sở, sự giao thoa văn hóa Chăm – Việt và quy tắc tôn trọng không gian thiêng.

---

*Ảnh: [Erwin Verbruggen from Amsterdam, The Netherlands](https://commons.wikimedia.org/wiki/File:Po_Nagar_Cham_Towers_fa%C3%A7ade_(14636082242).jpg) · [CC BY-SA 2.0](https://creativecommons.org/licenses/by-sa/2.0/).*',
    '## Nguồn gốc và bối cảnh văn hóa

Tọa lạc trên đồi Cù Lao nhìn ra cửa sông Cái đổ về vịnh Nha Trang (Khánh Hòa), quần thể **Tháp Bà Po Nagar** là một trong những di tích kiến trúc – tín ngưỡng tiêu biểu và nguyên vẹn bậc nhất của nền văn hóa Chăm Pa tại miền Trung Việt Nam. Các tư liệu khảo cổ và bia ký cho thấy khu đền tháp được kiến tạo, trùng tu qua nhiều giai đoạn từ khoảng thế kỷ VIII đến thế kỷ XIII, thời kỳ vùng đất Kauthara phát triển hưng thịnh.

Ngôi tháp chính được xây dựng để tôn thờ **Po Ina Nagar** — vị nữ thần Mẹ Xứ Sở theo truyền thống bản địa kết hợp ảnh hưởng Ấn Độ giáo của người Chăm, người được tôn kính là đấng tạo lập đất đai, ban giống lúa và che chở muôn dân. Năm 2025, Tháp Bà Po Nagar tiếp tục được vinh danh là Di tích quốc gia đặc biệt, song hành cùng Lễ hội Tháp Bà Po Nagar là Di sản văn hóa phi vật thể quốc gia.

## Đặc trưng văn hóa địa phương

Tổng thể kiến trúc Tháp Bà Po Nagar phân bố theo ba tầng từ thấp lên cao. Ở tầng giữa là khu **Mandapa** (tiền đình) với những hàng cột gạch bát giác lớn nơi khách hành hương chuẩn bị lễ vật và chỉnh trang y phục trước khi bước lên bậc đá dốc dẫn tới tầng thượng. Trên đỉnh đồi hiện còn bốn ngôi tháp gạch đỏ cam rực rỡ dưới nắng biển, nổi bật nhất là tháp Chính (Kalan Po Nagar) cao khoảng 23 mét với bức phù điêu đá sa thạch chạm nữ thần Durga múa trên lưng trâu Mahishasura tinh xảo ngay vòm cửa chính.

Điểm làm giới nghiên cứu kiến trúc khâm phục là kỹ thuật **xây gạch nung mài khít hầu như không thấy mạch vữa** đặc trưng của nghệ nhân Chăm xưa. Về mặt văn hóa – tôn giáo, người học cần phân biệt rõ hai lớp truyền thống cùng hiện diện hòa thuận tại di tích: đối với cộng đồng người Chăm, đây là thánh địa linh thiêng thờ nữ thần Po Ina Nagar với nghi lễ múa bóng, tiếng trống Paranưng và kèn Saranai; trong khi từ thế kỷ XVII về sau, cộng đồng người Việt định cư tại Khánh Hòa đã tiếp nhận và Việt hóa truyền thuyết thành tín ngưỡng thờ **Thiên Y A Na Thánh Mẫu** — hai lớp tín ngưỡng giao thoa tôn trọng lẫn nhau nhưng vẫn giữ nghi thức và bản sắc riêng.

## Trải nghiệm thực tế tại Nha Trang

Khi bước qua hàng cột gạch cổ Mandapa lên sân tháp thượng vào buổi sáng sớm, du khách vừa được ngắm toàn cảnh cầu Xóm Bóng và thuyền đánh cá neo đậu trên sông Cái, vừa có thể thưởng thức tiết mục múa Chăm truyền thống uyển chuyển bên chân tháp gạch đỏ và tham quan nhà trưng bày bia ký, hiện vật gốm đá Chăm Pa.

Vào dịp Lễ hội Tháp Bà diễn ra từ khoảng ngày 20 đến 23 tháng Ba âm lịch hằng năm, đồng bào Chăm từ Ninh Thuận, Bình Thuận cùng người dân Việt ở Khánh Hòa và miền Trung cùng hội tụ dâng hương trong bầu không khí giao lưu văn hóa rất trang trọng.

## Văn hóa giao tiếp và ứng xử

Tháp Bà Po Nagar là nơi hành hương tâm linh đang hoạt động hằng ngày của cả đồng bào Chăm và người Việt, không chỉ là điểm tham quan khảo cổ. Du khách bắt buộc mặc trang phục dài kín vai và quá đầu gối (ban quản lý di tích có quầy mượn áo choàng lịch sự miễn phí cho khách lỡ mặc quần ngắn khi muốn vào bên trong lòng tháp thờ).

Khi bước vào bên trong tháp chính, hãy cởi giày dép, bỏ mũ nón, không quay lưng sát vào bệ thờ để chụp ảnh tự sướng và giữ giọng nói nhỏ nhẹ khi trao đổi cùng thuyết minh viên.

## Mẫu câu giao tiếp thực tế

• **Anh ơi, các nghệ nhân Chăm xưa đã xây dựng những ngôi tháp gạch đỏ ở Po Nagar theo kỹ thuật đặc biệt như thế nào ạ?** — *Excuse me, what special masonry techniques did ancient Cham artisans use to build the red-brick towers at Po Nagar?*
• **Trong văn hóa của đồng bào Chăm, hình tượng nữ thần Po Ina Nagar mang ý nghĩa gì vậy anh?** — *In Cham culture, what significance does the Mother Goddess Po Ina Nagar hold?*
• **Tín ngưỡng thờ Po Ina Nagar của người Chăm và tín ngưỡng thờ Thiên Y A Na của người Việt tại đây giao thoa với nhau ra sao ạ?** — *How do Cham veneration of Po Ina Nagar and Vietnamese worship of Thien Y A Na interact respectfully at this site?*
• **Trước khi bước từ khu cột Mandapa lên vào bên trong tháp chính, du khách cần tuân thủ những quy định trang phục nào ạ?** — *Before climbing from the Mandapa pillars to enter the main tower shrine, what dress rules must visitors follow?*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy rèn luyện tiếng Việt học thuật – văn hóa trình độ B2 trong kịch bản luyện nói AI **Tìm hiểu văn hóa Chăm cùng hướng dẫn viên tại Tháp Bà Po Nagar**, cùng thảo luận về kiến trúc tháp gạch không mạch vữa, ý nghĩa nữ thần Mẹ Xứ Sở, sự giao thoa văn hóa Chăm – Việt và quy tắc tôn trọng không gian thiêng.

---

*Ảnh: [Erwin Verbruggen from Amsterdam, The Netherlands](https://commons.wikimedia.org/wiki/File:Po_Nagar_Cham_Towers_fa%C3%A7ade_(14636082242).jpg) · [CC BY-SA 2.0](https://creativecommons.org/licenses/by-sa/2.0/).*',
    '## Cultural Origins and Context

Perched atop Cu Lao Granite Hill overlooking the mouth of the Cai River where it meets Nha Trang Bay (Khanh Hoa Province), the **Po Nagar Cham Towers** rank among the best-preserved religious and architectural complexes of the ancient Champa civilization in Central Vietnam. Epigraphic inscriptions and archaeological evidence trace construction and masonry renewals across the eighth to thirteenth centuries, when the coastal principality of Kauthara flourished.

The principal sanctuary honors **Po Ina Nagar**, revered in Cham indigenous tradition—interwoven with Hindu Shaivite-Shakta iconography—as the Mother Goddess of the Land who nurtured earth, rice cultivation, and artisan crafts. Recognized as a Special National Monument alongside its National Intangible Cultural Heritage festival, the site remains a living spiritual landmark.

## Distinct Local Characteristics

Po Nagar''s layout ascends across three terraces. On the middle terrace stands the **Mandapa** meditation hall, framed by rows of massive octagonal brick pillars where pilgrims compose themselves before climbing steep stone steps to the upper sanctuary courtyard. Four terracotta-red brick towers survive on the summit today, led by the roughly 23-meter Main Kalan crowned above its eastern doorway by a dynamic sandstone bas-relief of Goddess Durga (Mahishasuramardini) dancing victorious above the buffalo demon.

Architecturally, the towers exemplify classic Cham **fired-brick construction fitted with virtually invisible mortar joints**. Culturally, learners should distinguish two distinct yet harmonious layers of devotion practiced at the site: for Cham communities, Po Nagar remains the sacred sanctuary of Po Ina Nagar celebrated with ceremonial dances, Paranung drums, and Saranai oboes; from the seventeenth century onward, Vietnamese settlers in Khanh Hoa adopted and localized reverence at the sanctuary under the title **Holy Mother Thien Y A Na**—sharing mutual respect without erasing each tradition''s own ritual identity.

## Real-Life Experiences in Nha Trang

Ascending past the Mandapa''s brick columns into the sunlit upper courtyard in the morning, visitors look out across fishing boats anchored below Xom Bong Bridge on the Cai River, listen to traditional Cham ensemble performances beside centuries-old brickwork, and examine Sanskrit-and-Cham stele inscriptions inside the on-site exhibition gallery.

Each year from roughly the 20th to the 23rd day of the third lunar month, the Po Nagar Tower Festival draws Cham pilgrims from Ninh Thuan and Binh Thuan alongside Vietnamese devotees across Central Vietnam in a dignified shared celebration.

## Communication Etiquette and Addressing

Because Po Nagar is an active place of worship rather than an inactive ruin, respectful dress is mandatory: shoulders and knees must be covered (the heritage management board provides modest loaner robes for visitors wishing to enter inner shrines).

Before stepping inside a tower sanctum, remove shoes, hats, and sunglasses, avoid turning your back directly against the altar for selfies, and converse quietly when discussing history and beliefs with guides.

## Practical Conversational Sentences

• **Anh ơi, các nghệ nhân Chăm xưa đã xây dựng những ngôi tháp gạch đỏ ở Po Nagar theo kỹ thuật đặc biệt như thế nào ạ?** — *Excuse me, what special masonry techniques did ancient Cham artisans use to build the red-brick towers at Po Nagar?*
• **Trong văn hóa của đồng bào Chăm, hình tượng nữ thần Po Ina Nagar mang ý nghĩa gì vậy anh?** — *In Cham culture, what significance does the Mother Goddess Po Ina Nagar hold?*
• **Tín ngưỡng thờ Po Ina Nagar của người Chăm và tín ngưỡng thờ Thiên Y A Na của người Việt tại đây giao thoa với nhau ra sao ạ?** — *How do Cham veneration of Po Ina Nagar and Vietnamese worship of Thien Y A Na interact respectfully at this site?*
• **Trước khi bước từ khu cột Mandapa lên vào bên trong tháp chính, du khách cần tuân thủ những quy định trang phục nào ạ?** — *Before climbing from the Mandapa pillars to enter the main tower shrine, what dress rules must visitors follow?*

## Practice with the AI Roleplay Scenario

Practice nuanced B2 cultural discussion in the AI roleplay scenario **Exploring Cham Heritage with a Guide at Po Nagar Towers**, examining mortarless brick techniques, the Mother Goddess of the Land, distinct Cham and Vietnamese devotional layers, and sacred-site etiquette.

---

*Image: [Erwin Verbruggen from Amsterdam, The Netherlands](https://commons.wikimedia.org/wiki/File:Po_Nagar_Cham_Towers_fa%C3%A7ade_(14636082242).jpg) · [CC BY-SA 2.0](https://creativecommons.org/licenses/by-sa/2.0/).*',
    'art',
    'Nghệ thuật & Di sản',
    'Miền Trung',
    'Nha Trang',
    'nha-trang',
    'Ban biên tập HolaVietnamese',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Culture & Language Editorial Team',
    '9 phút đọc',
    '9 phút đọc',
    '9 min read',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/8/80/Po_Nagar_Cham_Towers_fa%C3%A7ade_%2814636082242%29.jpg/1280px-Po_Nagar_Cham_Towers_fa%C3%A7ade_%2814636082242%29.jpg',
    'B2',
    'heritage',
    'PUBLISHED',
    1,
    0,
    CURRENT_TIMESTAMP(6),
    '[{"word":"Tháp Bà Po Nagar","pronunciation":"","meaning":"Po Nagar Cham Temple Towers","context":"Quần thể kiến trúc đền tháp Chăm Pa thế kỷ VIII–XIII nổi tiếng bên sông Cái Nha Trang."},{"word":"nữ thần Mẹ Xứ Sở","pronunciation":"","meaning":"Mother Goddess of the Land (Po Ina Nagar)","context":"Hình tượng đấng sáng tạo đất đai, lúa gạo được đồng bào Chăm tôn kính."},{"word":"tháp gạch không mạch vữa","pronunciation":"","meaning":"mortarless fitted fired-brick tower","context":"Kỹ thuật xây dựng mài ghép gạch nung khít tinh xảo của kiến trúc Chăm Pa."},{"word":"phù điêu đá sa thạch","pronunciation":"","meaning":"sandstone bas-relief sculpture","context":"Mảng chạm khắc nghệ thuật đặt trên vòm cửa tháp Chính mô tả nữ thần Durga."},{"word":"tiền đình Mandapa","pronunciation":"","meaning":"Mandapa pillared hall","context":"Khu hàng cột gạch bát giác ở tầng giữa nơi chuẩn bị lễ nghi trước khi lên tháp."},{"word":"bia ký","pronunciation":"","meaning":"ancient stone stele inscription","context":"Tư liệu khắc chữ cổ trên đá giúp xác minh niên đại và lịch sử quần thể tháp."},{"word":"tiếp biến / giao thoa văn hóa","pronunciation":"","meaning":"cultural acculturation / respectful interplay","context":"Sự cùng tồn tại hòa thuận giữa lớp tín ngưỡng Chăm và lớp tín ngưỡng Việt tại Khánh Hòa."},{"word":"trống Paranưng và kèn Saranai","pronunciation":"","meaning":"traditional Cham Paranung drum and Saranai oboe","context":"Bộ nhạc cụ dân tộc đặc trưng biểu diễn trong lễ hội và múa Chăm."},{"word":"Lễ hội Tháp Bà","pronunciation":"","meaning":"Po Nagar Tower Festival","context":"Lễ hội truyền thống quy mô lớn diễn ra vào khoảng ngày 20–23 tháng Ba âm lịch."},{"word":"không gian linh thiêng","pronunciation":"","meaning":"sacred worship space","context":"Khu vực lòng tháp thờ nơi du khách cần bỏ giày, mặc kín đáo và giữ trật tự."}]',
    '["am-thuc-bien-bun-ca-nha-trang"]'
)
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    title_vi = VALUES(title_vi),
    title_en = VALUES(title_en),
    subtitle = VALUES(subtitle),
    subtitle_vi = VALUES(subtitle_vi),
    subtitle_en = VALUES(subtitle_en),
    summary = VALUES(summary),
    summary_vi = VALUES(summary_vi),
    summary_en = VALUES(summary_en),
    content = VALUES(content),
    content_vi = VALUES(content_vi),
    content_en = VALUES(content_en),
    category_id = VALUES(category_id),
    category_name = VALUES(category_name),
    region = VALUES(region),
    destination = VALUES(destination),
    destination_id = VALUES(destination_id),
    author = VALUES(author),
    author_role = VALUES(author_role),
    author_role_vi = VALUES(author_role_vi),
    author_role_en = VALUES(author_role_en),
    read_time = VALUES(read_time),
    read_time_vi = VALUES(read_time_vi),
    read_time_en = VALUES(read_time_en),
    cover_image = VALUES(cover_image),
    recommended_level = VALUES(recommended_level),
    topic = VALUES(topic),
    status = CASE WHEN status IN ('ARCHIVED', 'IN_REVIEW') THEN status ELSE VALUES(status) END,
    is_featured = VALUES(is_featured),
    published_at = COALESCE(published_at, VALUES(published_at)),
    useful_phrases = VALUES(useful_phrases),
    related_article_ids = VALUES(related_article_ids);

-- ----------------------------------------------------------------------------
-- Article : am-thuc-bien-bun-ca-nha-trang (NEW)
-- Dest    : Nha Trang [slug: nha-trang, filter: nha-trang]
-- Words   : VI=884 words | EN=720 words | Phrases=10
-- Sources : https://vietnam.travel/place-to-go/south-central-coast-central-highlands/nha-trang/ | https://vietnamtourism.gov.vn/ | https://vi.wikipedia.org/wiki/B%C3%BAn_ch%E1%BA%A3_c%C3%A1
-- Image   : File:Bun cha ca nha trang.jpg (CC BY 3.0, Author: Nguyen Thi Quynh Tram)
--           File page: https://commons.wikimedia.org/wiki/File:Bun_cha_ca_nha_trang.jpg
--           Direct   : https://upload.wikimedia.org/wikipedia/commons/thumb/f/f2/Bun_cha_ca_nha_trang.jpg/1280px-Bun_cha_ca_nha_trang.jpg
-- ----------------------------------------------------------------------------
INSERT INTO culture_articles (
    id, title, title_vi, title_en,
    subtitle, subtitle_vi, subtitle_en,
    summary, summary_vi, summary_en,
    content, content_vi, content_en,
    category_id, category_name,
    region, destination, destination_id,
    author, author_role, author_role_vi, author_role_en,
    read_time, read_time_vi, read_time_en,
    cover_image, recommended_level, topic,
    status, is_featured, views, published_at,
    useful_phrases, related_article_ids
)
VALUES (
    'am-thuc-bien-bun-ca-nha-trang',
    'Văn hóa ẩm thực biển Nha Trang: Bún chả cá, bún sứa và bánh căn buổi sớm',
    'Văn hóa ẩm thực biển Nha Trang: Bún chả cá, bún sứa và bánh căn buổi sớm',
    'Nha Trang Coastal Breakfast Culture: Fish-Cake Noodle Soup, Jellyfish Noodles, and Clay-Mold Pancakes',
    'Vị nước lèo thanh trong ninh từ xương cá biển và nhịp ăn sáng giản dị của người dân phố biển Khánh Hòa.',
    'Vị nước lèo thanh trong ninh từ xương cá biển và nhịp ăn sáng giản dị của người dân phố biển Khánh Hòa.',
    'Crystal-clear marine fish broth, crunchy jellyfish, and sizzling terracotta-mold rice cakes in coastal Khanh Hoa.',
    'Khám phá ba món ăn bình dân làm nên bản sắc buổi sáng Nha Trang gồm bún chả cá, bún sứa giòn mát và bánh căn khuôn đất nung chấm nước mắm xoài bằm. Bài viết giải thích vì sao ẩm thực Nha Trang chuộng vị thanh ngọt tự nhiên của cá biển tươi và hướng dẫn cách gọi món tại quán địa phương.',
    'Khám phá ba món ăn bình dân làm nên bản sắc buổi sáng Nha Trang gồm bún chả cá, bún sứa giòn mát và bánh căn khuôn đất nung chấm nước mắm xoài bằm. Bài viết giải thích vì sao ẩm thực Nha Trang chuộng vị thanh ngọt tự nhiên của cá biển tươi và hướng dẫn cách gọi món tại quán địa phương.',
    'Discover the trio of everyday coastal dishes defining breakfast in Nha Trang—bun cha ca, crunchy bun sua, and clay-mold banh can served with shredded-mango fish sauce—plus natural Vietnamese phrases for ordering like a local.',
    '## Nguồn gốc và bối cảnh văn hóa

Nằm bên vùng vịnh biển sâu, nước ấm và gần các ngư trường cá thu, cá cờ, cá nhồng dồi dào của tỉnh Khánh Hòa, đời sống ẩm thực thường nhật của người dân Nha Trang gắn chặt với nguồn cá biển tươi đánh bắt trong ngày. Thay vì dùng xương heo hay xương bò béo ngậy cho món nước buổi sáng, người Nha Trang sáng tạo ra cách ninh nước lèo từ chính xương cá biển tươi để tạo vị ngọt thanh, nhẹ bụng trước khi bắt đầu ngày làm việc.

Từ các quán nhỏ trong khu dân cư đường Ngô Gia Tự, Yersin hay Tháp Bà, những tô bún chả cá, bún sứa và bếp lò bánh căn đỏ lửa buổi sớm đã trở thành nét văn hóa đời thường gần gũi nhất của phố biển.

## Đặc trưng văn hóa địa phương

Món ăn đại diện đầu tiên là **bún chả cá Nha Trang** và **bún sứa**. Nước lèo trong vắt được ninh từ xương cá cờ hoặc cá thu tươi cùng vài lát thơm (dứa) và cà chua chín tạo độ chua thanh rất nhẹ, hoàn toàn không váng mỡ. Miếng chả cá Nha Trang quết từ thịt cá thu, cá mối tươi nên dai mềm tự nhiên, có cả loại **chả cá hấp** ngọt thanh và **chả cá chiên** thơm vàng. Nhiều thực khách thích gọi tô "bún cá sứa" kết hợp cả chả cá lẫn những miếng sứa biển trắng trong, dày mình, ăn giòn sần sật và mát lành, dọn kèm đĩa rau sống thái sợi nhỏ và chén mắm ớt tỏi đặc sánh.

Bên cạnh món bún nước là **bánh căn Nha Trang** — những chiếc bánh bột gạo đổ trong khuôn đất nung nhiều lỗ tròn đặt trên bếp than hồng, mặt trên điểm tôm tươi, mực nhỏ hoặc trứng cút. Nét độc đáo của bánh căn phố biển nằm ở bát nước chấm pha nước mắm chua ngọt hoặc mắm nêm, bỏ thêm xíu mại viên mềm, mỡ hành và một nhúm **xoài xanh bằm sợi** chua giòn cân bằng hương vị.

## Trải nghiệm thực tế tại Nha Trang

Ngồi trên chiếc ghế thấp cạnh bếp lò bánh căn vào buổi sáng sớm ở Nha Trang, du khách được nhìn tận mắt cô chủ quán thoăn thoắt đổ bột vào khuôn đất nung xèo xèo, đậy nắp đất nhỏ chỉ vài phút rồi cậy từng cặp bánh nóng hổi úp vào đĩa.

Nếu vào quán bún cá, bạn chỉ mất vài phút chờ đợi là đã có ngay tô bún bốc khói thơm mùi hành ngò, vắt thêm lát chanh tươi là thưởng thức trọn vẹn hương vị biển miền Trung không hề tanh.

## Văn hóa giao tiếp và ứng xử

Tại các quán ăn sáng địa phương ở Nha Trang, người miền Nam Trung Bộ thường gọi bát nước dùng là **"nước lèo"**, chiếc bát lớn là **"tô"** và chiếc đĩa là **"dĩa"**. Khi gọi bánh căn, món bánh thường tính theo **cặp** (hai chiếc úp vào nhau) hoặc theo dĩa thập cẩm 5–6 cặp.

Nếu bạn không quen mùi mắm nêm đậm vị hoặc bị dị ứng hải sản có vỏ như tôm, hãy nói rõ với chủ quán chọn nước mắm chua ngọt pha xoài bằm và gọi bánh căn trứng hoặc bún chả cá hấp để hợp khẩu vị nhất.

## Mẫu câu giao tiếp thực tế

• **Cô ơi, cho con một tô bún cá sứa có cả chả cá hấp và chả cá chiên nhé ạ!** — *Auntie, please give me one bowl of fish-and-jellyfish noodles with both steamed and fried fish cake!*
• **Bánh căn tôm mực ở quán mình tính theo cặp hay theo dĩa vậy cô?** — *Are the shrimp and squid clay-mold pancakes at your shop priced by the pair or by the plate, Auntie?*
• **Cô cho con nước chấm mắm ngọt có xoài xanh bằm và ít ớt thôi nhé ạ.** — *Please give me the sweet-tangy fish sauce dip with shredded green mango and just a little chili.*
• **Nước lèo ninh xương cá biển thanh ngọt mà không tanh chút nào, cô tính tiền giúp con nhé!** — *The marine fish-bone broth is so clear and sweet without being fishy at all—could I have the bill, please?*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy thực hành gọi bữa sáng phố biển thật tự nhiên trong kịch bản luyện nói AI **Gọi món tại quán ăn sáng Nha Trang** (trình độ A2), luyện chọn tô bún cá sứa, gọi bánh căn theo cặp, chọn loại nước chấm và hỏi giá thanh toán.

---

*Ảnh: [Nguyen Thi Quynh Tram](https://commons.wikimedia.org/wiki/File:Bun_cha_ca_nha_trang.jpg) · [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/).*',
    '## Nguồn gốc và bối cảnh văn hóa

Nằm bên vùng vịnh biển sâu, nước ấm và gần các ngư trường cá thu, cá cờ, cá nhồng dồi dào của tỉnh Khánh Hòa, đời sống ẩm thực thường nhật của người dân Nha Trang gắn chặt với nguồn cá biển tươi đánh bắt trong ngày. Thay vì dùng xương heo hay xương bò béo ngậy cho món nước buổi sáng, người Nha Trang sáng tạo ra cách ninh nước lèo từ chính xương cá biển tươi để tạo vị ngọt thanh, nhẹ bụng trước khi bắt đầu ngày làm việc.

Từ các quán nhỏ trong khu dân cư đường Ngô Gia Tự, Yersin hay Tháp Bà, những tô bún chả cá, bún sứa và bếp lò bánh căn đỏ lửa buổi sớm đã trở thành nét văn hóa đời thường gần gũi nhất của phố biển.

## Đặc trưng văn hóa địa phương

Món ăn đại diện đầu tiên là **bún chả cá Nha Trang** và **bún sứa**. Nước lèo trong vắt được ninh từ xương cá cờ hoặc cá thu tươi cùng vài lát thơm (dứa) và cà chua chín tạo độ chua thanh rất nhẹ, hoàn toàn không váng mỡ. Miếng chả cá Nha Trang quết từ thịt cá thu, cá mối tươi nên dai mềm tự nhiên, có cả loại **chả cá hấp** ngọt thanh và **chả cá chiên** thơm vàng. Nhiều thực khách thích gọi tô "bún cá sứa" kết hợp cả chả cá lẫn những miếng sứa biển trắng trong, dày mình, ăn giòn sần sật và mát lành, dọn kèm đĩa rau sống thái sợi nhỏ và chén mắm ớt tỏi đặc sánh.

Bên cạnh món bún nước là **bánh căn Nha Trang** — những chiếc bánh bột gạo đổ trong khuôn đất nung nhiều lỗ tròn đặt trên bếp than hồng, mặt trên điểm tôm tươi, mực nhỏ hoặc trứng cút. Nét độc đáo của bánh căn phố biển nằm ở bát nước chấm pha nước mắm chua ngọt hoặc mắm nêm, bỏ thêm xíu mại viên mềm, mỡ hành và một nhúm **xoài xanh bằm sợi** chua giòn cân bằng hương vị.

## Trải nghiệm thực tế tại Nha Trang

Ngồi trên chiếc ghế thấp cạnh bếp lò bánh căn vào buổi sáng sớm ở Nha Trang, du khách được nhìn tận mắt cô chủ quán thoăn thoắt đổ bột vào khuôn đất nung xèo xèo, đậy nắp đất nhỏ chỉ vài phút rồi cậy từng cặp bánh nóng hổi úp vào đĩa.

Nếu vào quán bún cá, bạn chỉ mất vài phút chờ đợi là đã có ngay tô bún bốc khói thơm mùi hành ngò, vắt thêm lát chanh tươi là thưởng thức trọn vẹn hương vị biển miền Trung không hề tanh.

## Văn hóa giao tiếp và ứng xử

Tại các quán ăn sáng địa phương ở Nha Trang, người miền Nam Trung Bộ thường gọi bát nước dùng là **"nước lèo"**, chiếc bát lớn là **"tô"** và chiếc đĩa là **"dĩa"**. Khi gọi bánh căn, món bánh thường tính theo **cặp** (hai chiếc úp vào nhau) hoặc theo dĩa thập cẩm 5–6 cặp.

Nếu bạn không quen mùi mắm nêm đậm vị hoặc bị dị ứng hải sản có vỏ như tôm, hãy nói rõ với chủ quán chọn nước mắm chua ngọt pha xoài bằm và gọi bánh căn trứng hoặc bún chả cá hấp để hợp khẩu vị nhất.

## Mẫu câu giao tiếp thực tế

• **Cô ơi, cho con một tô bún cá sứa có cả chả cá hấp và chả cá chiên nhé ạ!** — *Auntie, please give me one bowl of fish-and-jellyfish noodles with both steamed and fried fish cake!*
• **Bánh căn tôm mực ở quán mình tính theo cặp hay theo dĩa vậy cô?** — *Are the shrimp and squid clay-mold pancakes at your shop priced by the pair or by the plate, Auntie?*
• **Cô cho con nước chấm mắm ngọt có xoài xanh bằm và ít ớt thôi nhé ạ.** — *Please give me the sweet-tangy fish sauce dip with shredded green mango and just a little chili.*
• **Nước lèo ninh xương cá biển thanh ngọt mà không tanh chút nào, cô tính tiền giúp con nhé!** — *The marine fish-bone broth is so clear and sweet without being fishy at all—could I have the bill, please?*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy thực hành gọi bữa sáng phố biển thật tự nhiên trong kịch bản luyện nói AI **Gọi món tại quán ăn sáng Nha Trang** (trình độ A2), luyện chọn tô bún cá sứa, gọi bánh căn theo cặp, chọn loại nước chấm và hỏi giá thanh toán.

---

*Ảnh: [Nguyen Thi Quynh Tram](https://commons.wikimedia.org/wiki/File:Bun_cha_ca_nha_trang.jpg) · [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/).*',
    '## Cultural Origins and Context

Bordering deep, warm coastal waters rich in mackerel, sailfish, and barracuda off Khanh Hoa Province, everyday home and street cooking in Nha Trang revolves around freshly landed marine catch. Rather than relying on heavy pork or beef marrow for morning noodle soups, Nha Trang cooks simmer fresh ocean-fish bones to create a remarkably light, clean broth suited to sunny seaside mornings.

Across neighborhood streets such as Ngo Gia Tu, Yersin, and Thap Ba, bustling fish-noodle shops and glowing charcoal braziers baking clay-mold pancakes form the unmistakable rhythm of a Nha Trang breakfast.

## Distinct Local Characteristics

Leading the coastal breakfast table are **bun cha ca Nha Trang** (fish-cake rice vermicelli) and **bun sua** (jellyfish rice vermicelli). The crystal-clear broth (*nuoc leo*) is simmered from sailfish or mackerel bones with wedges of ripe tomato and pineapple for gentle tang, totally free of greasy film. Nha Trang fish cakes—pounded from fresh mackerel or lizardfish—come both **steamed (cha ca hap)** for delicate sweetness and **golden-fried (cha ca chien)** for savoury aroma. Many locals order a combined bowl (*bun ca sua*) topped with both fish cake and thick, translucent morsels of edible sea jellyfish prized for their refreshing crunch, served with finely shredded greens and thick garlic-chili fish sauce.

Equally beloved is **banh can Nha Trang**: bite-sized rice-batter pancakes baked inside multi-cup unglazed terracotta molds over glowing coals, topped individually with fresh shrimp, baby squid, or quail egg. Diners dip warm pairs of banh can into a bowl of sweet-tangy fish sauce (or bold fermented *mam nem*) enriched with tender pork meatballs (*xiu mai*), scallion oil, and crisp **julienned green mango (xoai xanh bam)**.

## Real-Life Experiences in Nha Trang

Pulling up a low stool beside a banh can brazier in early-morning Nha Trang lets visitors watch the cook ladle rice batter into sizzling clay cups, cap each mold with a tiny terracotta lid, and lift steaming golden pairs straight onto your plate within minutes.

At a fish-noodle shop nearby, a fragrant bowl of bun ca sua arrives almost instantly, ready for a squeeze of lime and a pinch of shredded lettuce without the slightest fishy odor.

## Communication Etiquette and Addressing

In South-Central coastal speech around Nha Trang, broth is commonly called **"nuoc leo"**, a soup bowl is a **"to"**, and a plate is a **"dia"**. Banh can is traditionally counted and ordered in **pairs (cap)**—two halves nested face-to-face—or as a mixed plate of five or six pairs.

If you are unfamiliar with pungent fermented *mam nem* or have shellfish allergies, simply ask the owner for sweet-sour fish sauce with shredded green mango and choose egg banh can or steamed fish-cake noodles.

## Practical Conversational Sentences

• **Cô ơi, cho con một tô bún cá sứa có cả chả cá hấp và chả cá chiên nhé ạ!** — *Auntie, please give me one bowl of fish-and-jellyfish noodles with both steamed and fried fish cake!*
• **Bánh căn tôm mực ở quán mình tính theo cặp hay theo dĩa vậy cô?** — *Are the shrimp and squid clay-mold pancakes at your shop priced by the pair or by the plate, Auntie?*
• **Cô cho con nước chấm mắm ngọt có xoài xanh bằm và ít ớt thôi nhé ạ.** — *Please give me the sweet-tangy fish sauce dip with shredded green mango and just a little chili.*
• **Nước lèo ninh xương cá biển thanh ngọt mà không tanh chút nào, cô tính tiền giúp con nhé!** — *The marine fish-bone broth is so clear and sweet without being fishy at all—could I have the bill, please?*

## Practice with the AI Roleplay Scenario

Try ordering a classic seaside breakfast in Vietnamese with the A2 AI roleplay scenario **Ordering Breakfast at a Nha Trang Local Eatery**, where you will choose bun ca sua and pairs of banh can, pick your dipping sauce, and settle the morning bill.

---

*Image: [Nguyen Thi Quynh Tram](https://commons.wikimedia.org/wiki/File:Bun_cha_ca_nha_trang.jpg) · [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/).*',
    'culinary',
    'Ẩm thực',
    'Miền Trung',
    'Nha Trang',
    'nha-trang',
    'Ban biên tập HolaVietnamese',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Culture & Language Editorial Team',
    '8 phút đọc',
    '8 phút đọc',
    '8 min read',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/f/f2/Bun_cha_ca_nha_trang.jpg/1280px-Bun_cha_ca_nha_trang.jpg',
    'A2',
    'food',
    'PUBLISHED',
    0,
    0,
    CURRENT_TIMESTAMP(6),
    '[{"word":"bún chả cá","pronunciation":"","meaning":"fish-cake rice vermicelli soup","context":"Món bún ăn sáng tiêu biểu của Nha Trang với chả cá biển quết tươi."},{"word":"bún sứa","pronunciation":"","meaning":"crunchy jellyfish rice vermicelli soup","context":"Món bún dùng sứa biển dày mình sơ chế sạch, ăn giòn mát tự nhiên."},{"word":"nước lèo","pronunciation":"","meaning":"clear soup broth (Central/Southern term)","context":"Tại Nha Trang, nước lèo bún cá được ninh trong vắt từ xương cá thu, cá cờ."},{"word":"chả cá hấp / chả cá chiên","pronunciation":"","meaning":"steamed fish cake / fried fish cake","context":"Hai kiểu chế biến chả cá biển thường kết hợp chung trong một tô bún."},{"word":"bánh căn","pronunciation":"","meaning":"clay-mold mini rice pancakes","context":"Bánh bột gạo nướng trên khuôn đất nung với nhân tôm, mực hoặc trứng."},{"word":"khuôn đất nung","pronunciation":"","meaning":"unglazed terracotta baking mold","context":"Dụng cụ truyền thống giữ nhiệt trên bếp than giúp vỏ bánh căn giòn xốp."},{"word":"xoài xanh bằm","pronunciation":"","meaning":"julienned / shredded green mango","context":"Món ăn kèm chua giòn đặc trưng bỏ vào chén nước chấm bánh căn Nha Trang."},{"word":"một cặp bánh","pronunciation":"","meaning":"one pair of pancakes","context":"Đơn vị đếm quen thuộc khi gọi bánh căn (hai chiếc bánh úp vào nhau)."},{"word":"mắm nêm / nước mắm ngọt","pronunciation":"","meaning":"fermented anchovy sauce / sweet-tangy fish sauce","context":"Hai lựa chọn nước chấm phổ biến tại các quán bánh căn miền Trung."},{"word":"cá biển tươi","pronunciation":"","meaning":"freshly caught ocean fish","context":"Nguyên liệu cốt lõi làm nên vị ngọt thanh không béo ngậy của ẩm thực Nha Trang."}]',
    '["di-san-thap-ba-po-nagar-nha-trang"]'
)
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    title_vi = VALUES(title_vi),
    title_en = VALUES(title_en),
    subtitle = VALUES(subtitle),
    subtitle_vi = VALUES(subtitle_vi),
    subtitle_en = VALUES(subtitle_en),
    summary = VALUES(summary),
    summary_vi = VALUES(summary_vi),
    summary_en = VALUES(summary_en),
    content = VALUES(content),
    content_vi = VALUES(content_vi),
    content_en = VALUES(content_en),
    category_id = VALUES(category_id),
    category_name = VALUES(category_name),
    region = VALUES(region),
    destination = VALUES(destination),
    destination_id = VALUES(destination_id),
    author = VALUES(author),
    author_role = VALUES(author_role),
    author_role_vi = VALUES(author_role_vi),
    author_role_en = VALUES(author_role_en),
    read_time = VALUES(read_time),
    read_time_vi = VALUES(read_time_vi),
    read_time_en = VALUES(read_time_en),
    cover_image = VALUES(cover_image),
    recommended_level = VALUES(recommended_level),
    topic = VALUES(topic),
    status = CASE WHEN status IN ('ARCHIVED', 'IN_REVIEW') THEN status ELSE VALUES(status) END,
    is_featured = VALUES(is_featured),
    published_at = COALESCE(published_at, VALUES(published_at)),
    useful_phrases = VALUES(useful_phrases),
    related_article_ids = VALUES(related_article_ids);

-- ----------------------------------------------------------------------------
-- Article : ca-phe-cong-dong-kho-da-lat (NEW)
-- Dest    : Đà Lạt [slug: da-lat, filter: da-lat]
-- Words   : VI=1011 words | EN=704 words | Phrases=10
-- Sources : https://ich.unesco.org/en/RL/space-of-gong-culture-00120 | https://vietnam.travel/place-to-go/south-central-coast-central-highlands/dalat/ | https://vi.wikipedia.org/wiki/Ng%C6%B0%E1%BB%9Di_C%C6%A1_Ho
-- Image   : File:Vietnam - coffee plantation.jpg (CC BY 4.0, Author: P. Hughes)
--           File page: https://commons.wikimedia.org/wiki/File:Vietnam_-_coffee_plantation.jpg
--           Direct   : https://upload.wikimedia.org/wikipedia/commons/thumb/1/12/Vietnam_-_coffee_plantation.jpg/1280px-Vietnam_-_coffee_plantation.jpg
-- ----------------------------------------------------------------------------
INSERT INTO culture_articles (
    id, title, title_vi, title_en,
    subtitle, subtitle_vi, subtitle_en,
    summary, summary_vi, summary_en,
    content, content_vi, content_en,
    category_id, category_name,
    region, destination, destination_id,
    author, author_role, author_role_vi, author_role_en,
    read_time, read_time_vi, read_time_en,
    cover_image, recommended_level, topic,
    status, is_featured, views, published_at,
    useful_phrases, related_article_ids
)
VALUES (
    'ca-phe-cong-dong-kho-da-lat',
    'Cà phê Arabica cao nguyên và sinh kế đương đại của cộng đồng K’Ho vùng Đà Lạt – Lạc Dương',
    'Cà phê Arabica cao nguyên và sinh kế đương đại của cộng đồng K’Ho vùng Đà Lạt – Lạc Dương',
    'Highland Arabica Coffee and Contemporary Livelihoods of K’Ho Communities Near Da Lat',
    'Hương cà phê chín đỏ dưới chân núi Langbiang và hành trình làm nông sản chất lượng cao của các nông hộ K’Ho.',
    'Hương cà phê chín đỏ dưới chân núi Langbiang và hành trình làm nông sản chất lượng cao của các nông hộ K’Ho.',
    'Ripe red Arabica cherries beneath Langbiang Mountain and how local K’Ho families craft specialty highland coffee today.',
    'Tìm hiểu điều kiện khí hậu – thổ nhưỡng lý tưởng của vùng cao nguyên Lâm Viên (Đà Lạt – Lạc Dương) cho cây cà phê Arabica, cách một số cộng đồng người K’Ho dưới chân núi Langbiang chuyển đổi sang thu hái trái chín và chế biến cà phê chất lượng cao trong đời sống hiện đại, cùng từ vựng trao đổi về hương vị, mùa vụ.',
    'Tìm hiểu điều kiện khí hậu – thổ nhưỡng lý tưởng của vùng cao nguyên Lâm Viên (Đà Lạt – Lạc Dương) cho cây cà phê Arabica, cách một số cộng đồng người K’Ho dưới chân núi Langbiang chuyển đổi sang thu hái trái chín và chế biến cà phê chất lượng cao trong đời sống hiện đại, cùng từ vựng trao đổi về hương vị, mùa vụ.',
    'Explore why the cool 1,500-meter Lam Vien Plateau around Da Lat and Lac Duong produces prized Arabica coffee, how local K’Ho households beneath Langbiang Mountain have adopted selective ripe-cherry harvesting and specialty processing as a modern livelihood, and conversational coffee vocabulary.',
    '## Nguồn gốc và bối cảnh văn hóa

Cao nguyên Lâm Viên (Đà Lạt và huyện Lạc Dương, tỉnh Lâm Đồng) nằm ở độ cao trung bình khoảng 1.400–1.600 mét so với mực nước biển, có biên độ nhiệt ngày đêm rõ rệt, sương mù mát mẻ và tầng đất đỏ bazan màu mỡ. Đây là vùng sinh thái hiếm hoi tại Việt Nam thích hợp đặc biệt với giống **cà phê chè (Arabica)** — loại cà phê ưa khí hậu ôn hòa được người Pháp đưa vào trồng thử nghiệm tại vùng Cầu Đất từ đầu thế kỷ XX, khác với giống Robusta phổ biến ở các vùng thấp hơn của Tây Nguyên.

Về mặt lịch sử – tộc người, cần lưu ý chính xác rằng cây cà phê **không phải cây trồng cổ truyền lâu đời của tất cả các nhóm người K’Ho** (vốn truyền thống làm lúa rẫy, đan lát và gắn bó với Không gian văn hóa Cồng chiêng Tây Nguyên). Tuy nhiên, trong quá trình phát triển nông nghiệp hiện đại vài thập niên qua, nhiều hộ gia đình người K’Ho Cil và K’Ho Lạch sinh sống dưới chân núi Langbiang (huyện Lạc Dương và vùng ven Đà Lạt) đã gắn bó mật thiết với nghề trồng cà phê, từng bước chuyển từ bán cà phê xô sang mô hình hợp tác xã cà phê Arabica chất lượng cao.

## Đặc trưng văn hóa địa phương

Mùa thu hoạch cà phê Arabica quanh vùng Đà Lạt – Lạc Dương thường kéo dài từ khoảng tháng 10 đến tháng 1 năm sau khi tiết trời cao nguyên vào mùa khô nắng nhẹ. Để làm ra hạt cà phê đặc sản (specialty coffee), các nông hộ và nhóm hợp tác cộng đồng K’Ho tuân thủ nguyên tắc **hái chọn lọc 100% trái chín đỏ bằng tay** qua nhiều đợt thay vì tuốt lẫn quả xanh, nhờ đó hạt cà phê tích lũy trọn vẹn lượng đường tự nhiên.

Sau khi thu hái trong ngày, quả cà phê được đưa về rửa nổi để loại bỏ hạt lép rồi sơ chế theo phương pháp **chế biến ướt (washed)** hoặc **chế biến mật ong (honey process)** phơi trên giàn lưới thoáng gió dưới nắng cao nguyên. Khi rang ở mức vừa (medium roast) và pha thủ công, cà phê Arabica vùng Đà Lạt – Langbiang mang hương thơm hoa quả thanh tao, vị chua dịu sáng (acidity tự nhiên như cam quýt) và hậu vị ngọt thanh rất khác với ly cà phê phin Robusta đậm đắng truyền thống.

## Trải nghiệm thực tế tại Đà Lạt

Ngày nay, du khách đến Đà Lạt có thể ghé thăm các nông trại cà phê sinh thái ở vùng Cầu Đất hoặc các hợp tác xã cà phê của cộng đồng người K’Ho dưới chân núi Langbiang. Tại đây, người học được đi dạo dưới tán vườn cà phê xen cây che bóng, nghe chính người trồng giải thích cách phân biệt lá và hạt của giống Bourbon, Typica, Catimor, quan sát giàn phơi nhà kính và trực tiếp nếm thử (cupping/pour-over) mẻ cà phê vừa rang.

Trong các gia đình người K’Ho theo truyền thống mẫu hệ, hình ảnh những người phụ nữ đảm đang trực tiếp quản lý chất lượng hạt phơi và giới thiệu câu chuyện nông trại bằng tiếng Việt rõ ràng để lại ấn tượng rất đẹp cho khách quốc tế.

## Văn hóa giao tiếp và ứng xử

Khi tham quan vườn cà phê đang vào vụ chín, du khách tuyệt đối không tự ý bẻ cành hoặc tuốt thử quả cà phê khi chưa được chủ vườn hướng dẫn để tránh làm gãy mắt hoa của vụ năm sau. Khi trò chuyện với người trồng cà phê người K’Ho, hãy thể hiện sự tôn trọng đối với kiến thức nông nghiệp chuyên môn của họ thay vì nhìn nhận họ bằng những khuôn mẫu cũ kỹ.

Khi được mời nếm thử cà phê Arabica pha giấy lọc không đường sữa, hãy nhấp từng ngụm nhỏ và chia sẻ cảm nhận chân thành về mùi hương, vị chua thanh và hậu vị ngọt.

## Mẫu câu giao tiếp thực tế

• **Anh ơi, điều kiện khí hậu và độ cao ở vùng Đà Lạt – Lạc Dương hợp với giống cà phê Arabica như thế nào ạ?** — *Excuse me, how do the climate and elevation around Da Lat and Lac Duong suit Arabica coffee?*
• **Vì sao nông trại mình chỉ thu hái chọn lọc những trái cà phê đã chín đỏ bằng tay vậy anh?** — *Why does your farm selectively hand-pick only fully ripe red coffee cherries?*
• **Phương pháp sơ chế mật ong và sơ chế ướt làm hương vị ly cà phê khác nhau ra sao ạ?** — *How do honey processing and washed processing change the flavor profile in the cup?*
• **Ly cà phê này có mùi thơm dịu, vị chua thanh nhẹ và hậu vị ngọt rất dễ chịu anh ạ.** — *This cup of coffee has a delicate aroma, bright gentle acidity, and a very pleasant sweet finish.*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy vận dụng vốn từ về giống cà phê Arabica, thu hái trái chín, chế biến ướt/honey và cảm nhận hương vị vào kịch bản luyện nói AI **Trò chuyện với người trồng cà phê tại vùng Đà Lạt** (trình độ B1).

---

*Ảnh: [P. Hughes](https://commons.wikimedia.org/wiki/File:Vietnam_-_coffee_plantation.jpg) · [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).*',
    '## Nguồn gốc và bối cảnh văn hóa

Cao nguyên Lâm Viên (Đà Lạt và huyện Lạc Dương, tỉnh Lâm Đồng) nằm ở độ cao trung bình khoảng 1.400–1.600 mét so với mực nước biển, có biên độ nhiệt ngày đêm rõ rệt, sương mù mát mẻ và tầng đất đỏ bazan màu mỡ. Đây là vùng sinh thái hiếm hoi tại Việt Nam thích hợp đặc biệt với giống **cà phê chè (Arabica)** — loại cà phê ưa khí hậu ôn hòa được người Pháp đưa vào trồng thử nghiệm tại vùng Cầu Đất từ đầu thế kỷ XX, khác với giống Robusta phổ biến ở các vùng thấp hơn của Tây Nguyên.

Về mặt lịch sử – tộc người, cần lưu ý chính xác rằng cây cà phê **không phải cây trồng cổ truyền lâu đời của tất cả các nhóm người K’Ho** (vốn truyền thống làm lúa rẫy, đan lát và gắn bó với Không gian văn hóa Cồng chiêng Tây Nguyên). Tuy nhiên, trong quá trình phát triển nông nghiệp hiện đại vài thập niên qua, nhiều hộ gia đình người K’Ho Cil và K’Ho Lạch sinh sống dưới chân núi Langbiang (huyện Lạc Dương và vùng ven Đà Lạt) đã gắn bó mật thiết với nghề trồng cà phê, từng bước chuyển từ bán cà phê xô sang mô hình hợp tác xã cà phê Arabica chất lượng cao.

## Đặc trưng văn hóa địa phương

Mùa thu hoạch cà phê Arabica quanh vùng Đà Lạt – Lạc Dương thường kéo dài từ khoảng tháng 10 đến tháng 1 năm sau khi tiết trời cao nguyên vào mùa khô nắng nhẹ. Để làm ra hạt cà phê đặc sản (specialty coffee), các nông hộ và nhóm hợp tác cộng đồng K’Ho tuân thủ nguyên tắc **hái chọn lọc 100% trái chín đỏ bằng tay** qua nhiều đợt thay vì tuốt lẫn quả xanh, nhờ đó hạt cà phê tích lũy trọn vẹn lượng đường tự nhiên.

Sau khi thu hái trong ngày, quả cà phê được đưa về rửa nổi để loại bỏ hạt lép rồi sơ chế theo phương pháp **chế biến ướt (washed)** hoặc **chế biến mật ong (honey process)** phơi trên giàn lưới thoáng gió dưới nắng cao nguyên. Khi rang ở mức vừa (medium roast) và pha thủ công, cà phê Arabica vùng Đà Lạt – Langbiang mang hương thơm hoa quả thanh tao, vị chua dịu sáng (acidity tự nhiên như cam quýt) và hậu vị ngọt thanh rất khác với ly cà phê phin Robusta đậm đắng truyền thống.

## Trải nghiệm thực tế tại Đà Lạt

Ngày nay, du khách đến Đà Lạt có thể ghé thăm các nông trại cà phê sinh thái ở vùng Cầu Đất hoặc các hợp tác xã cà phê của cộng đồng người K’Ho dưới chân núi Langbiang. Tại đây, người học được đi dạo dưới tán vườn cà phê xen cây che bóng, nghe chính người trồng giải thích cách phân biệt lá và hạt của giống Bourbon, Typica, Catimor, quan sát giàn phơi nhà kính và trực tiếp nếm thử (cupping/pour-over) mẻ cà phê vừa rang.

Trong các gia đình người K’Ho theo truyền thống mẫu hệ, hình ảnh những người phụ nữ đảm đang trực tiếp quản lý chất lượng hạt phơi và giới thiệu câu chuyện nông trại bằng tiếng Việt rõ ràng để lại ấn tượng rất đẹp cho khách quốc tế.

## Văn hóa giao tiếp và ứng xử

Khi tham quan vườn cà phê đang vào vụ chín, du khách tuyệt đối không tự ý bẻ cành hoặc tuốt thử quả cà phê khi chưa được chủ vườn hướng dẫn để tránh làm gãy mắt hoa của vụ năm sau. Khi trò chuyện với người trồng cà phê người K’Ho, hãy thể hiện sự tôn trọng đối với kiến thức nông nghiệp chuyên môn của họ thay vì nhìn nhận họ bằng những khuôn mẫu cũ kỹ.

Khi được mời nếm thử cà phê Arabica pha giấy lọc không đường sữa, hãy nhấp từng ngụm nhỏ và chia sẻ cảm nhận chân thành về mùi hương, vị chua thanh và hậu vị ngọt.

## Mẫu câu giao tiếp thực tế

• **Anh ơi, điều kiện khí hậu và độ cao ở vùng Đà Lạt – Lạc Dương hợp với giống cà phê Arabica như thế nào ạ?** — *Excuse me, how do the climate and elevation around Da Lat and Lac Duong suit Arabica coffee?*
• **Vì sao nông trại mình chỉ thu hái chọn lọc những trái cà phê đã chín đỏ bằng tay vậy anh?** — *Why does your farm selectively hand-pick only fully ripe red coffee cherries?*
• **Phương pháp sơ chế mật ong và sơ chế ướt làm hương vị ly cà phê khác nhau ra sao ạ?** — *How do honey processing and washed processing change the flavor profile in the cup?*
• **Ly cà phê này có mùi thơm dịu, vị chua thanh nhẹ và hậu vị ngọt rất dễ chịu anh ạ.** — *This cup of coffee has a delicate aroma, bright gentle acidity, and a very pleasant sweet finish.*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy vận dụng vốn từ về giống cà phê Arabica, thu hái trái chín, chế biến ướt/honey và cảm nhận hương vị vào kịch bản luyện nói AI **Trò chuyện với người trồng cà phê tại vùng Đà Lạt** (trình độ B1).

---

*Ảnh: [P. Hughes](https://commons.wikimedia.org/wiki/File:Vietnam_-_coffee_plantation.jpg) · [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).*',
    '## Cultural Origins and Context

Sitting at an elevation of roughly 1,400 to 1,600 meters above sea level, the Lam Vien Plateau encompassing Da Lat and neighboring Lac Duong District (Lam Dong Province) combines fertile volcanic soil, cool mist, and wide day-night temperature swings. These conditions create one of Vietnam''s finest microclimates for **Arabica coffee (ca phe che)**, first planted in areas like Cau Dat in the early twentieth century and distinct from the lower-altitude Robusta dominant elsewhere in the Central Highlands.

From an ethnographic standpoint, it is important to note accurately that coffee cultivation **is not an ancient ancestral tradition across all K’Ho communities**, whose historical heritage centered on upland rice farming, basketry, weaving, and the UNESCO-recognized Central Highlands Gong Culture. Over recent decades of agricultural transition, however, many K’Ho Cil and K’Ho Lach households living around the base of Langbiang Mountain have embraced coffee farming as a vital livelihood—increasingly shifting from bulk commodity harvests toward community-run specialty Arabica cooperatives.

## Distinct Local Characteristics

The main Arabica harvest around Da Lat and Lac Duong runs from late October through January as cool, sunny dry-season weather arrives. To produce specialty-grade beans, participating K’Ho family farms practice **selective hand-picking of 100% ripe red cherries** across multiple passes rather than strip-picking unripe green fruit, allowing natural sugars to develop fully.

Freshly picked cherries are float-sorted the same afternoon and processed via clean **washed fermentation** or **honey processing** on raised mesh drying beds beneath highland sun. Roasted to a balanced medium profile, Da Lat and Langbiang Arabica offers floral aromatics, bright citrus-like acidity, and a clean sweet finish that contrasts notably with bold, dark-roasted Robusta phin coffee.

## Real-Life Experiences in Da Lat

Visitors around Da Lat can arrange farm-to-cup visits at Cau Dat plantations or K’Ho community coffee cooperatives near Langbiang. Walking beneath shade-grown coffee trees, learners hear growers explain how Catimor, Bourbon, and Typica varieties thrive at high altitude, inspect raised solar drying racks, and taste freshly brewed pour-over cups roasted on site.

Within K’Ho communities—where matrilineal family traditions remain respected—women frequently play leading roles in quality sorting, roasting oversight, and welcoming guests with warm explanations of their craft.

## Communication Etiquette and Addressing

When walking through fruiting coffee gardens, never pull branches or pluck cherries without the grower''s invitation, as rough handling damages flowering nodes for the following year''s crop. Approach conversations with K’Ho farmers as skilled specialty agriculturalists, avoiding romanticized generalizations.

When offered a black pour-over tasting cup without condensed milk, sip slowly as it cools slightly and share specific impressions of its aroma, gentle acidity, and sweet aftertaste.

## Practical Conversational Sentences

• **Anh ơi, điều kiện khí hậu và độ cao ở vùng Đà Lạt – Lạc Dương hợp với giống cà phê Arabica như thế nào ạ?** — *Excuse me, how do the climate and elevation around Da Lat and Lac Duong suit Arabica coffee?*
• **Vì sao nông trại mình chỉ thu hái chọn lọc những trái cà phê đã chín đỏ bằng tay vậy anh?** — *Why does your farm selectively hand-pick only fully ripe red coffee cherries?*
• **Phương pháp sơ chế mật ong và sơ chế ướt làm hương vị ly cà phê khác nhau ra sao ạ?** — *How do honey processing and washed processing change the flavor profile in the cup?*
• **Ly cà phê này có mùi thơm dịu, vị chua thanh nhẹ và hậu vị ngọt rất dễ chịu anh ạ.** — *This cup of coffee has a delicate aroma, bright gentle acidity, and a very pleasant sweet finish.*

## Practice with the AI Roleplay Scenario

Practice discussing highland agriculture and flavor notes at B1 level in the AI roleplay scenario **Chatting with a Coffee Grower in the Da Lat Highlands**, exploring Arabica varieties, ripe-cherry harvest timing, processing methods, and tasting impressions.

---

*Image: [P. Hughes](https://commons.wikimedia.org/wiki/File:Vietnam_-_coffee_plantation.jpg) · [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).*',
    'daily-life',
    'Đời sống thường nhật',
    'Miền Trung',
    'Đà Lạt',
    'da-lat',
    'Ban biên tập HolaVietnamese',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Culture & Language Editorial Team',
    '9 phút đọc',
    '9 phút đọc',
    '9 min read',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/1/12/Vietnam_-_coffee_plantation.jpg/1280px-Vietnam_-_coffee_plantation.jpg',
    'B1',
    'community',
    'PUBLISHED',
    0,
    0,
    CURRENT_TIMESTAMP(6),
    '[{"word":"cà phê chè (Arabica)","pronunciation":"","meaning":"Arabica highland coffee","context":"Giống cà phê ưa khí hậu mát lạnh ở độ cao trên 1.400 mét vùng Đà Lạt – Lạc Dương."},{"word":"cộng đồng người K’Ho","pronunciation":"","meaning":"K’Ho indigenous highland community","context":"Cư dân bản địa lâu đời vùng cao nguyên Lâm Viên dưới chân núi Langbiang."},{"word":"thu hái trái chín","pronunciation":"","meaning":"selective ripe-cherry harvesting","context":"Kỹ thuật hái tay từng quả đỏ mọng giúp hạt cà phê đạt độ ngọt và hương thơm cao."},{"word":"mùa vụ thu hoạch","pronunciation":"","meaning":"harvest season","context":"Vụ thu hoạch cà phê Đà Lạt thường diễn ra vào mùa khô cuối năm (tháng 10–tháng 1)."},{"word":"sơ chế ướt / sơ chế mật ong","pronunciation":"","meaning":"washed process / honey process","context":"Hai phương pháp lên men và phơi hạt phổ biến trong sản xuất cà phê chất lượng cao."},{"word":"giàn phơi nhà kính","pronunciation":"","meaning":"raised solar drying beds","context":"Giàn lưới cao thoáng gió giúp hạt cà phê khô đều và sạch sẽ."},{"word":"rang mức vừa","pronunciation":"","meaning":"medium roast","context":"Mức rang giữ trọn hương hoa quả tự nhiên thay vì rang cháy đậm."},{"word":"vị chua thanh","pronunciation":"","meaning":"bright, pleasant acidity","context":"Đặc trưng vị giác tự nhiên như cam quýt chín của hạt cà phê Arabica vùng cao."},{"word":"hậu vị ngọt","pronunciation":"","meaning":"sweet aftertaste / clean finish","context":"Cảm giác ngọt dịu đọng lại nơi cổ họng sau khi nhấp ngụm cà phê nguyên chất."},{"word":"cà phê đặc sản","pronunciation":"","meaning":"specialty coffee","context":"Mô hình sản xuất chú trọng chất lượng từ giống cây, thu hái đến rang pha."}]',
    '["nghe-trong-hoa-lang-hoa-da-lat","van-hoa-ca-phe-viet-nam"]'
)
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    title_vi = VALUES(title_vi),
    title_en = VALUES(title_en),
    subtitle = VALUES(subtitle),
    subtitle_vi = VALUES(subtitle_vi),
    subtitle_en = VALUES(subtitle_en),
    summary = VALUES(summary),
    summary_vi = VALUES(summary_vi),
    summary_en = VALUES(summary_en),
    content = VALUES(content),
    content_vi = VALUES(content_vi),
    content_en = VALUES(content_en),
    category_id = VALUES(category_id),
    category_name = VALUES(category_name),
    region = VALUES(region),
    destination = VALUES(destination),
    destination_id = VALUES(destination_id),
    author = VALUES(author),
    author_role = VALUES(author_role),
    author_role_vi = VALUES(author_role_vi),
    author_role_en = VALUES(author_role_en),
    read_time = VALUES(read_time),
    read_time_vi = VALUES(read_time_vi),
    read_time_en = VALUES(read_time_en),
    cover_image = VALUES(cover_image),
    recommended_level = VALUES(recommended_level),
    topic = VALUES(topic),
    status = CASE WHEN status IN ('ARCHIVED', 'IN_REVIEW') THEN status ELSE VALUES(status) END,
    is_featured = VALUES(is_featured),
    published_at = COALESCE(published_at, VALUES(published_at)),
    useful_phrases = VALUES(useful_phrases),
    related_article_ids = VALUES(related_article_ids);

-- ----------------------------------------------------------------------------
-- Article : nghe-trong-hoa-lang-hoa-da-lat (NEW)
-- Dest    : Đà Lạt [slug: da-lat, filter: da-lat]
-- Words   : VI=896 words | EN=650 words | Phrases=10
-- Sources : https://vietnam.travel/place-to-go/south-central-coast-central-highlands/dalat/ | https://vietnamtourism.gov.vn/ | https://vi.wikipedia.org/wiki/%C4%90%C3%A0_L%E1%BA%A1t
-- Image   : File:Đà Lạt flower park (August 6, 2018) (43977445742).jpg (CC BY-SA 2.0, Author: Damian Vo)
--           File page: https://commons.wikimedia.org/wiki/File:%C4%90%C3%A0_L%E1%BA%A1t_flower_park_(August_6,_2018)_(43977445742).jpg
--           Direct   : https://upload.wikimedia.org/wikipedia/commons/thumb/2/29/%C4%90%C3%A0_L%E1%BA%A1t_flower_park_%28August_6%2C_2018%29_%2843977445742%29.jpg/1280px-%C4%90%C3%A0_L%E1%BA%A1t_flower_park_%28August_6%2C_2018%29_%2843977445742%29.jpg
-- ----------------------------------------------------------------------------
INSERT INTO culture_articles (
    id, title, title_vi, title_en,
    subtitle, subtitle_vi, subtitle_en,
    summary, summary_vi, summary_en,
    content, content_vi, content_en,
    category_id, category_name,
    region, destination, destination_id,
    author, author_role, author_role_vi, author_role_en,
    read_time, read_time_vi, read_time_en,
    cover_image, recommended_level, topic,
    status, is_featured, views, published_at,
    useful_phrases, related_article_ids
)
VALUES (
    'nghe-trong-hoa-lang-hoa-da-lat',
    'Nghề trồng hoa và nhịp sống các làng hoa truyền thống tại Đà Lạt',
    'Nghề trồng hoa và nhịp sống các làng hoa truyền thống tại Đà Lạt',
    'Flower Farming and Everyday Life in Da Lat’s Traditional Flower Villages',
    'Từ những người thợ làm vườn Hà Đông, Vạn Thành, Thái Phiên đến những dãy nhà kính thắp đèn ấm giữa đêm sương.',
    'Từ những người thợ làm vườn Hà Đông, Vạn Thành, Thái Phiên đến những dãy nhà kính thắp đèn ấm giữa đêm sương.',
    'Inside Van Thanh, Thai Phien, and Ha Dong greenhouses where highland gardeners nurture blooms year-round.',
    'Khám phá lịch sử hình thành các làng hoa truyền thống tại Đà Lạt như Hà Đông, Vạn Thành, Thái Phiên nhờ khí hậu ôn hòa quanh năm, đời sống lao động tỉ mỉ của người trồng hoa hồng, hoa cúc, cẩm tú cầu trong nhà kính và cách trò chuyện, tham quan vườn hoa lịch sự.',
    'Khám phá lịch sử hình thành các làng hoa truyền thống tại Đà Lạt như Hà Đông, Vạn Thành, Thái Phiên nhờ khí hậu ôn hòa quanh năm, đời sống lao động tỉ mỉ của người trồng hoa hồng, hoa cúc, cẩm tú cầu trong nhà kính và cách trò chuyện, tham quan vườn hoa lịch sự.',
    'Learn how Da Lat earned its reputation as Vietnam’s City of Flowers across historic villages like Ha Dong, Van Thanh, and Thai Phien, exploring greenhouse cultivation of roses, chrysanthemums, and hydrangeas along with polite garden-visit conversation.',
    '## Nguồn gốc và bối cảnh văn hóa

Với nền nhiệt độ trung bình năm mát mẻ khoảng 18–20°C, ánh nắng dịu và nguồn nước suối dồi dào, Đà Lạt từ lâu được mệnh danh là "Thành phố ngàn hoa" của Việt Nam. Nghề trồng hoa thương phẩm tại đây hình thành rõ nét từ khoảng cuối thập niên 1930–1950 khi những cư dân từ các làng hoa lâu đời ngoại thành Hà Nội (như Ngọc Hà, Nghi Tàm, Quảng Bá, Vạn Phúc) di cư vào cao nguyên Lâm Viên lập ấp, mang theo kinh nghiệm ươm giống tinh tế kết hợp với khí hậu ôn đới núi cao.

Từ những luống hoa ngoài trời ban đầu, Đà Lạt dần hình thành ba làng hoa truyền thống trứ danh gắn với từng thế mạnh riêng: **làng hoa Hà Đông**, **làng hoa Vạn Thành** và **làng hoa Thái Phiên**, cung cấp hoa tươi cắt cành mỗi ngày cho khắp các tỉnh thành trong cả nước.

## Đặc trưng văn hóa địa phương

Mỗi làng hoa ở Đà Lạt mang một vẻ đẹp chuyên biệt theo địa hình đồi dốc. Làng hoa Vạn Thành nằm dọc sườn thung lũng phía tây thành phố nổi tiếng với những dãy nhà kính trồng **hoa hồng nhung, hồng màu**, đồng tiền, cát tường và ly ly thơm ngát. Trong khi đó, làng hoa Thái Phiên bên triền đồi hướng hồ Than Thở lại gắn liền với nghề trồng **hoa cúc**; mỗi khi đêm xuống, hàng nghìn bóng đèn điện chiếu sáng điều tiết chu kỳ sinh trưởng trong nhà kính tạo nên khung cảnh "thung lũng ánh sáng" lung linh giữa sương mù.

Bên cạnh hồng và cúc, Đà Lạt còn rực rỡ sắc **cẩm tú cầu** xanh tím trên sườn đồi mát ẩm, hoa lay ơn dịp Tết và lan hồ điệp công nghệ cao. Đời sống người làm vườn Đà Lạt bắt đầu từ rất sớm: tỉa nụ phụ để bông chính to đều, kiểm soát độ ẩm trong nhà kính, cắt cành lúc sương sớm khi cánh hoa còn ngậm nước rồi bọc giấy đóng thùng gửi xe lạnh ngay trong ngày.

## Trải nghiệm thực tế tại Đà Lạt

Ghé thăm khu vực làng hoa Vạn Thành hoặc các nông trại hoa mở cửa đón khách vào buổi sáng từ 7 đến 9 giờ, du khách nước ngoài sẽ cảm nhận không khí ấm dịu bên trong nhà kính tràn ngập sắc hoa và nhịp làm việc thoăn thoắt, hiền hòa của các cô chú chủ vườn.

Bạn có thể trò chuyện trực tiếp với người trồng hoa về cách giữ hoa tươi lâu trong bình, tìm hiểu tên tiếng Việt giàu chất thơ của từng loài hoa và mua một bó hoa hồng hoặc cẩm tú cầu vừa cắt tại vườn với giá rất bình dị.

## Văn hóa giao tiếp và ứng xử

Khi bước vào tham quan luống hoa hoặc nhà kính của người dân, hãy luôn đi đúng theo lối rãnh nhỏ giữa các luống, không bước đè lên ống tưới nhỏ giọt dưới đất và **không tự ý ngắt hoa, sờ bóp nụ hoa non** vì cánh hoa thương phẩm rất dễ bị thâm dập.

Người Đà Lạt vốn nổi tiếng hiền hòa, nói năng nhỏ nhẹ, lịch thiệp; một lời chào ấm áp, hỏi xin phép trước khi vào luống chụp ảnh và mua ủng hộ một bó hoa nhỏ tại vườn luôn mang lại niềm vui cho cả chủ nhà lẫn khách ghé thăm.

## Mẫu câu giao tiếp thực tế

• **Cô ơi, vườn nhà kính mình đang trồng những loại hoa nào là chính vậy ạ?** — *Auntie, which types of flowers does your greenhouse garden mainly grow?*
• **Hoa cẩm tú cầu và hoa hồng Đà Lạt nở đẹp nhất vào mùa nào trong năm hả cô?** — *In which season of the year do Da Lat hydrangeas and roses bloom at their best, Auntie?*
• **Con mua một bó hoa hồng vừa cắt này mang về cắm bình thì làm sao giữ tươi được lâu ạ?** — *If I buy a freshly cut bouquet of these roses for a vase, how can I keep them fresh longer?*
• **Con xin phép đứng ở lối đi này chụp một tấm ảnh cùng luống hoa cúc vàng được không cô?** — *May I stand along this path to take a photo beside the yellow chrysanthemum bed, Auntie?*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy luyện ngay cách chào hỏi chủ vườn, hỏi tên các loài hoa đặc trưng, cách chăm sóc và mua hoa tươi tại vườn trong kịch bản luyện nói AI **Tham quan làng hoa và trò chuyện với người trồng hoa Đà Lạt** (trình độ A2).

---

*Ảnh: [Damian Vo](https://commons.wikimedia.org/wiki/File:%C4%90%C3%A0_L%E1%BA%A1t_flower_park_(August_6,_2018)_(43977445742).jpg) · [CC BY-SA 2.0](https://creativecommons.org/licenses/by-sa/2.0/).*',
    '## Nguồn gốc và bối cảnh văn hóa

Với nền nhiệt độ trung bình năm mát mẻ khoảng 18–20°C, ánh nắng dịu và nguồn nước suối dồi dào, Đà Lạt từ lâu được mệnh danh là "Thành phố ngàn hoa" của Việt Nam. Nghề trồng hoa thương phẩm tại đây hình thành rõ nét từ khoảng cuối thập niên 1930–1950 khi những cư dân từ các làng hoa lâu đời ngoại thành Hà Nội (như Ngọc Hà, Nghi Tàm, Quảng Bá, Vạn Phúc) di cư vào cao nguyên Lâm Viên lập ấp, mang theo kinh nghiệm ươm giống tinh tế kết hợp với khí hậu ôn đới núi cao.

Từ những luống hoa ngoài trời ban đầu, Đà Lạt dần hình thành ba làng hoa truyền thống trứ danh gắn với từng thế mạnh riêng: **làng hoa Hà Đông**, **làng hoa Vạn Thành** và **làng hoa Thái Phiên**, cung cấp hoa tươi cắt cành mỗi ngày cho khắp các tỉnh thành trong cả nước.

## Đặc trưng văn hóa địa phương

Mỗi làng hoa ở Đà Lạt mang một vẻ đẹp chuyên biệt theo địa hình đồi dốc. Làng hoa Vạn Thành nằm dọc sườn thung lũng phía tây thành phố nổi tiếng với những dãy nhà kính trồng **hoa hồng nhung, hồng màu**, đồng tiền, cát tường và ly ly thơm ngát. Trong khi đó, làng hoa Thái Phiên bên triền đồi hướng hồ Than Thở lại gắn liền với nghề trồng **hoa cúc**; mỗi khi đêm xuống, hàng nghìn bóng đèn điện chiếu sáng điều tiết chu kỳ sinh trưởng trong nhà kính tạo nên khung cảnh "thung lũng ánh sáng" lung linh giữa sương mù.

Bên cạnh hồng và cúc, Đà Lạt còn rực rỡ sắc **cẩm tú cầu** xanh tím trên sườn đồi mát ẩm, hoa lay ơn dịp Tết và lan hồ điệp công nghệ cao. Đời sống người làm vườn Đà Lạt bắt đầu từ rất sớm: tỉa nụ phụ để bông chính to đều, kiểm soát độ ẩm trong nhà kính, cắt cành lúc sương sớm khi cánh hoa còn ngậm nước rồi bọc giấy đóng thùng gửi xe lạnh ngay trong ngày.

## Trải nghiệm thực tế tại Đà Lạt

Ghé thăm khu vực làng hoa Vạn Thành hoặc các nông trại hoa mở cửa đón khách vào buổi sáng từ 7 đến 9 giờ, du khách nước ngoài sẽ cảm nhận không khí ấm dịu bên trong nhà kính tràn ngập sắc hoa và nhịp làm việc thoăn thoắt, hiền hòa của các cô chú chủ vườn.

Bạn có thể trò chuyện trực tiếp với người trồng hoa về cách giữ hoa tươi lâu trong bình, tìm hiểu tên tiếng Việt giàu chất thơ của từng loài hoa và mua một bó hoa hồng hoặc cẩm tú cầu vừa cắt tại vườn với giá rất bình dị.

## Văn hóa giao tiếp và ứng xử

Khi bước vào tham quan luống hoa hoặc nhà kính của người dân, hãy luôn đi đúng theo lối rãnh nhỏ giữa các luống, không bước đè lên ống tưới nhỏ giọt dưới đất và **không tự ý ngắt hoa, sờ bóp nụ hoa non** vì cánh hoa thương phẩm rất dễ bị thâm dập.

Người Đà Lạt vốn nổi tiếng hiền hòa, nói năng nhỏ nhẹ, lịch thiệp; một lời chào ấm áp, hỏi xin phép trước khi vào luống chụp ảnh và mua ủng hộ một bó hoa nhỏ tại vườn luôn mang lại niềm vui cho cả chủ nhà lẫn khách ghé thăm.

## Mẫu câu giao tiếp thực tế

• **Cô ơi, vườn nhà kính mình đang trồng những loại hoa nào là chính vậy ạ?** — *Auntie, which types of flowers does your greenhouse garden mainly grow?*
• **Hoa cẩm tú cầu và hoa hồng Đà Lạt nở đẹp nhất vào mùa nào trong năm hả cô?** — *In which season of the year do Da Lat hydrangeas and roses bloom at their best, Auntie?*
• **Con mua một bó hoa hồng vừa cắt này mang về cắm bình thì làm sao giữ tươi được lâu ạ?** — *If I buy a freshly cut bouquet of these roses for a vase, how can I keep them fresh longer?*
• **Con xin phép đứng ở lối đi này chụp một tấm ảnh cùng luống hoa cúc vàng được không cô?** — *May I stand along this path to take a photo beside the yellow chrysanthemum bed, Auntie?*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy luyện ngay cách chào hỏi chủ vườn, hỏi tên các loài hoa đặc trưng, cách chăm sóc và mua hoa tươi tại vườn trong kịch bản luyện nói AI **Tham quan làng hoa và trò chuyện với người trồng hoa Đà Lạt** (trình độ A2).

---

*Ảnh: [Damian Vo](https://commons.wikimedia.org/wiki/File:%C4%90%C3%A0_L%E1%BA%A1t_flower_park_(August_6,_2018)_(43977445742).jpg) · [CC BY-SA 2.0](https://creativecommons.org/licenses/by-sa/2.0/).*',
    '## Cultural Origins and Context

With year-round temperatures averaging a mild 18–20°C, gentle mountain sunlight, and abundant stream water, Da Lat has long been celebrated across Vietnam as the "City of Thousands of Flowers." Commercial floriculture took root here between the late 1930s and 1950s when experienced flower growers from historic Hanoi villages—such as Ngoc Ha, Nghi Tam, and Quang Ba—settled on the Lam Vien Plateau, uniting Northern horticultural artistry with cool highland microclimates.

Over generations, three flagship flower villages emerged around Da Lat—**Ha Dong**, **Van Thanh**, and **Thai Phien**—supplying millions of freshly cut stems daily to markets nationwide.

## Distinct Local Characteristics

Each traditional flower village follows the contours of Da Lat''s terraced hillsides with its own specialty crops. Van Thanh Flower Village, terraced along a western valley slope, is famous for greenhouses filled with **velvet and pastel roses**, gerberas, lisianthus, and fragrant lilies. Across the hills in Thai Phien Village, growers specialize in **chrysanthemums**; after nightfall, thousands of warm grow-lights inside plastic greenhouses regulate blooming cycles, turning the misty valley into a glowing sea of light.

Rounding out Da Lat''s floral palette are **hydrangeas (cam tu cau)** thriving on damp highland slopes, Tết gladioli, and orchids. A flower farmer''s day begins at dawn: pinching side buds so central blooms grow full, monitoring greenhouse humidity, cutting stems early while petals retain morning moisture, and wrapping bundles in protective paper sleeves for refrigerated transport.

## Real-Life Experiences in Da Lat

Visiting a welcoming garden in Van Thanh Flower Village between 7:00 and 9:00 a.m. lets foreign learners step into sunlit greenhouses fragrant with fresh roses and lilies while watching gardeners trim and grade stems with calm precision.

Visitors can ask growers for practical tips on keeping cut flowers fresh in a vase, learn poetic Vietnamese flower names, and buy a farm-fresh bouquet straight from the grower at modest local prices.

## Communication Etiquette and Addressing

Inside working greenhouses and flower beds, walk carefully along narrow earthen paths, avoid stepping on drip-irrigation tubing, and **never pluck blooms or squeeze young buds**, as delicate petals bruise easily and lose market value.

Da Lat residents are widely admired for their gentle, courteous manner of speaking; greeting the gardener warmly, asking before stepping between rows for photos, and purchasing a small bouquet makes every visit gracious.

## Practical Conversational Sentences

• **Cô ơi, vườn nhà kính mình đang trồng những loại hoa nào là chính vậy ạ?** — *Auntie, which types of flowers does your greenhouse garden mainly grow?*
• **Hoa cẩm tú cầu và hoa hồng Đà Lạt nở đẹp nhất vào mùa nào trong năm hả cô?** — *In which season of the year do Da Lat hydrangeas and roses bloom at their best, Auntie?*
• **Con mua một bó hoa hồng vừa cắt này mang về cắm bình thì làm sao giữ tươi được lâu ạ?** — *If I buy a freshly cut bouquet of these roses for a vase, how can I keep them fresh longer?*
• **Con xin phép đứng ở lối đi này chụp một tấm ảnh cùng luống hoa cúc vàng được không cô?** — *May I stand along this path to take a photo beside the yellow chrysanthemum bed, Auntie?*

## Practice with the AI Roleplay Scenario

Practice friendly garden conversation in the A2 AI roleplay scenario **Visiting a Da Lat Flower Village and Chatting with a Grower**, where you will ask about flower varieties, greenhouse care, vase-life tips, and buying a fresh bouquet.

---

*Image: [Damian Vo](https://commons.wikimedia.org/wiki/File:%C4%90%C3%A0_L%E1%BA%A1t_flower_park_(August_6,_2018)_(43977445742).jpg) · [CC BY-SA 2.0](https://creativecommons.org/licenses/by-sa/2.0/).*',
    'daily-life',
    'Đời sống thường nhật',
    'Miền Trung',
    'Đà Lạt',
    'da-lat',
    'Ban biên tập HolaVietnamese',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Culture & Language Editorial Team',
    '9 phút đọc',
    '9 phút đọc',
    '9 min read',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/2/29/%C4%90%C3%A0_L%E1%BA%A1t_flower_park_%28August_6%2C_2018%29_%2843977445742%29.jpg/1280px-%C4%90%C3%A0_L%E1%BA%A1t_flower_park_%28August_6%2C_2018%29_%2843977445742%29.jpg',
    'A2',
    'crafts',
    'PUBLISHED',
    0,
    0,
    CURRENT_TIMESTAMP(6),
    '[{"word":"làng hoa","pronunciation":"","meaning":"traditional flower-farming village","context":"Các làng nghề chuyên trồng hoa nổi tiếng ở Đà Lạt như Vạn Thành, Thái Phiên, Hà Đông."},{"word":"nhà kính","pronunciation":"","meaning":"greenhouse / polyhouse","context":"Nhà mái lợp màng sáng giúp bảo vệ hoa khỏi mưa đá, sương muối và giữ ẩm ổn định."},{"word":"hoa cẩm tú cầu","pronunciation":"","meaning":"hydrangea blossom","context":"Loài hoa chùm tròn màu xanh lam, tím hồng rất ưa khí hậu mát ẩm của Đà Lạt."},{"word":"hoa cúc / hoa hồng","pronunciation":"","meaning":"chrysanthemum / rose","context":"Hai nhóm hoa cắt cành chủ lực gắn bó lâu đời với sinh kế người làm vườn Đà Lạt."},{"word":"hoa cắt cành","pronunciation":"","meaning":"fresh cut flowers","context":"Hoa thu hoạch theo cành dài để đóng bó vận chuyển đi các chợ hoa lớn."},{"word":"tỉa nụ","pronunciation":"","meaning":"to pinch / prune side buds","context":"Kỹ thuật ngắt bớt nụ phụ để dinh dưỡng tập trung nuôi bông hoa chính to đẹp."},{"word":"luống hoa","pronunciation":"","meaning":"raised flower bed / row","context":"Hàng đất vun cao thẳng tắp trong vườn; khách tham quan chỉ đi ở rãnh giữa các luống."},{"word":"người làm vườn / chủ vườn","pronunciation":"","meaning":"gardener / flower-farm owner","context":"Người trực tiếp ươm giống, chăm sóc và thu hoạch hoa hằng ngày."},{"word":"bó hoa tươi","pronunciation":"","meaning":"fresh flower bouquet","context":"Món quà giản dị, xinh xắn du khách thường mua ủng hộ tại vườn."},{"word":"khí hậu ôn hòa","pronunciation":"","meaning":"temperate, mild highland climate","context":"Điều kiện thời tiết mát mẻ quanh năm tạo nên lợi thế riêng có của Đà Lạt."}]',
    '["ca-phe-cong-dong-kho-da-lat"]'
)
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    title_vi = VALUES(title_vi),
    title_en = VALUES(title_en),
    subtitle = VALUES(subtitle),
    subtitle_vi = VALUES(subtitle_vi),
    subtitle_en = VALUES(subtitle_en),
    summary = VALUES(summary),
    summary_vi = VALUES(summary_vi),
    summary_en = VALUES(summary_en),
    content = VALUES(content),
    content_vi = VALUES(content_vi),
    content_en = VALUES(content_en),
    category_id = VALUES(category_id),
    category_name = VALUES(category_name),
    region = VALUES(region),
    destination = VALUES(destination),
    destination_id = VALUES(destination_id),
    author = VALUES(author),
    author_role = VALUES(author_role),
    author_role_vi = VALUES(author_role_vi),
    author_role_en = VALUES(author_role_en),
    read_time = VALUES(read_time),
    read_time_vi = VALUES(read_time_vi),
    read_time_en = VALUES(read_time_en),
    cover_image = VALUES(cover_image),
    recommended_level = VALUES(recommended_level),
    topic = VALUES(topic),
    status = CASE WHEN status IN ('ARCHIVED', 'IN_REVIEW') THEN status ELSE VALUES(status) END,
    is_featured = VALUES(is_featured),
    published_at = COALESCE(published_at, VALUES(published_at)),
    useful_phrases = VALUES(useful_phrases),
    related_article_ids = VALUES(related_article_ids);
