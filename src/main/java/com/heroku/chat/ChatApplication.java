package com.heroku.chat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class ChatApplication {

    static {
        // Fix: Railway PostgreSQL không nhận "Asia/Saigon"
        // Phải override timezone TRƯỚC khi JDBC driver kết nối
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    public static void main(String[] args) {
        SpringApplication.run(ChatApplication.class, args);
    }
}
