# Giọng đọc tiếng Việt cho câu trả lời AI

Câu cố định trong bài học đã có file âm ở frontend. Câu AI sinh ra lúc chat do dịch vụ này đọc, bằng
cùng giọng Piper `vi_VN-vais1000-medium` (CC BY 4.0).

Luồng chạy: web → `POST /api/ai/speech` (phải đăng nhập, tối đa 30 lần/phút/người) → backend →
`127.0.0.1:5005` trên cùng VPS. Cổng 5005 không mở ra ngoài. Chưa cài hoặc dịch vụ tắt thì web dùng
giọng tiếng Việt của máy như trước.

## Cài trên VPS (Ubuntu/Debian)

Chép `install.sh` và `speech_server.py` lên cùng một thư mục trên VPS rồi chạy:

```bash
sudo bash install.sh
```

Thấy `Speech service is running` là xong, không cần khởi động lại backend. Cập nhật cũng chạy lại lệnh này.

Kiểm tra và xem lỗi:

```bash
curl -X POST http://127.0.0.1:5005/speak -H 'Content-Type: application/json' -d '{"text":"Xin chào các bạn"}' -o thu.mp3
systemctl status hola-speech
journalctl -u hola-speech -n 50
```

Backend dùng địa chỉ khác (ví dụ chạy trong Docker) thì đặt `SPEECH_SERVICE_URL`. Để trống là tắt.

Gỡ: `sudo systemctl disable --now hola-speech && sudo rm -r /opt/hola-speech /etc/systemd/system/hola-speech.service`
