package com.apirest.backend.services;

import com.apirest.backend.dtos.requests.expenses.ExpenseFilterRequest;
import com.apirest.backend.dtos.requests.reports.DistributionByCategoryRequest;
import com.apirest.backend.dtos.requests.reports.MonthlySummaryRequest;
import com.apirest.backend.dtos.requests.reports.TrendRequest;
import com.apirest.backend.dtos.responses.reports.CategoryAmountResponse;
import com.apirest.backend.dtos.responses.reports.DistributionByCategoryResponse;
import com.apirest.backend.dtos.responses.reports.MonthlySummaryResponse;
import com.apirest.backend.dtos.responses.reports.TrendMonthResponse;
import com.apirest.backend.models.ExpenseModel;
import com.apirest.backend.models.UserModel;
import com.apirest.backend.models.enums.CategoryExpense;
import com.apirest.backend.repositories.IExpenseRepository;
import com.apirest.backend.repositories.specifications.ExpenseSpecification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportServiceImp implements IReportService {

    private final IExpenseRepository expenseRepository;

    public ReportServiceImp(IExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    @Override
    public MonthlySummaryResponse getMonthlySummary(UserModel user, MonthlySummaryRequest request) {
        YearMonth yearMonth = resolveYearMonth(request.getYear(), request.getMonth());

        List<ExpenseModel> expenses = findByDateRange(user.getId(), yearMonth.atDay(1), yearMonth.atEndOfMonth());

        BigDecimal total = expenses.stream()
                .map(ExpenseModel::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long totalTransactions = expenses.size();

        BigDecimal averagePerDay = total.divide(
                BigDecimal.valueOf(yearMonth.lengthOfMonth()),
                2,
                RoundingMode.HALF_UP);

        Map.Entry<CategoryExpense, BigDecimal> topCategory = expenses.stream()
                .collect(Collectors.groupingBy(
                        ExpenseModel::getCategory,
                        Collectors.reducing(BigDecimal.ZERO, ExpenseModel::getAmount, BigDecimal::add)))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);

        return MonthlySummaryResponse.builder()
                .total(total)
                .averagePerDay(averagePerDay)
                .totalTransactions(totalTransactions)
                .topCategory(topCategory != null ? topCategory.getKey().name() : null)
                .topCategoryAmount(topCategory != null ? topCategory.getValue() : null)
                .currency(user.getDefaultCurrency().name())
                .build();
    }

    @Override
    public DistributionByCategoryResponse getDistributionByCategory(UserModel user, DistributionByCategoryRequest request) {
        YearMonth yearMonth = resolveYearMonth(request.getYear(), request.getMonth());

        List<ExpenseModel> expenses = findByDateRange(user.getId(), yearMonth.atDay(1), yearMonth.atEndOfMonth());

        Map<CategoryExpense, BigDecimal> byCategory = expenses.stream()
                .collect(Collectors.groupingBy(
                        ExpenseModel::getCategory,
                        Collectors.reducing(BigDecimal.ZERO, ExpenseModel::getAmount, BigDecimal::add)));

        BigDecimal total = byCategory.values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<CategoryAmountResponse> categories = byCategory.entrySet().stream()
                .map(entry -> CategoryAmountResponse.builder()
                        .category(entry.getKey().name())
                        .amount(entry.getValue())
                        .percentage(entry.getValue().multiply(BigDecimal.valueOf(100))
                                .divide(total, 2, RoundingMode.HALF_UP))
                        .build())
                .toList();

        return DistributionByCategoryResponse.builder()
                .categories(categories)
                .build();
    }

    @Override
    public List<TrendMonthResponse> getTrend(UserModel user, TrendRequest request) {
        YearMonth endMonth = request.getEndMonth() != null
                ? YearMonth.parse(request.getEndMonth())
                : YearMonth.now();
        YearMonth startMonth = request.getStartMonth() != null
                ? YearMonth.parse(request.getStartMonth())
                : endMonth.minusMonths(5);

        if (startMonth.isAfter(endMonth)) {
            throw new IllegalArgumentException("El mes de inicio no puede ser posterior al mes final.");
        }

        List<ExpenseModel> expenses = findByDateRange(user.getId(), startMonth.atDay(1), endMonth.atEndOfMonth());

        Map<YearMonth, BigDecimal> totalByMonth = expenses.stream()
                .collect(Collectors.groupingBy(
                        expense -> YearMonth.from(expense.getExpenseDate()),
                        Collectors.reducing(BigDecimal.ZERO, ExpenseModel::getAmount, BigDecimal::add)));

        List<TrendMonthResponse> trend = new ArrayList<>();
        BigDecimal previousMonthTotal = null;
        for (YearMonth month = startMonth; !month.isAfter(endMonth); month = month.plusMonths(1)) {
            BigDecimal total = totalByMonth.getOrDefault(month, BigDecimal.ZERO);

            BigDecimal change = null;
            if (previousMonthTotal != null && previousMonthTotal.compareTo(BigDecimal.ZERO) > 0) {
                change = total.subtract(previousMonthTotal)
                        .multiply(BigDecimal.valueOf(100))
                        .divide(previousMonthTotal, 2, RoundingMode.HALF_UP);
            }

            trend.add(TrendMonthResponse.builder()
                    .month(month.toString())
                    .total(total)
                    .change(change)
                    .build());

            previousMonthTotal = total;
        }

        return trend;
    }

    private YearMonth resolveYearMonth(Integer year, Integer month) {
        if (year != null && month != null) {
            return YearMonth.of(year, month);
        }
        return YearMonth.now();
    }

    private List<ExpenseModel> findByDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        ExpenseFilterRequest filter = new ExpenseFilterRequest();
        filter.setExpenseStartDate(startDate);
        filter.setExpenseEndDate(endDate);
        return expenseRepository.findAll(ExpenseSpecification.builderFilter(filter, userId));
    }
}
