package com.apirest.backend.repositories;

import com.apirest.backend.models.ExpenseModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;


@Repository
public interface IExpenseRepository extends JpaRepository<ExpenseModel, Long>, JpaSpecificationExecutor<ExpenseModel> {
}
