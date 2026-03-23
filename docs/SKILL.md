# SKILL

File gốc:
- docs/BA_CHAT_APP.md

Mục tiêu:
- Giữ cách làm nhất quán
- Tối ưu cho dự án chat realtime
- Tránh các mẫu code gây khó bảo trì

---

## 1. Kiến trúc bắt buộc
- Controller không chứa business logic
- Service là nơi xử lý chính
- Repository chỉ phục vụ truy vấn dữ liệu
- WebSocket chỉ làm nhiệm vụ nhận/gửi realtime, không nhồi logic phức tạp

---

## 2. Chat realtime
- Message phải được validate trước khi lưu
- Phải lưu DB trước hoặc đồng thời với việc broadcast tùy flow đã chốt
- Có cơ chế mapping conversationId rõ ràng
- Có read/unread status
- Có trạng thái online/offline tối thiểu

---

## 3. Authentication
- Ưu tiên JWT nếu BA chưa chốt cơ chế khác
- Không tự ý đổi auth flow nếu context đã chốt
- Secret phải đi từ env

---

## 4. Database
### Nếu dùng PostgreSQL
- Dùng quan hệ rõ ràng cho user / conversation / message
- Tách bảng participant nếu cần many-to-many
- Index các cột truy vấn nhiều

### Nếu dùng MongoDB
- Document phải có structure rõ
- Tránh document phình quá lớn
- Chỉ embed khi thật sự hợp lý

---

## 5. Docker / Deploy
- App phải đọc `PORT` từ environment
- Không hardcode URL DB
- Không hardcode credentials
- Dockerfile phải build được trong CI/CD hoặc khi deploy Heroku
- Không phụ thuộc local-only path

---

## 6. Logging / Debug
- Khi lỗi, đọc log trước
- Ghi log ngắn nhưng đủ thông tin
- Log phải chỉ ra:
  - action
  - user/context
  - conversation/message id nếu có
  - error gốc

---

## 7. Code quality
- Thay đổi nhỏ, rõ ràng, kiểm soát được
- Không refactor lan rộng nếu không cần
- Không tạo abstraction thừa
- Không làm khác BA chỉ vì “thấy hay hơn”

---

## 8. Cách tư duy khi sửa
1. Đọc BA
2. Đọc context
3. Xác định đúng scope
4. Sửa tối thiểu
5. Test liên quan
6. Cập nhật context

---

## 9. Anti-pattern
- Logic chat nằm trong controller
- Socket handler ôm luôn persistence
- Query DB trực tiếp từ UI flow
- Tạo model không bám BA
- Sửa nhiều module cùng lúc khi chỉ cần một module