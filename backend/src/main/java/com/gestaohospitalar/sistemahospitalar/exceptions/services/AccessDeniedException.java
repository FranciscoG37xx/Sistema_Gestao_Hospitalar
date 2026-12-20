package com.gestaohospitalar.sistemahospitalar.exceptions.services;

public class AccessDeniedException extends RuntimeException {

    public AccessDeniedException(Object id) { super("Access denied!"); }
}
