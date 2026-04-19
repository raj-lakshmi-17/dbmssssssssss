package com.noticeboard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class NoticeboardApplication {
    public static void main(String[] args) {
        SpringApplication.run(NoticeboardApplication.class, args);
        System.out.println("✅ Digital Notice Board running at http://localhost:8080/api");
    }
}
