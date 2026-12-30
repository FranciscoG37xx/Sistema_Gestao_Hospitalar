package com.gestaohospitalar.sistemahospitalar.clinico.entities;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Medico;
import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
public class NotaClinica implements Serializable {
    private static final long serialVersionUID = 1L;


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String texto;
    @Column(name = "criada_em", nullable = false)
    private LocalDateTime criadaEm;

    @ManyToOne
    @JoinColumn(name = "medico_id", nullable = false)
    private Medico medico;

    @ManyToOne
    @JoinColumn(name = "processo_clinico_id", nullable = false)
    private ProcessoClinico processoClinico;

    @OneToMany(mappedBy = "notaClinica")
    private Set<RevisaoNota> revisaoNota = new HashSet<>();

    @ManyToOne
    @JoinColumn(name = "consulta_id")
    private Consulta consulta;

    public NotaClinica() {
    }

    public NotaClinica(Long id, String texto, LocalDateTime criadaEm, Medico medico, ProcessoClinico processoClinico, Consulta consulta) {
        this.id = id;
        this.texto = texto;
        this.criadaEm = criadaEm;
        this.medico = medico;
        this.processoClinico = processoClinico;
        this.consulta = consulta;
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

    public Medico getMedico() {
        return medico;
    }

    public void setMedico(Medico medico) {
        this.medico = medico;
    }

    public ProcessoClinico getProcessoClinico() {
        return processoClinico;
    }

    public void setProcessoClinico(ProcessoClinico processoClinico) {
        this.processoClinico = processoClinico;
    }

    public Set<RevisaoNota> getRevisaoNota() {
        return revisaoNota;
    }

    public Consulta getConsulta() {
        return consulta;
    }

    public void setConsulta(Consulta consulta) {
        this.consulta = consulta;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        NotaClinica that = (NotaClinica) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
