package com.gestaohospitalar.sistemahospitalar.clinico.entities;

import com.gestaohospitalar.sistemahospitalar.identidade.entities.Paciente;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.Prescricao;
import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
public class ProcessoClinico implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 20, unique = true)
    private String numeroProcesso;
    @Column(nullable = false)
    private LocalDate dataAbertura;

    @OneToOne(optional = false)
    @JoinColumn(name = "paciente_id", nullable = false, unique = true)
    private Paciente paciente;

    @OneToMany(mappedBy = "processoClinico")
    private Set<NotaClinica> notaClinica = new HashSet<>();

    @OneToMany(mappedBy = "processoClinico")
    private Set<Alergia> alergia = new HashSet<>();

    @OneToMany(mappedBy = "processoClinico")
    private Set<AtribuicaoClinica> atribuicaoClinica = new HashSet<>();

    @OneToMany(mappedBy = "processoClinico")
    private Set<Diagnostico> diagnostico = new HashSet<>();

    @OneToMany(mappedBy = "processoClinico")
    private Set<Prescricao> prescricao = new HashSet<>();

    public ProcessoClinico() {
    }

    public ProcessoClinico(Long id, String numeroProcesso, LocalDate dataAbertura) {
        this.id = id;
        this.numeroProcesso = numeroProcesso;
        this.dataAbertura = dataAbertura;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumeroProcesso() {
        return numeroProcesso;
    }

    public void setNumeroProcesso(String numeroProcesso) {
        this.numeroProcesso = numeroProcesso;
    }

    public LocalDate getDataAbertura() {
        return dataAbertura;
    }

    public void setDataAbertura(LocalDate dataAbertura) {
        this.dataAbertura = dataAbertura;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
        if (paciente != null && paciente.getProcessoClinico() != this) {
            paciente.setProcessoClinico(this);
        }
    }

    public Set<NotaClinica> getNotaClinica() {
        return notaClinica;
    }

    public Set<Alergia> getAlergia() {
        return alergia;
    }

    public Set<AtribuicaoClinica> getAtribuicaoClinica() {
        return atribuicaoClinica;
    }

    public Set<Diagnostico> getDiagnostico() {
        return diagnostico;
    }

    public Set<Prescricao> getPrescricao() {
        return prescricao;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ProcessoClinico that = (ProcessoClinico) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
