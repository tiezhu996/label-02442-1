package com.expense.tracker.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.expense.tracker.model.ExpenseType;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

/**
 * 开销查询条件DTO
 */
@Data
public class ExpenseQuery {

    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    /**
     * 消费类型
     */
    private ExpenseType type;

    /**
     * 最小金额
     */
    private BigDecimal minAmount;

    /**
     * 最大金额
     */
    private BigDecimal maxAmount;

    /**
     * 关键词搜索（用途/备注）
     */
    private String keyword;
}
