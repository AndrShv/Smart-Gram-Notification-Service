package com.example.project;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class NotificationApplication {
    public static void main(String[] args) {
        org.springframework.boot.SpringApplication.run(NotificationApplication.class, args);
        //docker exec -it notificationservice-mysql mysql -u root -p
        //k6 run notification-stress-test.js
    }
}
