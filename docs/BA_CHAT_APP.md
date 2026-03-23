# 📘 BUSINESS ANALYSIS – REALTIME CHAT SYSTEM

---

# 1. 📌 Project Overview

## 1.1 Tên dự án

Realtime Chat System

## 1.2 Mục tiêu

Xây dựng hệ thống chat realtime cho phép:

* Nhắn tin 1-1 theo thời gian thực
* Lưu lịch sử tin nhắn
* Quản lý trạng thái (online, đã xem)
* Deploy dễ dàng bằng Docker lên Heroku

## 1.3 Công nghệ chính

| Layer | Công nghệ | Ghi chú |
| ----- | --------- | ------- |
| Backend | Spring Boot 3.2.4 (Java 17) | Maven build |
| Security | Spring Security 6 + JWT (jjwt 0.12.5) | Stateless, BCrypt password |
| Realtime | WebSocket (STOMP) + SockJS | ChannelInterceptor JWT auth |
| Database | PostgreSQL 16 (Railway) | Spring Data JPA + Hibernate 6 |
| Connection Pool | HikariCP | max-pool-size 5 (Railway free tier) |
| Deploy | Docker (multi-stage) + Heroku | PORT đọc từ env |

---

# 2. 🎯 Scope

## 2.1 In Scope

* Authentication (JWT)
* Chat 1-1 realtime
* Message persistence
* Online/offline status
* Unread count
* Basic user profile

## 2.2 Out of Scope

* Video call
* Group chat (phase 2)
* AI chatbot
* File storage lớn

---

# 3. 👤 Actors

| Actor  | Mô tả               |
| ------ | ------------------- |
| User   | Người dùng hệ thống |
| Admin  | Quản trị            |
| System | Backend             |

---

# 4. 🔄 Use Cases

## 4.1 UC01 – Đăng ký

User tạo tài khoản

## 4.2 UC02 – Đăng nhập

User login → nhận JWT

## 4.3 UC03 – Gửi tin nhắn

User gửi message realtime

## 4.4 UC04 – Nhận tin nhắn

User nhận message qua WebSocket

## 4.5 UC05 – Xem lịch sử chat

Load message từ DB

## 4.6 UC06 – Trạng thái online

User online/offline

---

# 5. 🧠 Business Rules

* Một conversation chỉ giữa 2 user
* Message phải thuộc conversation
* Message có trạng thái:

  * SENT
  * DELIVERED
  * READ
* User offline → message lưu DB
* User online → push realtime

---

# 6. 🏗 System Architecture

## 6.1 Tổng quan

Client → REST API → Service → DB
Client ↔ WebSocket ↔ Server

## 6.2 Layers

* Controller (REST + WS)
* Service (business logic)
* Repository (DB)
* Security (JWT Filter)

---

# 7. 🗄 Database Design

---

## 7.1 PostgreSQL (Khuyến nghị)

### users

* id (UUID)
* email
* password
* created_at

### conversations

* id
* created_at

### conversation_participants

* conversation_id
* user_id

### messages

* id
* conversation_id
* sender_id
* content
* created_at
* status

### message_receipts

* message_id
* user_id
* status

---

## 7.2 MongoDB (Alternative)

### users

### conversations

### messages

Message document:

* senderId
* conversationId
* content
* status
* timestamp

---

# 8. 🔌 API Design

## Auth

POST /api/auth/register
POST /api/auth/login

---

## User

GET /api/users/search
GET /api/users/{id}

---

## Chat

```
GET  /api/conversations                       # Danh sách hội thoại của user
POST /api/conversations                       # Tạo/lấy hội thoại với targetUserId

GET  /api/messages/{conversationId}           # Lịch sử tin nhắn
POST /api/messages                            # Gửi tin nhắn qua REST
GET  /api/messages/{conversationId}/unread    # Đếm số tin chưa đọc
POST /api/messages/{conversationId}/read      # Đánh dấu tất cả đã đọc
```

---

# 9. ⚡ WebSocket Design

Endpoint:

```
/ws
```

Topics:

```
/topic/messages/{conversationId}
```

Send:

```
/app/chat.send
```

---

# 10. 🔄 Flow

## 10.1 Login Flow

1. User login
2. Backend trả JWT
3. Client connect WebSocket

## 10.2 Send Message Flow

1. Client gửi message
2. Backend validate
3. Lưu DB
4. Push qua WebSocket

## 10.3 Receive Message Flow

* Nếu online → nhận realtime
* Nếu offline → load từ DB

---

# 11. 🔐 Security

* JWT Authentication
* Validate request
* CORS config
* Không hardcode secret

---

# 12. ⚙️ Environment Variables

```
PORT=
SPRING_PROFILES_ACTIVE=
DATABASE_URL=
JWT_SECRET=
MONGODB_URI=
```

---

# 13. 🐳 Docker Requirements

## 13.1 Yêu cầu

* App đọc port từ:

```
server.port=${PORT:8080}
```

* Không hardcode config
* Build bằng Maven/Gradle

---

## 13.2 Dockerfile (gợi ý)

```dockerfile
FROM eclipse-temurin:17-jdk

WORKDIR /app

COPY target/app.jar app.jar

ENTRYPOINT ["java","-jar","/app/app.jar"]
```

---

# 14. 🚀 Deployment

## 14.1 Local

* Docker run
* DB local hoặc cloud

## 14.2 Heroku

* Deploy bằng container
* Bind PORT env
* Set config vars

## 14.3 Database

### PostgreSQL

* Railway

### MongoDB

* Atlas

---

# 15. ⚠️ Risks

| Risk               | Solution             |
| ------------------ | -------------------- |
| WebSocket fail     | Retry + reconnect    |
| DB connection fail | Retry + health check |
| Heroku crash       | Check logs           |

---

# 16. ✅ Definition of Done

* Login hoạt động
* Chat realtime hoạt động
* Lưu message OK
* Deploy Docker OK
* Kết nối DB online OK

---

# 17. 🧠 Notes for Agent

* LUÔN đọc file này trước khi đọc code
* Không scan toàn repo nếu đã có thông tin
* Khi update feature → update file này

---
