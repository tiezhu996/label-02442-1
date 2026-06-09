package com.expense.tracker.repository;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import com.expense.tracker.model.Expense;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;

/**
 * 基于JSON文件的开销数据仓库实现
 * 线程安全，支持并发读写
 */
@Slf4j
@Repository
public class JsonFileExpenseRepository implements ExpenseRepository {

    @Value("${app.data.path:./data/expenses.json}")
    private String dataPath;

    private final ObjectMapper objectMapper;
    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    private final List<Expense> expenses = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public JsonFileExpenseRepository() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    /**
     * 初始化：从文件加载数据
     */
    @PostConstruct
    public void init() {
        loadFromFile();
        log.info("数据文件路径: {}", dataPath);
        log.info("已加载 {} 条开销记录", expenses.size());
    }

    /**
     * 从文件加载数据
     */
    private void loadFromFile() {
        File file = new File(dataPath);
        
        // 确保父目录存在
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
            log.info("创建数据目录: {}", parentDir.getAbsolutePath());
        }

        if (file.exists() && file.length() > 0) {
            try {
                List<Expense> loaded = objectMapper.readValue(file, new TypeReference<List<Expense>>() {});
                expenses.clear();
                expenses.addAll(loaded);
                
                // 计算最大ID
                long maxId = expenses.stream()
                        .mapToLong(Expense::getId)
                        .max()
                        .orElse(0);
                idGenerator.set(maxId);
                
                log.info("从文件加载数据成功: {}", file.getAbsolutePath());
            } catch (IOException e) {
                log.error("加载数据文件失败: {}", e.getMessage());
            }
        } else {
            log.info("数据文件不存在，将创建新文件: {}", file.getAbsolutePath());
        }
    }

    /**
     * 保存数据到文件
     */
    private void saveToFile() {
        try {
            File file = new File(dataPath);
            objectMapper.writeValue(file, expenses);
            log.debug("数据已保存到文件: {}", dataPath);
        } catch (IOException e) {
            log.error("保存数据文件失败: {}", e.getMessage());
            throw new RuntimeException("保存数据失败", e);
        }
    }

    @Override
    public List<Expense> findAll() {
        lock.readLock().lock();
        try {
            return new ArrayList<>(expenses);
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public Optional<Expense> findById(Long id) {
        lock.readLock().lock();
        try {
            return expenses.stream()
                    .filter(e -> e.getId().equals(id))
                    .findFirst();
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public Expense save(Expense expense) {
        lock.writeLock().lock();
        try {
            if (expense.getId() == null) {
                // 新增
                expense.setId(nextId());
                expenses.add(expense);
            } else {
                // 更新
                for (int i = 0; i < expenses.size(); i++) {
                    if (expenses.get(i).getId().equals(expense.getId())) {
                        expenses.set(i, expense);
                        break;
                    }
                }
            }
            saveToFile();
            return expense;
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public boolean deleteById(Long id) {
        lock.writeLock().lock();
        try {
            boolean removed = expenses.removeIf(e -> e.getId().equals(id));
            if (removed) {
                saveToFile();
            }
            return removed;
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public Long nextId() {
        return idGenerator.incrementAndGet();
    }
}
