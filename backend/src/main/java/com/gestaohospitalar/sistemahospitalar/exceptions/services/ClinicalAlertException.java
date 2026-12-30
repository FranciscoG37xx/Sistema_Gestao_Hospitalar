package com.gestaohospitalar.sistemahospitalar.exceptions.services;

import com.gestaohospitalar.sistemahospitalar.validacao.entities.AlertaClinico;

import java.util.List;

public class ClinicalAlertException extends RuntimeException {

    private List<AlertaClinico> alertasClinico;

    public ClinicalAlertException(List<AlertaClinico> alertaClinico, String message) {
        super(message);
        this.alertasClinico = alertaClinico;
    }

    public List<AlertaClinico> getAlertasClinico() {
        return alertasClinico;
    }
}