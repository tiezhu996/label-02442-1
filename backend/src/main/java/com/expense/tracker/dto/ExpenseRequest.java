package com.expense.tracker.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.expense.tracker.model.ExpenseType;
import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增/修改开销请求DTO
 */
@Data
public class ExpenseRequest {

    @NotNull(message = "消费时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime time;

    @NotNull(message = "消费金额不能为空")
    @DecimalMin(value = "0.01", message = "消费金额必须大于0")
    private BigDecimal amount;

    @NotBlank(message = "消费用途不能为空")
    @Size(max = 100, message = "消费用途不能超过100字")
    private String purpose;

    @NotNull(message = "消费类型不能为空")
    private ExpenseType type;

    @Size(max = 200, message = "备注不能超过200字")
    private String remark;
}
