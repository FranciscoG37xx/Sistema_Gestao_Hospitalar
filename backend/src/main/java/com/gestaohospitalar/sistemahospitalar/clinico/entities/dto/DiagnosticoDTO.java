package com.gestaohospitalar.sistemahospitalar.clinico.entities.dto;

import com.gestaohospitalar.sistemahospitalar.clinico.entities.Diagnostico;

import java.time.LocalDate;

public class DiagnosticoDTO {

    private Long id;
    private String codigoCID;
    private String descricao;
    private LocalDate data;
    private String medico;

    public DiagnosticoDTO() {
    }

    public DiagnosticoDTO(Diagnostico obj) {
        this.id = obj.getId();
        this.codigoCID = obj.getCodigoCID();
        this.descricao = obj.getDescricao();
        this.data = obj.getData();
        this.medico = obj.getMedico().getNome();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigoCID() {
        return codigoCID;
    }

    public void setCodigoCID(String codigoCID) {
        this.codigoCID = codigoCID;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public String getMedico() {
        return medico;
    }

    public void setMedico(String medico) {
        this.medico = medico;
    }
}
