-- These 30 editorial pairs were checked against the titles and explicit pair groups
-- in V75. The link is independent of destination display order after migration.
ALTER TABLE culture_articles
    ADD COLUMN primary_scenario_id VARCHAR(100) NULL;

ALTER TABLE culture_articles
    ADD CONSTRAINT fk_culture_primary_scenario
    FOREIGN KEY (primary_scenario_id) REFERENCES ai_scenarios(id);

UPDATE culture_articles c
JOIN (
    SELECT 'cho-noi-mientay' article_id, 'mua-trai-cay-cho-noi-cai-rang' scenario_id UNION ALL
    SELECT 'van-hoa-miet-vuon-can-tho', 'tham-vuon-trai-cay-can-tho' UNION ALL
    SELECT 'van-hoa-tri-an-di-tich-con-dao', 'tham-quan-bao-tang-di-tich-con-dao' UNION ALL
    SELECT 'bao-ton-bien-rua-bien-con-dao', 'trao-doi-bao-ton-rua-bien-con-dao' UNION ALL
    SELECT 'ca-phe-cong-dong-kho-da-lat', 'tro-chuyen-nguoi-trong-ca-phe-da-lat' UNION ALL
    SELECT 'nghe-trong-hoa-lang-hoa-da-lat', 'tham-quan-lang-hoa-da-lat' UNION ALL
    SELECT 'le-hoi-cau-ngu-da-nang', 'hoi-ve-le-hoi-cau-ngu-da-nang' UNION ALL
    SELECT 'van-hoa-hai-san-ven-bien-da-nang', 'chon-hai-san-quan-ven-bien-da-nang' UNION ALL
    SELECT 'cho-phien-vung-cao-ha-giang', 'mua-san-vat-cho-phien-ha-giang' UNION ALL
    SELECT 'nghe-det-lanh-lung-tam-ha-giang', 'tim-hieu-det-lanh-lung-tam-ha-giang' UNION ALL
    SELECT 'tet-truyen-thong-ha-noi', 'mua-canh-dao-ngay-tet-ha-noi' UNION ALL
    SELECT 'bi-quyet-pho-ha-noi', 'goi-mon-pho-ha-noi' UNION ALL
    SELECT 'kham-pha-hoi-an', 'trai-nghiem-lam-den-long-hoi-an' UNION ALL
    SELECT 'cao-lau-dau-an-am-thuc-hoi-an', 'goi-cao-lau-pho-co-hoi-an' UNION ALL
    SELECT 'nha-nhac-cung-dinh-hue', 'tim-hieu-nha-nhac-cung-dinh-hue' UNION ALL
    SELECT 'van-hoa-am-thuc-hue', 'goi-mon-quan-dac-san-hue' UNION ALL
    SELECT 'di-san-thap-ba-po-nagar-nha-trang', 'tim-hieu-van-hoa-cham-thap-ba-po-nagar' UNION ALL
    SELECT 'am-thuc-bien-bun-ca-nha-trang', 'goi-mon-quan-an-sang-nha-trang' UNION ALL
    SELECT 'co-do-hoa-lu-ninh-binh', 'tham-quan-den-vua-dinh-hoa-lu' UNION ALL
    SELECT 'am-thuc-de-nui-com-chay-ninh-binh', 'goi-mon-dac-san-de-nui-ninh-binh' UNION ALL
    SELECT 'doi-song-cong-dong-phong-nha-ke-bang', 'tro-chuyen-bao-ton-rung-phong-nha' UNION ALL
    SELECT 'ca-tram-song-son-am-thuc-phong-nha', 'goi-mon-quan-ven-song-son-phong-nha' UNION ALL
    SELECT 'nghe-nuoc-mam-truyen-thong-phu-quoc', 'tham-quan-nha-thung-nuoc-mam-phu-quoc' UNION ALL
    SELECT 'lang-chai-ham-ninh-phu-quoc', 'goi-ghe-lang-chai-ham-ninh-phu-quoc' UNION ALL
    SELECT 'nghe-det-nhuom-cham-nguoi-mong-sa-pa', 'chon-mua-tho-cam-nguoi-mong-sa-pa' UNION ALL
    SELECT 'phong-tuc-tam-la-thuoc-dao-do-sa-pa', 'dang-ky-tam-la-thuoc-dao-do-sa-pa' UNION ALL
    SELECT 'tet-truyen-thong-sai-gon', 'chuc-tet-gia-dinh-sai-gon' UNION ALL
    SELECT 'van-hoa-mua-ban-cho-ben-thanh', 'tra-gia-cho-ben-thanh' UNION ALL
    SELECT 'lang-chai-cua-van-ha-long', 'tro-chuyen-lang-chai-cua-van' UNION ALL
    SELECT 'nghe-cha-muc-gia-tay-ha-long', 'mua-cha-muc-ha-long-lam-qua'
) mapping ON mapping.article_id = c.id
JOIN ai_scenarios scenario ON scenario.id = mapping.scenario_id
SET c.primary_scenario_id = scenario.id
WHERE c.primary_scenario_id IS NULL;
