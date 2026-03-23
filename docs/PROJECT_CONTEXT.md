# PROJECT_CONTEXT

File gốc tham chiếu:
- BA_CHAT_APP.md

Mục tiêu của file này:
- Ghi trạng thái hiện tại của dự án
- Giữ quyết định đã chốt
- Giảm việc đọc lại codebase

---

## 1. Tổng quan
- Tên dự án: Chat Realtime App
- BA gốc: BA_CHAT_APP.md
- Backend: Spring Boot / Java 17
- Realtime: WebSocket / STOMP
- Database: PostgreSQL hoặc MongoDB
- Deploy mục tiêu: Heroku
- Container: Docker

---

## 2. Phạm vi nghiệp vụ
### Đã chốt
- Authentication
- Chat 1-1 realtime
- Lưu lịch sử message
- Online/offline
- Unread/read status
- Docker hóa để deploy

### Chưa làm
- Group chat
- Audio/video call
- File sharing lớn
- Bot/AI chat

---

## 3. Kiến trúc hiện tại
### Backend layers
- Controller
- Service
- Repository
- Security
- WebSocket handler / STOMP

### Data flow
- REST API cho auth, user, load history
- WebSocket cho realtime message
- DB lưu conversation/message/user state

---

## 4. Công nghệ đang dùng

| Layer | Công nghệ | Version |
|---|---|---|
| Language | Java | 17 |
| Framework | Spring Boot | 3.2.4 |
| Security | Spring Security + jjwt | 6.x / 0.12.5 |
| Realtime | WebSocket STOMP + SockJS | Spring 6.1 |
| ORM | Spring Data JPA + Hibernate | 6.4 |
| Connection Pool | HikariCP | 5.0.1 |
| Validation | Jakarta Validation | 3.0 |
| Lombok | Lombok | 1.18.30 |
| Build | Maven | 3.9.x |
| Container | Docker (multi-stage) | eclipse-temurin:17-jre |

### Database
- **PostgreSQL 16** trên Railway (chọn dứt khoát, bỏ MongoDB)
- Table: users, conversations, conversation_participants, messages, message_receipts

### Deploy
- Heroku container / Docker
- App phải đọc `PORT` từ env

---

## 5. File quan trọng
- controller/ – AuthController, UserController, ConversationController, MessageController
- service/ – AuthService, ConversationService, MessageService, **ReadStatusService**, CurrentUserService
- repository/ – UserRepository, ConversationRepository, MessageRepository, MessageReceiptRepository, ...
- security/ – JwtUtil, JwtAuthFilter, UserDetailsServiceImpl
- config/ – SecurityConfig, WebSocketConfig (có WebSocketAuthInterceptor)
- websocket/ – WebSocketAuthInterceptor
- entity/ – User, Conversation, ConversationParticipant, Message, MessageReceipt
- dto/ – AuthDto, MessageDto, **ReadStatusDto**
- src/main/resources/application.yml
- Dockerfile (multi-stage: Maven → JRE)
- docker-compose.yml
- .env.example
- pom.xml

---

## 6. Quy ước code
- Controller chỉ nhận request / response
- Service xử lý business logic
- Repository chỉ query data
- Không hardcode config
- Không đặt logic nghiệp vụ trong WebSocket handler
- Không để API phụ thuộc trực tiếp vào DB schema cụ thể

---

## 7. Trạng thái hiện tại
### DONE
- [2026-03-23] Init skeleton: pom.xml, entity (5 bảng), repository (5), service (3), controller (4), security (JWT), WebSocket config, Dockerfile multi-stage, docker-compose
- [2026-03-23] Fix timezone: static TimeZone.setDefault(UTC) trong ChatApplication
- [2026-03-23] Fix resolve userId: CurrentUserService, fix ConversationController + MessageController
- [2026-03-23] WebSocket JWT auth: WebSocketAuthInterceptor validate JWT khi STOMP CONNECT
- [2026-03-23] Unread count + Mark as read: ReadStatusService, GET /unread, POST /read, WS push ReadEvent
- [2026-03-23] Heroku deploy readiness: heroku.yml, application-prod.yml, Dockerfile ENV prod, DEPLOY.md

### DOING
- (chưa có)

### TODO
- [ ] Online/offline status khi disconnect WebSocket
- [ ] Unit tests AuthService
- [ ] Integration test
- [ ] Deploy lên Heroku

---

## 8. Lỗi / issue đã gặp
- ...

---

## 9. Cấu hình môi trường
### Bắt buộc
- PORT
- JWT_SECRET
- SPRING_PROFILES_ACTIVE

### Nếu dùng PostgreSQL
- SPRING_DATASOURCE_URL
- SPRING_DATASOURCE_USERNAME
- SPRING_DATASOURCE_PASSWORD

### Nếu dùng MongoDB
- MONGODB_URI

---

## 10. Run / build / test
### Run local (Docker)
```bash
docker-compose up --build
# App: http://localhost:8080
```

### Run local (Maven)
```bash
# Cần Postgres chạy local trước
mvn spring-boot:run
```

### Build jar
```bash
mvn package -DskipTests
```

### Test
```bash
mvn test
```

### Logs
- ...

---

## 11. DECISION_LOG
### [2026-03-23]
- Quyết định: Dùng PostgreSQL (Railway) làm DB mặc định, bỏ MongoDB option
- Lý do: BA khuyến nghị PostgreSQL, RDBMS phù hợp với quan hệ conversation/participant/message
- Tác động: Chỉ có JPA/PostgreSQL driver, không có MongoDB
- File liên quan: pom.xml, application.yml

### [2026-03-23]
- Quyết định: Multi-stage Dockerfile (Maven build + JRE run)
- Lý do: Giảm image size, không cần JDK ở production
- Tác động: Build lâu hơn lần đầu vì download Maven trong container
- File liên quan: Dockerfile

### [2026-03-23]
- Quyết định: jjwt 0.12.5 (API mới, không deprecated)
- Lý do: Spring Boot 3 + Java 17, tránh dùng API cũ
- Tác động: Syntax khác jjwt 0.9.x: Jwts.builder().subject(), .verifyWith()
- File liên quan: pom.xml, JwtUtil.java