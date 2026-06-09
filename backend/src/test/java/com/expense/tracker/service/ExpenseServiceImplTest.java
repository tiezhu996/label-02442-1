package com.expense.tracker.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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
import com.expense.tracker.support.ExpenseTestFixtures;

/**
 * ExpenseServiceImpl 单元测试
 * 通过 Mockito 隔离仓库依赖，覆盖 CRUD 与异常分支
 */
@ExtendWith(MockitoExtension.class)
class ExpenseServiceImplTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @InjectMocks
    private ExpenseServiceImpl expenseService;

    private Expense lunch;
    private Expense dinner;
    private Expense transport;

    @BeforeEach
    void setUp() {
        lunch = ExpenseTestFixtures.lunchEntity();
        lunch.setId(1L);

        dinner = Expense.builder()
                .id(2L)
                .time(ExpenseTestFixtures.DINNER_TIME)
                .amount(new BigDecimal("88.00"))
                .purpose("家庭聚餐")
                .type(ExpenseType.FOOD)
                .remark("生日")
                .createdAt(ExpenseTestFixtures.DINNER_TIME)
                .updatedAt(ExpenseTestFixtures.DINNER_TIME)
                .build();

        transport = ExpenseTestFixtures.transportEntity();
        transport.setId(3L);
    }

    @Test
    @DisplayName("查询全部时若查询条件为空应按时间倒序返回全部记录")
    void shouldReturnAllExpensesSortedByTimeDescendingWhenQueryIsNull() {
        when(expenseRepository.findAll()).thenReturn(Arrays.asList(lunch, transport, dinner));

        List<ExpenseResponse> result = expenseService.findAll(null);

        assertThat(result).hasSize(3);
        assertThat(result.get(0).getId()).isEqualTo(transport.getId());
        assertThat(result.get(1).getId()).isEqualTo(dinner.getId());
        assertThat(result.get(2).getId()).isEqualTo(lunch.getId());
    }

    @Test
    @DisplayName("按时间区间过滤时应剔除区间外的开销")
    void shouldFilterOutExpensesOutsideTimeRange() {
        when(expenseRepository.findAll()).thenReturn(Arrays.asList(lunch, transport, dinner));
        ExpenseQuery query = new ExpenseQuery();
        query.setStartTime(LocalDateTime.of(2024, 6, 1, 0, 0));
        query.setEndTime(LocalDateTime.of(2024, 6, 1, 23, 59, 59));

        List<ExpenseResponse> result = expenseService.findAll(query);

        assertThat(result).extracting(ExpenseResponse::getId)
                .containsExactly(dinner.getId(), lunch.getId());
    }

    @Test
    @DisplayName("按消费类型过滤时只返回匹配类型的记录")
    void shouldOnlyReturnExpensesMatchingType() {
        when(expenseRepository.findAll()).thenReturn(Arrays.asList(lunch, transport, dinner));
        ExpenseQuery query = new ExpenseQuery();
        query.setType(ExpenseType.TRANSPORT);

        List<ExpenseResponse> result = expenseService.findAll(query);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getType()).isEqualTo(ExpenseType.TRANSPORT);
    }

    @Test
    @DisplayName("按金额区间过滤时低于最小或高于最大的记录应被剔除")
    void shouldFilterOutExpensesOutsideAmountRange() {
        when(expenseRepository.findAll()).thenReturn(Arrays.asList(lunch, transport, dinner));
        ExpenseQuery query = new ExpenseQuery();
        query.setMinAmount(new BigDecimal("10.00"));
        query.setMaxAmount(new BigDecimal("50.00"));

        List<ExpenseResponse> result = expenseService.findAll(query);

        assertThat(result).extracting(ExpenseResponse::getId).containsExactly(lunch.getId());
    }

    @Test
    @DisplayName("按关键词搜索时应忽略大小写并同时匹配用途和备注")
    void shouldMatchKeywordAgainstPurposeAndRemarkCaseInsensitively() {
        Expense englishCase = Expense.builder()
                .id(4L)
                .time(LocalDateTime.of(2024, 6, 3, 10, 0))
                .amount(new BigDecimal("12.00"))
                .purpose("Coffee")
                .type(ExpenseType.FOOD)
                .remark("Morning")
                .build();
        when(expenseRepository.findAll()).thenReturn(Arrays.asList(lunch, transport, dinner, englishCase));
        ExpenseQuery query = new ExpenseQuery();
        query.setKeyword("COFFEE");

        List<ExpenseResponse> result = expenseService.findAll(query);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPurpose()).isEqualTo("Coffee");
    }

    @Test
    @DisplayName("根据已存在ID查询单条记录应正确返回响应DTO")
    void shouldReturnResponseWhenFindByExistingId() {
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(lunch));

        ExpenseResponse response = expenseService.findById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getTypeName()).isEqualTo("餐饮");
        assertThat(response.getTypeIcon()).isEqualTo(ExpenseType.FOOD.getIcon());
    }

    @Test
    @DisplayName("根据不存在ID查询时应抛出 ResourceNotFoundException")
    void shouldThrowResourceNotFoundExceptionWhenFindByMissingId() {
        when(expenseRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> expenseService.findById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    @DisplayName("新增开销时应自动填充创建/更新时间并保存到仓库")
    void shouldPopulateTimestampsAndPersistWhenCreating() {
        ExpenseRequest request = ExpenseTestFixtures.lunchRequest();
        ArgumentCaptor<Expense> captor = ArgumentCaptor.forClass(Expense.class);
        when(expenseRepository.save(captor.capture())).thenAnswer(invocation -> {
            Expense argument = invocation.getArgument(0);
            return Expense.builder()
                    .id(10L)
                    .time(argument.getTime())
                    .amount(argument.getAmount())
                    .purpose(argument.getPurpose())
                    .type(argument.getType())
                    .remark(argument.getRemark())
                    .createdAt(argument.getCreatedAt())
                    .updatedAt(argument.getUpdatedAt())
                    .build();
        });

        ExpenseResponse response = expenseService.create(request);

        Expense persisted = captor.getValue();
        assertThat(persisted.getId()).isNull();
        assertThat(persisted.getCreatedAt()).isNotNull();
        assertThat(persisted.getUpdatedAt()).isNotNull();
        assertThat(persisted.getPurpose()).isEqualTo("公司楼下午餐");
        assertThat(response.getId()).isEqualTo(10L);
    }

    @Test
    @DisplayName("修改已存在的开销应覆盖字段并刷新更新时间")
    void shouldOverwriteFieldsAndRefreshUpdatedAtWhenUpdating() {
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(lunch));
        when(expenseRepository.save(any(Expense.class))).thenAnswer(invocation -> invocation.getArgument(0));
        LocalDateTime originalUpdatedAt = lunch.getUpdatedAt();

        ExpenseRequest request = ExpenseTestFixtures.dinnerRequest();
        ExpenseResponse response = expenseService.update(1L, request);

        assertThat(response.getAmount()).isEqualByComparingTo(new BigDecimal("88.00"));
        assertThat(response.getPurpose()).isEqualTo("家庭聚餐");
        assertThat(lunch.getUpdatedAt()).isNotEqualTo(originalUpdatedAt);
    }

    @Test
    @DisplayName("修改不存在的开销时应抛出 ResourceNotFoundException 且不调用保存")
    void shouldThrowAndSkipSaveWhenUpdatingMissingExpense() {
        when(expenseRepository.findById(999L)).thenReturn(Optional.empty());
        ExpenseRequest request = ExpenseTestFixtures.lunchRequest();

        assertThatThrownBy(() -> expenseService.update(999L, request))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(expenseRepository, never()).save(any());
    }

    @Test
    @DisplayName("删除已存在的开销应调用仓库删除方法一次")
    void shouldInvokeRepositoryDeleteWhenDeletingExistingExpense() {
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(lunch));

        expenseService.delete(1L);

        verify(expenseRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("删除不存在的开销应抛出 ResourceNotFoundException 且不调用删除")
    void shouldThrowAndSkipDeleteWhenDeletingMissingExpense() {
        when(expenseRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> expenseService.delete(999L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(expenseRepository, never()).deleteById(eq(999L));
    }

    @Test
    @DisplayName("获取消费类型列表时应返回枚举全部值")
    void shouldReturnAllExpenseTypeEnumValues() {
        List<ExpenseType> types = expenseService.getAllTypes();

        assertThat(types).containsExactly(ExpenseType.values());
    }
}
