package com.gestaohospitalar.sistemahospitalar.clinico.entities;

import com.gestaohospitalar.sistemahospitalar.clinico.entities.enums.Gravidade;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.Substancia;
import jakarta.persistence.*;

import java.io.Serializable;
import java.util.Objects;

@Entity
public class Alergia implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Gravidade gravidade;
    @Column(length = 500)
    private String observacoes;

    @ManyToOne
    @JoinColumn(name = "processo_clinico_id", nullable = false)
    private ProcessoClinico processoClinico;

    @ManyToOne
    @JoinColumn(name = "substancia_id", nullable = false)
    private Substancia substancia;

    public Alergia() {
    }

    public Alergia(Long id, Gravidade gravidade, String observacoes, ProcessoClinico processoClinico) {
        this.id = id;
        this.gravidade = gravidade;
        this.observacoes = observacoes;
        this.processoClinico = processoClinico;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public ProcessoClinico getProcessoClinico() {
        return processoClinico;
    }

    public void setProcessoClinico(ProcessoClinico processoClinico) {
        this.processoClinico = processoClinico;
    }

    public Substancia getSubstancia() {
        return substancia;
    }

    public void setSubstancia(Substancia substancia) {
        this.substancia = substancia;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Alergia alergia = (Alergia) o;
        return Objects.equals(id, alergia.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
