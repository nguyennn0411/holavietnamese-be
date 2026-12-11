-- ============================================================================
-- Migration: V68__ensure_destination_seed_data_for_explore_links.sql
-- Purpose  : Ensure all 15 canonical destinations from src/main/resources/demo/destinations.json
--            exist in the `destinations` table BEFORE Flyway runs V75 to create
--            `destination_explore_references` links.
--
-- Why      : `DestinationDemoSeedRunner` executes via Spring CommandLineRunner AFTER Flyway.
--            On a brand-new database, `destinations` would otherwise be empty during Flyway
--            execution, causing slug-based reference inserts to insert 0 rows.
--
-- Scope    : 15 destinations across NORTH (5), CENTRAL (6), SOUTH (4):
--            ha-noi, vinh-ha-long, ninh-binh, sa-pa, ha-giang,
--            phong-nha-ke-bang, hue, da-nang, hoi-an, nha-trang, da-lat,
--            thanh-pho-ho-chi-minh, can-tho, phu-quoc, con-dao.
--
-- Safety   : Uses `INSERT INTO destinations (...) SELECT ... FROM DUAL WHERE NOT EXISTS (...)`
--            keyed by `slug` with AUTO_INCREMENT primary keys.
--            - Existing destinations keep their exact `id`, `status`, `published_at`,
--              `created_at`, and any admin/creator edits.
--            - Subsequent startup execution of `DestinationDemoSeedRunner` matches by `slug`
--              and updates destination metadata in place without altering `id` or links.
-- Source   : Exact mirror of `src/main/resources/demo/destinations.json`.
-- ============================================================================

-- Destination: Hà Nội (ha-noi) [NORTH]
INSERT INTO destinations (
    name_vi, name_en, slug, region,
    short_description_vi, short_description_en,
    description_vi, description_en,
    image_url, status, published_at
)
SELECT
    'Hà Nội',
    'Hanoi',
    'ha-noi',
    'NORTH',
    'Khám phá phố cổ, hồ Hoàn Kiếm, ẩm thực đường phố và nhịp sống của thủ đô.',
    'Discover the Old Quarter, Hoan Kiem Lake, street food and daily life in Vietnam''s capital.',
    'Hà Nội kết hợp những dấu tích lịch sử với đời sống đô thị hiện đại. Khu phố cổ có những con phố nhỏ, cửa hàng truyền thống và các ngôi nhà mang dấu ấn nhiều thời kỳ. Hồ Hoàn Kiếm là không gian quen thuộc để người dân đi bộ, tập thể dục và gặp gỡ.

Ẩm thực là một phần nổi bật của trải nghiệm tại đây, với phở, bún chả và văn hóa uống cà phê. Ghé quán ăn hoặc khu chợ giúp du khách quan sát cách giao tiếp trong đời sống thường ngày.

Khi tham quan di tích và nơi thờ tự, hãy giữ trật tự, mặc trang phục phù hợp và chú ý hướng dẫn tại địa điểm.',
    'Hanoi brings historic streets and contemporary city life together. The Old Quarter contains narrow lanes, traditional shops and buildings from different periods. Hoan Kiem Lake is a familiar gathering place for walking, exercise and conversation.

Food is central to the experience, from pho and bun cha to the city''s coffee culture. Markets and small restaurants offer a closer look at everyday interactions.

At historic and religious sites, dress appropriately, keep noise low and follow local guidance.',
    'https://images.vietnam.travel/2017-06/vietnam-travel-5.jpg',
    'PUBLISHED',
    CURRENT_TIMESTAMP(6)
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM destinations WHERE slug = 'ha-noi'
);

-- Destination: Vịnh Hạ Long (vinh-ha-long) [NORTH]
INSERT INTO destinations (
    name_vi, name_en, slug, region,
    short_description_vi, short_description_en,
    description_vi, description_en,
    image_url, status, published_at
)
SELECT
    'Vịnh Hạ Long',
    'Ha Long Bay',
    'vinh-ha-long',
    'NORTH',
    'Trải nghiệm cảnh quan đảo đá vôi, hang động và những chuyến đi trên vịnh.',
    'Explore limestone islands, caves and journeys across the bay.',
    'Vịnh Hạ Long nổi bật với những đảo đá vôi có hình dáng đa dạng, nằm giữa không gian biển rộng. Cảnh quan thay đổi theo ánh sáng, thời tiết và góc nhìn từ mỗi tuyến tham quan, tạo nên những trải nghiệm khác nhau trên mặt nước.

Du khách có thể tìm hiểu cảnh quan qua chuyến đi thuyền, tham quan hang động hoặc các hoạt động trên vịnh do đơn vị tổ chức cung cấp. Hải sản và đời sống ven biển cũng là những nét đáng khám phá.

Khi tham gia hoạt động trên nước, hãy tuân thủ hướng dẫn an toàn, sử dụng áo phao theo yêu cầu và giữ gìn môi trường biển.',
    'Ha Long Bay is known for limestone islands rising from the sea in many different shapes. Light, weather and the chosen route reveal changing perspectives on the landscape.

Boat trips, cave visits and guided activities offer ways to experience the bay. Seafood and coastal communities add another dimension to the visit.

During water activities, follow safety instructions, use a life jacket when required and help protect the marine environment.',
    'https://images.vietnam.travel/2017-06/visitvietnam-3.jpg',
    'PUBLISHED',
    CURRENT_TIMESTAMP(6)
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM destinations WHERE slug = 'vinh-ha-long'
);

-- Destination: Ninh Bình (ninh-binh) [NORTH]
INSERT INTO destinations (
    name_vi, name_en, slug, region,
    short_description_vi, short_description_en,
    description_vi, description_en,
    image_url, status, published_at
)
SELECT
    'Ninh Bình',
    'Ninh Binh',
    'ninh-binh',
    'NORTH',
    'Khám phá Tràng An, Tam Cốc và cảnh quan núi đá vôi giữa sông nước, đồng ruộng.',
    'Discover Trang An, Tam Coc and limestone landscapes surrounded by waterways and rice fields.',
    'Ninh Bình gây ấn tượng với những dãy núi đá vôi nằm giữa đồng ruộng, sông và thung lũng. Tràng An và Tam Cốc là những điểm đến tiêu biểu để quan sát cảnh quan từ thuyền, đi qua các đoạn sông và hang xuyên núi.

Hang Múa mang đến góc nhìn từ trên cao xuống vùng đồng ruộng và dòng nước uốn lượn. Những khu vực làng quê xung quanh cũng giúp du khách tìm hiểu nhịp sống gần gũi với thiên nhiên.

Khi đi thuyền hoặc tham quan nơi thờ tự, hãy tuân thủ hướng dẫn, giữ vệ sinh và tôn trọng không gian sinh hoạt của người dân.',
    'Ninh Binh combines limestone mountains with rice fields, rivers and valleys. Trang An and Tam Coc are well-known places to experience this scenery by small boat, following waterways through the landscape.

Hang Mua offers elevated views over fields and winding water. Nearby rural communities provide opportunities to observe everyday life beyond the main attractions.

Follow boating instructions, keep the surroundings clean and respect religious sites and residents'' living spaces.',
    'https://images.vietnam.travel/2017-06/travel-vietnam-3.jpg',
    'PUBLISHED',
    CURRENT_TIMESTAMP(6)
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM destinations WHERE slug = 'ninh-binh'
);

-- Destination: Sa Pa (sa-pa) [NORTH]
INSERT INTO destinations (
    name_vi, name_en, slug, region,
    short_description_vi, short_description_en,
    description_vi, description_en,
    image_url, status, published_at
)
SELECT
    'Sa Pa',
    'Sa Pa',
    'sa-pa',
    'NORTH',
    'Tìm hiểu cảnh quan ruộng bậc thang, núi cao và đời sống cộng đồng vùng cao.',
    'Explore terraced fields, mountain scenery and the lives of highland communities.',
    'Sa Pa được biết đến với địa hình núi cao, những thung lũng và ruộng bậc thang thay đổi màu sắc theo mùa canh tác. Khu vực Fansipan và các tuyến đi bộ qua làng bản mang đến những góc nhìn khác nhau về cảnh quan vùng cao.

Đây cũng là nơi du khách có thể tìm hiểu đời sống của nhiều cộng đồng với phong tục và sinh hoạt riêng. Trải nghiệm tại một bản làng cần gắn với sự tôn trọng người dân và không gian sống của họ.

Hãy hỏi trước khi chụp ảnh người khác, xin phép khi vào nhà và chuẩn bị trang phục phù hợp với thời tiết.',
    'Sa Pa features mountain valleys and terraced fields that change with the farming seasons. Fansipan and village walking routes offer different perspectives on the highland scenery.

The area is home to communities with distinct customs and daily routines. Visiting a village is an opportunity for respectful cultural exchange rather than treating residents'' lives as a display.

Ask before photographing people or entering homes, and prepare clothing suitable for mountain weather.',
    'https://images.vietnam.travel/2021-05/Sapa%20Travel%20Guide%20Vietnam%20Tourism.jpg',
    'PUBLISHED',
    CURRENT_TIMESTAMP(6)
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM destinations WHERE slug = 'sa-pa'
);

-- Destination: Hà Giang (ha-giang) [NORTH]
INSERT INTO destinations (
    name_vi, name_en, slug, region,
    short_description_vi, short_description_en,
    description_vi, description_en,
    image_url, status, published_at
)
SELECT
    'Hà Giang',
    'Ha Giang',
    'ha-giang',
    'NORTH',
    'Khám phá cao nguyên đá Đồng Văn, đèo Mã Pí Lèng và cảnh quan sông Nho Quế.',
    'Discover the Dong Van highlands, Ma Pi Leng Pass and the Nho Que River landscape.',
    'Vùng Hà Giang nổi bật với địa hình núi đá, những con đường đèo và các thung lũng nằm giữa không gian rộng lớn. Đồng Văn, Mã Pí Lèng và sông Nho Quế là những địa danh tiêu biểu gắn với cảnh quan nơi đây.

Bên cạnh thiên nhiên, các thị trấn vùng cao và làng bản mang đến cơ hội tìm hiểu đời sống cộng đồng. Mỗi nơi có phong tục và cách sinh hoạt riêng, vì vậy việc giao tiếp nên bắt đầu bằng thái độ cởi mở và tôn trọng.

Khi di chuyển trên đường núi, hãy sử dụng phương tiện phù hợp và làm theo hướng dẫn của người tổ chức chuyến đi.',
    'The Ha Giang highlands are characterised by rocky mountains, winding passes and deep valleys. Dong Van, Ma Pi Leng Pass and the Nho Que River are among the area''s best-known landscapes.

Highland towns and villages also offer opportunities to learn about community life. Customs differ between places, so approach each visit with openness and respect.

Choose transport appropriate for mountain roads and follow the guidance of your trip organiser.',
    'https://images.vietnam.travel/2021-05/Ha%20Giang%20Travel%20Guide%20Vietnam%20Tourism.jpg',
    'PUBLISHED',
    CURRENT_TIMESTAMP(6)
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM destinations WHERE slug = 'ha-giang'
);

-- Destination: Phong Nha – Kẻ Bàng (phong-nha-ke-bang) [CENTRAL]
INSERT INTO destinations (
    name_vi, name_en, slug, region,
    short_description_vi, short_description_en,
    description_vi, description_en,
    image_url, status, published_at
)
SELECT
    'Phong Nha – Kẻ Bàng',
    'Phong Nha – Ke Bang',
    'phong-nha-ke-bang',
    'CENTRAL',
    'Tìm hiểu thế giới hang động, núi đá vôi và cảnh quan thiên nhiên của Phong Nha.',
    'Discover caves, limestone mountains and the natural landscapes of Phong Nha.',
    'Phong Nha – Kẻ Bàng được biết đến với hệ thống hang động nằm trong vùng núi đá vôi và cảnh quan rừng tự nhiên. Những không gian bên trong hang mang đến trải nghiệm khác biệt với ánh sáng, cấu trúc đá và địa hình phong phú.

Khu vực Phong Nha còn có những tuyến đường làng và không gian ven sông, phù hợp để tìm hiểu đời sống địa phương. Các hoạt động tham quan có mức độ vận động và yêu cầu chuẩn bị khác nhau.

Hãy lựa chọn chương trình phù hợp với thể lực, đi cùng đơn vị tổ chức có hướng dẫn và không chạm hoặc làm hư hại cấu trúc tự nhiên trong hang.',
    'Phong Nha – Ke Bang is known for cave systems within a landscape of limestone mountains and natural forest. Underground spaces reveal varied rock formations, lighting conditions and terrain.

Village roads and riverside areas provide another perspective on local life. Cave visits range from accessible sightseeing to more demanding activities.

Choose a programme suited to your fitness, follow your guide and avoid touching or damaging natural formations.',
    'https://images.vietnam.travel/2018-11/phongnhavietnamtourism.jpg',
    'PUBLISHED',
    CURRENT_TIMESTAMP(6)
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM destinations WHERE slug = 'phong-nha-ke-bang'
);

-- Destination: Huế (hue) [CENTRAL]
INSERT INTO destinations (
    name_vi, name_en, slug, region,
    short_description_vi, short_description_en,
    description_vi, description_en,
    image_url, status, published_at
)
SELECT
    'Huế',
    'Hue',
    'hue',
    'CENTRAL',
    'Khám phá di sản triều Nguyễn, sông Hương và những nét văn hóa của cố đô.',
    'Discover Nguyen dynasty heritage, the Perfume River and the culture of the former imperial capital.',
    'Huế gắn với di sản triều Nguyễn qua hệ thống cung điện, thành quách và lăng tẩm. Đại Nội cùng các lăng vua là những không gian giúp du khách hình dung về kiến trúc và đời sống cung đình.

Sông Hương và những khu phố bên sông góp phần tạo nên cảnh quan đặc trưng của cố đô. Ẩm thực cũng là một nét nổi bật, với cách chế biến và trình bày đa dạng từ món ăn dân dã đến những bữa ăn cầu kỳ.

Khi tham quan di tích, hãy giữ trật tự và tuân thủ quy định. Trong giao tiếp, bạn có thể gặp cách phát âm hoặc cách nói địa phương khác với tiếng Việt phổ thông.',
    'Hue''s Nguyen dynasty heritage is reflected in its citadel, palaces and royal tombs. These sites introduce visitors to imperial architecture and court life.

The Perfume River and riverside neighbourhoods contribute to the city''s distinctive setting. Food is another important part of the experience, ranging from everyday dishes to elaborate meals.

Respect the rules at historic sites. In conversation, you may encounter pronunciation and expressions that differ from standard Vietnamese.',
    'https://images.vietnam.travel/2021-05/Hue%20Travel%20Guide%20Vietnam%20Tourism_0.jpg',
    'PUBLISHED',
    CURRENT_TIMESTAMP(6)
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM destinations WHERE slug = 'hue'
);

-- Destination: Đà Nẵng (da-nang) [CENTRAL]
INSERT INTO destinations (
    name_vi, name_en, slug, region,
    short_description_vi, short_description_en,
    description_vi, description_en,
    image_url, status, published_at
)
SELECT
    'Đà Nẵng',
    'Da Nang',
    'da-nang',
    'CENTRAL',
    'Trải nghiệm biển Mỹ Khê, bán đảo Sơn Trà và cảnh quan Ngũ Hành Sơn.',
    'Experience My Khe Beach, Son Tra Peninsula and the Marble Mountains.',
    'Đà Nẵng kết hợp không gian đô thị với những bãi biển dài và cảnh quan núi gần biển. Mỹ Khê là điểm đến quen thuộc để đi dạo và tận hưởng không khí ven bờ, trong khi khu vực Sơn Trà mang đến những góc nhìn khác về thành phố.

Ngũ Hành Sơn có các ngọn núi, hang động và nơi thờ tự, phù hợp để tìm hiểu cảnh quan cùng những yếu tố văn hóa địa phương. Các quán ăn và khu chợ cũng là nơi quan sát nhịp sống thường ngày.

Khi tham quan biển, núi hoặc chùa, hãy chú ý biển hướng dẫn, trang phục và quy định của từng địa điểm.',
    'Da Nang combines city life with long beaches and nearby mountain scenery. My Khe is a familiar place for seaside walks, while Son Tra offers different views of the coastal landscape.

The Marble Mountains contain caves, viewpoints and religious sites. Local markets and small restaurants provide opportunities to observe everyday life.

Follow signs and local rules at beaches, mountain paths and temples, and dress appropriately for each setting.',
    'https://images.vietnam.travel/2018-10/danang%20travel%20guide.jpg',
    'PUBLISHED',
    CURRENT_TIMESTAMP(6)
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM destinations WHERE slug = 'da-nang'
);

-- Destination: Hội An (hoi-an) [CENTRAL]
INSERT INTO destinations (
    name_vi, name_en, slug, region,
    short_description_vi, short_description_en,
    description_vi, description_en,
    image_url, status, published_at
)
SELECT
    'Hội An',
    'Hoi An',
    'hoi-an',
    'CENTRAL',
    'Khám phá phố cổ, những ngôi nhà truyền thống và dấu ấn giao thương bên sông Thu Bồn.',
    'Explore the Ancient Town, traditional houses and trading heritage beside the Thu Bon River.',
    'Hội An lưu giữ dấu ấn của một thương cảng lịch sử qua những dãy nhà, hội quán và các con đường nhỏ. Kiến trúc trong phố cổ thể hiện sự giao thoa giữa truyền thống địa phương và ảnh hưởng từ những cộng đồng từng đến giao thương.

Chùa Cầu, những ngôi nhà khung gỗ và không gian bên sông Thu Bồn là các nét đặc trưng của điểm đến. Dạo bộ giúp du khách quan sát chi tiết kiến trúc và cách các cửa hàng gắn với đời sống phố cổ.

Khi tham quan, hãy tôn trọng không gian ở của cư dân, hỏi trước khi chụp ảnh trong cửa hàng và giữ gìn các công trình.',
    'Hoi An preserves the character of a historic trading port through its houses, assembly halls and narrow streets. Its architecture reflects local traditions alongside influences from communities involved in international trade.

The Japanese Covered Bridge, timber-framed houses and Thu Bon River setting are distinctive features. Walking offers a closer view of the town''s buildings and shops.

Respect residents'' homes, ask before taking photographs inside shops and help protect historic structures.',
    'https://images.vietnam.travel/2021-12/shutterstock_1506184586_resize_0.jpg',
    'PUBLISHED',
    CURRENT_TIMESTAMP(6)
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM destinations WHERE slug = 'hoi-an'
);

-- Destination: Nha Trang (nha-trang) [CENTRAL]
INSERT INTO destinations (
    name_vi, name_en, slug, region,
    short_description_vi, short_description_en,
    description_vi, description_en,
    image_url, status, published_at
)
SELECT
    'Nha Trang',
    'Nha Trang',
    'nha-trang',
    'CENTRAL',
    'Khám phá thành phố biển, ẩm thực hải sản và di sản Chăm tại tháp Bà Ponagar.',
    'Discover coastal life, seafood and Cham heritage at the Po Nagar Towers.',
    'Nha Trang nổi bật với bờ biển, không gian ven vịnh và các hoạt động gắn với biển đảo. Những tuyến đường gần biển, nhà hàng hải sản và khu chợ tạo nên nhịp sống đặc trưng của một điểm đến ven bờ.

Bên cạnh trải nghiệm biển, tháp Bà Ponagar mang đến góc nhìn về di sản Chăm và đời sống tín ngưỡng địa phương. Đây vẫn là không gian có ý nghĩa tâm linh, vì vậy việc tham quan cần đi cùng sự tôn trọng.

Du khách nên hỏi rõ giá và dịch vụ trước khi sử dụng, đồng thời tuân thủ hướng dẫn khi tham gia các hoạt động trên biển.',
    'Nha Trang is known for its coastline, bay views and island-related activities. Seafront streets, seafood restaurants and markets offer a glimpse of coastal life.

The Po Nagar Towers introduce visitors to Cham heritage and local spiritual traditions. The complex remains a place of worship and should be approached respectfully.

Confirm prices and services before making purchases, and follow instructions during marine activities.',
    'https://images.vietnam.travel/2021-05/Nha%20Trang%20Travel%20Guide%20Vietnam%20Tourism.jpg',
    'PUBLISHED',
    CURRENT_TIMESTAMP(6)
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM destinations WHERE slug = 'nha-trang'
);

-- Destination: Đà Lạt (da-lat) [CENTRAL]
INSERT INTO destinations (
    name_vi, name_en, slug, region,
    short_description_vi, short_description_en,
    description_vi, description_en,
    image_url, status, published_at
)
SELECT
    'Đà Lạt',
    'Da Lat',
    'da-lat',
    'CENTRAL',
    'Tận hưởng không khí cao nguyên, hồ Xuân Hương, những khu vườn và chợ địa phương.',
    'Enjoy highland weather, Xuan Huong Lake, gardens and local markets.',
    'Đà Lạt mang đặc trưng của một điểm đến cao nguyên với không khí mát, những khoảng xanh và cảnh quan đồi núi. Hồ Xuân Hương là một không gian quen thuộc trong thành phố, phù hợp để đi dạo và quan sát nhịp sống xung quanh.

Các khu vườn, chợ hoa và nông sản giúp du khách tìm hiểu mối liên hệ giữa đời sống đô thị với hoạt động trồng trọt. Nhà ga và một số công trình kiến trúc cũng góp phần tạo nên diện mạo riêng của Đà Lạt.

Khi đến vườn hoặc cơ sở sản xuất, hãy xin phép trước khi vào và hỏi rõ quy định tham quan.',
    'Da Lat offers a highland setting with cool weather, green spaces and surrounding hills. Xuan Huong Lake is a familiar place for walks and observing city life.

Gardens, flower stalls and produce markets reveal the relationship between the city and local farming. The railway station and distinctive buildings add to its architectural character.

Ask permission before entering gardens or production areas, and check the visitor rules.',
    'https://images.vietnam.travel/2021-05/Da%20Lat%20Travel%20Guide%20Vietnam%20Tourism.jpg',
    'PUBLISHED',
    CURRENT_TIMESTAMP(6)
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM destinations WHERE slug = 'da-lat'
);

-- Destination: Thành phố Hồ Chí Minh (thanh-pho-ho-chi-minh) [SOUTH]
INSERT INTO destinations (
    name_vi, name_en, slug, region,
    short_description_vi, short_description_en,
    description_vi, description_en,
    image_url, status, published_at
)
SELECT
    'Thành phố Hồ Chí Minh',
    'Ho Chi Minh City',
    'thanh-pho-ho-chi-minh',
    'SOUTH',
    'Khám phá đô thị sôi động, các công trình lịch sử, khu chợ và ẩm thực đa dạng.',
    'Explore a lively city with historic landmarks, markets and diverse food.',
    'Thành phố Hồ Chí Minh có nhịp sống đô thị sôi động, nơi các công trình lịch sử nằm xen giữa những khu phố hiện đại. Bưu điện Trung tâm, Nhà hát Thành phố và khu vực Đồng Khởi là những địa điểm giúp du khách quan sát diện mạo kiến trúc của thành phố.

Chợ Bến Thành cùng các quán ăn và cửa hàng mang đến cơ hội tìm hiểu hoạt động mua bán, ẩm thực và cách giao tiếp thường ngày. Trải nghiệm giữa các khu phố có thể khác nhau về không khí và nhịp sinh hoạt.

Khi mua sắm, nên xác nhận giá, số lượng và cách thanh toán để tránh hiểu nhầm.',
    'Ho Chi Minh City brings historic landmarks and modern neighbourhoods together in an energetic urban setting. The Central Post Office, Opera House and Dong Khoi area offer different perspectives on its architecture.

Ben Thanh Market, restaurants and shops introduce visitors to trading, food and everyday conversation. Different neighbourhoods have their own atmosphere and routines.

When shopping, confirm the price, quantity and payment method to avoid misunderstandings.',
    'https://images.vietnam.travel/2017-07/vietnam-tourism-4.jpg',
    'PUBLISHED',
    CURRENT_TIMESTAMP(6)
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM destinations WHERE slug = 'thanh-pho-ho-chi-minh'
);

-- Destination: Cần Thơ (can-tho) [SOUTH]
INSERT INTO destinations (
    name_vi, name_en, slug, region,
    short_description_vi, short_description_en,
    description_vi, description_en,
    image_url, status, published_at
)
SELECT
    'Cần Thơ',
    'Can Tho',
    'can-tho',
    'SOUTH',
    'Tìm hiểu chợ nổi Cái Răng, đời sống sông nước và văn hóa miệt vườn.',
    'Discover Cai Rang Floating Market, river life and orchard communities.',
    'Cần Thơ là điểm đến tiêu biểu để tìm hiểu đời sống sông nước ở đồng bằng sông Cửu Long. Chợ nổi Cái Răng cho thấy hình thức giao thương trên ghe thuyền, với nông sản và những hoạt động phục vụ sinh hoạt buổi sáng.

Không gian ven sông, các cù lao và vườn cây mang đến góc nhìn khác về đời sống địa phương. Du khách có thể quan sát cách người dân gắn hoạt động sản xuất, đi lại và ăn uống với hệ thống sông rạch.

Khi thuê thuyền hoặc tham quan vườn, hãy hỏi rõ tuyến đi, thời lượng, chi phí và những dịch vụ được bao gồm.',
    'Can Tho offers an introduction to river-based life in the Mekong Delta. Cai Rang Floating Market illustrates trading by boat, with agricultural produce and services supporting the morning''s activity.

Riverside areas, islets and orchards reveal how transport, food and production connect with the waterways.

Before hiring a boat or visiting an orchard, confirm the route, duration, price and included services.',
    'https://images.vietnam.travel/2021-05/Can%20Tho%20Travel%20Guide%20Vietnam%20Tourism_2.jpg',
    'PUBLISHED',
    CURRENT_TIMESTAMP(6)
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM destinations WHERE slug = 'can-tho'
);

-- Destination: Phú Quốc (phu-quoc) [SOUTH]
INSERT INTO destinations (
    name_vi, name_en, slug, region,
    short_description_vi, short_description_en,
    description_vi, description_en,
    image_url, status, published_at
)
SELECT
    'Phú Quốc',
    'Phu Quoc',
    'phu-quoc',
    'SOUTH',
    'Khám phá bãi biển, đời sống làng chài và không gian chợ đêm trên đảo.',
    'Discover beaches, fishing communities and the island''s night market.',
    'Phú Quốc được biết đến với những bãi biển và cảnh quan đảo, đồng thời có đời sống gắn với đánh bắt và sản xuất nông nghiệp. Bãi Sao là một trong những địa danh quen thuộc khi nhắc đến trải nghiệm biển tại đây.

Bên cạnh thời gian nghỉ ngơi ven bờ, du khách có thể tìm hiểu không khí mua bán ở chợ đêm và đời sống của các cộng đồng làm nghề biển. Hải sản và những sản vật địa phương giúp giới thiệu thêm về sinh hoạt trên đảo.

Khi chọn dịch vụ, hãy hỏi rõ giá và điều kiện sử dụng; khi tham quan biển, giữ vệ sinh và tôn trọng môi trường tự nhiên.',
    'Phu Quoc is known for its beaches and island landscapes, alongside communities involved in fishing and agriculture. Sao Beach is one of its familiar coastal attractions.

The night market and fishing communities offer another perspective on island life. Seafood and local produce introduce visitors to everyday food and livelihoods.

Check service prices and conditions before booking, and help protect the natural environment during beach visits.',
    'https://images.vietnam.travel/2021-05/Phu%20Quoc%20Travel%20Guide%20Vietnam%20Tourism_0.jpg',
    'PUBLISHED',
    CURRENT_TIMESTAMP(6)
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM destinations WHERE slug = 'phu-quoc'
);

-- Destination: Côn Đảo (con-dao) [SOUTH]
INSERT INTO destinations (
    name_vi, name_en, slug, region,
    short_description_vi, short_description_en,
    description_vi, description_en,
    image_url, status, published_at
)
SELECT
    'Côn Đảo',
    'Con Dao',
    'con-dao',
    'SOUTH',
    'Tìm hiểu cảnh quan quần đảo, những bãi biển và trải nghiệm thiên nhiên ven biển.',
    'Discover an island landscape with beaches and coastal nature experiences.',
    'Côn Đảo là một quần đảo ngoài khơi phía Nam, được biết đến với cảnh quan biển và những không gian thiên nhiên yên tĩnh. Bãi Đầm Trầu và các khu vực ven bờ mang đến những góc nhìn khác nhau về biển đảo.

Các hoạt động tham quan có thể kết hợp đi bộ, tìm hiểu cảnh quan và trải nghiệm môi trường biển theo chương trình phù hợp. Nhịp sinh hoạt ở đây cũng tạo cơ hội quan sát đời sống trên đảo, khác với những đô thị đông đúc.

Hãy tuân thủ quy định bảo tồn, không lấy sinh vật hoặc vật thể tự nhiên và thực hiện đúng hướng dẫn của đơn vị tổ chức.',
    'Con Dao is an archipelago off southern Vietnam, known for its coastal scenery and quieter natural settings. Dam Trau Beach and other shoreline areas offer different views of the islands.

Visits may combine walking, landscape exploration and organised marine activities. Island routines also provide a contrast with life in larger cities.

Follow conservation rules, leave wildlife and natural objects undisturbed, and respect your organiser''s instructions.',
    'https://images.vietnam.travel/2021-05/Con%20Dao%20Travel%20Guide%20Vietnam%20Tourism.jpg',
    'PUBLISHED',
    CURRENT_TIMESTAMP(6)
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM destinations WHERE slug = 'con-dao'
);
