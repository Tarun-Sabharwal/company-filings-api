package com.company.filings;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class FilingsApplication {
    public static void main(String[] args) {
        SpringApplication.run(FilingsApplication.class, args);
    }
}
