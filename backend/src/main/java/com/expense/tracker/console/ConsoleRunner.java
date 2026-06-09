package com.expense.tracker.console;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.expense.tracker.dto.ExpenseQuery;
import com.expense.tracker.dto.ExpenseRequest;
import com.expense.tracker.dto.ExpenseResponse;
import com.expense.tracker.model.ExpenseType;
import com.expense.tracker.service.ExpenseService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 控制台交互运行器
 * 提供命令行界面进行开销记录的增删改查操作
 */
@Slf4j
@Component
@Profile("console")
@RequiredArgsConstructor
public class ConsoleRunner implements CommandLineRunner {

    private final ExpenseService expenseService;
    private final Scanner scanner = new Scanner(System.in);
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void run(String... args) {
        printWelcome();
        
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1" -> addExpense();
                case "2" -> listExpenses();
                case "3" -> updateExpense();
                case "4" -> deleteExpense();
                case "5" -> searchExpenses();
                case "0" -> {
                    running = false;
                    printGoodbye();
                }
                default -> System.out.println("\n⚠️  无效选项，请重新输入\n");
            }
        }
        
        scanner.close();
    }

    private void printWelcome() {
        System.out.println();
        System.out.println("╔════════════════════════════════════════════════════════╗");
        System.out.println("║                                                        ║");
        System.out.println("║           📝 日常开销记录系统 - 控制台版               ║");
        System.out.println("║                                                        ║");
        System.out.println("╚════════════════════════════════════════════════════════╝");
        System.out.println();
    }

    private void printMenu() {
        System.out.println("┌────────────────────────────────────┐");
        System.out.println("│           主菜单                   │");
        System.out.println("├────────────────────────────────────┤");
        System.out.println("│  1. 新增开销                       │");
        System.out.println("│  2. 查看所有记录                   │");
        System.out.println("│  3. 修改记录                       │");
        System.out.println("│  4. 删除记录                       │");
        System.out.println("│  5. 搜索记录                       │");
        System.out.println("│  0. 退出系统                       │");
        System.out.println("└────────────────────────────────────┘");
        System.out.print("请输入选项: ");
    }

    private void printGoodbye() {
        System.out.println();
        System.out.println("════════════════════════════════════════");
        System.out.println("  感谢使用日常开销记录系统，再见！");
        System.out.println("════════════════════════════════════════");
        System.out.println();
    }

    /**
     * 新增开销
     */
    private void addExpense() {
        System.out.println("\n══════ 新增开销 ══════\n");
        
        try {
            ExpenseRequest request = new ExpenseRequest();
            
            // 输入时间
            System.out.print("消费时间 (格式: yyyy-MM-dd HH:mm:ss，直接回车使用当前时间): ");
            String timeInput = scanner.nextLine().trim();
            if (timeInput.isEmpty()) {
                request.setTime(LocalDateTime.now());
                System.out.println("  → 使用当前时间: " + request.getTime().format(dateFormatter));
            } else {
                request.setTime(LocalDateTime.parse(timeInput, dateFormatter));
            }
            
            // 输入金额
            System.out.print("消费金额 (元): ");
            request.setAmount(new BigDecimal(scanner.nextLine().trim()));
            
            // 输入用途
            System.out.print("消费用途: ");
            request.setPurpose(scanner.nextLine().trim());
            
            // 选择类型
            request.setType(selectType());
            
            // 输入备注
            System.out.print("备注 (可选，直接回车跳过): ");
            String remark = scanner.nextLine().trim();
            if (!remark.isEmpty()) {
                request.setRemark(remark);
            }
            
            // 保存
            ExpenseResponse response = expenseService.create(request);
            System.out.println("\n✅ 新增成功！记录ID: " + response.getId());
            printExpenseDetail(response);
            
        } catch (DateTimeParseException e) {
            System.out.println("\n❌ 时间格式错误，请使用 yyyy-MM-dd HH:mm:ss 格式");
        } catch (NumberFormatException e) {
            System.out.println("\n❌ 金额格式错误，请输入有效数字");
        } catch (Exception e) {
            System.out.println("\n❌ 新增失败: " + e.getMessage());
        }
        
        System.out.println();
    }

    /**
     * 查看所有记录
     */
    private void listExpenses() {
        System.out.println("\n══════ 所有开销记录 ══════\n");
        
        List<ExpenseResponse> expenses = expenseService.findAll(null);
        
        if (expenses.isEmpty()) {
            System.out.println("📭 暂无记录\n");
            return;
        }
        
        printExpenseTable(expenses);
        printStatistics(expenses);
    }

    /**
     * 修改记录
     */
    private void updateExpense() {
        System.out.println("\n══════ 修改记录 ══════\n");
        
        System.out.print("请输入要修改的记录ID: ");
        try {
            Long id = Long.parseLong(scanner.nextLine().trim());
            
            // 获取原记录
            ExpenseResponse original = expenseService.findById(id);
            System.out.println("\n当前记录:");
            printExpenseDetail(original);
            
            System.out.println("\n请输入新值 (直接回车保留原值):\n");
            
            ExpenseRequest request = new ExpenseRequest();
            
            // 时间
            System.out.print("消费时间 [" + original.getTime().format(dateFormatter) + "]: ");
            String timeInput = scanner.nextLine().trim();
            request.setTime(timeInput.isEmpty() ? original.getTime() : LocalDateTime.parse(timeInput, dateFormatter));
            
            // 金额
            System.out.print("消费金额 [" + original.getAmount() + "]: ");
            String amountInput = scanner.nextLine().trim();
            request.setAmount(amountInput.isEmpty() ? original.getAmount() : new BigDecimal(amountInput));
            
            // 用途
            System.out.print("消费用途 [" + original.getPurpose() + "]: ");
            String purposeInput = scanner.nextLine().trim();
            request.setPurpose(purposeInput.isEmpty() ? original.getPurpose() : purposeInput);
            
            // 类型
            System.out.print("是否修改类型？当前: " + original.getTypeIcon() + " " + original.getTypeName() + " (y/N): ");
            String changeType = scanner.nextLine().trim();
            if (changeType.equalsIgnoreCase("y")) {
                request.setType(selectType());
            } else {
                request.setType(original.getType());
            }
            
            // 备注
            System.out.print("备注 [" + (original.getRemark() == null ? "无" : original.getRemark()) + "]: ");
            String remarkInput = scanner.nextLine().trim();
            request.setRemark(remarkInput.isEmpty() ? original.getRemark() : remarkInput);
            
            // 保存
            ExpenseResponse updated = expenseService.update(id, request);
            System.out.println("\n✅ 修改成功！");
            printExpenseDetail(updated);
            
        } catch (NumberFormatException e) {
            System.out.println("\n❌ ID格式错误");
        } catch (Exception e) {
            System.out.println("\n❌ 修改失败: " + e.getMessage());
        }
        
        System.out.println();
    }

    /**
     * 删除记录
     */
    private void deleteExpense() {
        System.out.println("\n══════ 删除记录 ══════\n");
        
        System.out.print("请输入要删除的记录ID: ");
        try {
            Long id = Long.parseLong(scanner.nextLine().trim());
            
            // 获取并显示记录
            ExpenseResponse expense = expenseService.findById(id);
            System.out.println("\n即将删除:");
            printExpenseDetail(expense);
            
            System.out.print("\n确认删除？(y/N): ");
            String confirm = scanner.nextLine().trim();
            
            if (confirm.equalsIgnoreCase("y")) {
                expenseService.delete(id);
                System.out.println("\n✅ 删除成功！");
            } else {
                System.out.println("\n已取消删除");
            }
            
        } catch (NumberFormatException e) {
            System.out.println("\n❌ ID格式错误");
        } catch (Exception e) {
            System.out.println("\n❌ 删除失败: " + e.getMessage());
        }
        
        System.out.println();
    }

    /**
     * 搜索记录
     */
    private void searchExpenses() {
        System.out.println("\n══════ 搜索记录 ══════\n");
        
        ExpenseQuery query = new ExpenseQuery();
        
        System.out.print("关键词 (用途/备注，直接回车跳过): ");
        String keyword = scanner.nextLine().trim();
        if (!keyword.isEmpty()) {
            query.setKeyword(keyword);
        }
        
        System.out.print("是否按类型筛选？(y/N): ");
        String filterType = scanner.nextLine().trim();
        if (filterType.equalsIgnoreCase("y")) {
            query.setType(selectType());
        }
        
        List<ExpenseResponse> results = expenseService.findAll(query);
        
        System.out.println("\n搜索结果: " + results.size() + " 条记录\n");
        
        if (!results.isEmpty()) {
            printExpenseTable(results);
        }
    }

    /**
     * 选择消费类型
     */
    private ExpenseType selectType() {
        System.out.println("\n消费类型:");
        ExpenseType[] types = ExpenseType.values();
        for (int i = 0; i < types.length; i++) {
            System.out.printf("  %d. %s %s%n", i + 1, types[i].getIcon(), types[i].getDisplayName());
        }
        
        while (true) {
            System.out.print("请选择 (1-" + types.length + "): ");
            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());
                if (choice >= 1 && choice <= types.length) {
                    return types[choice - 1];
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("  ⚠️ 无效选项，请重新选择");
        }
    }

    /**
     * 打印开销详情
     */
    private void printExpenseDetail(ExpenseResponse expense) {
        System.out.println("┌─────────────────────────────────────────┐");
        System.out.printf("│ ID: %-35d │%n", expense.getId());
        System.out.printf("│ 时间: %-32s │%n", expense.getTime().format(dateFormatter));
        System.out.printf("│ 金额: ¥%-31.2f │%n", expense.getAmount());
        System.out.printf("│ 用途: %-33s │%n", truncate(expense.getPurpose(), 16));
        System.out.printf("│ 类型: %s %-30s │%n", expense.getTypeIcon(), expense.getTypeName());
        System.out.printf("│ 备注: %-33s │%n", expense.getRemark() == null ? "-" : truncate(expense.getRemark(), 16));
        System.out.println("└─────────────────────────────────────────┘");
    }

    /**
     * 打印开销列表表格
     */
    private void printExpenseTable(List<ExpenseResponse> expenses) {
        System.out.println("┌──────┬─────────────────────┬────────────┬────────────────┬──────────┐");
        System.out.println("│  ID  │        时间         │    金额    │      用途      │   类型   │");
        System.out.println("├──────┼─────────────────────┼────────────┼────────────────┼──────────┤");
        
        for (ExpenseResponse e : expenses) {
            System.out.printf("│ %4d │ %s │ ¥%8.2f │ %-14s │ %s %-5s │%n",
                    e.getId(),
                    e.getTime().format(dateFormatter),
                    e.getAmount(),
                    truncate(e.getPurpose(), 7),
                    e.getTypeIcon(),
                    truncate(e.getTypeName(), 2));
        }
        
        System.out.println("└──────┴─────────────────────┴────────────┴────────────────┴──────────┘");
        System.out.println();
    }

    /**
     * 打印统计信息
     */
    private void printStatistics(List<ExpenseResponse> expenses) {
        BigDecimal total = expenses.stream()
                .map(ExpenseResponse::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        System.out.printf("📊 共 %d 条记录，总金额: ¥%.2f%n%n", expenses.size(), total);
    }

    /**
     * 截断字符串
     */
    private String truncate(String str, int maxChars) {
        if (str == null) return "-";
        // 中文字符占2个字符宽度
        int width = 0;
        StringBuilder sb = new StringBuilder();
        for (char c : str.toCharArray()) {
            int charWidth = (c > 127) ? 2 : 1;
            if (width + charWidth > maxChars * 2) {
                sb.append("..");
                break;
            }
            sb.append(c);
            width += charWidth;
        }
        // 右侧补空格
        while (width < maxChars * 2) {
            sb.append(' ');
            width++;
        }
        return sb.toString();
    }
}
