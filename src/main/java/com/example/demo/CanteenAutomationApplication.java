package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@SpringBootApplication
@RequiredArgsConstructor
@Component
public class CanteenAutomationApplication {

    public static void main(String[] args) {
        SpringApplication.run(CanteenAutomationApplication.class, args);
    }

}
