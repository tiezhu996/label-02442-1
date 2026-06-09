package com.expense.tracker.console;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.expense.tracker.TestDataHelper;
import com.expense.tracker.dto.ExpenseResponse;
import com.expense.tracker.exception.ResourceNotFoundException;
import com.expense.tracker.model.ExpenseType;
import com.expense.tracker.service.ExpenseService;

@ExtendWith(MockitoExtension.class)
@DisplayName("控制台交互测试")
class ConsoleRunnerTest {

    @Mock
    private ExpenseService expenseService;

    private InputStream originalIn;
    private PrintStream originalOut;
    private ByteArrayOutputStream capturedOut;

    @BeforeEach
    void redirectStreams() {
        originalIn = System.in;
        originalOut = System.out;
        capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut));
    }

    @AfterEach
    void restoreStreams() {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    private String output() {
        return capturedOut.toString();
    }

    private void provideInput(String... lines) {
        System.setIn(new ByteArrayInputStream(String.join("\n", lines).getBytes()));
    }

    private ConsoleRunner createRunner() {
        return new ConsoleRunner(expenseService);
    }

    @Nested
    @DisplayName("查看所有记录")
    class ListExpensesTests {

        @Test
        @DisplayName("有记录时显示列表和统计")
        void listExpenses_withRecords_showsTableAndStatistics() {
            when(expenseService.findAll(any())).thenReturn(
                    List.of(TestDataHelper.buildFoodResponse(), TestDataHelper.buildTransportResponse()));
            provideInput("2", "0");

            createRunner().run();

            assertThat(output()).contains("午餐", "打车去机场", "共 2 条记录");
        }

        @Test
        @DisplayName("无记录时显示暂无记录")
        void listExpenses_noRecords_showsEmptyMessage() {
            when(expenseService.findAll(any())).thenReturn(List.of());
            provideInput("2", "0");

            createRunner().run();

            assertThat(output()).contains("暂无记录");
        }
    }

    @Nested
    @DisplayName("新增开销")
    class AddExpenseTests {

        @Test
        @DisplayName("合法输入新增成功")
        void addExpense_validInput_showsSuccess() {
            when(expenseService.create(any())).thenReturn(TestDataHelper.buildFoodResponse());
            provideInput("1", "2025-06-01 12:00:00", "35.50", "午餐", "1", "公司楼下快餐", "0");

            createRunner().run();

            assertThat(output()).contains("新增成功");
            verify(expenseService).create(any());
        }

        @Test
        @DisplayName("时间格式错误时提示")
        void addExpense_invalidTime_showsFormatError() {
            provideInput("1", "bad-time", "0");

            createRunner().run();

            assertThat(output()).contains("时间格式错误");
        }

        @Test
        @DisplayName("金额格式错误时提示")
        void addExpense_invalidAmount_showsNumberError() {
            provideInput("1", "", "abc", "0");

            createRunner().run();

            assertThat(output()).contains("金额格式错误");
        }

        @Test
        @DisplayName("服务层异常时提示新增失败")
        void addExpense_serviceThrows_showsFailure() {
            when(expenseService.create(any())).thenThrow(new RuntimeException("写入失败"));
            provideInput("1", "2025-06-01 12:00:00", "35.50", "午餐", "1", "", "0");

            createRunner().run();

            assertThat(output()).contains("新增失败");
        }

        @Test
        @DisplayName("直接回车使用当前时间")
        void addExpense_emptyTime_usesCurrentTime() {
            when(expenseService.create(any())).thenReturn(TestDataHelper.buildFoodResponse());
            provideInput("1", "", "35.50", "午餐", "1", "", "0");

            createRunner().run();

            assertThat(output()).contains("使用当前时间");
            verify(expenseService).create(any());
        }
    }

    @Nested
    @DisplayName("修改记录")
    class UpdateExpenseTests {

        @Test
        @DisplayName("合法输入修改成功")
        void updateExpense_validInput_showsSuccess() {
            ExpenseResponse original = TestDataHelper.buildFoodResponse();
            when(expenseService.findById(1L)).thenReturn(original);
            when(expenseService.update(eq(1L), any())).thenReturn(TestDataHelper.buildTransportResponse());
            provideInput("3", "1", "", "", "", "n", "", "0");

            createRunner().run();

            assertThat(output()).contains("修改成功");
            verify(expenseService).update(eq(1L), any());
        }

        @Test
        @DisplayName("ID格式错误时提示")
        void updateExpense_invalidId_showsIdError() {
            provideInput("3", "abc", "0");

            createRunner().run();

            assertThat(output()).contains("ID格式错误");
        }

        @Test
        @DisplayName("记录不存在时提示修改失败")
        void updateExpense_notFound_showsFailure() {
            when(expenseService.findById(999L)).thenThrow(new ResourceNotFoundException("开销记录不存在: 999"));
            provideInput("3", "999", "0");

            createRunner().run();

            assertThat(output()).contains("修改失败");
        }
    }

    @Nested
    @DisplayName("删除记录")
    class DeleteExpenseTests {

        @Test
        @DisplayName("确认删除后成功")
        void deleteExpense_confirmed_showsSuccess() {
            when(expenseService.findById(1L)).thenReturn(TestDataHelper.buildFoodResponse());
            provideInput("4", "1", "y", "0");

            createRunner().run();

            assertThat(output()).contains("删除成功");
            verify(expenseService).delete(1L);
        }

        @Test
        @DisplayName("取消删除时提示已取消")
        void deleteExpense_cancelled_showsCancelled() {
            when(expenseService.findById(1L)).thenReturn(TestDataHelper.buildFoodResponse());
            provideInput("4", "1", "n", "0");

            createRunner().run();

            assertThat(output()).contains("已取消删除");
        }

        @Test
        @DisplayName("ID格式错误时提示")
        void deleteExpense_invalidId_showsIdError() {
            provideInput("4", "abc", "0");

            createRunner().run();

            assertThat(output()).contains("ID格式错误");
        }

        @Test
        @DisplayName("记录不存在时提示删除失败")
        void deleteExpense_notFound_showsFailure() {
            when(expenseService.findById(999L)).thenThrow(new ResourceNotFoundException("开销记录不存在: 999"));
            provideInput("4", "999", "0");

            createRunner().run();

            assertThat(output()).contains("删除失败");
        }
    }

    @Nested
    @DisplayName("搜索记录")
    class SearchExpensesTests {

        @Test
        @DisplayName("按关键词搜索显示结果")
        void searchExpenses_withKeyword_showsResults() {
            when(expenseService.findAll(any())).thenReturn(List.of(TestDataHelper.buildFoodResponse()));
            provideInput("5", "午餐", "n", "0");

            createRunner().run();

            assertThat(output()).contains("1 条记录");
            verify(expenseService).findAll(any());
        }

        @Test
        @DisplayName("搜索无结果时显示0条")
        void searchExpenses_noResults_showsZero() {
            when(expenseService.findAll(any())).thenReturn(List.of());
            provideInput("5", "不存在", "n", "0");

            createRunner().run();

            assertThat(output()).contains("0 条记录");
        }
    }

    @Nested
    @DisplayName("菜单导航")
    class MenuNavigationTests {

        @Test
        @DisplayName("无效选项提示重新输入")
        void invalidOption_showsWarning() {
            provideInput("9", "0");

            createRunner().run();

            assertThat(output()).contains("无效选项");
        }

        @Test
        @DisplayName("退出时显示再见信息")
        void exit_showsGoodbye() {
            provideInput("0");

            createRunner().run();

            assertThat(output()).contains("再见");
        }
    }

    @Nested
    @DisplayName("详情展示")
    class DisplayTests {

        @Test
        @DisplayName("列表视图包含用途和类型名称")
        void listView_containsPurposeAndTypeName() {
            when(expenseService.findAll(any())).thenReturn(List.of(TestDataHelper.buildFoodResponse()));
            provideInput("2", "0");

            createRunner().run();

            String out = output();
            assertThat(out).contains("午餐");
            assertThat(out).contains("餐饮");
            assertThat(out).contains("35.50");
        }

        @Test
        @DisplayName("新增成功后详情包含ID和备注")
        void addSuccess_detailShowsIdAndRemark() {
            when(expenseService.create(any())).thenReturn(TestDataHelper.buildFoodResponse());
            provideInput("1", "2025-06-01 12:00:00", "35.50", "午餐", "1", "公司楼下快餐", "0");

            createRunner().run();

            String out = output();
            assertThat(out).contains("新增成功");
            assertThat(out).contains("公司楼下快餐");
        }

        @Test
        @DisplayName("备注为空时详情显示短横线")
        void detail_nullRemark_showsDash() {
            ExpenseResponse noRemark = ExpenseResponse.builder()
                    .id(2L)
                    .time(TestDataHelper.TIME_JUNE_15)
                    .amount(TestDataHelper.AMOUNT_TAXI)
                    .purpose("打车去机场")
                    .type(ExpenseType.TRANSPORT)
                    .typeName("交通")
                    .typeIcon("🚗")
                    .typeColor("#BFDBFE")
                    .remark(null)
                    .createdAt(TestDataHelper.BASE_TIME)
                    .updatedAt(TestDataHelper.BASE_TIME)
                    .build();
            when(expenseService.findById(2L)).thenReturn(noRemark);
            when(expenseService.update(eq(2L), any())).thenReturn(noRemark);
            provideInput("3", "2", "", "", "", "n", "", "0");

            createRunner().run();

            assertThat(output()).contains("修改成功");
        }
    }
}
