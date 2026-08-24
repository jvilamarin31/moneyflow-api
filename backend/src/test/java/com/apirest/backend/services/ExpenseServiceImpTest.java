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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class ExpenseServiceImpTest {

    @Mock
    private IExpenseRepository expenseRepository;

    @InjectMocks
    private ExpenseServiceImp expenseService;

    private final Long expenseId = 123L;

    private UserModel createUser() {
        return UserModel.builder()
                .id(147L)
                .email("test@gmail.com")
                .build();
    }
    private ExpenseModel createExpense() {
        return ExpenseModel.builder()
                .id(expenseId)
                .user(createUser())
                .title("test title.")
                .amount(new BigDecimal("123.45"))
                .category(CategoryExpense.OTHERS)
                .description("test description.")
                .expenseDate(LocalDate.of(2026,1,31))
                .build();
    }

    @Test
    void createExpense_shouldReturnDetailExpense() {
        //Given
        CreateExpenseRequest request = CreateExpenseRequest.builder()
                .title("test title.")
                .amount(new BigDecimal("123.45"))
                .category("OTHERS")
                .description("test description.")
                .expenseDate(LocalDate.of(2026,1,31))
                .build();

        when(expenseRepository.save(any(ExpenseModel.class)))
                .thenAnswer(invocation -> {
                    ExpenseModel saved = invocation.getArgument(0);
                    saved.setId(expenseId);
                    return saved;
                });

        //When
        DetailExpenseResponse response = expenseService.createExpense(createUser(), request);

        //Then
        assertNotNull(response);
        assertEquals(expenseId, response.getId());
        assertEquals(request.getTitle(),response.getTitle());
        assertEquals(request.getAmount(),response.getAmount());
        assertEquals((request.getDescription()),response.getDescription());
        assertEquals(request.getExpenseDate(),response.getExpenseDate());
        verify(expenseRepository,times(1)).save(any(ExpenseModel.class));
    }

    @Test
    void getExpense_shouldReturnDetailExpense() {
        //Given
        ExpenseModel expenseSaved = createExpense();
        Long userId = expenseSaved.getUser().getId();

        when(expenseRepository.findById(expenseId)).thenReturn(Optional.of(expenseSaved));

        //When
        DetailExpenseResponse response = expenseService.getExpense(userId,expenseId);

        //Then
        assertNotNull(response);
        assertEquals(response.getId(),expenseSaved.getId());
        assertEquals(response.getTitle(),expenseSaved.getTitle());
        assertEquals(response.getDescription(),expenseSaved.getDescription());
        assertEquals(response.getAmount(),expenseSaved.getAmount());
    }

    @Test
    void getExpense_whenExpenseIsNotFound_shouldThrowException() {
        //Given
        Long userId = createUser().getId();
        when(expenseRepository.findById(expenseId)).thenReturn(Optional.empty());

        //When y Then
        assertThrows(ExpenseNotFoundException.class, ()-> expenseService.getExpense(userId,expenseId));
    }

    @Test
    void getExpense_whenUserIsNotOwner_shouldThrowException() {
        //Given
        Long userId = 159L;
        ExpenseModel expenseSaved = createExpense();
        when(expenseRepository.findById(expenseId)).thenReturn(Optional.of(expenseSaved));
        //When y Then
        assertThrows(InvalidCredentialsException.class, ()-> expenseService.getExpense(userId,expenseId));
    }

    @Test
    void updateExpense_shouldReturnDetailExpense() {
        //Given
        UpdateExpenseRequest request = UpdateExpenseRequest.builder()
                .title("title update test")
                .amount(new BigDecimal(1245))
                .category("LEISURE")
                .expenseDate(LocalDate.of(2025,2,20))
                .description("new description")
                .build();
        ExpenseModel expenseSaved = createExpense();
        Long userId = expenseSaved.getUser().getId();
        when(expenseRepository.findById(expenseId)).thenReturn(Optional.of(expenseSaved));
        when(expenseRepository.save(any(ExpenseModel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        //When
        DetailExpenseResponse response = expenseService.updateExpense(userId, expenseId, request);

        //Then
        verify(expenseRepository, times(1)).save(any(ExpenseModel.class));
        assertNotNull(response);
        assertEquals(request.getTitle(),response.getTitle());
        assertEquals(request.getAmount(),response.getAmount());
        assertEquals(request.getDescription(),response.getDescription());
        assertEquals(request.getExpenseDate(),response.getExpenseDate());
    }

    @Test
    void updateExpense_whenOnlyTitleProvided_shouldKeepOtherFields() {
        //Given
        UpdateExpenseRequest request = UpdateExpenseRequest.builder()
                .title("only title changed")
                .build();
        ExpenseModel expenseSaved = createExpense();
        Long userId = expenseSaved.getUser().getId();
        when(expenseRepository.findById(expenseId)).thenReturn(Optional.of(expenseSaved));
        when(expenseRepository.save(any(ExpenseModel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        //When
        DetailExpenseResponse response = expenseService.updateExpense(userId, expenseId, request);

        //Then
        assertEquals("only title changed", response.getTitle());
        assertEquals("test description.", response.getDescription());
        assertEquals(new BigDecimal("123.45"), response.getAmount());
        assertEquals(CategoryExpense.OTHERS, response.getCategory());
        assertEquals(LocalDate.of(2026, 1, 31), response.getExpenseDate());
    }

    @Test
    void updateExpense_whenExpenseIsNotFound_shouldThrowException() {
        //Given
        UpdateExpenseRequest request = UpdateExpenseRequest.builder()
                .title("title update test")
                .amount(new BigDecimal(1245))
                .category("LEISURE")
                .expenseDate(LocalDate.of(2025,2,20))
                .description("new description")
                .build();
        Long userId = createUser().getId();
        when(expenseRepository.findById(expenseId)).thenReturn(Optional.empty());

        //When y Then
        assertThrows(ExpenseNotFoundException.class, () -> expenseService.updateExpense(userId, expenseId, request));
    }

    @Test
    void updateExpense_whenUserIsNotOwner_shouldThrowException() {
        //Given
        UpdateExpenseRequest request = UpdateExpenseRequest.builder()
                .title("title update test")
                .amount(new BigDecimal(1245))
                .category("LEISURE")
                .expenseDate(LocalDate.of(2025,2,20))
                .description("new description")
                .build();
        Long userId = 1529L;
        when(expenseRepository.findById(expenseId)).thenReturn(Optional.of(createExpense()));

        //When y Then
        assertThrows(InvalidCredentialsException.class, () -> expenseService.updateExpense(userId, expenseId, request));
    }

    @Test
    void deleteExpense_whenUserIsOwner_shouldDeleteExpense() {
        //Given
        ExpenseModel expenseSaved = createExpense();
        Long userId = expenseSaved.getUser().getId();
        when(expenseRepository.findById(expenseId)).thenReturn(Optional.of(expenseSaved));

        //When
        expenseService.deleteExpense(userId, expenseId);

        //Then
        verify(expenseRepository, times(1)).delete(any(ExpenseModel.class));
    }

    @Test
    void deleteExpense_whenExpenseIsNotFound_shouldThrowException() {
        //Given
        Long userId = createUser().getId();
        when(expenseRepository.findById(expenseId)).thenReturn(Optional.empty());

        //When y Then
        assertThrows(ExpenseNotFoundException.class, ()-> expenseService.deleteExpense(userId, expenseId));
        verify(expenseRepository, never()).delete(any(ExpenseModel.class));
    }

    @Test
    void deleteExpense_whenUserIsNotOwner_shouldThrowException() {
        //Given
        ExpenseModel expenseSaved = createExpense();
        Long userId = 1259L;
        when(expenseRepository.findById(expenseId)).thenReturn(Optional.of(expenseSaved));

        //When y Then
        assertThrows(InvalidCredentialsException.class, ()-> expenseService.deleteExpense(userId, expenseId));
        verify(expenseRepository, never()).delete(any(ExpenseModel.class));
    }

    @Test
    void listExpenses_shouldReturnFilteredList() {
        //Given
        ExpenseFilterRequest filter = new ExpenseFilterRequest();
        ExpenseModel expense1 = createExpense();
        ExpenseModel expense2 = createExpense();
        expense2.setId(999L);
        expense2.setTitle("second expense");
        when(expenseRepository.findAll(any(Specification.class), any(Sort.class)))
                .thenReturn(List.of(expense1, expense2));

        //When
        List<DetailExpenseResponse> response = expenseService.listExpenses(createUser().getId(), filter);

        //Then
        assertNotNull(response);
        assertEquals(2, response.size());
        assertEquals(expense1.getId(), response.get(0).getId());
        assertEquals(expense1.getTitle(), response.get(0).getTitle());
        assertEquals(expense2.getId(), response.get(1).getId());
        verify(expenseRepository, times(1)).findAll(any(Specification.class), any(Sort.class));
    }

    @Test
    void listExpenses_whenNoExpenses_shouldReturnEmptyList() {
        //Given
        ExpenseFilterRequest filter = new ExpenseFilterRequest();
        when(expenseRepository.findAll(any(Specification.class), any(Sort.class))).thenReturn(List.of());

        //When
        List<DetailExpenseResponse> response = expenseService.listExpenses(createUser().getId(), filter);

        //Then
        assertNotNull(response);
        assertTrue(response.isEmpty());
    }

    @Test
    void listExpenses_whenMinAmountGreaterThanMax_shouldThrowException() {
        //Given
        ExpenseFilterRequest filter = new ExpenseFilterRequest();
        filter.setMinAmount(new BigDecimal("100"));
        filter.setMaxAmount(new BigDecimal("50"));

        //When y Then
        assertThrows(IllegalArgumentException.class,
                () -> expenseService.listExpenses(createUser().getId(), filter));
        verify(expenseRepository, never()).findAll(any(Specification.class), any(Sort.class));
    }

    @Test
    void listExpenses_whenStartDateAfterEndDate_shouldThrowException() {
        //Given
        ExpenseFilterRequest filter = new ExpenseFilterRequest();
        filter.setExpenseStartDate(LocalDate.of(2026, 2, 1));
        filter.setExpenseEndDate(LocalDate.of(2026, 1, 1));

        //When y Then
        assertThrows(IllegalArgumentException.class,
                () -> expenseService.listExpenses(createUser().getId(), filter));
        verify(expenseRepository, never()).findAll(any(Specification.class), any(Sort.class));
    }


}
