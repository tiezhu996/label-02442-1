package com.expense.tracker.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.expense.tracker.dto.ExpenseRequest;
import com.expense.tracker.dto.ExpenseResponse;
import com.expense.tracker.exception.GlobalExceptionHandler;
import com.expense.tracker.exception.ResourceNotFoundException;
import com.expense.tracker.model.ExpenseType;
import com.expense.tracker.service.ExpenseService;
import com.expense.tracker.support.ExpenseTestFixtures;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * ExpenseController WebMvc 切片测试
 * 验证参数校验失败、资源未找到等异常如何被全局异常处理器转换为统一响应
 */
@WebMvcTest(controllers = ExpenseController.class)
@Import(GlobalExceptionHandler.class)
class ExpenseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ExpenseService expenseService;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    private ExpenseResponse buildResponse(Long id, ExpenseRequest source) {
        return ExpenseResponse.builder()
                .id(id)
                .time(source.getTime())
                .amount(source.getAmount())
                .purpose(source.getPurpose())
                .type(source.getType())
                .typeName(source.getType().getDisplayName())
                .typeIcon(source.getType().getIcon())
                .typeColor(source.getType().getColor())
                .remark(source.getRemark())
                .build();
    }

    @Test
    @DisplayName("查询开销列表时应返回200及统一成功响应")
    void shouldReturnSuccessResponseWhenListingExpenses() throws Exception {
        ExpenseResponse response = buildResponse(1L, ExpenseTestFixtures.lunchRequest());
        when(expenseService.findAll(any())).thenReturn(List.of(response));

        mockMvc.perform(get("/api/expenses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].typeName").value("餐饮"));
    }

    @Test
    @DisplayName("根据已存在ID查询时应返回开销详情")
    void shouldReturnExpenseDetailWhenIdExists() throws Exception {
        ExpenseResponse response = buildResponse(1L, ExpenseTestFixtures.lunchRequest());
        when(expenseService.findById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/expenses/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.purpose").value("公司楼下午餐"));
    }

    @Test
    @DisplayName("查询不存在的开销时应被全局异常处理器转换为404响应")
    void shouldReturnNotFoundWhenExpenseDoesNotExist() throws Exception {
        when(expenseService.findById(999L))
                .thenThrow(new ResourceNotFoundException("开销记录不存在: 999"));

        mockMvc.perform(get("/api/expenses/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message", containsString("999")));
    }

    @Test
    @DisplayName("新增开销时合法请求应返回新增成功响应")
    void shouldReturnCreatedExpenseWhenRequestIsValid() throws Exception {
        ExpenseRequest request = ExpenseTestFixtures.lunchRequest();
        ExpenseResponse response = buildResponse(1L, request);
        when(expenseService.create(any(ExpenseRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("新增成功"))
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    @DisplayName("新增开销时缺失必填字段应被参数校验拦截并返回400")
    void shouldReturnBadRequestWhenRequiredFieldsMissingOnCreate() throws Exception {
        ExpenseRequest invalid = new ExpenseRequest();

        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message", containsString("不能为空")));
    }

    @Test
    @DisplayName("新增开销金额为零时应被 DecimalMin 校验拦截")
    void shouldReturnBadRequestWhenAmountIsZeroOnCreate() throws Exception {
        ExpenseRequest request = ExpenseTestFixtures.lunchRequest();
        request.setAmount(BigDecimal.ZERO);

        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("消费金额必须大于0")));
    }

    @Test
    @DisplayName("新增开销用途超过100字时应被 Size 校验拦截")
    void shouldReturnBadRequestWhenPurposeExceedsMaxSize() throws Exception {
        ExpenseRequest request = ExpenseTestFixtures.lunchRequest();
        request.setPurpose("a".repeat(101));

        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("不能超过100字")));
    }

    @Test
    @DisplayName("修改已存在的开销时应返回修改成功响应")
    void shouldReturnUpdatedExpenseWhenRequestIsValid() throws Exception {
        ExpenseRequest request = ExpenseTestFixtures.dinnerRequest();
        ExpenseResponse response = buildResponse(2L, request);
        when(expenseService.update(eq(2L), any(ExpenseRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/expenses/{id}", 2L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("修改成功"))
                .andExpect(jsonPath("$.data.id").value(2));
    }

    @Test
    @DisplayName("修改不存在的开销时应返回404统一响应")
    void shouldReturnNotFoundWhenUpdatingMissingExpense() throws Exception {
        ExpenseRequest request = ExpenseTestFixtures.dinnerRequest();
        when(expenseService.update(eq(999L), any(ExpenseRequest.class)))
                .thenThrow(new ResourceNotFoundException("开销记录不存在: 999"));

        mockMvc.perform(put("/api/expenses/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404));
    }

    @Test
    @DisplayName("删除已存在的开销时应返回删除成功响应")
    void shouldReturnSuccessWhenDeletingExistingExpense() throws Exception {
        doNothing().when(expenseService).delete(1L);

        mockMvc.perform(delete("/api/expenses/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("删除成功"));

        verify(expenseService).delete(1L);
    }

    @Test
    @DisplayName("删除不存在的开销时应返回404统一响应")
    void shouldReturnNotFoundWhenDeletingMissingExpense() throws Exception {
        doThrow(new ResourceNotFoundException("开销记录不存在: 999"))
                .when(expenseService).delete(999L);

        mockMvc.perform(delete("/api/expenses/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404));
    }

    @Test
    @DisplayName("获取所有消费类型时应返回带显示名/图标/颜色的列表")
    void shouldReturnAllExpenseTypesWithMetadata() throws Exception {
        when(expenseService.getAllTypes()).thenReturn(List.of(ExpenseType.FOOD, ExpenseType.TRANSPORT));

        mockMvc.perform(get("/api/expenses/types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].code").value("FOOD"))
                .andExpect(jsonPath("$.data[0].name").value("餐饮"))
                .andExpect(jsonPath("$.data[1].code").value("TRANSPORT"));
    }

    @Test
    @DisplayName("服务层抛出未知异常时应被全局异常处理器转换为500响应")
    void shouldReturnInternalServerErrorWhenServiceThrowsUnexpectedException() throws Exception {
        when(expenseService.findAll(any())).thenReturn(Collections.emptyList());
        when(expenseService.findById(1L)).thenThrow(new RuntimeException("boom"));

        mockMvc.perform(get("/api/expenses/{id}", 1L))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("系统异常，请稍后重试"));
    }
}
