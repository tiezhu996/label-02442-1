package com.expense.tracker.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 开销记录实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Expense {

    /**
     * 唯一标识符
     */
    private Long id;

    /**
     * 消费时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime time;

    /**
     * 消费金额（元），精确到分
     */
    private BigDecimal amount;

    /**
     * 消费用途描述
     */
    private String purpose;

    /**
     * 消费类型
     */
    private ExpenseType type;

    /**
     * 备注（可选）
     */
    private String remark;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
