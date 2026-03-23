package com.heroku.chat.exception;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ExceptionResponse {
    private String description;
    private String message;
    private String messageCode;
    private String path;
    private int status;
    private long timestamp;
}
