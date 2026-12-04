package com.gestaohospitalar.sistemahospitalar.exceptions.services;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(Object id) {
        super("Resource not found! Id " + id);
    }
}
