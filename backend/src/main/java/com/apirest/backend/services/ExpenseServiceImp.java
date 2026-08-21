package com.apirest.backend.services;

import com.apirest.backend.dtos.requests.expenses.CreateExpenseRequest;
import com.apirest.backend.dtos.requests.expenses.ExpenseFilterRequest;
import com.apirest.backend.dtos.requests.expenses.UpdateExpenseRequest;
import com.apirest.backend.dtos.responses.expenses.DetailExpenseResponse;
import com.apirest.backend.exceptions.ExpenseNotFoundException;
import com.apirest.backend.exceptions.InvalidCredentialsException;
import com.apirest.backend.models.ExpenseModel;
import com.apirest.backend.models.UserModel;
import com.apirest.backend.models.enums.CategoryExpense;
import com.apirest.backend.repositories.IExpenseRepository;
import com.apirest.backend.repositories.specifications.ExpenseSpecification;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class ExpenseServiceImp implements IExpenseService {

    private final IExpenseRepository expenseRepository;

    public ExpenseServiceImp(IExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    private DetailExpenseResponse toResponse(ExpenseModel model) {
        return DetailExpenseResponse.builder()
                .id(model.getId())
                .title(model.getTitle())
                .amount(model.getAmount())
                .category(model.getCategory())
                .description(model.getDescription())
                .expenseDate(model.getExpenseDate())
                .build();
    }

    @Override
    public DetailExpenseResponse createExpense(UserModel user, CreateExpenseRequest request) {
        ExpenseModel expense = ExpenseModel.builder()
                .title(request.getTitle())
                .amount(request.getAmount())
                .category(CategoryExpense.valueOf(request.getCategory()))
                .expenseDate(request.getExpenseDate())
                .description(request.getDescription())
                .user(user)
                .build();

        ExpenseModel saved = expenseRepository.save(expense);
        return toResponse(saved);
    }

    @Override
    public List<DetailExpenseResponse> listExpenses(Long userId, ExpenseFilterRequest filter) {
        validateFilter(filter);

        return expenseRepository.findAll(
                        ExpenseSpecification.builderFilter(filter, userId),
                        Sort.by(Sort.Direction.DESC, "expenseDate")
                                .and(Sort.by(Sort.Direction.DESC, "createdAt")))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private void validateFilter(ExpenseFilterRequest filter) {
        if (filter.getMinAmount() != null && filter.getMaxAmount() != null
                && filter.getMinAmount().compareTo(filter.getMaxAmount()) > 0) {
            throw new IllegalArgumentException("El monto mínimo no puede ser mayor que el monto máximo.");
        }
        if (filter.getExpenseStartDate() != null && filter.getExpenseEndDate() != null
                && filter.getExpenseStartDate().isAfter(filter.getExpenseEndDate())) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la fecha fin.");
        }
    }

    @Override
    public DetailExpenseResponse getExpense(Long userId, Long expenseId) {
        Optional<ExpenseModel> expenseById = expenseRepository.findById(expenseId);
        if(expenseById.isEmpty()) {
            throw new ExpenseNotFoundException(expenseId);
        }
        ExpenseModel expenseExist = expenseById.get();
        if(!expenseExist.getUser().getId().equals(userId)) {
            throw new InvalidCredentialsException("El usuario con credencial: " + userId + " no es el dueño del gasto que se quiere visualizar. ");
        }

        return toResponse(expenseExist);

    }

    @Override
    public DetailExpenseResponse updateExpense(Long userId, Long expenseId, UpdateExpenseRequest request) {
        Optional<ExpenseModel> expenseById = expenseRepository.findById(expenseId);
        if(expenseById.isEmpty()) {
            throw new ExpenseNotFoundException(expenseId);
        }
        ExpenseModel expenseExist = expenseById.get();
        if(!expenseExist.getUser().getId().equals(userId)) {
            throw new InvalidCredentialsException("El usuario con credencial: " + userId + " no es el dueño del gasto que se quiere actualizar. ");
        }

        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            expenseExist.setTitle(request.getTitle());
        }
        if (request.getAmount() != null && request.getAmount().compareTo(BigDecimal.ZERO) > 0) {
            expenseExist.setAmount(request.getAmount());
        }
        if (request.getCategory() != null) {
            expenseExist.setCategory(CategoryExpense.valueOf(request.getCategory()));
        }
        if (request.getDescription() != null) {
            expenseExist.setDescription(request.getDescription());
        }
        if (request.getExpenseDate() != null) {
            expenseExist.setExpenseDate(request.getExpenseDate());
        }

        ExpenseModel updated = expenseRepository.save(expenseExist);
        return toResponse(updated);
    }

    @Override
    public void deleteExpense(Long userId, Long expenseId) {
        Optional<ExpenseModel> expenseById = expenseRepository.findById(expenseId);
        if(expenseById.isEmpty()) {
            throw new ExpenseNotFoundException(expenseId);
        }
        ExpenseModel expenseExist = expenseById.get();
        if(!expenseExist.getUser().getId().equals(userId)) {
            throw new InvalidCredentialsException("El usuario con credencial: " + userId + " no es el dueño del gasto que se quiere eliminar. ");
        }

        expenseRepository.delete(expenseExist);
    }


}
