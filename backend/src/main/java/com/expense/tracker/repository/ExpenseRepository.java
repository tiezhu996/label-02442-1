package com.expense.tracker.repository;

import java.util.List;
import java.util.Optional;

import com.expense.tracker.model.Expense;

/**
 * 开销数据访问接口
 */
public interface ExpenseRepository {

    /**
     * 获取所有开销记录
     */
    List<Expense> findAll();

    /**
     * 根据ID查找开销
     */
    Optional<Expense> findById(Long id);

    /**
     * 保存开销（新增或更新）
     */
    Expense save(Expense expense);

    /**
     * 根据ID删除开销
     */
    boolean deleteById(Long id);

    /**
     * 获取下一个可用ID
     */
    Long nextId();
}
