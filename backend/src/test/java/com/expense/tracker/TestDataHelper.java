package com.expense.tracker;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import com.expense.tracker.dto.ExpenseQuery;
import com.expense.tracker.dto.ExpenseRequest;
import com.expense.tracker.dto.ExpenseResponse;
import com.expense.tracker.model.Expense;
import com.expense.tracker.model.ExpenseType;

public final class TestDataHelper {

    public static final LocalDateTime BASE_TIME = LocalDateTime.of(2025, 6, 1, 10, 0, 0);
    public static final LocalDateTime TIME_JUNE_01 = LocalDateTime.of(2025, 6, 1, 12, 0, 0);
    public static final LocalDateTime TIME_JUNE_15 = LocalDateTime.of(2025, 6, 15, 14, 30, 0);
    public static final LocalDateTime TIME_JULY_01 = LocalDateTime.of(2025, 7, 1, 9, 0, 0);

    public static final BigDecimal AMOUNT_LUNCH = new BigDecimal("35.50");
    public static final BigDecimal AMOUNT_TAXI = new BigDecimal("128.00");
    public static final BigDecimal AMOUNT_COURSE = new BigDecimal("299.00");
    public static final BigDecimal AMOUNT_RENT = new BigDecimal("3500.00");

    private TestDataHelper() {
    }

    public static ExpenseRequest buildFoodRequest() {
        ExpenseRequest request = new ExpenseRequest();
        request.setTime(TIME_JUNE_01);
        request.setAmount(AMOUNT_LUNCH);
        request.setPurpose("午餐");
        request.setType(ExpenseType.FOOD);
        request.setRemark("公司楼下快餐");
        return request;
    }

    public static ExpenseRequest buildTransportRequest() {
        ExpenseRequest request = new ExpenseRequest();
        request.setTime(TIME_JUNE_15);
        request.setAmount(AMOUNT_TAXI);
        request.setPurpose("打车去机场");
        request.setType(ExpenseType.TRANSPORT);
        return request;
    }

    public static ExpenseRequest buildEducationRequest() {
        ExpenseRequest request = new ExpenseRequest();
        request.setTime(TIME_JULY_01);
        request.setAmount(AMOUNT_COURSE);
        request.setPurpose("在线课程");
        request.setType(ExpenseType.EDUCATION);
        request.setRemark("Java进阶");
        return request;
    }

    public static ExpenseRequest buildHousingRequest() {
        ExpenseRequest request = new ExpenseRequest();
        request.setTime(TIME_JUNE_01);
        request.setAmount(AMOUNT_RENT);
        request.setPurpose("月租");
        request.setType(ExpenseType.HOUSING);
        return request;
    }

    public static Expense buildFoodExpense() {
        return Expense.builder()
                .id(1L)
                .time(TIME_JUNE_01)
                .amount(AMOUNT_LUNCH)
                .purpose("午餐")
                .type(ExpenseType.FOOD)
                .remark("公司楼下快餐")
                .createdAt(BASE_TIME)
                .updatedAt(BASE_TIME)
                .build();
    }

    public static Expense buildTransportExpense() {
        return Expense.builder()
                .id(2L)
                .time(TIME_JUNE_15)
                .amount(AMOUNT_TAXI)
                .purpose("打车去机场")
                .type(ExpenseType.TRANSPORT)
                .createdAt(BASE_TIME.plusDays(1))
                .updatedAt(BASE_TIME.plusDays(1))
                .build();
    }

    public static Expense buildEducationExpense() {
        return Expense.builder()
                .id(3L)
                .time(TIME_JULY_01)
                .amount(AMOUNT_COURSE)
                .purpose("在线课程")
                .type(ExpenseType.EDUCATION)
                .remark("Java进阶")
                .createdAt(BASE_TIME.plusDays(2))
                .updatedAt(BASE_TIME.plusDays(2))
                .build();
    }

    public static Expense buildHousingExpense() {
        return Expense.builder()
                .id(4L)
                .time(TIME_JUNE_01)
                .amount(AMOUNT_RENT)
                .purpose("月租")
                .type(ExpenseType.HOUSING)
                .createdAt(BASE_TIME)
                .updatedAt(BASE_TIME)
                .build();
    }

    public static List<Expense> allSampleExpenses() {
        return Arrays.asList(
                buildFoodExpense(),
                buildTransportExpense(),
                buildEducationExpense(),
                buildHousingExpense()
        );
    }

    public static ExpenseQuery buildTimeRangeQuery(LocalDateTime start, LocalDateTime end) {
        ExpenseQuery query = new ExpenseQuery();
        query.setStartTime(start);
        query.setEndTime(end);
        return query;
    }

    public static ExpenseQuery buildTypeQuery(ExpenseType type) {
        ExpenseQuery query = new ExpenseQuery();
        query.setType(type);
        return query;
    }

    public static ExpenseQuery buildAmountRangeQuery(BigDecimal min, BigDecimal max) {
        ExpenseQuery query = new ExpenseQuery();
        query.setMinAmount(min);
        query.setMaxAmount(max);
        return query;
    }

    public static ExpenseQuery buildKeywordQuery(String keyword) {
        ExpenseQuery query = new ExpenseQuery();
        query.setKeyword(keyword);
        return query;
    }

    public static ExpenseResponse buildFoodResponse() {
        return ExpenseResponse.builder()
                .id(1L)
                .time(TIME_JUNE_01)
                .amount(AMOUNT_LUNCH)
                .purpose("午餐")
                .type(ExpenseType.FOOD)
                .typeName("餐饮")
                .typeIcon("🍜")
                .typeColor("#FECACA")
                .remark("公司楼下快餐")
                .createdAt(BASE_TIME)
                .updatedAt(BASE_TIME)
                .build();
    }

    public static ExpenseResponse buildTransportResponse() {
        return ExpenseResponse.builder()
                .id(2L)
                .time(TIME_JUNE_15)
                .amount(AMOUNT_TAXI)
                .purpose("打车去机场")
                .type(ExpenseType.TRANSPORT)
                .typeName("交通")
                .typeIcon("🚗")
                .typeColor("#BFDBFE")
                .createdAt(BASE_TIME.plusDays(1))
                .updatedAt(BASE_TIME.plusDays(1))
                .build();
    }
}
