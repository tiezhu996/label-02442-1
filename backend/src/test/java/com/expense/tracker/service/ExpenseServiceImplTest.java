package com.expense.tracker.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.expense.tracker.dto.ExpenseQuery;
import com.expense.tracker.dto.ExpenseRequest;
import com.expense.tracker.dto.ExpenseResponse;
import com.expense.tracker.exception.ResourceNotFoundException;
import com.expense.tracker.model.Expense;
import com.expense.tracker.model.ExpenseType;
import com.expense.tracker.repository.ExpenseRepository;
import com.expense.tracker.util.ExpenseTestData;

@DisplayName("服务层测试 - ExpenseServiceImpl")
@ExtendWith(MockitoExtension.class)
class ExpenseServiceImplTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @InjectMocks
    private ExpenseServiceImpl expenseService;

    @Test
    @DisplayName("新增开销 - 成功创建并返回响应")
    void should_create_expense_successfully() {
        ExpenseRequest request = ExpenseTestData.createValidExpenseRequest();
        Expense savedExpense = ExpenseTestData.createFoodExpense(1L);
        when(expenseRepository.save(any(Expense.class))).thenReturn(savedExpense);

        ExpenseResponse response = expenseService.create(request);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getPurpose()).isEqualTo("午餐");
        assertThat(response.getAmount()).isEqualByComparingTo("35.50");
        assertThat(response.getTypeName()).isEqualTo("餐饮");
        verify(expenseRepository).save(any(Expense.class));
    }

    @Test
    @DisplayName("新增开销 - 自动设置创建时间和更新时间")
    void should_set_created_at_and_updated_at_when_create() {
        ExpenseRequest request = ExpenseTestData.createValidExpenseRequest();
        when(expenseRepository.save(any(Expense.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ExpenseResponse response = expenseService.create(request);

        assertThat(response.getCreatedAt()).isNotNull();
        assertThat(response.getUpdatedAt()).isNotNull();
        assertThat(response.getCreatedAt()).isEqualTo(response.getUpdatedAt());
    }

    @Test
    @DisplayName("根据ID查询 - 存在时返回记录")
    void should_return_expense_when_find_by_existing_id() {
        Expense expense = ExpenseTestData.createFoodExpense(1L);
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(expense));

        ExpenseResponse response = expenseService.findById(1L);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        verify(expenseRepository).findById(1L);
    }

    @Test
    @DisplayName("根据ID查询 - 不存在时抛出ResourceNotFoundException")
    void should_throw_exception_when_find_by_non_existing_id() {
        when(expenseRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> expenseService.findById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("开销记录不存在");
    }

    @Test
    @DisplayName("查询所有 - 无筛选条件时返回所有记录按时间倒序")
    void should_return_all_expenses_sorted_by_time_desc() {
        List<Expense> expenses = ExpenseTestData.createTestExpenseList();
        when(expenseRepository.findAll()).thenReturn(expenses);

        List<ExpenseResponse> result = expenseService.findAll(null);

        assertThat(result).hasSize(3);
        assertThat(result.get(0).getId()).isEqualTo(3L);
        assertThat(result.get(1).getId()).isEqualTo(2L);
        assertThat(result.get(2).getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("查询所有 - 按消费类型筛选")
    void should_filter_by_type_when_query_by_type() {
        List<Expense> expenses = ExpenseTestData.createTestExpenseList();
        when(expenseRepository.findAll()).thenReturn(expenses);
        ExpenseQuery query = ExpenseTestData.createQueryByType(ExpenseType.FOOD);

        List<ExpenseResponse> result = expenseService.findAll(query);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getType()).isEqualTo(ExpenseType.FOOD);
    }

    @Test
    @DisplayName("查询所有 - 按金额范围筛选")
    void should_filter_by_amount_range_when_query_by_amount() {
        List<Expense> expenses = ExpenseTestData.createTestExpenseList();
        when(expenseRepository.findAll()).thenReturn(expenses);
        ExpenseQuery query = ExpenseTestData.createQueryByAmountRange(
                new BigDecimal("20.00"), new BigDecimal("100.00"));

        List<ExpenseResponse> result = expenseService.findAll(query);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getAmount()).isEqualByComparingTo("35.50");
    }

    @Test
    @DisplayName("查询所有 - 按关键词筛选（用途中包含关键词）")
    void should_filter_by_keyword_in_purpose() {
        List<Expense> expenses = ExpenseTestData.createTestExpenseList();
        when(expenseRepository.findAll()).thenReturn(expenses);
        ExpenseQuery query = ExpenseTestData.createQueryByKeyword("午");

        List<ExpenseResponse> result = expenseService.findAll(query);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPurpose()).contains("午");
    }

    @Test
    @DisplayName("查询所有 - 按关键词筛选（备注中包含关键词）")
    void should_filter_by_keyword_in_remark() {
        List<Expense> expenses = ExpenseTestData.createTestExpenseList();
        when(expenseRepository.findAll()).thenReturn(expenses);
        ExpenseQuery query = ExpenseTestData.createQueryByKeyword("测试");

        List<ExpenseResponse> result = expenseService.findAll(query);

        assertThat(result).hasSize(3);
    }

    @Test
    @DisplayName("查询所有 - 关键词不区分大小写")
    void should_filter_case_insensitive_keyword() {
        List<Expense> expenses = ExpenseTestData.createTestExpenseList();
        expenses.get(0).setPurpose("Lunch");
        when(expenseRepository.findAll()).thenReturn(expenses);
        ExpenseQuery query = ExpenseTestData.createQueryByKeyword("lunch");

        List<ExpenseResponse> result = expenseService.findAll(query);

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("查询所有 - 按时间范围筛选")
    void should_filter_by_time_range() {
        List<Expense> expenses = ExpenseTestData.createTestExpenseList();
        when(expenseRepository.findAll()).thenReturn(expenses);
        ExpenseQuery query = ExpenseTestData.createQueryByTimeRange(
                LocalDateTime.of(2024, 1, 1, 0, 0),
                LocalDateTime.of(2024, 1, 31, 23, 59));

        List<ExpenseResponse> result = expenseService.findAll(query);

        assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("查询所有 - 空仓库返回空列表")
    void should_return_empty_list_when_no_expenses() {
        when(expenseRepository.findAll()).thenReturn(Collections.emptyList());

        List<ExpenseResponse> result = expenseService.findAll(null);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("更新开销 - 成功更新并返回响应")
    void should_update_expense_successfully() {
        Expense original = ExpenseTestData.createFoodExpense(1L);
        ExpenseRequest request = ExpenseTestData.createValidExpenseRequest();
        request.setPurpose("晚餐");
        request.setAmount(new BigDecimal("68.00"));
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(original));
        when(expenseRepository.save(any(Expense.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ExpenseResponse response = expenseService.update(1L, request);

        assertThat(response.getPurpose()).isEqualTo("晚餐");
        assertThat(response.getAmount()).isEqualByComparingTo("68.00");
        assertThat(response.getUpdatedAt()).isNotNull();
        verify(expenseRepository).save(any(Expense.class));
    }

    @Test
    @DisplayName("更新开销 - 记录不存在时抛出ResourceNotFoundException")
    void should_throw_exception_when_update_non_existing_expense() {
        ExpenseRequest request = ExpenseTestData.createValidExpenseRequest();
        when(expenseRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> expenseService.update(999L, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("开销记录不存在");
    }

    @Test
    @DisplayName("删除开销 - 成功删除")
    void should_delete_expense_successfully() {
        Expense expense = ExpenseTestData.createFoodExpense(1L);
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(expense));
        when(expenseRepository.deleteById(1L)).thenReturn(true);

        expenseService.delete(1L);

        verify(expenseRepository).deleteById(1L);
    }

    @Test
    @DisplayName("删除开销 - 记录不存在时抛出ResourceNotFoundException")
    void should_throw_exception_when_delete_non_existing_expense() {
        when(expenseRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> expenseService.delete(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("开销记录不存在");
    }

    @Test
    @DisplayName("获取所有消费类型 - 返回所有枚举值")
    void should_return_all_expense_types() {
        List<ExpenseType> types = expenseService.getAllTypes();

        assertThat(types).hasSize(8);
        assertThat(types).containsExactlyInAnyOrder(
                ExpenseType.FOOD,
                ExpenseType.TRANSPORT,
                ExpenseType.SHOPPING,
                ExpenseType.ENTERTAINMENT,
                ExpenseType.HOUSING,
                ExpenseType.MEDICAL,
                ExpenseType.EDUCATION,
                ExpenseType.OTHER
        );
    }

    @Test
    @DisplayName("响应DTO - 正确转换类型名称、图标和颜色")
    void should_convert_type_info_in_response() {
        Expense expense = ExpenseTestData.createFoodExpense(1L);
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(expense));

        ExpenseResponse response = expenseService.findById(1L);

        assertThat(response.getTypeName()).isEqualTo("餐饮");
        assertThat(response.getTypeIcon()).isEqualTo("🍜");
        assertThat(response.getTypeColor()).isEqualTo("#FECACA");
    }
}
