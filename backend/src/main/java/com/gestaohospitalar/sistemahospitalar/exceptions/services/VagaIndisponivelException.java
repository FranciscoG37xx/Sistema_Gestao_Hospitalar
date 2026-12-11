package com.gestaohospitalar.sistemahospitalar.exceptions.services;

public class VagaIndisponivelException extends RuntimeException {

    public VagaIndisponivelException() {
        super("This slot is no longer available");
    }
}
