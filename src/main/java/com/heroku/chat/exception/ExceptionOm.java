package com.heroku.chat.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ExceptionOm {
    
    // Mặc định cho lỗi hệ thống chung
    INTERNAL_SERVER_ERROR("Lỗi hệ thống", HttpStatus.INTERNAL_SERVER_ERROR),
    
    // Auth & User
    PASSWORD_REQUIRE("Mật khẩu là bắt buộc", HttpStatus.BAD_REQUEST),
    EMAIL_ALREADY_EXISTS("Email đã được sử dụng", HttpStatus.CONFLICT),
    USER_NOT_FOUND("Không tìm thấy người dùng", HttpStatus.NOT_FOUND),
    UNAUTHORIZED("Không có quyền truy cập", HttpStatus.UNAUTHORIZED),
    DISPLAY_NAME_ALREADY_EXISTS("Tên hiển thị đã tồn tại", HttpStatus.BAD_REQUEST)
    ;

    private final String message;
    private final HttpStatus status;

    ExceptionOm(String message, HttpStatus status) {
        this.message = message;
        this.status = status;
    }

    /**
     * Lấy ra dữ liệu string message của Enum
     */
    public String val() {
        return this.message;
    }
}
