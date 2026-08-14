package com.apirest.backend.repositories.specifications;

import com.apirest.backend.dtos.requests.expenses.ExpenseFilterRequest;
import com.apirest.backend.models.ExpenseModel;
import com.apirest.backend.models.enums.CategoryExpense;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ExpenseSpecification {

    public static Specification<ExpenseModel> builderFilter(ExpenseFilterRequest request, Long userId) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            //1. Condición fija de seguridad de que solo sean los datos del usuario logueado
            predicates.add(cb.equal(root.get("user").get("id"), userId));

            //2. Condición opcional de incluir el filtro de categoria (pueden ser varias separadas por coma)
            if (request.getCategory() != null && !request.getCategory().isBlank()) {
                List<Predicate> categoryPredicates = new ArrayList<>();
                for (String category : request.getCategory().split(",")) {
                    CategoryExpense categoryEnum = CategoryExpense.fromValue(category.trim());
                    categoryPredicates.add(cb.equal(root.get("category"), categoryEnum));
                }
                predicates.add(cb.or(categoryPredicates.toArray(new Predicate[0])));
            }

            //3. Condición opcional de período predefinido (tiene prioridad sobre el rango custom)
            LocalDate startDate = null;
            LocalDate endDate = LocalDate.now();
            if (request.getExpensePeriod() != null) {
                switch (request.getExpensePeriod()) {
                    case "LAST_WEEK" -> startDate = endDate.minusWeeks(1);
                    case "LAST_MONTH" -> {
                        LocalDate firstDayCurrentMonth = endDate.withDayOfMonth(1);
                        startDate = firstDayCurrentMonth.minusMonths(1);
                        endDate = firstDayCurrentMonth.minusDays(1);
                    }
                    case "LAST_3_MONTHS" -> startDate = endDate.minusMonths(3);
                }
                predicates.add(cb.between(root.get("expenseDate"), startDate, endDate));
            } else if (request.getExpenseStartDate() != null || request.getExpenseEndDate() != null) {
                //4. Condición opcional de rango custom de fechas
                if (request.getExpenseStartDate() != null) {
                    startDate = request.getExpenseStartDate();
                } else {
                    startDate = endDate.minusYears(1);
                }
                if (request.getExpenseEndDate() != null) {
                    endDate = request.getExpenseEndDate();
                } else {
                    startDate.plusYears(1);
                }
                predicates.add(cb.between(root.get("expenseDate"), startDate, endDate));
            }

            //5. Condición opcional de incluir en el filtro rango de montos
            if (request.getMinAmount() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("amount"), request.getMinAmount()));
            }
            if (request.getMaxAmount() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("amount"), request.getMaxAmount()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
