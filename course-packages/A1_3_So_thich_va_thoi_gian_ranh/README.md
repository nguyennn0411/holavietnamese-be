# BV-A1-03 – A1.3 Sở thích và thời gian rảnh

Bản đã duyệt: 1 module, 3 lesson × 50 phút, 64 activity, 60 từ vựng không ảnh, 9 hội thoại, 24 bài thực hành, 4 quiz (10+10+10+30 câu), điểm đạt 70%, tối đa 3 lượt. Final Assessment 30 phút riêng. Sáu đồ họa WebP có file trong media/bv-a1-03. Bảy nguồn ảnh thật Wikimedia Commons có metadata tác giả/giấy phép; REMOTE_ONLY vì DNS hiện tại không tải được bytes. Không sử dụng ảnh AI thay thế. Bốn video YouTube giữ URL đã duyệt; chưa kiểm tra phát nhúng. Phiên âm Bắc tham khảo cần chuyên gia thẩm định. G04 không quy định tỷ lệ phần trăm; G05 là sự kiện giả định.

## Cài đặt
Giải nén nội dung ZIP vào course-packages/A1_3_So_thich_va_thoi_gian_ranh/ (root backend). Không đổi tên workbook hoặc media manifest. Backend runtime tự nhập/đồng bộ, tải ảnh, gắn Quiz và xuất bản khi hợp lệ. QF là COURSE, isFinal=true, lessonKey=L03, hoạt động QUIZ A22. Kiểm tra CourseReviewService và domain ownership nhất quán; không tạo Final Assessment trùng, không bỏ qua validation, không tạo vòng phụ thuộc lesson completion. Nếu đã tồn tại course, dùng mã BV-A1-03 và mapping bền vững, giữ tiến độ/lịch sử. activity_identities.csv chỉ là manifest hỗ trợ, không giả định importer đã đọc được. Không sửa các khóa khác.

## Kiểm tra
validation.json ghi kết quả cấu trúc offline. Chưa chạy import DB, chưa test media endpoint, video nhúng hay publication runtime. Ảnh thật phải được tải và xác minh giấy phép tại startup; không đánh dấu resolved nếu file chưa tồn tại. Các câu đọc hiểu media có ngữ liệu văn bản dự phòng. Không có audio/listening độc lập.
