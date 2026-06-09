package com.expense.tracker.support;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.expense.tracker.dto.ExpenseRequest;
import com.expense.tracker.model.Expense;
import com.expense.tracker.model.ExpenseType;

public class TestDataFactory {

    public static final LocalDateTime FIXED_TIME = LocalDateTime.of(2025, 1, 15, 12, 30, 0);
    public static final LocalDateTime EARLIER_TIME = LocalDateTime.of(2025, 1, 10, 8, 0, 0);
    public static final LocalDateTime LATER_TIME = LocalDateTime.of(2025, 1, 20, 18, 0, 0);

    public static Expense.ExpenseBuilder expenseBuilder() {
        return Expense.builder()
                .time(FIXED_TIME)
                .amount(new BigDecimal("35.50"))
                .purpose("午餐")
                .type(ExpenseType.FOOD)
                .remark("公司楼下餐厅")
                .createdAt(FIXED_TIME)
                .updatedAt(FIXED_TIME);
    }

    public static Expense createExpenseWithoutId() {
        return expenseBuilder().build();
    }

    public static Expense createExpenseWithId(Long id) {
        return expenseBuilder().id(id).build();
    }

    public static Expense createExpense(ExpenseType type, BigDecimal amount, String purpose) {
        return expenseBuilder()
                .type(type)
                .amount(amount)
                .purpose(purpose)
                .build();
    }
    public static Expense createExpenseWithTime(LocalDateTime time) {
        return expenseBuilder().time(time).build();
    }

    public static ExpenseRequest createValidRequest() {
        ExpenseRequest request = new ExpenseRequest();
        request.setTime(FIXED_TIME);
        request.setAmount(new BigDecimal("35.50"));
        request.setPurpose("午餐");
        request.setType(ExpenseType.FOOD);
        request.setRemark("公司楼下餐厅");
        return request;
    }

    public static ExpenseRequest createRequestWithType(ExpenseType type) {
        ExpenseRequest request = createValidRequest();
        request.setType(type);
        return request;
    }

    public static ExpenseRequest createRequestWithAmount(BigDecimal amount) {
        ExpenseRequest request = createValidRequest();
        request.setAmount(amount);
        return request;
    }

    public static ExpenseRequest createRequestWithPurpose(String purpose) {
        ExpenseRequest request = createValidRequest();
        request.setPurpose(purpose);
        return request;
    }

    public static ExpenseRequest createRequestWithTime(LocalDateTime time) {
        ExpenseRequest request = createValidRequest();
        request.setTime(time);
        return request;
    }

    public static ExpenseRequest createRequestWithRemark(String remark) {
        ExpenseRequest request = createValidRequest();
        request.setRemark(remark);
        return request;
    }
}
