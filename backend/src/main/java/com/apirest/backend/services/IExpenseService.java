package com.apirest.backend.services;

import com.apirest.backend.dtos.requests.expenses.CreateExpenseRequest;
import com.apirest.backend.dtos.requests.expenses.ExpenseFilterRequest;
import com.apirest.backend.dtos.requests.expenses.UpdateExpenseRequest;
import com.apirest.backend.dtos.responses.expenses.DetailExpenseResponse;
import com.apirest.backend.models.UserModel;

import java.util.List;

public interface IExpenseService {
    DetailExpenseResponse createExpense(UserModel user, CreateExpenseRequest request);
    List<DetailExpenseResponse> listExpenses(Long userId, ExpenseFilterRequest filter);
    DetailExpenseResponse getExpense(Long userId, Long expenseId);
    DetailExpenseResponse updateExpense(Long userId, Long expenseId, UpdateExpenseRequest request);
    void deleteExpense(Long userId, Long expenseId);
}
