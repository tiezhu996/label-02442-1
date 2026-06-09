package com.expense.tracker.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.expense.tracker.TestDataHelper;
import com.expense.tracker.dto.ExpenseRequest;
import com.expense.tracker.dto.ExpenseResponse;
import com.expense.tracker.exception.GlobalExceptionHandler;
import com.expense.tracker.exception.ResourceNotFoundException;
import com.expense.tracker.model.ExpenseType;
import com.expense.tracker.service.ExpenseService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@ExtendWith(MockitoExtension.class)
@DisplayName("开销接口层测试")
class ExpenseControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ExpenseService expenseService;

    @InjectMocks
    private ExpenseController expenseController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        objectMapper.registerModule(new JavaTimeModule());

        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
        converter.setObjectMapper(objectMapper);

        mockMvc = MockMvcBuilders.standaloneSetup(expenseController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(converter)
                .build();
    }

    private String toJson(Object obj) throws Exception {
        return objectMapper.writeValueAsString(obj);
    }

    private ExpenseResponse buildFoodResponse() {
        return TestDataHelper.buildFoodResponse();
    }

    @Nested
    @DisplayName("查询开销列表接口")
    class ListTests {

        @Test
        @DisplayName("GET /api/expenses 返回200和开销列表")
        void list_returnsExpenseList() throws Exception {
            when(expenseService.findAll(any())).thenReturn(List.of(buildFoodResponse()));

            mockMvc.perform(get("/api/expenses"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data").isArray())
                    .andExpect(jsonPath("$.data[0].purpose").value("午餐"));
        }

        @Test
        @DisplayName("GET /api/expenses 支持查询参数筛选")
        void list_withQueryParams_returnsFilteredResults() throws Exception {
            when(expenseService.findAll(any())).thenReturn(List.of(buildFoodResponse()));

            mockMvc.perform(get("/api/expenses")
                            .param("type", "FOOD")
                            .param("minAmount", "10")
                            .param("maxAmount", "100")
                            .param("keyword", "午餐"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200));
        }
    }

    @Nested
    @DisplayName("根据ID查询接口")
    class GetByIdTests {

        @Test
        @DisplayName("GET /api/expenses/{id} 返回200和详情")
        void getById_existingId_returnsExpense() throws Exception {
            when(expenseService.findById(1L)).thenReturn(buildFoodResponse());

            mockMvc.perform(get("/api/expenses/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.id").value(1))
                    .andExpect(jsonPath("$.data.typeName").value("餐饮"));
        }

        @Test
        @DisplayName("GET /api/expenses/{id} 不存在时返回404")
        void getById_nonExistingId_returns404() throws Exception {
            when(expenseService.findById(999L)).thenThrow(new ResourceNotFoundException("开销记录不存在: 999"));

            mockMvc.perform(get("/api/expenses/999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.code").value(404))
                    .andExpect(jsonPath("$.message").value("开销记录不存在: 999"));
        }
    }

    @Nested
    @DisplayName("新增开销接口")
    class CreateTests {

        @Test
        @DisplayName("POST /api/expenses 合法请求返回200")
        void create_validRequest_returnsSuccess() throws Exception {
            when(expenseService.create(any())).thenReturn(buildFoodResponse());

            mockMvc.perform(post("/api/expenses")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(TestDataHelper.buildFoodRequest())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.message").value("新增成功"))
                    .andExpect(jsonPath("$.data.id").value(1));
        }

        @Test
        @DisplayName("POST /api/expenses 时间为空返回400")
        void create_nullTime_returns400() throws Exception {
            var request = TestDataHelper.buildFoodRequest();
            request.setTime(null);

            mockMvc.perform(post("/api/expenses")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value(400));
        }

        @Test
        @DisplayName("POST /api/expenses 金额为空返回400")
        void create_nullAmount_returns400() throws Exception {
            var request = TestDataHelper.buildFoodRequest();
            request.setAmount(null);

            mockMvc.perform(post("/api/expenses")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value(400));
        }

        @Test
        @DisplayName("POST /api/expenses 金额为零返回400")
        void create_zeroAmount_returns400() throws Exception {
            var request = TestDataHelper.buildFoodRequest();
            request.setAmount(BigDecimal.ZERO);

            mockMvc.perform(post("/api/expenses")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value(400));
        }

        @Test
        @DisplayName("POST /api/expenses 金额为负数返回400")
        void create_negativeAmount_returns400() throws Exception {
            var request = TestDataHelper.buildFoodRequest();
            request.setAmount(new BigDecimal("-10"));

            mockMvc.perform(post("/api/expenses")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value(400));
        }

        @Test
        @DisplayName("POST /api/expenses 用途为空返回400")
        void create_blankPurpose_returns400() throws Exception {
            var request = TestDataHelper.buildFoodRequest();
            request.setPurpose("");

            mockMvc.perform(post("/api/expenses")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value(400));
        }

        @Test
        @DisplayName("POST /api/expenses 用途超过100字返回400")
        void create_purposeTooLong_returns400() throws Exception {
            var request = TestDataHelper.buildFoodRequest();
            request.setPurpose("a".repeat(101));

            mockMvc.perform(post("/api/expenses")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value(400));
        }

        @Test
        @DisplayName("POST /api/expenses 类型为空返回400")
        void create_nullType_returns400() throws Exception {
            var request = TestDataHelper.buildFoodRequest();
            request.setType(null);

            mockMvc.perform(post("/api/expenses")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value(400));
        }

        @Test
        @DisplayName("POST /api/expenses 备注超过200字返回400")
        void create_remarkTooLong_returns400() throws Exception {
            var request = TestDataHelper.buildFoodRequest();
            request.setRemark("a".repeat(201));

            mockMvc.perform(post("/api/expenses")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value(400));
        }

        @Test
        @DisplayName("POST /api/expenses 多个校验错误同时返回")
        void create_multipleValidationErrors_returnsAllErrors() throws Exception {
            var request = new ExpenseRequest();

            mockMvc.perform(post("/api/expenses")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value(400))
                    .andExpect(jsonPath("$.message").isNotEmpty());
        }
    }

    @Nested
    @DisplayName("修改开销接口")
    class UpdateTests {

        @Test
        @DisplayName("PUT /api/expenses/{id} 合法请求返回200")
        void update_validRequest_returnsSuccess() throws Exception {
            when(expenseService.update(eq(1L), any())).thenReturn(buildFoodResponse());

            mockMvc.perform(put("/api/expenses/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(TestDataHelper.buildFoodRequest())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.message").value("修改成功"));
        }

        @Test
        @DisplayName("PUT /api/expenses/{id} 不存在时返回404")
        void update_nonExistingId_returns404() throws Exception {
            when(expenseService.update(eq(999L), any()))
                    .thenThrow(new ResourceNotFoundException("开销记录不存在: 999"));

            mockMvc.perform(put("/api/expenses/999")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(TestDataHelper.buildFoodRequest())))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.code").value(404));
        }

        @Test
        @DisplayName("PUT /api/expenses/{id} 校验失败返回400")
        void update_invalidBody_returns400() throws Exception {
            var request = TestDataHelper.buildFoodRequest();
            request.setAmount(null);

            mockMvc.perform(put("/api/expenses/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value(400));
        }
    }

    @Nested
    @DisplayName("删除开销接口")
    class DeleteTests {

        @Test
        @DisplayName("DELETE /api/expenses/{id} 返回200")
        void delete_existingId_returnsSuccess() throws Exception {
            mockMvc.perform(delete("/api/expenses/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.message").value("删除成功"));
        }

        @Test
        @DisplayName("DELETE /api/expenses/{id} 不存在时返回404")
        void delete_nonExistingId_returns404() throws Exception {
            doThrow(new ResourceNotFoundException("开销记录不存在: 999")).when(expenseService).delete(999L);

            mockMvc.perform(delete("/api/expenses/999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.code").value(404));
        }
    }

    @Nested
    @DisplayName("获取消费类型接口")
    class GetTypesTests {

        @Test
        @DisplayName("GET /api/expenses/types 返回全部类型列表")
        void getTypes_returnsAllTypes() throws Exception {
            when(expenseService.getAllTypes()).thenReturn(List.of(ExpenseType.values()));

            mockMvc.perform(get("/api/expenses/types"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data").isArray())
                    .andExpect(jsonPath("$.data.length()").value(8))
                    .andExpect(jsonPath("$.data[0].code").exists())
                    .andExpect(jsonPath("$.data[0].name").exists())
                    .andExpect(jsonPath("$.data[0].icon").exists())
                    .andExpect(jsonPath("$.data[0].color").exists());
        }
    }

    @Nested
    @DisplayName("全局异常转换")
    class ExceptionHandlingTests {

        @Test
        @DisplayName("ResourceNotFoundException转换为404响应")
        void resourceNotFoundException_convertsTo404() throws Exception {
            when(expenseService.findById(999L))
                    .thenThrow(new ResourceNotFoundException("开销记录不存在: 999"));

            mockMvc.perform(get("/api/expenses/999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.code").value(404))
                    .andExpect(jsonPath("$.message").value("开销记录不存在: 999"))
                    .andExpect(jsonPath("$.data").doesNotExist());
        }

        @Test
        @DisplayName("MethodArgumentNotValidException转换为400响应")
        void validationException_convertsTo400() throws Exception {
            var request = new ExpenseRequest();

            mockMvc.perform(post("/api/expenses")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value(400))
                    .andExpect(jsonPath("$.message").isNotEmpty());
        }

        @Test
        @DisplayName("RuntimeException转换为500响应")
        void runtimeException_convertsTo500() throws Exception {
            when(expenseService.findAll(any())).thenThrow(new RuntimeException("数据库连接失败"));

            mockMvc.perform(get("/api/expenses"))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.code").value(500))
                    .andExpect(jsonPath("$.message").value("系统异常，请稍后重试"))
                    .andExpect(jsonPath("$.data").doesNotExist());
        }
    }
}
