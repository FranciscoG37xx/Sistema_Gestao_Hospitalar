package com.gestaohospitalar.sistemahospitalar.clinico.entities;

import com.gestaohospitalar.sistemahospitalar.identidade.entities.Medico;
import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
public class RevisaoNota implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "texto_anterior", nullable = false, columnDefinition = "TEXT")
    private String textoAnterior;
    @Column(name = "alterada_em", nullable = false)
    private LocalDateTime alteradaEm;

    @ManyToOne
    @JoinColumn(name = "nota_clinica_id", nullable = false)
    private NotaClinica notaClinica;

    @ManyToOne
    @JoinColumn(name = "medico_id")
    private Medico medico;

    public RevisaoNota() {
    }

    public RevisaoNota(String textoAnterior, LocalDateTime alteradaEm, NotaClinica notaClinica, Medico medico) {
        this.textoAnterior = textoAnterior;
        this.alteradaEm = alteradaEm;
        this.notaClinica = notaClinica;
        this.medico = medico;
    }

    public String getTextoAnterior() {
        return textoAnterior;
    }

    public void setTextoAnterior(String textoAnterior) {
        this.textoAnterior = textoAnterior;
    }

    public LocalDateTime getAlteradaEm() {
        return alteradaEm;
    }

    public void setAlteradaEm(LocalDateTime alteradaEm) {
        this.alteradaEm = alteradaEm;
    }

    public NotaClinica getNotaClinica() {
        return notaClinica;
    }

    public void setNotaClinica(NotaClinica notaClinica) {
        this.notaClinica = notaClinica;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Medico getMedico() {
        return medico;
    }

    public void setMedico(Medico medico) {
        this.medico = medico;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        RevisaoNota that = (RevisaoNota) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
