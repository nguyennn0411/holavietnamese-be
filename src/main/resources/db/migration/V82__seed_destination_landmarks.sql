-- Seed 45 verified destination landmarks (3 per destination, idempotent)

-- ha-noi/ho-hoan-kiem | Source: https://commons.wikimedia.org/wiki/File:Turtle_Tower_c2006.jpg | License: Public domain | Author: "Lilli Ann"
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'ho-hoan-kiem', 'Hồ Hoàn Kiếm', 'Hoan Kiem Lake', 'Hồ Hoàn Kiếm nằm ngay trung tâm thủ đô Hà Nội, gắn liền với truyền thuyết vua Lê Thái Tổ trả gươm báu cho Rùa Thần. Nổi bật giữa mặt hồ xanh yên ả là Tháp Rùa cổ kính cùng cầu Thê Húc sơn son dẫn vào đền Ngọc Sơn. Đây là không gian sinh hoạt văn hóa quen thuộc của người dân và điểm dừng chân không thể bỏ qua của du khách.', 'Hoan Kiem Lake sits in the heart of Hanoi and is closely linked to the legend of Emperor Le Thai To returning a sacred sword to the Golden Turtle. Turtle Tower rises from the calm green water, while the red-painted The Huc Bridge leads to Ngoc Son Temple. It is a cherished gathering place for locals and an essential stop for visitors.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/e/e0/Turtle_Tower_c2006.jpg/1280px-Turtle_Tower_c2006.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', NULL, 1
FROM destinations d
WHERE d.slug = 'ha-noi'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'ho-hoan-kiem'
  );

-- ha-noi/van-mieu-quoc-tu-giam | Source: https://commons.wikimedia.org/wiki/File:Constellation_of_Literature_pavilion_-_Temple_of_Literature,_Hanoi_-_DSC04693.JPG | License: CC0 | Author: Daderot
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'van-mieu-quoc-tu-giam', 'Văn Miếu – Quốc Tử Giám', 'Temple of Literature', 'Văn Miếu – Quốc Tử Giám là quần thể di tích lịch sử và văn hóa tiêu biểu của Hà Nội, được xây dựng từ thế kỷ 11 để thờ Khổng Tử và trở thành trường đại học đầu tiên của Việt Nam. Khuôn viên nổi bật với Khuê Văn Các, giếng Thiên Quang và hệ thống bia tiến sĩ bằng đá ghi danh các bậc hiền tài qua nhiều triều đại.', 'The Temple of Literature is a landmark historical and cultural complex in Hanoi, founded in the 11th century to honor Confucius and soon serving as Vietnam’s first national university. Its tranquil courtyards feature the Khue Van Pavilion, Thien Quang Well, and rows of stone stelae inscribed with the names of doctoral laureates across dynasties.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/4/43/Constellation_of_Literature_pavilion_-_Temple_of_Literature%2C_Hanoi_-_DSC04693.JPG/1280px-Constellation_of_Literature_pavilion_-_Temple_of_Literature%2C_Hanoi_-_DSC04693.JPG?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', NULL, 2
FROM destinations d
WHERE d.slug = 'ha-noi'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'van-mieu-quoc-tu-giam'
  );

-- ha-noi/pho-co-ha-noi | Source: https://commons.wikimedia.org/wiki/File:Hanoi_old_quarter_(7354080248).jpg | License: CC BY 2.0 | Author: Francisco Anzola
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'pho-co-ha-noi', 'Phố cổ Hà Nội', 'Hanoi Old Quarter', 'Phố cổ Hà Nội lưu giữ dấu ấn đô thị thương mại lâu đời với mạng lưới 36 phố phường mang tên các mặt hàng truyền thống như Hàng Bạc, Hàng Đào hay Hàng Mã. Những ngôi nhà ống mái ngói, con ngõ nhỏ nhộn nhịp cùng ẩm thực đường phố phong phú tạo nên nhịp sống đặc trưng, giao hòa giữa nét hoài cổ và sự năng động hiện đại.', 'Hanoi’s Old Quarter preserves the heritage of an ancient trading district organized into 36 guild streets named after traditional crafts and wares such as Hang Bac, Hang Dao, and Hang Ma. Narrow tube houses, lively alleys, and rich street food culture create a vibrant atmosphere where centuries-old character meets modern urban energy.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/c/c7/Hanoi_old_quarter_%287354080248%29.jpg/1280px-Hanoi_old_quarter_%287354080248%29.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'Francisco Anzola (CC BY 2.0)', 3
FROM destinations d
WHERE d.slug = 'ha-noi'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'pho-co-ha-noi'
  );

-- vinh-ha-long/hang-sung-sot | Source: https://commons.wikimedia.org/wiki/File:Sung_Sot_Cave,_Ha_Long_Bay,_Vietnam,_20240128_1549_3836.jpg | License: CC BY 4.0 | Author: Jakub Hałun
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'hang-sung-sot', 'Hang Sửng Sốt', 'Sung Sot Cave', 'Hang Sửng Sốt nằm trên đảo Bồ Hòn, là một trong những hang động rộng lớn và ấn tượng bậc nhất tại vịnh Hạ Long. Hang gồm hai ngăn chính nối tiếp nhau với vòm trần cao và hệ thống nhũ đá, măng đá muôn hình vạn trạng được thiên nhiên kiến tạo qua hàng triệu năm. Lối đi bậc đá uốn lượn giúp du khách chiêm ngưỡng trọn vẹn vẻ đẹp kỳ ảo bên trong.', 'Located on Bo Hon Island, Sung Sot Cave is one of the largest and most striking limestone caves in Ha Long Bay. Its two vast chambers soar with high ceilings adorned by intricate stalactites and stalagmites formed over millions of years. A winding stone walkway lets visitors take in the dramatic rock formations and illuminated caverns.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/1/10/Sung_Sot_Cave%2C_Ha_Long_Bay%2C_Vietnam%2C_20240128_1549_3836.jpg/1280px-Sung_Sot_Cave%2C_Ha_Long_Bay%2C_Vietnam%2C_20240128_1549_3836.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'Jakub Hałun (CC BY 4.0)', 1
FROM destinations d
WHERE d.slug = 'vinh-ha-long'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'hang-sung-sot'
  );

-- vinh-ha-long/dao-ti-top | Source: https://commons.wikimedia.org/wiki/File:Halong_Bay_Titov_island.jpg | License: CC BY 4.0 | Author: Andre Hospers
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'dao-ti-top', 'Đảo Ti Tốp', 'Ti Top Island', 'Đảo Ti Tốp là điểm dừng chân nổi tiếng giữa vịnh Hạ Long, sở hữu bãi cát trắng hình vầng trăng khuyết ôm lấy làn nước biển trong xanh. Du khách có thể tắm biển thư giãn hoặc men theo bậc đá lên đỉnh núi để ngắm toàn cảnh hàng trăm hòn đảo đá vôi trùng điệp. Khung cảnh hài hòa giữa núi và biển khiến nơi đây luôn thu hút đông đảo người ghé thăm.', 'Ti Top Island is a popular stop in Ha Long Bay, known for its crescent-shaped white sand beach and clear emerald water. Visitors can swim along the sheltered shore or climb the stone steps to the hilltop pavilion for sweeping panoramic views of surrounding limestone karsts. Its blend of beach and viewpoint makes it a highlight of any bay cruise.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/8/82/Halong_Bay_Titov_island.jpg/1280px-Halong_Bay_Titov_island.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'Andre Hospers (CC BY 4.0)', 2
FROM destinations d
WHERE d.slug = 'vinh-ha-long'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'dao-ti-top'
  );

-- vinh-ha-long/hon-trong-mai | Source: https://commons.wikimedia.org/wiki/File:Ha_Long_bay_The_Kissing_Rocks.jpg | License: CC BY-SA 3.0 | Author: Nguyễn Thanh Quang
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'hon-trong-mai', 'Hòn Trống Mái', 'Fighting Cocks Islet', 'Hòn Trống Mái là biểu tượng thiên nhiên quen thuộc của vịnh Hạ Long, gồm hai khối đá vôi cao lớn đứng đối diện nhau giữa mặt biển như đôi gà đang âu yếm. Hình dáng độc đáo cùng thế đứng chênh vênh nhưng bền vững qua thời gian tạo nên sức hút đặc biệt. Đây là góc chụp ảnh tiêu biểu mà nhiều du khách mong chờ khi du ngoạn trên vịnh.', 'Fighting Cocks Islet is an iconic natural symbol of Ha Long Bay, formed by two tall limestone pillars facing each other on the water like a pair of roosters. Their distinctive silhouettes and seemingly delicate balance have endured through centuries of tides and wind, making the islet one of the bay’s most photographed landmarks.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/5/5f/Ha_Long_bay_The_Kissing_Rocks.jpg/1280px-Ha_Long_bay_The_Kissing_Rocks.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'Nguyễn Thanh Quang (CC BY-SA 3.0)', 3
FROM destinations d
WHERE d.slug = 'vinh-ha-long'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'hon-trong-mai'
  );

-- ninh-binh/trang-an | Source: https://commons.wikimedia.org/wiki/File:Trang_An_Landscape_Complex,_Ninh_Binh_Province,_Vietnam,_20240202_1456_5313.jpg | License: CC BY 4.0 | Author: Jakub Hałun
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'trang-an', 'Tràng An', 'Trang An Landscape Complex', 'Quần thể danh thắng Tràng An tại Ninh Bình nổi tiếng với hệ thống núi đá vôi trùng điệp, thung lũng ngập nước và mạng lưới hang động xuyên thủy kỳ thú. Ngồi thuyền nan xuôi dòng nước trong vắt, du khách lần lượt đi qua nhiều hang động tự nhiên cùng các đền, phủ cổ kính ẩn mình bên sườn núi. Cảnh quan sơn thủy hữu tình nơi đây đã được UNESCO công nhận là Di sản Thế giới.', 'The Trang An Landscape Complex in Ninh Binh is renowned for its towering limestone karsts, flooded valleys, and interconnected water caves. Drifting by sampan along clear emerald waterways, visitors pass through natural tunnels and past ancient temples nestled against forested cliffs. This harmonious blend of nature and heritage is recognized as a UNESCO World Heritage Site.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/0/0b/Trang_An_Landscape_Complex%2C_Ninh_Binh_Province%2C_Vietnam%2C_20240202_1456_5313.jpg/1280px-Trang_An_Landscape_Complex%2C_Ninh_Binh_Province%2C_Vietnam%2C_20240202_1456_5313.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'Jakub Hałun (CC BY 4.0)', 1
FROM destinations d
WHERE d.slug = 'ninh-binh'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'trang-an'
  );

-- ninh-binh/co-do-hoa-lu | Source: https://commons.wikimedia.org/wiki/File:Temple_of_Emperor_Le_Dai_Hanh,_Hoa_L%C6%B0,_Ninh_B%C3%ACnh,_Vietnam,_20240203_1527_5706.jpg | License: CC BY 4.0 | Author: Jakub Hałun
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'co-do-hoa-lu', 'Cố đô Hoa Lư', 'Hoa Lu Ancient Capital', 'Cố đô Hoa Lư từng là kinh đô của nhà nước Đại Cồ Việt trong thế kỷ 10 dưới hai triều đại Đinh và Tiền Lê. Được bao bọc bởi những dãy núi đá vôi như bức tường thành tự nhiên, khu di tích ngày nay còn lưu giữ đền thờ vua Đinh Tiên Hoàng và vua Lê Đại Hành với kiến trúc gỗ chạm khắc tinh xảo, mang đậm giá trị lịch sử dân tộc.', 'Hoa Lu served as the capital of Dai Co Viet in the 10th century under the Dinh and Early Le dynasties. Surrounded by steep limestone mountains that acted as natural fortifications, the historic site today preserves the temples dedicated to Emperors Dinh Tien Hoang and Le Dai Hanh, showcasing fine wooden carvings and enduring historical significance.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/8/89/Temple_of_Emperor_Le_Dai_Hanh%2C_Hoa_L%C6%B0%2C_Ninh_B%C3%ACnh%2C_Vietnam%2C_20240203_1527_5706.jpg/1280px-Temple_of_Emperor_Le_Dai_Hanh%2C_Hoa_L%C6%B0%2C_Ninh_B%C3%ACnh%2C_Vietnam%2C_20240203_1527_5706.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'Jakub Hałun (CC BY 4.0)', 2
FROM destinations d
WHERE d.slug = 'ninh-binh'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'co-do-hoa-lu'
  );

-- ninh-binh/tam-coc-bich-dong | Source: https://commons.wikimedia.org/wiki/File:Tam_Coc_Ninh_Binh_(58150).jpg | License: CC BY 4.0 | Author: Andre Hospers
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'tam-coc-bich-dong', 'Tam Cốc – Bích Động', 'Tam Coc – Bich Dong', 'Tam Cốc – Bích Động gây ấn tượng với dòng sông Ngô Đồng uốn lượn qua những cánh đồng lúa bát ngát và ba hang động tự nhiên xuyên qua lòng núi đá vôi. Cách đó không xa là chùa Bích Động cổ kính tựa lưng vào sườn núi, gồm ba ngôi chùa xếp tầng theo địa hình. Vào mùa lúa chín, cả vùng thung lũng khoác lên sắc vàng rực rỡ đầy cuốn hút.', 'Tam Coc – Bich Dong captivates visitors with the Ngo Dong River winding through lush rice paddies and three natural limestone caves carved by water. Nearby, Bich Dong Pagoda clings to the mountainside in three ascending tiers. During the harvest season, the valley glows with golden rice fields framed by dramatic karst peaks.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/9/94/Tam_Coc_Ninh_Binh_%2858150%29.jpg/1280px-Tam_Coc_Ninh_Binh_%2858150%29.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'Andre Hospers (CC BY 4.0)', 3
FROM destinations d
WHERE d.slug = 'ninh-binh'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'tam-coc-bich-dong'
  );

-- sa-pa/fansipan | Source: https://commons.wikimedia.org/wiki/File:Fansipan_summit_pyramid_monument_sunset_sea_of_clouds_Sa_Pa_Vietnam.jpg | License: CC BY-SA 4.0 | Author: Vivu Vietnam
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'fansipan', 'Fansipan', 'Fansipan', 'Fansipan là đỉnh núi cao nhất Việt Nam và khu vực Đông Dương, nằm trong dãy Hoàng Liên Sơn hùng vĩ thuộc thị xã Sa Pa. Hành trình chinh phục đỉnh núi bằng đường bộ hoặc cáp treo đưa du khách băng qua rừng nguyên sinh, biển mây bồng bềnh và không khí se lạnh quanh năm. Trên khu vực đỉnh là quần thể công trình tâm linh hòa quyện giữa thiên nhiên bao la.', 'Fansipan is the highest peak in Vietnam and Indochina, rising within the Hoang Lien Son mountain range near Sa Pa. Whether reached by trekking or cable car, the ascent carries visitors above primeval forests and drifting seas of clouds in crisp highland air. Near the summit, architectural landmarks and shrines overlook vast mountain panoramas.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/b/b8/Fansipan_summit_pyramid_monument_sunset_sea_of_clouds_Sa_Pa_Vietnam.jpg/1280px-Fansipan_summit_pyramid_monument_sunset_sea_of_clouds_Sa_Pa_Vietnam.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'Vivu Vietnam (CC BY-SA 4.0)', 1
FROM destinations d
WHERE d.slug = 'sa-pa'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'fansipan'
  );

-- sa-pa/ban-cat-cat | Source: https://commons.wikimedia.org/wiki/File:Cat_Cat_Waterfalls,_Sa_Pa,_Vietnam,_20240126_1236_3645.jpg | License: CC BY 4.0 | Author: Jakub Hałun
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'ban-cat-cat', 'Bản Cát Cát', 'Cat Cat Village', 'Bản Cát Cát nằm dưới chân dãy Hoàng Liên Sơn, là ngôi làng lâu đời của đồng bào người H’Mông gần trung tâm Sa Pa. Bản nổi bật với những ngôi nhà gỗ truyền thống, con đường lát đá quanh co, ruộng bậc thang và dòng suối chảy qua thác nước nhỏ. Du khách đến đây có thể tìm hiểu nghề dệt lanh, nhuộm chàm và nhịp sống vùng cao mộc mạc.', 'Cat Cat Village lies at the foot of the Hoang Lien Son range and is a longstanding H’Mong community near Sa Pa town. The village features traditional wooden houses, winding stone paths, terraced hillsides, and a stream tumbling over a scenic waterfall. Visitors can observe indigo dyeing, linen weaving, and everyday highland culture.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/c/cb/Cat_Cat_Waterfalls%2C_Sa_Pa%2C_Vietnam%2C_20240126_1236_3645.jpg/1280px-Cat_Cat_Waterfalls%2C_Sa_Pa%2C_Vietnam%2C_20240126_1236_3645.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'Jakub Hałun (CC BY 4.0)', 2
FROM destinations d
WHERE d.slug = 'sa-pa'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'ban-cat-cat'
  );

-- sa-pa/nha-tho-da-sa-pa | Source: https://commons.wikimedia.org/wiki/File:Nh%C3%A0_th%E1%BB%9D_%C4%91%C3%A1_Sa_Pa.jpg | License: CC BY-SA 3.0 | Author: Bùi Thụy Đào Nguyên
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'nha-tho-da-sa-pa', 'Nhà thờ đá Sa Pa', 'Sa Pa Stone Church', 'Nhà thờ đá Sa Pa tọa lạc ngay khu vực quảng trường trung tâm, là công trình kiến trúc cổ mang phong cách Gothic do người Pháp xây dựng vào đầu thế kỷ 20. Toàn bộ nhà thờ được ghép từ đá đẽo với tháp chuông cao và những ô cửa vòm tinh tế. Giữa màn sương núi đặc trưng của Sa Pa, công trình trở thành điểm nhấn quen thuộc và địa điểm check-in nổi tiếng.', 'Sa Pa Stone Church stands on the town’s central square and is a Gothic-style landmark built by the French in the early 20th century. Constructed from hewn stone with a tall bell tower and pointed arched windows, the church emerges evocatively through Sa Pa’s highland mist and serves as a focal point of local community life.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/f/f4/Nh%C3%A0_th%E1%BB%9D_%C4%91%C3%A1_Sa_Pa.jpg/1280px-Nh%C3%A0_th%E1%BB%9D_%C4%91%C3%A1_Sa_Pa.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'Bùi Thụy Đào Nguyên (CC BY-SA 3.0)', 3
FROM destinations d
WHERE d.slug = 'sa-pa'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'nha-tho-da-sa-pa'
  );

-- ha-giang/deo-ma-pi-leng | Source: https://commons.wikimedia.org/wiki/File:M%C3%A3_P%C3%AD_L%C3%A8ng_by_minhphuc_99kdd.jpg | License: CC0 | Author: minhphuc_99kdd
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'deo-ma-pi-leng', 'Đèo Mã Pí Lèng', 'Ma Pi Leng Pass', 'Đèo Mã Pí Lèng là một trong những cung đường đèo hiểm trở và ngoạn mục bậc nhất vùng núi phía Bắc, nối liền Đồng Văn với Mèo Vạc trên con đường Hạnh Phúc. Từ đỉnh đèo, du khách có thể phóng tầm mắt xuống hẻm vực Tu Sản sâu thẳm và dòng sông Nho Quế xanh ngọc uốn lượn bên dưới. Khung cảnh hùng vĩ nơi đây để lại ấn tượng khó phai.', 'Ma Pi Leng Pass is one of northern Vietnam’s most dramatic mountain passes, linking Dong Van and Meo Vac along the Happiness Road. From its high viewpoints, travelers look down upon the deep Tu San Canyon and the emerald ribbon of the Nho Que River winding far below. Its sheer limestone cliffs deliver unforgettable highland scenery.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/8/83/M%C3%A3_P%C3%AD_L%C3%A8ng_by_minhphuc_99kdd.jpg/1280px-M%C3%A3_P%C3%AD_L%C3%A8ng_by_minhphuc_99kdd.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', NULL, 1
FROM destinations d
WHERE d.slug = 'ha-giang'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'deo-ma-pi-leng'
  );

-- ha-giang/cao-nguyen-da-dong-van | Source: https://commons.wikimedia.org/wiki/File:SaPhin_HaGiang_Vietnam.JPG | License: Public domain | Author: BacLuong at Vietnamese Wikipedia
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'cao-nguyen-da-dong-van', 'Cao nguyên đá Đồng Văn', 'Dong Van Karst Plateau', 'Cao nguyên đá Đồng Văn trải rộng qua bốn huyện vùng cao của tỉnh Hà Giang, nổi tiếng với địa hình núi đá tai mèo trùng điệp và giá trị địa chất đặc sắc được UNESCO công nhận là Công viên Địa chất Toàn cầu. Xen giữa những triền đá xám là bản làng dân tộc thiểu số, nương ngô trên hốc đá và sắc hoa tam giác mạch dịu dàng mỗi độ thu về.', 'The Dong Van Karst Plateau spans four highland districts of Ha Giang and is recognized as a UNESCO Global Geopark for its jagged limestone terrain and geological heritage. Amid sweeping grey karst ridges lie ethnic minority villages, rocky cornfields, and delicate buckwheat blossoms that color the valleys each autumn.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/7/79/SaPhin_HaGiang_Vietnam.JPG/1280px-SaPhin_HaGiang_Vietnam.JPG?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', NULL, 2
FROM destinations d
WHERE d.slug = 'ha-giang'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'cao-nguyen-da-dong-van'
  );

-- ha-giang/cot-co-lung-cu | Source: https://commons.wikimedia.org/wiki/File:L%C3%A1_c%E1%BB%9D_Vi%E1%BB%87t_Nam_tr%C3%AAn_%C4%91%E1%BB%89nh_C%E1%BB%99t_c%E1%BB%9D_L%C5%A9ng_C%C3%BA.JPG | License: Public domain | Author: Leminhel at Vietnamese Wikipedia
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'cot-co-lung-cu', 'Cột cờ Lũng Cú', 'Lung Cu Flag Tower', 'Cột cờ Lũng Cú sừng sững trên đỉnh núi Rồng, đánh dấu vùng cực Bắc thiêng liêng của Tổ quốc tại tỉnh Hà Giang. Để lên tới chân cột cờ, du khách chinh phục hàng trăm bậc đá uốn lượn quanh sườn núi và ngắm nhìn bản làng Lô Lô Chải yên bình bên dưới. Lá cờ đỏ sao vàng tung bay giữa gió núi mang lại cảm xúc tự hào sâu sắc cho mỗi người ghé thăm.', 'Lung Cu Flag Tower crowns Dragon Mountain near Vietnam’s northernmost point in Ha Giang province. Reaching the summit involves climbing hundreds of stone steps with sweeping views of terraced valleys and the nearby Lo Lo Chai village. Watching the red-and-gold national flag fly high in the mountain wind is a proud moment for visitors.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/2/20/L%C3%A1_c%E1%BB%9D_Vi%E1%BB%87t_Nam_tr%C3%AAn_%C4%91%E1%BB%89nh_C%E1%BB%99t_c%E1%BB%9D_L%C5%A9ng_C%C3%BA.JPG/1280px-L%C3%A1_c%E1%BB%9D_Vi%E1%BB%87t_Nam_tr%C3%AAn_%C4%91%E1%BB%89nh_C%E1%BB%99t_c%E1%BB%9D_L%C5%A9ng_C%C3%BA.JPG?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', NULL, 3
FROM destinations d
WHERE d.slug = 'ha-giang'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'cot-co-lung-cu'
  );

-- phong-nha-ke-bang/dong-phong-nha | Source: https://commons.wikimedia.org/wiki/File:Phongnhakebang2.jpg | License: Public domain | Author: Genghiskhanviet
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'dong-phong-nha', 'Động Phong Nha', 'Phong Nha Cave', 'Động Phong Nha là hang động nước tiêu biểu thuộc Vườn quốc gia Phong Nha – Kẻ Bàng, nổi tiếng với dòng sông ngầm chảy xuyên qua lòng núi đá vôi. Du khách di chuyển bằng thuyền ngược dòng sông Son để tiến vào cửa hang, chiêm ngưỡng những khối thạch nhũ kỳ vĩ và bãi đá ngầm độc đáo. Không gian mát lạnh và yên tĩnh bên trong tạo nên trải nghiệm khám phá đầy thú vị.', 'Phong Nha Cave is a signature river cave in Phong Nha – Ke Bang National Park, celebrated for the subterranean river flowing beneath its limestone mountains. Visitors travel by boat along the Son River into the cave mouth to admire towering stalactites, sculpted rock chambers, and sandy subterranean banks in cool, tranquil surroundings.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/c/c9/Phongnhakebang2.jpg/1280px-Phongnhakebang2.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', NULL, 1
FROM destinations d
WHERE d.slug = 'phong-nha-ke-bang'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'dong-phong-nha'
  );

-- phong-nha-ke-bang/dong-thien-duong | Source: https://commons.wikimedia.org/wiki/File:Cueva_Para%C3%ADso,_Parque_Nacional_Phong_Nha_-_Ke_Bang,_Vietnam_(41309962172).jpg | License: CC BY 2.0 | Author: Edgardo W. Olivera from Montevideo, Uruguay
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'dong-thien-duong', 'Động Thiên Đường', 'Paradise Cave', 'Động Thiên Đường là hang động khô quy mô lớn nằm sâu trong vùng lõi Vườn quốc gia Phong Nha – Kẻ Bàng. Bên trong hang sở hữu không gian rộng lớn với vô số khối thạch nhũ lung linh nhiều tầng lớp, gợi liên tưởng đến cung điện tự nhiên dưới lòng đất. Hệ thống cầu gỗ dài và ánh sáng bố trí hài hòa giúp du khách dễ dàng tham quan và cảm nhận vẻ đẹp kỳ vĩ.', 'Paradise Cave is a vast dry cave nestled deep within the limestone mountains of Phong Nha – Ke Bang National Park. Its soaring caverns display intricate cascades of stalactites and stalagmites resembling an underground palace. An illuminated wooden walkway guides visitors comfortably through the dramatic formations.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/7/72/Cueva_Para%C3%ADso%2C_Parque_Nacional_Phong_Nha_-_Ke_Bang%2C_Vietnam_%2841309962172%29.jpg/1280px-Cueva_Para%C3%ADso%2C_Parque_Nacional_Phong_Nha_-_Ke_Bang%2C_Vietnam_%2841309962172%29.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'Edgardo W. Olivera from Montevideo, Uruguay (CC BY 2.0)', 2
FROM destinations d
WHERE d.slug = 'phong-nha-ke-bang'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'dong-thien-duong'
  );

-- phong-nha-ke-bang/song-son | Source: https://commons.wikimedia.org/wiki/File:Song_Son_@Quang_Binh.jpg | License: Public domain | Author: BacLuong at Vietnamese Wikipedia
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'song-son', 'Sông Son', 'Son River', 'Sông Son mang sắc nước xanh ngọc đặc trưng, chảy êm đềm qua những dãy núi đá vôi và làng quê trù phú của vùng Phong Nha, Quảng Bình. Đây là tuyến đường thủy quen thuộc đưa du khách từ bến thuyền trung tâm tiến vào khám phá động Phong Nha. Hai bên bờ sông hiện lên khung cảnh bình yên với rặng tre xanh, bãi ngô và nhịp sống giản dị của người dân địa phương.', 'The Son River flows with distinctive emerald water past limestone peaks and peaceful countryside in Phong Nha, Quang Binh. Serving as the scenic boat route to Phong Nha Cave, its banks reveal bamboo groves, riverside fields, and quiet rural life that make the journey as memorable as the cave itself.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/6/6d/Song_Son_%40Quang_Binh.jpg/1280px-Song_Son_%40Quang_Binh.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', NULL, 3
FROM destinations d
WHERE d.slug = 'phong-nha-ke-bang'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'song-son'
  );

-- hue/dai-noi-hue | Source: https://commons.wikimedia.org/wiki/File:Meridian_Gate,_Hue_(I).jpg | License: CC BY 4.0 | Author: This Photo was taken by Supanut Arunoprayote. Feel free to use any of my images, but please mention me as the author and may send me a message. (สามารถใช้ภาพได้อิสระ แต่กรุณาใส่เครดิตผู้ถ่ายและอาจส่งข้อความบอกกล่าวด้วย) Please do not upload an updated image here without consultation with the Author. The author would like to make corrections only at his own source. This ensures that the changes are preserved.Please if you think that any changes should be required, please inform the author.Otherwise you can upload a new image with a new name. Please use one of the templates derivative or extract.
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'dai-noi-hue', 'Đại Nội Huế', 'Imperial City of Hue', 'Đại Nội Huế là trung tâm hành chính và sinh hoạt của triều đại nhà Nguyễn trong hơn một thế kỷ, gồm Hoàng Thành và Tử Cấm Thành được bao bọc bởi hào nước cùng tường thành kiên cố. Quần thể nổi bật với Ngọ Môn uy nghi, Điện Thái Hòa và nhiều cung điện, đền miếu mang kiến trúc cung đình tinh tế. Đây là hạt nhân của Quần thể di tích Cố đô Huế.', 'The Imperial City of Hue served as the political and ceremonial seat of the Nguyen Dynasty for over a century, encompassing the walled Citadel and Forbidden Purple City. Its grand Meridian Gate, Thai Hoa Palace, pavilions, and moated ramparts exemplify Vietnamese royal architecture and form the heart of Hue’s UNESCO-listed monuments.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/a/ab/Meridian_Gate%2C_Hue_%28I%29.jpg/1280px-Meridian_Gate%2C_Hue_%28I%29.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'This Photo was taken by Supanut Arunoprayote. Feel free to use any of my images, but please mention me as the author and may send me a message. (สามารถใช้ภาพได้อิสระ แต่กรุณาใส่เครดิตผู้ถ่ายและอาจส่งข้อความบอกกล่าวด้วย) Please do not upload an updated image here without consultation with the Author. The author would like to make corrections only at his own source. This ensures that the changes are preserved.Please if you think that any changes should be required, please in...', 1
FROM destinations d
WHERE d.slug = 'hue'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'dai-noi-hue'
  );

-- hue/chua-thien-mu | Source: https://commons.wikimedia.org/wiki/File:Ch%C3%B9a_Thi%C3%AAn_M%E1%BB%A5_-_Hu%E1%BA%BF_(2024)_-_img_09.jpg | License: CC BY 4.0 | Author: Chainwit.
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'chua-thien-mu', 'Chùa Thiên Mụ', 'Thien Mu Pagoda', 'Chùa Thiên Mụ tọa lạc trên đồi Hà Khê, soi bóng xuống dòng sông Hương thơ mộng và là một trong những ngôi chùa cổ kính nhất xứ Huế. Biểu tượng nổi bật của chùa là tháp Phước Duyên bảy tầng uy nghiêm hướng ra mặt sông. Không gian thanh tịnh với vườn thông xanh mát và tiếng chuông chùa ngân vang mang đến cảm giác an yên cho du khách.', 'Thien Mu Pagoda perches on Ha Khe Hill overlooking the Perfume River and is one of Hue’s oldest and most revered Buddhist temples. Its seven-story Phuoc Duyen Tower is an enduring symbol of the former imperial capital. Shaded by pine trees and serene gardens, the temple offers peaceful riverside views and spiritual calm.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/2/2c/Ch%C3%B9a_Thi%C3%AAn_M%E1%BB%A5_-_Hu%E1%BA%BF_%282024%29_-_img_09.jpg/1280px-Ch%C3%B9a_Thi%C3%AAn_M%E1%BB%A5_-_Hu%E1%BA%BF_%282024%29_-_img_09.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'Chainwit. (CC BY 4.0)', 2
FROM destinations d
WHERE d.slug = 'hue'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'chua-thien-mu'
  );

-- hue/lang-minh-mang | Source: https://commons.wikimedia.org/wiki/File:L%C4%83ng_Minh_M%E1%BA%A1ng_-_%C4%90i%E1%BB%87n_S%C3%B9ng_%C3%82n_(2024)_-_img_10.jpg | License: CC BY 4.0 | Author: Chainwit.
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'lang-minh-mang', 'Lăng Minh Mạng', 'Tomb of Minh Mang', 'Lăng Minh Mạng là một trong những lăng tẩm tiêu biểu nhất của các vị vua triều Nguyễn, nổi bật với bố cục đối xứng chuẩn mực hòa quyện cùng thiên nhiên sông hồ và đồi thông. Quần thể gồm nhiều công trình như Đại Hồng Môn, Điện Sùng Ân và Minh Lâu sắp xếp dọc theo trục thần đạo uy nghiêm. Kiến trúc trang trọng và cảnh quan tĩnh lặng tạo nên vẻ đẹp sâu lắng.', 'The Tomb of Minh Mang is among the most harmonious royal mausoleums of the Nguyen Dynasty, famed for its symmetrical layout set amid lotus ponds and pine-covered hills. Pavilions, courtyards, and bridges—including Sung An Temple and Minh Lau Pavilion—align along a central ceremonial axis, blending solemn architecture with tranquil scenery.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/5/56/L%C4%83ng_Minh_M%E1%BA%A1ng_-_%C4%90i%E1%BB%87n_S%C3%B9ng_%C3%82n_%282024%29_-_img_10.jpg/1280px-L%C4%83ng_Minh_M%E1%BA%A1ng_-_%C4%90i%E1%BB%87n_S%C3%B9ng_%C3%82n_%282024%29_-_img_10.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'Chainwit. (CC BY 4.0)', 3
FROM destinations d
WHERE d.slug = 'hue'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'lang-minh-mang'
  );

-- da-nang/cau-rong | Source: https://commons.wikimedia.org/wiki/File:C%E1%BA%A7u_R%E1%BB%93ng_-_%C4%90%C3%A0_N%E1%BA%B5ng.png | License: Public domain | Author: Cuong Tran
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'cau-rong', 'Cầu Rồng', 'Dragon Bridge', 'Cầu Rồng bắc qua sông Hàn là công trình kiến trúc hiện đại mang tính biểu tượng của thành phố Đà Nẵng, được thiết kế theo hình dáng con rồng vươn mình hướng ra biển Đông. Vào buổi tối, hệ thống đèn LED rực rỡ làm nổi bật đường nét uốn lượn trên mặt sông. Đặc biệt vào các tối cuối tuần, cầu còn trình diễn phun lửa và phun nước thu hút đông đảo du khách.', 'Spanning the Han River, Dragon Bridge is a modern architectural icon of Da Nang, shaped like a golden dragon surging toward the sea. At night, vibrant LED lighting illuminates its curving steel frame above the water. On weekend evenings, the dragon’s head puts on a lively fire-and-water show that draws crowds along the riverfront.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/9/92/C%E1%BA%A7u_R%E1%BB%93ng_-_%C4%90%C3%A0_N%E1%BA%B5ng.png/1280px-C%E1%BA%A7u_R%E1%BB%93ng_-_%C4%90%C3%A0_N%E1%BA%B5ng.png?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', NULL, 1
FROM destinations d
WHERE d.slug = 'da-nang'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'cau-rong'
  );

-- da-nang/ban-dao-son-tra | Source: https://commons.wikimedia.org/wiki/File:Ho%C3%A0ng_Sa_Road,_Son_Tra_Peninsula.jpg | License: CC BY-SA 4.0 | Author: Christophe95
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'ban-dao-son-tra', 'Bán đảo Sơn Trà', 'Son Tra Peninsula', 'Bán đảo Sơn Trà vươn ra biển như bức bình phong xanh mát che chở cho thành phố Đà Nẵng, nổi tiếng với rừng nguyên sinh phong phú và những cung đường ven biển uốn lượn tuyệt đẹp. Nơi đây có chùa Linh Ứng với tượng Phật Quan Thế Âm cao lớn cùng nhiều bãi biển hoang sơ và điểm ngắm cảnh ngoạn mục. Không khí trong lành khiến Sơn Trà trở thành điểm dã ngoại lý tưởng.', 'Son Tra Peninsula juts into the sea as a lush green sanctuary overlooking Da Nang, prized for its coastal forest, winding scenic roads, and sweeping ocean vistas. Highlights include Linh Ung Pagoda with its towering Lady Buddha statue, quiet coves, and rich wildlife. Its fresh sea breeze makes it a favorite escape from the city.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/4/41/Ho%C3%A0ng_Sa_Road%2C_Son_Tra_Peninsula.jpg/1280px-Ho%C3%A0ng_Sa_Road%2C_Son_Tra_Peninsula.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'Christophe95 (CC BY-SA 4.0)', 2
FROM destinations d
WHERE d.slug = 'da-nang'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'ban-dao-son-tra'
  );

-- da-nang/ngu-hanh-son | Source: https://commons.wikimedia.org/wiki/File:Buddhist_temple_complex_on_the_Thuy_Son,_Da_Nang_Marble_Mountains_(2024)_-_img_01.jpg | License: CC BY 4.0 | Author: Chainwit.
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'ngu-hanh-son', 'Ngũ Hành Sơn', 'Marble Mountains', 'Ngũ Hành Sơn là cụm năm ngọn núi đá vôi và đá cẩm thạch nằm gần bờ biển Đà Nẵng, được đặt tên theo ngũ hành Kim, Mộc, Thủy, Hỏa, Thổ. Trong đó, ngọn Thủy Sơn rộng lớn nhất với nhiều hang động huyền bí, chùa cổ và đài vọng cảnh nhìn ra biển cùng thành phố. Dưới chân núi còn có làng nghề điêu khắc đá Non Nước lâu đời.', 'The Marble Mountains are a cluster of five limestone and marble hills near Da Nang’s coast, named after the five elements: Metal, Wood, Water, Fire, and Earth. Thuy Son, the largest peak, features atmospheric caves, ancient pagodas, and viewpoints overlooking the sea, while the Non Nuoc stone-carving village thrives at its base.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/1/13/Buddhist_temple_complex_on_the_Thuy_Son%2C_Da_Nang_Marble_Mountains_%282024%29_-_img_01.jpg/1280px-Buddhist_temple_complex_on_the_Thuy_Son%2C_Da_Nang_Marble_Mountains_%282024%29_-_img_01.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'Chainwit. (CC BY 4.0)', 3
FROM destinations d
WHERE d.slug = 'da-nang'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'ngu-hanh-son'
  );

-- hoi-an/chua-cau | Source: https://commons.wikimedia.org/wiki/File:2024-12-20_Japanese_Bridge_in_Hoi_An.jpg | License: CC BY 4.0 | Author: Alexkom000
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'chua-cau', 'Chùa Cầu', 'Japanese Covered Bridge', 'Chùa Cầu nằm bắc qua một nhánh nhỏ của sông Thu Bồn, là công trình kiến trúc độc đáo và biểu tượng lâu đời của phố cổ Hội An. Được xây dựng từ khoảng đầu thế kỷ 17, cây cầu có mái che bằng ngói âm dương, kết cấu gỗ chạm khắc tinh tế và ngôi miếu nhỏ thờ Bắc Đế Trấn Vũ bên trong. Nơi đây thể hiện rõ nét sự giao thoa văn hóa đặc sắc của thương cảng xưa.', 'The Japanese Covered Bridge spans a small canal in Hoi An Ancient Town and stands as its most recognizable landmark. Built around the early 17th century, the wooden bridge features a curved tiled roof, intricate carvings, and a small shrine tucked inside. It reflects the rich multicultural heritage of Hoi An’s historic trading port.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/e/e3/2024-12-20_Japanese_Bridge_in_Hoi_An.jpg/1280px-2024-12-20_Japanese_Bridge_in_Hoi_An.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'Alexkom000 (CC BY 4.0)', 1
FROM destinations d
WHERE d.slug = 'hoi-an'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'chua-cau'
  );

-- hoi-an/pho-co-hoi-an | Source: https://commons.wikimedia.org/wiki/File:2024-12-20_Hoi_An_Old_Town_at_night_3.jpg | License: CC BY 4.0 | Author: Alexkom000
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'pho-co-hoi-an', 'Phố cổ Hội An', 'Hoi An Ancient Town', 'Phố cổ Hội An từng là thương cảng quốc tế sầm uất từ thế kỷ 15 đến thế kỷ 19 và đến nay vẫn bảo tồn nguyên vẹn quần thể kiến trúc đô thị cổ. Những dãy nhà tường vàng mái ngói rêu phong, hội quán, nhà cổ và ánh đèn lồng lung linh mỗi tối tạo nên không gian đầy chất thơ. Du khách có thể thong thả dạo bộ, thưởng thức đặc sản địa phương và cảm nhận nhịp sống êm đềm.', 'Hoi An Ancient Town was a thriving international trading port from the 15th to 19th centuries and remains remarkably well preserved. Yellow-walled shophouses, mossy tiled roofs, assembly halls, and glowing silk lanterns at dusk give the pedestrian streets timeless charm. Visitors enjoy strolling along the riverfront, exploring historic homes, and savoring local cuisine.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/6/68/2024-12-20_Hoi_An_Old_Town_at_night_3.jpg/1280px-2024-12-20_Hoi_An_Old_Town_at_night_3.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'Alexkom000 (CC BY 4.0)', 2
FROM destinations d
WHERE d.slug = 'hoi-an'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'pho-co-hoi-an'
  );

-- hoi-an/lang-rau-tra-que | Source: https://commons.wikimedia.org/wiki/File:Rice_field_near_Tra_Que_Village_(34443893601).jpg | License: CC BY 2.0 | Author: Calmuziclover
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'lang-rau-tra-que', 'Làng rau Trà Quế', 'Tra Que Vegetable Village', 'Làng rau Trà Quế nằm cách trung tâm phố cổ Hội An chỉ vài kilômét, nổi tiếng với nghề trồng rau thơm và rau sạch truyền thống lâu đời. Người dân nơi đây chăm bón ruộng rau bằng rong lấy từ sông đầm tự nhiên, tạo nên hương vị tươi ngon đặc trưng cho ẩm thực Hội An. Ghé thăm làng, du khách có thể đạp xe qua những luống rau xanh mướt và trải nghiệm làm nông dân.', 'Tra Que Vegetable Village lies just a few kilometers from Hoi An Ancient Town and is celebrated for its centuries-old tradition of growing fragrant herbs and organic greens. Farmers enrich the soil with river algae, producing crisp ingredients essential to local dishes. Visitors often cycle through the neat green plots and try hands-on gardening.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/4/46/Rice_field_near_Tra_Que_Village_%2834443893601%29.jpg/1280px-Rice_field_near_Tra_Que_Village_%2834443893601%29.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'Calmuziclover (CC BY 2.0)', 3
FROM destinations d
WHERE d.slug = 'hoi-an'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'lang-rau-tra-que'
  );

-- nha-trang/thap-ba-po-nagar | Source: https://commons.wikimedia.org/wiki/File:Po_Nagar,_Champa_Temple_(26246968821).jpg | License: CC BY 2.0 | Author: katiebordner
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'thap-ba-po-nagar', 'Tháp Bà Po Nagar', 'Po Nagar Cham Towers', 'Tháp Bà Po Nagar tọa lạc trên đồi Cù Lao bên bờ sông Cái tại Nha Trang, là quần thể đền tháp Chăm Pa cổ kính được xây dựng từ khoảng thế kỷ 8 đến thế kỷ 13. Các ngọn tháp bằng gạch nung đỏ sẫm với kỹ thuật xây dựng tinh xảo thờ nữ thần Thiên Y A Na, vị thần bảo hộ của vùng đất. Nơi đây vừa mang giá trị kiến trúc lịch sử vừa là trung tâm tín ngưỡng quan trọng.', 'Po Nagar Cham Towers rise on Cu Lao Hill beside the Cai River in Nha Trang, forming an ancient Champa temple complex built between the 8th and 13th centuries. Crafted from fired red brick with intricate relief carvings, the towers honor Yan Po Nagar, the goddess of the land, and remain an active site of worship and heritage.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/7/77/Po_Nagar%2C_Champa_Temple_%2826246968821%29.jpg/1280px-Po_Nagar%2C_Champa_Temple_%2826246968821%29.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'katiebordner (CC BY 2.0)', 1
FROM destinations d
WHERE d.slug = 'nha-trang'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'thap-ba-po-nagar'
  );

-- nha-trang/hon-chong | Source: https://commons.wikimedia.org/wiki/File:H%C3%B2n_ch%E1%BB%93ng_Nha_Trang_n%C4%83m_2016_(1).jpg | License: Public domain | Author: Phương Huy (thảo luận)
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'hon-chong', 'Hòn Chồng', 'Hon Chong Promontory', 'Hòn Chồng là danh thắng ven biển nổi tiếng ở Nha Trang, gây ấn tượng với quần thể những khối đá lớn xếp chồng lên nhau tự nhiên vươn ra sát mép nước. Tảng đá lớn nhất còn lưu dấu hình bàn tay khổng lồ gắn liền với truyền thuyết dân gian địa phương. Từ bãi đá, du khách có thể ngắm nhìn toàn cảnh vịnh biển xanh biếc và lắng nghe tiếng sóng vỗ rì rào.', 'Hon Chong Promontory is a scenic coastal landmark in Nha Trang known for its dramatic cluster of massive boulders stacked naturally by the sea. A large rock bearing a hand-shaped indentation inspires local folklore. From the promontory, visitors enjoy wide views across Nha Trang Bay and the rhythmic sound of rolling waves.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/9/90/H%C3%B2n_ch%E1%BB%93ng_Nha_Trang_n%C4%83m_2016_%281%29.jpg/1280px-H%C3%B2n_ch%E1%BB%93ng_Nha_Trang_n%C4%83m_2016_%281%29.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', NULL, 2
FROM destinations d
WHERE d.slug = 'nha-trang'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'hon-chong'
  );

-- nha-trang/vinh-nha-trang | Source: https://commons.wikimedia.org/wiki/File:H%C3%B2n_N%E1%BB%99i,_Nha_Trang_Bay,_Vietnam.jpg | License: Public domain | Author: Minh Duc Ly
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'vinh-nha-trang', 'Vịnh Nha Trang', 'Nha Trang Bay', 'Vịnh Nha Trang là một trong những vịnh biển đẹp của Việt Nam, nổi bật với làn nước trong xanh, bờ cát trắng mịn và hệ thống nhiều hòn đảo lớn nhỏ bao quanh. Khí hậu ôn hòa quanh năm tạo điều kiện thuận lợi cho các hoạt động tắm biển, lặn ngắm san hô và du ngoạn bằng tàu giữa các đảo. Vẻ đẹp hài hòa giữa đô thị ven biển và thiên nhiên biển đảo làm nên sức hút riêng.', 'Nha Trang Bay is one of Vietnam’s most scenic coastal bays, celebrated for its clear turquoise water, sweeping sandy shoreline, and scatter of offshore islands. Mild sunny weather year-round invites swimming, snorkeling over coral reefs, and island-hopping boat trips, blending lively seaside city life with natural marine beauty.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/5/55/H%C3%B2n_N%E1%BB%99i%2C_Nha_Trang_Bay%2C_Vietnam.jpg/1280px-H%C3%B2n_N%E1%BB%99i%2C_Nha_Trang_Bay%2C_Vietnam.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', NULL, 3
FROM destinations d
WHERE d.slug = 'nha-trang'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'vinh-nha-trang'
  );

-- da-lat/ho-xuan-huong | Source: https://commons.wikimedia.org/wiki/File:Da_Lat_-_Xuan_Huong_Lake.jpg | License: CC BY 4.0 | Author: P. Hughes
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'ho-xuan-huong', 'Hồ Xuân Hương', 'Xuan Huong Lake', 'Hồ Xuân Hương là hồ nước nhân tạo hình trăng lưỡi liềm nằm ngay trung tâm thành phố Đà Lạt, được bao quanh bởi những hàng thông xanh, vườn hoa và công viên thoáng đãng. Mặt hồ phẳng lặng phản chiếu bầu trời cao nguyên cùng làn sương mỏng vào sáng sớm tạo nên khung cảnh lãng mạn. Đây là nơi dạo bộ, đạp xe và tận hưởng tiết trời mát mẻ quen thuộc của Đà Lạt.', 'Xuan Huong Lake is a crescent-shaped lake at the heart of Da Lat, ringed by pine trees, flowerbeds, and leafy parks. Its calm surface mirrors the highland sky and soft morning mist, creating a romantic focal point for the city. Locals and travelers alike gather along its promenade to stroll, cycle, and enjoy the cool mountain air.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/a/aa/Da_Lat_-_Xuan_Huong_Lake.jpg/1280px-Da_Lat_-_Xuan_Huong_Lake.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'P. Hughes (CC BY 4.0)', 1
FROM destinations d
WHERE d.slug = 'da-lat'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'ho-xuan-huong'
  );

-- da-lat/nha-ga-da-lat | Source: https://commons.wikimedia.org/wiki/File:Dalat_railway_station_(31489402388).jpg | License: CC BY-SA 2.0 | Author: Tran Anh Khoa (zorrotran)
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'nha-ga-da-lat', 'Nhà ga Đà Lạt', 'Da Lat Railway Station', 'Nhà ga Đà Lạt là công trình kiến trúc cổ điển độc đáo được xây dựng vào thập niên 1930, nổi bật với ba chóp mái nhọn mô phỏng đỉnh núi Langbiang và ô cửa kính màu rực rỡ. Ga từng gắn liền với tuyến đường sắt răng cưa hiếm có nối Đà Lạt với Tháp Chàm. Ngày nay, du khách có thể tham quan đầu máy hơi nước cổ và trải nghiệm chuyến tàu ngắn đến Trại Mát.', 'Da Lat Railway Station is a distinctive 1930s Art Deco landmark recognizable by its three pointed roofs inspired by Langbiang Mountain and colorful stained-glass windows. Once part of a rare cog railway descending to Thap Cham, the station today displays a vintage steam locomotive and operates short scenic train rides to Trai Mat.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/6/61/Dalat_railway_station_%2831489402388%29.jpg/1280px-Dalat_railway_station_%2831489402388%29.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'Tran Anh Khoa (zorrotran) (CC BY-SA 2.0)', 2
FROM destinations d
WHERE d.slug = 'da-lat'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'nha-ga-da-lat'
  );

-- da-lat/lang-hoa-van-thanh | Source: https://commons.wikimedia.org/wiki/File:Sleeping_Man_with_Horse_and_Carriage_at_the_Dalat_Flower_Garden.jpg | License: CC BY-SA 2.0 | Author: nerdcoregirl
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'lang-hoa-van-thanh', 'Làng hoa Vạn Thành', 'Van Thanh Flower Village', 'Làng hoa Vạn Thành là một trong những vùng trồng hoa lâu đời và lớn nhất tại Đà Lạt, nằm dọc theo các triền đồi thoai thoải phía tây thành phố. Nhờ khí hậu mát mẻ quanh năm, nơi đây rực rỡ sắc màu của hoa hồng, cúc, đồng tiền, ly và nhiều loài hoa ôn đới trong các nhà kính nối tiếp nhau. Du khách đến tham quan có thể tìm hiểu nghề trồng hoa và ghi lại những khung hình tươi tắn.', 'Van Thanh Flower Village is one of Da Lat’s oldest and largest flower-growing areas, terraced across gentle hills on the western edge of the city. Blessed with a cool highland climate, its greenhouses and gardens burst with roses, chrysanthemums, lilies, and gerberas year-round. Visitors can explore colorful blossoms and learn about local floriculture.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/8/85/Sleeping_Man_with_Horse_and_Carriage_at_the_Dalat_Flower_Garden.jpg/1280px-Sleeping_Man_with_Horse_and_Carriage_at_the_Dalat_Flower_Garden.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'nerdcoregirl (CC BY-SA 2.0)', 3
FROM destinations d
WHERE d.slug = 'da-lat'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'lang-hoa-van-thanh'
  );

-- thanh-pho-ho-chi-minh/cho-ben-thanh | Source: https://commons.wikimedia.org/wiki/File:Produce_in_Ben_Thanh_Market_-_Ho_Chi_Minh_City,_Vietnam_-_DSC01115.JPG | License: CC0 | Author: Daderot
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'cho-ben-thanh', 'Chợ Bến Thành', 'Ben Thanh Market', 'Chợ Bến Thành là biểu tượng thương mại và kiến trúc quen thuộc tại trung tâm Thành phố Hồ Chí Minh, nổi bật với tháp đồng hồ ở cửa Nam mang dấu ấn lịch sử từ đầu thế kỷ 20. Bên trong chợ bày bán phong phú từ vải vóc, đồ thủ công mỹ nghệ, cà phê đến các món ăn đặc sản Nam Bộ. Không khí mua bán nhộn nhịp từ sáng đến đêm phản ánh rõ nét sức sống của Sài Gòn.', 'Ben Thanh Market is a historic commercial landmark in central Ho Chi Minh City, instantly recognizable by its early-20th-century South Gate clock tower. Inside its bustling halls, vendors offer textiles, handicrafts, coffee, and southern Vietnamese street food. Lively from morning through evening, the market captures the everyday energy of Saigon.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/7/72/Produce_in_Ben_Thanh_Market_-_Ho_Chi_Minh_City%2C_Vietnam_-_DSC01115.JPG/1280px-Produce_in_Ben_Thanh_Market_-_Ho_Chi_Minh_City%2C_Vietnam_-_DSC01115.JPG?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', NULL, 1
FROM destinations d
WHERE d.slug = 'thanh-pho-ho-chi-minh'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'cho-ben-thanh'
  );

-- thanh-pho-ho-chi-minh/dinh-doc-lap | Source: https://commons.wikimedia.org/wiki/File:Palacio_de_la_Reunificaci%C3%B3n,_Ciudad_Ho_Chi_Minh,_Vietnam,_2013-08-14,_DD_08.JPG | License: CC BY-SA 3.0 | Author: Diego Delso
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'dinh-doc-lap', 'Dinh Độc Lập', 'Independence Palace', 'Dinh Độc Lập, hay Hội trường Thống Nhất, là công trình lịch sử và kiến trúc hiện đại tiêu biểu nằm giữa khuôn viên rợp bóng cây xanh ở trung tâm Thành phố Hồ Chí Minh. Được thiết kế vào thập niên 1960 với những mảng lam đá thoáng mát và nội thất trang trọng, nơi đây gắn liền với dấu mốc lịch sử ngày 30 tháng 4 năm 1975. Du khách có thể tham quan các phòng họp, hầm chỉ huy và khu trưng bày.', 'Independence Palace, also known as Reunification Palace, is a landmark of mid-century modernist architecture set within leafy grounds in central Ho Chi Minh City. Designed in the 1960s with distinctive stone sunscreens and formal reception halls, it is closely tied to the historic events of April 30, 1975. Visitors can tour its state rooms, rooftop helipad, and underground command bunker.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/e/ed/Palacio_de_la_Reunificaci%C3%B3n%2C_Ciudad_Ho_Chi_Minh%2C_Vietnam%2C_2013-08-14%2C_DD_08.JPG/1280px-Palacio_de_la_Reunificaci%C3%B3n%2C_Ciudad_Ho_Chi_Minh%2C_Vietnam%2C_2013-08-14%2C_DD_08.JPG?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'Diego Delso (CC BY-SA 3.0)', 2
FROM destinations d
WHERE d.slug = 'thanh-pho-ho-chi-minh'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'dinh-doc-lap'
  );

-- thanh-pho-ho-chi-minh/buu-dien-trung-tam-sai-gon | Source: https://commons.wikimedia.org/wiki/File:Saigon_Central_Post_Office-District_1_Ho_Chi_Minh_City-French_Colonial.jpg | License: CC BY 3.0 | Author: Jean-Marie Hullot
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'buu-dien-trung-tam-sai-gon', 'Bưu điện Trung tâm Sài Gòn', 'Saigon Central Post Office', 'Bưu điện Trung tâm Sài Gòn là công trình kiến trúc cổ nổi bật tại Quận 1, được xây dựng vào cuối thế kỷ 19 với sự kết hợp hài hòa giữa phong cách châu Âu và nét trang trí Á Đông. Bên ngoài gây ấn tượng với mặt tiền sơn vàng cùng chiếc đồng hồ lớn, còn bên trong có mái vòm cao rộng, bốt điện thoại gỗ cổ và bản đồ lịch sử. Đây vẫn là bưu điện đang hoạt động và là điểm tham quan yêu thích.', 'Saigon Central Post Office is a grand late-19th-century architectural landmark in District 1, blending European neoclassical design with subtle Asian decorative motifs. Its yellow facade and large entrance clock open into a vaulted hall featuring vintage wooden phone booths and historic wall maps. Still a working post office, it remains a favorite stop for travelers.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/4/4d/Saigon_Central_Post_Office-District_1_Ho_Chi_Minh_City-French_Colonial.jpg/1280px-Saigon_Central_Post_Office-District_1_Ho_Chi_Minh_City-French_Colonial.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'Jean-Marie Hullot (CC BY 3.0)', 3
FROM destinations d
WHERE d.slug = 'thanh-pho-ho-chi-minh'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'buu-dien-trung-tam-sai-gon'
  );

-- can-tho/cho-noi-cai-rang | Source: https://commons.wikimedia.org/wiki/File:Can_Tho,_Vietnam,_Floating_Market.jpg | License: CC BY 4.0 | Author: Vyacheslav Argenberg
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'cho-noi-cai-rang', 'Chợ nổi Cái Răng', 'Cai Rang Floating Market', 'Chợ nổi Cái Răng trên sông Cần Thơ là khu chợ đầu mối nông sản trên sông đặc trưng bậc nhất của vùng Đồng bằng sông Cửu Long. Từ tờ mờ sáng, hàng trăm ghe thuyền chở đầy trái cây, rau củ và hoa quả miền Tây tụ họp tấp nập, treo sản vật lên cây bẹo để chào hàng. Trải nghiệm đi thuyền và thưởng thức bữa sáng ngay trên sông mang lại dấu ấn văn hóa sông nước khó quên.', 'Cai Rang Floating Market on the Can Tho River is the most iconic wholesale river market of the Mekong Delta. From early dawn, hundreds of boats laden with tropical fruit and produce gather along the waterway, hoisting samples on tall bamboo poles to advertise their wares. Cruising among the boats for a floating breakfast offers a vivid glimpse of river life.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/9/9a/Can_Tho%2C_Vietnam%2C_Floating_Market.jpg/1280px-Can_Tho%2C_Vietnam%2C_Floating_Market.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'Vyacheslav Argenberg (CC BY 4.0)', 1
FROM destinations d
WHERE d.slug = 'can-tho'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'cho-noi-cai-rang'
  );

-- can-tho/ben-ninh-kieu | Source: https://commons.wikimedia.org/wiki/File:Cong_vien_Ninh_Kieu-_s%C3%B4ng_C%E1%BA%A7n_th%C6%A1-duong_hai_Ba_trung-_T%C3%A2n_An,_Ninh_Ki%E1%BB%81u,_C%E1%BA%A7n_Th%C6%A1,_Vi%E1%BB%87t_Nam_-_panoramio.jpg | License: CC BY 3.0 | Author: trungydang
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'ben-ninh-kieu', 'Bến Ninh Kiều', 'Ninh Kieu Wharf', 'Bến Ninh Kiều tọa lạc tại ngã ba sông Hậu và sông Cần Thơ, là không gian công viên ven sông thơ mộng và biểu tượng du lịch của thành phố Cần Thơ. Nơi đây có hàng cây xanh mát, cầu đi bộ uốn cong lung linh ánh đèn vào buổi tối và bến tàu đưa khách đi tham quan chợ nổi. Không khí nhộn nhịp cùng cảnh sông nước hữu tình khiến bến luôn thu hút người dân và du khách.', 'Ninh Kieu Wharf sits at the confluence of the Hau and Can Tho rivers and serves as Can Tho’s signature waterfront promenade. Lined with shaded parkland, a brightly lit pedestrian bridge, and piers for river cruises to the floating market, the wharf comes alive in the evening with breezy riverside views and vibrant local activity.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/c/c3/Cong_vien_Ninh_Kieu-_s%C3%B4ng_C%E1%BA%A7n_th%C6%A1-duong_hai_Ba_trung-_T%C3%A2n_An%2C_Ninh_Ki%E1%BB%81u%2C_C%E1%BA%A7n_Th%C6%A1%2C_Vi%E1%BB%87t_Nam_-_panoramio.jpg/1280px-Cong_vien_Ninh_Kieu-_s%C3%B4ng_C%E1%BA%A7n_th%C6%A1-duong_hai_Ba_trung-_T%C3%A2n_An%2C_Ninh_Ki%E1%BB%81u%2C_C%E1%BA%A7n_Th%C6%A1%2C_Vi%E1%BB%87t_Nam_-_panoramio.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'trungydang (CC BY 3.0)', 2
FROM destinations d
WHERE d.slug = 'can-tho'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'ben-ninh-kieu'
  );

-- can-tho/nha-co-binh-thuy | Source: https://commons.wikimedia.org/wiki/File:Nha_co_Binh_Thuy_1.jpg | License: Public domain | Author: Daaé
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'nha-co-binh-thuy', 'Nhà cổ Bình Thủy', 'Binh Thuy Ancient House', 'Nhà cổ Bình Thủy tại Cần Thơ là ngôi nhà gỗ lâu đời của dòng họ Dương, được xây dựng từ cuối thế kỷ 19 và nổi tiếng với sự giao thoa kiến trúc Đông – Tây tinh tế. Mặt tiền mang phong cách Pháp thanh lịch với cầu thang hình cánh cung, trong khi nội thất giữ trọn bố cục thờ tự và nghệ thuật chạm khắc gỗ truyền thống Nam Bộ. Khu vườn xanh mát càng tôn thêm vẻ trang nhã cho ngôi nhà.', 'Binh Thuy Ancient House in Can Tho is a late-19th-century ancestral residence of the Duong family, admired for its graceful fusion of Eastern and Western architecture. Its French-inspired facade and curved twin staircases open into a traditional southern Vietnamese interior rich in carved woodwork and antiques, framed by a lush orchid garden.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/e/e1/Nha_co_Binh_Thuy_1.jpg/1280px-Nha_co_Binh_Thuy_1.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', NULL, 3
FROM destinations d
WHERE d.slug = 'can-tho'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'nha-co-binh-thuy'
  );

-- phu-quoc/lang-chai-ham-ninh | Source: https://commons.wikimedia.org/wiki/File:Ch%E1%BB%A3_H%C3%A0m_Ninh,_Ph%C3%BA_Qu%E1%BB%91c,_Ki%C3%AAn_Giang,_Vi%E1%BB%87t_nam_-_panoramio.jpg | License: CC BY 3.0 | Author: trungydang
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'lang-chai-ham-ninh', 'Làng chài Hàm Ninh', 'Ham Ninh Fishing Village', 'Làng chài Hàm Ninh nằm ở bờ đông đảo Phú Quốc, dưới chân núi Hàm Ninh, vẫn lưu giữ nét mộc mạc bình dị của một cộng đồng ngư dân lâu đời. Nổi bật tại đây là cây cầu gỗ dài vươn ra biển, nơi du khách có thể ngắm bình minh rực rỡ và nhìn những con thuyền đánh cá neo đậu. Làng chài còn nổi tiếng với hải sản tươi ngon, đặc biệt là ghẹ Hàm Ninh.', 'Ham Ninh Fishing Village sits on the eastern coast of Phu Quoc beneath Ham Ninh Mountain, preserving the unhurried charm of a traditional seafaring community. A long wooden pier stretches into shallow turquoise waters, offering memorable sunrise views and glimpses of anchored fishing boats. The village is also celebrated for its fresh seafood, especially steamed flower crab.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/b/b9/Ch%E1%BB%A3_H%C3%A0m_Ninh%2C_Ph%C3%BA_Qu%E1%BB%91c%2C_Ki%C3%AAn_Giang%2C_Vi%E1%BB%87t_nam_-_panoramio.jpg/1280px-Ch%E1%BB%A3_H%C3%A0m_Ninh%2C_Ph%C3%BA_Qu%E1%BB%91c%2C_Ki%C3%AAn_Giang%2C_Vi%E1%BB%87t_nam_-_panoramio.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'trungydang (CC BY 3.0)', 1
FROM destinations d
WHERE d.slug = 'phu-quoc'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'lang-chai-ham-ninh'
  );

-- phu-quoc/bai-sao | Source: https://commons.wikimedia.org/wiki/File:B%C3%A3i_Sao_Beach.jpg | License: CC BY 2.0 | Author: Prince Roy
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'bai-sao', 'Bãi Sao', 'Sao Beach', 'Bãi Sao ở phía nam đảo Phú Quốc được biết đến là một trong những bãi biển đẹp nhất đảo ngọc với dải cát trắng mịn như kem và làn nước xanh trong êm đềm. Bãi biển uốn cong hình lưỡi liềm, được che chắn gió bởi hai dãy núi thoai thoải nên sóng khá dịu nhẹ, rất thích hợp để tắm biển và thư giãn. Hàng dừa xanh nghiêng bóng dọc bờ cát tạo nên khung cảnh nhiệt đới đầy thư thái.', 'Sao Beach on southern Phu Quoc is famed as one of the island’s finest beaches, boasting powdery white sand and calm, crystal-clear turquoise water. Sheltered by gentle headlands along a curving bay, its shallow waves are ideal for swimming and relaxing. Leaning coconut palms along the shore complete the serene tropical setting.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/0/0b/B%C3%A3i_Sao_Beach.jpg/1280px-B%C3%A3i_Sao_Beach.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'Prince Roy (CC BY 2.0)', 2
FROM destinations d
WHERE d.slug = 'phu-quoc'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'bai-sao'
  );

-- phu-quoc/dinh-cau | Source: https://commons.wikimedia.org/wiki/File:Dinh_C%E1%BA%ADu_(37111073673).jpg | License: CC BY 2.0 | Author: Sketyl none
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'dinh-cau', 'Dinh Cậu', 'Dinh Cau Temple', 'Dinh Cậu nằm trên một ghềnh đá tự nhiên nhô ra biển ngay cửa sông Dương Đông, là điểm tín ngưỡng lâu đời gắn liền với đời sống tinh thần của ngư dân Phú Quốc. Ngôi miếu nhỏ có mái ngói đỏ cong vút, đứng cạnh ngọn hải đăng nhìn thẳng ra vùng biển rộng lớn. Vào lúc hoàng hôn, nơi đây trở thành điểm ngắm mặt trời lặn nổi tiếng với sắc trời rực rỡ trên mặt biển.', 'Dinh Cau Temple perches atop a rugged rocky outcrop jutting into the sea at the mouth of the Duong Dong River, serving as a revered spiritual site for Phu Quoc’s fishermen. Its red-tiled shrine stands beside a small lighthouse overlooking the open water. At dusk, the promontory is one of the island’s most beloved spots to watch the sunset.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/9/94/Dinh_C%E1%BA%ADu_%2837111073673%29.jpg/1280px-Dinh_C%E1%BA%ADu_%2837111073673%29.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'Sketyl none (CC BY 2.0)', 3
FROM destinations d
WHERE d.slug = 'phu-quoc'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'dinh-cau'
  );

-- con-dao/nghia-trang-hang-duong | Source: https://commons.wikimedia.org/wiki/File:Ngh%C4%A9a_Trang_H%C3%A0ng_D%C6%B0%C6%A1ng_V%C3%B5_Th%E1%BB%8B_S%C3%A1u_C%C3%B4n_%C4%90%E1%BA%A3o_V%C5%A9ng_T%C3%A0u_(02-09-2014)_-_panoramio_(2).jpg | License: CC BY-SA 3.0 | Author: Lam Tr Th
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'nghia-trang-hang-duong', 'Nghĩa trang Hàng Dương', 'Hang Duong Cemetery', 'Nghĩa trang Hàng Dương là khu di tích lịch sử thiêng liêng tại Côn Đảo, nơi yên nghỉ của hàng nghìn chiến sĩ cách mạng và đồng bào yêu nước đã hy sinh qua nhiều thế hệ. Không gian rộng lớn, trang nghiêm với hàng cây xanh mát, đài tưởng niệm và phần mộ của nhiều anh hùng dân tộc như chị Võ Thị Sáu. Nhiều du khách đến đây dâng hương tưởng niệm trong không khí thành kính.', 'Hang Duong Cemetery is a solemn memorial site on Con Dao Island, the final resting place of thousands of Vietnamese revolutionaries and patriots who perished during the colonial and wartime eras. Shaded by tall trees around a central monument, it includes the grave of national heroine Vo Thi Sau and draws visitors who come to pay quiet respects.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/2/2d/Ngh%C4%A9a_Trang_H%C3%A0ng_D%C6%B0%C6%A1ng_V%C3%B5_Th%E1%BB%8B_S%C3%A1u_C%C3%B4n_%C4%90%E1%BA%A3o_V%C5%A9ng_T%C3%A0u_%2802-09-2014%29_-_panoramio_%282%29.jpg/1280px-Ngh%C4%A9a_Trang_H%C3%A0ng_D%C6%B0%C6%A1ng_V%C3%B5_Th%E1%BB%8B_S%C3%A1u_C%C3%B4n_%C4%90%E1%BA%A3o_V%C5%A9ng_T%C3%A0u_%2802-09-2014%29_-_panoramio_%282%29.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', 'Lam Tr Th (CC BY-SA 3.0)', 1
FROM destinations d
WHERE d.slug = 'con-dao'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'nghia-trang-hang-duong'
  );

-- con-dao/di-tich-nha-tu-con-dao | Source: https://commons.wikimedia.org/wiki/File:C%C3%B4n_%C4%90%E1%BA%A3o_Prison.jpg | License: CC BY-SA 3.0 | Author: [Tycho] talk , http://shansov.net
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'di-tich-nha-tu-con-dao', 'Di tích Nhà tù Côn Đảo', 'Con Dao Prison', 'Di tích Nhà tù Côn Đảo là hệ thống trại giam lịch sử được xây dựng từ thời Pháp thuộc và tồn tại qua nhiều giai đoạn cho đến năm 1975. Quần thể gồm nhiều phân khu như Trại Phú Hải và khu chuồng cọp, lưu giữ những chứng tích sâu sắc về tinh thần kiên trung, bất khuất của các tù nhân chính trị. Ngày nay, nơi đây là địa chỉ giáo dục lịch sử quan trọng giúp thế hệ sau hiểu rõ giá trị của hòa bình.', 'Con Dao Prison is a historic penal complex established during the French colonial era and operated until 1975. Encompassing sites such as Phu Hai Camp and the infamous tiger cages, the preserved compounds bear sobering witness to the resilience of political prisoners. Today, the complex serves as a poignant historical monument honoring their sacrifice.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/6/61/C%C3%B4n_%C4%90%E1%BA%A3o_Prison.jpg/1280px-C%C3%B4n_%C4%90%E1%BA%A3o_Prison.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', '[Tycho] talk , http://shansov.net (CC BY-SA 3.0)', 2
FROM destinations d
WHERE d.slug = 'con-dao'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'di-tich-nha-tu-con-dao'
  );

-- con-dao/vuon-quoc-gia-con-dao | Source: https://commons.wikimedia.org/wiki/File:ConDao_park_dam.jpg | License: CC BY-SA 3.0 | Author: [Tycho] talk , http://shansov.net
INSERT INTO destination_landmarks (destination_id, slug, name_vi, name_en, description_vi, description_en, image_url, image_attribution, display_order)
SELECT d.id, 'vuon-quoc-gia-con-dao', 'Vườn quốc gia Côn Đảo', 'Con Dao National Park', 'Vườn quốc gia Côn Đảo bao gồm cả hệ sinh thái rừng nhiệt đới trên các hòn đảo và vùng biển giàu đa dạng sinh học xung quanh quần đảo. Nơi đây bảo tồn nhiều loài động thực vật quý hiếm, những rạn san hô rực rỡ và là bãi đẻ quan trọng của rùa biển tại Việt Nam. Du khách có thể đi bộ xuyên rừng, ngắm cảnh vịnh hoang sơ và khám phá thiên nhiên trong lành.', 'Con Dao National Park protects both lush island rainforests and biodiverse marine ecosystems across the Con Dao archipelago. Its forests shelter endemic wildlife, while surrounding waters feature vibrant coral reefs and some of Vietnam’s most important sea turtle nesting beaches. Visitors can hike forested trails, explore secluded bays, and experience unspoiled coastal nature.', 'https://thumb.wikimedia.org/wikipedia/commons/thumb/5/5d/ConDao_park_dam.jpg/1280px-ConDao_park_dam.jpg?utm_source=commons.wikimedia.org&utm_campaign=imageinfo&utm_content=thumbnail', '[Tycho] talk , http://shansov.net (CC BY-SA 3.0)', 3
FROM destinations d
WHERE d.slug = 'con-dao'
  AND NOT EXISTS (
    SELECT 1 FROM destination_landmarks l
    WHERE l.destination_id = d.id AND l.slug = 'vuon-quoc-gia-con-dao'
  );
