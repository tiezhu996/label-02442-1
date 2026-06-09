package com.expense.tracker.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.test.util.ReflectionTestUtils;

import com.expense.tracker.model.Expense;
import com.expense.tracker.support.ExpenseTestFixtures;

/**
 * JsonFileExpenseRepository 单元测试
 * 通过 @TempDir 为每个测试用例创建隔离的数据文件，避免污染真实数据
 */
class JsonFileExpenseRepositoryTest {

    @TempDir
    Path tempDir;

    private JsonFileExpenseRepository repository;
    private File dataFile;

    @BeforeEach
    void setUp() {
        dataFile = tempDir.resolve("expenses.json").toFile();
        repository = new JsonFileExpenseRepository();
        ReflectionTestUtils.setField(repository, "dataPath", dataFile.getAbsolutePath());
        repository.init();
    }

    @Test
    @DisplayName("初始化时若数据文件不存在，仓库应为空且不报错")
    void shouldStartEmptyWhenDataFileMissing() {
        assertThat(dataFile).doesNotExist();
        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    @DisplayName("保存新开销时应自动分配自增ID并写入文件")
    void shouldAssignIncrementalIdAndPersistWhenSavingNewExpense() {
        Expense saved = repository.save(ExpenseTestFixtures.lunchEntity());

        assertThat(saved.getId()).isEqualTo(1L);
        assertThat(dataFile).exists();
        assertThat(repository.findAll()).hasSize(1);
    }

    @Test
    @DisplayName("连续保存多条开销时ID应单调递增")
    void shouldIncrementIdMonotonicallyWhenSavingMultipleExpenses() {
        Expense first = repository.save(ExpenseTestFixtures.lunchEntity());
        Expense second = repository.save(ExpenseTestFixtures.transportEntity());

        assertThat(first.getId()).isEqualTo(1L);
        assertThat(second.getId()).isEqualTo(2L);
    }

    @Test
    @DisplayName("根据已存在ID查询时应返回对应记录")
    void shouldReturnExpenseWhenFindByExistingId() {
        Expense saved = repository.save(ExpenseTestFixtures.lunchEntity());

        Optional<Expense> found = repository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getPurpose()).isEqualTo("公司楼下午餐");
    }

    @Test
    @DisplayName("根据不存在ID查询时应返回 Optional.empty")
    void shouldReturnEmptyWhenFindByMissingId() {
        Optional<Expense> found = repository.findById(999L);

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("使用已有ID保存时应原地更新而非新增")
    void shouldUpdateInPlaceWhenSavingWithExistingId() {
        Expense saved = repository.save(ExpenseTestFixtures.lunchEntity());
        saved.setPurpose("修改后的午餐");
        saved.setRemark("更新备注");

        repository.save(saved);

        List<Expense> all = repository.findAll();
        assertThat(all).hasSize(1);
        assertThat(all.get(0).getPurpose()).isEqualTo("修改后的午餐");
        assertThat(all.get(0).getRemark()).isEqualTo("更新备注");
    }

    @Test
    @DisplayName("删除已存在的记录应返回 true 且记录被移除")
    void shouldReturnTrueAndRemoveRecordWhenDeletingExistingId() {
        Expense saved = repository.save(ExpenseTestFixtures.lunchEntity());

        boolean removed = repository.deleteById(saved.getId());

        assertThat(removed).isTrue();
        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    @DisplayName("删除不存在的记录应返回 false 且不影响其他数据")
    void shouldReturnFalseWhenDeletingMissingId() {
        repository.save(ExpenseTestFixtures.lunchEntity());

        boolean removed = repository.deleteById(999L);

        assertThat(removed).isFalse();
        assertThat(repository.findAll()).hasSize(1);
    }

    @Test
    @DisplayName("findAll 返回的列表为副本，外部修改不应影响内部状态")
    void shouldReturnDefensiveCopyFromFindAll() {
        repository.save(ExpenseTestFixtures.lunchEntity());

        List<Expense> snapshot = repository.findAll();
        snapshot.clear();

        assertThat(repository.findAll()).hasSize(1);
    }

    @Test
    @DisplayName("重新初始化仓库时应能从文件加载已有数据并恢复ID序列")
    void shouldReloadDataAndIdSequenceFromFileOnInit() {
        repository.save(ExpenseTestFixtures.lunchEntity());
        repository.save(ExpenseTestFixtures.transportEntity());

        JsonFileExpenseRepository reopened = new JsonFileExpenseRepository();
        ReflectionTestUtils.setField(reopened, "dataPath", dataFile.getAbsolutePath());
        reopened.init();

        assertThat(reopened.findAll()).hasSize(2);
        Expense next = reopened.save(ExpenseTestFixtures.lunchEntity());
        assertThat(next.getId()).isEqualTo(3L);
    }

    @Test
    @DisplayName("加载损坏的JSON数据文件时应保持仓库为空而不抛出异常")
    void shouldKeepRepositoryEmptyWhenDataFileIsCorrupted() throws Exception {
        Files.writeString(dataFile.toPath(), "this-is-not-json");

        JsonFileExpenseRepository corrupted = new JsonFileExpenseRepository();
        ReflectionTestUtils.setField(corrupted, "dataPath", dataFile.getAbsolutePath());
        corrupted.init();

        assertThat(corrupted.findAll()).isEmpty();
    }
}
