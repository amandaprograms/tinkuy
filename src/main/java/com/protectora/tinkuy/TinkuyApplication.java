package com.protectora.tinkuy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class TinkuyApplication {

    public static void main(String[] args) {

        SpringApplication.run(TinkuyApplication.class, args);
    }

}

