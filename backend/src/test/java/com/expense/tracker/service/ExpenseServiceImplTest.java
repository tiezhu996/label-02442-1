package com.expense.tracker.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.expense.tracker.dto.ExpenseQuery;
import com.expense.tracker.dto.ExpenseRequest;
import com.expense.tracker.dto.ExpenseResponse;
import com.expense.tracker.exception.ResourceNotFoundException;
import com.expense.tracker.model.Expense;
import com.expense.tracker.model.ExpenseType;
import com.expense.tracker.repository.ExpenseRepository;
import com.expense.tracker.support.TestDataFactory;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceImplTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @InjectMocks
    private ExpenseServiceImpl expenseService;

    private Expense sampleExpense;

    @BeforeEach
    void setUp() {
        sampleExpense = TestDataFactory.createExpenseWithId(1L);
    }

    @Nested
    @DisplayName("查询全部 - 无筛选条件")
    class FindAllWithoutFilterTests {

        @Test
        @DisplayName("没有任何记录时返回空列表")
        void shouldReturnEmptyListWhenNoExpenses() {
            when(expenseRepository.findAll()).thenReturn(Collections.emptyList());

            List<ExpenseResponse> result = expenseService.findAll(null);

            assertThat(result).isEmpty();
            verify(expenseRepository).findAll();
        }

        @Test
        @DisplayName("有记录时按时间倒序返回所有记录")
        void shouldReturnAllExpensesSortedByTimeDesc() {
            Expense early = TestDataFactory.createExpenseWithId(1L);
            early.setTime(TestDataFactory.EARLIER_TIME);
            Expense late = TestDataFactory.createExpenseWithId(2L);
            late.setTime(TestDataFactory.LATER_TIME);
            late.setType(ExpenseType.TRANSPORT);
            late.setPurpose("打车");

            when(expenseRepository.findAll()).thenReturn(Arrays.asList(early, late));

            List<ExpenseResponse> result = expenseService.findAll(null);

            assertThat(result).hasSize(2);
            assertThat(result.get(0).getId()).isEqualTo(2L);
            assertThat(result.get(1).getId()).isEqualTo(1L);
        }
    }

    @Nested
    @DisplayName("查询全部 - 按条件筛选")
    class FindAllWithFilterTests {

        @Test
        @DisplayName("按时间范围筛选：只返回开始时间之后的记录")
        void shouldFilterByStartTime() {
            Expense early = TestDataFactory.createExpenseWithId(1L);
            early.setTime(TestDataFactory.EARLIER_TIME);
            Expense inRange = TestDataFactory.createExpenseWithId(2L);
            inRange.setTime(TestDataFactory.FIXED_TIME);

            when(expenseRepository.findAll()).thenReturn(Arrays.asList(early, inRange));

            ExpenseQuery query = new ExpenseQuery();
            query.setStartTime(TestDataFactory.FIXED_TIME);

            List<ExpenseResponse> result = expenseService.findAll(query);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getId()).isEqualTo(2L);
        }

        @Test
        @DisplayName("按时间范围筛选：只返回结束时间之前的记录")
        void shouldFilterByEndTime() {
            Expense late = TestDataFactory.createExpenseWithId(1L);
            late.setTime(TestDataFactory.LATER_TIME);
            Expense inRange = TestDataFactory.createExpenseWithId(2L);
            inRange.setTime(TestDataFactory.FIXED_TIME);

            when(expenseRepository.findAll()).thenReturn(Arrays.asList(late, inRange));

            ExpenseQuery query = new ExpenseQuery();
            query.setEndTime(TestDataFactory.FIXED_TIME);

            List<ExpenseResponse> result = expenseService.findAll(query);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getId()).isEqualTo(2L);
        }

        @Test
        @DisplayName("按消费类型筛选")
        void shouldFilterByType() {
            Expense food = TestDataFactory.createExpenseWithId(1L);
            Expense transport = TestDataFactory.createExpenseWithId(2L);
            transport.setType(ExpenseType.TRANSPORT);

            when(expenseRepository.findAll()).thenReturn(Arrays.asList(food, transport));

            ExpenseQuery query = new ExpenseQuery();
            query.setType(ExpenseType.TRANSPORT);

            List<ExpenseResponse> result = expenseService.findAll(query);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getType()).isEqualTo(ExpenseType.TRANSPORT);
        }

        @Test
        @DisplayName("按金额范围筛选：只返回大于等于最小金额的记录")
        void shouldFilterByMinAmount() {
            Expense cheap = TestDataFactory.createExpenseWithId(1L);
            cheap.setAmount(new BigDecimal("10.00"));
            Expense expensive = TestDataFactory.createExpenseWithId(2L);
            expensive.setAmount(new BigDecimal("100.00"));

            when(expenseRepository.findAll()).thenReturn(Arrays.asList(cheap, expensive));

            ExpenseQuery query = new ExpenseQuery();
            query.setMinAmount(new BigDecimal("50.00"));

            List<ExpenseResponse> result = expenseService.findAll(query);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getAmount()).isEqualByComparingTo("100.00");
        }

        @Test
        @DisplayName("按金额范围筛选：只返回小于等于最大金额的记录")
        void shouldFilterByMaxAmount() {
            Expense cheap = TestDataFactory.createExpenseWithId(1L);
            cheap.setAmount(new BigDecimal("10.00"));
            Expense expensive = TestDataFactory.createExpenseWithId(2L);
            expensive.setAmount(new BigDecimal("100.00"));

            when(expenseRepository.findAll()).thenReturn(Arrays.asList(cheap, expensive));

            ExpenseQuery query = new ExpenseQuery();
            query.setMaxAmount(new BigDecimal("50.00"));

            List<ExpenseResponse> result = expenseService.findAll(query);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getAmount()).isEqualByComparingTo("10.00");
        }

        @Test
        @DisplayName("按关键词筛选：匹配用途字段")
        void shouldFilterByKeywordInPurpose() {
            Expense match = TestDataFactory.createExpenseWithId(1L);
            match.setPurpose("公司午餐");
            Expense noMatch = TestDataFactory.createExpenseWithId(2L);
            noMatch.setPurpose("打车回家");

            when(expenseRepository.findAll()).thenReturn(Arrays.asList(match, noMatch));

            ExpenseQuery query = new ExpenseQuery();
            query.setKeyword("午餐");

            List<ExpenseResponse> result = expenseService.findAll(query);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getPurpose()).contains("午餐");
        }

        @Test
        @DisplayName("按关键词筛选：匹配备注字段")
        void shouldFilterByKeywordInRemark() {
            Expense match = TestDataFactory.createExpenseWithId(1L);
            match.setPurpose("餐饮");
            match.setRemark("和同事聚餐");
            Expense noMatch = TestDataFactory.createExpenseWithId(2L);
            noMatch.setPurpose("餐饮");
            noMatch.setRemark("早餐");

            when(expenseRepository.findAll()).thenReturn(Arrays.asList(match, noMatch));

            ExpenseQuery query = new ExpenseQuery();
            query.setKeyword("聚餐");

            List<ExpenseResponse> result = expenseService.findAll(query);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getRemark()).contains("聚餐");
        }

        @Test
        @DisplayName("关键词筛选大小写不敏感")
        void shouldFilterKeywordCaseInsensitive() {
            Expense expense = TestDataFactory.createExpenseWithId(1L);
            expense.setPurpose("LUNCH");

            when(expenseRepository.findAll()).thenReturn(Collections.singletonList(expense));

            ExpenseQuery query = new ExpenseQuery();
            query.setKeyword("lunch");

            List<ExpenseResponse> result = expenseService.findAll(query);

            assertThat(result).hasSize(1);
        }

        @Test
        @DisplayName("多个筛选条件组合使用")
        void shouldApplyMultipleFiltersTogether() {
            Expense food50 = TestDataFactory.createExpenseWithId(1L);
            food50.setType(ExpenseType.FOOD);
            food50.setAmount(new BigDecimal("50.00"));
            food50.setTime(TestDataFactory.FIXED_TIME);

            Expense food200 = TestDataFactory.createExpenseWithId(2L);
            food200.setType(ExpenseType.FOOD);
            food200.setAmount(new BigDecimal("200.00"));
            food200.setTime(TestDataFactory.FIXED_TIME);

            Expense transport50 = TestDataFactory.createExpenseWithId(3L);
            transport50.setType(ExpenseType.TRANSPORT);
            transport50.setAmount(new BigDecimal("50.00"));
            transport50.setTime(TestDataFactory.FIXED_TIME);

            when(expenseRepository.findAll()).thenReturn(Arrays.asList(food50, food200, transport50));

            ExpenseQuery query = new ExpenseQuery();
            query.setType(ExpenseType.FOOD);
            query.setMaxAmount(new BigDecimal("100.00"));

            List<ExpenseResponse> result = expenseService.findAll(query);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getId()).isEqualTo(1L);
        }
    }

    @Nested
    @DisplayName("根据ID查询")
    class FindByIdTests {

        @Test
        @DisplayName("ID存在时返回对应开销记录")
        void shouldReturnExpenseWhenIdExists() {
            when(expenseRepository.findById(1L)).thenReturn(Optional.of(sampleExpense));

            ExpenseResponse result = expenseService.findById(1L);

            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getPurpose()).isEqualTo("午餐");
            assertThat(result.getTypeName()).isEqualTo("餐饮");
            assertThat(result.getTypeIcon()).isEqualTo("🍜");
            assertThat(result.getTypeColor()).isEqualTo("#FECACA");
            verify(expenseRepository).findById(1L);
        }

        @Test
        @DisplayName("ID不存在时抛出ResourceNotFoundException")
        void shouldThrowExceptionWhenIdNotExists() {
            when(expenseRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> expenseService.findById(999L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("开销记录不存在")
                    .hasMessageContaining("999");
        }
    }

    @Nested
    @DisplayName("新增开销")
    class CreateTests {

        @Test
        @DisplayName("创建成功返回带ID的响应对象")
        void shouldReturnResponseWithIdAfterCreate() {
            ExpenseRequest request = TestDataFactory.createValidRequest();
            when(expenseRepository.save(any(Expense.class))).thenAnswer(invocation -> {
                Expense e = invocation.getArgument(0);
                e.setId(1L);
                return e;
            });

            ExpenseResponse result = expenseService.create(request);

            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("35.50"));
            assertThat(result.getPurpose()).isEqualTo("午餐");
            assertThat(result.getType()).isEqualTo(ExpenseType.FOOD);
            assertThat(result.getCreatedAt()).isNotNull();
            assertThat(result.getUpdatedAt()).isNotNull();
        }

        @Test
        @DisplayName("创建时自动设置创建时间和更新时间")
        void shouldSetCreatedAtAndUpdatedAtOnCreate() {
            ExpenseRequest request = TestDataFactory.createValidRequest();
            when(expenseRepository.save(any(Expense.class))).thenAnswer(invocation -> invocation.getArgument(0));

            ExpenseResponse result = expenseService.create(request);

            assertThat(result.getCreatedAt()).isNotNull();
            assertThat(result.getUpdatedAt()).isNotNull();
            assertThat(result.getCreatedAt()).isEqualToIgnoringNanos(result.getUpdatedAt());
        }
    }

    @Nested
    @DisplayName("修改开销")
    class UpdateTests {

        @Test
        @DisplayName("修改存在的记录返回更新后的响应")
        void shouldReturnUpdatedResponseWhenIdExists() {
            when(expenseRepository.findById(1L)).thenReturn(Optional.of(sampleExpense));
            when(expenseRepository.save(any(Expense.class))).thenAnswer(invocation -> invocation.getArgument(0));

            ExpenseRequest request = TestDataFactory.createValidRequest();
            request.setPurpose("晚餐");
            request.setAmount(new BigDecimal("60.00"));

            ExpenseResponse result = expenseService.update(1L, request);

            assertThat(result.getPurpose()).isEqualTo("晚餐");
            assertThat(result.getAmount()).isEqualByComparingTo("60.00");
            assertThat(result.getId()).isEqualTo(1L);
        }

        @Test
        @DisplayName("修改时更新updatedAt但保留createdAt")
        void shouldUpdateUpdatedAtButKeepCreatedAt() {
            LocalDateTime originalCreatedAt = TestDataFactory.EARLIER_TIME;
            sampleExpense.setCreatedAt(originalCreatedAt);
            when(expenseRepository.findById(1L)).thenReturn(Optional.of(sampleExpense));
            when(expenseRepository.save(any(Expense.class))).thenAnswer(invocation -> invocation.getArgument(0));

            ExpenseRequest request = TestDataFactory.createValidRequest();
            ExpenseResponse result = expenseService.update(1L, request);

            assertThat(result.getCreatedAt()).isEqualTo(originalCreatedAt);
            assertThat(result.getUpdatedAt()).isAfterOrEqualTo(LocalDateTime.now().minusSeconds(1));
        }

        @Test
        @DisplayName("修改不存在的ID时抛出ResourceNotFoundException")
        void shouldThrowExceptionWhenUpdatingNonExistingId() {
            when(expenseRepository.findById(999L)).thenReturn(Optional.empty());
            ExpenseRequest request = TestDataFactory.createValidRequest();

            assertThatThrownBy(() -> expenseService.update(999L, request))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("开销记录不存在")
                    .hasMessageContaining("999");

            verify(expenseRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("删除开销")
    class DeleteTests {

        @Test
        @DisplayName("删除存在的记录时调用仓库删除方法")
        void shouldCallRepositoryDeleteWhenIdExists() {
            when(expenseRepository.findById(1L)).thenReturn(Optional.of(sampleExpense));
            when(expenseRepository.deleteById(1L)).thenReturn(true);

            expenseService.delete(1L);

            verify(expenseRepository).findById(1L);
            verify(expenseRepository).deleteById(1L);
        }

        @Test
        @DisplayName("删除不存在的ID时抛出ResourceNotFoundException")
        void shouldThrowExceptionWhenDeletingNonExistingId() {
            when(expenseRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> expenseService.delete(999L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("开销记录不存在")
                    .hasMessageContaining("999");

            verify(expenseRepository, never()).deleteById(any());
        }
    }

    @Nested
    @DisplayName("获取消费类型")
    class GetAllTypesTests {

        @Test
        @DisplayName("返回所有8种消费类型")
        void shouldReturnAllExpenseTypes() {
            List<ExpenseType> types = expenseService.getAllTypes();

            assertThat(types).hasSize(8);
            assertThat(types).containsExactly(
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
    }
}
