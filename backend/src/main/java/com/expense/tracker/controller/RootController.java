package com.expense.tracker.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 根路径处理器
 * 处理 http://localhost:8080/ 访问，避免 NoResourceFoundException
 */
@RestController
public class RootController {

    @GetMapping("/")
    public Map<String, Object> root() {
        return Map.of(
                "name", "日常开销记录系统",
                "version", "1.0.0",
                "api", "/api",
                "docs", Map.of(
                        "expenses", "GET/POST /api/expenses",
                        "expenseById", "GET/PUT/DELETE /api/expenses/{id}",
                        "types", "GET /api/expenses/types"
                )
        );
    }
}
