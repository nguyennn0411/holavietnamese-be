-- ============================================================================
-- Migration : V71__upsert_regional_culture_articles_south.sql
-- Version   : V71
-- Purpose   : UPSERT complete, verified bilingual regional Vietnamese culture
--             articles for SOUTHERN VIETNAM (SOUTH) (8 articles).
-- Scope     : Destinations: thanh-pho-ho-chi-minh (Thành phố Hồ Chí Minh), can-tho (Cần Thơ), phu-quoc (Phú Quốc), con-dao (Côn Đảo).
-- Reused IDs: cho-noi-mientay.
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
-- Article : tet-truyen-thong-sai-gon (NEW)
-- Dest    : Thành phố Hồ Chí Minh [slug: thanh-pho-ho-chi-minh, filter: hcmc]
-- Words   : VI=1119 words | EN=892 words | Phrases=10
-- Sources : https://vietnam.travel/things-to-do/tet-vietnam-lunar-new-year/ | https://vietnam.travel/place-to-go/southeastern-vietnam/ho-chi-minh-city/ | https://vi.wikipedia.org/wiki/%C4%90%C6%B0%E1%BB%9Dng_hoa_Nguy%E1%BB%85n_Hu%E1%BB%87
-- Image   : File:2017-02-06, HCM, Nguyuen Hue Street, Tet I.jpg (CC BY-SA 4.0, Author: Riadchikova)
--           File page: https://commons.wikimedia.org/wiki/File:2017-02-06,_HCM,_Nguyuen_Hue_Street,_Tet_I.jpg
--           Direct   : https://upload.wikimedia.org/wikipedia/commons/thumb/e/e3/2017-02-06%2C_HCM%2C_Nguyuen_Hue_Street%2C_Tet_I.jpg/1280px-2017-02-06%2C_HCM%2C_Nguyuen_Hue_Street%2C_Tet_I.jpg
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
    'tet-truyen-thong-sai-gon',
    'Tết truyền thống Sài Gòn: Sắc mai vàng, bánh tét và mâm cơm sum vầy phương Nam',
    'Tết truyền thống Sài Gòn: Sắc mai vàng, bánh tét và mâm cơm sum vầy phương Nam',
    'Traditional Tet in Saigon: Golden Apricot Blossoms, Cylindrical Sticky Rice Cakes, and Southern Hospitality',
    'Nắng ấm tháng Giêng trên đường hoa Nguyễn Huệ, nồi thịt kho hột vịt nước dừa và lời mời ăn Tết hào sảng ở TP. Hồ Chí Minh.',
    'Nắng ấm tháng Giêng trên đường hoa Nguyễn Huệ, nồi thịt kho hột vịt nước dừa và lời mời ăn Tết hào sảng ở TP. Hồ Chí Minh.',
    'Warm spring sunshine along Nguyen Hue Flower Street, coconut-braised pork with eggs, and openhearted New Year visits in Ho Chi Minh City.',
    'Khám phá bản sắc đón Tết Nguyên Đán tại TP. Hồ Chí Minh: không gian chợ hoa "Trên bến dưới thuyền" Bến Bình Đông, Đường hoa Nguyễn Huệ rực rỡ bông mai vàng, mâm cơm bánh tét, thịt kho hột vịt, canh khổ qua, mâm ngũ quả "cầu vừa đủ xài" và cách xưng hô, chúc Tết thân tình kiểu Nam Bộ.',
    'Khám phá bản sắc đón Tết Nguyên Đán tại TP. Hồ Chí Minh: không gian chợ hoa "Trên bến dưới thuyền" Bến Bình Đông, Đường hoa Nguyễn Huệ rực rỡ bông mai vàng, mâm cơm bánh tét, thịt kho hột vịt, canh khổ qua, mâm ngũ quả "cầu vừa đủ xài" và cách xưng hô, chúc Tết thân tình kiểu Nam Bộ.',
    'Experience Lunar New Year in Ho Chi Minh City—from yellow mai blossoms along Ben Binh Dong canal boats and Nguyen Hue Flower Street to Southern holiday dishes like banh tet, braised pork with duck eggs, stuffed bitter melon soup, and warm Southern greetings.',
    '## Nguồn gốc và bối cảnh văn hóa

Cùng chung ý nghĩa thiêng liêng đoàn viên gia đình và tưởng nhớ tổ tiên như mọi miền đất nước, nhưng Tết Nguyên Đán tại Thành phố Hồ Chí Minh (Sài Gòn) mang sắc thái phóng khoáng, rực rỡ rất riêng gắn với tiết trời nắng ấm phương Nam khoảng 28–32°C vào dịp đầu xuân. Từ khoảng rằm tháng Chạp, hàng trăm ghe thuyền chở đầy hoa kiểng từ các nhà vườn miền Tây (như Chợ Lách – Bến Tre, Sa Đéc – Đồng Tháp) cập dọc kênh Tàu Hủ tại Bến Bình Đông (Quận 8), tạo nên khung cảnh chợ hoa xuân **"Trên bến dưới thuyền"** độc đáo bậc nhất đô thị.

Ngay tại trung tâm Quận 1, **Đường hoa Nguyễn Huệ** và Hội hoa xuân Tao Đàn trở thành không gian dạo xuân quen thuộc nơi người dân thành phố mặc áo dài chụp ảnh đầu năm. Là đô thị hội tụ cư dân từ khắp ba miền, Tết Sài Gòn vừa giữ đậm cốt cách Nam Bộ vừa dung hòa đa dạng nếp nhà của nhiều vùng quê khác nhau.

## Đặc trưng văn hóa địa phương

Biểu tượng mùa xuân tiêu biểu nhất trong các gia đình phương Nam là chậu **mai vàng** (người Nam Bộ thường gọi thân mật là **bông mai**). Khác với cành đào hồng ưa lạnh ở Hà Nội, cây mai vàng năm cánh đến mười hai cánh nở bừng dưới nắng ấm miền Nam tượng trưng cho sự may mắn, phú quý và khởi đầu hanh thông. Trên bàn thờ gia tiên, **mâm ngũ quả Nam Bộ** thường gửi gắm ước nguyện bình dị qua cách đọc chệch âm dân gian *"Cầu – Dừa (vừa) – Đủ – Xài"*: trái mãng cầu, trái dừa xiêm, trái đu đủ, trái xoài vàng và thêm trái sung hoặc cặp dưa hấu tròn xanh (khác với miền Bắc, nhiều gia đình Nam Bộ truyền thống ít bày nải chuối trên mâm cúng Tết).

Trên bàn ăn ngày Tết Sài Gòn, món bánh chủ đạo là **bánh tét** gói lá chuối hình trụ dài — có cả bánh tét nhân đậu xanh thịt mỡ đậm đà lẫn bánh tét nhân chuối, nhân dừa ngọt bùi; khi ăn dùng chính sợi dây lạt buộc bánh tét cắt thành từng **khoanh bánh** tròn đều. Đi cùng bánh tét là nồi **thịt kho hột vịt** (thịt ba rọi kho trứng vịt với nước dừa tươi sánh màu cánh gián) ăn kèm củ kiệu, dưa giá chua giòn, và tô **canh khổ qua nhồi thịt** mang ước mong mọi điều vất vả ("khổ") của năm cũ sẽ "qua" đi để đón năm mới suôn sẻ. Tất nhiên, nhiều gia đình gốc Bắc hoặc gia đình trẻ tại TP. Hồ Chí Minh ngày nay vẫn bày cả bánh chưng lẫn bánh tét trên cùng một mâm cỗ.

## Trải nghiệm thực tế tại Thành phố Hồ Chí Minh

Khi được bạn bè mời đến nhà chúc Tết tại Sài Gòn vào mùng Một hoặc mùng Hai, người nước ngoài sẽ cảm nhận ngay sự cởi mở, thân tình ngay từ cổng nhà. Chủ nhà thường đon đả mời khách *"Vô nhà chơi con!"*, rót nước trà hoặc nước ngọt mát, bày khay mứt dừa, hạt dưa, mứt mãng cầu và rất hay giữ khách ở lại dùng bữa cơm gia đình thân mật.

Chỉ cần ngồi bên bàn ăn thử một khoanh bánh tét dẻo thơm kèm miếng thịt kho nước dừa mềm rục và củ kiệu giòn ngọt, bạn sẽ hiểu vì sao người Sài Gòn xem việc mời khách dùng bữa ngày xuân là cách chia sẻ niềm vui năm mới.

## Văn hóa giao tiếp và ứng xử

Trong giao tiếp chúc Tết tại gia đình Nam Bộ, người nhỏ tuổi thường xưng **"con"** (hoặc "cháu") với cô, chú, bác, dì lớn tuổi ("Dạ con chào dì Năm, năm mới con chúc dì thật nhiều sức khỏe, vạn sự như ý ạ!"). Khi đến thăm nhà dịp Tết, mang theo một túi trái cây tươi, hộp trà hoặc hộp bánh nhỏ làm quà đầu xuân là cử chỉ rất tinh tế.

Khi được chủ nhà mời lì xì lấy may hoặc gắp thức ăn mời nhiệt tình (*"Ăn thêm khoanh bánh tét đi con, đừng ngại nghen!"*), bạn hãy nhận bằng hai tay, vui vẻ thưởng thức và khen món nhà làm thơm ngon. Nếu đã no hoặc cần đi chúc Tết nơi khác, hãy từ chối khéo léo kèm lời cảm ơn chân thành.

## Mẫu câu giao tiếp thực tế

• **Dạ con chào dì Năm! Đầu năm mới con chúc dì và gia đình dồi dào sức khỏe, vạn sự như ý ạ!** — *Hello Auntie Nam! For the New Year, I wish you and your family abundant health and everything going as wished!*
• **Chậu bông mai vàng trước sân nhà mình năm nay nở đều và rực rỡ quá dì ơi.** — *The potted yellow apricot blossom tree in your front yard is blooming so evenly and brightly this year, Auntie.*
• **Món canh khổ qua và thịt kho hột vịt trong ngày Tết Sài Gòn có ý nghĩa gì vậy dì?** — *What special meaning do stuffed bitter melon soup and coconut-braised pork with eggs hold during Saigon Tet, Auntie?*
• **Dạ con cảm ơn dì nhiều lắm, bánh tét dì gói dẻo thơm quá, con xin phép ăn thêm một khoanh nghen!** — *Thank you so much, Auntie—your homemade banh tet is so chewy and fragrant, may I have one more slice!*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy bước ngay vào không khí sum vầy phương Nam với kịch bản luyện nói AI **Đến nhà người bạn ở Sài Gòn chúc Tết** (trình độ A2) cùng nhân vật Dì Năm để thực hành chào hỏi bằng cách xưng hô "dì – con", tặng quà xuân, trò chuyện về bông mai, bánh tét, thịt kho hột vịt và đáp lại lời mời dùng bữa tự nhiên.

---

*Ảnh: [Riadchikova](https://commons.wikimedia.org/wiki/File:2017-02-06,_HCM,_Nguyuen_Hue_Street,_Tet_I.jpg) · [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).*',
    '## Nguồn gốc và bối cảnh văn hóa

Cùng chung ý nghĩa thiêng liêng đoàn viên gia đình và tưởng nhớ tổ tiên như mọi miền đất nước, nhưng Tết Nguyên Đán tại Thành phố Hồ Chí Minh (Sài Gòn) mang sắc thái phóng khoáng, rực rỡ rất riêng gắn với tiết trời nắng ấm phương Nam khoảng 28–32°C vào dịp đầu xuân. Từ khoảng rằm tháng Chạp, hàng trăm ghe thuyền chở đầy hoa kiểng từ các nhà vườn miền Tây (như Chợ Lách – Bến Tre, Sa Đéc – Đồng Tháp) cập dọc kênh Tàu Hủ tại Bến Bình Đông (Quận 8), tạo nên khung cảnh chợ hoa xuân **"Trên bến dưới thuyền"** độc đáo bậc nhất đô thị.

Ngay tại trung tâm Quận 1, **Đường hoa Nguyễn Huệ** và Hội hoa xuân Tao Đàn trở thành không gian dạo xuân quen thuộc nơi người dân thành phố mặc áo dài chụp ảnh đầu năm. Là đô thị hội tụ cư dân từ khắp ba miền, Tết Sài Gòn vừa giữ đậm cốt cách Nam Bộ vừa dung hòa đa dạng nếp nhà của nhiều vùng quê khác nhau.

## Đặc trưng văn hóa địa phương

Biểu tượng mùa xuân tiêu biểu nhất trong các gia đình phương Nam là chậu **mai vàng** (người Nam Bộ thường gọi thân mật là **bông mai**). Khác với cành đào hồng ưa lạnh ở Hà Nội, cây mai vàng năm cánh đến mười hai cánh nở bừng dưới nắng ấm miền Nam tượng trưng cho sự may mắn, phú quý và khởi đầu hanh thông. Trên bàn thờ gia tiên, **mâm ngũ quả Nam Bộ** thường gửi gắm ước nguyện bình dị qua cách đọc chệch âm dân gian *"Cầu – Dừa (vừa) – Đủ – Xài"*: trái mãng cầu, trái dừa xiêm, trái đu đủ, trái xoài vàng và thêm trái sung hoặc cặp dưa hấu tròn xanh (khác với miền Bắc, nhiều gia đình Nam Bộ truyền thống ít bày nải chuối trên mâm cúng Tết).

Trên bàn ăn ngày Tết Sài Gòn, món bánh chủ đạo là **bánh tét** gói lá chuối hình trụ dài — có cả bánh tét nhân đậu xanh thịt mỡ đậm đà lẫn bánh tét nhân chuối, nhân dừa ngọt bùi; khi ăn dùng chính sợi dây lạt buộc bánh tét cắt thành từng **khoanh bánh** tròn đều. Đi cùng bánh tét là nồi **thịt kho hột vịt** (thịt ba rọi kho trứng vịt với nước dừa tươi sánh màu cánh gián) ăn kèm củ kiệu, dưa giá chua giòn, và tô **canh khổ qua nhồi thịt** mang ước mong mọi điều vất vả ("khổ") của năm cũ sẽ "qua" đi để đón năm mới suôn sẻ. Tất nhiên, nhiều gia đình gốc Bắc hoặc gia đình trẻ tại TP. Hồ Chí Minh ngày nay vẫn bày cả bánh chưng lẫn bánh tét trên cùng một mâm cỗ.

## Trải nghiệm thực tế tại Thành phố Hồ Chí Minh

Khi được bạn bè mời đến nhà chúc Tết tại Sài Gòn vào mùng Một hoặc mùng Hai, người nước ngoài sẽ cảm nhận ngay sự cởi mở, thân tình ngay từ cổng nhà. Chủ nhà thường đon đả mời khách *"Vô nhà chơi con!"*, rót nước trà hoặc nước ngọt mát, bày khay mứt dừa, hạt dưa, mứt mãng cầu và rất hay giữ khách ở lại dùng bữa cơm gia đình thân mật.

Chỉ cần ngồi bên bàn ăn thử một khoanh bánh tét dẻo thơm kèm miếng thịt kho nước dừa mềm rục và củ kiệu giòn ngọt, bạn sẽ hiểu vì sao người Sài Gòn xem việc mời khách dùng bữa ngày xuân là cách chia sẻ niềm vui năm mới.

## Văn hóa giao tiếp và ứng xử

Trong giao tiếp chúc Tết tại gia đình Nam Bộ, người nhỏ tuổi thường xưng **"con"** (hoặc "cháu") với cô, chú, bác, dì lớn tuổi ("Dạ con chào dì Năm, năm mới con chúc dì thật nhiều sức khỏe, vạn sự như ý ạ!"). Khi đến thăm nhà dịp Tết, mang theo một túi trái cây tươi, hộp trà hoặc hộp bánh nhỏ làm quà đầu xuân là cử chỉ rất tinh tế.

Khi được chủ nhà mời lì xì lấy may hoặc gắp thức ăn mời nhiệt tình (*"Ăn thêm khoanh bánh tét đi con, đừng ngại nghen!"*), bạn hãy nhận bằng hai tay, vui vẻ thưởng thức và khen món nhà làm thơm ngon. Nếu đã no hoặc cần đi chúc Tết nơi khác, hãy từ chối khéo léo kèm lời cảm ơn chân thành.

## Mẫu câu giao tiếp thực tế

• **Dạ con chào dì Năm! Đầu năm mới con chúc dì và gia đình dồi dào sức khỏe, vạn sự như ý ạ!** — *Hello Auntie Nam! For the New Year, I wish you and your family abundant health and everything going as wished!*
• **Chậu bông mai vàng trước sân nhà mình năm nay nở đều và rực rỡ quá dì ơi.** — *The potted yellow apricot blossom tree in your front yard is blooming so evenly and brightly this year, Auntie.*
• **Món canh khổ qua và thịt kho hột vịt trong ngày Tết Sài Gòn có ý nghĩa gì vậy dì?** — *What special meaning do stuffed bitter melon soup and coconut-braised pork with eggs hold during Saigon Tet, Auntie?*
• **Dạ con cảm ơn dì nhiều lắm, bánh tét dì gói dẻo thơm quá, con xin phép ăn thêm một khoanh nghen!** — *Thank you so much, Auntie—your homemade banh tet is so chewy and fragrant, may I have one more slice!*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy bước ngay vào không khí sum vầy phương Nam với kịch bản luyện nói AI **Đến nhà người bạn ở Sài Gòn chúc Tết** (trình độ A2) cùng nhân vật Dì Năm để thực hành chào hỏi bằng cách xưng hô "dì – con", tặng quà xuân, trò chuyện về bông mai, bánh tét, thịt kho hột vịt và đáp lại lời mời dùng bữa tự nhiên.

---

*Ảnh: [Riadchikova](https://commons.wikimedia.org/wiki/File:2017-02-06,_HCM,_Nguyuen_Hue_Street,_Tet_I.jpg) · [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).*',
    '## Cultural Origins and Context

Sharing the nationwide spirit of family reunion and ancestral gratitude, Lunar New Year (Tet) in Ho Chi Minh City (Saigon) unfolds beneath bright tropical sunshine averaging 28–32°C, giving Southern celebrations an open-air, vibrant warmth. Around mid-twelfth lunar month, hundreds of wooden cargo boats from Mekong Delta nursery towns like Cho Lach and Sa Dec moor along the Tau Hu Canal at Ben Binh Dong (District 8), creating Saigon''s beloved **"On the Wharf, Afloat on Boats" (Tren ben duoi thuyen)** floating flower market.

Downtown in District 1, **Nguyen Hue Flower Street** and the Tao Dan Spring Flower Festival draw families dressed in colorful *ao dai* for New Year portraits. As a cosmopolitan metropolis home to residents from every province, Ho Chi Minh City celebrates unmistakably Southern customs while welcoming diverse regional family traditions side by side.

## Distinct Local Characteristics

The quintessential floral emblem of a Southern Tet home is the **yellow apricot blossom tree (mai vang**, affectionately called **bong mai** in Southern speech). Whereas Hanoi''s pink peach blossoms thrive in winter chill, bright five- to twelve-petaled golden mai blooms open under warm Southern sun, symbolizing prosperity, joy, and smooth beginnings. On the family altar, a classic **Southern five-fruit tray (mam ngu qua)** expresses a gentle folk wordplay—*"Cau – Dua (vua) – Du – Xai"* ("Praying for just enough to live comfortably")—arranged with soursop (*mang cau*), fresh coconut (*dua*), papaya (*du du*), and ripe mango (*xoai*), often paired with figs or round green watermelons.

On a Saigon holiday table, the centerpiece rice cake is cylindrical banana-leaf-wrapped **banh tet**, crafted in both savoury mung-bean-and-pork-belly and sweet banana fillings, neatly sliced into round medallions (**khoanh banh**) using the cake''s own wrapping string. Accompanying banh tet are two iconic Southern Tet dishes: **thit kho hot vit** (pork belly and duck eggs slow-braised in fresh coconut water to a glossy caramel hue), served with crisp pickled scallions (*cu kieu*) and bean-sprout pickles (*dua gia*), and **canh kho qua nhoi thit** (pork-stuffed bitter melon soup), expressing the New Year wish that past hardships (*kho*) will pass away (*qua*). Reflecting Saigon''s diversity, many households today happily serve both banh tet and Northern banh chung together.

## Real-Life Experiences in Ho Chi Minh City

Foreign visitors invited to a friend''s family home in Saigon during the first days of Tet immediately feel Southern Vietnam''s easygoing warmth. Hosts greet guests right at the gate with a cheerful *"Vo nha choi con!"* ("Come on inside!"), offer chilled drinks or fragrant tea alongside coconut ribbons and candied soursop, and almost always invite guests to stay for a relaxed family meal.

Tasting a chewy slice of banh tet beside tender coconut-braised pork and tangy pickled cu kieu around a lively family table captures the heart of Saigon''s New Year hospitality.

## Communication Etiquette and Addressing

When visiting elders or a friend''s parents in Southern Vietnam, younger guests commonly use the warm pronoun pair **"con – co/chu/di/bac"** ("Da con chao di Nam, chuc di nam moi doi dao suc khoe, van su nhu y!"). Bringing a small gift bag of fresh fruit, tea, or biscuits for the household is thoughtful and appreciated.

If the host offers a red lucky envelope (*li xi*) or urges you to try another helping (*"An them khoanh banh tet di con, dung ngai nghen!"*), receive with both hands, taste happily, and compliment the home cooking. When full or heading to your next visit, decline extra servings gently with sincere thanks.

## Practical Conversational Sentences

• **Dạ con chào dì Năm! Đầu năm mới con chúc dì và gia đình dồi dào sức khỏe, vạn sự như ý ạ!** — *Hello Auntie Nam! For the New Year, I wish you and your family abundant health and everything going as wished!*
• **Chậu bông mai vàng trước sân nhà mình năm nay nở đều và rực rỡ quá dì ơi.** — *The potted yellow apricot blossom tree in your front yard is blooming so evenly and brightly this year, Auntie.*
• **Món canh khổ qua và thịt kho hột vịt trong ngày Tết Sài Gòn có ý nghĩa gì vậy dì?** — *What special meaning do stuffed bitter melon soup and coconut-braised pork with eggs hold during Saigon Tet, Auntie?*
• **Dạ con cảm ơn dì nhiều lắm, bánh tét dì gói dẻo thơm quá, con xin phép ăn thêm một khoanh nghen!** — *Thank you so much, Auntie—your homemade banh tet is so chewy and fragrant, may I have one more slice!*

## Practice with the AI Roleplay Scenario

Step right into a welcoming Southern home in the A2 AI roleplay scenario **Visiting a Friend’s Family in Saigon for Tet Greetings**, where you will greet Auntie Nam ("Di Nam") using "di – con", present a small gift, ask about yellow mai blossoms, banh tet, and braised pork with eggs, and respond warmly to a meal invitation.

---

*Image: [Riadchikova](https://commons.wikimedia.org/wiki/File:2017-02-06,_HCM,_Nguyuen_Hue_Street,_Tet_I.jpg) · [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).*',
    'tradition',
    'Lễ hội & Phong tục',
    'Miền Nam',
    'Thành phố Hồ Chí Minh',
    'hcmc',
    'Ban biên tập HolaVietnamese',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Culture & Language Editorial Team',
    '9 phút đọc',
    '9 phút đọc',
    '9 min read',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/e/e3/2017-02-06%2C_HCM%2C_Nguyuen_Hue_Street%2C_Tet_I.jpg/1280px-2017-02-06%2C_HCM%2C_Nguyuen_Hue_Street%2C_Tet_I.jpg',
    'A2',
    'festivals',
    'PUBLISHED',
    1,
    0,
    CURRENT_TIMESTAMP(6),
    '[{"word":"bông mai vàng","pronunciation":"","meaning":"yellow apricot blossom (Southern term)","context":"Loài hoa vàng rực nở dưới nắng phương Nam, biểu tượng may mắn Tết Sài Gòn (\\"bông\\" = hoa)."},{"word":"bánh tét","pronunciation":"","meaning":"cylindrical banana-leaf sticky rice cake","context":"Bánh truyền thống ngày Tết miền Nam và miền Trung, có cả nhân mặn lẫn nhân chuối ngọt."},{"word":"khoanh bánh","pronunciation":"","meaning":"round medallion slice of banh tet","context":"Đơn vị gọi từng lát bánh tét cắt tròn đều bằng sợi dây lạt."},{"word":"thịt kho hột vịt","pronunciation":"","meaning":"pork belly braised with duck eggs in coconut water","context":"Món mặn truyền thống không thể thiếu trong nồi cơm Tết Nam Bộ (\\"hột vịt\\" = trứng vịt)."},{"word":"canh khổ qua","pronunciation":"","meaning":"stuffed bitter melon soup","context":"Món canh gửi gắm mong ước mọi nỗi vất vả (\\"khổ\\") sẽ bước \\"qua\\" trong năm mới."},{"word":"củ kiệu","pronunciation":"","meaning":"sweet-sour pickled scallions","context":"Món chua giòn đặc trưng ăn kèm bánh tét và thịt kho hột vịt ngày Tết miền Nam."},{"word":"cầu vừa đủ xài","pronunciation":"","meaning":"Southern five-fruit tray wordplay (soursop, coconut, papaya, mango)","context":"Ước nguyện năm mới ấm no, đủ đầy bình dị trên mâm ngũ quả Nam Bộ."},{"word":"vô nhà chơi / nghen","pronunciation":"","meaning":"come on into the house / friendly Southern sentence particle","context":"Cách mời khách thân mật, hiếu khách rất tự nhiên trong lời nói người Sài Gòn – Nam Bộ."},{"word":"lì xì đầu năm","pronunciation":"","meaning":"New Year lucky red envelope","context":"Trao bao đỏ mừng tuổi lấy hên cho trẻ nhỏ và chúc phúc người lớn tuổi."},{"word":"chúc Tết","pronunciation":"","meaning":"to pay a New Year visit and offer Tet wishes","context":"Hoạt động thăm hỏi họ hàng, bạn bè, thầy cô trong những ngày đầu xuân."}]',
    '["van-hoa-mua-ban-cho-ben-thanh","phong-tuc-tet-nguyen-dan","tet-truyen-thong-ha-noi"]'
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
-- Article : van-hoa-mua-ban-cho-ben-thanh (NEW)
-- Dest    : Thành phố Hồ Chí Minh [slug: thanh-pho-ho-chi-minh, filter: hcmc]
-- Words   : VI=944 words | EN=726 words | Phrases=10
-- Sources : https://vietnam.travel/place-to-go/southeastern-vietnam/ho-chi-minh-city/ | https://vietnamtourism.gov.vn/ | https://vi.wikipedia.org/wiki/Ch%E1%BB%A3_B%E1%BA%BFn_Th%C3%A0nh
-- Image   : File:Ben Thanh, Ciudad Ho Chi Minh, Vietnam, 2013-08-14, DD 01.JPG (CC BY-SA 3.0, Author: Diego Delso)
--           File page: https://commons.wikimedia.org/wiki/File:Ben_Thanh,_Ciudad_Ho_Chi_Minh,_Vietnam,_2013-08-14,_DD_01.JPG
--           Direct   : https://upload.wikimedia.org/wikipedia/commons/thumb/f/f5/Ben_Thanh%2C_Ciudad_Ho_Chi_Minh%2C_Vietnam%2C_2013-08-14%2C_DD_01.JPG/1280px-Ben_Thanh%2C_Ciudad_Ho_Chi_Minh%2C_Vietnam%2C_2013-08-14%2C_DD_01.JPG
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
    'van-hoa-mua-ban-cho-ben-thanh',
    'Văn hóa giao tiếp và mua bán tại chợ Bến Thành: Nhịp thương hồ giữa lòng Sài Gòn',
    'Văn hóa giao tiếp và mua bán tại chợ Bến Thành: Nhịp thương hồ giữa lòng Sài Gòn',
    'Market Culture and Polite Bargaining at Ben Thanh Market in Ho Chi Minh City',
    'Hơn một thế kỷ dưới tháp đồng hồ cửa Nam và nghệ thuật hỏi giá, thương lượng vui vẻ đúng ngữ cảnh.',
    'Hơn một thế kỷ dưới tháp đồng hồ cửa Nam và nghệ thuật hỏi giá, thương lượng vui vẻ đúng ngữ cảnh.',
    'Over a century beneath the iconic South Gate clock tower and how to tell fixed-price counters from negotiable stalls.',
    'Tìm hiểu lịch sử chợ Bến Thành từ năm 1914 đến nay, các phân khu hàng thủ công, cà phê, vải vóc và ẩm thực Nam Bộ, cách phân biệt quầy niêm yết giá cố định với sạp quà lưu niệm có thể thương lượng nhẹ nhàng, cùng bí quyết giao tiếp mua bán lịch thiệp.',
    'Tìm hiểu lịch sử chợ Bến Thành từ năm 1914 đến nay, các phân khu hàng thủ công, cà phê, vải vóc và ẩm thực Nam Bộ, cách phân biệt quầy niêm yết giá cố định với sạp quà lưu niệm có thể thương lượng nhẹ nhàng, cùng bí quyết giao tiếp mua bán lịch thiệp.',
    'Explore Ben Thanh Market’s history since 1914, its handicraft, coffee, textile, and food sections, how to distinguish fixed-price stalls from negotiable souvenir booths without stereotypes, and polite Vietnamese bargaining phrases.',
    '## Nguồn gốc và bối cảnh văn hóa

Nằm ngay giao điểm trung tâm Quận 1 với hình ảnh tháp đồng hồ ba mặt nổi bật ở Cửa Nam, **chợ Bến Thành** là một trong những biểu tượng kiến trúc và đời sống thương mại lâu đời nhất của Thành phố Hồ Chí Minh. Tiền thân của chợ vốn là khu chợ nằm bên bờ sông Bến Nghé gần thành Gia Định xưa; đến năm 1912–1914, ngôi chợ mới được xây dựng khang trang tại vị trí hiện nay và hoạt động liên tục suốt hơn một thế kỷ.

Không chỉ là điểm tham quan du lịch nổi tiếng, chợ Bến Thành vẫn là không gian buôn bán thực tế với hơn một nghìn sạp hàng gia truyền nối tiếp từ đời mẹ sang đời con, phản ánh rõ nét phong cách giao thương nhanh nhẹn, xởi lởi của đô thị phương Nam.

## Đặc trưng văn hóa địa phương

Bên trong lòng chợ được bố trí theo bốn cửa chính (Đông, Tây, Nam, Bắc) gắn với từng nhóm mặt hàng quen thuộc: vải lụa và áo dài may đo nhanh; hàng thủ công mỹ nghệ như nón lá vẽ tay, đồ sơn mài, túi mây tre đan; đặc sản khô gồm hạt điều, cà phê rang xay, trà sen, mứt trái cây; và khu ẩm thực truyền thống rộn rã mùi bún mắm, bánh xèo, gỏi cuốn, chè Nam Bộ.

Khi mua sắm tại chợ Bến Thành hiện nay, người học cần hiểu rõ một thực tế quan trọng để giao tiếp đúng mực: **không phải mọi sạp hàng trong chợ đều nói thách hay phải mặc cả theo một tỷ lệ cố định**. Toàn bộ khu ẩm thực ăn uống, các quầy đặc sản đóng gói thương hiệu và nhiều sạp gắn biển **"Giá niêm yết / Fixed Price"** đều bán đúng giá công khai. Trong khi đó, tại một số sạp quà lưu niệm thủ công, quần áo hoặc khi khách mua số lượng nhiều món làm quà, việc hỏi giảm giá nhẹ nhàng, vui vẻ vẫn là nét giao tiếp bình thường, thân thiện giữa người mua và tiểu thương.

## Trải nghiệm thực tế tại Thành phố Hồ Chí Minh

Dạo bước qua các lối đi rực rỡ sắc màu trong chợ Bến Thành, du khách sẽ nghe các cô, các chị tiểu thương chào mời bằng nhiều thứ tiếng nhưng đặc biệt hào hứng và thiện cảm ngay khi thấy khách nước ngoài hỏi chuyện bằng tiếng Việt: *"Chị ơi, nón lá này nhiêu tiền vậy chị?"*.

Sau khi chọn được vài chiếc nón lá vẽ tay hoặc gói cà phê rang mộc thơm nồng, ghé qua khu ăn uống giữa chợ thưởng thức một ly chè đậu thập cẩm hay đĩa gỏi cuốn tôm thịt là trải nghiệm trọn vẹn chất Sài Gòn.

## Văn hóa giao tiếp và ứng xử

Nghệ thuật thương lượng tại chợ Việt Nam luôn đặt **nụ cười và sự tôn trọng** lên hàng đầu. Trước tiên, hãy khen điểm bạn thích ở món hàng, hỏi rõ giá và xem sạp có bảng giá cố định hay không; nếu sạp cho phép trả giá, bạn có thể đề xuất bớt nhẹ hoặc xin giá ưu đãi khi mua hai, ba món (*"Em mua hai cái làm quà, chị bớt cho em chút xíu lấy lộc nghen!"*).

Một lưu ý văn hóa nhỏ rất hữu ích: vào đầu giờ sáng sớm khi sạp vừa mở cửa (**"mở hàng"**), tiểu thương rất coi trọng vị khách đầu tiên mau mắn, vui vẻ; vì thế vào sáng sớm, bạn chỉ nên thương lượng thật sự khi có thiện chí mua hàng chứ không nên trả giá quá lâu rồi bỏ đi.

## Mẫu câu giao tiếp thực tế

• **Chị ơi, chiếc nón lá vẽ hoa sen này giá bao nhiêu tiền vậy chị?** — *Excuse me, how much is this hand-painted lotus conical hat?*
• **Quầy mình bán theo giá niêm yết hay mua hai món có được bớt thêm chút xíu không chị?** — *Does your stall sell at a fixed listed price, or can you offer a small discount if I buy two items?*
• **Nón vẽ tay đẹp quá, em mua luôn thêm gói cà phê rang xay này thì tổng cộng chị tính ưu đãi bao nhiêu ạ?** — *The hand-painted hat is lovely—if I also take this bag of roasted coffee, what bundle price could you give me?*
• **Dạ em đồng ý giá đó luôn, chị gói kỹ giúp em để mang lên máy bay nghen!** — *That price sounds great to me—please wrap them securely so I can carry them onto my flight!*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy thực hành ngay kỹ năng hỏi giá, khen sản phẩm, đề xuất ưu đãi lịch sự khi mua nhiều món và chốt giá vui vẻ trong kịch bản luyện nói AI **Trả giá quà lưu niệm tại Chợ Bến Thành** (trình độ A2).

---

*Ảnh: [Diego Delso](https://commons.wikimedia.org/wiki/File:Ben_Thanh,_Ciudad_Ho_Chi_Minh,_Vietnam,_2013-08-14,_DD_01.JPG) · [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).*',
    '## Nguồn gốc và bối cảnh văn hóa

Nằm ngay giao điểm trung tâm Quận 1 với hình ảnh tháp đồng hồ ba mặt nổi bật ở Cửa Nam, **chợ Bến Thành** là một trong những biểu tượng kiến trúc và đời sống thương mại lâu đời nhất của Thành phố Hồ Chí Minh. Tiền thân của chợ vốn là khu chợ nằm bên bờ sông Bến Nghé gần thành Gia Định xưa; đến năm 1912–1914, ngôi chợ mới được xây dựng khang trang tại vị trí hiện nay và hoạt động liên tục suốt hơn một thế kỷ.

Không chỉ là điểm tham quan du lịch nổi tiếng, chợ Bến Thành vẫn là không gian buôn bán thực tế với hơn một nghìn sạp hàng gia truyền nối tiếp từ đời mẹ sang đời con, phản ánh rõ nét phong cách giao thương nhanh nhẹn, xởi lởi của đô thị phương Nam.

## Đặc trưng văn hóa địa phương

Bên trong lòng chợ được bố trí theo bốn cửa chính (Đông, Tây, Nam, Bắc) gắn với từng nhóm mặt hàng quen thuộc: vải lụa và áo dài may đo nhanh; hàng thủ công mỹ nghệ như nón lá vẽ tay, đồ sơn mài, túi mây tre đan; đặc sản khô gồm hạt điều, cà phê rang xay, trà sen, mứt trái cây; và khu ẩm thực truyền thống rộn rã mùi bún mắm, bánh xèo, gỏi cuốn, chè Nam Bộ.

Khi mua sắm tại chợ Bến Thành hiện nay, người học cần hiểu rõ một thực tế quan trọng để giao tiếp đúng mực: **không phải mọi sạp hàng trong chợ đều nói thách hay phải mặc cả theo một tỷ lệ cố định**. Toàn bộ khu ẩm thực ăn uống, các quầy đặc sản đóng gói thương hiệu và nhiều sạp gắn biển **"Giá niêm yết / Fixed Price"** đều bán đúng giá công khai. Trong khi đó, tại một số sạp quà lưu niệm thủ công, quần áo hoặc khi khách mua số lượng nhiều món làm quà, việc hỏi giảm giá nhẹ nhàng, vui vẻ vẫn là nét giao tiếp bình thường, thân thiện giữa người mua và tiểu thương.

## Trải nghiệm thực tế tại Thành phố Hồ Chí Minh

Dạo bước qua các lối đi rực rỡ sắc màu trong chợ Bến Thành, du khách sẽ nghe các cô, các chị tiểu thương chào mời bằng nhiều thứ tiếng nhưng đặc biệt hào hứng và thiện cảm ngay khi thấy khách nước ngoài hỏi chuyện bằng tiếng Việt: *"Chị ơi, nón lá này nhiêu tiền vậy chị?"*.

Sau khi chọn được vài chiếc nón lá vẽ tay hoặc gói cà phê rang mộc thơm nồng, ghé qua khu ăn uống giữa chợ thưởng thức một ly chè đậu thập cẩm hay đĩa gỏi cuốn tôm thịt là trải nghiệm trọn vẹn chất Sài Gòn.

## Văn hóa giao tiếp và ứng xử

Nghệ thuật thương lượng tại chợ Việt Nam luôn đặt **nụ cười và sự tôn trọng** lên hàng đầu. Trước tiên, hãy khen điểm bạn thích ở món hàng, hỏi rõ giá và xem sạp có bảng giá cố định hay không; nếu sạp cho phép trả giá, bạn có thể đề xuất bớt nhẹ hoặc xin giá ưu đãi khi mua hai, ba món (*"Em mua hai cái làm quà, chị bớt cho em chút xíu lấy lộc nghen!"*).

Một lưu ý văn hóa nhỏ rất hữu ích: vào đầu giờ sáng sớm khi sạp vừa mở cửa (**"mở hàng"**), tiểu thương rất coi trọng vị khách đầu tiên mau mắn, vui vẻ; vì thế vào sáng sớm, bạn chỉ nên thương lượng thật sự khi có thiện chí mua hàng chứ không nên trả giá quá lâu rồi bỏ đi.

## Mẫu câu giao tiếp thực tế

• **Chị ơi, chiếc nón lá vẽ hoa sen này giá bao nhiêu tiền vậy chị?** — *Excuse me, how much is this hand-painted lotus conical hat?*
• **Quầy mình bán theo giá niêm yết hay mua hai món có được bớt thêm chút xíu không chị?** — *Does your stall sell at a fixed listed price, or can you offer a small discount if I buy two items?*
• **Nón vẽ tay đẹp quá, em mua luôn thêm gói cà phê rang xay này thì tổng cộng chị tính ưu đãi bao nhiêu ạ?** — *The hand-painted hat is lovely—if I also take this bag of roasted coffee, what bundle price could you give me?*
• **Dạ em đồng ý giá đó luôn, chị gói kỹ giúp em để mang lên máy bay nghen!** — *That price sounds great to me—please wrap them securely so I can carry them onto my flight!*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy thực hành ngay kỹ năng hỏi giá, khen sản phẩm, đề xuất ưu đãi lịch sự khi mua nhiều món và chốt giá vui vẻ trong kịch bản luyện nói AI **Trả giá quà lưu niệm tại Chợ Bến Thành** (trình độ A2).

---

*Ảnh: [Diego Delso](https://commons.wikimedia.org/wiki/File:Ben_Thanh,_Ciudad_Ho_Chi_Minh,_Vietnam,_2013-08-14,_DD_01.JPG) · [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).*',
    '## Cultural Origins and Context

Anchored in downtown District 1 beneath its unmistakable three-faced clock tower above the South Gate, **Ben Thanh Market** stands among Ho Chi Minh City''s most enduring architectural and commercial landmarks. Tracing its name back to an earlier riverside market near the old Gia Dinh Citadel along the Ben Nghe River, the current market hall was completed between 1912 and 1914 and has hummed continuously with trade for more than a century.

Far more than a postcard backdrop, Ben Thanh remains a working marketplace where over a thousand family-run stalls pass from one generation to the next, embodying Saigon''s brisk, sociable trading spirit.

## Distinct Local Characteristics

Inside the market hall, aisles radiate between four cardinal gates grouped by specialty: silk bolts and custom tailoring; Vietnamese handicrafts such as hand-painted conical hats (*non la*), lacquerware, and woven rattan bags; packaged delicacies including roasted coffee beans, cashews, lotus tea, and dried tropical fruits; and a lively central food court serving *goi cuon*, sizzling *banh xeo*, noodle soups, and sweet Southern *che*.

For visitors learning Vietnamese market etiquette today, one practical distinction matters greatly: **not every vendor quotes inflated prices, nor is there a universal markdown percentage to demand**. Stalls inside the food court, branded specialty counters, and booths displaying **"Gia niem yet / Fixed Price"** signs sell transparently at listed rates. Conversely, at many independent souvenir, craft, or apparel stalls—especially when buying two or three items as gifts—friendly, light-hearted price negotiation remains a natural part of conversation.

## Real-Life Experiences in Ho Chi Minh City

Strolling down colorful fabric- and lantern-lined corridors in Ben Thanh Market, visitors often hear multilingual greetings—yet stallholders noticeably light up with warmth the moment a foreign guest asks politely in Vietnamese: *"Chi oi, non la nay bao nhieu tien vay a?"*.

After picking up hand-painted conical hats or fragrant whole-bean coffee for friends, pulling up a stool in the food section for fresh spring rolls and iced sweet bean dessert completes a classic Saigon outing.

## Communication Etiquette and Addressing

Successful bargaining in Vietnam always rests on **good humor and mutual respect**. Start by complimenting the item you genuinely like, check whether a fixed-price tag is posted, and if negotiating, ask gently for a modest discount or a bundle deal when buying multiple pieces (*"Em mua hai mon lam qua, chi bot cho em chut xiu nghen!"*).

Keep one helpful local custom in mind: early in the morning when stalls first open (**"mo hang"** — the day''s first sale), vendors consider a smooth, cheerful first transaction auspicious for the entire day, so avoid lengthy haggling early in the morning unless you sincerely intend to buy if the price is fair.

## Practical Conversational Sentences

• **Chị ơi, chiếc nón lá vẽ hoa sen này giá bao nhiêu tiền vậy chị?** — *Excuse me, how much is this hand-painted lotus conical hat?*
• **Quầy mình bán theo giá niêm yết hay mua hai món có được bớt thêm chút xíu không chị?** — *Does your stall sell at a fixed listed price, or can you offer a small discount if I buy two items?*
• **Nón vẽ tay đẹp quá, em mua luôn thêm gói cà phê rang xay này thì tổng cộng chị tính ưu đãi bao nhiêu ạ?** — *The hand-painted hat is lovely—if I also take this bag of roasted coffee, what bundle price could you give me?*
• **Dạ em đồng ý giá đó luôn, chị gói kỹ giúp em để mang lên máy bay nghen!** — *That price sounds great to me—please wrap them securely so I can carry them onto my flight!*

## Practice with the AI Roleplay Scenario

Put polite market Vietnamese into action in the A2 AI roleplay scenario **Bargaining for Souvenirs at Ben Thanh Market**, where you will inquire about prices in Vietnamese, compliment handmade souvenirs, negotiate a friendly multi-item discount, and complete payment amicably.

---

*Image: [Diego Delso](https://commons.wikimedia.org/wiki/File:Ben_Thanh,_Ciudad_Ho_Chi_Minh,_Vietnam,_2013-08-14,_DD_01.JPG) · [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).*',
    'daily-life',
    'Đời sống thường nhật',
    'Miền Nam',
    'Thành phố Hồ Chí Minh',
    'hcmc',
    'Ban biên tập HolaVietnamese',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Culture & Language Editorial Team',
    '9 phút đọc',
    '9 phút đọc',
    '9 min read',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/f/f5/Ben_Thanh%2C_Ciudad_Ho_Chi_Minh%2C_Vietnam%2C_2013-08-14%2C_DD_01.JPG/1280px-Ben_Thanh%2C_Ciudad_Ho_Chi_Minh%2C_Vietnam%2C_2013-08-14%2C_DD_01.JPG',
    'A2',
    'shopping',
    'PUBLISHED',
    0,
    0,
    CURRENT_TIMESTAMP(6),
    '[{"word":"chợ Bến Thành","pronunciation":"","meaning":"Ben Thanh Market","context":"Ngôi chợ biểu tượng hơn 100 năm tuổi với tháp đồng hồ Cửa Nam tại trung tâm TP.HCM."},{"word":"quà lưu niệm","pronunciation":"","meaning":"souvenir / keepsake gift","context":"Các mặt hàng thủ công như nón lá, đồ sơn mài, túi mây tre mua tặng bạn bè."},{"word":"giá niêm yết","pronunciation":"","meaning":"posted / fixed listed price","context":"Mức giá công khai cố định tại khu ẩm thực và nhiều sạp chuẩn hóa trong chợ."},{"word":"trả giá / thương lượng","pronunciation":"","meaning":"to bargain / negotiate a price politely","context":"Cách trao đổi giá nhẹ nhàng, vui vẻ khi mua quà lưu niệm hoặc mua nhiều món."},{"word":"bớt chút xíu","pronunciation":"","meaning":"to give a small discount (friendly Southern phrasing)","context":"Cụm từ lịch sự, dễ thương dùng khi đề nghị người bán giảm nhẹ giá bán."},{"word":"mở hàng","pronunciation":"","meaning":"to make the first sale of the morning","context":"Giao dịch đầu ngày được tiểu thương coi trọng để lấy may mắn buôn bán."},{"word":"tiểu thương","pronunciation":"","meaning":"market stallholder / small merchant","context":"Những người kinh doanh các sạp hàng truyền thống bên trong chợ."},{"word":"nón lá vẽ tay","pronunciation":"","meaning":"hand-painted conical palm hat","context":"Món quà thủ công mang đậm hình ảnh Việt Nam rất được du khách yêu thích."},{"word":"cà phê rang xay","pronunciation":"","meaning":"roasted and ground coffee","context":"Đặc sản thơm nồng thường được đóng gói kín để du khách mua về làm quà."},{"word":"mua số lượng nhiều","pronunciation":"","meaning":"to buy multiple items / in quantity","context":"Lý do hợp lý và lịch sự nhất để hỏi xin mức giá ưu đãi tại chợ."}]',
    '["tet-truyen-thong-sai-gon"]'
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
-- Article : cho-noi-mientay (REUSED SEED ID - UPDATE)
-- Dest    : Cần Thơ [slug: can-tho, filter: mientay]
-- Words   : VI=960 words | EN=730 words | Phrases=10
-- Sources : https://vietnam.travel/place-to-go/mekong-delta/can-tho/ | https://dsvh.gov.vn/ | https://vi.wikipedia.org/wiki/Ch%E1%BB%A3_n%E1%BB%95i_C%C3%A1i_R%C4%83ng
-- Image   : File:Can Tho, Vietnam, Floating Market 2.jpg (CC BY 4.0, Author: Vyacheslav Argenberg)
--           File page: https://commons.wikimedia.org/wiki/File:Can_Tho,_Vietnam,_Floating_Market_2.jpg
--           Direct   : https://upload.wikimedia.org/wikipedia/commons/thumb/c/cb/Can_Tho%2C_Vietnam%2C_Floating_Market_2.jpg/1280px-Can_Tho%2C_Vietnam%2C_Floating_Market_2.jpg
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
    'cho-noi-mientay',
    'Chợ nổi Cái Răng và văn hóa thương hồ độc đáo trên sông Cần Thơ',
    'Chợ nổi Cái Răng và văn hóa thương hồ độc đáo trên sông Cần Thơ',
    'Cai Rang Floating Market and Riverine Merchant Culture in Can Tho',
    'Tín hiệu "cây bẹo" treo đầu ghe lúc bình minh và nhịp giao thương nông sản miền Tây trên sóng nước.',
    'Tín hiệu "cây bẹo" treo đầu ghe lúc bình minh và nhịp giao thương nông sản miền Tây trên sóng nước.',
    'Dawn boats, clever bamboo advertising poles (cay beo), and centuries-old river commerce in the Mekong Delta.',
    'Khám phá Văn hóa chợ nổi Cái Răng (Di sản văn hóa phi vật thể quốc gia tại Cần Thơ): lịch sử giao thương đường thủy miền Tây, quy ước quảng cáo thú vị của "cây bẹo" trên mũi ghe, hoạt động mua bán trái cây – điểm tâm trên sông buổi sớm và sự chuyển mình của chợ nổi trong đời sống hiện đại.',
    'Khám phá Văn hóa chợ nổi Cái Răng (Di sản văn hóa phi vật thể quốc gia tại Cần Thơ): lịch sử giao thương đường thủy miền Tây, quy ước quảng cáo thú vị của "cây bẹo" trên mũi ghe, hoạt động mua bán trái cây – điểm tâm trên sông buổi sớm và sự chuyển mình của chợ nổi trong đời sống hiện đại.',
    'Explore Can Tho’s Cai Rang Floating Market—inscribed as National Intangible Cultural Heritage—covering river-junction origins, the ingenious cay beo bamboo advertising pole and its folk exceptions, early-morning fruit trading, modern shifts, and safe boat etiquette.',
    '## Nguồn gốc và bối cảnh văn hóa

Hình thành từ đầu thế kỷ XX trên đoạn sông Cần Thơ rộng và êm nước gần cầu Cái Răng (cách bến Ninh Kiều khoảng 6 km), **chợ nổi Cái Răng** ra đời từ nhu cầu trao đổi nông sản tự nhiên của vùng đồng bằng sông Cửu Long thời kỳ mạng lưới kênh rạch chằng chịt giữ vai trò là "những con đường chính" của cư dân miền Tây. Năm 2016, Văn hóa chợ nổi Cái Răng đã được Bộ Văn hóa, Thể thao và Du lịch ghi danh vào Danh mục di sản văn hóa phi vật thể quốc gia.

Trong đời sống hiện đại ngày nay, khi đường bộ và cầu cống phát triển thuận tiện hơn, quy mô ghe thương lái sỉ tại chợ nổi tuy có thu gọn so với thập niên trước nhưng Cái Răng vẫn giữ vai trò đầu mối tiêu thụ trái cây, nông sản miệt vườn của thương hồ các tỉnh Cần Thơ, Vĩnh Long, Hậu Giang, Sóc Trăng, đồng thời là không gian văn hóa sông nước sống động bậc nhất miền Tây.

## Đặc trưng văn hóa địa phương

Chợ nổi Cái Răng nhộn nhịp nhất từ **5 giờ đến khoảng 7 giờ 30 sáng**. Giữa tiếng máy ghe rì rầm và sóng nước vỗ mạn thuyền, thương hồ không thể rao hàng bằng lời nói nên đã sáng tạo ra **"cây bẹo"** — một cây sào tre dài dựng thẳng trước mũi ghe: ghe bán dứa (khóm), bí đỏ, dưa hấu hay củ sắn sẽ treo chính trái đó lên ngọn sào để khách từ xa nhìn thấy mà cặp ghe vào mua.

Dân gian vùng sông nước đúc kết bốn quy ước hóm hỉnh về cây bẹo ở chợ nổi: *"Treo gì bán nấy"* (phổ biến nhất với nông sản); *"Treo mà không bán"* (quần áo sinh hoạt của gia đình thương hồ phơi trên sào ngang vì chiếc ghe cũng chính là ngôi nhà nổi của họ); *"Không treo mà bán"* (những chiếc xuồng nhỏ len lỏi bán bún riêu, hủ tiếu nóng, cà phê sữa đá, bánh mì phục vụ bữa sáng ngay trên sông); và *"Treo cái này bán cái kia"* (treo tấm lá dừa nước lợp mui ghe có nghĩa là chủ ghe đang muốn bán chính chiếc ghe đó).

## Trải nghiệm thực tế tại Cần Thơ

Xuất phát từ bến Ninh Kiều lúc tờ mờ sáng khi mặt sông còn ánh sương hồng bình minh, du khách ngồi thuyền nhỏ len giữa những chiếc ghe bầu chất đầy khóm Cầu Đúc vàng ươm, dưa hấu, xoài cát, chôm chôm. Trải nghiệm thú vị nhất là ghé sát một chiếc ghe ăn sáng để bưng tô hủ tiếu nóng hổi hoặc ly cà phê đá đung đưa nhẹ trên sóng nước, rồi ghé ghe trái cây mua vài trái khóm gọt sẵn ngọt lịm.

Thương hồ miền Tây nổi tiếng chân chất, hiếu khách; đôi khi chỉ cần khách hỏi chuyện thân tình bằng tiếng Việt là chủ ghe đã cắt mời thử một miếng trái cây tươi rói.

## Văn hóa giao tiếp và ứng xử

Khi tham quan chợ nổi bằng thuyền hoặc xuồng máy, an toàn sông nước và giữ gìn dòng sông là ưu tiên hàng đầu: luôn mặc áo phao đúng quy định, ngồi ổn định không đứng bật dậy ở mũi thuyền khi hai ghe đang cặp sát mạn nhau, và tuyệt đối không ném vỏ trái cây, ly nhựa xuống dòng sông Cần Thơ.

Khi hỏi mua lẻ vài ký trái cây trên ghe lớn (vốn nhiều ghe chuyên bán sỉ theo chục hoặc theo thiên), bạn hãy hỏi nhẹ nhàng xem ghe có bán lẻ không (*"Chú ơi, ghe mình có bán lẻ hai trái khóm ăn liền không chú?"*) và nhận hàng cẩn thận bằng hai tay khi thuyền chòng chành.

## Mẫu câu giao tiếp thực tế

• **Chú ơi, cây sào tre treo trái khóm với trái bí đỏ trước mũi ghe gọi là cây gì vậy chú?** — *Uncle, what do you call that bamboo pole hanging pineapples and pumpkins at the front of your boat?*
• **Ghe mình có bán lẻ hai trái khóm gọt sẵn với ba ký chôm chôm không chú?** — *Does your boat sell two peeled pineapples and three kilograms of rambutan retail, Uncle?*
• **Trái cây mới hái dưới vườn lên tươi và ngọt quá, tổng cộng của con bao nhiêu tiền vậy chú?** — *This freshly picked orchard fruit is so sweet—how much is my total, Uncle?*
• **Chú đưa túi trái cây qua từ từ giúp con nghen, cảm ơn chú nhiều lắm ạ!** — *Please pass the bag of fruit across slowly for me—thank you very much, Uncle!*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy luyện ngay cách hỏi ý nghĩa cây bẹo, chọn trái cây miệt vườn theo ký/trái và trò chuyện ấm áp với thương hồ miền Tây trong kịch bản luyện nói AI **Mua trái cây trên ghe tại chợ nổi Cái Răng** (trình độ A2).

---

*Ảnh: [Vyacheslav Argenberg](https://commons.wikimedia.org/wiki/File:Can_Tho,_Vietnam,_Floating_Market_2.jpg) · [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).*',
    '## Nguồn gốc và bối cảnh văn hóa

Hình thành từ đầu thế kỷ XX trên đoạn sông Cần Thơ rộng và êm nước gần cầu Cái Răng (cách bến Ninh Kiều khoảng 6 km), **chợ nổi Cái Răng** ra đời từ nhu cầu trao đổi nông sản tự nhiên của vùng đồng bằng sông Cửu Long thời kỳ mạng lưới kênh rạch chằng chịt giữ vai trò là "những con đường chính" của cư dân miền Tây. Năm 2016, Văn hóa chợ nổi Cái Răng đã được Bộ Văn hóa, Thể thao và Du lịch ghi danh vào Danh mục di sản văn hóa phi vật thể quốc gia.

Trong đời sống hiện đại ngày nay, khi đường bộ và cầu cống phát triển thuận tiện hơn, quy mô ghe thương lái sỉ tại chợ nổi tuy có thu gọn so với thập niên trước nhưng Cái Răng vẫn giữ vai trò đầu mối tiêu thụ trái cây, nông sản miệt vườn của thương hồ các tỉnh Cần Thơ, Vĩnh Long, Hậu Giang, Sóc Trăng, đồng thời là không gian văn hóa sông nước sống động bậc nhất miền Tây.

## Đặc trưng văn hóa địa phương

Chợ nổi Cái Răng nhộn nhịp nhất từ **5 giờ đến khoảng 7 giờ 30 sáng**. Giữa tiếng máy ghe rì rầm và sóng nước vỗ mạn thuyền, thương hồ không thể rao hàng bằng lời nói nên đã sáng tạo ra **"cây bẹo"** — một cây sào tre dài dựng thẳng trước mũi ghe: ghe bán dứa (khóm), bí đỏ, dưa hấu hay củ sắn sẽ treo chính trái đó lên ngọn sào để khách từ xa nhìn thấy mà cặp ghe vào mua.

Dân gian vùng sông nước đúc kết bốn quy ước hóm hỉnh về cây bẹo ở chợ nổi: *"Treo gì bán nấy"* (phổ biến nhất với nông sản); *"Treo mà không bán"* (quần áo sinh hoạt của gia đình thương hồ phơi trên sào ngang vì chiếc ghe cũng chính là ngôi nhà nổi của họ); *"Không treo mà bán"* (những chiếc xuồng nhỏ len lỏi bán bún riêu, hủ tiếu nóng, cà phê sữa đá, bánh mì phục vụ bữa sáng ngay trên sông); và *"Treo cái này bán cái kia"* (treo tấm lá dừa nước lợp mui ghe có nghĩa là chủ ghe đang muốn bán chính chiếc ghe đó).

## Trải nghiệm thực tế tại Cần Thơ

Xuất phát từ bến Ninh Kiều lúc tờ mờ sáng khi mặt sông còn ánh sương hồng bình minh, du khách ngồi thuyền nhỏ len giữa những chiếc ghe bầu chất đầy khóm Cầu Đúc vàng ươm, dưa hấu, xoài cát, chôm chôm. Trải nghiệm thú vị nhất là ghé sát một chiếc ghe ăn sáng để bưng tô hủ tiếu nóng hổi hoặc ly cà phê đá đung đưa nhẹ trên sóng nước, rồi ghé ghe trái cây mua vài trái khóm gọt sẵn ngọt lịm.

Thương hồ miền Tây nổi tiếng chân chất, hiếu khách; đôi khi chỉ cần khách hỏi chuyện thân tình bằng tiếng Việt là chủ ghe đã cắt mời thử một miếng trái cây tươi rói.

## Văn hóa giao tiếp và ứng xử

Khi tham quan chợ nổi bằng thuyền hoặc xuồng máy, an toàn sông nước và giữ gìn dòng sông là ưu tiên hàng đầu: luôn mặc áo phao đúng quy định, ngồi ổn định không đứng bật dậy ở mũi thuyền khi hai ghe đang cặp sát mạn nhau, và tuyệt đối không ném vỏ trái cây, ly nhựa xuống dòng sông Cần Thơ.

Khi hỏi mua lẻ vài ký trái cây trên ghe lớn (vốn nhiều ghe chuyên bán sỉ theo chục hoặc theo thiên), bạn hãy hỏi nhẹ nhàng xem ghe có bán lẻ không (*"Chú ơi, ghe mình có bán lẻ hai trái khóm ăn liền không chú?"*) và nhận hàng cẩn thận bằng hai tay khi thuyền chòng chành.

## Mẫu câu giao tiếp thực tế

• **Chú ơi, cây sào tre treo trái khóm với trái bí đỏ trước mũi ghe gọi là cây gì vậy chú?** — *Uncle, what do you call that bamboo pole hanging pineapples and pumpkins at the front of your boat?*
• **Ghe mình có bán lẻ hai trái khóm gọt sẵn với ba ký chôm chôm không chú?** — *Does your boat sell two peeled pineapples and three kilograms of rambutan retail, Uncle?*
• **Trái cây mới hái dưới vườn lên tươi và ngọt quá, tổng cộng của con bao nhiêu tiền vậy chú?** — *This freshly picked orchard fruit is so sweet—how much is my total, Uncle?*
• **Chú đưa túi trái cây qua từ từ giúp con nghen, cảm ơn chú nhiều lắm ạ!** — *Please pass the bag of fruit across slowly for me—thank you very much, Uncle!*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy luyện ngay cách hỏi ý nghĩa cây bẹo, chọn trái cây miệt vườn theo ký/trái và trò chuyện ấm áp với thương hồ miền Tây trong kịch bản luyện nói AI **Mua trái cây trên ghe tại chợ nổi Cái Răng** (trình độ A2).

---

*Ảnh: [Vyacheslav Argenberg](https://commons.wikimedia.org/wiki/File:Can_Tho,_Vietnam,_Floating_Market_2.jpg) · [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).*',
    '## Cultural Origins and Context

Established in the early twentieth century along a wide, sheltered stretch of the Can Tho River about six kilometers from Ninh Kieu Wharf, **Cai Rang Floating Market** emerged naturally in an era when the Mekong Delta''s interlacing rivers and canals functioned as its primary highways. In 2016, the cultural life of Cai Rang Floating Market was inscribed on Vietnam''s National List of Intangible Cultural Heritage.

Although modern highways and bridges have shifted part of wholesale farm distribution onto land compared with earlier decades, Cai Rang continues to operate every morning as an active riverine trading hub for orchard boats from Can Tho, Vinh Long, Hau Giang, and Soc Trang alongside vibrant cultural tourism.

## Distinct Local Characteristics

Cai Rang reaches peak activity early, between **5:00 and 7:30 a.m.** Because boat engines and open water drown out human voices, river merchants invented the **"cay beo"**—a tall bamboo pole raised high at the bow displaying samples of whatever cargo fills the hull, whether pineapples (*khom*), pumpkins, watermelons, or jicama.

Mekong river folklore delights in four witty rules explaining the *cay beo*: *"Hang what you sell"* (standard farm produce); *"Hung up, yet not for sale"* (family laundry drying on side lines, reminding visitors that wooden cargo boats double as floating family homes); *"Nothing hung up, yet very much for sale"* (nimble small sampans weaving boat-to-boat serving steaming *hu tieu* noodle soup, *bun rieu*, and iced milk coffee right on the water); and *"Hang one thing to sell another"* (tying a bundle of nipa-palm thatch leaves atop the pole signals that the owner wishes to sell the boat itself).

## Real-Life Experiences in Can Tho

Setting out from Ninh Kieu Wharf at daybreak, travelers glide past heavy wooden *ghe bau* cargo boats stacked high with golden pineapples, mangoes, and rambutans. Few breakfast settings rival pulling alongside a floating noodle skiff to balance a piping-hot bowl of *hu tieu* and an iced coffee while gentle river swells rock the hull, followed by freshly peeled pineapple bought straight over the gunwale.

Mekong river merchants (*thuong ho*) are renowned for warm, straightforward friendliness, often offering a sweet fruit wedge to taste when visitors strike up a polite Vietnamese chat.

## Communication Etiquette and Addressing

Water safety and river cleanliness come first aboard floating-market boats: wear your life jacket properly, stay seated calmly while vessels pull alongside one another, and never toss fruit peels, skewers, or plastic cups into the Can Tho River.

Because several large cargo boats specialize in wholesale bundles (sold by the dozen, *chuc*), ask cheerfully first whether the owner sells small retail quantities (*"Chu oi, ghe minh co ban le vai ky chom chom khong a?"*) and pass items carefully hand-to-hand across gunwales.

## Practical Conversational Sentences

• **Chú ơi, cây sào tre treo trái khóm với trái bí đỏ trước mũi ghe gọi là cây gì vậy chú?** — *Uncle, what do you call that bamboo pole hanging pineapples and pumpkins at the front of your boat?*
• **Ghe mình có bán lẻ hai trái khóm gọt sẵn với ba ký chôm chôm không chú?** — *Does your boat sell two peeled pineapples and three kilograms of rambutan retail, Uncle?*
• **Trái cây mới hái dưới vườn lên tươi và ngọt quá, tổng cộng của con bao nhiêu tiền vậy chú?** — *This freshly picked orchard fruit is so sweet—how much is my total, Uncle?*
• **Chú đưa túi trái cây qua từ từ giúp con nghen, cảm ơn chú nhiều lắm ạ!** — *Please pass the bag of fruit across slowly for me—thank you very much, Uncle!*

## Practice with the AI Roleplay Scenario

Practice river-market Vietnamese in the A2 AI roleplay scenario **Buying Fruit Aboard a Boat at Cai Rang Floating Market**, where you will ask about the bamboo *cay beo* sign, inquire whether a boat sells retail fruit, check prices per kilogram, and chat warmly with a Mekong boat vendor.

---

*Image: [Vyacheslav Argenberg](https://commons.wikimedia.org/wiki/File:Can_Tho,_Vietnam,_Floating_Market_2.jpg) · [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).*',
    'daily-life',
    'Đời sống thường nhật',
    'Miền Tây',
    'Cần Thơ',
    'mientay',
    'Ban biên tập HolaVietnamese',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Culture & Language Editorial Team',
    '9 phút đọc',
    '9 phút đọc',
    '9 min read',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/c/cb/Can_Tho%2C_Vietnam%2C_Floating_Market_2.jpg/1280px-Can_Tho%2C_Vietnam%2C_Floating_Market_2.jpg',
    'A2',
    'community',
    'PUBLISHED',
    1,
    0,
    CURRENT_TIMESTAMP(6),
    '[{"word":"chợ nổi Cái Răng","pronunciation":"","meaning":"Cai Rang Floating Market","context":"Chợ giao thương nông sản trên sông nổi tiếng nhất miền Tây tại thành phố Cần Thơ."},{"word":"cây bẹo","pronunciation":"","meaning":"bamboo sample-advertising pole at a boat’s bow","context":"Cây tre treo nông sản mẫu giúp người mua nhận biết mặt hàng từ xa trên sông."},{"word":"thương hồ","pronunciation":"","meaning":"riverine boat merchants","context":"Những gia đình gắn bó nghề buôn bán nông sản đường thủy trên khắp kênh rạch miền Tây."},{"word":"ghe bầu / xuồng ba lá","pronunciation":"","meaning":"wooden cargo boat / small three-plank sampan","context":"Hai phương tiện thủy tiêu biểu: ghe lớn chở nông sản sỉ và xuồng nhỏ bán đồ ăn, đi rạch."},{"word":"trái khóm (trái dứa)","pronunciation":"","meaning":"pineapple (Southern Mekong term)","context":"Người miền Tây thường gọi quả dứa là \\"trái khóm\\", rất phổ biến trên ghe chợ nổi."},{"word":"bán sỉ / bán lẻ","pronunciation":"","meaning":"wholesale / retail sale","context":"Cần hỏi lịch sự vì nhiều ghe lớn chuyên bỏ sỉ trái cây cho thương lái."},{"word":"cặp mạn ghe","pronunciation":"","meaning":"to pull one boat alongside another","context":"Thao tác ghé sát hai thuyền để trao đổi hàng hóa hoặc bưng tô điểm tâm trên sông."},{"word":"hủ tiếu ghe","pronunciation":"","meaning":"noodle soup served from a floating boat","context":"Bữa sáng đặc trưng đậm chất sông nước ngay giữa lòng chợ nổi Cái Răng."},{"word":"mặc áo phao","pronunciation":"","meaning":"to wear a life jacket","context":"Quy định an toàn bắt buộc khi di chuyển bằng tàu thuyền trên sông."},{"word":"bến Ninh Kiều","pronunciation":"","meaning":"Ninh Kieu Wharf","context":"Bến thuyền trung tâm Cần Thơ nơi xuất phát các chuyến tham quan chợ nổi buổi sớm."}]',
    '["van-hoa-miet-vuon-can-tho"]'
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
-- Article : van-hoa-miet-vuon-can-tho (NEW)
-- Dest    : Cần Thơ [slug: can-tho, filter: mientay]
-- Words   : VI=900 words | EN=654 words | Phrases=10
-- Sources : https://vietnam.travel/place-to-go/mekong-delta/can-tho/ | https://vietnamtourism.gov.vn/ | https://vi.wikipedia.org/wiki/Phong_%C4%90i%E1%BB%81n,_C%E1%BA%A7n_Th%C6%A1
-- Image   : File:Miệt vườn Phong Điền Cần Thơ - panoramio.jpg (CC BY 3.0, Author: Tuderna)
--           File page: https://commons.wikimedia.org/wiki/File:Mi%E1%BB%87t_v%C6%B0%E1%BB%9Dn_Phong_%C4%90i%E1%BB%81n_C%E1%BA%A7n_Th%C6%A1_-_panoramio.jpg
--           Direct   : https://upload.wikimedia.org/wikipedia/commons/thumb/e/eb/Mi%E1%BB%87t_v%C6%B0%E1%BB%9Dn_Phong_%C4%90i%E1%BB%81n_C%E1%BA%A7n_Th%C6%A1_-_panoramio.jpg/1280px-Mi%E1%BB%87t_v%C6%B0%E1%BB%9Dn_Phong_%C4%90i%E1%BB%81n_C%E1%BA%A7n_Th%C6%A1_-_panoramio.jpg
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
    'van-hoa-miet-vuon-can-tho',
    'Văn hóa miệt vườn Cần Thơ và tấm lòng hiếu khách của người miền Tây',
    'Văn hóa miệt vườn Cần Thơ và tấm lòng hiếu khách của người miền Tây',
    'Orchard Culture (Miet Vuon) in Can Tho and Everyday Mekong Delta Hospitality',
    'Những liếp vườn dâu Hạ Châu, chôm chôm soi bóng mương nước Phong Điền – Cồn Sơn và nếp đãi khách chân tình.',
    'Những liếp vườn dâu Hạ Châu, chôm chôm soi bóng mương nước Phong Điền – Cồn Sơn và nếp đãi khách chân tình.',
    'Canal-fed fruit ridges across Phong Dien and Con Son Islet, where lush orchards shape Southern rural speech and generosity.',
    'Tìm hiểu văn minh miệt vườn sông Hậu tại Phong Điền và Cồn Sơn (Cần Thơ): kỹ thuật xẻ mương lên liếp bồi đắp phù sa, mùa trái cây nhiệt đới quanh năm, nếp tiếp khách mộc mạc trên hiên nhà vườn và các từ ngữ Nam Bộ giàu sức biểu cảm trong giao tiếp.',
    'Tìm hiểu văn minh miệt vườn sông Hậu tại Phong Điền và Cồn Sơn (Cần Thơ): kỹ thuật xẻ mương lên liếp bồi đắp phù sa, mùa trái cây nhiệt đới quanh năm, nếp tiếp khách mộc mạc trên hiên nhà vườn và các từ ngữ Nam Bộ giàu sức biểu cảm trong giao tiếp.',
    'Discover the alluvial orchard culture (van minh miet vuon) of Phong Dien and Con Son in Can Tho—covering canal-and-ridge gardening, seasonal tropical fruits, openhearted porch hospitality, and expressive Southern Vietnamese vocabulary.',
    '## Nguồn gốc và bối cảnh văn hóa

Nhờ lượng phù sa màu mỡ cùng nguồn nước ngọt quanh năm của dòng sông Hậu bồi đắp, vùng đất Cần Thơ — đặc biệt là huyện **Phong Điền** và các cù lao xanh giữa sông như **Cồn Sơn** — từ hàng trăm năm qua đã hình thành không gian văn hóa được các nhà nghiên cứu gọi là **"văn minh miệt vườn"** Nam Bộ. Từ buổi khai hoang lập ấp, cư dân miền Tây đã sáng tạo kỹ thuật **đào mương lên liếp**: xẻ các con mương dẫn nước thủy triều từ rạch nhỏ vào tận gốc cây, lấy đất bùn đắp thành luống cao trồng cây ăn trái và thả cá tôm tự nhiên ngay dưới mương vườn.

Nhờ mô hình canh tác thuận theo con nước ấy, khu vườn không chỉ là nguồn thu nhập kinh tế mà còn là không gian sống mát lành bao bọc quanh ngôi nhà ba gian thoáng đãng trước sân.

## Đặc trưng văn hóa địa phương

Miệt vườn Cần Thơ hầu như mùa nào cũng có trái chín thơm lừng nối tiếp nhau: mùa hè rộ sắc đỏ của **chôm chôm**, tím thẫm của **măng cụt**, hương thơm nồng của **sầu riêng** và đặc biệt là **dâu Hạ Châu** — giống dâu da trái chùm màu vàng nhạt chua ngọt thanh mát nổi tiếng riêng của vùng Phong Điền từ giữa mùa mưa đến cuối thu; sang những tháng cuối năm lại có vú sữa căng bóng, cam xoàn, bưởi năm roi.

Nét đẹp đọng lại sâu đậm nhất trong văn hóa miệt vườn chính là **tính cách trọng tình và hiếu khách** của người dân miền Tây. Khi có khách ghé thăm nhà vườn, gia chủ thường mời ngồi dưới hiên mát gió, pha bình trà nóng và bưng ngay rổ trái cây vừa hái ngoài cây ra đãi khách thưởng thức tại chỗ, trò chuyện rôm rả bằng giọng Nam Bộ mộc mạc với những từ thân thương như *"trái cây"*, *"ngọt ngay"*, *"mát rượi"*, *"dạ thưa"*.

## Trải nghiệm thực tế tại Cần Thơ

Đến thăm các nhà vườn sinh thái cộng đồng ở Phong Điền hoặc đi đò ngang sang Cồn Sơn, người học tiếng Việt được đi bộ dưới vòm lá cây trĩu quả qua những chiếc cầu ván nhỏ bắc ngang mương nước, nghe chủ vườn chia sẻ cách bồi bùn phù sa mùa nước nổi, tự tay hái trái chín theo hướng dẫn và thử làm bánh dân gian Nam Bộ như bánh lá mít, bánh kẹp cuốn.

Không gian yên ả chỉ có tiếng chim hót và gió sông Hậu giúp các cuộc trò chuyện tiếng Việt ở trình độ B1 diễn ra chậm rãi, sâu sắc và hết sức tự nhiên.

## Văn hóa giao tiếp và ứng xử

Khi tham quan vườn cây ăn trái của người dân, nguyên tắc quan trọng nhất là **chỉ hái những trái chín đúng khu vực chủ vườn hướng dẫn**, dùng kéo hoặc xoay nhẹ cuống thay vì bẻ gãy nhánh non làm ảnh hưởng mùa hoa năm sau, và không hái quá nhiều gây lãng phí.

Khi chủ vườn gọt trái cây mời dùng thử bên bàn trà, bạn hãy vui vẻ nhận bằng hai tay, thưởng thức và chia sẻ cảm nhận thật lòng về hương vị tươi ngọt của trái cây vừa hái tại vườn.

## Mẫu câu giao tiếp thực tế

• **Chú ơi, vườn nhà mình đào mương nước xen giữa các liếp cây như vầy có tác dụng gì vậy chú?** — *Uncle, how does digging water ditches between the raised tree beds help your orchard?*
• **Vào tháng này thì vườn mình đang có những loại trái cây nào chín rộ để hái tại vườn ạ?** — *Which kinds of fruit are ripe for picking in your orchard this month?*
• **Dạ con cảm ơn chú mời, chôm chôm vừa hái trên cây xuống tróc vỏ và ngọt ngay chú ơi!** — *Thank you for treating us, Uncle—these rambutans picked right off the tree peel so cleanly and taste delightfully sweet!*
• **Khi tự tay hái trái chín trên cành, con cần xoay cuống thế nào để không làm gãy nhánh non ạ?** — *When picking ripe fruit from the branch myself, how should I twist the stem so I do not snap young twigs?*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy rèn luyện kỹ năng trò chuyện mở ở trình độ B1 trong kịch bản luyện nói AI **Thăm vườn trái cây và trò chuyện cùng chủ vườn Cần Thơ**, cùng tìm hiểu cách đào mương lên liếp, mùa dâu Hạ Châu – chôm chôm, nếp đãi khách miền Tây và quy tắc hái trái giữ cây.

---

*Ảnh: [Tuderna](https://commons.wikimedia.org/wiki/File:Mi%E1%BB%87t_v%C6%B0%E1%BB%9Dn_Phong_%C4%90i%E1%BB%81n_C%E1%BA%A7n_Th%C6%A1_-_panoramio.jpg) · [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/).*',
    '## Nguồn gốc và bối cảnh văn hóa

Nhờ lượng phù sa màu mỡ cùng nguồn nước ngọt quanh năm của dòng sông Hậu bồi đắp, vùng đất Cần Thơ — đặc biệt là huyện **Phong Điền** và các cù lao xanh giữa sông như **Cồn Sơn** — từ hàng trăm năm qua đã hình thành không gian văn hóa được các nhà nghiên cứu gọi là **"văn minh miệt vườn"** Nam Bộ. Từ buổi khai hoang lập ấp, cư dân miền Tây đã sáng tạo kỹ thuật **đào mương lên liếp**: xẻ các con mương dẫn nước thủy triều từ rạch nhỏ vào tận gốc cây, lấy đất bùn đắp thành luống cao trồng cây ăn trái và thả cá tôm tự nhiên ngay dưới mương vườn.

Nhờ mô hình canh tác thuận theo con nước ấy, khu vườn không chỉ là nguồn thu nhập kinh tế mà còn là không gian sống mát lành bao bọc quanh ngôi nhà ba gian thoáng đãng trước sân.

## Đặc trưng văn hóa địa phương

Miệt vườn Cần Thơ hầu như mùa nào cũng có trái chín thơm lừng nối tiếp nhau: mùa hè rộ sắc đỏ của **chôm chôm**, tím thẫm của **măng cụt**, hương thơm nồng của **sầu riêng** và đặc biệt là **dâu Hạ Châu** — giống dâu da trái chùm màu vàng nhạt chua ngọt thanh mát nổi tiếng riêng của vùng Phong Điền từ giữa mùa mưa đến cuối thu; sang những tháng cuối năm lại có vú sữa căng bóng, cam xoàn, bưởi năm roi.

Nét đẹp đọng lại sâu đậm nhất trong văn hóa miệt vườn chính là **tính cách trọng tình và hiếu khách** của người dân miền Tây. Khi có khách ghé thăm nhà vườn, gia chủ thường mời ngồi dưới hiên mát gió, pha bình trà nóng và bưng ngay rổ trái cây vừa hái ngoài cây ra đãi khách thưởng thức tại chỗ, trò chuyện rôm rả bằng giọng Nam Bộ mộc mạc với những từ thân thương như *"trái cây"*, *"ngọt ngay"*, *"mát rượi"*, *"dạ thưa"*.

## Trải nghiệm thực tế tại Cần Thơ

Đến thăm các nhà vườn sinh thái cộng đồng ở Phong Điền hoặc đi đò ngang sang Cồn Sơn, người học tiếng Việt được đi bộ dưới vòm lá cây trĩu quả qua những chiếc cầu ván nhỏ bắc ngang mương nước, nghe chủ vườn chia sẻ cách bồi bùn phù sa mùa nước nổi, tự tay hái trái chín theo hướng dẫn và thử làm bánh dân gian Nam Bộ như bánh lá mít, bánh kẹp cuốn.

Không gian yên ả chỉ có tiếng chim hót và gió sông Hậu giúp các cuộc trò chuyện tiếng Việt ở trình độ B1 diễn ra chậm rãi, sâu sắc và hết sức tự nhiên.

## Văn hóa giao tiếp và ứng xử

Khi tham quan vườn cây ăn trái của người dân, nguyên tắc quan trọng nhất là **chỉ hái những trái chín đúng khu vực chủ vườn hướng dẫn**, dùng kéo hoặc xoay nhẹ cuống thay vì bẻ gãy nhánh non làm ảnh hưởng mùa hoa năm sau, và không hái quá nhiều gây lãng phí.

Khi chủ vườn gọt trái cây mời dùng thử bên bàn trà, bạn hãy vui vẻ nhận bằng hai tay, thưởng thức và chia sẻ cảm nhận thật lòng về hương vị tươi ngọt của trái cây vừa hái tại vườn.

## Mẫu câu giao tiếp thực tế

• **Chú ơi, vườn nhà mình đào mương nước xen giữa các liếp cây như vầy có tác dụng gì vậy chú?** — *Uncle, how does digging water ditches between the raised tree beds help your orchard?*
• **Vào tháng này thì vườn mình đang có những loại trái cây nào chín rộ để hái tại vườn ạ?** — *Which kinds of fruit are ripe for picking in your orchard this month?*
• **Dạ con cảm ơn chú mời, chôm chôm vừa hái trên cây xuống tróc vỏ và ngọt ngay chú ơi!** — *Thank you for treating us, Uncle—these rambutans picked right off the tree peel so cleanly and taste delightfully sweet!*
• **Khi tự tay hái trái chín trên cành, con cần xoay cuống thế nào để không làm gãy nhánh non ạ?** — *When picking ripe fruit from the branch myself, how should I twist the stem so I do not snap young twigs?*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy rèn luyện kỹ năng trò chuyện mở ở trình độ B1 trong kịch bản luyện nói AI **Thăm vườn trái cây và trò chuyện cùng chủ vườn Cần Thơ**, cùng tìm hiểu cách đào mương lên liếp, mùa dâu Hạ Châu – chôm chôm, nếp đãi khách miền Tây và quy tắc hái trái giữ cây.

---

*Ảnh: [Tuderna](https://commons.wikimedia.org/wiki/File:Mi%E1%BB%87t_v%C6%B0%E1%BB%9Dn_Phong_%C4%90i%E1%BB%81n_C%E1%BA%A7n_Th%C6%A1_-_panoramio.jpg) · [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/).*',
    '## Cultural Origins and Context

Nourished year-round by freshwater tides and mineral-rich alluvial silt (*phu sa*) carried down the Hau River, rural districts of Can Tho—most notably **Phong Dien** and mid-river islets such as **Con Son**—gave rise over centuries to what Vietnamese scholars call Southern **"orchard civilization" (van minh miet vuon)**. Early Mekong settlers engineered a clever **ditch-and-ridge system (dao muong len liep)**: digging parallel irrigation trenches connected to tidal creeks while mounding fertile river mud into raised beds for fruit trees, with freshwater fish thriving right inside the shaded orchard ditches.

Because of this water-harmonious design, a Mekong orchard serves simultaneously as family livelihood, natural air-conditioning canopy, and welcoming courtyard around open-veranda country homes.

## Distinct Local Characteristics

Can Tho''s orchards yield an almost continuous calendar of tropical harvests: summer brings crimson clusters of **rambutan (chom chom)**, purple **mangosteen (mang cut)**, creamy **durian (sau rieng)**, and Phong Dien''s prized local specialty **Ha Chau Burmese grape (dau Ha Chau)**—pale golden berry clusters bursting with sweet-tart juice from mid-rainy season into autumn—followed later in the year by star apples (*vu sua*), sweet oranges, and pomelos.

Equally memorable is the **warm, unpretentious hospitality** of Mekong orchard families. Guests arriving at a garden house are invited straight onto a breezy veranda, poured hot tea, and offered a basket of fruit picked minutes earlier from surrounding trees, accompanied by expressive Southern phrases like *"trai cay"* (fruit), *"ngot ngay"* (delightfully sweet), and *"mat ruoi"* (wonderfully cool).

## Real-Life Experiences in Can Tho

Crossing by ferry to Con Son Islet or visiting family orchards in Phong Dien, Vietnamese learners stroll beneath shaded fruit canopies across wooden footbridges spanning garden ditches, hear growers explain seasonal silt renewal, pick ripe fruit under the host''s guidance, and sample handmade Southern rice-flour cakes.

The unhurried riverside pace makes B1-level conversations with orchard hosts relaxed, personal, and memorable.

## Communication Etiquette and Addressing

Inside a working family orchard, **only pick ripe fruit in the specific rows indicated by your host**, twisting stems gently or using clippers rather than snapping fruiting twigs needed for next season''s blossoms, and pick only what you plan to eat or purchase.

When your host peels fresh fruit beside the tea table, accept with both hands, taste gladly, and offer a warm compliment on the garden-fresh flavor.

## Practical Conversational Sentences

• **Chú ơi, vườn nhà mình đào mương nước xen giữa các liếp cây như vầy có tác dụng gì vậy chú?** — *Uncle, how does digging water ditches between the raised tree beds help your orchard?*
• **Vào tháng này thì vườn mình đang có những loại trái cây nào chín rộ để hái tại vườn ạ?** — *Which kinds of fruit are ripe for picking in your orchard this month?*
• **Dạ con cảm ơn chú mời, chôm chôm vừa hái trên cây xuống tróc vỏ và ngọt ngay chú ơi!** — *Thank you for treating us, Uncle—these rambutans picked right off the tree peel so cleanly and taste delightfully sweet!*
• **Khi tự tay hái trái chín trên cành, con cần xoay cuống thế nào để không làm gãy nhánh non ạ?** — *When picking ripe fruit from the branch myself, how should I twist the stem so I do not snap young twigs?*

## Practice with the AI Roleplay Scenario

Practice natural B1 storytelling and cultural inquiry in the AI roleplay scenario **Visiting a Mekong Fruit Orchard and Chatting with a Can Tho Host**, exploring canal-and-ridge farming, seasonal fruits, Southern hospitality, and responsible fruit-picking etiquette.

---

*Image: [Tuderna](https://commons.wikimedia.org/wiki/File:Mi%E1%BB%87t_v%C6%B0%E1%BB%9Dn_Phong_%C4%90i%E1%BB%81n_C%E1%BA%A7n_Th%C6%A1_-_panoramio.jpg) · [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/).*',
    'daily-life',
    'Đời sống thường nhật',
    'Miền Tây',
    'Cần Thơ',
    'mientay',
    'Ban biên tập HolaVietnamese',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Culture & Language Editorial Team',
    '9 phút đọc',
    '9 phút đọc',
    '9 min read',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/e/eb/Mi%E1%BB%87t_v%C6%B0%E1%BB%9Dn_Phong_%C4%90i%E1%BB%81n_C%E1%BA%A7n_Th%C6%A1_-_panoramio.jpg/1280px-Mi%E1%BB%87t_v%C6%B0%E1%BB%9Dn_Phong_%C4%90i%E1%BB%81n_C%E1%BA%A7n_Th%C6%A1_-_panoramio.jpg',
    'B1',
    'community',
    'PUBLISHED',
    0,
    0,
    CURRENT_TIMESTAMP(6),
    '[{"word":"văn hóa miệt vườn","pronunciation":"","meaning":"Mekong Delta riverine orchard culture","context":"Nếp sống, canh tác và giao tiếp gắn liền với vườn cây ăn trái ven kênh rạch Nam Bộ."},{"word":"phù sa sông Hậu","pronunciation":"","meaning":"fertile alluvial silt of the Hau River","context":"Nguồn bùn dinh dưỡng tự nhiên bồi đắp cho đất vườn Cần Thơ tươi tốt quanh năm."},{"word":"đào mương lên liếp","pronunciation":"","meaning":"ditch-and-raised-bed orchard engineering","context":"Kỹ thuật xẻ rãnh dẫn nước ngọt và đắp luống đất cao trồng cây ăn trái miền Tây."},{"word":"dâu Hạ Châu","pronunciation":"","meaning":"Ha Chau sweet-tart golden berry (Phong Dien specialty)","context":"Giống cây ăn trái chùm đặc sản nổi tiếng của vùng Phong Điền, Cần Thơ."},{"word":"chôm chôm / măng cụt","pronunciation":"","meaning":"rambutan / mangosteen","context":"Hai loại trái cây nhiệt đới tiêu biểu chín rộ vào mùa hè tại miệt vườn Nam Bộ."},{"word":"trái cây chín cây","pronunciation":"","meaning":"tree-ripened fruit","context":"Trái chín tự nhiên ngay trên cành có vị thơm ngọt đậm đà hơn hái non."},{"word":"cầu ván / mương vườn","pronunciation":"","meaning":"wooden plank footbridge / orchard irrigation ditch","context":"Khung cảnh quen thuộc nối các liếp cây xanh mát trong nhà vườn miền Tây."},{"word":"ngọt ngay / mát rượi","pronunciation":"","meaning":"delightfully sweet / refreshingly cool (Southern expressions)","context":"Tính từ giàu sức gợi cảm rất hay dùng trong lời khen của người Nam Bộ."},{"word":"hiếu khách","pronunciation":"","meaning":"hospitable / welcoming to guests","context":"Nét đẹp ứng xử niềm nở mời trà và trái cây của cư dân miền sông nước."},{"word":"du lịch sinh thái nhà vườn","pronunciation":"","meaning":"orchard agro-ecotourism","context":"Mô hình mở cửa vườn cây kết hợp trải nghiệm ẩm thực dân gian tại Phong Điền, Cồn Sơn."}]',
    '["cho-noi-mientay"]'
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
-- Article : nghe-nuoc-mam-truyen-thong-phu-quoc (NEW)
-- Dest    : Phú Quốc [slug: phu-quoc, filter: phu-quoc]
-- Words   : VI=1052 words | EN=766 words | Phrases=10
-- Sources : https://vietnam.travel/place-to-go/mekong-delta/phu-quoc/ | https://dsvh.gov.vn/ | https://vi.wikipedia.org/wiki/N%C6%B0%E1%BB%9Bc_m%E1%BA%AFm_Ph%C3%BA_Qu%E1%BB%91c
-- Image   : File:Vats at a Fish Sauce Factory on Phu Quoc Island in Vietnam 01.jpg (CC BY-SA 4.0, Author: Frank Fox)
--           File page: https://commons.wikimedia.org/wiki/File:Vats_at_a_Fish_Sauce_Factory_on_Phu_Quoc_Island_in_Vietnam_01.jpg
--           Direct   : https://upload.wikimedia.org/wikipedia/commons/thumb/5/5d/Vats_at_a_Fish_Sauce_Factory_on_Phu_Quoc_Island_in_Vietnam_01.jpg/1280px-Vats_at_a_Fish_Sauce_Factory_on_Phu_Quoc_Island_in_Vietnam_01.jpg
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
    'nghe-nuoc-mam-truyen-thong-phu-quoc',
    'Nghề làm nước mắm truyền thống Phú Quốc: Tinh hoa ủ chượp trong nhà thùng gỗ',
    'Nghề làm nước mắm truyền thống Phú Quốc: Tinh hoa ủ chượp trong nhà thùng gỗ',
    'Phu Quoc Traditional Fish Sauce Craft: Twelve Months of Wooden-Vat Fermentation',
    'Từ mẻ cá cơm than ướp muối ngay trên tàu đến giọt nước mắm nhỉ màu cánh gián mang chỉ dẫn địa lý quốc tế.',
    'Từ mẻ cá cơm than ướp muối ngay trên tàu đến giọt nước mắm nhỉ màu cánh gián mang chỉ dẫn địa lý quốc tế.',
    'From black anchovies salted fresh at sea to amber first-draw fish sauce protected by European Geographical Indication.',
    'Tìm hiểu nghề làm nước mắm truyền thống hơn hai trăm năm tại đảo Phú Quốc — sản phẩm đầu tiên của Việt Nam được Liên minh châu Âu bảo hộ Chỉ dẫn địa lý và là Di sản văn hóa phi vật thể quốc gia: bí quyết cá cơm than, thùng gỗ bời lời niềng mây, cách đọc độ đạm tự nhiên và lưu ý gửi hàng khi đi máy bay.',
    'Tìm hiểu nghề làm nước mắm truyền thống hơn hai trăm năm tại đảo Phú Quốc — sản phẩm đầu tiên của Việt Nam được Liên minh châu Âu bảo hộ Chỉ dẫn địa lý và là Di sản văn hóa phi vật thể quốc gia: bí quyết cá cơm than, thùng gỗ bời lời niềng mây, cách đọc độ đạm tự nhiên và lưu ý gửi hàng khi đi máy bay.',
    'Explore Phu Quoc’s two-century-old traditional fish sauce craft—Vietnam’s first EU-protected PDO product and a National Intangible Cultural Heritage—covering anchovy-and-salt fermentation in giant wooden vats, natural protein degrees, and airline shipping rules.',
    '## Nguồn gốc và bối cảnh văn hóa

Với ngư trường vịnh Thái Lan ấm áp giàu tảo biển bao quanh đảo, **nghề làm nước mắm truyền thống Phú Quốc** đã hình thành và phát triển liên tục suốt hơn 200 năm dọc hai bờ sông Dương Đông và An Thới. Nhờ quy trình chuẩn mực gắn chặt với điều kiện tự nhiên bản địa, năm 2012, Nước mắm Phú Quốc trở thành sản phẩm đầu tiên của Việt Nam và Đông Nam Á được Liên minh châu Âu (EU) cấp chứng nhận **Bảo hộ chỉ dẫn địa lý (PDO)**; tiếp đó năm 2021, nghề thủ công truyền thống này được ghi danh là Di sản văn hóa phi vật thể quốc gia.

Khác với các loại nước chấm pha chế công nghiệp ngắn ngày, nước mắm truyền thống Phú Quốc chỉ sử dụng duy nhất hai nguyên liệu thuần khiết là **cá cơm tươi** và **muối biển lâu năm** kết tinh qua thời gian.

## Đặc trưng văn hóa địa phương

Bí quyết đầu tiên nằm ở nguồn nguyên liệu **cá cơm than** và **cá cơm sọc tiêu** đánh bắt đúng mùa quanh vùng biển Phú Quốc. Ngay khi kéo lưới lên boong tàu ngoài khơi, ngư dân lập tức rửa sạch bằng nước biển và trộn muối theo tỷ lệ truyền thống khoảng **3 phần cá : 1 phần muối** (gọi là *chượp* tươi trên tàu) để thịt cá không bị phân hủy trước khi cập cảng. Muối dùng ủ mắm phải là muối biển Bà Rịa – Vũng Tàu đã lưu kho tối thiểu nhiều tháng đến một năm cho ráo hết vị chát đắng.

Khi về tới **nhà thùng**, hỗn hợp chượp được đưa vào những chiếc thùng gỗ khổng lồ cao tới 2–4 mét đóng từ **gỗ bời lời** hoặc gỗ hộ phát rừng địa phương, niềng chặt bằng những sợi dây mây bện dẻo dai chịu mặn thay vì đai sắt dễ gỉ. Sau **12 đến 15 tháng** ủ chượp tự nhiên và kéo rút tuần hoàn qua lớp vỉ dằn, dòng **nước mắm nhỉ (nước mắm cốt)** đầu tiên chảy ra có màu nâu đỏ cánh gián trong vắt, mùi thơm dịu đằm chứ không gắt, vị mặn đầu lưỡi nhưng ngọt hậu sâu nhờ **độ đạm tự nhiên đạt từ 30 đến 43 độ đạm** hoàn toàn không cần phụ gia.

## Trải nghiệm thực tế tại Phú Quốc

Ghé tham quan một nhà thùng nước mắm lâu đời bên sông Dương Đông, du khách sẽ choáng ngợp trước hàng chục thùng gỗ khổng lồ xếp thẳng hàng dưới mái ngói cao thoáng và hương mắm chín thơm nồng đặc trưng. Nghệ nhân nhà thùng thường dẫn khách xem mô hình đan niềng mây, giải thích cách nhìn ánh màu cánh gián dưới nắng và mời nếm thử từng giọt nước mắm cốt 35°N, 40°N để cảm nhận sự khác biệt rõ rệt giữa mắm chấm sống và mắm kho nấu.

Đây cũng là dịp tuyệt vời để người học tiếng Việt mở rộng vốn từ về ẩm thực và nghề thủ công biển đảo.

## Văn hóa giao tiếp và ứng xử

Bên trong khu vực nhà thùng đang ủ chượp theo tiêu chuẩn vệ sinh an toàn thực phẩm và chỉ dẫn địa lý, du khách tuyệt đối không tự ý trèo lên thang gỗ miệng thùng hoặc mở nắp vòi rút mắm khi chưa có nhân viên hướng dẫn.

Một lưu ý thực tế cực kỳ quan trọng khi mua nước mắm tại Phú Quốc: **các hãng hàng không nội địa và quốc tế đều cấm mang chai nước mắm trong hành lý xách tay và hạn chế nghiêm ngặt trong hành lý ký gửi máy bay** do rủi ro vỡ, rò rỉ mùi. Vì vậy, bạn hãy hỏi nhà thùng dịch vụ **đóng thùng gửi chuyển phát về tận địa chỉ ở đất liền** (hầu hết các nhà thùng uy tín đều hỗ trợ rất chuyên nghiệp).

## Mẫu câu giao tiếp thực tế

• **Anh ơi, vì sao cá cơm phải được ướp muối ngay trên tàu đánh bắt ngoài khơi trước khi đưa về nhà thùng ạ?** — *Excuse me, why must the anchovies be mixed with salt right aboard the fishing boat offshore before reaching the vat house?*
• **Loại nước mắm nhỉ 35 độ đạm và loại 40 độ đạm khác nhau thế nào khi dùng để chấm sống hay kho nấu vậy anh?** — *How do 35-degree and 40-degree first-press fish sauces differ when used as a table dip versus braising?*
• **Em đi máy bay về TP. Hồ Chí Minh không mang nước mắm theo hành lý được thì bên nhà thùng có nhận gửi chuyển phát về nhà không ạ?** — *Since I am flying back to Ho Chi Minh City and cannot pack fish sauce on the plane, can your facility ship a box to my address?*
• **Màu nước mắm cánh gián trong veo và hậu vị ngọt đằm tự nhiên quá, anh cho em đặt một hộp quà bốn chai 40 độ đạm nhé!** — *The mahogany color is crystal clear and the natural sweet aftertaste is wonderful—please let me order a four-bottle gift box of the 40-degree grade!*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy thực hành trao đổi ở trình độ B1 cùng chủ cơ sở trong kịch bản luyện nói AI **Tham quan nhà thùng và mua nước mắm Phú Quốc**, tìm hiểu quy trình ủ cá cơm 12 tháng, cách phân biệt độ đạm 35°N – 40°N và đặt gửi hàng về đất liền an toàn.

---

*Ảnh: [Frank Fox](https://commons.wikimedia.org/wiki/File:Vats_at_a_Fish_Sauce_Factory_on_Phu_Quoc_Island_in_Vietnam_01.jpg) · [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).*',
    '## Nguồn gốc và bối cảnh văn hóa

Với ngư trường vịnh Thái Lan ấm áp giàu tảo biển bao quanh đảo, **nghề làm nước mắm truyền thống Phú Quốc** đã hình thành và phát triển liên tục suốt hơn 200 năm dọc hai bờ sông Dương Đông và An Thới. Nhờ quy trình chuẩn mực gắn chặt với điều kiện tự nhiên bản địa, năm 2012, Nước mắm Phú Quốc trở thành sản phẩm đầu tiên của Việt Nam và Đông Nam Á được Liên minh châu Âu (EU) cấp chứng nhận **Bảo hộ chỉ dẫn địa lý (PDO)**; tiếp đó năm 2021, nghề thủ công truyền thống này được ghi danh là Di sản văn hóa phi vật thể quốc gia.

Khác với các loại nước chấm pha chế công nghiệp ngắn ngày, nước mắm truyền thống Phú Quốc chỉ sử dụng duy nhất hai nguyên liệu thuần khiết là **cá cơm tươi** và **muối biển lâu năm** kết tinh qua thời gian.

## Đặc trưng văn hóa địa phương

Bí quyết đầu tiên nằm ở nguồn nguyên liệu **cá cơm than** và **cá cơm sọc tiêu** đánh bắt đúng mùa quanh vùng biển Phú Quốc. Ngay khi kéo lưới lên boong tàu ngoài khơi, ngư dân lập tức rửa sạch bằng nước biển và trộn muối theo tỷ lệ truyền thống khoảng **3 phần cá : 1 phần muối** (gọi là *chượp* tươi trên tàu) để thịt cá không bị phân hủy trước khi cập cảng. Muối dùng ủ mắm phải là muối biển Bà Rịa – Vũng Tàu đã lưu kho tối thiểu nhiều tháng đến một năm cho ráo hết vị chát đắng.

Khi về tới **nhà thùng**, hỗn hợp chượp được đưa vào những chiếc thùng gỗ khổng lồ cao tới 2–4 mét đóng từ **gỗ bời lời** hoặc gỗ hộ phát rừng địa phương, niềng chặt bằng những sợi dây mây bện dẻo dai chịu mặn thay vì đai sắt dễ gỉ. Sau **12 đến 15 tháng** ủ chượp tự nhiên và kéo rút tuần hoàn qua lớp vỉ dằn, dòng **nước mắm nhỉ (nước mắm cốt)** đầu tiên chảy ra có màu nâu đỏ cánh gián trong vắt, mùi thơm dịu đằm chứ không gắt, vị mặn đầu lưỡi nhưng ngọt hậu sâu nhờ **độ đạm tự nhiên đạt từ 30 đến 43 độ đạm** hoàn toàn không cần phụ gia.

## Trải nghiệm thực tế tại Phú Quốc

Ghé tham quan một nhà thùng nước mắm lâu đời bên sông Dương Đông, du khách sẽ choáng ngợp trước hàng chục thùng gỗ khổng lồ xếp thẳng hàng dưới mái ngói cao thoáng và hương mắm chín thơm nồng đặc trưng. Nghệ nhân nhà thùng thường dẫn khách xem mô hình đan niềng mây, giải thích cách nhìn ánh màu cánh gián dưới nắng và mời nếm thử từng giọt nước mắm cốt 35°N, 40°N để cảm nhận sự khác biệt rõ rệt giữa mắm chấm sống và mắm kho nấu.

Đây cũng là dịp tuyệt vời để người học tiếng Việt mở rộng vốn từ về ẩm thực và nghề thủ công biển đảo.

## Văn hóa giao tiếp và ứng xử

Bên trong khu vực nhà thùng đang ủ chượp theo tiêu chuẩn vệ sinh an toàn thực phẩm và chỉ dẫn địa lý, du khách tuyệt đối không tự ý trèo lên thang gỗ miệng thùng hoặc mở nắp vòi rút mắm khi chưa có nhân viên hướng dẫn.

Một lưu ý thực tế cực kỳ quan trọng khi mua nước mắm tại Phú Quốc: **các hãng hàng không nội địa và quốc tế đều cấm mang chai nước mắm trong hành lý xách tay và hạn chế nghiêm ngặt trong hành lý ký gửi máy bay** do rủi ro vỡ, rò rỉ mùi. Vì vậy, bạn hãy hỏi nhà thùng dịch vụ **đóng thùng gửi chuyển phát về tận địa chỉ ở đất liền** (hầu hết các nhà thùng uy tín đều hỗ trợ rất chuyên nghiệp).

## Mẫu câu giao tiếp thực tế

• **Anh ơi, vì sao cá cơm phải được ướp muối ngay trên tàu đánh bắt ngoài khơi trước khi đưa về nhà thùng ạ?** — *Excuse me, why must the anchovies be mixed with salt right aboard the fishing boat offshore before reaching the vat house?*
• **Loại nước mắm nhỉ 35 độ đạm và loại 40 độ đạm khác nhau thế nào khi dùng để chấm sống hay kho nấu vậy anh?** — *How do 35-degree and 40-degree first-press fish sauces differ when used as a table dip versus braising?*
• **Em đi máy bay về TP. Hồ Chí Minh không mang nước mắm theo hành lý được thì bên nhà thùng có nhận gửi chuyển phát về nhà không ạ?** — *Since I am flying back to Ho Chi Minh City and cannot pack fish sauce on the plane, can your facility ship a box to my address?*
• **Màu nước mắm cánh gián trong veo và hậu vị ngọt đằm tự nhiên quá, anh cho em đặt một hộp quà bốn chai 40 độ đạm nhé!** — *The mahogany color is crystal clear and the natural sweet aftertaste is wonderful—please let me order a four-bottle gift box of the 40-degree grade!*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy thực hành trao đổi ở trình độ B1 cùng chủ cơ sở trong kịch bản luyện nói AI **Tham quan nhà thùng và mua nước mắm Phú Quốc**, tìm hiểu quy trình ủ cá cơm 12 tháng, cách phân biệt độ đạm 35°N – 40°N và đặt gửi hàng về đất liền an toàn.

---

*Ảnh: [Frank Fox](https://commons.wikimedia.org/wiki/File:Vats_at_a_Fish_Sauce_Factory_on_Phu_Quoc_Island_in_Vietnam_01.jpg) · [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).*',
    '## Cultural Origins and Context

Surrounded by warm, plankton-rich waters in the Gulf of Thailand, **Phu Quoc’s traditional fish sauce craft** has thrived for over two centuries along the Duong Dong and An Thoi rivers. Recognizing its strict geographical authenticity, the European Union granted **Protected Designation of Origin (PDO)** status to Phu Quoc Fish Sauce in 2012—the very first Vietnamese product to earn EU protection—and in 2021 Vietnam inscribed the craft on the National List of Intangible Cultural Heritage.

Unlike rapid industrial sauces formulated with additives, authentic traditional Phu Quoc fish sauce relies strictly on two pure ingredients: **fresh island anchovies** and **aged sea salt**, transformed solely by time.

## Distinct Local Characteristics

Quality begins at sea with schooling **black anchovies (ca com than)** and **striped anchovies (ca com soc tieu)** netted in Phu Quoc waters. Minutes after hauling the catch aboard, fishermen rinse the fish in seawater and mix them immediately with sea salt at a classic **3 parts fish to 1 part salt** ratio (*chuop* salted right on deck) to lock in freshness before docking. The salt itself—sourced from Ba Ria – Vung Tau salt pans—is aged in dry storage for months so bitter mineral salts drain away.

Inside timber-roofed fermentation halls (**nha thung**), the salted anchovies cure inside towering two- to four-meter cylindrical vats built from local **boi loi wood** and bound tightly with braided rattan hoops resistant to salt corrosion. Over **12 to 15 months** of slow enzymatic fermentation, artisans draw and recirculate liquid until the first-press **nuoc mam nhi** emerges: translucent mahogany-amber in color, mellow in aroma, savoury on the tongue with a lingering sweet umami finish from **30 to 43 degrees of natural nitrogen protein (do dam)**.

## Real-Life Experiences in Phu Quoc

Stepping inside a heritage *nha thung* beside the Duong Dong River, visitors encounter rows of colossal rattan-hooped wooden vats and the warm, savory aroma of matured fish sauce. Guides demonstrate how rattan hoops are braided, hold glass bottles to sunlight to show the clear reddish-amber hue, and offer tiny tasting spoons comparing 35°N cooking grade against 40°N table-dipping reserve.

## Communication Etiquette and Addressing

Because fermentation halls maintain strict food-safety and Geographical Indication standards, never climb wooden vat ladders or touch tap spigots without staff supervision.

One essential travel rule saves visitors major airport trouble: **airlines strictly prohibit liquid fish sauce bottles in carry-on bags and heavily restrict them in checked luggage** due to leakage risks. Always ask the *nha thung* counter to arrange **overland courier delivery straight to your hotel or home address in Vietnam**, a standard service offered reliably by reputable producers.

## Practical Conversational Sentences

• **Anh ơi, vì sao cá cơm phải được ướp muối ngay trên tàu đánh bắt ngoài khơi trước khi đưa về nhà thùng ạ?** — *Excuse me, why must the anchovies be mixed with salt right aboard the fishing boat offshore before reaching the vat house?*
• **Loại nước mắm nhỉ 35 độ đạm và loại 40 độ đạm khác nhau thế nào khi dùng để chấm sống hay kho nấu vậy anh?** — *How do 35-degree and 40-degree first-press fish sauces differ when used as a table dip versus braising?*
• **Em đi máy bay về TP. Hồ Chí Minh không mang nước mắm theo hành lý được thì bên nhà thùng có nhận gửi chuyển phát về nhà không ạ?** — *Since I am flying back to Ho Chi Minh City and cannot pack fish sauce on the plane, can your facility ship a box to my address?*
• **Màu nước mắm cánh gián trong veo và hậu vị ngọt đằm tự nhiên quá, anh cho em đặt một hộp quà bốn chai 40 độ đạm nhé!** — *The mahogany color is crystal clear and the natural sweet aftertaste is wonderful—please let me order a four-bottle gift box of the 40-degree grade!*

## Practice with the AI Roleplay Scenario

Practice B1 cultural and shopping dialogue in the AI roleplay scenario **Touring a Wooden-Vat Facility and Buying Phu Quoc Fish Sauce**, where you will discuss 12-month anchovy fermentation, compare natural protein grades, and arrange overland courier shipping.

---

*Image: [Frank Fox](https://commons.wikimedia.org/wiki/File:Vats_at_a_Fish_Sauce_Factory_on_Phu_Quoc_Island_in_Vietnam_01.jpg) · [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).*',
    'culinary',
    'Ẩm thực',
    'Miền Nam',
    'Phú Quốc',
    'phu-quoc',
    'Ban biên tập HolaVietnamese',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Culture & Language Editorial Team',
    '9 phút đọc',
    '9 phút đọc',
    '9 min read',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/5/5d/Vats_at_a_Fish_Sauce_Factory_on_Phu_Quoc_Island_in_Vietnam_01.jpg/1280px-Vats_at_a_Fish_Sauce_Factory_on_Phu_Quoc_Island_in_Vietnam_01.jpg',
    'B1',
    'crafts',
    'PUBLISHED',
    1,
    0,
    CURRENT_TIMESTAMP(6),
    '[{"word":"nhà thùng nước mắm","pronunciation":"","meaning":"traditional wooden-vat fish sauce fermentation house","context":"Xưởng ủ nước mắm với hàng chục thùng gỗ lớn xếp dưới mái ngói tại Phú Quốc."},{"word":"cá cơm than","pronunciation":"","meaning":"black anchovy","context":"Loại cá cơm béo ngọt đánh bắt quanh vùng biển Phú Quốc cho chất lượng mắm cao nhất."},{"word":"ủ chượp","pronunciation":"","meaning":"salted-fish enzymatic fermentation","context":"Quá trình ướp cá cơm với muối biển và ủ tự nhiên từ 12 đến 15 tháng."},{"word":"thùng gỗ bời lời niềng mây","pronunciation":"","meaning":"boi-loi wooden vat bound with braided rattan hoops","context":"Cấu trúc thùng truyền thống bền bỉ với môi trường muối mặn hàng chục năm."},{"word":"nước mắm nhỉ (nước mắm cốt)","pronunciation":"","meaning":"first-press / pure first-draw fish sauce","context":"Dòng nước mắm nguyên chất đầu tiên rút ra từ vòi đáy thùng sau khi chượp chín."},{"word":"độ đạm tự nhiên","pronunciation":"","meaning":"natural protein / nitrogen degree (°N)","context":"Chỉ số dinh dưỡng và vị ngọt hậu tự nhiên từ thịt cá cơm (thường 30–43°N)."},{"word":"màu cánh gián","pronunciation":"","meaning":"translucent reddish-amber / mahogany hue","context":"Màu sắc chuẩn mực của nước mắm truyền thống Phú Quốc đạt chuẩn."},{"word":"chỉ dẫn địa lý","pronunciation":"","meaning":"Protected Geographical Indication (PDO/GI)","context":"Chứng nhận bảo hộ nguồn gốc và quy trình sản xuất đặc hữu tại đảo Phú Quốc."},{"word":"hậu vị ngọt đằm","pronunciation":"","meaning":"deep, mellow umami-sweet finish","context":"Cảm giác ngọt dịu nơi cổ họng sau vị mặn đầu lưỡi của nước mắm cốt."},{"word":"gửi chuyển phát về đất liền","pronunciation":"","meaning":"to ship overland via courier delivery","context":"Giải pháp mua nước mắm an toàn, đúng quy định khi du khách di chuyển bằng máy bay."}]',
    '["lang-chai-ham-ninh-phu-quoc"]'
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
-- Article : lang-chai-ham-ninh-phu-quoc (NEW)
-- Dest    : Phú Quốc [slug: phu-quoc, filter: phu-quoc]
-- Words   : VI=873 words | EN=665 words | Phrases=10
-- Sources : https://vietnam.travel/place-to-go/mekong-delta/phu-quoc/ | https://vietnamtourism.gov.vn/ | https://vi.wikipedia.org/wiki/Ph%C3%BA_Qu%E1%BB%91c
-- Image   : File:Fishignet.jpg (Public domain, Author: No machine-readable author provided. Plicata assumed (based on copyright claims).)
--           File page: https://commons.wikimedia.org/wiki/File:Fishignet.jpg
--           Direct   : https://upload.wikimedia.org/wikipedia/commons/thumb/2/2f/Fishignet.jpg/1280px-Fishignet.jpg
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
    'lang-chai-ham-ninh-phu-quoc',
    'Đời sống làng chài Hàm Ninh và hương vị ghẹ biển tươi ngọt ở Phú Quốc',
    'Đời sống làng chài Hàm Ninh và hương vị ghẹ biển tươi ngọt ở Phú Quốc',
    'Ham Ninh Fishing Village Life and Steamed Flower Crabs on Phu Quoc’s East Coast',
    'Bình minh bên cầu cảng dưới chân núi Hàm Ninh và món ghẹ hấp chấm muối tiêu chanh hồ tiêu đảo.',
    'Bình minh bên cầu cảng dưới chân núi Hàm Ninh và món ghẹ hấp chấm muối tiêu chanh hồ tiêu đảo.',
    'Sunrise piers beneath Ham Ninh Mountain and sweet coastal flower crabs dipped in Phu Quoc pepper-lime salt.',
    'Khám phá làng chài cổ Hàm Ninh bên bờ đông đảo Phú Quốc: nếp mưu sinh đánh lưới ghẹ, cào hải sản vùng bãi triều nông, sự chuyển đổi của làng chài trong nhịp phát triển du lịch hiện nay, bí quyết chọn ghẹ Hàm Ninh chắc thịt và cách gọi món bình dị tại quán ven biển.',
    'Khám phá làng chài cổ Hàm Ninh bên bờ đông đảo Phú Quốc: nếp mưu sinh đánh lưới ghẹ, cào hải sản vùng bãi triều nông, sự chuyển đổi của làng chài trong nhịp phát triển du lịch hiện nay, bí quyết chọn ghẹ Hàm Ninh chắc thịt và cách gọi món bình dị tại quán ven biển.',
    'Discover historic Ham Ninh Fishing Village on Phu Quoc’s eastern shore—covering shallow-water crabbing, contemporary village changes alongside island tourism, how locals choose sweet firm Ham Ninh flower crabs, and straightforward A2 ordering phrases.',
    '## Nguồn gốc và bối cảnh văn hóa

Tựa lưng vào dãy núi Hàm Ninh xanh thẫm và hướng mặt ra vùng biển nông êm sóng phía đông đảo Phú Quốc, **làng chài Hàm Ninh** là một trong những điểm tụ cư lâu đời nhất của cư dân ngư nghiệp trên đảo. Từ những ngày đầu các gia đình ngư dân miền Trung và miền Nam ra đảo lập nghiệp, vùng bãi bồi thoai thoải kéo dài hàng trăm mét khi thủy triều rút đã tạo điều kiện thuận lợi cho nghề bủa lưới ghẹ, bắt hải sâm, ốc biển và neo đậu ghe nhỏ.

Trong nhịp phát triển mạnh mẽ của Phú Quốc những năm gần đây, diện mạo Hàm Ninh đã có nhiều thay đổi với cầu cảng bê tông vươn xa, các quán hải sản ven bờ phục vụ du khách thay thế dần những dãy nhà bè tạm cũ để bảo vệ cảnh quan biển; tuy vậy, nhiều hộ ngư dân địa phương vẫn giữ nghề gỡ lưới buổi sớm ngay tại bến thuyền.

## Đặc trưng văn hóa địa phương

Nhắc đến ẩm thực Hàm Ninh là nhắc tới **ghẹ Hàm Ninh** — loài ghẹ hoa sinh sống tự nhiên trên các thảm cỏ biển vùng nước nông ven bờ đông Phú Quốc. Kinh nghiệm của người dân địa phương là không chọn những con ghẹ quá to xốp thịt mà ưu tiên ghẹ cỡ vừa bằng bàn tay, bấm nhẹ phần yếm thấy cứng chắc: **ghẹ đực** cho thớ thịt trắng dai ngọt, còn **ghẹ cái** (nhất là những ngày gần trăng tròn hoặc đầu tháng) lại có phần gạch vàng béo thơm.

Cách chế biến được người dân biển đảo yêu thích nhất chính là **ghẹ hấp bia hoặc hấp sả tươi** vừa chín tới màu đỏ cam để giữ trọn vị ngọt nguyên bản của biển, ăn nóng chấm cùng **muối tiêu chanh Phú Quốc** — loại hồ tiêu trồng ngay trên đảo có vỏ mỏng, hạt chắc và vị cay thơm nồng đặc biệt.

## Trải nghiệm thực tế tại Phú Quốc

Nếu ghé Hàm Ninh vào khoảng 5 giờ 30 đến 7 giờ sáng, du khách sẽ được đón bình minh tuyệt đẹp phía đông đảo và quan sát cảnh ghe nhỏ cập cầu cảng, phụ nữ trong làng ngồi gỡ từng con ghẹ xanh, tôm tít khỏi mắt lưới cước.

Buổi trưa hoặc chiều mát, ngồi tại một quán ăn thoáng gió sát mép biển, tự tay cùng chủ quán chọn vài con ghẹ tươi đang bơi trong chậu sục, cân rõ số ký rồi thưởng thức cùng đĩa gỏi cá trích cuốn rau rừng dừa nạo hoặc tô cháo nhum ấm bụng là trải nghiệm ẩm thực biển đảo rất đáng nhớ.

## Văn hóa giao tiếp và ứng xử

Khi chọn ghẹ tại các quán ăn ở Hàm Ninh, bạn hãy áp dụng thói quen giao tiếp rõ ràng, vui vẻ: hỏi giá một ký ghẹ theo từng cỡ (loại vừa hay loại lớn), nhờ chủ quán chọn giúp những con ghẹ chắc thịt và xác nhận trọng lượng trên cân trước khi đem vào bếp hấp.

Khi đi dạo trên cầu cảng nơi ngư dân đang gỡ lưới hoặc phơi hải sản khô, hãy nhường lối cho xe chở cá và xin phép lịch sự trước khi chụp ảnh công việc thường ngày của bà con.

## Mẫu câu giao tiếp thực tế

• **Cô ơi, ghẹ Hàm Ninh vừa đánh lưới sáng nay bán bao nhiêu tiền một ký vậy cô?** — *Auntie, how much per kilogram are the Ham Ninh flower crabs netted this morning?*
• **Cô lựa giúp con khoảng một ký ghẹ chắc thịt rồi đem hấp sả tươi cho ngọt nhé ạ!** — *Could you help me pick about one kilogram of firm-fleshed crabs and steam them with fresh lemongrass?*
• **Muối tiêu chanh chấm ghẹ này làm từ tiêu trồng ở Phú Quốc luôn nên thơm cay quá cô ơi.** — *This lime-pepper salt dip is made from Phu Quoc-grown black pepper—it smells so fragrant and peppery, Auntie.*
• **Cho bàn con gọi thêm một dĩa gỏi cá trích cuốn bánh tráng cho hai người ăn thử nghen cô!** — *Please also bring our table one plate of Phu Quoc herring salad with rice paper for two people to try, Auntie!*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy thực hành trò chuyện cùng người dân làng biển và gọi món ghẹ hấp đặc sản trong kịch bản luyện nói AI **Trò chuyện với người dân và gọi ghẹ tại Hàm Ninh** (trình độ A2).

---

*Ảnh: [Plicata](https://commons.wikimedia.org/wiki/File:Fishignet.jpg) · Public domain.*',
    '## Nguồn gốc và bối cảnh văn hóa

Tựa lưng vào dãy núi Hàm Ninh xanh thẫm và hướng mặt ra vùng biển nông êm sóng phía đông đảo Phú Quốc, **làng chài Hàm Ninh** là một trong những điểm tụ cư lâu đời nhất của cư dân ngư nghiệp trên đảo. Từ những ngày đầu các gia đình ngư dân miền Trung và miền Nam ra đảo lập nghiệp, vùng bãi bồi thoai thoải kéo dài hàng trăm mét khi thủy triều rút đã tạo điều kiện thuận lợi cho nghề bủa lưới ghẹ, bắt hải sâm, ốc biển và neo đậu ghe nhỏ.

Trong nhịp phát triển mạnh mẽ của Phú Quốc những năm gần đây, diện mạo Hàm Ninh đã có nhiều thay đổi với cầu cảng bê tông vươn xa, các quán hải sản ven bờ phục vụ du khách thay thế dần những dãy nhà bè tạm cũ để bảo vệ cảnh quan biển; tuy vậy, nhiều hộ ngư dân địa phương vẫn giữ nghề gỡ lưới buổi sớm ngay tại bến thuyền.

## Đặc trưng văn hóa địa phương

Nhắc đến ẩm thực Hàm Ninh là nhắc tới **ghẹ Hàm Ninh** — loài ghẹ hoa sinh sống tự nhiên trên các thảm cỏ biển vùng nước nông ven bờ đông Phú Quốc. Kinh nghiệm của người dân địa phương là không chọn những con ghẹ quá to xốp thịt mà ưu tiên ghẹ cỡ vừa bằng bàn tay, bấm nhẹ phần yếm thấy cứng chắc: **ghẹ đực** cho thớ thịt trắng dai ngọt, còn **ghẹ cái** (nhất là những ngày gần trăng tròn hoặc đầu tháng) lại có phần gạch vàng béo thơm.

Cách chế biến được người dân biển đảo yêu thích nhất chính là **ghẹ hấp bia hoặc hấp sả tươi** vừa chín tới màu đỏ cam để giữ trọn vị ngọt nguyên bản của biển, ăn nóng chấm cùng **muối tiêu chanh Phú Quốc** — loại hồ tiêu trồng ngay trên đảo có vỏ mỏng, hạt chắc và vị cay thơm nồng đặc biệt.

## Trải nghiệm thực tế tại Phú Quốc

Nếu ghé Hàm Ninh vào khoảng 5 giờ 30 đến 7 giờ sáng, du khách sẽ được đón bình minh tuyệt đẹp phía đông đảo và quan sát cảnh ghe nhỏ cập cầu cảng, phụ nữ trong làng ngồi gỡ từng con ghẹ xanh, tôm tít khỏi mắt lưới cước.

Buổi trưa hoặc chiều mát, ngồi tại một quán ăn thoáng gió sát mép biển, tự tay cùng chủ quán chọn vài con ghẹ tươi đang bơi trong chậu sục, cân rõ số ký rồi thưởng thức cùng đĩa gỏi cá trích cuốn rau rừng dừa nạo hoặc tô cháo nhum ấm bụng là trải nghiệm ẩm thực biển đảo rất đáng nhớ.

## Văn hóa giao tiếp và ứng xử

Khi chọn ghẹ tại các quán ăn ở Hàm Ninh, bạn hãy áp dụng thói quen giao tiếp rõ ràng, vui vẻ: hỏi giá một ký ghẹ theo từng cỡ (loại vừa hay loại lớn), nhờ chủ quán chọn giúp những con ghẹ chắc thịt và xác nhận trọng lượng trên cân trước khi đem vào bếp hấp.

Khi đi dạo trên cầu cảng nơi ngư dân đang gỡ lưới hoặc phơi hải sản khô, hãy nhường lối cho xe chở cá và xin phép lịch sự trước khi chụp ảnh công việc thường ngày của bà con.

## Mẫu câu giao tiếp thực tế

• **Cô ơi, ghẹ Hàm Ninh vừa đánh lưới sáng nay bán bao nhiêu tiền một ký vậy cô?** — *Auntie, how much per kilogram are the Ham Ninh flower crabs netted this morning?*
• **Cô lựa giúp con khoảng một ký ghẹ chắc thịt rồi đem hấp sả tươi cho ngọt nhé ạ!** — *Could you help me pick about one kilogram of firm-fleshed crabs and steam them with fresh lemongrass?*
• **Muối tiêu chanh chấm ghẹ này làm từ tiêu trồng ở Phú Quốc luôn nên thơm cay quá cô ơi.** — *This lime-pepper salt dip is made from Phu Quoc-grown black pepper—it smells so fragrant and peppery, Auntie.*
• **Cho bàn con gọi thêm một dĩa gỏi cá trích cuốn bánh tráng cho hai người ăn thử nghen cô!** — *Please also bring our table one plate of Phu Quoc herring salad with rice paper for two people to try, Auntie!*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy thực hành trò chuyện cùng người dân làng biển và gọi món ghẹ hấp đặc sản trong kịch bản luyện nói AI **Trò chuyện với người dân và gọi ghẹ tại Hàm Ninh** (trình độ A2).

---

*Ảnh: [Plicata](https://commons.wikimedia.org/wiki/File:Fishignet.jpg) · Public domain.*',
    '## Cultural Origins and Context

Backed by forested Ham Ninh Mountain and facing calm, shallow waters along Phu Quoc Island''s eastern shore, **Ham Ninh Fishing Village** ranks among the island''s oldest seafaring settlements. Generations ago, migrant fishermen settled along its gently sloping tidal flats—stretching hundreds of meters at low tide—ideal for mooring small wooden boats and setting coastal nets for flower crabs, shellfish, and sea cucumbers.

As Phu Quoc modernized in recent years, Ham Ninh has evolved noticeably: a long concrete pier and regulated onshore restaurants have replaced older makeshift overwater shacks to improve safety and marine sanitation, yet local fishing families still untangle morning crab nets right beside the landing.

## Distinct Local Characteristics

Ham Ninh''s culinary fame rests above all on **Ham Ninh flower crabs (ghe Ham Ninh)** thriving across seagrass beds in the island''s shallow eastern waters. Seasoned locals skip oversized crabs—which can be watery inside—in favor of palm-sized medium crabs whose belly apron feels firm when pressed gently: **male crabs (ghe duc)** offer dense, sweet white meat, while **female crabs (ghe cai)** are prized for rich golden roe.

Islanders overwhelmingly prefer the simplest preparation—**steamed fresh with lemongrass or a splash of beer (ghe hap)** until bright coral-orange—served piping hot alongside **Phu Quoc black-pepper lime salt**, ground from pungent island-grown peppercorns.

## Real-Life Experiences in Phu Quoc

Arriving at Ham Ninh between 5:30 and 7:00 a.m. rewards visitors with sunrise over the eastern sea and the lively sight of small boats docking while village women deftly free blue-spotted flower crabs and mantis shrimp from monofilament nets.

For lunch or a breezy late-afternoon meal, diners pick live crabs straight from aerated tubs at a seaside eatery, confirm the weight on the scale, and pair steamed crabs with Phu Quoc herring salad (*goi ca trich*) rolled in rice paper with grated coconut.

## Communication Etiquette and Addressing

Ordering crabs smoothly at Ham Ninh is all about friendly clarity: ask today''s per-kilogram price by size grade, ask the host to help pick firm-bellied crabs (*ghe chac thit*), and verify the scale reading before the basket heads to the steamer.

When strolling along the working pier where fishermen mend nets or dry catch in the sun, step aside courteously for handcarts and ask permission before photographing families at work.

## Practical Conversational Sentences

• **Cô ơi, ghẹ Hàm Ninh vừa đánh lưới sáng nay bán bao nhiêu tiền một ký vậy cô?** — *Auntie, how much per kilogram are the Ham Ninh flower crabs netted this morning?*
• **Cô lựa giúp con khoảng một ký ghẹ chắc thịt rồi đem hấp sả tươi cho ngọt nhé ạ!** — *Could you help me pick about one kilogram of firm-fleshed crabs and steam them with fresh lemongrass?*
• **Muối tiêu chanh chấm ghẹ này làm từ tiêu trồng ở Phú Quốc luôn nên thơm cay quá cô ơi.** — *This lime-pepper salt dip is made from Phu Quoc-grown black pepper—it smells so fragrant and peppery, Auntie.*
• **Cho bàn con gọi thêm một dĩa gỏi cá trích cuốn bánh tráng cho hai người ăn thử nghen cô!** — *Please also bring our table one plate of Phu Quoc herring salad with rice paper for two people to try, Auntie!*

## Practice with the AI Roleplay Scenario

Practice seaside ordering and friendly village small talk in the A2 AI roleplay scenario **Chatting with Locals and Ordering Flower Crabs in Ham Ninh**, where you will ask about morning crab catches, pick firm crabs by weight, choose steamed preparation with Phu Quoc pepper-lime dip, and confirm the bill.

---

*Image: [Plicata](https://commons.wikimedia.org/wiki/File:Fishignet.jpg) · Public domain.*',
    'culinary',
    'Ẩm thực',
    'Miền Nam',
    'Phú Quốc',
    'phu-quoc',
    'Ban biên tập HolaVietnamese',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Culture & Language Editorial Team',
    '8 phút đọc',
    '8 phút đọc',
    '8 min read',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/2/2f/Fishignet.jpg/1280px-Fishignet.jpg',
    'A2',
    'food',
    'PUBLISHED',
    0,
    0,
    CURRENT_TIMESTAMP(6),
    '[{"word":"làng chài Hàm Ninh","pronunciation":"","meaning":"Ham Ninh Fishing Village","context":"Làng chài lâu đời nằm bên bờ đông đảo Phú Quốc dưới chân núi Hàm Ninh."},{"word":"ghẹ Hàm Ninh","pronunciation":"","meaning":"Ham Ninh flower crab / blue swimming crab","context":"Đặc sản ghẹ vùng nước nông cỏ biển thịt chắc, ngọt tự nhiên nổi tiếng Phú Quốc."},{"word":"ghẹ chắc thịt","pronunciation":"","meaning":"firm-fleshed crab (not watery)","context":"Tiêu chí quan trọng nhất khi nhờ người bán lựa ghẹ ngon, bấm yếm cứng tay."},{"word":"ghẹ hấp sả","pronunciation":"","meaning":"crab steamed with fresh lemongrass","context":"Cách chế biến truyền thống giữ trọn độ ngọt thanh của ghẹ biển mới bắt."},{"word":"hồ tiêu Phú Quốc","pronunciation":"","meaning":"Phu Quoc island black pepper","context":"Gia vị đặc sản hạt chắc, cay thơm nồng dùng giã muối tiêu chanh chấm hải sản."},{"word":"gỡ lưới","pronunciation":"","meaning":"to untangle catch from fishing nets","context":"Công việc quen thuộc của bà con ngư dân trên bến thuyền mỗi buổi sáng sớm."},{"word":"bãi triều / vùng biển nông","pronunciation":"","meaning":"tidal flat / shallow coastal waters","context":"Đặc điểm địa hình bờ đông Hàm Ninh giàu thảm cỏ biển nuôi dưỡng tôm ghẹ."},{"word":"gỏi cá trích","pronunciation":"","meaning":"Phu Quoc fresh herring salad with coconut","context":"Món đặc sản đảo cuốn bánh tráng, rau thơm và dừa nạo chấm nước mắm đậu phộng."},{"word":"cầu cảng","pronunciation":"","meaning":"pier / jetty","context":"Nơi ghe thuyền cập bến và du khách ngắm bình minh buổi sớm ở Hàm Ninh."},{"word":"ghẹ đực / ghẹ cái có gạch","pronunciation":"","meaning":"male crab / female crab with rich roe","context":"Cách phân biệt khi chọn ghẹ nhiều thịt dai hay ghẹ nhiều gạch béo."}]',
    '["nghe-nuoc-mam-truyen-thong-phu-quoc"]'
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
-- Article : van-hoa-tri-an-di-tich-con-dao (NEW)
-- Dest    : Côn Đảo [slug: con-dao, filter: con-dao]
-- Words   : VI=1129 words | EN=790 words | Phrases=10
-- Sources : https://vietnam.travel/place-to-go/southeastern-vietnam/con-dao/ | https://dsvh.gov.vn/ | https://vi.wikipedia.org/wiki/Nh%C3%A0_t%C3%B9_C%C3%B4n_%C4%90%E1%BA%A3o
-- Image   : File:Nghĩa Trang Hàng Dương Võ Thị Sáu Côn Đảo Vũng Tàu (02-09-2014) - panoramio (2).jpg (CC BY-SA 3.0, Author: Lam Tr Th)
--           File page: https://commons.wikimedia.org/wiki/File:Ngh%C4%A9a_Trang_H%C3%A0ng_D%C6%B0%C6%A1ng_V%C3%B5_Th%E1%BB%8B_S%C3%A1u_C%C3%B4n_%C4%90%E1%BA%A3o_V%C5%A9ng_T%C3%A0u_(02-09-2014)_-_panoramio_(2).jpg
--           Direct   : https://upload.wikimedia.org/wikipedia/commons/thumb/2/2d/Ngh%C4%A9a_Trang_H%C3%A0ng_D%C6%B0%C6%A1ng_V%C3%B5_Th%E1%BB%8B_S%C3%A1u_C%C3%B4n_%C4%90%E1%BA%A3o_V%C5%A9ng_T%C3%A0u_%2802-09-2014%29_-_panoramio_%282%29.jpg/1280px-Ngh%C4%A9a_Trang_H%C3%A0ng_D%C6%B0%C6%A1ng_V%C3%B5_Th%E1%BB%8B_S%C3%A1u_C%C3%B4n_%C4%90%E1%BA%A3o_V%C5%A9ng_T%C3%A0u_%2802-09-2014%29_-_panoramio_%282%29.jpg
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
    'van-hoa-tri-an-di-tich-con-dao',
    'Văn hóa tri ân, tưởng niệm và giá trị giáo dục tại Khu di tích lịch sử Côn Đảo',
    'Văn hóa tri ân, tưởng niệm và giá trị giáo dục tại Khu di tích lịch sử Côn Đảo',
    'Remembrance, Gratitude, and Historical Education at the Con Dao National Historic Site',
    'Không gian lắng đọng từ Bảo tàng Côn Đảo đến Nghĩa trang Hàng Dương và nếp dâng hương văn minh, xanh sạch.',
    'Không gian lắng đọng từ Bảo tàng Côn Đảo đến Nghĩa trang Hàng Dương và nếp dâng hương văn minh, xanh sạch.',
    'Solemn reflection across Con Dao Museum, historic prison complexes, and Hang Duong Cemetery with eco-conscious tribute etiquette.',
    'Tìm hiểu bối cảnh lịch sử Khu di tích quốc gia đặc biệt Côn Đảo (1862–1975), ý nghĩa nhân văn của truyền thống tri ân và giáo dục hòa bình tại Bảo tàng Côn Đảo, Cầu Tàu 914, Nghĩa trang Hàng Dương, cùng bộ quy tắc ứng xử trang nghiêm và sáng kiến "Giỏ lễ xanh" bảo vệ môi trường đảo.',
    'Tìm hiểu bối cảnh lịch sử Khu di tích quốc gia đặc biệt Côn Đảo (1862–1975), ý nghĩa nhân văn của truyền thống tri ân và giáo dục hòa bình tại Bảo tàng Côn Đảo, Cầu Tàu 914, Nghĩa trang Hàng Dương, cùng bộ quy tắc ứng xử trang nghiêm và sáng kiến "Giỏ lễ xanh" bảo vệ môi trường đảo.',
    'Explore the historical context of the Con Dao Special National Historic Site (1862–1975), the dignified culture of remembrance at Con Dao Museum, Pier 914, and Hang Duong Cemetery, strict visitor etiquette, and the island’s plastic-free Green Offering Basket initiative.',
    '## Nguồn gốc và bối cảnh văn hóa

Quần đảo Côn Đảo (tỉnh Bà Rịa – Vũng Tàu) ngày nay là vùng biển đảo thanh bình giữa biển Đông, nhưng trong suốt **113 năm lịch sử (1862–1975)**, nơi đây từng tồn tại hệ thống nhà tù quy mô lớn do thực dân Pháp thiết lập từ năm 1862 và tiếp tục sử dụng dưới thời chiến tranh cho đến tháng 5 năm 1975. Hàng vạn chiến sĩ yêu nước và người tù chính trị qua nhiều thế hệ đã bị giam cầm, lao dịch khổ sai và hy sinh trên mảnh đất này.

Năm 2012, **Khu di tích lịch sử Côn Đảo** — bao gồm Bảo tàng Côn Đảo, Trại Phú Hải, khu Chuồng Cọp Pháp, Chuồng Cọp Mỹ, Cầu Tàu 914 và Nghĩa trang Hàng Dương — đã được Thủ tướng Chính phủ xếp hạng là **Di tích quốc gia đặc biệt**. Đối với người Việt Nam hiện đại, Côn Đảo không chỉ là chứng tích lịch sử cần được bảo tồn nguyên trạng mà còn là không gian thiêng liêng của lòng biết ơn, sự chiêm nghiệm về giá trị của tự do và hòa bình.

## Đặc trưng văn hóa địa phương

Hành trình tìm hiểu lịch sử Côn Đảo thường bắt đầu tại **Bảo tàng Côn Đảo**, nơi lưu giữ hệ thống tư liệu, hình ảnh, hiện vật gốc được trưng bày khoa học theo bốn chủ đề từ thiên nhiên – con người Côn Đảo, giai đoạn nhà tù 113 năm, sự kiên cường giữ gìn phẩm giá trong lao tù cho đến diện mạo Côn Đảo hòa bình, phát triển bền vững hôm nay. Tiếp nối bảo tàng là các trại giam cổ với tường đá dày tại Phú Hải, hệ thống xà lim Chuồng Cọp và **Cầu Tàu lịch sử 914** hướng ra vịnh Côn Sơn.

Dưới bóng rừng dương xanh rì rào gió biển là **Nghĩa trang Hàng Dương** — nơi yên nghỉ của hàng nghìn người con đất Việt, trong đó có mộ phần các nhà yêu nước, chí sĩ và nữ anh hùng liệt sĩ như Nguyễn An Ninh, Lê Hồng Phong, Võ Thị Sáu. Một nét văn hóa đương đại rất đáng trân trọng tại Côn Đảo những năm gần đây là chương trình **"Giỏ lễ xanh"**: chính quyền, ban quản lý di tích và cộng đồng khuyến khích khách viếng chỉ sử dụng hoa tươi, trái cây đựng trong giỏ mây tre tự nhiên, **không sử dụng mút xốp nhựa, túi nilon và không đốt vàng mã** tại toàn bộ các điểm di tích, nghĩa trang để giữ gìn sự trang nghiêm và môi trường biển đảo trong lành.

## Trải nghiệm thực tế tại Côn Đảo

Đối với người nước ngoài học tiếng Việt ở trình độ nâng cao, tham quan Bảo tàng Côn Đảo cùng thuyết minh viên chuyên môn giúp hiểu sâu vì sao lịch sử cận – hiện đại vẫn hiện diện sống động trong đời sống tinh thần người Việt. Khác hẳn không khí ồn ào của các điểm vui chơi giải trí, mọi bước chân bên trong khuôn viên trại Phú Hải hay dưới rặng dương Nghĩa trang Hàng Dương đều diễn ra trầm tĩnh, trật tự.

Sự trang nghiêm ấy tạo nên chiều sâu cảm xúc chân thực để du khách quốc tế thấu hiểu đạo lý tri ân tiền nhân của văn hóa Việt Nam mà không hề mang tính phô trương.

## Văn hóa giao tiếp và ứng xử

Ứng xử tại các di tích lịch sử và nơi tưởng niệm ở Côn Đảo đòi hỏi sự chuẩn mực cao nhất. Du khách **bắt buộc mặc trang phục chỉnh tề, kín đáo** (áo có tay, quần dài hoặc váy dài qua gối, màu sắc nhã nhặn; không mặc đồ đi biển, quần ngắn hay áo sát nách khi vào bảo tàng, trại giam di tích và nghĩa trang).

Bên trong khu di tích và Nghĩa trang Hàng Dương, hãy đi nhẹ, nói khẽ, tuyệt đối không cười đùa lớn tiếng, không tạo dáng chụp ảnh thiếu nghiêm túc trên các hạng mục trại giam hoặc mộ phần, và tuân thủ trọn vẹn quy định "Giỏ lễ xanh" không đốt giấy tiền vàng mã. Khi đặt câu hỏi với thuyết minh viên bảo tàng, sử dụng ngôn từ lịch sự, khách quan và tôn trọng sẽ giúp buổi trao đổi giàu giá trị giáo dục.

## Mẫu câu giao tiếp thực tế

• **Thưa chị, Bảo tàng Côn Đảo hiện đang trưng bày các tư liệu lịch sử theo những giai đoạn và chủ đề chính nào ạ?** — *Excuse me, across which main historical periods and themes does Con Dao Museum organize its exhibitions?*
• **Vì sao Khu di tích lịch sử Côn Đảo mang ý nghĩa giáo dục sâu sắc đối với các thế hệ người Việt Nam ngày nay ạ?** — *Why does the Con Dao Historic Site hold such deep educational meaning for generations of Vietnamese people today?*
• **Khi vào viếng Nghĩa trang Hàng Dương và các điểm di tích, du khách cần tuân thủ quy định trang phục và "Giỏ lễ xanh" như thế nào ạ?** — *When visiting Hang Duong Cemetery and the historic monuments, how should visitors follow the dress code and Green Offering Basket rules?*
• **Tôi rất trân trọng cách Côn Đảo kết hợp giữ gìn sự trang nghiêm của di tích lịch sử với bảo vệ môi trường xanh sạch của đảo.** — *I deeply admire how Con Dao combines preserving the solemnity of its historic sites with protecting the island’s clean green environment.*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy rèn luyện tiếng Việt trang trọng trình độ B2 trong kịch bản luyện nói AI **Tham quan bảo tàng và tìm hiểu lịch sử Côn Đảo** cùng thuyết minh viên bảo tàng để trao đổi về giá trị của Khu di tích quốc gia đặc biệt, quy định trang phục và sáng kiến Giỏ lễ xanh văn minh.

---

*Ảnh: [Lam Tr Th](https://commons.wikimedia.org/wiki/File:Ngh%C4%A9a_Trang_H%C3%A0ng_D%C6%B0%C6%A1ng_V%C3%B5_Th%E1%BB%8B_S%C3%A1u_C%C3%B4n_%C4%90%E1%BA%A3o_V%C5%A9ng_T%C3%A0u_(02-09-2014)_-_panoramio_(2).jpg) · [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).*',
    '## Nguồn gốc và bối cảnh văn hóa

Quần đảo Côn Đảo (tỉnh Bà Rịa – Vũng Tàu) ngày nay là vùng biển đảo thanh bình giữa biển Đông, nhưng trong suốt **113 năm lịch sử (1862–1975)**, nơi đây từng tồn tại hệ thống nhà tù quy mô lớn do thực dân Pháp thiết lập từ năm 1862 và tiếp tục sử dụng dưới thời chiến tranh cho đến tháng 5 năm 1975. Hàng vạn chiến sĩ yêu nước và người tù chính trị qua nhiều thế hệ đã bị giam cầm, lao dịch khổ sai và hy sinh trên mảnh đất này.

Năm 2012, **Khu di tích lịch sử Côn Đảo** — bao gồm Bảo tàng Côn Đảo, Trại Phú Hải, khu Chuồng Cọp Pháp, Chuồng Cọp Mỹ, Cầu Tàu 914 và Nghĩa trang Hàng Dương — đã được Thủ tướng Chính phủ xếp hạng là **Di tích quốc gia đặc biệt**. Đối với người Việt Nam hiện đại, Côn Đảo không chỉ là chứng tích lịch sử cần được bảo tồn nguyên trạng mà còn là không gian thiêng liêng của lòng biết ơn, sự chiêm nghiệm về giá trị của tự do và hòa bình.

## Đặc trưng văn hóa địa phương

Hành trình tìm hiểu lịch sử Côn Đảo thường bắt đầu tại **Bảo tàng Côn Đảo**, nơi lưu giữ hệ thống tư liệu, hình ảnh, hiện vật gốc được trưng bày khoa học theo bốn chủ đề từ thiên nhiên – con người Côn Đảo, giai đoạn nhà tù 113 năm, sự kiên cường giữ gìn phẩm giá trong lao tù cho đến diện mạo Côn Đảo hòa bình, phát triển bền vững hôm nay. Tiếp nối bảo tàng là các trại giam cổ với tường đá dày tại Phú Hải, hệ thống xà lim Chuồng Cọp và **Cầu Tàu lịch sử 914** hướng ra vịnh Côn Sơn.

Dưới bóng rừng dương xanh rì rào gió biển là **Nghĩa trang Hàng Dương** — nơi yên nghỉ của hàng nghìn người con đất Việt, trong đó có mộ phần các nhà yêu nước, chí sĩ và nữ anh hùng liệt sĩ như Nguyễn An Ninh, Lê Hồng Phong, Võ Thị Sáu. Một nét văn hóa đương đại rất đáng trân trọng tại Côn Đảo những năm gần đây là chương trình **"Giỏ lễ xanh"**: chính quyền, ban quản lý di tích và cộng đồng khuyến khích khách viếng chỉ sử dụng hoa tươi, trái cây đựng trong giỏ mây tre tự nhiên, **không sử dụng mút xốp nhựa, túi nilon và không đốt vàng mã** tại toàn bộ các điểm di tích, nghĩa trang để giữ gìn sự trang nghiêm và môi trường biển đảo trong lành.

## Trải nghiệm thực tế tại Côn Đảo

Đối với người nước ngoài học tiếng Việt ở trình độ nâng cao, tham quan Bảo tàng Côn Đảo cùng thuyết minh viên chuyên môn giúp hiểu sâu vì sao lịch sử cận – hiện đại vẫn hiện diện sống động trong đời sống tinh thần người Việt. Khác hẳn không khí ồn ào của các điểm vui chơi giải trí, mọi bước chân bên trong khuôn viên trại Phú Hải hay dưới rặng dương Nghĩa trang Hàng Dương đều diễn ra trầm tĩnh, trật tự.

Sự trang nghiêm ấy tạo nên chiều sâu cảm xúc chân thực để du khách quốc tế thấu hiểu đạo lý tri ân tiền nhân của văn hóa Việt Nam mà không hề mang tính phô trương.

## Văn hóa giao tiếp và ứng xử

Ứng xử tại các di tích lịch sử và nơi tưởng niệm ở Côn Đảo đòi hỏi sự chuẩn mực cao nhất. Du khách **bắt buộc mặc trang phục chỉnh tề, kín đáo** (áo có tay, quần dài hoặc váy dài qua gối, màu sắc nhã nhặn; không mặc đồ đi biển, quần ngắn hay áo sát nách khi vào bảo tàng, trại giam di tích và nghĩa trang).

Bên trong khu di tích và Nghĩa trang Hàng Dương, hãy đi nhẹ, nói khẽ, tuyệt đối không cười đùa lớn tiếng, không tạo dáng chụp ảnh thiếu nghiêm túc trên các hạng mục trại giam hoặc mộ phần, và tuân thủ trọn vẹn quy định "Giỏ lễ xanh" không đốt giấy tiền vàng mã. Khi đặt câu hỏi với thuyết minh viên bảo tàng, sử dụng ngôn từ lịch sự, khách quan và tôn trọng sẽ giúp buổi trao đổi giàu giá trị giáo dục.

## Mẫu câu giao tiếp thực tế

• **Thưa chị, Bảo tàng Côn Đảo hiện đang trưng bày các tư liệu lịch sử theo những giai đoạn và chủ đề chính nào ạ?** — *Excuse me, across which main historical periods and themes does Con Dao Museum organize its exhibitions?*
• **Vì sao Khu di tích lịch sử Côn Đảo mang ý nghĩa giáo dục sâu sắc đối với các thế hệ người Việt Nam ngày nay ạ?** — *Why does the Con Dao Historic Site hold such deep educational meaning for generations of Vietnamese people today?*
• **Khi vào viếng Nghĩa trang Hàng Dương và các điểm di tích, du khách cần tuân thủ quy định trang phục và "Giỏ lễ xanh" như thế nào ạ?** — *When visiting Hang Duong Cemetery and the historic monuments, how should visitors follow the dress code and Green Offering Basket rules?*
• **Tôi rất trân trọng cách Côn Đảo kết hợp giữ gìn sự trang nghiêm của di tích lịch sử với bảo vệ môi trường xanh sạch của đảo.** — *I deeply admire how Con Dao combines preserving the solemnity of its historic sites with protecting the island’s clean green environment.*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy rèn luyện tiếng Việt trang trọng trình độ B2 trong kịch bản luyện nói AI **Tham quan bảo tàng và tìm hiểu lịch sử Côn Đảo** cùng thuyết minh viên bảo tàng để trao đổi về giá trị của Khu di tích quốc gia đặc biệt, quy định trang phục và sáng kiến Giỏ lễ xanh văn minh.

---

*Ảnh: [Lam Tr Th](https://commons.wikimedia.org/wiki/File:Ngh%C4%A9a_Trang_H%C3%A0ng_D%C6%B0%C6%A1ng_V%C3%B5_Th%E1%BB%8B_S%C3%A1u_C%C3%B4n_%C4%90%E1%BA%A3o_V%C5%A9ng_T%C3%A0u_(02-09-2014)_-_panoramio_(2).jpg) · [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).*',
    '## Cultural Origins and Context

Today the Con Dao Archipelago (Ba Ria – Vung Tau Province) appears serene amid turquoise waters of the East Sea, yet for **113 years (1862–1975)** the island housed one of Southeast Asia''s largest penal complexes, established by the French colonial administration in 1862 and operated through wartime until May 1975. Across generations, tens of thousands of Vietnamese patriots and political prisoners endured forced labor, confinement, and loss of life on the island.

In 2012, the **Con Dao Historic Site**—encompassing Con Dao Museum, Phu Hai Prison, the French and American "Tiger Cages" (*Chuong Cop*), Historic Pier 914, and Hang Duong Cemetery—was designated a **Special National Monument**. In contemporary Vietnamese culture, Con Dao stands not merely as preserved architecture, but as a solemn space of historical memory, gratitude (*tri an*), and reflection on human dignity and peace.

## Distinct Local Characteristics

A thoughtful historical visit normally begins at **Con Dao Museum**, where curated archival photographs, documents, and original artifacts trace four clear themes: Con Dao''s natural and human geography, the 113-year prison system, prisoners'' resilience and mutual solidarity, and the archipelago''s peaceful ecological renewal today. Nearby stand the thick stone walls of Phu Hai Camp, the overhead-barred Tiger Cage blocks, and **Pier 914** facing Con Son Bay.

Sheltered beneath whispering casuarina pines lies **Hang Duong Cemetery**, final resting place of thousands of fallen patriots including Nguyen An Ninh, Le Hong Phong, and heroine Vo Thi Sau. In recent years, Con Dao''s heritage authorities and residents have championed a model contemporary practice called the **"Green Offering Basket" (Gio le xanh)**: visitors paying respects use only biodegradable woven bamboo baskets with fresh flowers and fruit—**eliminating floral foam, single-use plastic wrap, and the burning of votive paper** across all monuments and cemeteries to uphold both solemnity and island ecology.

## Real-Life Experiences in Con Dao

For upper-intermediate B2 learners of Vietnamese, touring Con Dao Museum with a professional museum docent illuminates how modern historical memory continues to shape Vietnamese civic values. In sharp contrast to commercial leisure attractions, visitors move through Phu Hai''s courtyards and Hang Duong''s pine avenues in quiet, unhurried silence.

Experiencing this dignified atmosphere firsthand helps international guests appreciate Vietnam''s ethic of honoring past sacrifices without theatricality or commercialization.

## Communication Etiquette and Addressing

Visiting Con Dao''s historic prisons, museum halls, and memorial grounds requires utmost decorum. **Modest, formal attire is mandatory**: wear sleeved tops and trousers or skirts extending well below the knee in understated colors—never wear beachwear, shorts, or tank tops to heritage sites or cemeteries.

Walk quietly, keep voices subdued, never pose casually or climb onto cell structures or gravestones for photographs, and follow the island''s Green Offering Basket policy strictly. Frame questions to museum staff with respectful, thoughtful phrasing appropriate to a site of remembrance.

## Practical Conversational Sentences

• **Thưa chị, Bảo tàng Côn Đảo hiện đang trưng bày các tư liệu lịch sử theo những giai đoạn và chủ đề chính nào ạ?** — *Excuse me, across which main historical periods and themes does Con Dao Museum organize its exhibitions?*
• **Vì sao Khu di tích lịch sử Côn Đảo mang ý nghĩa giáo dục sâu sắc đối với các thế hệ người Việt Nam ngày nay ạ?** — *Why does the Con Dao Historic Site hold such deep educational meaning for generations of Vietnamese people today?*
• **Khi vào viếng Nghĩa trang Hàng Dương và các điểm di tích, du khách cần tuân thủ quy định trang phục và "Giỏ lễ xanh" như thế nào ạ?** — *When visiting Hang Duong Cemetery and the historic monuments, how should visitors follow the dress code and Green Offering Basket rules?*
• **Tôi rất trân trọng cách Côn Đảo kết hợp giữ gìn sự trang nghiêm của di tích lịch sử với bảo vệ môi trường xanh sạch của đảo.** — *I deeply admire how Con Dao combines preserving the solemnity of its historic sites with protecting the island’s clean green environment.*

## Practice with the AI Roleplay Scenario

Practice formal, respectful B2 Vietnamese in the AI roleplay scenario **Visiting Con Dao Museum and Learning Island History**, conversing with a museum docent about the 1862–1975 Special National Historic Site, memorial etiquette, and the island’s plastic-free Green Offering Basket program.

---

*Image: [Lam Tr Th](https://commons.wikimedia.org/wiki/File:Ngh%C4%A9a_Trang_H%C3%A0ng_D%C6%B0%C6%A1ng_V%C3%B5_Th%E1%BB%8B_S%C3%A1u_C%C3%B4n_%C4%90%E1%BA%A3o_V%C5%A9ng_T%C3%A0u_(02-09-2014)_-_panoramio_(2).jpg) · [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).*',
    'art',
    'Nghệ thuật & Di sản',
    'Miền Nam',
    'Côn Đảo',
    'con-dao',
    'Ban biên tập HolaVietnamese',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Culture & Language Editorial Team',
    '9 phút đọc',
    '9 phút đọc',
    '9 min read',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/2/2d/Ngh%C4%A9a_Trang_H%C3%A0ng_D%C6%B0%C6%A1ng_V%C3%B5_Th%E1%BB%8B_S%C3%A1u_C%C3%B4n_%C4%90%E1%BA%A3o_V%C5%A9ng_T%C3%A0u_%2802-09-2014%29_-_panoramio_%282%29.jpg/1280px-Ngh%C4%A9a_Trang_H%C3%A0ng_D%C6%B0%C6%A1ng_V%C3%B5_Th%E1%BB%8B_S%C3%A1u_C%C3%B4n_%C4%90%E1%BA%A3o_V%C5%A9ng_T%C3%A0u_%2802-09-2014%29_-_panoramio_%282%29.jpg',
    'B2',
    'heritage',
    'PUBLISHED',
    1,
    0,
    CURRENT_TIMESTAMP(6),
    '[{"word":"Di tích quốc gia đặc biệt","pronunciation":"","meaning":"Special National Historic Monument","context":"Cấp xếp hạng di sản cao nhất của Việt Nam dành cho Khu di tích lịch sử Côn Đảo (năm 2012)."},{"word":"văn hóa tri ân và tưởng niệm","pronunciation":"","meaning":"culture of gratitude and remembrance","context":"Truyền thống bày tỏ lòng biết ơn trang trọng đối với những người đã hy sinh vì đất nước."},{"word":"Bảo tàng Côn Đảo","pronunciation":"","meaning":"Con Dao Museum","context":"Điểm khởi đầu quan trọng trưng bày tư liệu xác thực về lịch sử 113 năm nhà tù và Côn Đảo ngày nay."},{"word":"Nghĩa trang Hàng Dương","pronunciation":"","meaning":"Hang Duong Memorial Cemetery","context":"Nơi yên nghỉ dưới rừng dương của hàng nghìn chiến sĩ yêu nước và tù chính trị tại Côn Đảo."},{"word":"Cầu Tàu 914","pronunciation":"","meaning":"Historic Pier 914","context":"Địa điểm lịch sử hướng ra vịnh Côn Sơn tưởng niệm công sức và sự hy sinh của người tù."},{"word":"giá trị giáo dục lịch sử","pronunciation":"","meaning":"historical and peace-education value","context":"Ý nghĩa giúp thế hệ hôm nay trân trọng hòa bình, độc lập và phẩm giá con người."},{"word":"Giỏ lễ xanh","pronunciation":"","meaning":"Green Offering Basket initiative","context":"Quy định dâng lễ văn minh tại Côn Đảo: dùng giỏ tre, hoa tươi, không nhựa xốp và không đốt vàng mã."},{"word":"trang phục chỉnh tề, trang nghiêm","pronunciation":"","meaning":"neat, modest, and dignified attire","context":"Yêu cầu bắt buộc mặc quần/váy dài qua gối, áo có tay khi vào di tích và nghĩa trang."},{"word":"đi nhẹ, nói khẽ","pronunciation":"","meaning":"to walk softly and speak quietly","context":"Phép lịch sự căn bản giữ gìn không gian tĩnh lặng tại bảo tàng và nơi tưởng niệm."},{"word":"thuyết minh viên bảo tàng","pronunciation":"","meaning":"museum docent / historical guide","context":"Người giới thiệu thông tin lịch sử chính xác và hướng dẫn quy tắc tham quan."}]',
    '["bao-ton-bien-rua-bien-con-dao"]'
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
-- Article : bao-ton-bien-rua-bien-con-dao (NEW)
-- Dest    : Côn Đảo [slug: con-dao, filter: con-dao]
-- Words   : VI=1072 words | EN=776 words | Phrases=10
-- Sources : https://vietnam.travel/place-to-go/southeastern-vietnam/con-dao/ | https://bvhttdl.gov.vn/ | https://vi.wikipedia.org/wiki/V%C6%B0%E1%BB%9Dn_qu%E1%BB%91c_gia_C%C3%B4n_%C4%90%E1%BA%A3o
-- Image   : File:Côn Đảo National Park.jpg (CC BY-SA 3.0, Author: [Tycho] talk , http://shansov.net)
--           File page: https://commons.wikimedia.org/wiki/File:C%C3%B4n_%C4%90%E1%BA%A3o_National_Park.jpg
--           Direct   : https://upload.wikimedia.org/wikipedia/commons/thumb/3/3d/C%C3%B4n_%C4%90%E1%BA%A3o_National_Park.jpg/1280px-C%C3%B4n_%C4%90%E1%BA%A3o_National_Park.jpg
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
    'bao-ton-bien-rua-bien-con-dao',
    'Bảo tồn rùa biển và ý thức sống xanh của cộng đồng tại Vườn quốc gia Côn Đảo',
    'Bảo tồn rùa biển và ý thức sống xanh của cộng đồng tại Vườn quốc gia Côn Đảo',
    'Sea Turtle Conservation and Community Marine Stewardship at Con Dao National Park',
    'Những đêm canh ổ trứng rùa xanh trên đảo Hòn Bảy Cạnh và bộ quy tắc du lịch sinh thái nghiêm ngặt giữa biển khơi.',
    'Những đêm canh ổ trứng rùa xanh trên đảo Hòn Bảy Cạnh và bộ quy tắc du lịch sinh thái nghiêm ngặt giữa biển khơi.',
    'Ranger night patrols on Bay Canh Island and how residents and travelers safeguard Vietnam’s largest sea turtle sanctuary.',
    'Tìm hiểu công tác bảo tồn hệ sinh thái biển đương đại và bảo vệ loài rùa xanh (vích) quý hiếm tại Vườn quốc gia Côn Đảo — khu Ramsar biển đầu tiên của Việt Nam: mùa rùa mẹ lên bãi cát đẻ trứng từ tháng 4 đến tháng 10, sự chung tay của kiểm lâm – cộng đồng địa phương và các quy định bắt buộc dành cho du khách.',
    'Tìm hiểu công tác bảo tồn hệ sinh thái biển đương đại và bảo vệ loài rùa xanh (vích) quý hiếm tại Vườn quốc gia Côn Đảo — khu Ramsar biển đầu tiên của Việt Nam: mùa rùa mẹ lên bãi cát đẻ trứng từ tháng 4 đến tháng 10, sự chung tay của kiểm lâm – cộng đồng địa phương và các quy định bắt buộc dành cho du khách.',
    'Discover contemporary marine conservation at Con Dao National Park—Vietnam’s first coastal-marine Ramsar site and premier nesting ground for green sea turtles—covering the April–October nesting season, ranger and community stewardship, and strict eco-visitor rules.',
    '## Nguồn gốc và bối cảnh văn hóa

Bên cạnh giá trị lịch sử đặc biệt, quần đảo Côn Đảo còn sở hữu một trong những hệ sinh thái rừng – biển nguyên sơ và đa dạng bậc nhất Việt Nam với rạn san hô, thảm cỏ biển và rừng ngập mặn bao quanh 16 hòn đảo nhỏ. Năm 1993, **Vườn quốc gia Côn Đảo** được thành lập; đến năm 2013, nơi đây được công nhận là **Khu Ramsar biển đảo đầu tiên của Việt Nam** có tầm quan trọng quốc tế.

Khác với những phong tục lễ hội cổ truyền, câu chuyện bảo vệ rùa biển tại Côn Đảo là **nếp sống sinh thái đương đại và trách nhiệm cộng đồng** được xây dựng bền bỉ suốt hơn ba thập niên qua giữa lực lượng kiểm lâm, các nhà khoa học, tình nguyện viên và cư dân trên đảo. Hiện nay, vùng biển Côn Đảo là nơi sinh sản quan trọng nhất tại Việt Nam của loài **rùa xanh (còn gọi là vích**, tên khoa học *Chelonia mydas*).

## Đặc trưng văn hóa địa phương

Mùa rùa biển tìm về các bãi cát hoang sơ của Vườn quốc gia Côn Đảo — tiêu biểu nhất là bãi Cát Lớn trên **đảo Hòn Bảy Cạnh**, Hòn Cau, Hòn Tài và Hòn Tre Lớn — kéo dài chủ yếu từ **tháng 4 đến tháng 10 hằng năm** (cao điểm vào các tháng mùa hè). Vào ban đêm theo con nước thủy triều lên, rùa mẹ lặng lẽ bò lên bãi cát đào ổ đẻ từ 80 đến hơn 100 quả trứng rồi lấp cát quay về biển.

Để bảo vệ trứng rùa khỏi nguy cơ ngập nước triều cường hoặc thiên địch tự nhiên, các nhân viên kiểm lâm thức trắng đêm tuần tra, nhẹ nhàng di dời những ổ trứng ở vị trí thấp về **hồ ấp trứng bán tự nhiên** có kiểm soát nhiệt độ cát và đeo thẻ theo dõi cho rùa mẹ. Sau khoảng 45 đến 60 ngày ấp trong cát ấm, hàng trăm chú **rùa con** tự phá vỏ chui lên và được thả về đại dương vào sáng sớm khi mặt trời vừa ló rạng, tiếp tục vòng đời kỳ diệu trên biển khơi.

## Trải nghiệm thực tế tại Côn Đảo

Du khách muốn tìm hiểu hoạt động bảo tồn rùa biển bắt buộc phải **đăng ký trước giấy phép tham quan sinh thái có giới hạn số lượng** với Ban quản lý Vườn quốc gia Côn Đảo và đi cùng kiểm lâm viên tại trạm Hòn Bảy Cạnh hoặc Hòn Cau. Nếu may mắn có mặt đúng sáng sớm có ổ trứng nở, bạn sẽ được đứng ở vị trí quy định nhìn những chú rùa con bé bằng lòng bàn tay tự bò trên cát hướng thẳng ra mép sóng.

Ngay tại thị trấn Côn Sơn trên đảo lớn, người nước ngoài cũng dễ dàng nhận thấy ý thức môi trường lan tỏa sâu rộng trong đời sống người dân: hạn chế túi nilon dùng một lần tại chợ Côn Đảo, phân loại rác tại homestay và giữ các bãi biển hoàn toàn sạch rác nhựa.

## Văn hóa giao tiếp và ứng xử

Rùa biển là loài cực kỳ nhạy cảm với ánh sáng nhân tạo, tiếng động và mùi lạ; chỉ một luồng đèn pin chiếu thẳng vào mắt cũng có thể khiến rùa mẹ hoảng sợ bỏ dở việc đẻ trứng quay xuống biển. Vì vậy, khi tham gia chương trình cùng kiểm lâm, du khách phải tuân thủ tuyệt đối các quy định: **giữ im lặng, đứng đúng khoảng cách an toàn phía sau rùa mẹ theo hiệu lệnh của kiểm lâm, tắt hoàn toàn đèn pin trắng và đèn flash điện thoại/máy ảnh**, chỉ sử dụng nguồn sáng đỏ chuyên dụng của trạm bảo tồn.

Khi thả rùa con buổi sớm, **không tự ý cầm bốc rùa con lên tay chụp ảnh hay thả trực tiếp xuống nước sâu** — rùa con cần tự bò qua bãi cát để ghi nhớ từ trường bãi đẻ cho hành trình quay về hàng chục năm sau. Ngoài ra, tuyệt đối không mang đồ nhựa dùng một lần ra các đảo nhỏ thuộc vườn quốc gia.

## Mẫu câu giao tiếp thực tế

• **Anh ơi, mùa rùa biển lên các bãi cát ở Vườn quốc gia Côn Đảo đẻ trứng thường diễn ra từ tháng mấy đến tháng mấy ạ?** — *Excuse me, from which month to which month does the sea turtle nesting season usually take place on Con Dao National Park beaches?*
• **Khi theo kiểm lâm quan sát rùa mẹ đẻ trứng ban đêm, vì sao du khách tuyệt đối không được bật đèn flash điện thoại ạ?** — *When accompanying rangers to observe a mother turtle nesting at night, why must visitors strictly avoid turning on phone flashes?*
• **Buổi sáng khi thả rùa con về biển, du khách được phép làm gì và không nên chạm tay vào rùa con như thế nào ạ?** — *During the morning hatchling release, what are visitors allowed to do, and why should we avoid touching the hatchlings directly?*
• **Em muốn tuân thủ đúng quy định không mang rác thải nhựa ra đảo Hòn Bảy Cạnh thì cần chuẩn bị bình nước cá nhân ra sao ạ?** — *To follow the zero-plastic rule on Bay Canh Island properly, how should I prepare my reusable water bottle?*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy vận dụng ngay nhóm từ vựng về bảo tồn biển, kiểm lâm, mùa sinh sản và quy tắc không dùng đèn flash vào kịch bản luyện nói AI **Trao đổi với nhân viên bảo tồn về bảo vệ rùa biển Côn Đảo** (trình độ B1).

---

*Ảnh: [Tycho](https://commons.wikimedia.org/wiki/File:C%C3%B4n_%C4%90%E1%BA%A3o_National_Park.jpg) · [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).*',
    '## Nguồn gốc và bối cảnh văn hóa

Bên cạnh giá trị lịch sử đặc biệt, quần đảo Côn Đảo còn sở hữu một trong những hệ sinh thái rừng – biển nguyên sơ và đa dạng bậc nhất Việt Nam với rạn san hô, thảm cỏ biển và rừng ngập mặn bao quanh 16 hòn đảo nhỏ. Năm 1993, **Vườn quốc gia Côn Đảo** được thành lập; đến năm 2013, nơi đây được công nhận là **Khu Ramsar biển đảo đầu tiên của Việt Nam** có tầm quan trọng quốc tế.

Khác với những phong tục lễ hội cổ truyền, câu chuyện bảo vệ rùa biển tại Côn Đảo là **nếp sống sinh thái đương đại và trách nhiệm cộng đồng** được xây dựng bền bỉ suốt hơn ba thập niên qua giữa lực lượng kiểm lâm, các nhà khoa học, tình nguyện viên và cư dân trên đảo. Hiện nay, vùng biển Côn Đảo là nơi sinh sản quan trọng nhất tại Việt Nam của loài **rùa xanh (còn gọi là vích**, tên khoa học *Chelonia mydas*).

## Đặc trưng văn hóa địa phương

Mùa rùa biển tìm về các bãi cát hoang sơ của Vườn quốc gia Côn Đảo — tiêu biểu nhất là bãi Cát Lớn trên **đảo Hòn Bảy Cạnh**, Hòn Cau, Hòn Tài và Hòn Tre Lớn — kéo dài chủ yếu từ **tháng 4 đến tháng 10 hằng năm** (cao điểm vào các tháng mùa hè). Vào ban đêm theo con nước thủy triều lên, rùa mẹ lặng lẽ bò lên bãi cát đào ổ đẻ từ 80 đến hơn 100 quả trứng rồi lấp cát quay về biển.

Để bảo vệ trứng rùa khỏi nguy cơ ngập nước triều cường hoặc thiên địch tự nhiên, các nhân viên kiểm lâm thức trắng đêm tuần tra, nhẹ nhàng di dời những ổ trứng ở vị trí thấp về **hồ ấp trứng bán tự nhiên** có kiểm soát nhiệt độ cát và đeo thẻ theo dõi cho rùa mẹ. Sau khoảng 45 đến 60 ngày ấp trong cát ấm, hàng trăm chú **rùa con** tự phá vỏ chui lên và được thả về đại dương vào sáng sớm khi mặt trời vừa ló rạng, tiếp tục vòng đời kỳ diệu trên biển khơi.

## Trải nghiệm thực tế tại Côn Đảo

Du khách muốn tìm hiểu hoạt động bảo tồn rùa biển bắt buộc phải **đăng ký trước giấy phép tham quan sinh thái có giới hạn số lượng** với Ban quản lý Vườn quốc gia Côn Đảo và đi cùng kiểm lâm viên tại trạm Hòn Bảy Cạnh hoặc Hòn Cau. Nếu may mắn có mặt đúng sáng sớm có ổ trứng nở, bạn sẽ được đứng ở vị trí quy định nhìn những chú rùa con bé bằng lòng bàn tay tự bò trên cát hướng thẳng ra mép sóng.

Ngay tại thị trấn Côn Sơn trên đảo lớn, người nước ngoài cũng dễ dàng nhận thấy ý thức môi trường lan tỏa sâu rộng trong đời sống người dân: hạn chế túi nilon dùng một lần tại chợ Côn Đảo, phân loại rác tại homestay và giữ các bãi biển hoàn toàn sạch rác nhựa.

## Văn hóa giao tiếp và ứng xử

Rùa biển là loài cực kỳ nhạy cảm với ánh sáng nhân tạo, tiếng động và mùi lạ; chỉ một luồng đèn pin chiếu thẳng vào mắt cũng có thể khiến rùa mẹ hoảng sợ bỏ dở việc đẻ trứng quay xuống biển. Vì vậy, khi tham gia chương trình cùng kiểm lâm, du khách phải tuân thủ tuyệt đối các quy định: **giữ im lặng, đứng đúng khoảng cách an toàn phía sau rùa mẹ theo hiệu lệnh của kiểm lâm, tắt hoàn toàn đèn pin trắng và đèn flash điện thoại/máy ảnh**, chỉ sử dụng nguồn sáng đỏ chuyên dụng của trạm bảo tồn.

Khi thả rùa con buổi sớm, **không tự ý cầm bốc rùa con lên tay chụp ảnh hay thả trực tiếp xuống nước sâu** — rùa con cần tự bò qua bãi cát để ghi nhớ từ trường bãi đẻ cho hành trình quay về hàng chục năm sau. Ngoài ra, tuyệt đối không mang đồ nhựa dùng một lần ra các đảo nhỏ thuộc vườn quốc gia.

## Mẫu câu giao tiếp thực tế

• **Anh ơi, mùa rùa biển lên các bãi cát ở Vườn quốc gia Côn Đảo đẻ trứng thường diễn ra từ tháng mấy đến tháng mấy ạ?** — *Excuse me, from which month to which month does the sea turtle nesting season usually take place on Con Dao National Park beaches?*
• **Khi theo kiểm lâm quan sát rùa mẹ đẻ trứng ban đêm, vì sao du khách tuyệt đối không được bật đèn flash điện thoại ạ?** — *When accompanying rangers to observe a mother turtle nesting at night, why must visitors strictly avoid turning on phone flashes?*
• **Buổi sáng khi thả rùa con về biển, du khách được phép làm gì và không nên chạm tay vào rùa con như thế nào ạ?** — *During the morning hatchling release, what are visitors allowed to do, and why should we avoid touching the hatchlings directly?*
• **Em muốn tuân thủ đúng quy định không mang rác thải nhựa ra đảo Hòn Bảy Cạnh thì cần chuẩn bị bình nước cá nhân ra sao ạ?** — *To follow the zero-plastic rule on Bay Canh Island properly, how should I prepare my reusable water bottle?*

## Vận dụng vào kịch bản luyện nói AI

Bạn hãy vận dụng ngay nhóm từ vựng về bảo tồn biển, kiểm lâm, mùa sinh sản và quy tắc không dùng đèn flash vào kịch bản luyện nói AI **Trao đổi với nhân viên bảo tồn về bảo vệ rùa biển Côn Đảo** (trình độ B1).

---

*Ảnh: [Tycho](https://commons.wikimedia.org/wiki/File:C%C3%B4n_%C4%90%E1%BA%A3o_National_Park.jpg) · [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).*',
    '## Cultural Origins and Context

Alongside its profound historical heritage, the Con Dao Archipelago shelters one of Vietnam''s richest intact marine-and-island ecosystems, weaving together coral reefs, seagrass meadows, and coastal mangroves across sixteen islands. Established as **Con Dao National Park** in 1993, the reserve was designated **Vietnam’s first island-marine Ramsar Site** of international importance in 2013.

Unlike centuries-old folk festivals, Con Dao''s sea turtle stewardship represents a **contemporary ecological ethic and community responsibility** built steadily over three decades by park rangers, marine biologists, volunteers, and island residents. Today, Con Dao''s protected beaches safeguard the vast majority of nesting **green sea turtles (rua xanh / vich**, *Chelonia mydas*) anywhere in Vietnam.

## Distinct Local Characteristics

Each year—primarily between **April and October**, peaking during the summer months—female green turtles swim back to quiet sandy coves inside Con Dao National Park, most famously Cat Lon Beach on **Bay Canh Island**, along with Hon Cau, Hon Tai, and Hon Tre Lon. Guided by rising night tides, a nesting mother crawls ashore, digs a deep chamber in dry sand, lays roughly 80 to over 100 eggs, covers the nest carefully, and returns to the sea.

To prevent king tides or natural predators from destroying vulnerable clutches, rangers patrol through the night, tag nesting mothers for long-term research, and gently relocate endangered low-beach nests into temperature-monitored **semi-natural sand hatcheries**. After 45 to 60 days of incubation, tiny **hatchlings (rua con)** emerge and scramble into the dawn surf to begin their oceanic journey.

## Real-Life Experiences in Con Dao

Visitors wishing to witness sea turtle conservation must **register in advance for strictly capacity-limited ecotourism permits** through Con Dao National Park headquarters and be accompanied by station rangers on islands such as Bay Canh. On mornings when a hatchery clutch emerges, small supervised groups watch palm-sized hatchlings crawl determinedly down the wet sand into gentle waves.

Back in Con Son Town on the main island, learners see environmental consciousness woven into everyday island routines—from campaigns reducing single-use plastic bags at Con Dao Market to plastic-free policies on ranger-managed islands.

## Communication Etiquette and Addressing

Nesting sea turtles are extraordinarily sensitive to artificial light, vibration, and noise; a single beam of white light or camera flash can startle a female into abandoning her nesting attempt immediately. Guests accompanying rangers must obey every instruction without exception: **remain completely silent, stay behind the turtle at the ranger-specified distance, switch off all white flashlights and phone/camera flashes**, and rely solely on the ranger''s dim red conservation light.

During morning hatchling releases, **never pick up hatchlings with bare hands for selfies or drop them directly into deep water**—crawling naturally across the beach imprints geomagnetic cues essential for females to navigate back decades later. Finally, carry zero single-use plastics onto national-park islands.

## Practical Conversational Sentences

• **Anh ơi, mùa rùa biển lên các bãi cát ở Vườn quốc gia Côn Đảo đẻ trứng thường diễn ra từ tháng mấy đến tháng mấy ạ?** — *Excuse me, from which month to which month does the sea turtle nesting season usually take place on Con Dao National Park beaches?*
• **Khi theo kiểm lâm quan sát rùa mẹ đẻ trứng ban đêm, vì sao du khách tuyệt đối không được bật đèn flash điện thoại ạ?** — *When accompanying rangers to observe a mother turtle nesting at night, why must visitors strictly avoid turning on phone flashes?*
• **Buổi sáng khi thả rùa con về biển, du khách được phép làm gì và không nên chạm tay vào rùa con như thế nào ạ?** — *During the morning hatchling release, what are visitors allowed to do, and why should we avoid touching the hatchlings directly?*
• **Em muốn tuân thủ đúng quy định không mang rác thải nhựa ra đảo Hòn Bảy Cạnh thì cần chuẩn bị bình nước cá nhân ra sao ạ?** — *To follow the zero-plastic rule on Bay Canh Island properly, how should I prepare my reusable water bottle?*

## Practice with the AI Roleplay Scenario

Practice discussing marine conservation and responsible visitor conduct at B1 level in the AI roleplay scenario **Speaking with a Conservation Ranger About Protecting Con Dao Sea Turtles**, covering nesting seasons, flash-free night rules, hatchling releases, and plastic-free island guidelines.

---

*Image: [Tycho](https://commons.wikimedia.org/wiki/File:C%C3%B4n_%C4%90%E1%BA%A3o_National_Park.jpg) · [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).*',
    'daily-life',
    'Đời sống thường nhật',
    'Miền Nam',
    'Côn Đảo',
    'con-dao',
    'Ban biên tập HolaVietnamese',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Nhóm biên soạn Văn hóa & Ngôn ngữ',
    'Culture & Language Editorial Team',
    '9 phút đọc',
    '9 phút đọc',
    '9 min read',
    'https://upload.wikimedia.org/wikipedia/commons/thumb/3/3d/C%C3%B4n_%C4%90%E1%BA%A3o_National_Park.jpg/1280px-C%C3%B4n_%C4%90%E1%BA%A3o_National_Park.jpg',
    'B1',
    'nature',
    'PUBLISHED',
    0,
    0,
    CURRENT_TIMESTAMP(6),
    '[{"word":"Vườn quốc gia Côn Đảo","pronunciation":"","meaning":"Con Dao National Park","context":"Khu bảo tồn rừng và biển đảo nổi tiếng, khu Ramsar biển đầu tiên của Việt Nam."},{"word":"rùa xanh (vích)","pronunciation":"","meaning":"green sea turtle (Chelonia mydas)","context":"Loài rùa biển quý hiếm về đẻ trứng nhiều nhất tại các đảo nhỏ thuộc Côn Đảo."},{"word":"đảo Hòn Bảy Cạnh","pronunciation":"","meaning":"Bay Canh Island sanctuary","context":"Hòn đảo có bãi Cát Lớn là điểm rùa biển lên làm ổ đẻ trứng lớn nhất Côn Đảo."},{"word":"nhân viên kiểm lâm / bảo tồn","pronunciation":"","meaning":"park ranger / conservation officer","context":"Người trực đêm tuần tra bãi đẻ, cứu hộ ổ trứng và hướng dẫn du khách."},{"word":"mùa sinh sản (tháng 4 – tháng 10)","pronunciation":"","meaning":"nesting season (April to October)","context":"Khoảng thời gian rùa mẹ theo thủy triều ban đêm lên bãi cát đào ổ đẻ trứng."},{"word":"hồ ấp trứng bán tự nhiên","pronunciation":"","meaning":"semi-natural sand hatchery","context":"Khu cát bảo vệ an toàn giúp trứng rùa nở thuận lợi tránh ngập triều cường."},{"word":"thả rùa con về biển","pronunciation":"","meaning":"releasing sea turtle hatchlings to the ocean","context":"Hoạt động sáng sớm dưới sự giám sát nghiêm ngặt để rùa con tự bò xuống sóng."},{"word":"tắt đèn flash / giữ im lặng","pronunciation":"","meaning":"turn off camera flash / keep silent","context":"Hai quy tắc bắt buộc ban đêm để không làm rùa mẹ hoảng sợ bỏ ổ."},{"word":"không rác thải nhựa dùng một lần","pronunciation":"","meaning":"zero single-use plastic waste","context":"Quy định bảo vệ thảm cỏ biển, rạn san hô và môi trường sống của rùa biển."},{"word":"giấy phép tham quan sinh thái","pronunciation":"","meaning":"regulated ecotourism visitor permit","context":"Thủ tục đăng ký giới hạn số khách tại Ban quản lý Vườn quốc gia Côn Đảo."}]',
    '["van-hoa-tri-an-di-tich-con-dao"]'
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
