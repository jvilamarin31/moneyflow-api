package com.apirest.backend.exceptions;

public class ExpenseNotFoundException extends RuntimeException {
    public ExpenseNotFoundException(Long message) {
        super("El gasto con credencial: " + message + " no ha sido encontrado. ");
    }
}
