package com.expense.tracker.console;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.AfterEach;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.expense.tracker.dto.ExpenseResponse;
import com.expense.tracker.model.ExpenseType;
import com.expense.tracker.service.ExpenseService;
import com.expense.tracker.support.TestDataFactory;

@ExtendWith(MockitoExtension.class)
class ConsoleRunnerTest {

    @Mock
    private ExpenseService expenseService;

    @InjectMocks
    private ConsoleRunner consoleRunner;

    private final InputStream originalIn = System.in;
    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream outputStream;

    @BeforeEach
    void setUp() {
        outputStream = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputStream));
    }

    @AfterEach
    void tearDown() {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    private void provideInput(String data) {
        System.setIn(new ByteArrayInputStream(data.getBytes()));
        try {
            java.lang.reflect.Field field = ConsoleRunner.class.getDeclaredField("scanner");
            field.setAccessible(true);
            field.set(consoleRunner, new java.util.Scanner(System.in));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private String getOutput() {
        return outputStream.toString();
    }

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
    @DisplayName("菜单导航")
    class MenuNavigationTests {

        @Test
        @DisplayName("输入0直接退出系统显示告别语")
        void shouldExitWhenChooseZero() {
            provideInput("0\n");

            consoleRunner.run();

            String output = getOutput();
            assertThat(output).contains("日常开销记录系统");
            assertThat(output).contains("感谢使用");
        }

        @Test
        @DisplayName("输入无效选项提示重新输入")
        void shouldShowWarningForInvalidOption() {
            provideInput("9\n0\n");

            consoleRunner.run();

            String output = getOutput();
            assertThat(output).contains("无效选项");
        }
    }

    @Nested
    @DisplayName("新增开销")
    class AddExpenseTests {

        @Test
        @DisplayName("成功新增一条开销记录")
        void shouldAddExpenseSuccessfully() {
            String input = "1\n" +
                    "2025-01-15 12:30:00\n" +
                    "35.50\n" +
                    "午餐\n" +
                    "1\n" +
                    "公司楼下餐厅\n" +
                    "0\n";
            provideInput(input);

            when(expenseService.create(any())).thenReturn(createSampleResponse(1L));

            consoleRunner.run();

            String output = getOutput();
            assertThat(output).contains("新增成功");
            assertThat(output).contains("记录ID: 1");
            verify(expenseService).create(any());
        }

        @Test
        @DisplayName("时间输入为空时使用当前时间")
        void shouldUseCurrentTimeWhenTimeInputIsEmpty() {
            String input = "1\n" +
                    "\n" +
                    "35.50\n" +
                    "午餐\n" +
                    "1\n" +
                    "\n" +
                    "0\n";
            provideInput(input);

            when(expenseService.create(any())).thenReturn(createSampleResponse(1L));

            consoleRunner.run();

            String output = getOutput();
            assertThat(output).contains("使用当前时间");
            verify(expenseService).create(any());
        }

        @Test
        @DisplayName("时间格式错误时提示错误信息")
        void shouldShowErrorForInvalidTimeFormat() {
            String input = "1\n" +
                    "invalid-time\n" +
                    "0\n";
            provideInput(input);

            consoleRunner.run();

            String output = getOutput();
            assertThat(output).contains("时间格式错误");
            verify(expenseService, never()).create(any());
        }

        @Test
        @DisplayName("金额格式错误时提示错误信息")
        void shouldShowErrorForInvalidAmountFormat() {
            String input = "1\n" +
                    "2025-01-15 12:30:00\n" +
                    "not-a-number\n" +
                    "0\n";
            provideInput(input);

            consoleRunner.run();

            String output = getOutput();
            assertThat(output).contains("金额格式错误");
            verify(expenseService, never()).create(any());
        }
    }

    @Nested
    @DisplayName("查看记录")
    class ListExpensesTests {

        @Test
        @DisplayName("没有记录时显示暂无记录提示")
        void shouldShowEmptyMessageWhenNoExpenses() {
            provideInput("2\n0\n");
            when(expenseService.findAll(null)).thenReturn(Collections.emptyList());

            consoleRunner.run();

            String output = getOutput();
            assertThat(output).contains("暂无记录");
        }

        @Test
        @DisplayName("有记录时显示表格和统计信息")
        void shouldShowTableAndStatisticsWhenExpensesExist() {
            provideInput("2\n0\n");
            when(expenseService.findAll(null)).thenReturn(Arrays.asList(
                    createSampleResponse(1L),
                    createSampleResponse(2L)
            ));

            consoleRunner.run();

            String output = getOutput();
            assertThat(output).contains("所有开销记录");
            assertThat(output).contains("共 2 条记录");
            assertThat(output).contains("总金额");
        }
    }

    @Nested
    @DisplayName("修改记录")
    class UpdateExpenseTests {

        @Test
        @DisplayName("ID格式错误时提示错误信息")
        void shouldShowErrorForInvalidIdFormat() {
            String input = "3\nabc\n0\n";
            provideInput(input);

            consoleRunner.run();

            String output = getOutput();
            assertThat(output).contains("ID格式错误");
            verify(expenseService, never()).update(any(), any());
        }

        @Test
        @DisplayName("修改不存在记录时提示失败信息")
        void shouldShowErrorWhenRecordNotFound() {
            String input = "3\n999\n0\n";
            provideInput(input);
            when(expenseService.findById(999L)).thenThrow(new RuntimeException("开销记录不存在: 999"));

            consoleRunner.run();

            String output = getOutput();
            assertThat(output).contains("修改失败");
        }

        @Test
        @DisplayName("全部回车保留原值时修改成功")
        void shouldKeepOriginalValuesWhenAllInputsEmpty() {
            String input = "3\n1\n\n\n\n\n\n0\n";
            provideInput(input);
            ExpenseResponse original = createSampleResponse(1L);
            when(expenseService.findById(1L)).thenReturn(original);
            when(expenseService.update(eq(1L), any())).thenReturn(original);

            consoleRunner.run();

            String output = getOutput();
            assertThat(output).contains("修改成功");
            verify(expenseService).update(eq(1L), any());
        }
    }

    @Nested
    @DisplayName("删除记录")
    class DeleteExpenseTests {

        @Test
        @DisplayName("输入y确认删除成功")
        void shouldDeleteWhenConfirmedWithY() {
            String input = "4\n1\ny\n0\n";
            provideInput(input);
            when(expenseService.findById(1L)).thenReturn(createSampleResponse(1L));

            consoleRunner.run();

            String output = getOutput();
            assertThat(output).contains("删除成功");
            verify(expenseService).delete(1L);
        }

        @Test
        @DisplayName("输入N取消删除")
        void shouldCancelDeleteWhenNotConfirmed() {
            String input = "4\n1\nn\n0\n";
            provideInput(input);
            when(expenseService.findById(1L)).thenReturn(createSampleResponse(1L));

            consoleRunner.run();

            String output = getOutput();
            assertThat(output).contains("已取消删除");
            verify(expenseService, never()).delete(1L);
        }

        @Test
        @DisplayName("直接回车视为取消删除")
        void shouldCancelDeleteWhenInputIsEmpty() {
            String input = "4\n1\n\n0\n";
            provideInput(input);
            when(expenseService.findById(1L)).thenReturn(createSampleResponse(1L));

            consoleRunner.run();

            String output = getOutput();
            assertThat(output).contains("已取消删除");
            verify(expenseService, never()).delete(1L);
        }
    }

    @Nested
    @DisplayName("搜索记录")
    class SearchExpensesTests {

        @Test
        @DisplayName("按关键词搜索显示结果数量")
        void shouldSearchByKeyword() {
            String input = "5\n午餐\nn\n0\n";
            provideInput(input);
            when(expenseService.findAll(any())).thenReturn(Collections.singletonList(createSampleResponse(1L)));

            consoleRunner.run();

            String output = getOutput();
            assertThat(output).contains("搜索结果: 1 条记录");
        }

        @Test
        @DisplayName("关键词为空且不筛选类型时显示全部结果")
        void shouldShowAllWhenNoSearchCriteria() {
            String input = "5\n\nn\n0\n";
            provideInput(input);
            when(expenseService.findAll(any())).thenReturn(Collections.emptyList());

            consoleRunner.run();

            String output = getOutput();
            assertThat(output).contains("搜索结果: 0 条记录");
        }
    }
}
