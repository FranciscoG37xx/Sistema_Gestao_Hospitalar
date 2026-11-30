package com.gestaohospitalar.sistemahospitalar.agendamento.entities.dto;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Vaga;

import java.io.Serializable;
import java.time.LocalDateTime;

public class VagaDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private LocalDateTime inicio;
    private LocalDateTime fim;

    public VagaDTO() {}

    public VagaDTO(Vaga obj) {
        this.id = obj.getId();
        this.inicio = obj.getInicio();
        this.fim = obj.getFim();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public void setInicio(LocalDateTime inicio) {
        this.inicio = inicio;
    }

    public LocalDateTime getFim() {
        return fim;
    }

    public void setFim(LocalDateTime fim) {
        this.fim = fim;
    }
}
