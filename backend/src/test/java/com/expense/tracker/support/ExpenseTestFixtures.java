package com.expense.tracker.support;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.expense.tracker.dto.ExpenseRequest;
import com.expense.tracker.model.Expense;
import com.expense.tracker.model.ExpenseType;

/**
 * 开销模块共享测试数据夹具
 * 同时供 Web 层与控制台层测试复用
 */
public final class ExpenseTestFixtures {

    public static final LocalDateTime LUNCH_TIME = LocalDateTime.of(2024, 6, 1, 12, 30, 0);
    public static final LocalDateTime DINNER_TIME = LocalDateTime.of(2024, 6, 1, 19, 0, 0);
    public static final LocalDateTime TRANSPORT_TIME = LocalDateTime.of(2024, 6, 2, 8, 30, 0);

    private ExpenseTestFixtures() {
    }

    /** 构造一条午餐开销请求（FOOD/35.50） */
    public static ExpenseRequest lunchRequest() {
        ExpenseRequest request = new ExpenseRequest();
        request.setTime(LUNCH_TIME);
        request.setAmount(new BigDecimal("35.50"));
        request.setPurpose("公司楼下午餐");
        request.setType(ExpenseType.FOOD);
        request.setRemark("和同事一起");
        return request;
    }

    /** 构造一条晚餐开销请求（FOOD/88.00） */
    public static ExpenseRequest dinnerRequest() {
        ExpenseRequest request = new ExpenseRequest();
        request.setTime(DINNER_TIME);
        request.setAmount(new BigDecimal("88.00"));
        request.setPurpose("家庭聚餐");
        request.setType(ExpenseType.FOOD);
        request.setRemark(null);
        return request;
    }

    /** 构造一条地铁交通开销请求（TRANSPORT/6.00） */
    public static ExpenseRequest transportRequest() {
        ExpenseRequest request = new ExpenseRequest();
        request.setTime(TRANSPORT_TIME);
        request.setAmount(new BigDecimal("6.00"));
        request.setPurpose("地铁通勤");
        request.setType(ExpenseType.TRANSPORT);
        request.setRemark("早高峰");
        return request;
    }

    /** 构造对应的 Expense 实体（未持久化，未填充 id） */
    public static Expense lunchEntity() {
        return Expense.builder()
                .time(LUNCH_TIME)
                .amount(new BigDecimal("35.50"))
                .purpose("公司楼下午餐")
                .type(ExpenseType.FOOD)
                .remark("和同事一起")
                .createdAt(LUNCH_TIME)
                .updatedAt(LUNCH_TIME)
                .build();
    }

    public static Expense transportEntity() {
        return Expense.builder()
                .time(TRANSPORT_TIME)
                .amount(new BigDecimal("6.00"))
                .purpose("地铁通勤")
                .type(ExpenseType.TRANSPORT)
                .remark("早高峰")
                .createdAt(TRANSPORT_TIME)
                .updatedAt(TRANSPORT_TIME)
                .build();
    }
}
