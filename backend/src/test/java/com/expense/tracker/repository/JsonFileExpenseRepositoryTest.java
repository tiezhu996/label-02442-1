package com.expense.tracker.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.expense.tracker.TestDataHelper;
import com.expense.tracker.model.Expense;
import com.expense.tracker.model.ExpenseType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@DisplayName("开销仓库层测试")
class JsonFileExpenseRepositoryTest {

    @TempDir
    Path tempDir;

    private JsonFileExpenseRepository repository;
    private Path dataFilePath;
    private final ObjectMapper objectMapper = new ObjectMapper();

    JsonFileExpenseRepositoryTest() {
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    private void setDataPath(JsonFileExpenseRepository repo, String path) throws Exception {
        Field field = JsonFileExpenseRepository.class.getDeclaredField("dataPath");
        field.setAccessible(true);
        field.set(repo, path);
    }

    @BeforeEach
    void setUp() throws Exception {
        dataFilePath = tempDir.resolve("test-expenses.json");
        repository = new JsonFileExpenseRepository();
        setDataPath(repository, dataFilePath.toString());
        repository.init();
    }

    @AfterEach
    void tearDown() throws IOException {
        Files.deleteIfExists(dataFilePath);
    }

    private JsonFileExpenseRepository createAndInitRepo() throws Exception {
        JsonFileExpenseRepository repo = new JsonFileExpenseRepository();
        setDataPath(repo, dataFilePath.toString());
        repo.init();
        return repo;
    }

    @Nested
    @DisplayName("初始化与数据加载")
    class InitTests {

        @Test
        @DisplayName("数据文件不存在时初始化为空列表")
        void init_noDataFile_startsEmpty() {
            assertThat(repository.findAll()).isEmpty();
        }

        @Test
        @DisplayName("数据文件存在时加载已有记录")
        void init_existingDataFile_loadsRecords() throws Exception {
            Expense expense = TestDataHelper.buildFoodExpense();
            objectMapper.writeValue(dataFilePath.toFile(), List.of(expense));

            JsonFileExpenseRepository newRepo = createAndInitRepo();

            assertThat(newRepo.findAll()).hasSize(1);
            assertThat(newRepo.findAll().get(0).getPurpose()).isEqualTo("午餐");
        }

        @Test
        @DisplayName("数据文件为空时初始化为空列表")
        void init_emptyDataFile_startsEmpty() throws Exception {
            Files.writeString(dataFilePath, "");

            JsonFileExpenseRepository newRepo = createAndInitRepo();

            assertThat(newRepo.findAll()).isEmpty();
        }

        @Test
        @DisplayName("加载已有记录后ID生成器从最大ID继续")
        void init_existingDataFile_idGeneratorContinuesFromMax() throws Exception {
            Expense expense1 = TestDataHelper.buildFoodExpense();
            Expense expense2 = TestDataHelper.buildTransportExpense();
            objectMapper.writeValue(dataFilePath.toFile(), List.of(expense1, expense2));

            JsonFileExpenseRepository newRepo = createAndInitRepo();

            Long nextId = newRepo.nextId();
            assertThat(nextId).isGreaterThan(2L);
        }
    }

    @Nested
    @DisplayName("保存开销记录")
    class SaveTests {

        @Test
        @DisplayName("新增记录自动分配ID")
        void save_newExpense_assignsId() {
            Expense expense = TestDataHelper.buildFoodExpense();
            expense.setId(null);

            Expense saved = repository.save(expense);

            assertThat(saved.getId()).isNotNull();
            assertThat(saved.getId()).isPositive();
        }

        @Test
        @DisplayName("新增记录持久化到文件")
        void save_newExpense_persistsToFile() throws Exception {
            Expense expense = TestDataHelper.buildFoodExpense();
            expense.setId(null);
            repository.save(expense);

            String content = Files.readString(dataFilePath);
            assertThat(content).contains("午餐");
        }

        @Test
        @DisplayName("连续新增记录ID自增")
        void save_consecutiveNewExpenses_autoIncrementId() {
            Expense first = TestDataHelper.buildFoodExpense();
            first.setId(null);
            Expense second = TestDataHelper.buildTransportExpense();
            second.setId(null);

            Expense savedFirst = repository.save(first);
            Expense savedSecond = repository.save(second);

            assertThat(savedSecond.getId()).isGreaterThan(savedFirst.getId());
        }

        @Test
        @DisplayName("更新已有记录保持原ID")
        void save_existingExpense_keepsOriginalId() {
            Expense expense = TestDataHelper.buildFoodExpense();
            expense.setId(null);
            Expense saved = repository.save(expense);

            saved.setPurpose("晚餐");
            Expense updated = repository.save(saved);

            assertThat(updated.getId()).isEqualTo(saved.getId());
            assertThat(updated.getPurpose()).isEqualTo("晚餐");
        }

        @Test
        @DisplayName("更新记录后文件内容同步更新")
        void save_existingExpense_updatesFile() throws Exception {
            Expense expense = TestDataHelper.buildFoodExpense();
            expense.setId(null);
            Expense saved = repository.save(expense);

            saved.setPurpose("晚餐");
            repository.save(saved);

            String content = Files.readString(dataFilePath);
            assertThat(content).contains("晚餐");
        }
    }

    @Nested
    @DisplayName("查询开销记录")
    class FindTests {

        @Test
        @DisplayName("findAll返回所有记录的副本")
        void findAll_returnsDefensiveCopy() {
            Expense expense = TestDataHelper.buildFoodExpense();
            expense.setId(null);
            repository.save(expense);

            List<Expense> firstCall = repository.findAll();
            List<Expense> secondCall = repository.findAll();

            assertThat(firstCall).isNotSameAs(secondCall);
            assertThat(firstCall).hasSize(1);
        }

        @Test
        @DisplayName("findById存在的ID返回对应记录")
        void findById_existingId_returnsExpense() {
            Expense expense = TestDataHelper.buildFoodExpense();
            expense.setId(null);
            Expense saved = repository.save(expense);

            Optional<Expense> found = repository.findById(saved.getId());

            assertThat(found).isPresent();
            assertThat(found.get().getPurpose()).isEqualTo("午餐");
        }

        @Test
        @DisplayName("findById不存在的ID返回空Optional")
        void findById_nonExistingId_returnsEmpty() {
            Optional<Expense> found = repository.findById(999L);

            assertThat(found).isEmpty();
        }
    }

    @Nested
    @DisplayName("删除开销记录")
    class DeleteTests {

        @Test
        @DisplayName("删除存在的记录返回true")
        void deleteById_existingId_returnsTrue() {
            Expense expense = TestDataHelper.buildFoodExpense();
            expense.setId(null);
            Expense saved = repository.save(expense);

            boolean result = repository.deleteById(saved.getId());

            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("删除后记录不再可查")
        void deleteById_existingId_recordRemoved() {
            Expense expense = TestDataHelper.buildFoodExpense();
            expense.setId(null);
            Expense saved = repository.save(expense);

            repository.deleteById(saved.getId());

            assertThat(repository.findById(saved.getId())).isEmpty();
            assertThat(repository.findAll()).isEmpty();
        }

        @Test
        @DisplayName("删除后文件同步更新")
        void deleteById_existingId_fileUpdated() throws Exception {
            Expense expense = TestDataHelper.buildFoodExpense();
            expense.setId(null);
            Expense saved = repository.save(expense);

            repository.deleteById(saved.getId());

            String content = Files.readString(dataFilePath);
            assertThat(content).doesNotContain("午餐");
        }

        @Test
        @DisplayName("删除不存在的记录返回false")
        void deleteById_nonExistingId_returnsFalse() {
            boolean result = repository.deleteById(999L);

            assertThat(result).isFalse();
        }
    }

    @Nested
    @DisplayName("ID生成")
    class NextIdTests {

        @Test
        @DisplayName("nextId返回递增的ID")
        void nextId_returnsIncrementingIds() {
            Long id1 = repository.nextId();
            Long id2 = repository.nextId();
            Long id3 = repository.nextId();

            assertThat(id2).isGreaterThan(id1);
            assertThat(id3).isGreaterThan(id2);
        }
    }

    @Nested
    @DisplayName("多记录操作")
    class MultipleRecordsTests {

        @Test
        @DisplayName("保存多条记录后findAll返回全部")
        void saveMultiple_findAll_returnsAll() {
            Expense food = TestDataHelper.buildFoodExpense();
            food.setId(null);
            Expense transport = TestDataHelper.buildTransportExpense();
            transport.setId(null);
            Expense education = TestDataHelper.buildEducationExpense();
            education.setId(null);

            repository.save(food);
            repository.save(transport);
            repository.save(education);

            List<Expense> all = repository.findAll();
            assertThat(all).hasSize(3);
        }

        @Test
        @DisplayName("删除中间记录不影响其他记录")
        void deleteMiddleRecord_otherRecordsUnaffected() {
            Expense food = TestDataHelper.buildFoodExpense();
            food.setId(null);
            Expense transport = TestDataHelper.buildTransportExpense();
            transport.setId(null);
            Expense education = TestDataHelper.buildEducationExpense();
            education.setId(null);

            repository.save(food);
            Expense savedTransport = repository.save(transport);
            repository.save(education);

            repository.deleteById(savedTransport.getId());

            List<Expense> remaining = repository.findAll();
            assertThat(remaining).hasSize(2);
            assertThat(remaining.stream().map(Expense::getPurpose))
                    .containsExactlyInAnyOrder("午餐", "在线课程");
        }

        @Test
        @DisplayName("数据持久化后重新加载保持一致")
        void persistAndReload_dataRemainsConsistent() throws Exception {
            Expense food = TestDataHelper.buildFoodExpense();
            food.setId(null);
            repository.save(food);

            JsonFileExpenseRepository newRepo = createAndInitRepo();

            List<Expense> loaded = newRepo.findAll();
            assertThat(loaded).hasSize(1);
            assertThat(loaded.get(0).getPurpose()).isEqualTo("午餐");
            assertThat(loaded.get(0).getAmount()).isEqualByComparingTo(TestDataHelper.AMOUNT_LUNCH);
            assertThat(loaded.get(0).getType()).isEqualTo(ExpenseType.FOOD);
        }
    }
}
