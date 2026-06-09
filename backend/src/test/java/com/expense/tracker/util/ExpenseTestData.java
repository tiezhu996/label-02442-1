package com.expense.tracker.util;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.expense.tracker.dto.ExpenseQuery;
import com.expense.tracker.dto.ExpenseRequest;
import com.expense.tracker.model.Expense;
import com.expense.tracker.model.ExpenseType;

public class ExpenseTestData {

    public static final LocalDateTime TEST_TIME_1 = LocalDateTime.of(2024, 1, 15, 12, 30, 0);
    public static final LocalDateTime TEST_TIME_2 = LocalDateTime.of(2024, 1, 20, 18, 45, 0);
    public static final LocalDateTime TEST_TIME_3 = LocalDateTime.of(2024, 2, 5, 9, 0, 0);

    public static Expense createTestExpense(Long id, ExpenseType type, BigDecimal amount, String purpose, LocalDateTime time) {
        return Expense.builder()
                .id(id)
                .time(time)
                .amount(amount)
                .purpose(purpose)
                .type(type)
                .remark("测试备注")
                .createdAt(time)
                .updatedAt(time)
                .build();
    }

    public static Expense createFoodExpense(Long id) {
        return createTestExpense(id, ExpenseType.FOOD, new BigDecimal("35.50"), "午餐", TEST_TIME_1);
    }

    public static Expense createTransportExpense(Long id) {
        return createTestExpense(id, ExpenseType.TRANSPORT, new BigDecimal("15.00"), "地铁", TEST_TIME_2);
    }

    public static Expense createShoppingExpense(Long id) {
        return createTestExpense(id, ExpenseType.SHOPPING, new BigDecimal("299.99"), "衣服", TEST_TIME_3);
    }

    public static List<Expense> createTestExpenseList() {
        List<Expense> expenses = new ArrayList<>();
        expenses.add(createFoodExpense(1L));
        expenses.add(createTransportExpense(2L));
        expenses.add(createShoppingExpense(3L));
        return expenses;
    }

    public static ExpenseRequest createValidExpenseRequest() {
        ExpenseRequest request = new ExpenseRequest();
        request.setTime(TEST_TIME_1);
        request.setAmount(new BigDecimal("50.00"));
        request.setPurpose("测试用途");
        request.setType(ExpenseType.FOOD);
        request.setRemark("测试备注");
        return request;
    }

    public static ExpenseRequest createExpenseRequestWithoutTime() {
        ExpenseRequest request = createValidExpenseRequest();
        request.setTime(null);
        return request;
    }

    public static ExpenseRequest createExpenseRequestWithZeroAmount() {
        ExpenseRequest request = createValidExpenseRequest();
        request.setAmount(BigDecimal.ZERO);
        return request;
    }

    public static ExpenseRequest createExpenseRequestWithNegativeAmount() {
        ExpenseRequest request = createValidExpenseRequest();
        request.setAmount(new BigDecimal("-10.00"));
        return request;
    }

    public static ExpenseRequest createExpenseRequestWithoutPurpose() {
        ExpenseRequest request = createValidExpenseRequest();
        request.setPurpose(null);
        return request;
    }

    public static ExpenseRequest createExpenseRequestWithEmptyPurpose() {
        ExpenseRequest request = createValidExpenseRequest();
        request.setPurpose("   ");
        return request;
    }

    public static ExpenseRequest createExpenseRequestWithLongPurpose() {
        ExpenseRequest request = createValidExpenseRequest();
        request.setPurpose("a".repeat(101));
        return request;
    }

    public static ExpenseRequest createExpenseRequestWithoutType() {
        ExpenseRequest request = createValidExpenseRequest();
        request.setType(null);
        return request;
    }

    public static ExpenseRequest createExpenseRequestWithLongRemark() {
        ExpenseRequest request = createValidExpenseRequest();
        request.setRemark("a".repeat(201));
        return request;
    }

    public static ExpenseQuery createQueryByType(ExpenseType type) {
        ExpenseQuery query = new ExpenseQuery();
        query.setType(type);
        return query;
    }

    public static ExpenseQuery createQueryByAmountRange(BigDecimal min, BigDecimal max) {
        ExpenseQuery query = new ExpenseQuery();
        query.setMinAmount(min);
        query.setMaxAmount(max);
        return query;
    }

    public static ExpenseQuery createQueryByKeyword(String keyword) {
        ExpenseQuery query = new ExpenseQuery();
        query.setKeyword(keyword);
        return query;
    }

    public static ExpenseQuery createQueryByTimeRange(LocalDateTime start, LocalDateTime end) {
        ExpenseQuery query = new ExpenseQuery();
        query.setStartTime(start);
        query.setEndTime(end);
        return query;
    }
}
