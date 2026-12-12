CREATE TABLE culture_article_comparisons (
    id BIGINT NOT NULL AUTO_INCREMENT,
    article_id VARCHAR(100) NOT NULL,
    compared_article_id VARCHAR(100) NOT NULL,
    topic_vi VARCHAR(255) NULL,
    topic_en VARCHAR(255) NULL,
    note_vi TEXT NULL,
    note_en TEXT NULL,
    display_order INT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_culture_comparisons_article
        FOREIGN KEY (article_id) REFERENCES culture_articles (id),
    CONSTRAINT fk_culture_comparisons_compared_article
        FOREIGN KEY (compared_article_id) REFERENCES culture_articles (id),
    CONSTRAINT uk_culture_article_comparisons_pair
        UNIQUE (article_id, compared_article_id),
    CONSTRAINT chk_culture_article_comparisons_not_self
        CHECK (article_id <> compared_article_id),
    INDEX idx_culture_article_comparisons_article_order (article_id, display_order)
) ENGINE=InnoDB;

-- 1. Tết Hà Nội <-> Tết Sài Gòn
INSERT INTO culture_article_comparisons (article_id, compared_article_id, topic_vi, topic_en, note_vi, note_en, display_order)
SELECT a.id, b.id,
       'Tết Bắc – Nam: Hoa đào & bánh chưng đối sánh hoa mai & bánh tét',
       'Northern vs. Southern Tet: Peach Blossoms & Banh Chung vs. Apricot Blossoms & Banh Tet',
       'Nếu Tết Hà Nội gắn với tiết trời se lạnh, cành đào phai, bánh chưng vuông và mâm cỗ đầy đặn nếp kinh kỳ, thì Tết Sài Gòn rực rỡ nắng ấm, hoa mai vàng, bánh tét đòn và mâm ngũ quả "cầu – dừa – đủ – xài" đậm chất phóng khoáng phương Nam.',
       'While Hanoi Tet is defined by cool spring air, pink peach blossoms, square banh chung, and ceremonial Northern feasts, Saigon Tet shines with warm sunshine, golden apricot blossoms, cylindrical banh tet, and a Southern five-fruit tray symbolizing wishes for abundance.',
       1
FROM culture_articles a
JOIN culture_articles b ON a.id = 'tet-truyen-thong-ha-noi' AND b.id = 'tet-truyen-thong-sai-gon'
WHERE NOT EXISTS (
    SELECT 1 FROM culture_article_comparisons c
    WHERE c.article_id = a.id AND c.compared_article_id = b.id
);

INSERT INTO culture_article_comparisons (article_id, compared_article_id, topic_vi, topic_en, note_vi, note_en, display_order)
SELECT a.id, b.id,
       'Tết Nam – Bắc: Sắc mai vàng phương Nam và nếp Tết đất kinh kỳ',
       'Southern vs. Northern Tet: Golden Apricot Blossoms and Hanoi Heritage Traditions',
       'Đặt cạnh Tết Sài Gòn rộn ràng nắng ấm, hoa mai vàng và bánh tét nhân mặn ngọt đa dạng, Tết Hà Nội mang vẻ trầm lắng cổ kính với hoa đào Nhật Tân, bánh chưng lá dong và phong tục chúc Tết trang trọng của người Tràng An.',
       'Compared with Saigon''s sunlit streets, golden apricot blossoms, and varied banh tet fillings, Hanoi Tet offers a quieter, traditional rhythm marked by Nhat Tan peach blossoms, square banh chung, and formal New Year greetings.',
       1
FROM culture_articles a
JOIN culture_articles b ON a.id = 'tet-truyen-thong-sai-gon' AND b.id = 'tet-truyen-thong-ha-noi'
WHERE NOT EXISTS (
    SELECT 1 FROM culture_article_comparisons c
    WHERE c.article_id = a.id AND c.compared_article_id = b.id
);

-- 2. Phở Hà Nội <-> Ẩm thực Huế
INSERT INTO culture_article_comparisons (article_id, compared_article_id, topic_vi, topic_en, note_vi, note_en, display_order)
SELECT a.id, b.id,
       'Hai trường phái nước dùng: Thanh tao Bắc Bộ và đậm đà cố đô Huế',
       'Two Broth Traditions: Refined Northern Clarity vs. Bold Imperial Hue Flavors',
       'Phở Hà Nội đề cao nước dùng trong, ngọt thanh từ xương bò cùng hương quế hồi vừa vặn; trong khi ẩm thực Huế với bún bò lại nổi bật bởi vị sả, mắm ruốc đậm đà, sắc dầu điều rực rỡ và độ cay nồng đặc trưng miền Trung.',
       'Hanoi pho prizes a clear, delicately sweet beef-bone broth with subtle star anise and cinnamon, whereas Hue cuisine—exemplified by bun bo Hue—celebrates bold lemongrass, fermented shrimp paste, annatto oil, and vibrant Central heat.',
       1
FROM culture_articles a
JOIN culture_articles b ON a.id = 'bi-quyet-pho-ha-noi' AND b.id = 'van-hoa-am-thuc-hue'
WHERE NOT EXISTS (
    SELECT 1 FROM culture_article_comparisons c
    WHERE c.article_id = a.id AND c.compared_article_id = b.id
);

INSERT INTO culture_article_comparisons (article_id, compared_article_id, topic_vi, topic_en, note_vi, note_en, display_order)
SELECT a.id, b.id,
       'Đối sánh ẩm thực cố đô Huế và hương vị phở sáng Hà Nội',
       'Imperial Hue Gastronomy vs. Hanoi Morning Pho Culture',
       'Trái với nét nồng nàn, cay ấm của bún bò và các món bánh tinh tế xứ Huế, phở Hà Nội chinh phục thực khách bằng sự tiết chế gia vị, nước dùng trong vắt và thói quen thưởng thức gọn gàng vào buổi sớm phố cổ.',
       'In contrast to Hue''s spicy, aromatic bun bo and intricate small cakes, Hanoi pho wins diners over through restraint: a crystal-clear broth, minimal garnishes, and a brisk morning ritual in the Old Quarter.',
       1
FROM culture_articles a
JOIN culture_articles b ON a.id = 'van-hoa-am-thuc-hue' AND b.id = 'bi-quyet-pho-ha-noi'
WHERE NOT EXISTS (
    SELECT 1 FROM culture_article_comparisons c
    WHERE c.article_id = a.id AND c.compared_article_id = b.id
);

-- 3. Cao lầu Hội An <-> Ẩm thực biển Nha Trang
INSERT INTO culture_article_comparisons (article_id, compared_article_id, topic_vi, topic_en, note_vi, note_en, display_order)
SELECT a.id, b.id,
       'Ẩm thực duyên hải miền Trung: Giao thương phố cổ và vị biển tươi sớm',
       'Central Coastal Cuisine: Ancient Port Heritage vs. Fresh Morning Seafood',
       'Cao lầu Hội An phản ánh dấu ấn giao thương thương cảng xưa với sợi mì tro giòn dai, thịt xá xíu và ít nước sốt đậm vị; còn ẩm thực Nha Trang lại tôn vinh nguồn hải sản tươi sống buổi sớm qua nước dùng cá ngọt thanh trong bún chả cá, bún sứa.',
       'Hoi An''s cao lau reflects historic trading-port fusion with chewy ash-water noodles, char siu pork, and rich sauce, while Nha Trang cuisine highlights fresh morning catches through sweet fish-based broths in bun cha ca and jellyfish noodles.',
       1
FROM culture_articles a
JOIN culture_articles b ON a.id = 'cao-lau-dau-an-am-thuc-hoi-an' AND b.id = 'am-thuc-bien-bun-ca-nha-trang'
WHERE NOT EXISTS (
    SELECT 1 FROM culture_article_comparisons c
    WHERE c.article_id = a.id AND c.compared_article_id = b.id
);

INSERT INTO culture_article_comparisons (article_id, compared_article_id, topic_vi, topic_en, note_vi, note_en, display_order)
SELECT a.id, b.id,
       'Hai sắc thái ẩm thực miền Trung: Vị biển Nha Trang và cao lầu Hội An',
       'Two Sides of Central Cuisine: Nha Trang Coastal Bowls vs. Hoi An Cao Lau',
       'Nếu bún chả cá và bánh căn Nha Trang gắn liền với nhịp đánh bắt ven biển và vị ngọt tự nhiên từ hải sản tươi, thì cao lầu Hội An lại là câu chuyện của kỹ nghệ làm sợi mì địa phương và sự giao thoa văn hóa phố cổ.',
       'While Nha Trang''s fish-cake noodles and banh can stem directly from coastal fishing rhythms and fresh seafood sweetness, Hoi An''s cao lau tells the story of local noodle craftsmanship and centuries of cultural exchange.',
       1
FROM culture_articles a
JOIN culture_articles b ON a.id = 'am-thuc-bien-bun-ca-nha-trang' AND b.id = 'cao-lau-dau-an-am-thuc-hoi-an'
WHERE NOT EXISTS (
    SELECT 1 FROM culture_article_comparisons c
    WHERE c.article_id = a.id AND c.compared_article_id = b.id
);

-- 4. Nghề dệt nhuộm chàm Sa Pa <-> Nghề dệt lanh Lùng Tám
INSERT INTO culture_article_comparisons (article_id, compared_article_id, topic_vi, topic_en, note_vi, note_en, display_order)
SELECT a.id, b.id,
       'Thủ công dệt vải vùng cao: Nhuộm chàm Sa Pa và dệt lanh Lùng Tám',
       'Highland Textile Craft: Sa Pa Indigo Dyeing vs. Lung Tam Hemp Weaving',
       'Cả hai nghề thủ công đều lưu giữ tri thức bản địa của người Mông vùng núi phía Bắc: người Mông đen Sa Pa nổi tiếng với kỹ thuật nhuộm chàm sâu và thêu hoa văn tinh xảo, trong khi Lùng Tám (Hà Giang) gây ấn tượng bởi hơn bốn mươi công đoạn xử lý sợi lanh thủ công bền chắc.',
       'Both crafts preserve Northern highland Hmong heritage: Black Hmong artisans in Sa Pa are renowned for deep indigo dyeing and intricate embroidery, whereas Lung Tam in Ha Giang is celebrated for over forty manual steps transforming hemp stalks into durable linen.',
       1
FROM culture_articles a
JOIN culture_articles b ON a.id = 'nghe-det-nhuom-cham-nguoi-mong-sa-pa' AND b.id = 'nghe-det-lanh-lung-tam-ha-giang'
WHERE NOT EXISTS (
    SELECT 1 FROM culture_article_comparisons c
    WHERE c.article_id = a.id AND c.compared_article_id = b.id
);

INSERT INTO culture_article_comparisons (article_id, compared_article_id, topic_vi, topic_en, note_vi, note_en, display_order)
SELECT a.id, b.id,
       'So sánh nghệ thuật thổ cẩm người Mông: Lùng Tám và Sa Pa',
       'Comparing Hmong Textile Artistry: Lung Tam and Sa Pa',
       'Bên cạnh quy trình se sợi, dệt lanh tỉ mỉ của hợp tác xã Lùng Tám trên cao nguyên đá Hà Giang, nghề dệt nhuộm chàm của người Mông đen ở Sa Pa lại tạo dấu ấn riêng qua sắc chàm ánh tím và nghệ thuật thêu tay trang phục truyền thống.',
       'Alongside Lung Tam''s meticulous hemp-spinning and weaving process on the Ha Giang karst plateau, Sa Pa''s Black Hmong artisans distinguish themselves with lustrous indigo tones and hand-embroidered traditional attire.',
       1
FROM culture_articles a
JOIN culture_articles b ON a.id = 'nghe-det-lanh-lung-tam-ha-giang' AND b.id = 'nghe-det-nhuom-cham-nguoi-mong-sa-pa'
WHERE NOT EXISTS (
    SELECT 1 FROM culture_article_comparisons c
    WHERE c.article_id = a.id AND c.compared_article_id = b.id
);

-- 5. Làng chài Cửa Vạn <-> Chợ nổi Cái Răng
INSERT INTO culture_article_comparisons (article_id, compared_article_id, topic_vi, topic_en, note_vi, note_en, display_order)
SELECT a.id, b.id,
       'Văn hóa sống trên mặt nước: Làng chài vịnh biển và chợ nổi sông nước',
       'Life on the Water: Coastal Fishing Village vs. Mekong Floating Market',
       'Cùng thích nghi với đời sống trên mặt nước, nhưng làng chài Cửa Vạn (Hạ Long) là cộng đồng ngư dân gắn với nhà bè giữa vịnh đá vôi và nghề biển, còn chợ nổi Cái Răng (Cần Thơ) là không gian giao thương nông sản nhộn nhịp bằng cây bẹo trên sông Hậu.',
       'Both communities evolved around life on the water: Cua Van in Ha Long Bay is a sheltered marine fishing village of floating houses among limestone karsts, whereas Cai Rang in Can Tho is a bustling riverine wholesale market famous for its produce-displaying poles.',
       1
FROM culture_articles a
JOIN culture_articles b ON a.id = 'lang-chai-cua-van-ha-long' AND b.id = 'cho-noi-mientay'
WHERE NOT EXISTS (
    SELECT 1 FROM culture_article_comparisons c
    WHERE c.article_id = a.id AND c.compared_article_id = b.id
);

INSERT INTO culture_article_comparisons (article_id, compared_article_id, topic_vi, topic_en, note_vi, note_en, display_order)
SELECT a.id, b.id,
       'Hai không gian sông nước Việt Nam: Chợ nổi Cái Răng và làng chài Cửa Vạn',
       'Two Waterborne Cultures of Vietnam: Cai Rang Floating Market vs. Cua Van Village',
       'Nếu chợ nổi Cái Răng thể hiện tinh thần thương hồ phóng khoáng của đồng bằng sông Cửu Long mỗi sớm mai, thì làng chài Cửa Vạn trên vịnh Hạ Long lại khắc họa nếp sinh hoạt yên bình và di sản biển của cư dân vùng vịnh Bắc Bộ.',
       'While Cai Rang showcases the lively river-trading spirit of the Mekong Delta at dawn, Cua Van floating village in Ha Long Bay captures the tranquil daily life and maritime heritage of northern coastal fishermen.',
       1
FROM culture_articles a
JOIN culture_articles b ON a.id = 'cho-noi-mientay' AND b.id = 'lang-chai-cua-van-ha-long'
WHERE NOT EXISTS (
    SELECT 1 FROM culture_article_comparisons c
    WHERE c.article_id = a.id AND c.compared_article_id = b.id
);

-- 6. Làng hoa Đà Lạt <-> Miệt vườn Cần Thơ
INSERT INTO culture_article_comparisons (article_id, compared_article_id, topic_vi, topic_en, note_vi, note_en, display_order)
SELECT a.id, b.id,
       'Nông nghiệp bản địa hai miền: Làng hoa cao nguyên và miệt vườn sông nước',
       'Regional Agricultural Heritage: Highland Flower Villages vs. Mekong Orchards',
       'Khí hậu ôn đới cao nguyên giúp các làng hoa Đà Lạt phát triển nghề trồng hoa quanh năm tinh tế, trong khi phù sa sông Mê Kông bồi đắp cho miệt vườn Cần Thơ những vườn cây ăn trái trĩu quả gắn với văn hóa đón khách chân tình.',
       'Cool highland weather enables Da Lat''s flower villages to cultivate year-round blooms with precision, whereas Mekong alluvium nurtures Can Tho''s lush fruit orchards and warm riverfront hospitality.',
       1
FROM culture_articles a
JOIN culture_articles b ON a.id = 'nghe-trong-hoa-lang-hoa-da-lat' AND b.id = 'van-hoa-miet-vuon-can-tho'
WHERE NOT EXISTS (
    SELECT 1 FROM culture_article_comparisons c
    WHERE c.article_id = a.id AND c.compared_article_id = b.id
);

INSERT INTO culture_article_comparisons (article_id, compared_article_id, topic_vi, topic_en, note_vi, note_en, display_order)
SELECT a.id, b.id,
       'Đối sánh sinh kế nhà vườn: Miệt vườn Cần Thơ và làng hoa Đà Lạt',
       'Comparing Agrarian Lifestyles: Can Tho Orchards vs. Da Lat Flower Villages',
       'Từ vườn cây trái sum suê ven kênh rạch Cần Thơ đến những thung lũng nhà kính rực rỡ sắc hoa ở Đà Lạt, cả hai vùng đất đều cho thấy sự khéo léo của người Việt trong việc nương theo thổ nhưỡng và khí hậu để tạo nên bản sắc địa phương.',
       'From Can Tho''s canal-side fruit gardens to Da Lat''s misty valleys of vibrant greenhouses, both regions illustrate how Vietnamese growers adapt to local climate and soil to shape distinctive cultural identities.',
       1
FROM culture_articles a
JOIN culture_articles b ON a.id = 'van-hoa-miet-vuon-can-tho' AND b.id = 'nghe-trong-hoa-lang-hoa-da-lat'
WHERE NOT EXISTS (
    SELECT 1 FROM culture_article_comparisons c
    WHERE c.article_id = a.id AND c.compared_article_id = b.id
);

-- 7. Bảo tồn rừng Phong Nha <-> Bảo tồn biển Côn Đảo
INSERT INTO culture_article_comparisons (article_id, compared_article_id, topic_vi, topic_en, note_vi, note_en, display_order)
SELECT a.id, b.id,
       'Cộng đồng chung tay bảo tồn thiên nhiên: Rừng đá Phong Nha và biển đảo Côn Đảo',
       'Community-Led Conservation: Phong Nha Karst Forests vs. Con Dao Marine Sanctuaries',
       'Tại Phong Nha – Kẻ Bàng, cư dân ven sông Son chuyển từ khai thác rừng sang làm du lịch sinh thái bền vững để bảo vệ hang động và rừng nguyên sinh; tương tự, cộng đồng Côn Đảo chung tay bảo vệ bãi đẻ của rùa biển và gìn giữ hệ sinh thái san hô ngoài khơi.',
       'In Phong Nha–Ke Bang, Son River communities shifted from forest extraction to sustainable ecotourism to protect caves and old-growth jungle; similarly, Con Dao residents partner with rangers to safeguard sea turtle nesting beaches and coral reefs.',
       1
FROM culture_articles a
JOIN culture_articles b ON a.id = 'doi-song-cong-dong-phong-nha-ke-bang' AND b.id = 'bao-ton-bien-rua-bien-con-dao'
WHERE NOT EXISTS (
    SELECT 1 FROM culture_article_comparisons c
    WHERE c.article_id = a.id AND c.compared_article_id = b.id
);

INSERT INTO culture_article_comparisons (article_id, compared_article_id, topic_vi, topic_en, note_vi, note_en, display_order)
SELECT a.id, b.id,
       'Hai mô hình bảo tồn xanh: Biển Côn Đảo và rừng Phong Nha – Kẻ Bàng',
       'Two Green Conservation Models: Con Dao Seas vs. Phong Nha–Ke Bang Forests',
       'Nếu Côn Đảo là điểm sáng về bảo tồn rùa biển và giảm rác thải nhựa trên đảo, thì Phong Nha – Kẻ Bàng lại là hình mẫu gắn sinh kế cộng đồng bản địa với việc gìn giữ di sản thiên nhiên rừng núi đá vôi.',
       'While Con Dao shines as a model for sea turtle conservation and island plastic reduction, Phong Nha–Ke Bang exemplifies how local livelihoods can be aligned with preserving limestone forest ecosystems.',
       1
FROM culture_articles a
JOIN culture_articles b ON a.id = 'bao-ton-bien-rua-bien-con-dao' AND b.id = 'doi-song-cong-dong-phong-nha-ke-bang'
WHERE NOT EXISTS (
    SELECT 1 FROM culture_article_comparisons c
    WHERE c.article_id = a.id AND c.compared_article_id = b.id
);
