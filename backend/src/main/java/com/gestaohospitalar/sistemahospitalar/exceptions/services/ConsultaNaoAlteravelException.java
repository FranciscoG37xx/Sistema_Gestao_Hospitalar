package com.gestaohospitalar.sistemahospitalar.exceptions.services;

public class ConsultaNaoAlteravelException extends RuntimeException {

    public ConsultaNaoAlteravelException() {
        super("Appointment cannot be changed: it is not scheduled or has already taken place");
    }

    public ConsultaNaoAlteravelException(String message) {
        super(message);
    }
}
