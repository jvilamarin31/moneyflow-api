package com.apirest.backend.controllers;

import com.apirest.backend.dtos.requests.expenses.CreateExpenseRequest;
import com.apirest.backend.dtos.requests.expenses.ExpenseFilterRequest;
import com.apirest.backend.dtos.requests.expenses.UpdateExpenseRequest;
import com.apirest.backend.dtos.responses.expenses.DetailExpenseResponse;
import com.apirest.backend.models.UserModel;
import com.apirest.backend.services.IExpenseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("api/expense")
public class ExpenseController {

    private final IExpenseService expenseService;

    public ExpenseController(IExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping("/create")
    public ResponseEntity<DetailExpenseResponse> createExpense(@AuthenticationPrincipal UserModel user, @Valid @RequestBody CreateExpenseRequest request) {
        DetailExpenseResponse response = expenseService.createExpense(user, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/list")
    public ResponseEntity<List<DetailExpenseResponse>> listExpenses(@AuthenticationPrincipal UserModel user, @Valid @ModelAttribute ExpenseFilterRequest filter) {
        List<DetailExpenseResponse> response = expenseService.listExpenses(user.getId(), filter);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DetailExpenseResponse> getExpense(@AuthenticationPrincipal UserModel user, @PathVariable Long id) {
        DetailExpenseResponse response = expenseService.getExpense(user.getId(), id);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DetailExpenseResponse> updateExpense(@AuthenticationPrincipal UserModel user, @PathVariable Long id, @Valid @RequestBody UpdateExpenseRequest request) {
        DetailExpenseResponse response = expenseService.updateExpense(user.getId(), id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(@AuthenticationPrincipal UserModel user, @PathVariable Long id) {
        expenseService.deleteExpense(user.getId(), id);
        return ResponseEntity.noContent().build();
    }
}
