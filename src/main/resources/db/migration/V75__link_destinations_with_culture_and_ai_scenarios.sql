-- ============================================================================
-- Migration : V75__link_destinations_with_culture_and_ai_scenarios.sql
-- Version   : V75
-- Purpose   : Link all 15 canonical destinations in `destinations` with their
--             30 regional culture articles (`CULTURE`) and 30 paired AI roleplay
--             scenarios (`SCENARIO`) in `destination_explore_references` (60 links).
--
-- Rules     :
--   1. Zero hardcoded numeric `destination_id` values: every destination ID is
--      resolved dynamically via `destinations.slug`.
--   2. Verified target integrity: joins directly against `culture_articles` and
--      `ai_scenarios` so links are created only for verified existing targets.
--   3. Aligned display order: Culture #1 <-> Scenario #1 (`display_order = 1`),
--      Culture #2 <-> Scenario #2 (`display_order = 2`).
--   4. Non-destructive UPSERT: preserves any pre-existing vocabulary, course,
--      lesson, or additional admin-curated explore references; shifts any
--      non-target existing `CULTURE`/`SCENARIO` links at orders 0..2 up to +10
--      only where needed so ordering never collides.
-- ============================================================================

-- Gently offset display_order of any pre-existing non-target CULTURE/SCENARIO references
-- that sit at display_order <= 2 so they remain intact after the 2 featured regional pairs.
UPDATE destination_explore_references
SET display_order = display_order + 10
WHERE content_type IN ('CULTURE', 'SCENARIO')
  AND display_order <= 2
  AND target_id NOT IN ('tet-truyen-thong-ha-noi', 'mua-canh-dao-ngay-tet-ha-noi', 'bi-quyet-pho-ha-noi', 'goi-mon-pho-ha-noi', 'lang-chai-cua-van-ha-long', 'tro-chuyen-lang-chai-cua-van', 'nghe-cha-muc-gia-tay-ha-long', 'mua-cha-muc-ha-long-lam-qua', 'co-do-hoa-lu-ninh-binh', 'tham-quan-den-vua-dinh-hoa-lu', 'am-thuc-de-nui-com-chay-ninh-binh', 'goi-mon-dac-san-de-nui-ninh-binh', 'nghe-det-nhuom-cham-nguoi-mong-sa-pa', 'chon-mua-tho-cam-nguoi-mong-sa-pa', 'phong-tuc-tam-la-thuoc-dao-do-sa-pa', 'dang-ky-tam-la-thuoc-dao-do-sa-pa', 'cho-phien-vung-cao-ha-giang', 'mua-san-vat-cho-phien-ha-giang', 'nghe-det-lanh-lung-tam-ha-giang', 'tim-hieu-det-lanh-lung-tam-ha-giang', 'doi-song-cong-dong-phong-nha-ke-bang', 'tro-chuyen-bao-ton-rung-phong-nha', 'ca-tram-song-son-am-thuc-phong-nha', 'goi-mon-quan-ven-song-son-phong-nha', 'nha-nhac-cung-dinh-hue', 'tim-hieu-nha-nhac-cung-dinh-hue', 'van-hoa-am-thuc-hue', 'goi-mon-quan-dac-san-hue', 'le-hoi-cau-ngu-da-nang', 'hoi-ve-le-hoi-cau-ngu-da-nang', 'van-hoa-hai-san-ven-bien-da-nang', 'chon-hai-san-quan-ven-bien-da-nang', 'kham-pha-hoi-an', 'trai-nghiem-lam-den-long-hoi-an', 'cao-lau-dau-an-am-thuc-hoi-an', 'goi-cao-lau-pho-co-hoi-an', 'di-san-thap-ba-po-nagar-nha-trang', 'tim-hieu-van-hoa-cham-thap-ba-po-nagar', 'am-thuc-bien-bun-ca-nha-trang', 'goi-mon-quan-an-sang-nha-trang', 'ca-phe-cong-dong-kho-da-lat', 'tro-chuyen-nguoi-trong-ca-phe-da-lat', 'nghe-trong-hoa-lang-hoa-da-lat', 'tham-quan-lang-hoa-da-lat', 'tet-truyen-thong-sai-gon', 'chuc-tet-gia-dinh-sai-gon', 'van-hoa-mua-ban-cho-ben-thanh', 'tra-gia-cho-ben-thanh', 'cho-noi-mientay', 'mua-trai-cay-cho-noi-cai-rang', 'van-hoa-miet-vuon-can-tho', 'tham-vuon-trai-cay-can-tho', 'nghe-nuoc-mam-truyen-thong-phu-quoc', 'tham-quan-nha-thung-nuoc-mam-phu-quoc', 'lang-chai-ham-ninh-phu-quoc', 'goi-ghe-lang-chai-ham-ninh-phu-quoc', 'van-hoa-tri-an-di-tich-con-dao', 'tham-quan-bao-tang-di-tich-con-dao', 'bao-ton-bien-rua-bien-con-dao', 'trao-doi-bao-ton-rua-bien-con-dao');

-- ============================================================================
-- Destination: Hà Nội (slug: ha-noi)
-- ============================================================================
-- Pair #1: CULTURE(tet-truyen-thong-ha-noi) <-> SCENARIO(mua-canh-dao-ngay-tet-ha-noi)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 1
FROM destinations d
JOIN culture_articles c ON c.id = 'tet-truyen-thong-ha-noi'
WHERE d.slug = 'ha-noi'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 1
FROM destinations d
JOIN ai_scenarios s ON s.id = 'mua-canh-dao-ngay-tet-ha-noi'
WHERE d.slug = 'ha-noi'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- Pair #2: CULTURE(bi-quyet-pho-ha-noi) <-> SCENARIO(goi-mon-pho-ha-noi)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 2
FROM destinations d
JOIN culture_articles c ON c.id = 'bi-quyet-pho-ha-noi'
WHERE d.slug = 'ha-noi'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 2
FROM destinations d
JOIN ai_scenarios s ON s.id = 'goi-mon-pho-ha-noi'
WHERE d.slug = 'ha-noi'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- ============================================================================
-- Destination: Vịnh Hạ Long (slug: vinh-ha-long)
-- ============================================================================
-- Pair #1: CULTURE(lang-chai-cua-van-ha-long) <-> SCENARIO(tro-chuyen-lang-chai-cua-van)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 1
FROM destinations d
JOIN culture_articles c ON c.id = 'lang-chai-cua-van-ha-long'
WHERE d.slug = 'vinh-ha-long'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 1
FROM destinations d
JOIN ai_scenarios s ON s.id = 'tro-chuyen-lang-chai-cua-van'
WHERE d.slug = 'vinh-ha-long'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- Pair #2: CULTURE(nghe-cha-muc-gia-tay-ha-long) <-> SCENARIO(mua-cha-muc-ha-long-lam-qua)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 2
FROM destinations d
JOIN culture_articles c ON c.id = 'nghe-cha-muc-gia-tay-ha-long'
WHERE d.slug = 'vinh-ha-long'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 2
FROM destinations d
JOIN ai_scenarios s ON s.id = 'mua-cha-muc-ha-long-lam-qua'
WHERE d.slug = 'vinh-ha-long'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- ============================================================================
-- Destination: Ninh Bình (slug: ninh-binh)
-- ============================================================================
-- Pair #1: CULTURE(co-do-hoa-lu-ninh-binh) <-> SCENARIO(tham-quan-den-vua-dinh-hoa-lu)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 1
FROM destinations d
JOIN culture_articles c ON c.id = 'co-do-hoa-lu-ninh-binh'
WHERE d.slug = 'ninh-binh'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 1
FROM destinations d
JOIN ai_scenarios s ON s.id = 'tham-quan-den-vua-dinh-hoa-lu'
WHERE d.slug = 'ninh-binh'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- Pair #2: CULTURE(am-thuc-de-nui-com-chay-ninh-binh) <-> SCENARIO(goi-mon-dac-san-de-nui-ninh-binh)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 2
FROM destinations d
JOIN culture_articles c ON c.id = 'am-thuc-de-nui-com-chay-ninh-binh'
WHERE d.slug = 'ninh-binh'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 2
FROM destinations d
JOIN ai_scenarios s ON s.id = 'goi-mon-dac-san-de-nui-ninh-binh'
WHERE d.slug = 'ninh-binh'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- ============================================================================
-- Destination: Sa Pa (slug: sa-pa)
-- ============================================================================
-- Pair #1: CULTURE(nghe-det-nhuom-cham-nguoi-mong-sa-pa) <-> SCENARIO(chon-mua-tho-cam-nguoi-mong-sa-pa)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 1
FROM destinations d
JOIN culture_articles c ON c.id = 'nghe-det-nhuom-cham-nguoi-mong-sa-pa'
WHERE d.slug = 'sa-pa'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 1
FROM destinations d
JOIN ai_scenarios s ON s.id = 'chon-mua-tho-cam-nguoi-mong-sa-pa'
WHERE d.slug = 'sa-pa'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- Pair #2: CULTURE(phong-tuc-tam-la-thuoc-dao-do-sa-pa) <-> SCENARIO(dang-ky-tam-la-thuoc-dao-do-sa-pa)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 2
FROM destinations d
JOIN culture_articles c ON c.id = 'phong-tuc-tam-la-thuoc-dao-do-sa-pa'
WHERE d.slug = 'sa-pa'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 2
FROM destinations d
JOIN ai_scenarios s ON s.id = 'dang-ky-tam-la-thuoc-dao-do-sa-pa'
WHERE d.slug = 'sa-pa'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- ============================================================================
-- Destination: Hà Giang (slug: ha-giang)
-- ============================================================================
-- Pair #1: CULTURE(cho-phien-vung-cao-ha-giang) <-> SCENARIO(mua-san-vat-cho-phien-ha-giang)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 1
FROM destinations d
JOIN culture_articles c ON c.id = 'cho-phien-vung-cao-ha-giang'
WHERE d.slug = 'ha-giang'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 1
FROM destinations d
JOIN ai_scenarios s ON s.id = 'mua-san-vat-cho-phien-ha-giang'
WHERE d.slug = 'ha-giang'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- Pair #2: CULTURE(nghe-det-lanh-lung-tam-ha-giang) <-> SCENARIO(tim-hieu-det-lanh-lung-tam-ha-giang)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 2
FROM destinations d
JOIN culture_articles c ON c.id = 'nghe-det-lanh-lung-tam-ha-giang'
WHERE d.slug = 'ha-giang'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 2
FROM destinations d
JOIN ai_scenarios s ON s.id = 'tim-hieu-det-lanh-lung-tam-ha-giang'
WHERE d.slug = 'ha-giang'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- ============================================================================
-- Destination: Phong Nha – Kẻ Bàng (slug: phong-nha-ke-bang)
-- ============================================================================
-- Pair #1: CULTURE(doi-song-cong-dong-phong-nha-ke-bang) <-> SCENARIO(tro-chuyen-bao-ton-rung-phong-nha)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 1
FROM destinations d
JOIN culture_articles c ON c.id = 'doi-song-cong-dong-phong-nha-ke-bang'
WHERE d.slug = 'phong-nha-ke-bang'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 1
FROM destinations d
JOIN ai_scenarios s ON s.id = 'tro-chuyen-bao-ton-rung-phong-nha'
WHERE d.slug = 'phong-nha-ke-bang'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- Pair #2: CULTURE(ca-tram-song-son-am-thuc-phong-nha) <-> SCENARIO(goi-mon-quan-ven-song-son-phong-nha)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 2
FROM destinations d
JOIN culture_articles c ON c.id = 'ca-tram-song-son-am-thuc-phong-nha'
WHERE d.slug = 'phong-nha-ke-bang'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 2
FROM destinations d
JOIN ai_scenarios s ON s.id = 'goi-mon-quan-ven-song-son-phong-nha'
WHERE d.slug = 'phong-nha-ke-bang'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- ============================================================================
-- Destination: Huế (slug: hue)
-- ============================================================================
-- Pair #1: CULTURE(nha-nhac-cung-dinh-hue) <-> SCENARIO(tim-hieu-nha-nhac-cung-dinh-hue)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 1
FROM destinations d
JOIN culture_articles c ON c.id = 'nha-nhac-cung-dinh-hue'
WHERE d.slug = 'hue'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 1
FROM destinations d
JOIN ai_scenarios s ON s.id = 'tim-hieu-nha-nhac-cung-dinh-hue'
WHERE d.slug = 'hue'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- Pair #2: CULTURE(van-hoa-am-thuc-hue) <-> SCENARIO(goi-mon-quan-dac-san-hue)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 2
FROM destinations d
JOIN culture_articles c ON c.id = 'van-hoa-am-thuc-hue'
WHERE d.slug = 'hue'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 2
FROM destinations d
JOIN ai_scenarios s ON s.id = 'goi-mon-quan-dac-san-hue'
WHERE d.slug = 'hue'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- ============================================================================
-- Destination: Đà Nẵng (slug: da-nang)
-- ============================================================================
-- Pair #1: CULTURE(le-hoi-cau-ngu-da-nang) <-> SCENARIO(hoi-ve-le-hoi-cau-ngu-da-nang)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 1
FROM destinations d
JOIN culture_articles c ON c.id = 'le-hoi-cau-ngu-da-nang'
WHERE d.slug = 'da-nang'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 1
FROM destinations d
JOIN ai_scenarios s ON s.id = 'hoi-ve-le-hoi-cau-ngu-da-nang'
WHERE d.slug = 'da-nang'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- Pair #2: CULTURE(van-hoa-hai-san-ven-bien-da-nang) <-> SCENARIO(chon-hai-san-quan-ven-bien-da-nang)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 2
FROM destinations d
JOIN culture_articles c ON c.id = 'van-hoa-hai-san-ven-bien-da-nang'
WHERE d.slug = 'da-nang'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 2
FROM destinations d
JOIN ai_scenarios s ON s.id = 'chon-hai-san-quan-ven-bien-da-nang'
WHERE d.slug = 'da-nang'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- ============================================================================
-- Destination: Hội An (slug: hoi-an)
-- ============================================================================
-- Pair #1: CULTURE(kham-pha-hoi-an) <-> SCENARIO(trai-nghiem-lam-den-long-hoi-an)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 1
FROM destinations d
JOIN culture_articles c ON c.id = 'kham-pha-hoi-an'
WHERE d.slug = 'hoi-an'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 1
FROM destinations d
JOIN ai_scenarios s ON s.id = 'trai-nghiem-lam-den-long-hoi-an'
WHERE d.slug = 'hoi-an'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- Pair #2: CULTURE(cao-lau-dau-an-am-thuc-hoi-an) <-> SCENARIO(goi-cao-lau-pho-co-hoi-an)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 2
FROM destinations d
JOIN culture_articles c ON c.id = 'cao-lau-dau-an-am-thuc-hoi-an'
WHERE d.slug = 'hoi-an'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 2
FROM destinations d
JOIN ai_scenarios s ON s.id = 'goi-cao-lau-pho-co-hoi-an'
WHERE d.slug = 'hoi-an'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- ============================================================================
-- Destination: Nha Trang (slug: nha-trang)
-- ============================================================================
-- Pair #1: CULTURE(di-san-thap-ba-po-nagar-nha-trang) <-> SCENARIO(tim-hieu-van-hoa-cham-thap-ba-po-nagar)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 1
FROM destinations d
JOIN culture_articles c ON c.id = 'di-san-thap-ba-po-nagar-nha-trang'
WHERE d.slug = 'nha-trang'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 1
FROM destinations d
JOIN ai_scenarios s ON s.id = 'tim-hieu-van-hoa-cham-thap-ba-po-nagar'
WHERE d.slug = 'nha-trang'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- Pair #2: CULTURE(am-thuc-bien-bun-ca-nha-trang) <-> SCENARIO(goi-mon-quan-an-sang-nha-trang)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 2
FROM destinations d
JOIN culture_articles c ON c.id = 'am-thuc-bien-bun-ca-nha-trang'
WHERE d.slug = 'nha-trang'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 2
FROM destinations d
JOIN ai_scenarios s ON s.id = 'goi-mon-quan-an-sang-nha-trang'
WHERE d.slug = 'nha-trang'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- ============================================================================
-- Destination: Đà Lạt (slug: da-lat)
-- ============================================================================
-- Pair #1: CULTURE(ca-phe-cong-dong-kho-da-lat) <-> SCENARIO(tro-chuyen-nguoi-trong-ca-phe-da-lat)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 1
FROM destinations d
JOIN culture_articles c ON c.id = 'ca-phe-cong-dong-kho-da-lat'
WHERE d.slug = 'da-lat'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 1
FROM destinations d
JOIN ai_scenarios s ON s.id = 'tro-chuyen-nguoi-trong-ca-phe-da-lat'
WHERE d.slug = 'da-lat'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- Pair #2: CULTURE(nghe-trong-hoa-lang-hoa-da-lat) <-> SCENARIO(tham-quan-lang-hoa-da-lat)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 2
FROM destinations d
JOIN culture_articles c ON c.id = 'nghe-trong-hoa-lang-hoa-da-lat'
WHERE d.slug = 'da-lat'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 2
FROM destinations d
JOIN ai_scenarios s ON s.id = 'tham-quan-lang-hoa-da-lat'
WHERE d.slug = 'da-lat'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- ============================================================================
-- Destination: Thành phố Hồ Chí Minh (slug: thanh-pho-ho-chi-minh)
-- ============================================================================
-- Pair #1: CULTURE(tet-truyen-thong-sai-gon) <-> SCENARIO(chuc-tet-gia-dinh-sai-gon)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 1
FROM destinations d
JOIN culture_articles c ON c.id = 'tet-truyen-thong-sai-gon'
WHERE d.slug = 'thanh-pho-ho-chi-minh'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 1
FROM destinations d
JOIN ai_scenarios s ON s.id = 'chuc-tet-gia-dinh-sai-gon'
WHERE d.slug = 'thanh-pho-ho-chi-minh'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- Pair #2: CULTURE(van-hoa-mua-ban-cho-ben-thanh) <-> SCENARIO(tra-gia-cho-ben-thanh)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 2
FROM destinations d
JOIN culture_articles c ON c.id = 'van-hoa-mua-ban-cho-ben-thanh'
WHERE d.slug = 'thanh-pho-ho-chi-minh'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 2
FROM destinations d
JOIN ai_scenarios s ON s.id = 'tra-gia-cho-ben-thanh'
WHERE d.slug = 'thanh-pho-ho-chi-minh'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- ============================================================================
-- Destination: Cần Thơ (slug: can-tho)
-- ============================================================================
-- Pair #1: CULTURE(cho-noi-mientay) <-> SCENARIO(mua-trai-cay-cho-noi-cai-rang)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 1
FROM destinations d
JOIN culture_articles c ON c.id = 'cho-noi-mientay'
WHERE d.slug = 'can-tho'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 1
FROM destinations d
JOIN ai_scenarios s ON s.id = 'mua-trai-cay-cho-noi-cai-rang'
WHERE d.slug = 'can-tho'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- Pair #2: CULTURE(van-hoa-miet-vuon-can-tho) <-> SCENARIO(tham-vuon-trai-cay-can-tho)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 2
FROM destinations d
JOIN culture_articles c ON c.id = 'van-hoa-miet-vuon-can-tho'
WHERE d.slug = 'can-tho'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 2
FROM destinations d
JOIN ai_scenarios s ON s.id = 'tham-vuon-trai-cay-can-tho'
WHERE d.slug = 'can-tho'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- ============================================================================
-- Destination: Phú Quốc (slug: phu-quoc)
-- ============================================================================
-- Pair #1: CULTURE(nghe-nuoc-mam-truyen-thong-phu-quoc) <-> SCENARIO(tham-quan-nha-thung-nuoc-mam-phu-quoc)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 1
FROM destinations d
JOIN culture_articles c ON c.id = 'nghe-nuoc-mam-truyen-thong-phu-quoc'
WHERE d.slug = 'phu-quoc'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 1
FROM destinations d
JOIN ai_scenarios s ON s.id = 'tham-quan-nha-thung-nuoc-mam-phu-quoc'
WHERE d.slug = 'phu-quoc'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- Pair #2: CULTURE(lang-chai-ham-ninh-phu-quoc) <-> SCENARIO(goi-ghe-lang-chai-ham-ninh-phu-quoc)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 2
FROM destinations d
JOIN culture_articles c ON c.id = 'lang-chai-ham-ninh-phu-quoc'
WHERE d.slug = 'phu-quoc'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 2
FROM destinations d
JOIN ai_scenarios s ON s.id = 'goi-ghe-lang-chai-ham-ninh-phu-quoc'
WHERE d.slug = 'phu-quoc'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- ============================================================================
-- Destination: Côn Đảo (slug: con-dao)
-- ============================================================================
-- Pair #1: CULTURE(van-hoa-tri-an-di-tich-con-dao) <-> SCENARIO(tham-quan-bao-tang-di-tich-con-dao)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 1
FROM destinations d
JOIN culture_articles c ON c.id = 'van-hoa-tri-an-di-tich-con-dao'
WHERE d.slug = 'con-dao'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 1
FROM destinations d
JOIN ai_scenarios s ON s.id = 'tham-quan-bao-tang-di-tich-con-dao'
WHERE d.slug = 'con-dao'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

-- Pair #2: CULTURE(bao-ton-bien-rua-bien-con-dao) <-> SCENARIO(trao-doi-bao-ton-rua-bien-con-dao)
INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'CULTURE', c.id, 2
FROM destinations d
JOIN culture_articles c ON c.id = 'bao-ton-bien-rua-bien-con-dao'
WHERE d.slug = 'con-dao'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);

INSERT INTO destination_explore_references (destination_id, content_type, target_id, display_order)
SELECT d.id, 'SCENARIO', s.id, 2
FROM destinations d
JOIN ai_scenarios s ON s.id = 'trao-doi-bao-ton-rua-bien-con-dao'
WHERE d.slug = 'con-dao'
ON DUPLICATE KEY UPDATE
    display_order = VALUES(display_order);
