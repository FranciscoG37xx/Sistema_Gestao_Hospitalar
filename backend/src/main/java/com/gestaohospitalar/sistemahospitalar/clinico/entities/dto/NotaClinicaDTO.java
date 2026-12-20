package com.gestaohospitalar.sistemahospitalar.clinico.entities.dto;

import com.gestaohospitalar.sistemahospitalar.clinico.entities.NotaClinica;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Medico;

import java.io.Serializable;
import java.time.LocalDateTime;

public class NotaClinicaDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String texto;
    private LocalDateTime criadaEm;
    private String medico;

    public NotaClinicaDTO() {
    }

    public NotaClinicaDTO(NotaClinica obj) {
        this.id = obj.getId();
        this.texto = obj.getTexto();
        this.criadaEm = obj.getCriadaEm();
        this.medico = obj.getMedico().getNome();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public LocalDateTime getCriadaEm() {
        return criadaEm;
    }

    public void setCriadaEm(LocalDateTime criadaEm) {
        this.criadaEm = criadaEm;
    }

    public String getMedico() {
        return medico;
    }

    public void setMedico(String medico) {
        this.medico = medico;
    }
}
