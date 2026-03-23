# 🚀 DEPLOY GUIDE – Heroku Container Stack

## Yêu cầu

- [Heroku CLI](https://devcenter.heroku.com/articles/heroku-cli) đã cài
- Docker Desktop đang chạy
- Git đã init trong thư mục dự án
- Railway PostgreSQL đã có (lấy connection string từ Railway Dashboard → Connect)

---

## Bước 1 – Init Git (nếu chưa có)

```bash
git init
git add .
git commit -m "init: chat backend skeleton"
```

---

## Bước 2 – Tạo Heroku app + bật Container Stack

```bash
# Đăng nhập Heroku
heroku login

# Tạo app (thay <your-app-name> bằng tên thật)
heroku create <your-app-name>

# Bật Container Stack (bắt buộc để dùng Dockerfile)
heroku stack:set container -a <your-app-name>
```

---

## Bước 3 – Set Config Vars trên Heroku

```bash
heroku config:set -a <your-app-name> \
  SPRING_PROFILES_ACTIVE=prod \
  SPRING_DATASOURCE_URL="jdbc:postgresql://<RAILWAY_TCP_PROXY_DOMAIN>:<RAILWAY_TCP_PROXY_PORT>/railway?sslmode=require" \
  SPRING_DATASOURCE_USERNAME=postgres \
  SPRING_DATASOURCE_PASSWORD=JZRaiiYKSXLfcLdelydzKJMGRDknAjZt \
  JWT_SECRET=<your-random-secret-min-32-chars>
```

> ⚠️ Lấy `RAILWAY_TCP_PROXY_DOMAIN` và `RAILWAY_TCP_PROXY_PORT` từ:
> Railway Dashboard → PostgreSQL service → tab **Connect** → **Public networking**

> ⚠️ `PORT` **KHÔNG cần set** – Heroku tự inject PORT vào container.

---

## Bước 4 – Deploy

```bash
# Push code lên Heroku (Heroku sẽ tự build Docker image)
git push heroku main
```

Hoặc nếu branch hiện tại không phải `main`:

```bash
git push heroku HEAD:main
```

---

## Bước 5 – Kiểm tra

```bash
# Xem logs real-time
heroku logs --tail -a <your-app-name>

# Mở app trên browser
heroku open -a <your-app-name>
```

App chạy thành công khi log có:

```
Started ChatApplication in X.XXX seconds
```

---

## Bước 6 – Test API nhanh

### Register

```bash
curl -X POST https://<your-app-name>.herokuapp.com/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"123456","displayName":"Test"}'
```

### Login

```bash
curl -X POST https://<your-app-name>.herokuapp.com/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"123456"}'
```

---

## ⚙️ Config Vars đầy đủ

| Key | Mô tả | Bắt buộc |
|-----|-------|----------|
| `SPRING_DATASOURCE_URL` | JDBC URL Railway PostgreSQL | ✅ |
| `SPRING_DATASOURCE_USERNAME` | postgres | ✅ |
| `SPRING_DATASOURCE_PASSWORD` | Railway password | ✅ |
| `JWT_SECRET` | Random string ≥ 32 ký tự | ✅ |
| `SPRING_PROFILES_ACTIVE` | `prod` | ✅ (mặc định trong Dockerfile) |
| `PORT` | Heroku tự inject | ❌ Không set |

---

## 🐛 Troubleshoot

| Lỗi | Nguyên nhân | Fix |
|-----|-------------|-----|
| `R10 Boot timeout` | App khởi động > 60s | Tăng dyno tier hoặc giảm startup time |
| `FATAL: invalid value for parameter "TimeZone"` | Không chạy trên Linux | Đã fix trong ChatApplication.java |
| `Connection refused` DB | Sai `SPRING_DATASOURCE_URL` | Kiểm tra Railway TCP proxy domain/port |
| `401 Unauthorized` | Thiếu JWT header | Gửi `Authorization: Bearer <token>` |
| `SSL error` | Thiếu `?sslmode=require` | Thêm vào cuối DATASOURCE_URL |
