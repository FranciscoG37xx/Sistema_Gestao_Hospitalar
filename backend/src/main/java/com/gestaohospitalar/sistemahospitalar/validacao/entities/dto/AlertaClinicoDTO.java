package com.gestaohospitalar.sistemahospitalar.validacao.entities.dto;

import com.gestaohospitalar.sistemahospitalar.prescricao.entities.Prescricao;
import com.gestaohospitalar.sistemahospitalar.validacao.entities.AlertaClinico;
import com.gestaohospitalar.sistemahospitalar.validacao.entities.enums.NivelAlerta;

import java.time.LocalDateTime;

public class AlertaClinicoDTO {

    private String justificacao;
    private String medico;
    private LocalDateTime confirmadoEm;
    private NivelAlerta nivelAlerta;
    private String regra;
    private String mensagem;



    public AlertaClinicoDTO() {}

    public AlertaClinicoDTO (AlertaClinico obj) {

        this.justificacao = obj.getJustificacao();
        if(obj.getMedico() != null) {
            this.medico = obj.getMedico().getNome();
        }
        this.confirmadoEm = obj.getConfirmadoEm();
        this.nivelAlerta = obj.getNivel();
        this.regra = obj.getRegra();
        this.mensagem = obj.getMensagem();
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

    public NivelAlerta getNivelAlerta() {
        return nivelAlerta;
    }

    public String getRegra() {
        return regra;
    }

    public String getMensagem() {
        return mensagem;
    }
}
