-- Replace only exact reference suffixes; original sources retained in comments.
-- tet-truyen-thong-ha-noi / content
-- ## Nguồn tham khảo và ghi nhận hình ảnh
-- 
-- 1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – A Traveller’s Guide to Tet Holiday: https://vietnam.travel/things-to-do/tet-vietnam-lunar-new-year/ (truy cập ngày 12/12/2026)
-- 2. Cục Du lịch Quốc gia Việt Nam – Ha Noi City Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ha-noi/ (truy cập ngày 12/12/2026)
-- 3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Tết Nguyên Đán: https://vi.wikipedia.org/wiki/T%E1%BA%BFt_Nguy%C3%AAn_%C4%90%C3%A1n (truy cập ngày 12/12/2026)
-- 
-- Hình ảnh minh họa: "Tet Hanoi.JPG" — Tác giả: Chrisvomberg — Giấy phép: CC BY-SA 3.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Tet_Hanoi.JPG (kiểm chứng ngày 12/12/2026).
UPDATE culture_articles SET content = REPLACE(content, '## Nguồn tham khảo và ghi nhận hình ảnh

1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – A Traveller’s Guide to Tet Holiday: https://vietnam.travel/things-to-do/tet-vietnam-lunar-new-year/ (truy cập ngày 12/12/2026)
2. Cục Du lịch Quốc gia Việt Nam – Ha Noi City Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ha-noi/ (truy cập ngày 12/12/2026)
3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Tết Nguyên Đán: https://vi.wikipedia.org/wiki/T%E1%BA%BFt_Nguy%C3%AAn_%C4%90%C3%A1n (truy cập ngày 12/12/2026)

Hình ảnh minh họa: "Tet Hanoi.JPG" — Tác giả: Chrisvomberg — Giấy phép: CC BY-SA 3.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Tet_Hanoi.JPG (kiểm chứng ngày 12/12/2026).', '*Ảnh: [Chrisvomberg](https://commons.wikimedia.org/wiki/File:Tet_Hanoi.JPG) · [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).*'), updated_at = updated_at WHERE id = 'tet-truyen-thong-ha-noi';
-- tet-truyen-thong-ha-noi / content_vi
-- ## Nguồn tham khảo và ghi nhận hình ảnh
-- 
-- 1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – A Traveller’s Guide to Tet Holiday: https://vietnam.travel/things-to-do/tet-vietnam-lunar-new-year/ (truy cập ngày 12/12/2026)
-- 2. Cục Du lịch Quốc gia Việt Nam – Ha Noi City Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ha-noi/ (truy cập ngày 12/12/2026)
-- 3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Tết Nguyên Đán: https://vi.wikipedia.org/wiki/T%E1%BA%BFt_Nguy%C3%AAn_%C4%90%C3%A1n (truy cập ngày 12/12/2026)
-- 
-- Hình ảnh minh họa: "Tet Hanoi.JPG" — Tác giả: Chrisvomberg — Giấy phép: CC BY-SA 3.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Tet_Hanoi.JPG (kiểm chứng ngày 12/12/2026).
UPDATE culture_articles SET content_vi = REPLACE(content_vi, '## Nguồn tham khảo và ghi nhận hình ảnh

1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – A Traveller’s Guide to Tet Holiday: https://vietnam.travel/things-to-do/tet-vietnam-lunar-new-year/ (truy cập ngày 12/12/2026)
2. Cục Du lịch Quốc gia Việt Nam – Ha Noi City Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ha-noi/ (truy cập ngày 12/12/2026)
3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Tết Nguyên Đán: https://vi.wikipedia.org/wiki/T%E1%BA%BFt_Nguy%C3%AAn_%C4%90%C3%A1n (truy cập ngày 12/12/2026)

Hình ảnh minh họa: "Tet Hanoi.JPG" — Tác giả: Chrisvomberg — Giấy phép: CC BY-SA 3.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Tet_Hanoi.JPG (kiểm chứng ngày 12/12/2026).', '*Ảnh: [Chrisvomberg](https://commons.wikimedia.org/wiki/File:Tet_Hanoi.JPG) · [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).*'), updated_at = updated_at WHERE id = 'tet-truyen-thong-ha-noi';
-- tet-truyen-thong-ha-noi / content_en
-- ## Verified References and Image Attribution
-- 
-- 1. Vietnam National Authority of Tourism – A Traveller’s Guide to Tet Holiday: https://vietnam.travel/things-to-do/tet-vietnam-lunar-new-year/ (accessed 2026-12-12)
-- 2. Vietnam National Authority of Tourism – Ha Noi City Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ha-noi/ (accessed 2026-12-12)
-- 3. Vietnamese Wikipedia – Tết Nguyên Đán (Lunar New Year Traditions): https://vi.wikipedia.org/wiki/T%E1%BA%BFt_Nguy%C3%AAn_%C4%90%C3%A1n (accessed 2026-12-12)
-- 
-- Image attribution: "Tet Hanoi.JPG" — Author: Chrisvomberg — License: CC BY-SA 3.0 — Wikimedia Commons source: https://commons.wikimedia.org/wiki/File:Tet_Hanoi.JPG (verified 2026-12-12).
UPDATE culture_articles SET content_en = REPLACE(content_en, '## Verified References and Image Attribution

1. Vietnam National Authority of Tourism – A Traveller’s Guide to Tet Holiday: https://vietnam.travel/things-to-do/tet-vietnam-lunar-new-year/ (accessed 2026-12-12)
2. Vietnam National Authority of Tourism – Ha Noi City Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ha-noi/ (accessed 2026-12-12)
3. Vietnamese Wikipedia – Tết Nguyên Đán (Lunar New Year Traditions): https://vi.wikipedia.org/wiki/T%E1%BA%BFt_Nguy%C3%AAn_%C4%90%C3%A1n (accessed 2026-12-12)

Image attribution: "Tet Hanoi.JPG" — Author: Chrisvomberg — License: CC BY-SA 3.0 — Wikimedia Commons source: https://commons.wikimedia.org/wiki/File:Tet_Hanoi.JPG (verified 2026-12-12).', '*Image: [Chrisvomberg](https://commons.wikimedia.org/wiki/File:Tet_Hanoi.JPG) · [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).*'), updated_at = updated_at WHERE id = 'tet-truyen-thong-ha-noi';
-- bi-quyet-pho-ha-noi / content
-- ## Nguồn tham khảo và ghi nhận hình ảnh
-- 
-- 1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – The Story of Vietnamese Pho: https://vietnam.travel/things-to-do/history-pho/ (truy cập ngày 12/12/2026)
-- 2. Cục Di sản văn hóa – Bộ Văn hóa, Thể thao và Du lịch: https://dsvh.gov.vn/ (truy cập ngày 12/12/2026)
-- 3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Phở: https://vi.wikipedia.org/wiki/Ph%E1%BB%9F (truy cập ngày 12/12/2026)
-- 
-- Hình ảnh minh họa: "Phở bò, Cầu Giấy, Hà Nội.jpg" — Tác giả: Codename5281 — Giấy phép: CC BY-SA 3.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Ph%E1%BB%9F_b%C3%B2,_C%E1%BA%A7u_Gi%E1%BA%A5y,_H%C3%A0_N%E1%BB%99i.jpg (kiểm chứng ngày 12/12/2026).
UPDATE culture_articles SET content = REPLACE(content, '## Nguồn tham khảo và ghi nhận hình ảnh

1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – The Story of Vietnamese Pho: https://vietnam.travel/things-to-do/history-pho/ (truy cập ngày 12/12/2026)
2. Cục Di sản văn hóa – Bộ Văn hóa, Thể thao và Du lịch: https://dsvh.gov.vn/ (truy cập ngày 12/12/2026)
3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Phở: https://vi.wikipedia.org/wiki/Ph%E1%BB%9F (truy cập ngày 12/12/2026)

Hình ảnh minh họa: "Phở bò, Cầu Giấy, Hà Nội.jpg" — Tác giả: Codename5281 — Giấy phép: CC BY-SA 3.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Ph%E1%BB%9F_b%C3%B2,_C%E1%BA%A7u_Gi%E1%BA%A5y,_H%C3%A0_N%E1%BB%99i.jpg (kiểm chứng ngày 12/12/2026).', '*Ảnh: [Codename5281](https://commons.wikimedia.org/wiki/File:Ph%E1%BB%9F_b%C3%B2,_C%E1%BA%A7u_Gi%E1%BA%A5y,_H%C3%A0_N%E1%BB%99i.jpg) · [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).*'), updated_at = updated_at WHERE id = 'bi-quyet-pho-ha-noi';
-- bi-quyet-pho-ha-noi / content_vi
-- ## Nguồn tham khảo và ghi nhận hình ảnh
-- 
-- 1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – The Story of Vietnamese Pho: https://vietnam.travel/things-to-do/history-pho/ (truy cập ngày 12/12/2026)
-- 2. Cục Di sản văn hóa – Bộ Văn hóa, Thể thao và Du lịch: https://dsvh.gov.vn/ (truy cập ngày 12/12/2026)
-- 3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Phở: https://vi.wikipedia.org/wiki/Ph%E1%BB%9F (truy cập ngày 12/12/2026)
-- 
-- Hình ảnh minh họa: "Phở bò, Cầu Giấy, Hà Nội.jpg" — Tác giả: Codename5281 — Giấy phép: CC BY-SA 3.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Ph%E1%BB%9F_b%C3%B2,_C%E1%BA%A7u_Gi%E1%BA%A5y,_H%C3%A0_N%E1%BB%99i.jpg (kiểm chứng ngày 12/12/2026).
UPDATE culture_articles SET content_vi = REPLACE(content_vi, '## Nguồn tham khảo và ghi nhận hình ảnh

1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – The Story of Vietnamese Pho: https://vietnam.travel/things-to-do/history-pho/ (truy cập ngày 12/12/2026)
2. Cục Di sản văn hóa – Bộ Văn hóa, Thể thao và Du lịch: https://dsvh.gov.vn/ (truy cập ngày 12/12/2026)
3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Phở: https://vi.wikipedia.org/wiki/Ph%E1%BB%9F (truy cập ngày 12/12/2026)

Hình ảnh minh họa: "Phở bò, Cầu Giấy, Hà Nội.jpg" — Tác giả: Codename5281 — Giấy phép: CC BY-SA 3.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Ph%E1%BB%9F_b%C3%B2,_C%E1%BA%A7u_Gi%E1%BA%A5y,_H%C3%A0_N%E1%BB%99i.jpg (kiểm chứng ngày 12/12/2026).', '*Ảnh: [Codename5281](https://commons.wikimedia.org/wiki/File:Ph%E1%BB%9F_b%C3%B2,_C%E1%BA%A7u_Gi%E1%BA%A5y,_H%C3%A0_N%E1%BB%99i.jpg) · [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).*'), updated_at = updated_at WHERE id = 'bi-quyet-pho-ha-noi';
-- bi-quyet-pho-ha-noi / content_en
-- ## Verified References and Image Attribution
-- 
-- 1. Vietnam National Authority of Tourism – The Story of Vietnamese Pho: https://vietnam.travel/things-to-do/history-pho/ (accessed 2026-12-12)
-- 2. Department of Cultural Heritage – Ministry of Culture, Sports and Tourism: https://dsvh.gov.vn/ (accessed 2026-12-12)
-- 3. Vietnamese Wikipedia – Phở (History and Regional Styles): https://vi.wikipedia.org/wiki/Ph%E1%BB%9F (accessed 2026-12-12)
-- 
-- Image attribution: "Phở bò, Cầu Giấy, Hà Nội.jpg" — Author: Codename5281 — License: CC BY-SA 3.0 — Wikimedia Commons source: https://commons.wikimedia.org/wiki/File:Ph%E1%BB%9F_b%C3%B2,_C%E1%BA%A7u_Gi%E1%BA%A5y,_H%C3%A0_N%E1%BB%99i.jpg (verified 2026-12-12).
UPDATE culture_articles SET content_en = REPLACE(content_en, '## Verified References and Image Attribution

1. Vietnam National Authority of Tourism – The Story of Vietnamese Pho: https://vietnam.travel/things-to-do/history-pho/ (accessed 2026-12-12)
2. Department of Cultural Heritage – Ministry of Culture, Sports and Tourism: https://dsvh.gov.vn/ (accessed 2026-12-12)
3. Vietnamese Wikipedia – Phở (History and Regional Styles): https://vi.wikipedia.org/wiki/Ph%E1%BB%9F (accessed 2026-12-12)

Image attribution: "Phở bò, Cầu Giấy, Hà Nội.jpg" — Author: Codename5281 — License: CC BY-SA 3.0 — Wikimedia Commons source: https://commons.wikimedia.org/wiki/File:Ph%E1%BB%9F_b%C3%B2,_C%E1%BA%A7u_Gi%E1%BA%A5y,_H%C3%A0_N%E1%BB%99i.jpg (verified 2026-12-12).', '*Image: [Codename5281](https://commons.wikimedia.org/wiki/File:Ph%E1%BB%9F_b%C3%B2,_C%E1%BA%A7u_Gi%E1%BA%A5y,_H%C3%A0_N%E1%BB%99i.jpg) · [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).*'), updated_at = updated_at WHERE id = 'bi-quyet-pho-ha-noi';
-- lang-chai-cua-van-ha-long / content
-- ## Nguồn tham khảo và ghi nhận hình ảnh
-- 
-- 1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Ha Long Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ha-long/ (truy cập ngày 12/12/2026)
-- 2. Cục Di sản văn hóa – Bộ Văn hóa, Thể thao và Du lịch: https://dsvh.gov.vn/ (truy cập ngày 12/12/2026)
-- 3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Vịnh Hạ Long: https://vi.wikipedia.org/wiki/V%E1%BB%8Bnh_H%E1%BA%A1_Long (truy cập ngày 12/12/2026)
-- 
-- Hình ảnh minh họa: "Cua Van Floating Village.jpg" — Tác giả: David Stanley — Giấy phép: CC BY 4.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Cua_Van_Floating_Village.jpg (kiểm chứng ngày 12/12/2026).
UPDATE culture_articles SET content = REPLACE(content, '## Nguồn tham khảo và ghi nhận hình ảnh

1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Ha Long Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ha-long/ (truy cập ngày 12/12/2026)
2. Cục Di sản văn hóa – Bộ Văn hóa, Thể thao và Du lịch: https://dsvh.gov.vn/ (truy cập ngày 12/12/2026)
3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Vịnh Hạ Long: https://vi.wikipedia.org/wiki/V%E1%BB%8Bnh_H%E1%BA%A1_Long (truy cập ngày 12/12/2026)

Hình ảnh minh họa: "Cua Van Floating Village.jpg" — Tác giả: David Stanley — Giấy phép: CC BY 4.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Cua_Van_Floating_Village.jpg (kiểm chứng ngày 12/12/2026).', '*Ảnh: [David Stanley](https://commons.wikimedia.org/wiki/File:Cua_Van_Floating_Village.jpg) · [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).*'), updated_at = updated_at WHERE id = 'lang-chai-cua-van-ha-long';
-- lang-chai-cua-van-ha-long / content_vi
-- ## Nguồn tham khảo và ghi nhận hình ảnh
-- 
-- 1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Ha Long Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ha-long/ (truy cập ngày 12/12/2026)
-- 2. Cục Di sản văn hóa – Bộ Văn hóa, Thể thao và Du lịch: https://dsvh.gov.vn/ (truy cập ngày 12/12/2026)
-- 3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Vịnh Hạ Long: https://vi.wikipedia.org/wiki/V%E1%BB%8Bnh_H%E1%BA%A1_Long (truy cập ngày 12/12/2026)
-- 
-- Hình ảnh minh họa: "Cua Van Floating Village.jpg" — Tác giả: David Stanley — Giấy phép: CC BY 4.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Cua_Van_Floating_Village.jpg (kiểm chứng ngày 12/12/2026).
UPDATE culture_articles SET content_vi = REPLACE(content_vi, '## Nguồn tham khảo và ghi nhận hình ảnh

1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Ha Long Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ha-long/ (truy cập ngày 12/12/2026)
2. Cục Di sản văn hóa – Bộ Văn hóa, Thể thao và Du lịch: https://dsvh.gov.vn/ (truy cập ngày 12/12/2026)
3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Vịnh Hạ Long: https://vi.wikipedia.org/wiki/V%E1%BB%8Bnh_H%E1%BA%A1_Long (truy cập ngày 12/12/2026)

Hình ảnh minh họa: "Cua Van Floating Village.jpg" — Tác giả: David Stanley — Giấy phép: CC BY 4.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Cua_Van_Floating_Village.jpg (kiểm chứng ngày 12/12/2026).', '*Ảnh: [David Stanley](https://commons.wikimedia.org/wiki/File:Cua_Van_Floating_Village.jpg) · [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).*'), updated_at = updated_at WHERE id = 'lang-chai-cua-van-ha-long';
-- lang-chai-cua-van-ha-long / content_en
-- ## Verified References and Image Attribution
-- 
-- 1. Vietnam National Authority of Tourism – Ha Long Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ha-long/ (accessed 2026-12-12)
-- 2. Department of Cultural Heritage – Ministry of Culture, Sports and Tourism: https://dsvh.gov.vn/ (accessed 2026-12-12)
-- 3. Vietnamese Wikipedia – Ha Long Bay Heritage and Communities: https://vi.wikipedia.org/wiki/V%E1%BB%8Bnh_H%E1%BA%A1_Long (accessed 2026-12-12)
-- 
-- Image attribution: "Cua Van Floating Village.jpg" — Author: David Stanley — License: CC BY 4.0 — Wikimedia Commons source: https://commons.wikimedia.org/wiki/File:Cua_Van_Floating_Village.jpg (verified 2026-12-12).
UPDATE culture_articles SET content_en = REPLACE(content_en, '## Verified References and Image Attribution

1. Vietnam National Authority of Tourism – Ha Long Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ha-long/ (accessed 2026-12-12)
2. Department of Cultural Heritage – Ministry of Culture, Sports and Tourism: https://dsvh.gov.vn/ (accessed 2026-12-12)
3. Vietnamese Wikipedia – Ha Long Bay Heritage and Communities: https://vi.wikipedia.org/wiki/V%E1%BB%8Bnh_H%E1%BA%A1_Long (accessed 2026-12-12)

Image attribution: "Cua Van Floating Village.jpg" — Author: David Stanley — License: CC BY 4.0 — Wikimedia Commons source: https://commons.wikimedia.org/wiki/File:Cua_Van_Floating_Village.jpg (verified 2026-12-12).', '*Image: [David Stanley](https://commons.wikimedia.org/wiki/File:Cua_Van_Floating_Village.jpg) · [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).*'), updated_at = updated_at WHERE id = 'lang-chai-cua-van-ha-long';
-- nghe-cha-muc-gia-tay-ha-long / content
-- ## Nguồn tham khảo và ghi nhận hình ảnh
-- 
-- 1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Ha Long Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ha-long/ (truy cập ngày 12/12/2026)
-- 2. Cổng thông tin Cục Du lịch Quốc gia Việt Nam: https://vietnamtourism.gov.vn/ (truy cập ngày 12/12/2026)
-- 3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Chả mực: https://vi.wikipedia.org/wiki/Ch%E1%BA%A3_m%E1%BB%B1c (truy cập ngày 12/12/2026)
-- 
-- Hình ảnh minh họa: "Chả mực.jpg" — Tác giả: Hoangkid (Đặng Thái Hoàng) — Giấy phép: CC BY-SA 4.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Ch%E1%BA%A3_m%E1%BB%B1c.jpg (kiểm chứng ngày 12/12/2026).
UPDATE culture_articles SET content = REPLACE(content, '## Nguồn tham khảo và ghi nhận hình ảnh

1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Ha Long Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ha-long/ (truy cập ngày 12/12/2026)
2. Cổng thông tin Cục Du lịch Quốc gia Việt Nam: https://vietnamtourism.gov.vn/ (truy cập ngày 12/12/2026)
3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Chả mực: https://vi.wikipedia.org/wiki/Ch%E1%BA%A3_m%E1%BB%B1c (truy cập ngày 12/12/2026)

Hình ảnh minh họa: "Chả mực.jpg" — Tác giả: Hoangkid (Đặng Thái Hoàng) — Giấy phép: CC BY-SA 4.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Ch%E1%BA%A3_m%E1%BB%B1c.jpg (kiểm chứng ngày 12/12/2026).', '*Ảnh: [Hoangkid (Đặng Thái Hoàng)](https://commons.wikimedia.org/wiki/File:Ch%E1%BA%A3_m%E1%BB%B1c.jpg) · [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).*'), updated_at = updated_at WHERE id = 'nghe-cha-muc-gia-tay-ha-long';
-- nghe-cha-muc-gia-tay-ha-long / content_vi
-- ## Nguồn tham khảo và ghi nhận hình ảnh
-- 
-- 1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Ha Long Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ha-long/ (truy cập ngày 12/12/2026)
-- 2. Cổng thông tin Cục Du lịch Quốc gia Việt Nam: https://vietnamtourism.gov.vn/ (truy cập ngày 12/12/2026)
-- 3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Chả mực: https://vi.wikipedia.org/wiki/Ch%E1%BA%A3_m%E1%BB%B1c (truy cập ngày 12/12/2026)
-- 
-- Hình ảnh minh họa: "Chả mực.jpg" — Tác giả: Hoangkid (Đặng Thái Hoàng) — Giấy phép: CC BY-SA 4.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Ch%E1%BA%A3_m%E1%BB%B1c.jpg (kiểm chứng ngày 12/12/2026).
UPDATE culture_articles SET content_vi = REPLACE(content_vi, '## Nguồn tham khảo và ghi nhận hình ảnh

1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Ha Long Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ha-long/ (truy cập ngày 12/12/2026)
2. Cổng thông tin Cục Du lịch Quốc gia Việt Nam: https://vietnamtourism.gov.vn/ (truy cập ngày 12/12/2026)
3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Chả mực: https://vi.wikipedia.org/wiki/Ch%E1%BA%A3_m%E1%BB%B1c (truy cập ngày 12/12/2026)

Hình ảnh minh họa: "Chả mực.jpg" — Tác giả: Hoangkid (Đặng Thái Hoàng) — Giấy phép: CC BY-SA 4.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Ch%E1%BA%A3_m%E1%BB%B1c.jpg (kiểm chứng ngày 12/12/2026).', '*Ảnh: [Hoangkid (Đặng Thái Hoàng)](https://commons.wikimedia.org/wiki/File:Ch%E1%BA%A3_m%E1%BB%B1c.jpg) · [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).*'), updated_at = updated_at WHERE id = 'nghe-cha-muc-gia-tay-ha-long';
-- nghe-cha-muc-gia-tay-ha-long / content_en
-- ## Verified References and Image Attribution
-- 
-- 1. Vietnam National Authority of Tourism – Ha Long Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ha-long/ (accessed 2026-12-12)
-- 2. Vietnam National Authority of Tourism Official Portal: https://vietnamtourism.gov.vn/ (accessed 2026-12-12)
-- 3. Vietnamese Wikipedia – Chả mực (Ha Long Hand-Pounded Squid Cake): https://vi.wikipedia.org/wiki/Ch%E1%BA%A3_m%E1%BB%B1c (accessed 2026-12-12)
-- 
-- Image attribution: "Chả mực.jpg" — Author: Hoangkid (Đặng Thái Hoàng) — License: CC BY-SA 4.0 — Wikimedia Commons source: https://commons.wikimedia.org/wiki/File:Ch%E1%BA%A3_m%E1%BB%B1c.jpg (verified 2026-12-12).
UPDATE culture_articles SET content_en = REPLACE(content_en, '## Verified References and Image Attribution

1. Vietnam National Authority of Tourism – Ha Long Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ha-long/ (accessed 2026-12-12)
2. Vietnam National Authority of Tourism Official Portal: https://vietnamtourism.gov.vn/ (accessed 2026-12-12)
3. Vietnamese Wikipedia – Chả mực (Ha Long Hand-Pounded Squid Cake): https://vi.wikipedia.org/wiki/Ch%E1%BA%A3_m%E1%BB%B1c (accessed 2026-12-12)

Image attribution: "Chả mực.jpg" — Author: Hoangkid (Đặng Thái Hoàng) — License: CC BY-SA 4.0 — Wikimedia Commons source: https://commons.wikimedia.org/wiki/File:Ch%E1%BA%A3_m%E1%BB%B1c.jpg (verified 2026-12-12).', '*Image: [Hoangkid (Đặng Thái Hoàng)](https://commons.wikimedia.org/wiki/File:Ch%E1%BA%A3_m%E1%BB%B1c.jpg) · [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).*'), updated_at = updated_at WHERE id = 'nghe-cha-muc-gia-tay-ha-long';
-- co-do-hoa-lu-ninh-binh / content
-- ## Nguồn tham khảo và ghi nhận hình ảnh
-- 
-- 1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Ninh Binh Province Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ninh-binh/ (truy cập ngày 12/12/2026)
-- 2. Cục Di sản văn hóa – Bộ Văn hóa, Thể thao và Du lịch: https://dsvh.gov.vn/ (truy cập ngày 12/12/2026)
-- 3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Cố đô Hoa Lư: https://vi.wikipedia.org/wiki/C%E1%BB%91_%C4%91%C3%B4_Hoa_L%C6%B0 (truy cập ngày 12/12/2026)
-- 
-- Hình ảnh minh họa: "Temple commémoratif au roi Dinh Tien Hoang (Hoa Lu).jpg" — Tác giả: Jean-Pierre Dalbéra — Giấy phép: CC BY 2.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Temple_comm%C3%A9moratif_au_roi_Dinh_Tien_Hoang_(Hoa_Lu).jpg (kiểm chứng ngày 12/12/2026).
UPDATE culture_articles SET content = REPLACE(content, '## Nguồn tham khảo và ghi nhận hình ảnh

1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Ninh Binh Province Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ninh-binh/ (truy cập ngày 12/12/2026)
2. Cục Di sản văn hóa – Bộ Văn hóa, Thể thao và Du lịch: https://dsvh.gov.vn/ (truy cập ngày 12/12/2026)
3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Cố đô Hoa Lư: https://vi.wikipedia.org/wiki/C%E1%BB%91_%C4%91%C3%B4_Hoa_L%C6%B0 (truy cập ngày 12/12/2026)

Hình ảnh minh họa: "Temple commémoratif au roi Dinh Tien Hoang (Hoa Lu).jpg" — Tác giả: Jean-Pierre Dalbéra — Giấy phép: CC BY 2.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Temple_comm%C3%A9moratif_au_roi_Dinh_Tien_Hoang_(Hoa_Lu).jpg (kiểm chứng ngày 12/12/2026).', '*Ảnh: [Jean-Pierre Dalbéra](https://commons.wikimedia.org/wiki/File:Temple_comm%C3%A9moratif_au_roi_Dinh_Tien_Hoang_(Hoa_Lu).jpg) · [CC BY 2.0](https://creativecommons.org/licenses/by/2.0/).*'), updated_at = updated_at WHERE id = 'co-do-hoa-lu-ninh-binh';
-- co-do-hoa-lu-ninh-binh / content_vi
-- ## Nguồn tham khảo và ghi nhận hình ảnh
-- 
-- 1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Ninh Binh Province Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ninh-binh/ (truy cập ngày 12/12/2026)
-- 2. Cục Di sản văn hóa – Bộ Văn hóa, Thể thao và Du lịch: https://dsvh.gov.vn/ (truy cập ngày 12/12/2026)
-- 3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Cố đô Hoa Lư: https://vi.wikipedia.org/wiki/C%E1%BB%91_%C4%91%C3%B4_Hoa_L%C6%B0 (truy cập ngày 12/12/2026)
-- 
-- Hình ảnh minh họa: "Temple commémoratif au roi Dinh Tien Hoang (Hoa Lu).jpg" — Tác giả: Jean-Pierre Dalbéra — Giấy phép: CC BY 2.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Temple_comm%C3%A9moratif_au_roi_Dinh_Tien_Hoang_(Hoa_Lu).jpg (kiểm chứng ngày 12/12/2026).
UPDATE culture_articles SET content_vi = REPLACE(content_vi, '## Nguồn tham khảo và ghi nhận hình ảnh

1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Ninh Binh Province Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ninh-binh/ (truy cập ngày 12/12/2026)
2. Cục Di sản văn hóa – Bộ Văn hóa, Thể thao và Du lịch: https://dsvh.gov.vn/ (truy cập ngày 12/12/2026)
3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Cố đô Hoa Lư: https://vi.wikipedia.org/wiki/C%E1%BB%91_%C4%91%C3%B4_Hoa_L%C6%B0 (truy cập ngày 12/12/2026)

Hình ảnh minh họa: "Temple commémoratif au roi Dinh Tien Hoang (Hoa Lu).jpg" — Tác giả: Jean-Pierre Dalbéra — Giấy phép: CC BY 2.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Temple_comm%C3%A9moratif_au_roi_Dinh_Tien_Hoang_(Hoa_Lu).jpg (kiểm chứng ngày 12/12/2026).', '*Ảnh: [Jean-Pierre Dalbéra](https://commons.wikimedia.org/wiki/File:Temple_comm%C3%A9moratif_au_roi_Dinh_Tien_Hoang_(Hoa_Lu).jpg) · [CC BY 2.0](https://creativecommons.org/licenses/by/2.0/).*'), updated_at = updated_at WHERE id = 'co-do-hoa-lu-ninh-binh';
-- co-do-hoa-lu-ninh-binh / content_en
-- ## Verified References and Image Attribution
-- 
-- 1. Vietnam National Authority of Tourism – Ninh Binh Province Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ninh-binh/ (accessed 2026-12-12)
-- 2. Department of Cultural Heritage – Ministry of Culture, Sports and Tourism: https://dsvh.gov.vn/ (accessed 2026-12-12)
-- 3. Vietnamese Wikipedia – Hoa Lu Ancient Capital: https://vi.wikipedia.org/wiki/C%E1%BB%91_%C4%91%C3%B4_Hoa_L%C6%B0 (accessed 2026-12-12)
-- 
-- Image attribution: "Temple commémoratif au roi Dinh Tien Hoang (Hoa Lu).jpg" — Author: Jean-Pierre Dalbéra — License: CC BY 2.0 — Wikimedia Commons source: https://commons.wikimedia.org/wiki/File:Temple_comm%C3%A9moratif_au_roi_Dinh_Tien_Hoang_(Hoa_Lu).jpg (verified 2026-12-12).
UPDATE culture_articles SET content_en = REPLACE(content_en, '## Verified References and Image Attribution

1. Vietnam National Authority of Tourism – Ninh Binh Province Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ninh-binh/ (accessed 2026-12-12)
2. Department of Cultural Heritage – Ministry of Culture, Sports and Tourism: https://dsvh.gov.vn/ (accessed 2026-12-12)
3. Vietnamese Wikipedia – Hoa Lu Ancient Capital: https://vi.wikipedia.org/wiki/C%E1%BB%91_%C4%91%C3%B4_Hoa_L%C6%B0 (accessed 2026-12-12)

Image attribution: "Temple commémoratif au roi Dinh Tien Hoang (Hoa Lu).jpg" — Author: Jean-Pierre Dalbéra — License: CC BY 2.0 — Wikimedia Commons source: https://commons.wikimedia.org/wiki/File:Temple_comm%C3%A9moratif_au_roi_Dinh_Tien_Hoang_(Hoa_Lu).jpg (verified 2026-12-12).', '*Image: [Jean-Pierre Dalbéra](https://commons.wikimedia.org/wiki/File:Temple_comm%C3%A9moratif_au_roi_Dinh_Tien_Hoang_(Hoa_Lu).jpg) · [CC BY 2.0](https://creativecommons.org/licenses/by/2.0/).*'), updated_at = updated_at WHERE id = 'co-do-hoa-lu-ninh-binh';
-- am-thuc-de-nui-com-chay-ninh-binh / content
-- ## Nguồn tham khảo và ghi nhận hình ảnh
-- 
-- 1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Ninh Binh Province Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ninh-binh/ (truy cập ngày 12/12/2026)
-- 2. Cổng thông tin Cục Du lịch Quốc gia Việt Nam: https://vietnamtourism.gov.vn/ (truy cập ngày 12/12/2026)
-- 3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Cơm cháy Ninh Bình: https://vi.wikipedia.org/wiki/C%C6%A1m_ch%C3%A1y_Ninh_B%C3%ACnh (truy cập ngày 12/12/2026)
-- 
-- Hình ảnh minh họa: "Cơm cháy thịt dê Ninh Bình.JPG" — Tác giả: Dongson.vmvn at Vietnamese Wikipedia — Giấy phép: CC BY-SA 3.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:C%C6%A1m_ch%C3%A1y_th%E1%BB%8Bt_d%C3%AA_Ninh_B%C3%ACnh.JPG (kiểm chứng ngày 12/12/2026).
UPDATE culture_articles SET content = REPLACE(content, '## Nguồn tham khảo và ghi nhận hình ảnh

1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Ninh Binh Province Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ninh-binh/ (truy cập ngày 12/12/2026)
2. Cổng thông tin Cục Du lịch Quốc gia Việt Nam: https://vietnamtourism.gov.vn/ (truy cập ngày 12/12/2026)
3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Cơm cháy Ninh Bình: https://vi.wikipedia.org/wiki/C%C6%A1m_ch%C3%A1y_Ninh_B%C3%ACnh (truy cập ngày 12/12/2026)

Hình ảnh minh họa: "Cơm cháy thịt dê Ninh Bình.JPG" — Tác giả: Dongson.vmvn at Vietnamese Wikipedia — Giấy phép: CC BY-SA 3.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:C%C6%A1m_ch%C3%A1y_th%E1%BB%8Bt_d%C3%AA_Ninh_B%C3%ACnh.JPG (kiểm chứng ngày 12/12/2026).', '*Ảnh: [Dongson.vmvn at Vietnamese Wikipedia](https://commons.wikimedia.org/wiki/File:C%C6%A1m_ch%C3%A1y_th%E1%BB%8Bt_d%C3%AA_Ninh_B%C3%ACnh.JPG) · [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).*'), updated_at = updated_at WHERE id = 'am-thuc-de-nui-com-chay-ninh-binh';
-- am-thuc-de-nui-com-chay-ninh-binh / content_vi
-- ## Nguồn tham khảo và ghi nhận hình ảnh
-- 
-- 1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Ninh Binh Province Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ninh-binh/ (truy cập ngày 12/12/2026)
-- 2. Cổng thông tin Cục Du lịch Quốc gia Việt Nam: https://vietnamtourism.gov.vn/ (truy cập ngày 12/12/2026)
-- 3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Cơm cháy Ninh Bình: https://vi.wikipedia.org/wiki/C%C6%A1m_ch%C3%A1y_Ninh_B%C3%ACnh (truy cập ngày 12/12/2026)
-- 
-- Hình ảnh minh họa: "Cơm cháy thịt dê Ninh Bình.JPG" — Tác giả: Dongson.vmvn at Vietnamese Wikipedia — Giấy phép: CC BY-SA 3.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:C%C6%A1m_ch%C3%A1y_th%E1%BB%8Bt_d%C3%AA_Ninh_B%C3%ACnh.JPG (kiểm chứng ngày 12/12/2026).
UPDATE culture_articles SET content_vi = REPLACE(content_vi, '## Nguồn tham khảo và ghi nhận hình ảnh

1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Ninh Binh Province Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ninh-binh/ (truy cập ngày 12/12/2026)
2. Cổng thông tin Cục Du lịch Quốc gia Việt Nam: https://vietnamtourism.gov.vn/ (truy cập ngày 12/12/2026)
3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Cơm cháy Ninh Bình: https://vi.wikipedia.org/wiki/C%C6%A1m_ch%C3%A1y_Ninh_B%C3%ACnh (truy cập ngày 12/12/2026)

Hình ảnh minh họa: "Cơm cháy thịt dê Ninh Bình.JPG" — Tác giả: Dongson.vmvn at Vietnamese Wikipedia — Giấy phép: CC BY-SA 3.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:C%C6%A1m_ch%C3%A1y_th%E1%BB%8Bt_d%C3%AA_Ninh_B%C3%ACnh.JPG (kiểm chứng ngày 12/12/2026).', '*Ảnh: [Dongson.vmvn at Vietnamese Wikipedia](https://commons.wikimedia.org/wiki/File:C%C6%A1m_ch%C3%A1y_th%E1%BB%8Bt_d%C3%AA_Ninh_B%C3%ACnh.JPG) · [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).*'), updated_at = updated_at WHERE id = 'am-thuc-de-nui-com-chay-ninh-binh';
-- am-thuc-de-nui-com-chay-ninh-binh / content_en
-- ## Verified References and Image Attribution
-- 
-- 1. Vietnam National Authority of Tourism – Ninh Binh Province Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ninh-binh/ (accessed 2026-12-12)
-- 2. Vietnam National Authority of Tourism Official Portal: https://vietnamtourism.gov.vn/ (accessed 2026-12-12)
-- 3. Vietnamese Wikipedia – Ninh Binh Crispy Scorched Rice and Goat Specialties: https://vi.wikipedia.org/wiki/C%C6%A1m_ch%C3%A1y_Ninh_B%C3%ACnh (accessed 2026-12-12)
-- 
-- Image attribution: "Cơm cháy thịt dê Ninh Bình.JPG" — Author: Dongson.vmvn at Vietnamese Wikipedia — License: CC BY-SA 3.0 — Wikimedia Commons source: https://commons.wikimedia.org/wiki/File:C%C6%A1m_ch%C3%A1y_th%E1%BB%8Bt_d%C3%AA_Ninh_B%C3%ACnh.JPG (verified 2026-12-12).
UPDATE culture_articles SET content_en = REPLACE(content_en, '## Verified References and Image Attribution

1. Vietnam National Authority of Tourism – Ninh Binh Province Travel Guide: https://vietnam.travel/place-to-go/red-river-delta/ninh-binh/ (accessed 2026-12-12)
2. Vietnam National Authority of Tourism Official Portal: https://vietnamtourism.gov.vn/ (accessed 2026-12-12)
3. Vietnamese Wikipedia – Ninh Binh Crispy Scorched Rice and Goat Specialties: https://vi.wikipedia.org/wiki/C%C6%A1m_ch%C3%A1y_Ninh_B%C3%ACnh (accessed 2026-12-12)

Image attribution: "Cơm cháy thịt dê Ninh Bình.JPG" — Author: Dongson.vmvn at Vietnamese Wikipedia — License: CC BY-SA 3.0 — Wikimedia Commons source: https://commons.wikimedia.org/wiki/File:C%C6%A1m_ch%C3%A1y_th%E1%BB%8Bt_d%C3%AA_Ninh_B%C3%ACnh.JPG (verified 2026-12-12).', '*Image: [Dongson.vmvn at Vietnamese Wikipedia](https://commons.wikimedia.org/wiki/File:C%C6%A1m_ch%C3%A1y_th%E1%BB%8Bt_d%C3%AA_Ninh_B%C3%ACnh.JPG) · [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).*'), updated_at = updated_at WHERE id = 'am-thuc-de-nui-com-chay-ninh-binh';
-- nghe-det-nhuom-cham-nguoi-mong-sa-pa / content
-- ## Nguồn tham khảo và ghi nhận hình ảnh
-- 
-- 1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Sa Pa Travel Guide: https://vietnam.travel/place-to-go/northern-midlands-mountains/sapa/ (truy cập ngày 12/12/2026)
-- 2. Cổng thông tin Bộ Văn hóa, Thể thao và Du lịch: https://bvhttdl.gov.vn/ (truy cập ngày 12/12/2026)
-- 3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Sa Pa: https://vi.wikipedia.org/wiki/Sa_Pa (truy cập ngày 12/12/2026)
-- 
-- Hình ảnh minh họa: "Phụ nữ H''Mông.jpg" — Tác giả: Thuydaonguyen — Giấy phép: CC BY-SA 3.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Ph%E1%BB%A5_n%E1%BB%AF_H%27M%C3%B4ng.jpg (kiểm chứng ngày 12/12/2026).
UPDATE culture_articles SET content = REPLACE(content, '## Nguồn tham khảo và ghi nhận hình ảnh

1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Sa Pa Travel Guide: https://vietnam.travel/place-to-go/northern-midlands-mountains/sapa/ (truy cập ngày 12/12/2026)
2. Cổng thông tin Bộ Văn hóa, Thể thao và Du lịch: https://bvhttdl.gov.vn/ (truy cập ngày 12/12/2026)
3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Sa Pa: https://vi.wikipedia.org/wiki/Sa_Pa (truy cập ngày 12/12/2026)

Hình ảnh minh họa: "Phụ nữ H''Mông.jpg" — Tác giả: Thuydaonguyen — Giấy phép: CC BY-SA 3.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Ph%E1%BB%A5_n%E1%BB%AF_H%27M%C3%B4ng.jpg (kiểm chứng ngày 12/12/2026).', '*Ảnh: [Thuydaonguyen](https://commons.wikimedia.org/wiki/File:Ph%E1%BB%A5_n%E1%BB%AF_H%27M%C3%B4ng.jpg) · [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).*'), updated_at = updated_at WHERE id = 'nghe-det-nhuom-cham-nguoi-mong-sa-pa';
-- nghe-det-nhuom-cham-nguoi-mong-sa-pa / content_vi
-- ## Nguồn tham khảo và ghi nhận hình ảnh
-- 
-- 1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Sa Pa Travel Guide: https://vietnam.travel/place-to-go/northern-midlands-mountains/sapa/ (truy cập ngày 12/12/2026)
-- 2. Cổng thông tin Bộ Văn hóa, Thể thao và Du lịch: https://bvhttdl.gov.vn/ (truy cập ngày 12/12/2026)
-- 3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Sa Pa: https://vi.wikipedia.org/wiki/Sa_Pa (truy cập ngày 12/12/2026)
-- 
-- Hình ảnh minh họa: "Phụ nữ H''Mông.jpg" — Tác giả: Thuydaonguyen — Giấy phép: CC BY-SA 3.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Ph%E1%BB%A5_n%E1%BB%AF_H%27M%C3%B4ng.jpg (kiểm chứng ngày 12/12/2026).
UPDATE culture_articles SET content_vi = REPLACE(content_vi, '## Nguồn tham khảo và ghi nhận hình ảnh

1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Sa Pa Travel Guide: https://vietnam.travel/place-to-go/northern-midlands-mountains/sapa/ (truy cập ngày 12/12/2026)
2. Cổng thông tin Bộ Văn hóa, Thể thao và Du lịch: https://bvhttdl.gov.vn/ (truy cập ngày 12/12/2026)
3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Sa Pa: https://vi.wikipedia.org/wiki/Sa_Pa (truy cập ngày 12/12/2026)

Hình ảnh minh họa: "Phụ nữ H''Mông.jpg" — Tác giả: Thuydaonguyen — Giấy phép: CC BY-SA 3.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Ph%E1%BB%A5_n%E1%BB%AF_H%27M%C3%B4ng.jpg (kiểm chứng ngày 12/12/2026).', '*Ảnh: [Thuydaonguyen](https://commons.wikimedia.org/wiki/File:Ph%E1%BB%A5_n%E1%BB%AF_H%27M%C3%B4ng.jpg) · [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).*'), updated_at = updated_at WHERE id = 'nghe-det-nhuom-cham-nguoi-mong-sa-pa';
-- nghe-det-nhuom-cham-nguoi-mong-sa-pa / content_en
-- ## Verified References and Image Attribution
-- 
-- 1. Vietnam National Authority of Tourism – Sa Pa Travel Guide: https://vietnam.travel/place-to-go/northern-midlands-mountains/sapa/ (accessed 2026-12-12)
-- 2. Ministry of Culture, Sports and Tourism Portal: https://bvhttdl.gov.vn/ (accessed 2026-12-12)
-- 3. Vietnamese Wikipedia – Sa Pa Communities and Cultural Heritage: https://vi.wikipedia.org/wiki/Sa_Pa (accessed 2026-12-12)
-- 
-- Image attribution: "Phụ nữ H''Mông.jpg" — Author: Thuydaonguyen — License: CC BY-SA 3.0 — Wikimedia Commons source: https://commons.wikimedia.org/wiki/File:Ph%E1%BB%A5_n%E1%BB%AF_H%27M%C3%B4ng.jpg (verified 2026-12-12).
UPDATE culture_articles SET content_en = REPLACE(content_en, '## Verified References and Image Attribution

1. Vietnam National Authority of Tourism – Sa Pa Travel Guide: https://vietnam.travel/place-to-go/northern-midlands-mountains/sapa/ (accessed 2026-12-12)
2. Ministry of Culture, Sports and Tourism Portal: https://bvhttdl.gov.vn/ (accessed 2026-12-12)
3. Vietnamese Wikipedia – Sa Pa Communities and Cultural Heritage: https://vi.wikipedia.org/wiki/Sa_Pa (accessed 2026-12-12)

Image attribution: "Phụ nữ H''Mông.jpg" — Author: Thuydaonguyen — License: CC BY-SA 3.0 — Wikimedia Commons source: https://commons.wikimedia.org/wiki/File:Ph%E1%BB%A5_n%E1%BB%AF_H%27M%C3%B4ng.jpg (verified 2026-12-12).', '*Image: [Thuydaonguyen](https://commons.wikimedia.org/wiki/File:Ph%E1%BB%A5_n%E1%BB%AF_H%27M%C3%B4ng.jpg) · [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).*'), updated_at = updated_at WHERE id = 'nghe-det-nhuom-cham-nguoi-mong-sa-pa';
-- phong-tuc-tam-la-thuoc-dao-do-sa-pa / content
-- ## Nguồn tham khảo và ghi nhận hình ảnh
-- 
-- 1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Sa Pa Travel Guide: https://vietnam.travel/place-to-go/northern-midlands-mountains/sapa/ (truy cập ngày 12/12/2026)
-- 2. Cục Di sản văn hóa – Bộ Văn hóa, Thể thao và Du lịch: https://dsvh.gov.vn/ (truy cập ngày 12/12/2026)
-- 3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Người Dao: https://vi.wikipedia.org/wiki/Ng%C6%B0%E1%BB%9Di_Dao (truy cập ngày 12/12/2026)
-- 
-- Hình ảnh minh họa: "Red Dao seamstress, Vietnam.jpg" — Tác giả: Peter Olshevsky — Giấy phép: CC BY-SA 4.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Red_Dao_seamstress,_Vietnam.jpg (kiểm chứng ngày 12/12/2026).
UPDATE culture_articles SET content = REPLACE(content, '## Nguồn tham khảo và ghi nhận hình ảnh

1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Sa Pa Travel Guide: https://vietnam.travel/place-to-go/northern-midlands-mountains/sapa/ (truy cập ngày 12/12/2026)
2. Cục Di sản văn hóa – Bộ Văn hóa, Thể thao và Du lịch: https://dsvh.gov.vn/ (truy cập ngày 12/12/2026)
3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Người Dao: https://vi.wikipedia.org/wiki/Ng%C6%B0%E1%BB%9Di_Dao (truy cập ngày 12/12/2026)

Hình ảnh minh họa: "Red Dao seamstress, Vietnam.jpg" — Tác giả: Peter Olshevsky — Giấy phép: CC BY-SA 4.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Red_Dao_seamstress,_Vietnam.jpg (kiểm chứng ngày 12/12/2026).', '*Ảnh: [Peter Olshevsky](https://commons.wikimedia.org/wiki/File:Red_Dao_seamstress,_Vietnam.jpg) · [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).*'), updated_at = updated_at WHERE id = 'phong-tuc-tam-la-thuoc-dao-do-sa-pa';
-- phong-tuc-tam-la-thuoc-dao-do-sa-pa / content_vi
-- ## Nguồn tham khảo và ghi nhận hình ảnh
-- 
-- 1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Sa Pa Travel Guide: https://vietnam.travel/place-to-go/northern-midlands-mountains/sapa/ (truy cập ngày 12/12/2026)
-- 2. Cục Di sản văn hóa – Bộ Văn hóa, Thể thao và Du lịch: https://dsvh.gov.vn/ (truy cập ngày 12/12/2026)
-- 3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Người Dao: https://vi.wikipedia.org/wiki/Ng%C6%B0%E1%BB%9Di_Dao (truy cập ngày 12/12/2026)
-- 
-- Hình ảnh minh họa: "Red Dao seamstress, Vietnam.jpg" — Tác giả: Peter Olshevsky — Giấy phép: CC BY-SA 4.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Red_Dao_seamstress,_Vietnam.jpg (kiểm chứng ngày 12/12/2026).
UPDATE culture_articles SET content_vi = REPLACE(content_vi, '## Nguồn tham khảo và ghi nhận hình ảnh

1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Sa Pa Travel Guide: https://vietnam.travel/place-to-go/northern-midlands-mountains/sapa/ (truy cập ngày 12/12/2026)
2. Cục Di sản văn hóa – Bộ Văn hóa, Thể thao và Du lịch: https://dsvh.gov.vn/ (truy cập ngày 12/12/2026)
3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Người Dao: https://vi.wikipedia.org/wiki/Ng%C6%B0%E1%BB%9Di_Dao (truy cập ngày 12/12/2026)

Hình ảnh minh họa: "Red Dao seamstress, Vietnam.jpg" — Tác giả: Peter Olshevsky — Giấy phép: CC BY-SA 4.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Red_Dao_seamstress,_Vietnam.jpg (kiểm chứng ngày 12/12/2026).', '*Ảnh: [Peter Olshevsky](https://commons.wikimedia.org/wiki/File:Red_Dao_seamstress,_Vietnam.jpg) · [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).*'), updated_at = updated_at WHERE id = 'phong-tuc-tam-la-thuoc-dao-do-sa-pa';
-- phong-tuc-tam-la-thuoc-dao-do-sa-pa / content_en
-- ## Verified References and Image Attribution
-- 
-- 1. Vietnam National Authority of Tourism – Sa Pa Travel Guide: https://vietnam.travel/place-to-go/northern-midlands-mountains/sapa/ (accessed 2026-12-12)
-- 2. Department of Cultural Heritage – Ministry of Culture, Sports and Tourism: https://dsvh.gov.vn/ (accessed 2026-12-12)
-- 3. Vietnamese Wikipedia – Dao People and Cultural Customs in Vietnam: https://vi.wikipedia.org/wiki/Ng%C6%B0%E1%BB%9Di_Dao (accessed 2026-12-12)
-- 
-- Image attribution: "Red Dao seamstress, Vietnam.jpg" — Author: Peter Olshevsky — License: CC BY-SA 4.0 — Wikimedia Commons source: https://commons.wikimedia.org/wiki/File:Red_Dao_seamstress,_Vietnam.jpg (verified 2026-12-12).
UPDATE culture_articles SET content_en = REPLACE(content_en, '## Verified References and Image Attribution

1. Vietnam National Authority of Tourism – Sa Pa Travel Guide: https://vietnam.travel/place-to-go/northern-midlands-mountains/sapa/ (accessed 2026-12-12)
2. Department of Cultural Heritage – Ministry of Culture, Sports and Tourism: https://dsvh.gov.vn/ (accessed 2026-12-12)
3. Vietnamese Wikipedia – Dao People and Cultural Customs in Vietnam: https://vi.wikipedia.org/wiki/Ng%C6%B0%E1%BB%9Di_Dao (accessed 2026-12-12)

Image attribution: "Red Dao seamstress, Vietnam.jpg" — Author: Peter Olshevsky — License: CC BY-SA 4.0 — Wikimedia Commons source: https://commons.wikimedia.org/wiki/File:Red_Dao_seamstress,_Vietnam.jpg (verified 2026-12-12).', '*Image: [Peter Olshevsky](https://commons.wikimedia.org/wiki/File:Red_Dao_seamstress,_Vietnam.jpg) · [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).*'), updated_at = updated_at WHERE id = 'phong-tuc-tam-la-thuoc-dao-do-sa-pa';
-- cho-phien-vung-cao-ha-giang / content
-- ## Nguồn tham khảo và ghi nhận hình ảnh
-- 
-- 1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Ha Giang Travel Guide: https://vietnam.travel/place-to-go/northern-midlands-mountains/ha-giang/ (truy cập ngày 12/12/2026)
-- 2. Cổng thông tin Cục Du lịch Quốc gia Việt Nam: https://vietnamtourism.gov.vn/ (truy cập ngày 12/12/2026)
-- 3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Cao nguyên đá Đồng Văn: https://vi.wikipedia.org/wiki/Cao_nguy%C3%AAn_%C4%91%C3%A1_%C4%90%E1%BB%93ng_V%C4%83n (truy cập ngày 12/12/2026)
-- 
-- Hình ảnh minh họa: "Ha Giang market- Dong Van market.jpg" — Tác giả: Nghia Bui- Zonitrip — Giấy phép: CC BY-SA 4.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Ha_Giang_market-_Dong_Van_market.jpg (kiểm chứng ngày 12/12/2026).
UPDATE culture_articles SET content = REPLACE(content, '## Nguồn tham khảo và ghi nhận hình ảnh

1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Ha Giang Travel Guide: https://vietnam.travel/place-to-go/northern-midlands-mountains/ha-giang/ (truy cập ngày 12/12/2026)
2. Cổng thông tin Cục Du lịch Quốc gia Việt Nam: https://vietnamtourism.gov.vn/ (truy cập ngày 12/12/2026)
3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Cao nguyên đá Đồng Văn: https://vi.wikipedia.org/wiki/Cao_nguy%C3%AAn_%C4%91%C3%A1_%C4%90%E1%BB%93ng_V%C4%83n (truy cập ngày 12/12/2026)

Hình ảnh minh họa: "Ha Giang market- Dong Van market.jpg" — Tác giả: Nghia Bui- Zonitrip — Giấy phép: CC BY-SA 4.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Ha_Giang_market-_Dong_Van_market.jpg (kiểm chứng ngày 12/12/2026).', '*Ảnh: [Nghia Bui- Zonitrip](https://commons.wikimedia.org/wiki/File:Ha_Giang_market-_Dong_Van_market.jpg) · [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).*'), updated_at = updated_at WHERE id = 'cho-phien-vung-cao-ha-giang';
-- cho-phien-vung-cao-ha-giang / content_vi
-- ## Nguồn tham khảo và ghi nhận hình ảnh
-- 
-- 1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Ha Giang Travel Guide: https://vietnam.travel/place-to-go/northern-midlands-mountains/ha-giang/ (truy cập ngày 12/12/2026)
-- 2. Cổng thông tin Cục Du lịch Quốc gia Việt Nam: https://vietnamtourism.gov.vn/ (truy cập ngày 12/12/2026)
-- 3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Cao nguyên đá Đồng Văn: https://vi.wikipedia.org/wiki/Cao_nguy%C3%AAn_%C4%91%C3%A1_%C4%90%E1%BB%93ng_V%C4%83n (truy cập ngày 12/12/2026)
-- 
-- Hình ảnh minh họa: "Ha Giang market- Dong Van market.jpg" — Tác giả: Nghia Bui- Zonitrip — Giấy phép: CC BY-SA 4.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Ha_Giang_market-_Dong_Van_market.jpg (kiểm chứng ngày 12/12/2026).
UPDATE culture_articles SET content_vi = REPLACE(content_vi, '## Nguồn tham khảo và ghi nhận hình ảnh

1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Ha Giang Travel Guide: https://vietnam.travel/place-to-go/northern-midlands-mountains/ha-giang/ (truy cập ngày 12/12/2026)
2. Cổng thông tin Cục Du lịch Quốc gia Việt Nam: https://vietnamtourism.gov.vn/ (truy cập ngày 12/12/2026)
3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Cao nguyên đá Đồng Văn: https://vi.wikipedia.org/wiki/Cao_nguy%C3%AAn_%C4%91%C3%A1_%C4%90%E1%BB%93ng_V%C4%83n (truy cập ngày 12/12/2026)

Hình ảnh minh họa: "Ha Giang market- Dong Van market.jpg" — Tác giả: Nghia Bui- Zonitrip — Giấy phép: CC BY-SA 4.0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Ha_Giang_market-_Dong_Van_market.jpg (kiểm chứng ngày 12/12/2026).', '*Ảnh: [Nghia Bui- Zonitrip](https://commons.wikimedia.org/wiki/File:Ha_Giang_market-_Dong_Van_market.jpg) · [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).*'), updated_at = updated_at WHERE id = 'cho-phien-vung-cao-ha-giang';
-- cho-phien-vung-cao-ha-giang / content_en
-- ## Verified References and Image Attribution
-- 
-- 1. Vietnam National Authority of Tourism – Ha Giang Travel Guide: https://vietnam.travel/place-to-go/northern-midlands-mountains/ha-giang/ (accessed 2026-12-12)
-- 2. Vietnam National Authority of Tourism Official Portal: https://vietnamtourism.gov.vn/ (accessed 2026-12-12)
-- 3. Vietnamese Wikipedia – Dong Van Karst Plateau Global Geopark: https://vi.wikipedia.org/wiki/Cao_nguy%C3%AAn_%C4%91%C3%A1_%C4%90%E1%BB%93ng_V%C4%83n (accessed 2026-12-12)
-- 
-- Image attribution: "Ha Giang market- Dong Van market.jpg" — Author: Nghia Bui- Zonitrip — License: CC BY-SA 4.0 — Wikimedia Commons source: https://commons.wikimedia.org/wiki/File:Ha_Giang_market-_Dong_Van_market.jpg (verified 2026-12-12).
UPDATE culture_articles SET content_en = REPLACE(content_en, '## Verified References and Image Attribution

1. Vietnam National Authority of Tourism – Ha Giang Travel Guide: https://vietnam.travel/place-to-go/northern-midlands-mountains/ha-giang/ (accessed 2026-12-12)
2. Vietnam National Authority of Tourism Official Portal: https://vietnamtourism.gov.vn/ (accessed 2026-12-12)
3. Vietnamese Wikipedia – Dong Van Karst Plateau Global Geopark: https://vi.wikipedia.org/wiki/Cao_nguy%C3%AAn_%C4%91%C3%A1_%C4%90%E1%BB%93ng_V%C4%83n (accessed 2026-12-12)

Image attribution: "Ha Giang market- Dong Van market.jpg" — Author: Nghia Bui- Zonitrip — License: CC BY-SA 4.0 — Wikimedia Commons source: https://commons.wikimedia.org/wiki/File:Ha_Giang_market-_Dong_Van_market.jpg (verified 2026-12-12).', '*Image: [Nghia Bui- Zonitrip](https://commons.wikimedia.org/wiki/File:Ha_Giang_market-_Dong_Van_market.jpg) · [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).*'), updated_at = updated_at WHERE id = 'cho-phien-vung-cao-ha-giang';
-- nghe-det-lanh-lung-tam-ha-giang / content
-- ## Nguồn tham khảo và ghi nhận hình ảnh
-- 
-- 1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Ha Giang Travel Guide: https://vietnam.travel/place-to-go/northern-midlands-mountains/ha-giang/ (truy cập ngày 12/12/2026)
-- 2. Cổng thông tin Bộ Văn hóa, Thể thao và Du lịch: https://bvhttdl.gov.vn/ (truy cập ngày 12/12/2026)
-- 3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Cao nguyên đá Đồng Văn: https://vi.wikipedia.org/wiki/Cao_nguy%C3%AAn_%C4%91%C3%A1_%C4%90%E1%BB%93ng_V%C4%83n (truy cập ngày 12/12/2026)
-- 
-- Hình ảnh minh họa: "Skirt, Hmong - Vietnam Museum of Ethnology - Hanoi, Vietnam - DSC03034.JPG" — Tác giả: Daderot — Giấy phép: CC0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Skirt,_Hmong_-_Vietnam_Museum_of_Ethnology_-_Hanoi,_Vietnam_-_DSC03034.JPG (kiểm chứng ngày 12/12/2026).
UPDATE culture_articles SET content = REPLACE(content, '## Nguồn tham khảo và ghi nhận hình ảnh

1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Ha Giang Travel Guide: https://vietnam.travel/place-to-go/northern-midlands-mountains/ha-giang/ (truy cập ngày 12/12/2026)
2. Cổng thông tin Bộ Văn hóa, Thể thao và Du lịch: https://bvhttdl.gov.vn/ (truy cập ngày 12/12/2026)
3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Cao nguyên đá Đồng Văn: https://vi.wikipedia.org/wiki/Cao_nguy%C3%AAn_%C4%91%C3%A1_%C4%90%E1%BB%93ng_V%C4%83n (truy cập ngày 12/12/2026)

Hình ảnh minh họa: "Skirt, Hmong - Vietnam Museum of Ethnology - Hanoi, Vietnam - DSC03034.JPG" — Tác giả: Daderot — Giấy phép: CC0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Skirt,_Hmong_-_Vietnam_Museum_of_Ethnology_-_Hanoi,_Vietnam_-_DSC03034.JPG (kiểm chứng ngày 12/12/2026).', '*Ảnh: [Daderot](https://commons.wikimedia.org/wiki/File:Skirt,_Hmong_-_Vietnam_Museum_of_Ethnology_-_Hanoi,_Vietnam_-_DSC03034.JPG) · CC0.*'), updated_at = updated_at WHERE id = 'nghe-det-lanh-lung-tam-ha-giang';
-- nghe-det-lanh-lung-tam-ha-giang / content_vi
-- ## Nguồn tham khảo và ghi nhận hình ảnh
-- 
-- 1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Ha Giang Travel Guide: https://vietnam.travel/place-to-go/northern-midlands-mountains/ha-giang/ (truy cập ngày 12/12/2026)
-- 2. Cổng thông tin Bộ Văn hóa, Thể thao và Du lịch: https://bvhttdl.gov.vn/ (truy cập ngày 12/12/2026)
-- 3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Cao nguyên đá Đồng Văn: https://vi.wikipedia.org/wiki/Cao_nguy%C3%AAn_%C4%91%C3%A1_%C4%90%E1%BB%93ng_V%C4%83n (truy cập ngày 12/12/2026)
-- 
-- Hình ảnh minh họa: "Skirt, Hmong - Vietnam Museum of Ethnology - Hanoi, Vietnam - DSC03034.JPG" — Tác giả: Daderot — Giấy phép: CC0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Skirt,_Hmong_-_Vietnam_Museum_of_Ethnology_-_Hanoi,_Vietnam_-_DSC03034.JPG (kiểm chứng ngày 12/12/2026).
UPDATE culture_articles SET content_vi = REPLACE(content_vi, '## Nguồn tham khảo và ghi nhận hình ảnh

1. Cục Du lịch Quốc gia Việt Nam (Vietnam Tourism) – Ha Giang Travel Guide: https://vietnam.travel/place-to-go/northern-midlands-mountains/ha-giang/ (truy cập ngày 12/12/2026)
2. Cổng thông tin Bộ Văn hóa, Thể thao và Du lịch: https://bvhttdl.gov.vn/ (truy cập ngày 12/12/2026)
3. Bách khoa toàn thư mở Wikipedia tiếng Việt – Cao nguyên đá Đồng Văn: https://vi.wikipedia.org/wiki/Cao_nguy%C3%AAn_%C4%91%C3%A1_%C4%90%E1%BB%93ng_V%C4%83n (truy cập ngày 12/12/2026)

Hình ảnh minh họa: "Skirt, Hmong - Vietnam Museum of Ethnology - Hanoi, Vietnam - DSC03034.JPG" — Tác giả: Daderot — Giấy phép: CC0 — Nguồn Wikimedia Commons: https://commons.wikimedia.org/wiki/File:Skirt,_Hmong_-_Vietnam_Museum_of_Ethnology_-_Hanoi,_Vietnam_-_DSC03034.JPG (kiểm chứng ngày 12/12/2026).', '*Ảnh: [Daderot](https://commons.wikimedia.org/wiki/File:Skirt,_Hmong_-_Vietnam_Museum_of_Ethnology_-_Hanoi,_Vietnam_-_DSC03034.JPG) · CC0.*'), updated_at = updated_at WHERE id = 'nghe-det-lanh-lung-tam-ha-giang';
-- nghe-det-lanh-lung-tam-ha-giang / content_en
-- ## Verified References and Image Attribution
-- 
-- 1. Vietnam National Authority of Tourism – Ha Giang Travel Guide: https://vietnam.travel/place-to-go/northern-midlands-mountains/ha-giang/ (accessed 2026-12-12)
-- 2. Ministry of Culture, Sports and Tourism Official Portal: https://bvhttdl.gov.vn/ (accessed 2026-12-12)
-- 3. Vietnamese Wikipedia – Dong Van Karst Plateau Communities and Crafts: https://vi.wikipedia.org/wiki/Cao_nguy%C3%AAn_%C4%91%C3%A1_%C4%90%E1%BB%93ng_V%C4%83n (accessed 2026-12-12)
-- 
-- Image attribution: "Skirt, Hmong - Vietnam Museum of Ethnology - Hanoi, Vietnam - DSC03034.JPG" — Author: Daderot — License: CC0 — Wikimedia Commons source: https://commons.wikimedia.org/wiki/File:Skirt,_Hmong_-_Vietnam_Museum_of_Ethnology_-_Hanoi,_Vietnam_-_DSC03034.JPG (verified 2026-12-12).
UPDATE culture_articles SET content_en = REPLACE(content_en, '## Verified References and Image Attribution

1. Vietnam National Authority of Tourism – Ha Giang Travel Guide: https://vietnam.travel/place-to-go/northern-midlands-mountains/ha-giang/ (accessed 2026-12-12)
2. Ministry of Culture, Sports and Tourism Official Portal: https://bvhttdl.gov.vn/ (accessed 2026-12-12)
3. Vietnamese Wikipedia – Dong Van Karst Plateau Communities and Crafts: https://vi.wikipedia.org/wiki/Cao_nguy%C3%AAn_%C4%91%C3%A1_%C4%90%E1%BB%93ng_V%C4%83n (accessed 2026-12-12)

Image attribution: "Skirt, Hmong - Vietnam Museum of Ethnology - Hanoi, Vietnam - DSC03034.JPG" — Author: Daderot — License: CC0 — Wikimedia Commons source: https://commons.wikimedia.org/wiki/File:Skirt,_Hmong_-_Vietnam_Museum_of_Ethnology_-_Hanoi,_Vietnam_-_DSC03034.JPG (verified 2026-12-12).', '*Image: [Daderot](https://commons.wikimedia.org/wiki/File:Skirt,_Hmong_-_Vietnam_Museum_of_Ethnology_-_Hanoi,_Vietnam_-_DSC03034.JPG) · CC0.*'), updated_at = updated_at WHERE id = 'nghe-det-lanh-lung-tam-ha-giang';
