package com.gestaohospitalar.sistemahospitalar.clinico.entities;

import com.gestaohospitalar.sistemahospitalar.identidade.entities.ProfissionalSaude;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Objects;

@Entity
public class AtribuicaoClinica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @jakarta.persistence.Column(nullable = false)
    private LocalDate dataInicio;
    private LocalDate dataFim;

    @ManyToOne
    @JoinColumn(name = "processo_clinico_id", nullable = false)
    private ProcessoClinico processoClinico;

    @ManyToOne
    @JoinColumn(name = "profissional_id", nullable = false)
    private ProfissionalSaude profissionalSaude;

    public AtribuicaoClinica() {
    }

    public AtribuicaoClinica(LocalDate dataInicio, LocalDate dataFim, ProcessoClinico processoClinico, ProfissionalSaude profissionalSaude) {
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.processoClinico = processoClinico;
        this.profissionalSaude = profissionalSaude;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDate dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public void setDataFim(LocalDate dataFim) {
        this.dataFim = dataFim;
    }

    public ProcessoClinico getProcessoClinico() {
        return processoClinico;
    }

    public void setProcessoClinico(ProcessoClinico processoClinico) {
        this.processoClinico = processoClinico;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ProfissionalSaude getProfissionalSaude() {
        return profissionalSaude;
    }

    public void setProfissionalSaude(ProfissionalSaude profissionalSaude) {
        this.profissionalSaude = profissionalSaude;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        AtribuicaoClinica that = (AtribuicaoClinica) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
