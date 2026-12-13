# AV-C1-02 – C1.2 Xã hội và môi trường

Cấu trúc theo ZIP C1.1 do người dùng cung cấp: 7 sheet Course Studio, 2 Module, 6 Lesson × 90 phút, 121 Activity, 180 mục từ, 6 hội thoại, 54 bài thực hành chấm điểm, 7 Quiz (72 + 40), 20 WebP, 6 ảnh thật REMOTE_ONLY, 2 video bổ trợ. QF COURSE, isFinal=true, C02-W-A21, 60 phút, 70%, 3 lượt. Không tạo test code.

## Nội dung và triển khai
Giữ sáu chủ đề văn hóa lịch sử từ gói C1.2 cũ. Chuyển 3 câu của mỗi Lesson sang QF, tổng không đổi. Bổ sung nghĩa, từ loại, phiên âm tham khảo và ví dụ song ngữ; sửa payload theo mẫu, chuyển IMAGE thành illustrations, thêm FLASHCARD/PRACTICE, bỏ bài nghe chưa có audio. Mapping 112 câu, gồm 30 câu trực tiếp văn hóa/lịch sử, ở media/culture_quiz_mapping.csv.

Giải nén vào course-packages/C1_2_Xa_hoi_va_moi_truong/ tại root Backend. Dùng importer/media/upsert/publication hiện có, giữ ID và tiến độ. Các số liệu, tình huống quy hoạch, chính sách và cuộc họp là giả định. Tư liệu lịch sử/ảnh/video giữ theo nguồn trong ZIP C1.2 người dùng cung cấp, chưa xác minh trực tuyến lại; ảnh remote cần Backend kiểm tra và tải. Phiên âm eSpeak chỉ tham khảo, chưa thẩm định. Kiểm tra offline không chứng minh import, scoring hoặc publication runtime. Không tự sửa code Backend.
