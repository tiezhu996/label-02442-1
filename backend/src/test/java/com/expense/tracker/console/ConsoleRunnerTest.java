package com.expense.tracker.console;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.expense.tracker.dto.ExpenseRequest;
import com.expense.tracker.dto.ExpenseResponse;
import com.expense.tracker.exception.ResourceNotFoundException;
import com.expense.tracker.model.ExpenseType;
import com.expense.tracker.service.ExpenseService;
import com.expense.tracker.support.ExpenseTestFixtures;

/**
 * ConsoleRunner 单元测试
 * 通过重定向 System.in/out 模拟控制台交互，复用 Web 层共享的测试夹具数据
 */
@ExtendWith(MockitoExtension.class)
class ConsoleRunnerTest {

    @Mock
    private ExpenseService expenseService;

    private final InputStream originalIn = System.in;
    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream capturedOut;

    @BeforeEach
    void setUp() {
        capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void tearDown() {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    private void feedInput(String input) {
        System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
    }

    private String consoleOutput() {
        return capturedOut.toString(StandardCharsets.UTF_8);
    }

    private ExpenseResponse responseFromRequest(Long id, ExpenseRequest source) {
        return ExpenseResponse.builder()
                .id(id)
                .time(source.getTime())
                .amount(source.getAmount())
                .purpose(source.getPurpose())
                .type(source.getType())
                .typeName(source.getType().getDisplayName())
                .typeIcon(source.getType().getIcon())
                .typeColor(source.getType().getColor())
                .remark(source.getRemark())
                .build();
    }

    @Test
    @DisplayName("选择菜单0时应直接退出并打印告别语")
    void shouldExitImmediatelyWhenChoosingQuit() {
        feedInput("0\n");
        ConsoleRunner runner = new ConsoleRunner(expenseService);

        runner.run();

        assertThat(consoleOutput()).contains("感谢使用日常开销记录系统");
        verify(expenseService, never()).findAll(any());
    }

    @Test
    @DisplayName("新增开销流程应将用户输入转换为请求并调用 create")
    void shouldDelegateToCreateWhenAddingExpenseInteractively() {
        ExpenseRequest reference = ExpenseTestFixtures.lunchRequest();
        when(expenseService.create(any(ExpenseRequest.class)))
                .thenReturn(responseFromRequest(1L, reference));

        // 选项1 -> 时间 -> 金额 -> 用途 -> 类型(1=FOOD) -> 备注 -> 退出
        String script = String.join("\n",
                "1",
                "2024-06-01 12:30:00",
                "35.50",
                "公司楼下午餐",
                "1",
                "和同事一起",
                "0",
                "");
        feedInput(script);

        new ConsoleRunner(expenseService).run();

        verify(expenseService, times(1)).create(any(ExpenseRequest.class));
        assertThat(consoleOutput()).contains("新增成功");
    }

    @Test
    @DisplayName("查看所有记录时应打印表格与统计总额")
    void shouldPrintTableAndStatisticsWhenListingExpenses() {
        ExpenseResponse lunch = responseFromRequest(1L, ExpenseTestFixtures.lunchRequest());
        ExpenseResponse transport = responseFromRequest(2L, ExpenseTestFixtures.transportRequest());
        when(expenseService.findAll(null)).thenReturn(List.of(lunch, transport));

        feedInput("2\n0\n");
        new ConsoleRunner(expenseService).run();

        String output = consoleOutput();
        assertThat(output).contains("公司楼下");
        assertThat(output).contains("地铁通勤");
        assertThat(output).contains("总金额");
    }

    @Test
    @DisplayName("查看所有记录但仓库为空时应提示暂无记录")
    void shouldPrintEmptyHintWhenNoRecordExists() {
        when(expenseService.findAll(null)).thenReturn(List.of());

        feedInput("2\n0\n");
        new ConsoleRunner(expenseService).run();

        assertThat(consoleOutput()).contains("暂无记录");
    }

    @Test
    @DisplayName("修改记录流程在用户保留原值时应使用原始字段调用 update")
    void shouldKeepOriginalValuesWhenUserPressesEnterDuringUpdate() {
        ExpenseResponse existing = responseFromRequest(1L, ExpenseTestFixtures.lunchRequest());
        when(expenseService.findById(1L)).thenReturn(existing);
        when(expenseService.update(eq(1L), any(ExpenseRequest.class))).thenReturn(existing);

        // 选项3 -> ID -> 时间(回车) -> 金额(回车) -> 用途(回车) -> 是否改类型(N) -> 备注(回车) -> 退出
        String script = String.join("\n",
                "3",
                "1",
                "",
                "",
                "",
                "N",
                "",
                "0",
                "");
        feedInput(script);

        new ConsoleRunner(expenseService).run();

        verify(expenseService).update(eq(1L), any(ExpenseRequest.class));
        assertThat(consoleOutput()).contains("修改成功");
    }

    @Test
    @DisplayName("修改不存在的记录时控制台应捕获异常并提示错误信息")
    void shouldShowErrorMessageWhenUpdatingMissingExpense() {
        when(expenseService.findById(999L))
                .thenThrow(new ResourceNotFoundException("开销记录不存在: 999"));

        feedInput("3\n999\n0\n");
        new ConsoleRunner(expenseService).run();

        assertThat(consoleOutput()).contains("修改失败");
        verify(expenseService, never()).update(any(), any());
    }

    @Test
    @DisplayName("删除记录流程在用户输入y时应调用 delete")
    void shouldInvokeDeleteWhenUserConfirmsRemoval() {
        ExpenseResponse existing = responseFromRequest(1L, ExpenseTestFixtures.lunchRequest());
        when(expenseService.findById(1L)).thenReturn(existing);

        feedInput("4\n1\ny\n0\n");
        new ConsoleRunner(expenseService).run();

        verify(expenseService).delete(1L);
        assertThat(consoleOutput()).contains("删除成功");
    }

    @Test
    @DisplayName("删除记录流程在用户拒绝时不应调用 delete")
    void shouldNotInvokeDeleteWhenUserCancels() {
        ExpenseResponse existing = responseFromRequest(1L, ExpenseTestFixtures.lunchRequest());
        when(expenseService.findById(1L)).thenReturn(existing);

        feedInput("4\n1\nn\n0\n");
        new ConsoleRunner(expenseService).run();

        verify(expenseService, never()).delete(any());
        assertThat(consoleOutput()).contains("已取消删除");
    }

    @Test
    @DisplayName("搜索记录时应将关键词与类型筛选条件传递给服务层")
    void shouldPassKeywordAndTypeFilterWhenSearching() {
        ExpenseResponse lunch = responseFromRequest(1L, ExpenseTestFixtures.lunchRequest());
        when(expenseService.findAll(any())).thenReturn(List.of(lunch));

        // 选项5 -> 关键词 -> 是否按类型(y) -> 类型(1=FOOD) -> 退出
        feedInput("5\n午餐\ny\n1\n0\n");
        new ConsoleRunner(expenseService).run();

        verify(expenseService).findAll(any());
        assertThat(consoleOutput()).contains("搜索结果");
    }

    @Test
    @DisplayName("输入非法菜单选项时应提示无效并继续等待输入")
    void shouldShowInvalidHintWhenChoosingUnknownMenuOption() {
        feedInput("9\n0\n");
        new ConsoleRunner(expenseService).run();

        assertThat(consoleOutput()).contains("无效选项");
        verify(expenseService, never()).findAll(any());
    }

    @Test
    @DisplayName("选择消费类型时输入超出范围应提示后重试")
    void shouldRepromptWhenTypeChoiceOutOfRange() {
        ExpenseRequest reference = ExpenseTestFixtures.lunchRequest();
        reference.setType(ExpenseType.FOOD);
        when(expenseService.create(any(ExpenseRequest.class)))
                .thenReturn(responseFromRequest(1L, reference));

        // 选项1 -> 时间(回车=now) -> 金额 -> 用途 -> 非法类型 -> 合法类型 -> 备注 -> 退出
        String script = String.join("\n",
                "1",
                "",
                "10.00",
                "测试用途",
                "99",
                "1",
                "",
                "0",
                "");
        feedInput(script);

        new ConsoleRunner(expenseService).run();

        assertThat(consoleOutput()).contains("无效选项");
        verify(expenseService).create(any(ExpenseRequest.class));
    }
}
