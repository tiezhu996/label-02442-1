package com.expense.tracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@SpringBootApplication
public class ExpenseTrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExpenseTrackerApplication.class, args);
        log.info("========================================");
        log.info("  Startup Success!");
        log.info("  日常开销记录系统已启动");
        log.info("  API: http://localhost:8080/api");
        log.info("========================================");
    }
}
