# BV-A2-01 – A2.1 Sinh hoạt hằng ngày

2 module, 5 lesson × 60 phút, 111 activity, 120 mục từ vựng không ảnh, 15 hội thoại, 45 bài thực hành chấm điểm, 6 quiz (5 × 10 + 30 câu), điểm đạt 70%, tối đa 3 lượt. Final Assessment 30 phút riêng. Mười đồ họa WebP (1280 × 720) trong media/bv-a2-01. Mười nguồn ảnh thật Wikimedia Commons có metadata tác giả/giấy phép; REMOTE_ONLY vì DNS hiện tại không tải được bytes. Không dùng ảnh AI thay ảnh thật. IMG06 sử dụng ảnh giáo viên trong buổi tọa đàm đúng ngày 20/11/2017, không phải ảnh học sinh tặng hoa. IMG09 có lưu ý quyền hình ảnh cá nhân trên trang nguồn; dùng trong ngữ cảnh giáo dục, không ngụ ý bảo chứng, kiểm tra thêm quyền khi cần. 5 video YouTube giữ URL đã duyệt; chưa kiểm tra phát nhúng. Phiên âm Bắc tham khảo, chưa được chuyên gia thẩm định. Tất cả giá, lịch, dự báo, hồ sơ trong đồ họa là giả định.

## Cài đặt
Giải nén nội dung ZIP vào course-packages/A2_1_Sinh_hoat_hang_ngay/ ở root backend. Giữ tên workbook và media manifest. Backend runtime tự nhập/đồng bộ, tải ảnh, đăng ký đồ họa, gắn Quiz và xuất bản khi hợp lệ. QF là COURSE, isFinal=true, lessonKey=L05, QUIZ A23. Kiểm tra ownership và publication readiness; không tạo Quiz trùng, không bỏ qua validation, không tạo vòng phụ thuộc lesson completion. Nếu đã tồn tại course, dùng mã BV-A2-01 và mapping bền vững, giữ tiến độ/lịch sử. activity_identities.csv chỉ hỗ trợ, không giả định importer đã đọc được. Không sửa các khóa khác.

## Kiểm tra
validation.json ghi kết quả kiểm tra cấu trúc offline. Chưa chạy import DB, chưa test media endpoint, video nhúng hay publication runtime. Ảnh thật phải được tải và xác minh giấy phép tại startup; không đánh dấu resolved nếu file chưa tồn tại. Bài thực hành media có ngữ liệu văn bản dự phòng. Không có audio/listening độc lập.
