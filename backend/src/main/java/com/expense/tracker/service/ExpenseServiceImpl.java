package com.expense.tracker.service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.expense.tracker.dto.ExpenseQuery;
import com.expense.tracker.dto.ExpenseRequest;
import com.expense.tracker.dto.ExpenseResponse;
import com.expense.tracker.exception.ResourceNotFoundException;
import com.expense.tracker.model.Expense;
import com.expense.tracker.model.ExpenseType;
import com.expense.tracker.repository.ExpenseRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 开销业务服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;

    @Override
    public List<ExpenseResponse> findAll(ExpenseQuery query) {
        List<Expense> expenses = expenseRepository.findAll();
        
        // 应用筛选条件
        return expenses.stream()
                .filter(e -> filterByTimeRange(e, query))
                .filter(e -> filterByType(e, query))
                .filter(e -> filterByAmountRange(e, query))
                .filter(e -> filterByKeyword(e, query))
                .sorted(Comparator.comparing(Expense::getTime).reversed())
                .map(ExpenseResponse::fromEntity)
                .collect(Collectors.toList());
    }

    private boolean filterByTimeRange(Expense expense, ExpenseQuery query) {
        if (query == null) return true;
        
        if (query.getStartTime() != null && expense.getTime().isBefore(query.getStartTime())) {
            return false;
        }
        if (query.getEndTime() != null && expense.getTime().isAfter(query.getEndTime())) {
            return false;
        }
        return true;
    }

    private boolean filterByType(Expense expense, ExpenseQuery query) {
        if (query == null || query.getType() == null) return true;
        return expense.getType() == query.getType();
    }

    private boolean filterByAmountRange(Expense expense, ExpenseQuery query) {
        if (query == null) return true;
        
        if (query.getMinAmount() != null && expense.getAmount().compareTo(query.getMinAmount()) < 0) {
            return false;
        }
        if (query.getMaxAmount() != null && expense.getAmount().compareTo(query.getMaxAmount()) > 0) {
            return false;
        }
        return true;
    }

    private boolean filterByKeyword(Expense expense, ExpenseQuery query) {
        if (query == null || !StringUtils.hasText(query.getKeyword())) return true;
        
        String keyword = query.getKeyword().toLowerCase();
        String purpose = expense.getPurpose() != null ? expense.getPurpose().toLowerCase() : "";
        String remark = expense.getRemark() != null ? expense.getRemark().toLowerCase() : "";
        
        return purpose.contains(keyword) || remark.contains(keyword);
    }

    @Override
    public ExpenseResponse findById(Long id) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("开销记录不存在: " + id));
        return ExpenseResponse.fromEntity(expense);
    }

    @Override
    public ExpenseResponse create(ExpenseRequest request) {
        LocalDateTime now = LocalDateTime.now();
        
        Expense expense = Expense.builder()
                .time(request.getTime())
                .amount(request.getAmount())
                .purpose(request.getPurpose())
                .type(request.getType())
                .remark(request.getRemark())
                .createdAt(now)
                .updatedAt(now)
                .build();
        
        expense = expenseRepository.save(expense);
        log.info("新增开销记录: id={}, amount={}, type={}", 
                expense.getId(), expense.getAmount(), expense.getType());
        
        return ExpenseResponse.fromEntity(expense);
    }

    @Override
    public ExpenseResponse update(Long id, ExpenseRequest request) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("开销记录不存在: " + id));
        
        expense.setTime(request.getTime());
        expense.setAmount(request.getAmount());
        expense.setPurpose(request.getPurpose());
        expense.setType(request.getType());
        expense.setRemark(request.getRemark());
        expense.setUpdatedAt(LocalDateTime.now());
        
        expense = expenseRepository.save(expense);
        log.info("更新开销记录: id={}", id);
        
        return ExpenseResponse.fromEntity(expense);
    }

    @Override
    public void delete(Long id) {
        if (!expenseRepository.findById(id).isPresent()) {
            throw new ResourceNotFoundException("开销记录不存在: " + id);
        }
        
        expenseRepository.deleteById(id);
        log.info("删除开销记录: id={}", id);
    }

    @Override
    public List<ExpenseType> getAllTypes() {
        return Arrays.asList(ExpenseType.values());
    }
}
