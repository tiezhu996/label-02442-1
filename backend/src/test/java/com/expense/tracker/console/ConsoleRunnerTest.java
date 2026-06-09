package com.expense.tracker.console;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.expense.tracker.dto.ExpenseResponse;
import com.expense.tracker.exception.ResourceNotFoundException;
import com.expense.tracker.model.Expense;
import com.expense.tracker.service.ExpenseService;
import com.expense.tracker.util.ExpenseTestData;

@DisplayName("控制台测试 - ConsoleRunner")
@ExtendWith(MockitoExtension.class)
class ConsoleRunnerTest {

    @Mock
    private ExpenseService expenseService;

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    private final java.io.InputStream originalIn = System.in;

    @InjectMocks
    private ConsoleRunner consoleRunner;

    @BeforeEach
    void setUp() {
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
        System.setIn(originalIn);
    }

    private void provideInput(String input) {
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        consoleRunner = new ConsoleRunner(expenseService);
    }

    private String getOutput() {
        return outContent.toString();
    }

    @Test
    @DisplayName("查看所有记录 - 有记录时显示表格和统计")
    void should_display_expense_table_when_list_expenses() throws Exception {
        Expense expense1 = ExpenseTestData.createFoodExpense(1L);
        Expense expense2 = ExpenseTestData.createTransportExpense(2L);
        List<ExpenseResponse> responses = List.of(
                ExpenseResponse.fromEntity(expense1),
                ExpenseResponse.fromEntity(expense2)
        );
        when(expenseService.findAll(null)).thenReturn(responses);

        provideInput("2\n0\n");
        consoleRunner.run();

        String output = getOutput();
        assertThat(output).contains("所有开销记录");
        assertThat(output).contains("午餐");
        assertThat(output).contains("地铁");
        assertThat(output).contains("共 2 条记录");
        assertThat(output).contains("总金额");
        verify(expenseService).findAll(null);
    }

    @Test
    @DisplayName("查看所有记录 - 无记录时显示暂无记录")
    void should_display_empty_message_when_no_expenses() throws Exception {
        when(expenseService.findAll(null)).thenReturn(Collections.emptyList());

        provideInput("2\n0\n");
        consoleRunner.run();

        String output = getOutput();
        assertThat(output).contains("所有开销记录");
        assertThat(output).contains("📭 暂无记录");
        verify(expenseService).findAll(null);
    }

    @Test
    @DisplayName("新增开销 - 成功新增并显示ID")
    void should_create_expense_successfully() throws Exception {
        Expense savedExpense = ExpenseTestData.createFoodExpense(1L);
        ExpenseResponse response = ExpenseResponse.fromEntity(savedExpense);
        when(expenseService.create(any())).thenReturn(response);

        String input = "1\n" +
                "2024-01-15 12:30:00\n" +
                "35.50\n" +
                "午餐\n" +
                "1\n" +
                "\n" +
                "0\n";
        provideInput(input);
        consoleRunner.run();

        String output = getOutput();
        assertThat(output).contains("新增开销");
        assertThat(output).contains("✅ 新增成功");
        assertThat(output).contains("记录ID: 1");
        verify(expenseService).create(any());
    }

    @Test
    @DisplayName("新增开销 - 时间格式错误时提示")
    void should_display_error_when_invalid_time_format() throws Exception {
        String input = "1\n" +
                "invalid-time\n" +
                "0\n";
        provideInput(input);
        consoleRunner.run();

        String output = getOutput();
        assertThat(output).contains("❌ 时间格式错误");
    }

    @Test
    @DisplayName("新增开销 - 金额格式错误时提示")
    void should_display_error_when_invalid_amount_format() throws Exception {
        String input = "1\n" +
                "2024-01-15 12:30:00\n" +
                "not-a-number\n" +
                "0\n";
        provideInput(input);
        consoleRunner.run();

        String output = getOutput();
        assertThat(output).contains("❌ 金额格式错误");
    }

    @Test
    @DisplayName("新增开销 - 使用当前时间（直接回车）")
    void should_use_current_time_when_press_enter() throws Exception {
        Expense savedExpense = ExpenseTestData.createFoodExpense(1L);
        ExpenseResponse response = ExpenseResponse.fromEntity(savedExpense);
        when(expenseService.create(any())).thenReturn(response);

        String input = "1\n" +
                "\n" +
                "50.00\n" +
                "测试\n" +
                "1\n" +
                "\n" +
                "0\n";
        provideInput(input);
        consoleRunner.run();

        String output = getOutput();
        assertThat(output).contains("使用当前时间");
        assertThat(output).contains("✅ 新增成功");
        verify(expenseService).create(any());
    }

    @Test
    @DisplayName("修改记录 - 成功修改记录")
    void should_update_expense_successfully() throws Exception {
        Expense original = ExpenseTestData.createFoodExpense(1L);
        ExpenseResponse originalResponse = ExpenseResponse.fromEntity(original);
        Expense updated = ExpenseTestData.createFoodExpense(1L);
        updated.setPurpose("晚餐");
        updated.setAmount(new BigDecimal("68.00"));
        ExpenseResponse updatedResponse = ExpenseResponse.fromEntity(updated);

        when(expenseService.findById(1L)).thenReturn(originalResponse);
        when(expenseService.update(eq(1L), any())).thenReturn(updatedResponse);

        String input = "3\n" +
                "1\n" +
                "\n" +
                "68.00\n" +
                "晚餐\n" +
                "n\n" +
                "\n" +
                "0\n";
        provideInput(input);
        consoleRunner.run();

        String output = getOutput();
        assertThat(output).contains("修改记录");
        assertThat(output).contains("✅ 修改成功");
        verify(expenseService).findById(1L);
        verify(expenseService).update(eq(1L), any());
    }

    @Test
    @DisplayName("修改记录 - ID格式错误时提示")
    void should_display_error_when_update_with_invalid_id() throws Exception {
        String input = "3\n" +
                "not-a-number\n" +
                "0\n";
        provideInput(input);
        consoleRunner.run();

        String output = getOutput();
        assertThat(output).contains("❌ ID格式错误");
    }

    @Test
    @DisplayName("修改记录 - 记录不存在时提示")
    void should_display_error_when_update_non_existing_expense() throws Exception {
        when(expenseService.findById(999L))
                .thenThrow(new ResourceNotFoundException("开销记录不存在: 999"));

        String input = "3\n" +
                "999\n" +
                "0\n";
        provideInput(input);
        consoleRunner.run();

        String output = getOutput();
        assertThat(output).contains("❌ 修改失败");
        assertThat(output).contains("开销记录不存在");
    }

    @Test
    @DisplayName("删除记录 - 确认后成功删除")
    void should_delete_expense_when_confirmed() throws Exception {
        Expense expense = ExpenseTestData.createFoodExpense(1L);
        ExpenseResponse response = ExpenseResponse.fromEntity(expense);
        when(expenseService.findById(1L)).thenReturn(response);

        String input = "4\n" +
                "1\n" +
                "y\n" +
                "0\n";
        provideInput(input);
        consoleRunner.run();

        String output = getOutput();
        assertThat(output).contains("删除记录");
        assertThat(output).contains("即将删除");
        assertThat(output).contains("✅ 删除成功");
        verify(expenseService).findById(1L);
        verify(expenseService).delete(1L);
    }

    @Test
    @DisplayName("删除记录 - 取消时不删除")
    void should_not_delete_when_cancelled() throws Exception {
        Expense expense = ExpenseTestData.createFoodExpense(1L);
        ExpenseResponse response = ExpenseResponse.fromEntity(expense);
        when(expenseService.findById(1L)).thenReturn(response);

        String input = "4\n" +
                "1\n" +
                "n\n" +
                "0\n";
        provideInput(input);
        consoleRunner.run();

        String output = getOutput();
        assertThat(output).contains("已取消删除");
        verify(expenseService).findById(1L);
        verify(expenseService, org.mockito.Mockito.never()).delete(1L);
    }

    @Test
    @DisplayName("删除记录 - ID格式错误时提示")
    void should_display_error_when_delete_with_invalid_id() throws Exception {
        String input = "4\n" +
                "not-a-number\n" +
                "0\n";
        provideInput(input);
        consoleRunner.run();

        String output = getOutput();
        assertThat(output).contains("❌ ID格式错误");
    }

    @Test
    @DisplayName("搜索记录 - 按关键词搜索")
    void should_search_expenses_by_keyword() throws Exception {
        Expense expense = ExpenseTestData.createFoodExpense(1L);
        ExpenseResponse response = ExpenseResponse.fromEntity(expense);
        when(expenseService.findAll(any())).thenReturn(List.of(response));

        String input = "5\n" +
                "午\n" +
                "n\n" +
                "0\n";
        provideInput(input);
        consoleRunner.run();

        String output = getOutput();
        assertThat(output).contains("搜索记录");
        assertThat(output).contains("搜索结果");
        assertThat(output).contains("1 条记录");
        verify(expenseService).findAll(any());
    }

    @Test
    @DisplayName("搜索记录 - 按类型筛选")
    void should_search_expenses_by_type() throws Exception {
        Expense expense = ExpenseTestData.createFoodExpense(1L);
        ExpenseResponse response = ExpenseResponse.fromEntity(expense);
        when(expenseService.findAll(any())).thenReturn(List.of(response));

        String input = "5\n" +
                "\n" +
                "y\n" +
                "1\n" +
                "0\n";
        provideInput(input);
        consoleRunner.run();

        String output = getOutput();
        assertThat(output).contains("搜索记录");
        assertThat(output).contains("搜索结果");
        verify(expenseService).findAll(any());
    }

    @Test
    @DisplayName("无效选项 - 显示无效提示")
    void should_display_invalid_option_when_wrong_input() throws Exception {
        String input = "99\n0\n";
        provideInput(input);
        consoleRunner.run();

        String output = getOutput();
        assertThat(output).contains("⚠️  无效选项");
    }

    @Test
    @DisplayName("退出系统 - 显示再见信息")
    void should_display_goodbye_when_exit() throws Exception {
        provideInput("0\n");
        consoleRunner.run();

        String output = getOutput();
        assertThat(output).contains("感谢使用日常开销记录系统");
        assertThat(output).contains("再见");
    }

    @Test
    @DisplayName("主菜单 - 显示所有选项")
    void should_display_main_menu() throws Exception {
        provideInput("0\n");
        consoleRunner.run();

        String output = getOutput();
        assertThat(output).contains("主菜单");
        assertThat(output).contains("1. 新增开销");
        assertThat(output).contains("2. 查看所有记录");
        assertThat(output).contains("3. 修改记录");
        assertThat(output).contains("4. 删除记录");
        assertThat(output).contains("5. 搜索记录");
        assertThat(output).contains("0. 退出系统");
    }

    @Test
    @DisplayName("欢迎信息 - 启动时显示")
    void should_display_welcome_message() throws Exception {
        provideInput("0\n");
        consoleRunner.run();

        String output = getOutput();
        assertThat(output).contains("日常开销记录系统");
        assertThat(output).contains("控制台版");
    }

    @Test
    @DisplayName("选择消费类型 - 有效选项返回正确类型")
    void should_return_correct_type_when_select_valid_option() throws Exception {
        Expense savedExpense = ExpenseTestData.createTransportExpense(1L);
        ExpenseResponse response = ExpenseResponse.fromEntity(savedExpense);
        when(expenseService.create(any())).thenReturn(response);

        String input = "1\n" +
                "\n" +
                "15.00\n" +
                "地铁\n" +
                "2\n" +
                "\n" +
                "0\n";
        provideInput(input);
        consoleRunner.run();

        String output = getOutput();
        assertThat(output).contains("✅ 新增成功");
        verify(expenseService).create(any());
    }

    @Test
    @DisplayName("选择消费类型 - 无效选项时重新提示")
    void should_retry_when_select_invalid_type() throws Exception {
        Expense savedExpense = ExpenseTestData.createFoodExpense(1L);
        ExpenseResponse response = ExpenseResponse.fromEntity(savedExpense);
        when(expenseService.create(any())).thenReturn(response);

        String input = "1\n" +
                "\n" +
                "35.50\n" +
                "午餐\n" +
                "99\n" +
                "1\n" +
                "\n" +
                "0\n";
        provideInput(input);
        consoleRunner.run();

        String output = getOutput();
        assertThat(output).contains("⚠️ 无效选项");
        assertThat(output).contains("✅ 新增成功");
    }
}
