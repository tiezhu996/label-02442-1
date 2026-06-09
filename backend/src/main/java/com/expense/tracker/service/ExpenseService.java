package com.expense.tracker.service;

import java.util.List;

import com.expense.tracker.dto.ExpenseQuery;
import com.expense.tracker.dto.ExpenseRequest;
import com.expense.tracker.dto.ExpenseResponse;
import com.expense.tracker.model.ExpenseType;

/**
 * 开销业务服务接口
 */
public interface ExpenseService {

    /**
     * 获取所有开销（支持筛选）
     */
    List<ExpenseResponse> findAll(ExpenseQuery query);

    /**
     * 根据ID获取开销
     */
    ExpenseResponse findById(Long id);

    /**
     * 新增开销
     */
    ExpenseResponse create(ExpenseRequest request);

    /**
     * 修改开销
     */
    ExpenseResponse update(Long id, ExpenseRequest request);

    /**
     * 删除开销
     */
    void delete(Long id);

    /**
     * 获取所有消费类型
     */
    List<ExpenseType> getAllTypes();
}
