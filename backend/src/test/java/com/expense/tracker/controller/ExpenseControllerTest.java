package com.expense.tracker.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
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
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.expense.tracker.dto.ExpenseResponse;
import com.expense.tracker.exception.ResourceNotFoundException;
import com.expense.tracker.model.Expense;
import com.expense.tracker.model.ExpenseType;
import com.expense.tracker.service.ExpenseService;
import com.expense.tracker.util.ExpenseTestData;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@DisplayName("接口层测试 - ExpenseController")
@WebMvcTest(ExpenseController.class)
class ExpenseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ExpenseService expenseService;

    private final ObjectMapper objectMapper = createObjectMapper();

    private ObjectMapper createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        return mapper;
    }

    @Test
    @DisplayName("查询开销列表 - 成功返回列表")
    void should_return_expense_list_when_get_all() throws Exception {
        Expense expense = ExpenseTestData.createFoodExpense(1L);
        ExpenseResponse response = ExpenseResponse.fromEntity(expense);
        when(expenseService.findAll(any())).thenReturn(List.of(response));

        mockMvc.perform(get("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("操作成功"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].purpose").value("午餐"));
    }

    @Test
    @DisplayName("查询开销列表 - 空列表返回成功")
    void should_return_empty_list_when_no_expenses() throws Exception {
        when(expenseService.findAll(any())).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    @DisplayName("根据ID查询 - 存在时返回成功")
    void should_return_expense_when_get_by_existing_id() throws Exception {
        Expense expense = ExpenseTestData.createFoodExpense(1L);
        ExpenseResponse response = ExpenseResponse.fromEntity(expense);
        when(expenseService.findById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/expenses/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.amount").value(35.50))
                .andExpect(jsonPath("$.data.typeName").value("餐饮"));
    }

    @Test
    @DisplayName("根据ID查询 - 不存在时返回404")
    void should_return_404_when_get_by_non_existing_id() throws Exception {
        when(expenseService.findById(999L))
                .thenThrow(new ResourceNotFoundException("开销记录不存在: 999"));

        mockMvc.perform(get("/api/expenses/999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value("开销记录不存在: 999"));
    }

    @Test
    @DisplayName("新增开销 - 成功返回200")
    void should_create_expense_successfully() throws Exception {
        Expense expense = ExpenseTestData.createFoodExpense(1L);
        ExpenseResponse response = ExpenseResponse.fromEntity(expense);
        when(expenseService.create(any())).thenReturn(response);

        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                ExpenseTestData.createValidExpenseRequest())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("新增成功"))
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    @DisplayName("新增开销 - 消费时间为空返回400")
    void should_return_400_when_time_is_null() throws Exception {
        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                ExpenseTestData.createExpenseRequestWithoutTime())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("消费时间不能为空"));
    }

    @Test
    @DisplayName("新增开销 - 金额为空返回400")
    void should_return_400_when_amount_is_null() throws Exception {
        String requestJson = "{\"time\":\"2024-01-15 12:30:00\",\"purpose\":\"测试\",\"type\":\"FOOD\"}";

        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("消费金额不能为空"));
    }

    @Test
    @DisplayName("新增开销 - 金额为0返回400")
    void should_return_400_when_amount_is_zero() throws Exception {
        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                ExpenseTestData.createExpenseRequestWithZeroAmount())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("消费金额必须大于0"));
    }

    @Test
    @DisplayName("新增开销 - 金额为负返回400")
    void should_return_400_when_amount_is_negative() throws Exception {
        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                ExpenseTestData.createExpenseRequestWithNegativeAmount())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("消费金额必须大于0"));
    }

    @Test
    @DisplayName("新增开销 - 用途为空返回400")
    void should_return_400_when_purpose_is_null() throws Exception {
        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                ExpenseTestData.createExpenseRequestWithoutPurpose())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("消费用途不能为空"));
    }

    @Test
    @DisplayName("新增开销 - 用途为空白返回400")
    void should_return_400_when_purpose_is_blank() throws Exception {
        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                ExpenseTestData.createExpenseRequestWithEmptyPurpose())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("消费用途不能为空"));
    }

    @Test
    @DisplayName("新增开销 - 用途超过100字返回400")
    void should_return_400_when_purpose_too_long() throws Exception {
        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                ExpenseTestData.createExpenseRequestWithLongPurpose())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("消费用途不能超过100字"));
    }

    @Test
    @DisplayName("新增开销 - 类型为空返回400")
    void should_return_400_when_type_is_null() throws Exception {
        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                ExpenseTestData.createExpenseRequestWithoutType())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("消费类型不能为空"));
    }

    @Test
    @DisplayName("新增开销 - 备注超过200字返回400")
    void should_return_400_when_remark_too_long() throws Exception {
        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                ExpenseTestData.createExpenseRequestWithLongRemark())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("备注不能超过200字"));
    }

    @Test
    @DisplayName("更新开销 - 成功返回200")
    void should_update_expense_successfully() throws Exception {
        Expense expense = ExpenseTestData.createFoodExpense(1L);
        ExpenseResponse response = ExpenseResponse.fromEntity(expense);
        when(expenseService.update(eq(1L), any())).thenReturn(response);

        mockMvc.perform(put("/api/expenses/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                ExpenseTestData.createValidExpenseRequest())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("修改成功"))
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    @DisplayName("更新开销 - 记录不存在返回404")
    void should_return_404_when_update_non_existing_expense() throws Exception {
        when(expenseService.update(eq(999L), any()))
                .thenThrow(new ResourceNotFoundException("开销记录不存在: 999"));

        mockMvc.perform(put("/api/expenses/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                ExpenseTestData.createValidExpenseRequest())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value("开销记录不存在: 999"));
    }

    @Test
    @DisplayName("更新开销 - 参数校验失败返回400")
    void should_return_400_when_update_with_invalid_params() throws Exception {
        mockMvc.perform(put("/api/expenses/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                ExpenseTestData.createExpenseRequestWithoutPurpose())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("删除开销 - 成功返回200")
    void should_delete_expense_successfully() throws Exception {
        doNothing().when(expenseService).delete(1L);

        mockMvc.perform(delete("/api/expenses/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("删除成功"));
    }

    @Test
    @DisplayName("删除开销 - 记录不存在返回404")
    void should_return_404_when_delete_non_existing_expense() throws Exception {
        doThrow(new ResourceNotFoundException("开销记录不存在: 999"))
                .when(expenseService).delete(999L);

        mockMvc.perform(delete("/api/expenses/999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value("开销记录不存在: 999"));
    }

    @Test
    @DisplayName("获取消费类型列表 - 成功返回所有类型")
    void should_return_all_expense_types() throws Exception {
        when(expenseService.getAllTypes()).thenReturn(List.of(
                ExpenseType.FOOD,
                ExpenseType.TRANSPORT
        ));

        mockMvc.perform(get("/api/expenses/types")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].code").value("FOOD"))
                .andExpect(jsonPath("$.data[0].name").value("餐饮"))
                .andExpect(jsonPath("$.data[0].icon").value("🍜"))
                .andExpect(jsonPath("$.data[0].color").value("#FECACA"));
    }

    @Test
    @DisplayName("按类型筛选查询 - 参数正确传递")
    void should_filter_by_type_via_query_param() throws Exception {
        Expense expense = ExpenseTestData.createFoodExpense(1L);
        ExpenseResponse response = ExpenseResponse.fromEntity(expense);
        when(expenseService.findAll(any())).thenReturn(List.of(response));

        mockMvc.perform(get("/api/expenses")
                        .param("type", "FOOD")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("按关键词筛选查询 - 参数正确传递")
    void should_filter_by_keyword_via_query_param() throws Exception {
        Expense expense = ExpenseTestData.createFoodExpense(1L);
        ExpenseResponse response = ExpenseResponse.fromEntity(expense);
        when(expenseService.findAll(any())).thenReturn(List.of(response));

        mockMvc.perform(get("/api/expenses")
                        .param("keyword", "午餐")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("按金额范围筛选查询 - 参数正确传递")
    void should_filter_by_amount_range_via_query_param() throws Exception {
        when(expenseService.findAll(any())).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/expenses")
                        .param("minAmount", "10")
                        .param("maxAmount", "100")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("系统异常 - 返回500")
    void should_return_500_when_system_error() throws Exception {
        when(expenseService.findAll(any()))
                .thenThrow(new RuntimeException("系统内部错误"));

        mockMvc.perform(get("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("系统异常，请稍后重试"));
    }
}
