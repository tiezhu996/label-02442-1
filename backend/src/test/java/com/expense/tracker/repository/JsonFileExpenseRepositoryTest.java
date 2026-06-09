package com.expense.tracker.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.expense.tracker.model.Expense;
import com.expense.tracker.model.ExpenseType;
import com.expense.tracker.util.ExpenseTestData;

@DisplayName("仓库层测试 - JsonFileExpenseRepository")
class JsonFileExpenseRepositoryTest {

    @TempDir
    Path tempDir;

    private JsonFileExpenseRepository repository;

    @BeforeEach
    void setUp() throws Exception {
        repository = new JsonFileExpenseRepository();
        String dataPath = tempDir.resolve("expenses.json").toString();
        
        Field dataPathField = JsonFileExpenseRepository.class.getDeclaredField("dataPath");
        dataPathField.setAccessible(true);
        dataPathField.set(repository, dataPath);
        
        repository.init();
    }

    @Test
    @DisplayName("新增开销记录成功后自动生成ID")
    void should_generate_id_when_save_new_expense() {
        Expense expense = ExpenseTestData.createFoodExpense(null);
        
        Expense saved = repository.save(expense);
        
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("新增多条记录时ID自增")
    void should_increment_id_when_save_multiple_expenses() {
        Expense expense1 = ExpenseTestData.createFoodExpense(null);
        Expense expense2 = ExpenseTestData.createTransportExpense(null);
        
        Expense saved1 = repository.save(expense1);
        Expense saved2 = repository.save(expense2);
        
        assertThat(saved1.getId()).isEqualTo(1L);
        assertThat(saved2.getId()).isEqualTo(2L);
    }

    @Test
    @DisplayName("查询所有开销记录 - 空仓库返回空列表")
    void should_return_empty_list_when_no_expenses() {
        List<Expense> expenses = repository.findAll();
        
        assertThat(expenses).isEmpty();
    }

    @Test
    @DisplayName("查询所有开销记录 - 返回所有已保存的记录")
    void should_return_all_saved_expenses() {
        repository.save(ExpenseTestData.createFoodExpense(null));
        repository.save(ExpenseTestData.createTransportExpense(null));
        
        List<Expense> expenses = repository.findAll();
        
        assertThat(expenses).hasSize(2);
    }

    @Test
    @DisplayName("根据ID查询开销 - 存在时返回记录")
    void should_return_expense_when_find_by_existing_id() {
        Expense saved = repository.save(ExpenseTestData.createFoodExpense(null));
        
        Optional<Expense> found = repository.findById(saved.getId());
        
        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(saved.getId());
        assertThat(found.get().getPurpose()).isEqualTo("午餐");
    }

    @Test
    @DisplayName("根据ID查询开销 - 不存在时返回空Optional")
    void should_return_empty_when_find_by_non_existing_id() {
        Optional<Expense> found = repository.findById(999L);
        
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("更新开销记录成功")
    void should_update_expense_successfully() {
        Expense saved = repository.save(ExpenseTestData.createFoodExpense(null));
        
        saved.setPurpose("晚餐");
        saved.setAmount(new BigDecimal("50.00"));
        Expense updated = repository.save(saved);
        
        assertThat(updated.getPurpose()).isEqualTo("晚餐");
        assertThat(updated.getAmount()).isEqualByComparingTo("50.00");
        assertThat(repository.findAll()).hasSize(1);
    }

    @Test
    @DisplayName("更新开销记录 - ID不存在时不新增记录")
    void should_not_add_when_update_non_existing_id() {
        Expense expense = ExpenseTestData.createFoodExpense(999L);
        
        repository.save(expense);
        
        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    @DisplayName("删除开销记录 - 存在时返回true")
    void should_return_true_when_delete_existing_expense() {
        Expense saved = repository.save(ExpenseTestData.createFoodExpense(null));
        
        boolean deleted = repository.deleteById(saved.getId());
        
        assertThat(deleted).isTrue();
        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    @DisplayName("删除开销记录 - 不存在时返回false")
    void should_return_false_when_delete_non_existing_expense() {
        boolean deleted = repository.deleteById(999L);
        
        assertThat(deleted).isFalse();
    }

    @Test
    @DisplayName("数据持久化 - 保存后重新初始化能加载到数据")
    void should_persist_data_to_file() throws Exception {
        repository.save(ExpenseTestData.createFoodExpense(null));
        repository.save(ExpenseTestData.createTransportExpense(null));
        
        JsonFileExpenseRepository newRepository = new JsonFileExpenseRepository();
        String dataPath = tempDir.resolve("expenses.json").toString();
        Field dataPathField = JsonFileExpenseRepository.class.getDeclaredField("dataPath");
        dataPathField.setAccessible(true);
        dataPathField.set(newRepository, dataPath);
        newRepository.init();
        
        List<Expense> loaded = newRepository.findAll();
        assertThat(loaded).hasSize(2);
        assertThat(loaded.get(0).getId()).isEqualTo(1L);
        assertThat(loaded.get(1).getId()).isEqualTo(2L);
    }

    @Test
    @DisplayName("数据持久化 - ID生成器从文件加载后继续自增")
    void should_continue_id_generation_after_loading_from_file() throws Exception {
        repository.save(ExpenseTestData.createFoodExpense(null));
        repository.save(ExpenseTestData.createTransportExpense(null));
        
        JsonFileExpenseRepository newRepository = new JsonFileExpenseRepository();
        String dataPath = tempDir.resolve("expenses.json").toString();
        Field dataPathField = JsonFileExpenseRepository.class.getDeclaredField("dataPath");
        dataPathField.setAccessible(true);
        dataPathField.set(newRepository, dataPath);
        newRepository.init();
        
        Expense saved = newRepository.save(ExpenseTestData.createShoppingExpense(null));
        assertThat(saved.getId()).isEqualTo(3L);
    }

    @Test
    @DisplayName("空数据文件 - 初始化不报错")
    void should_init_without_error_when_file_not_exists() throws Exception {
        JsonFileExpenseRepository repo = new JsonFileExpenseRepository();
        String dataPath = tempDir.resolve("empty").resolve("new-expenses.json").toString();
        Field dataPathField = JsonFileExpenseRepository.class.getDeclaredField("dataPath");
        dataPathField.setAccessible(true);
        dataPathField.set(repo, dataPath);
        
        repo.init();
        
        assertThat(repo.findAll()).isEmpty();
        assertThat(new File(dataPath).getParentFile()).exists();
    }

    @Test
    @DisplayName("保存的记录包含所有字段")
    void should_save_all_fields_correctly() {
        Expense expense = Expense.builder()
                .time(ExpenseTestData.TEST_TIME_1)
                .amount(new BigDecimal("99.99"))
                .purpose("测试用途")
                .type(ExpenseType.ENTERTAINMENT)
                .remark("测试备注内容")
                .createdAt(ExpenseTestData.TEST_TIME_1)
                .updatedAt(ExpenseTestData.TEST_TIME_1)
                .build();
        
        Expense saved = repository.save(expense);
        Optional<Expense> found = repository.findById(saved.getId());
        
        assertThat(found).isPresent();
        Expense loaded = found.get();
        assertThat(loaded.getTime()).isEqualTo(ExpenseTestData.TEST_TIME_1);
        assertThat(loaded.getAmount()).isEqualByComparingTo("99.99");
        assertThat(loaded.getPurpose()).isEqualTo("测试用途");
        assertThat(loaded.getType()).isEqualTo(ExpenseType.ENTERTAINMENT);
        assertThat(loaded.getRemark()).isEqualTo("测试备注内容");
        assertThat(loaded.getCreatedAt()).isEqualTo(ExpenseTestData.TEST_TIME_1);
        assertThat(loaded.getUpdatedAt()).isEqualTo(ExpenseTestData.TEST_TIME_1);
    }
}
