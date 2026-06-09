package com.expense.tracker.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.expense.tracker.dto.ApiResponse;
import com.expense.tracker.dto.ExpenseQuery;
import com.expense.tracker.dto.ExpenseRequest;
import com.expense.tracker.dto.ExpenseResponse;
import com.expense.tracker.model.ExpenseType;
import com.expense.tracker.service.ExpenseService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 开销记录REST控制器
 */
@RestController
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    /**
     * 查询开销列表
     * GET /api/expenses
     */
    @GetMapping
    public ApiResponse<List<ExpenseResponse>> list(ExpenseQuery query) {
        List<ExpenseResponse> expenses = expenseService.findAll(query);
        return ApiResponse.success(expenses);
    }

    /**
     * 根据ID获取开销详情
     * GET /api/expenses/{id}
     */
    @GetMapping("/{id}")
    public ApiResponse<ExpenseResponse> getById(@PathVariable Long id) {
        ExpenseResponse expense = expenseService.findById(id);
        return ApiResponse.success(expense);
    }

    /**
     * 新增开销
     * POST /api/expenses
     */
    @PostMapping
    public ApiResponse<ExpenseResponse> create(@Valid @RequestBody ExpenseRequest request) {
        ExpenseResponse expense = expenseService.create(request);
        return ApiResponse.success("新增成功", expense);
    }

    /**
     * 修改开销
     * PUT /api/expenses/{id}
     */
    @PutMapping("/{id}")
    public ApiResponse<ExpenseResponse> update(@PathVariable Long id, 
                                                @Valid @RequestBody ExpenseRequest request) {
        ExpenseResponse expense = expenseService.update(id, request);
        return ApiResponse.success("修改成功", expense);
    }

    /**
     * 删除开销
     * DELETE /api/expenses/{id}
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        expenseService.delete(id);
        return ApiResponse.success("删除成功");
    }

    /**
     * 获取所有消费类型
     * GET /api/expenses/types
     */
    @GetMapping("/types")
    public ApiResponse<List<Map<String, String>>> getTypes() {
        List<Map<String, String>> types = expenseService.getAllTypes().stream()
                .map(type -> Map.of(
                        "code", type.name(),
                        "name", type.getDisplayName(),
                        "icon", type.getIcon(),
                        "color", type.getColor()
                ))
                .collect(Collectors.toList());
        return ApiResponse.success(types);
    }
}
