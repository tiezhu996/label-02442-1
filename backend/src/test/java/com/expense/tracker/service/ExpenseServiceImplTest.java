package com.expense.tracker.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.expense.tracker.TestDataHelper;
import com.expense.tracker.dto.ExpenseQuery;
import com.expense.tracker.dto.ExpenseRequest;
import com.expense.tracker.dto.ExpenseResponse;
import com.expense.tracker.exception.ResourceNotFoundException;
import com.expense.tracker.model.Expense;
import com.expense.tracker.model.ExpenseType;
import com.expense.tracker.repository.ExpenseRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("开销服务层测试")
class ExpenseServiceImplTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @InjectMocks
    private ExpenseServiceImpl expenseService;

    private List<Expense> sampleExpenses;

    @BeforeEach
    void setUp() {
        sampleExpenses = TestDataHelper.allSampleExpenses();
    }

    @Nested
    @DisplayName("查询开销列表")
    class FindAllTests {

        @Test
        @DisplayName("无筛选条件时返回全部记录并按时间倒序排列")
        void findAll_withoutFilter_returnsAllSortedByTimeDesc() {
            when(expenseRepository.findAll()).thenReturn(sampleExpenses);

            List<ExpenseResponse> result = expenseService.findAll(null);

            assertThat(result).hasSize(4);
            assertThat(result.get(0).getTime()).isAfterOrEqualTo(result.get(1).getTime());
            assertThat(result.get(1).getTime()).isAfterOrEqualTo(result.get(2).getTime());
            assertThat(result.get(2).getTime()).isAfterOrEqualTo(result.get(3).getTime());
        }

        @Test
        @DisplayName("空查询条件时返回全部记录")
        void findAll_withEmptyQuery_returnsAll() {
            when(expenseRepository.findAll()).thenReturn(sampleExpenses);

            List<ExpenseResponse> result = expenseService.findAll(new ExpenseQuery());

            assertThat(result).hasSize(4);
        }

        @Test
        @DisplayName("无数据时返回空列表")
        void findAll_whenNoData_returnsEmptyList() {
            when(expenseRepository.findAll()).thenReturn(List.of());

            List<ExpenseResponse> result = expenseService.findAll(null);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("按开始时间筛选返回之后的记录")
        void findAll_filterByStartTime_returnsExpensesAfterStart() {
            when(expenseRepository.findAll()).thenReturn(sampleExpenses);
            ExpenseQuery query = TestDataHelper.buildTimeRangeQuery(
                    LocalDateTime.of(2025, 6, 10, 0, 0), null);

            List<ExpenseResponse> result = expenseService.findAll(query);

            assertThat(result).hasSize(2);
            assertThat(result.stream().map(ExpenseResponse::getType))
                    .containsExactlyInAnyOrder(ExpenseType.TRANSPORT, ExpenseType.EDUCATION);
        }

        @Test
        @DisplayName("按结束时间筛选返回之前的记录")
        void findAll_filterByEndTime_returnsExpensesBeforeEnd() {
            when(expenseRepository.findAll()).thenReturn(sampleExpenses);
            ExpenseQuery query = TestDataHelper.buildTimeRangeQuery(
                    null, LocalDateTime.of(2025, 6, 10, 0, 0));

            List<ExpenseResponse> result = expenseService.findAll(query);

            assertThat(result).hasSize(2);
            assertThat(result.stream().map(ExpenseResponse::getType))
                    .containsExactlyInAnyOrder(ExpenseType.FOOD, ExpenseType.HOUSING);
        }

        @Test
        @DisplayName("按时间范围筛选返回区间内的记录")
        void findAll_filterByTimeRange_returnsExpensesInRange() {
            when(expenseRepository.findAll()).thenReturn(sampleExpenses);
            ExpenseQuery query = TestDataHelper.buildTimeRangeQuery(
                    LocalDateTime.of(2025, 6, 2, 0, 0),
                    LocalDateTime.of(2025, 6, 30, 23, 59));

            List<ExpenseResponse> result = expenseService.findAll(query);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getType()).isEqualTo(ExpenseType.TRANSPORT);
        }

        @Test
        @DisplayName("按消费类型筛选返回匹配的记录")
        void findAll_filterByType_returnsMatchingType() {
            when(expenseRepository.findAll()).thenReturn(sampleExpenses);
            ExpenseQuery query = TestDataHelper.buildTypeQuery(ExpenseType.FOOD);

            List<ExpenseResponse> result = expenseService.findAll(query);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getType()).isEqualTo(ExpenseType.FOOD);
        }

        @Test
        @DisplayName("按最小金额筛选返回不低于最小金额的记录")
        void findAll_filterByMinAmount_returnsExpensesAboveMin() {
            when(expenseRepository.findAll()).thenReturn(sampleExpenses);
            ExpenseQuery query = TestDataHelper.buildAmountRangeQuery(new BigDecimal("100"), null);

            List<ExpenseResponse> result = expenseService.findAll(query);

            assertThat(result).hasSize(3);
            assertThat(result.stream().map(ExpenseResponse::getType))
                    .containsExactlyInAnyOrder(ExpenseType.TRANSPORT, ExpenseType.EDUCATION, ExpenseType.HOUSING);
        }

        @Test
        @DisplayName("按最大金额筛选返回不超过最大金额的记录")
        void findAll_filterByMaxAmount_returnsExpensesBelowMax() {
            when(expenseRepository.findAll()).thenReturn(sampleExpenses);
            ExpenseQuery query = TestDataHelper.buildAmountRangeQuery(null, new BigDecimal("300"));

            List<ExpenseResponse> result = expenseService.findAll(query);

            assertThat(result).hasSize(3);
            assertThat(result.stream().map(ExpenseResponse::getType))
                    .containsExactlyInAnyOrder(ExpenseType.FOOD, ExpenseType.TRANSPORT, ExpenseType.EDUCATION);
        }

        @Test
        @DisplayName("按金额范围筛选返回区间内的记录")
        void findAll_filterByAmountRange_returnsExpensesInRange() {
            when(expenseRepository.findAll()).thenReturn(sampleExpenses);
            ExpenseQuery query = TestDataHelper.buildAmountRangeQuery(
                    new BigDecimal("100"), new BigDecimal("200"));

            List<ExpenseResponse> result = expenseService.findAll(query);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getType()).isEqualTo(ExpenseType.TRANSPORT);
        }

        @Test
        @DisplayName("按关键词筛选匹配用途的记录")
        void findAll_filterByKeyword_matchingPurpose() {
            when(expenseRepository.findAll()).thenReturn(sampleExpenses);
            ExpenseQuery query = TestDataHelper.buildKeywordQuery("午餐");

            List<ExpenseResponse> result = expenseService.findAll(query);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getPurpose()).isEqualTo("午餐");
        }

        @Test
        @DisplayName("按关键词筛选匹配备注的记录")
        void findAll_filterByKeyword_matchingRemark() {
            when(expenseRepository.findAll()).thenReturn(sampleExpenses);
            ExpenseQuery query = TestDataHelper.buildKeywordQuery("Java");

            List<ExpenseResponse> result = expenseService.findAll(query);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getRemark()).isEqualTo("Java进阶");
        }

        @Test
        @DisplayName("关键词搜索不区分大小写")
        void findAll_filterByKeyword_caseInsensitive() {
            when(expenseRepository.findAll()).thenReturn(sampleExpenses);
            ExpenseQuery query = TestDataHelper.buildKeywordQuery("java");

            List<ExpenseResponse> result = expenseService.findAll(query);

            assertThat(result).hasSize(1);
        }

        @Test
        @DisplayName("组合筛选条件同时生效")
        void findAll_combinedFilters_returnsIntersection() {
            when(expenseRepository.findAll()).thenReturn(sampleExpenses);
            ExpenseQuery query = new ExpenseQuery();
            query.setType(ExpenseType.FOOD);
            query.setMinAmount(new BigDecimal("100"));

            List<ExpenseResponse> result = expenseService.findAll(query);

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("根据ID查询开销")
    class FindByIdTests {

        @Test
        @DisplayName("存在的ID返回对应记录")
        void findById_existingId_returnsExpense() {
            Expense food = TestDataHelper.buildFoodExpense();
            when(expenseRepository.findById(1L)).thenReturn(Optional.of(food));

            ExpenseResponse result = expenseService.findById(1L);

            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getType()).isEqualTo(ExpenseType.FOOD);
            assertThat(result.getPurpose()).isEqualTo("午餐");
        }

        @Test
        @DisplayName("不存在的ID抛出ResourceNotFoundException")
        void findById_nonExistingId_throwsResourceNotFoundException() {
            when(expenseRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> expenseService.findById(999L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("999");
        }
    }

    @Nested
    @DisplayName("新增开销")
    class CreateTests {

        @Test
        @DisplayName("正常新增返回带ID和时间戳的响应")
        void create_validRequest_returnsResponseWithIdAndTimestamps() {
            ExpenseRequest request = TestDataHelper.buildFoodRequest();
            Expense saved = TestDataHelper.buildFoodExpense();
            when(expenseRepository.save(any(Expense.class))).thenReturn(saved);

            ExpenseResponse result = expenseService.create(request);

            assertThat(result.getId()).isNotNull();
            verify(expenseRepository).save(any(Expense.class));
        }

        @Test
        @DisplayName("新增时设置createdAt和updatedAt")
        void create_setsCreatedAtAndUpdatedAt() {
            ExpenseRequest request = TestDataHelper.buildFoodRequest();
            when(expenseRepository.save(any(Expense.class))).thenAnswer(invocation -> {
                Expense expense = invocation.getArgument(0);
                expense.setId(1L);
                return expense;
            });

            expenseService.create(request);

            verify(expenseRepository).save(argThat(expense ->
                    expense.getCreatedAt() != null && expense.getUpdatedAt() != null
            ));
        }

        @Test
        @DisplayName("新增时正确映射请求字段到实体")
        void create_mapsRequestFieldsToEntity() {
            ExpenseRequest request = TestDataHelper.buildFoodRequest();
            when(expenseRepository.save(any(Expense.class))).thenAnswer(invocation -> {
                Expense expense = invocation.getArgument(0);
                expense.setId(1L);
                return expense;
            });

            expenseService.create(request);

            verify(expenseRepository).save(argThat(expense ->
                    expense.getTime().equals(request.getTime()) &&
                    expense.getAmount().equals(request.getAmount()) &&
                    expense.getPurpose().equals(request.getPurpose()) &&
                    expense.getType() == request.getType()
            ));
        }
    }

    @Nested
    @DisplayName("修改开销")
    class UpdateTests {

        @Test
        @DisplayName("修改已有记录返回更新后的响应")
        void update_existingRecord_returnsUpdatedResponse() {
            Expense existing = TestDataHelper.buildFoodExpense();
            ExpenseRequest request = TestDataHelper.buildTransportRequest();
            when(expenseRepository.findById(1L)).thenReturn(Optional.of(existing));
            when(expenseRepository.save(any(Expense.class))).thenAnswer(invocation -> invocation.getArgument(0));

            ExpenseResponse result = expenseService.update(1L, request);

            assertThat(result.getType()).isEqualTo(ExpenseType.TRANSPORT);
            assertThat(result.getAmount()).isEqualTo(TestDataHelper.AMOUNT_TAXI);
        }

        @Test
        @DisplayName("修改时updatedAt被刷新")
        void update_refreshesUpdatedAt() {
            Expense existing = TestDataHelper.buildFoodExpense();
            ExpenseRequest request = TestDataHelper.buildFoodRequest();
            when(expenseRepository.findById(1L)).thenReturn(Optional.of(existing));
            when(expenseRepository.save(any(Expense.class))).thenAnswer(invocation -> invocation.getArgument(0));

            expenseService.update(1L, request);

            verify(expenseRepository).save(argThat(expense ->
                    expense.getUpdatedAt().isAfter(TestDataHelper.BASE_TIME)
            ));
        }

        @Test
        @DisplayName("修改不存在的记录抛出ResourceNotFoundException")
        void update_nonExistingRecord_throwsResourceNotFoundException() {
            when(expenseRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> expenseService.update(999L, TestDataHelper.buildFoodRequest()))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("999");
        }
    }

    @Nested
    @DisplayName("删除开销")
    class DeleteTests {

        @Test
        @DisplayName("删除已有记录成功")
        void delete_existingRecord_succeeds() {
            when(expenseRepository.findById(1L)).thenReturn(Optional.of(TestDataHelper.buildFoodExpense()));
            when(expenseRepository.deleteById(1L)).thenReturn(true);

            expenseService.delete(1L);

            verify(expenseRepository).deleteById(1L);
        }

        @Test
        @DisplayName("删除不存在的记录抛出ResourceNotFoundException")
        void delete_nonExistingRecord_throwsResourceNotFoundException() {
            when(expenseRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> expenseService.delete(999L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("999");
        }
    }

    @Nested
    @DisplayName("获取消费类型")
    class GetAllTypesTests {

        @Test
        @DisplayName("返回全部8种消费类型")
        void getAllTypes_returnsAllExpenseTypes() {
            List<ExpenseType> types = expenseService.getAllTypes();

            assertThat(types).hasSize(8);
            assertThat(types).containsExactlyInAnyOrder(ExpenseType.values());
        }
    }
}
