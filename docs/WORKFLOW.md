# WORKFLOW

File gốc phải đọc đầu tiên:
- BA_CHAT_APP.md

Mục tiêu:
- Giảm số file phải đọc
- Giảm việc đọc lại toàn bộ code
- Giữ tiến độ của dự án luôn rõ ràng

---

## /ask
Dùng khi chỉ cần phân tích, tư vấn, đề xuất hướng làm.

Quy tắc:
1. Đọc `docs/BA_CHAT_APP.md`
2. Đọc `docs/PROJECT_CONTEXT.md`
3. Chỉ mở thêm file khi thật sự cần thiết
4. Không sửa code
5. Không ghi file
6. Chỉ trả về:
   - nguyên nhân
   - hướng xử lý
   - patch/code mẫu nếu cần
   - rủi ro

Kết quả mong muốn:
- Người dùng copy code hoặc tự quyết định hướng đi

---

## /agent
Dùng khi cần tự sửa code trong repo.

Quy tắc:
1. Đọc `docs/BA_CHAT_APP.md`
2. Đọc `docs/PROJECT_CONTEXT.md`
3. Xác định đúng scope của task
4. Chỉ mở các file liên quan trực tiếp
5. Sửa theo cách nhỏ nhất có thể
6. Chạy kiểm tra/test liên quan nếu có
7. Cập nhật lại `docs/PROJECT_CONTEXT.md`
8. Báo rõ:
   - file đã sửa
   - lý do sửa
   - kết quả kiểm tra

Nguyên tắc:
- Không refactor lớn nếu không được yêu cầu
- Không mở rộng phạm vi task
- Không thay đổi kiến trúc nếu BA chưa chốt

---

## /resume
Dùng khi quay lại dự án sau một thời gian.

Quy tắc:
1. Đọc `docs/BA_CHAT_APP.md`
2. Đọc `docs/PROJECT_CONTEXT.md`
3. Xem mục `DOING`
4. Tiếp tục từ đúng chỗ đang dang dở
5. Không scan lại toàn repo nếu context đã đủ

---

## /feature
Dùng khi phát triển tính năng mới.

Quy trình:
1. Đọc `docs/BA_CHAT_APP.md`
2. Đọc `docs/PROJECT_CONTEXT.md`
3. Xác định feature thuộc module nào
4. Liệt kê file liên quan
5. Sửa từng phần nhỏ
6. Test
7. Cập nhật context

---

## /fix
Dùng khi sửa bug.

Quy trình:
1. Đọc `docs/BA_CHAT_APP.md`
2. Đọc `docs/PROJECT_CONTEXT.md`
3. Xác định bug và phạm vi ảnh hưởng
4. Sửa tối thiểu
5. Test lại
6. Ghi bug và cách xử lý vào context

---

## /debug
Dùng khi cần truy nguyên lỗi.

Quy trình:
1. Đọc `docs/BA_CHAT_APP.md`
2. Đọc `docs/PROJECT_CONTEXT.md`
3. Đọc log trước, không đoán mò
4. Chỉ mở file liên quan trực tiếp
5. Ghi lại nguyên nhân gốc
6. Ghi lại cách fix nếu đã xác định

---

## Quy tắc chung
- Ưu tiên `docs/BA_CHAT_APP.md` hơn mọi suy đoán
- Context hợp lệ thì không đọc lại toàn bộ codebase
- Mỗi task phải kết thúc bằng cập nhật `docs/PROJECT_CONTEXT.md`
- Nếu phát hiện quyết định mới, phải ghi vào `docs/DECISION_LOG`
- Nếu thiếu dữ kiện, chỉ hỏi khi thật sự cần thiết