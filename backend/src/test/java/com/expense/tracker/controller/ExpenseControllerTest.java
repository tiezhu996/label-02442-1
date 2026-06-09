package com.expense.tracker.controller;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.expense.tracker.dto.ExpenseQuery;
import com.expense.tracker.dto.ExpenseRequest;
import com.expense.tracker.dto.ExpenseResponse;
import com.expense.tracker.exception.ResourceNotFoundException;
import com.expense.tracker.model.ExpenseType;
import com.expense.tracker.service.ExpenseService;
import com.expense.tracker.support.TestDataFactory;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(ExpenseController.class)
class ExpenseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ExpenseService expenseService;

    private ExpenseResponse createSampleResponse(Long id) {
        return ExpenseResponse.builder()
                .id(id)
                .time(TestDataFactory.FIXED_TIME)
                .amount(new BigDecimal("35.50"))
                .purpose("午餐")
                .type(ExpenseType.FOOD)
                .typeName("餐饮")
                .typeIcon("🍜")
                .typeColor("#FECACA")
                .remark("公司楼下餐厅")
                .createdAt(TestDataFactory.FIXED_TIME)
                .updatedAt(TestDataFactory.FIXED_TIME)
                .build();
    }

    @Nested
    @DisplayName("GET /api/expenses - 查询列表")
    class ListExpensesTests {

        @Test
        @DisplayName("无记录时返回成功和空列表")
        void shouldReturnEmptyListWhenNoExpenses() throws Exception {
            when(expenseService.findAll(any(ExpenseQuery.class)))
                    .thenReturn(Collections.emptyList());

            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                            .get("/api/expenses")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isOk())
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.code", is(200)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.data", hasSize(0)));
        }

        @Test
        @DisplayName("有记录时返回列表数据")
        void shouldReturnExpenseListWhenDataExists() throws Exception {
            ExpenseResponse resp1 = createSampleResponse(1L);
            ExpenseResponse resp2 = createSampleResponse(2L);
            resp2.setPurpose("打车");
            resp2.setType(ExpenseType.TRANSPORT);
            resp2.setTypeName("交通");
            resp2.setTypeIcon("🚗");
            resp2.setTypeColor("#BFDBFE");

            when(expenseService.findAll(any(ExpenseQuery.class)))
                    .thenReturn(Arrays.asList(resp1, resp2));

            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                            .get("/api/expenses")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isOk())
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.code", is(200)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.data", hasSize(2)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.data[0].id", is(1)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.data[1].id", is(2)));
        }

        @Test
        @DisplayName("支持按类型查询参数")
        void shouldSupportTypeQueryParameter() throws Exception {
            when(expenseService.findAll(any(ExpenseQuery.class)))
                    .thenReturn(Collections.singletonList(createSampleResponse(1L)));

            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                            .get("/api/expenses")
                            .param("type", "FOOD")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isOk());
        }
    }

    @Nested
    @DisplayName("GET /api/expenses/{id} - 查询单条")
    class GetExpenseByIdTests {

        @Test
        @DisplayName("ID存在时返回记录详情")
        void shouldReturnExpenseWhenIdExists() throws Exception {
            when(expenseService.findById(1L)).thenReturn(createSampleResponse(1L));

            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                            .get("/api/expenses/1")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isOk())
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.code", is(200)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.data.id", is(1)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.data.purpose", is("午餐")))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.data.typeName", is("餐饮")));
        }

        @Test
        @DisplayName("ID不存在时返回404和错误消息")
        void shouldReturn404WhenIdNotExists() throws Exception {
            when(expenseService.findById(999L))
                    .thenThrow(new ResourceNotFoundException("开销记录不存在: 999"));

            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                            .get("/api/expenses/999")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isNotFound())
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.code", is(404)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.message", containsString("开销记录不存在")));
        }
    }

    @Nested
    @DisplayName("POST /api/expenses - 新增")
    class CreateExpenseTests {

        @Test
        @DisplayName("提交有效数据返回200和创建成功消息")
        void shouldReturnSuccessWithValidData() throws Exception {
            ExpenseRequest request = TestDataFactory.createValidRequest();
            when(expenseService.create(any(ExpenseRequest.class)))
                    .thenReturn(createSampleResponse(1L));

            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                            .post("/api/expenses")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isOk())
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.code", is(200)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.message", is("新增成功")))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.data.id", is(1)));

            verify(expenseService).create(any(ExpenseRequest.class));
        }

        @Test
        @DisplayName("消费时间为空时返回400校验错误")
        void shouldReturn400WhenTimeIsNull() throws Exception {
            ExpenseRequest request = TestDataFactory.createValidRequest();
            request.setTime(null);

            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                            .post("/api/expenses")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isBadRequest())
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.code", is(400)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.message", containsString("消费时间不能为空")));
        }

        @Test
        @DisplayName("消费金额为空时返回400校验错误")
        void shouldReturn400WhenAmountIsNull() throws Exception {
            ExpenseRequest request = TestDataFactory.createValidRequest();
            request.setAmount(null);

            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                            .post("/api/expenses")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isBadRequest())
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.code", is(400)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.message", containsString("消费金额不能为空")));
        }

        @Test
        @DisplayName("消费金额为0时返回400校验错误")
        void shouldReturn400WhenAmountIsZero() throws Exception {
            ExpenseRequest request = TestDataFactory.createValidRequest();
            request.setAmount(BigDecimal.ZERO);

            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                            .post("/api/expenses")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isBadRequest())
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.code", is(400)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.message", containsString("消费金额必须大于0")));
        }

        @Test
        @DisplayName("消费金额为负数时返回400校验错误")
        void shouldReturn400WhenAmountIsNegative() throws Exception {
            ExpenseRequest request = TestDataFactory.createValidRequest();
            request.setAmount(new BigDecimal("-10.00"));

            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                            .post("/api/expenses")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isBadRequest())
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.code", is(400)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.message", containsString("消费金额必须大于0")));
        }

        @Test
        @DisplayName("消费用途为空时返回400校验错误")
        void shouldReturn400WhenPurposeIsBlank() throws Exception {
            ExpenseRequest request = TestDataFactory.createValidRequest();
            request.setPurpose("");

            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                            .post("/api/expenses")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isBadRequest())
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.code", is(400)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.message", containsString("消费用途不能为空")));
        }

        @Test
        @DisplayName("消费用途超过100字时返回400校验错误")
        void shouldReturn400WhenPurposeExceedsMaxLength() throws Exception {
            ExpenseRequest request = TestDataFactory.createValidRequest();
            request.setPurpose("a".repeat(101));

            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                            .post("/api/expenses")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isBadRequest())
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.code", is(400)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.message", containsString("消费用途不能超过100字")));
        }

        @Test
        @DisplayName("消费类型为空时返回400校验错误")
        void shouldReturn400WhenTypeIsNull() throws Exception {
            ExpenseRequest request = TestDataFactory.createValidRequest();
            request.setType(null);

            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                            .post("/api/expenses")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isBadRequest())
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.code", is(400)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.message", containsString("消费类型不能为空")));
        }

        @Test
        @DisplayName("备注超过200字时返回400校验错误")
        void shouldReturn400WhenRemarkExceedsMaxLength() throws Exception {
            ExpenseRequest request = TestDataFactory.createValidRequest();
            request.setRemark("a".repeat(201));

            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                            .post("/api/expenses")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isBadRequest())
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.code", is(400)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.message", containsString("备注不能超过200字")));
        }

        @Test
        @DisplayName("多个字段校验错误同时返回")
        void shouldReturnAllValidationErrors() throws Exception {
            ExpenseRequest request = new ExpenseRequest();

            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                            .post("/api/expenses")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isBadRequest())
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.code", is(400)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.message", containsString("消费时间不能为空")))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.message", containsString("消费金额不能为空")))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.message", containsString("消费用途不能为空")))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.message", containsString("消费类型不能为空")));
        }
    }

    @Nested
    @DisplayName("PUT /api/expenses/{id} - 修改")
    class UpdateExpenseTests {

        @Test
        @DisplayName("提交有效数据返回修改成功")
        void shouldReturnSuccessWithValidUpdate() throws Exception {
            ExpenseRequest request = TestDataFactory.createValidRequest();
            request.setPurpose("晚餐");
            when(expenseService.update(eq(1L), any(ExpenseRequest.class)))
                    .thenReturn(createSampleResponse(1L));

            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                            .put("/api/expenses/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isOk())
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.code", is(200)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.message", is("修改成功")));
        }

        @Test
        @DisplayName("修改不存在的ID返回404")
        void shouldReturn404WhenUpdatingNonExistingId() throws Exception {
            ExpenseRequest request = TestDataFactory.createValidRequest();
            when(expenseService.update(eq(999L), any(ExpenseRequest.class)))
                    .thenThrow(new ResourceNotFoundException("开销记录不存在: 999"));

            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                            .put("/api/expenses/999")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isNotFound())
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.code", is(404)));
        }

        @Test
        @DisplayName("修改时参数校验同样生效")
        void shouldValidateRequestOnUpdate() throws Exception {
            ExpenseRequest request = new ExpenseRequest();

            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                            .put("/api/expenses/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isBadRequest())
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.code", is(400)));
        }
    }

    @Nested
    @DisplayName("DELETE /api/expenses/{id} - 删除")
    class DeleteExpenseTests {

        @Test
        @DisplayName("删除存在的记录返回成功消息")
        void shouldReturnSuccessMessageAfterDelete() throws Exception {
            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                            .delete("/api/expenses/1")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isOk())
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.code", is(200)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.message", is("删除成功")));

            verify(expenseService).delete(1L);
        }

        @Test
        @DisplayName("删除不存在的ID返回404")
        void shouldReturn404WhenDeletingNonExistingId() throws Exception {
            doThrow(new ResourceNotFoundException("开销记录不存在: 999"))
                    .when(expenseService).delete(999L);

            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                            .delete("/api/expenses/999")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isNotFound())
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.code", is(404)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.message", containsString("开销记录不存在")));
        }
    }

    @Nested
    @DisplayName("GET /api/expenses/types - 获取类型列表")
    class GetExpenseTypesTests {

        @Test
        @DisplayName("返回所有消费类型及元数据")
        void shouldReturnAllTypesWithMetadata() throws Exception {
            when(expenseService.getAllTypes()).thenReturn(Arrays.asList(ExpenseType.values()));

            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                            .get("/api/expenses/types")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isOk())
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.code", is(200)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.data", hasSize(8)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.data[0].code", is("FOOD")))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.data[0].name", is("餐饮")))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.data[0].icon", is("🍜")))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.data[0].color", is("#FECACA")));
        }
    }

    @Nested
    @DisplayName("全局异常处理")
    class GlobalExceptionHandlerTests {

        @Test
        @DisplayName("服务抛出RuntimeException时返回500和通用错误消息")
        void shouldReturn500WhenServiceThrowsRuntimeException() throws Exception {
            when(expenseService.findById(1L))
                    .thenThrow(new RuntimeException("数据库连接失败"));

            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                            .get("/api/expenses/1")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isInternalServerError())
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.code", is(500)))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.message", is("系统异常，请稍后重试")));
        }
    }
}
