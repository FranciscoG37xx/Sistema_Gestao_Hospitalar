package com.gestaohospitalar.sistemahospitalar.validacao.entities.dto;

import com.gestaohospitalar.sistemahospitalar.prescricao.entities.Prescricao;
import com.gestaohospitalar.sistemahospitalar.validacao.entities.AlertaClinico;

import java.time.LocalDateTime;

public class AlertaClinicoDTO {

    private String justificacao;
    private String medico;
    private LocalDateTime confirmadoEm;


    public AlertaClinicoDTO() {}

    public AlertaClinicoDTO (AlertaClinico obj) {

        this.justificacao = obj.getJustificacao();
        this.medico = obj.getMedico().getNome();
        this.confirmadoEm = obj.getConfirmadoEm();
    }

    public String getJustificacao() {
        return justificacao;
    }

    public String getMedico() {
        return medico;
    }

    public LocalDateTime getConfirmadoEm() {
        return confirmadoEm;
    }
}
