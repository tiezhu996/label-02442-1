package com.expense.tracker.repository;

import java.io.IOException;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.expense.tracker.model.Expense;
import com.expense.tracker.model.ExpenseType;
import com.expense.tracker.support.TestDataFactory;

class JsonFileExpenseRepositoryTest {

    @TempDir
    Path tempDir;

    private JsonFileExpenseRepository repository;
    private Path dataFile;

    @BeforeEach
    void setUp() throws Exception {
        dataFile = tempDir.resolve("test-expenses.json");
        repository = new JsonFileExpenseRepository();
        setDataPath(repository, dataFile.toString());
        repository.init();
    }

    private void setDataPath(JsonFileExpenseRepository repo, String path) throws Exception {
        Field field = JsonFileExpenseRepository.class.getDeclaredField("dataPath");
        field.setAccessible(true);
        field.set(repo, path);
    }

    @Nested
    @DisplayName("初始化测试")
    class InitializationTests {

        @Test
        @DisplayName("数据文件不存在时初始化为空列表")
        void shouldInitializeWithEmptyListWhenFileNotExists() {
            List<Expense> expenses = repository.findAll();
            assertThat(expenses).isEmpty();
        }

        @Test
        @DisplayName("初始化时自动创建父目录")
        void shouldCreateParentDirectoryOnInit() throws IOException {
            Path nestedDir = tempDir.resolve("nested").resolve("dir");
            Path nestedFile = nestedDir.resolve("data.json");
            JsonFileExpenseRepository repo = new JsonFileExpenseRepository();
            try {
                setDataPath(repo, nestedFile.toString());
                repo.init();
                assertThat(Files.exists(nestedDir)).isTrue();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        @Test
        @DisplayName("从已有文件加载数据并恢复ID生成器状态")
        void shouldLoadFromExistingFileAndResumeIdGenerator() throws Exception {
            Expense expense = TestDataFactory.createExpenseWithId(1L);
            repository.save(TestDataFactory.createExpenseWithoutId());

            JsonFileExpenseRepository newRepo = new JsonFileExpenseRepository();
            setDataPath(newRepo, dataFile.toString());
            newRepo.init();

            List<Expense> expenses = newRepo.findAll();
            assertThat(expenses).hasSize(1);
            assertThat(newRepo.nextId()).isEqualTo(2L);
        }
    }

    @Nested
    @DisplayName("查询测试")
    class QueryTests {

        @Test
        @DisplayName("空仓库查询全部返回空列表")
        void shouldReturnEmptyListWhenNoExpenses() {
            assertThat(repository.findAll()).isEmpty();
        }

        @Test
        @DisplayName("保存多条记录后查询全部返回所有记录")
        void shouldReturnAllExpensesAfterMultipleSaves() {
            repository.save(TestDataFactory.createExpenseWithId(null));
            repository.save(TestDataFactory.createExpense(ExpenseType.TRANSPORT, new BigDecimal("15.00"), "打车"));
            repository.save(TestDataFactory.createExpense(ExpenseType.SHOPPING, new BigDecimal("200.00"), "买衣服"));

            List<Expense> expenses = repository.findAll();
            assertThat(expenses).hasSize(3);
        }

        @Test
        @DisplayName("findAll返回的是副本，修改不影响内部数据")
        void shouldReturnDefensiveCopyFromFindAll() {
            Expense expense = TestDataFactory.createExpenseWithoutId();
            repository.save(expense);

            List<Expense> result = repository.findAll();
            result.clear();

            assertThat(repository.findAll()).hasSize(1);
        }

        @Test
        @DisplayName("根据存在的ID查询返回对应记录")
        void shouldReturnExpenseWhenIdExists() {
            Expense saved = repository.save(TestDataFactory.createExpenseWithoutId());
            Long id = saved.getId();

            Optional<Expense> found = repository.findById(id);

            assertThat(found).isPresent();
            assertThat(found.get().getId()).isEqualTo(id);
            assertThat(found.get().getPurpose()).isEqualTo("午餐");
        }

        @Test
        @DisplayName("根据不存在的ID查询返回空Optional")
        void shouldReturnEmptyWhenIdNotExists() {
            Optional<Expense> found = repository.findById(999L);
            assertThat(found).isEmpty();
        }
    }

    @Nested
    @DisplayName("新增测试")
    class CreateTests {

        @Test
        @DisplayName("新增记录时自动生成ID")
        void shouldAutoGenerateIdOnCreate() {
            Expense expense = TestDataFactory.createExpenseWithoutId();
            assertThat(expense.getId()).isNull();

            Expense saved = repository.save(expense);

            assertThat(saved.getId()).isNotNull().isEqualTo(1L);
        }

        @Test
        @DisplayName("多次新增ID自增")
        void shouldIncrementIdForEachCreate() {
            Expense first = repository.save(TestDataFactory.createExpenseWithoutId());
            Expense second = repository.save(TestDataFactory.createExpense(ExpenseType.TRANSPORT, new BigDecimal("15.00"), "打车"));

            assertThat(first.getId()).isEqualTo(1L);
            assertThat(second.getId()).isEqualTo(2L);
        }

        @Test
        @DisplayName("新增记录持久化到文件")
        void shouldPersistToFileOnCreate() throws Exception {
            repository.save(TestDataFactory.createExpenseWithoutId());

            assertThat(Files.exists(dataFile)).isTrue();
            String content = Files.readString(dataFile);
            assertThat(content).contains("午餐");
            assertThat(content).contains("FOOD");
        }
    }

    @Nested
    @DisplayName("更新测试")
    class UpdateTests {

        @Test
        @DisplayName("更新已存在记录时内容被替换")
        void shouldReplaceExistingExpenseOnUpdate() {
            Expense saved = repository.save(TestDataFactory.createExpenseWithoutId());
            Long id = saved.getId();

            Expense update = TestDataFactory.createExpenseWithId(id);
            update.setPurpose("晚餐");
            update.setAmount(new BigDecimal("50.00"));
            repository.save(update);

            Optional<Expense> found = repository.findById(id);
            assertThat(found).isPresent();
            assertThat(found.get().getPurpose()).isEqualTo("晚餐");
            assertThat(found.get().getAmount()).isEqualByComparingTo("50.00");
        }

        @Test
        @DisplayName("更新记录总数不变")
        void shouldNotChangeTotalCountOnUpdate() {
            Expense saved = repository.save(TestDataFactory.createExpenseWithoutId());
            repository.save(TestDataFactory.createExpense(ExpenseType.TRANSPORT, new BigDecimal("15.00"), "打车"));

            Expense update = TestDataFactory.createExpenseWithId(saved.getId());
            update.setPurpose("更新后的用途");
            repository.save(update);

            assertThat(repository.findAll()).hasSize(2);
        }
    }

    @Nested
    @DisplayName("删除测试")
    class DeleteTests {

        @Test
        @DisplayName("删除存在的记录返回true并移除记录")
        void shouldReturnTrueAndRemoveWhenDeletingExistingExpense() {
            Expense saved = repository.save(TestDataFactory.createExpenseWithoutId());
            Long id = saved.getId();

            boolean result = repository.deleteById(id);

            assertThat(result).isTrue();
            assertThat(repository.findById(id)).isEmpty();
            assertThat(repository.findAll()).isEmpty();
        }

        @Test
        @DisplayName("删除不存在的记录返回false且数据不变")
        void shouldReturnFalseAndKeepDataWhenDeletingNonExistingExpense() {
            repository.save(TestDataFactory.createExpenseWithoutId());

            boolean result = repository.deleteById(999L);

            assertThat(result).isFalse();
            assertThat(repository.findAll()).hasSize(1);
        }

        @Test
        @DisplayName("删除记录后文件被更新")
        void shouldUpdateFileAfterDelete() throws Exception {
            Expense saved = repository.save(TestDataFactory.createExpenseWithoutId());
            repository.deleteById(saved.getId());

            String content = Files.readString(dataFile);
            assertThat(content).doesNotContain("午餐");
        }
    }

    @Nested
    @DisplayName("ID生成测试")
    class IdGeneratorTests {

        @Test
        @DisplayName("nextId返回递增的ID")
        void shouldReturnIncrementingIds() {
            assertThat(repository.nextId()).isEqualTo(1L);
            assertThat(repository.nextId()).isEqualTo(2L);
            assertThat(repository.nextId()).isEqualTo(3L);
        }
    }
}
