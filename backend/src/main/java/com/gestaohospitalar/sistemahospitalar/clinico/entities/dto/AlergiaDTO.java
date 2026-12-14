package com.gestaohospitalar.sistemahospitalar.clinico.entities.dto;

import com.gestaohospitalar.sistemahospitalar.clinico.entities.Alergia;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.enums.Gravidade;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.Substancia;

public class AlergiaDTO {

    private Long id;
    private String substancia;
    private Gravidade gravidade;
    private String observacoes;

    public AlergiaDTO() {
    }

    public AlergiaDTO(Alergia obj) {
        this.id = obj.getId();
        this.substancia = obj.getSubstancia().getNome();
        this.gravidade = obj.getGravidade();
        this.observacoes = obj.getObservacoes();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSubstancia() {
        return substancia;
    }

    public void setSubstancia(String substancia) {
        this.substancia = substancia;
    }

    public Gravidade getGravidade() {
        return gravidade;
    }

    public void setGravidade(Gravidade gravidade) {
        this.gravidade = gravidade;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }
}
