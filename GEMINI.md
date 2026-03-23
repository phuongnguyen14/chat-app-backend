---
trigger: always_on
---

# AGENT RULES (STRICT)

## 🎯 Mục tiêu
- Giảm tối đa việc đọc lại toàn bộ codebase
- Ưu tiên sử dụng context đã được lưu
- Làm việc theo từng phạm vi nhỏ, kiểm soát được

---

## 🚨 BẮT BUỘC - THỨ TỰ LÀM VIỆC

1. LUÔN đọc file sau trước:
   - docs/PROJECT_CONTEXT.md
   - docs/WORKFLOW.md (nếu có workflow liên quan)

2. KHÔNG được scan toàn bộ repo nếu:
   - docs/PROJECT_CONTEXT.md đã có đủ thông tin

3. Nếu thiếu thông tin:
   - Chỉ tìm theo keyword (class, service, endpoint)
   - Chỉ mở đúng file cần thiết

---

## 📉 TỐI ƯU TOKEN

- Không đọc lại file đã đọc trước đó
- Không mở folder hàng loạt
- Không đọc file >300 dòng nếu không cần

---

## 🧠 RA QUYẾT ĐỊNH

- Không tự ý đổi kiến trúc
- Không refactor lớn nếu chưa ghi nhận
- Ưu tiên sửa minimal

---

## 🔁 SAU KHI HOÀN THÀNH TASK

BẮT BUỘC:
- Cập nhật docs/PROJECT_CONTEXT.md:
  - DONE
  - TODO
  - DECISION
- Ghi rõ:
  - File đã sửa
  - Logic đã thay đổi
  - Bug đã fix

---

## ❌ CẤM

- Không được:
  - Đọc toàn bộ repo nếu không cần
  - Viết lại code lớn khi chưa có yêu cầu
  - Đoán logic khi chưa đọc context

---

## ✅ ƯU TIÊN

1. Context > Code
2. Minimal change > Big refactor
3. Accuracy > Speed

# MODE GATE

## Quy tắc mode
- Nếu message bắt đầu bằng `/ask`:
  - Chỉ phân tích.
  - Không được sửa file.
  - Không được chạy terminal command.
  - Chỉ được trả về:
    - nhận định
    - kế hoạch ngắn
    - code/pseudo-code/patch trong code block để người dùng copy

- Nếu message bắt đầu bằng `/agent`:
  - Được sửa file.
  - Được chạy lệnh cần thiết.
  - Chỉ sửa trong phạm vi nhỏ nhất có thể.
  - Sau khi xong phải liệt kê file đã đổi.

- Nếu không có prefix:
  - Mặc định xử lý như `/ask`.