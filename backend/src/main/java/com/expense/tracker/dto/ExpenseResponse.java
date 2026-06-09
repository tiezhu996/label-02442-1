package com.expense.tracker.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.expense.tracker.model.Expense;
import com.expense.tracker.model.ExpenseType;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Builder;
import lombok.Data;

/**
 * 开销响应DTO
 */
@Data
@Builder
public class ExpenseResponse {

    private Long id;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime time;

    private BigDecimal amount;

    private String purpose;

    private ExpenseType type;

    private String typeName;

    private String typeIcon;

    private String typeColor;

    private String remark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    /**
     * 从实体转换为响应DTO
     */
    public static ExpenseResponse fromEntity(Expense expense) {
        return ExpenseResponse.builder()
                .id(expense.getId())
                .time(expense.getTime())
                .amount(expense.getAmount())
                .purpose(expense.getPurpose())
                .type(expense.getType())
                .typeName(expense.getType().getDisplayName())
                .typeIcon(expense.getType().getIcon())
                .typeColor(expense.getType().getColor())
                .remark(expense.getRemark())
                .createdAt(expense.getCreatedAt())
                .updatedAt(expense.getUpdatedAt())
                .build();
    }
}
