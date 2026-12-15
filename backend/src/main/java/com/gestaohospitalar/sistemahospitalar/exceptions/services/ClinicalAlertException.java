package com.gestaohospitalar.sistemahospitalar.exceptions.services;

import com.gestaohospitalar.sistemahospitalar.prescricao.entities.Prescricao;
import com.gestaohospitalar.sistemahospitalar.validacao.entities.AlertaClinico;
import com.gestaohospitalar.sistemahospitalar.validacao.entities.dto.AlertaClinicoDTO;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
