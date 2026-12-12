# BV-A1-00 – Package học liệu

- 3 module, 12 lesson, 202 activity, 13 quiz, 126 câu hỏi; giữ nguyên mã và schema 7 sheet.
- Không dùng ảnh cho VOCABULARY hay FLASHCARD; giữ nguyên chữ, nghĩa, IPA và ví dụ. Không AUDIO, LISTENING, LISTEN_AND_TYPE, LISTEN_AND_CHOOSE.
- Chỉ giữ đồ họa có chức năng học liệu (bảng chữ cái, sơ đồ tên và gia đình, bảng thanh điệu, cấu tạo tiếng). Bỏ thẻ chữ dư thừa.
- Các ảnh bối cảnh, văn hóa và ảnh lựa chọn trong quiz là URL ảnh chụp có trang nguồn, tác giả, giấy phép. Không có byte ảnh thật trong ZIP do môi trường tải ảnh lỗi DNS. Không dùng ảnh giả. `sources.csv` giữ schema cũ; `photo_credits.csv` là danh sách ghi công bổ sung (không phải schema workbook).
- Backend phải tự xử lý các nguồn REMOTE_ONLY khi Run, xác minh metadata qua Wikimedia Commons API, chọn thumbnail hợp lệ khi ảnh gốc vượt kích thước cho phép, lưu media và cập nhật URL. Không bỏ qua kiểm tra giấy phép hoặc quyền riêng tư. Hiển thị ghi công kèm nguồn/giấy phép, ghi rõ nếu có chỉnh sửa.
- `activity_media_paths.csv` là đường dẫn JSON chính xác; `activity_media_mapping.csv` là mapping tương thích cũ; `question_media_mapping.csv` và `course_media_mapping.csv` được xây dựng lại theo dữ liệu mới.
- 12 câu chọn ảnh chữ đã đổi sang MULTIPLE_CHOICE; 4 câu nhận diện ảnh thật dùng IMAGE_SELECTION. Giữ questionKey, quizKey và tổng số câu; nếu đã có bài làm, phải tạo phiên bản câu hỏi theo cơ chế an toàn, không ghi đè lịch sử.
- `videos.csv` và `content_sources.csv` giữ nguyên từ gói trước; chưa kiểm tra phát nhúng hoặc độ bao phủ của mọi video.
- Không xóa DB hay ghi đè lịch sử học. Package thay thế bản cũ cùng courseCode; không giữ hai bản đồng thời. Import runtime chưa được kiểm thử.
