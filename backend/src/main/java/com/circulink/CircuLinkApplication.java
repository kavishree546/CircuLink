package com.circulink;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CircuLinkApplication {

    public static void main(String[] args) {
        SpringApplication.run(CircuLinkApplication.class, args);
    }
}
