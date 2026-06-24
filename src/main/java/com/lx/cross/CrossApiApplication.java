package com.lx.cross;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class CrossApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(CrossApiApplication.class, args);
    }
}
