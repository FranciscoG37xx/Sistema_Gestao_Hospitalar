package com.gestaohospitalar.sistemahospitalar.exceptions.services;

public class AcessoNegadoException extends RuntimeException {

    public AcessoNegadoException() {
        super("You can only change your own appointments");
    }
}
