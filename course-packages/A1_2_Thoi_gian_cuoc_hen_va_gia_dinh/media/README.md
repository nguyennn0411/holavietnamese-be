# BV-A1-02 – A1.2 Thời gian, cuộc hẹn và gia đình

Bản nội dung đã duyệt: 1 module, 3 lesson × 50 phút, 61 activities, 60 từ vựng (không ảnh), 9 hội thoại, 3 video, 4 quiz (10+10+10+30 câu), 70%, tối đa 3 lượt. Final Assessment 30 phút riêng. Sáu đồ họa WebP nằm trong media/bv-a1-02; đường dẫn /media/ tương ứng. Sáu ảnh thật Wikimedia Commons đã có nguồn/tác giả/giấy phép, REMOTE_ONLY do DNS. IMG04 (lịch bloc Tết) chưa có nguồn đáp ứng quyền sử dụng; ghi trong pending_sources.csv, không đưa URL giả. Không thay bằng ảnh giả; lịch hẹn giả định GRAPHIC-03 là học liệu đọc hiểu, không phải ảnh lịch thực tế. Video chưa kiểm tra nhúng. Phiên âm tham khảo cần chuyên gia thẩm định.

## Cài đặt
Thay thư mục course-packages/A1_2_Thoi_gian_cuoc_hen_va_gia_dinh/ bằng nội dung ZIP, giữ nguyên mã BV-A1-02. Backend runtime tự xử lý media, đồng bộ nội dung, gắn Quiz và xuất bản nếu hợp lệ. Không sửa các khóa khác. QF là COURSE, isFinal=true, L03; QUIZ cuối L03 (A21). Kiểm tra readiness thực tế và vòng phụ thuộc hoàn thành lesson/final. Không hạ validation hoặc tạo quiz trùng.

## Cập nhật an toàn
activity_identity_migration.csv là bảng đối chiếu thứ tự cũ/mới cho người tích hợp, không phải sheet chuẩn importer. Cần đối chiếu mapping ổn định đã lưu trong DB trước khi cập nhật; không giả định importer tự đọc CSV này. Giữ ID các activity cũ được giữ lại; thêm ID cho hoạt động mới, lưu trữ A16 cũ an toàn. question_identity_migration.csv ghi rõ câu mới/chỉnh sửa và câu cũ cần giữ lịch sử. Không ghi đè nội dung đã làm, không xóa quiz attempts hoặc question versions. Nếu không thể đồng bộ an toàn, giữ dữ liệu cũ và báo blocker. Không trực tiếp chạy DB trong phiên cài đặt. Chưa kiểm thử runtime. Kiểm tra file validation.json.
