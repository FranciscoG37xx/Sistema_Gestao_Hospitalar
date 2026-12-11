package com.gestaohospitalar.sistemahospitalar.agendamento.entities;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoVaga;
import com.gestaohospitalar.sistemahospitalar.exceptions.services.VagaIndisponivelException;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Medico;
import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
public class Vaga implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDateTime inicio;
    private LocalDateTime fim;
    @Enumerated(EnumType.STRING)
    private EstadoVaga estado;
    @Version
    private Long versao;

    @ManyToOne
    @JoinColumn(name = "medico_id")
    private Medico medico;

    @ManyToOne
    @JoinColumn(name = "horario_trabalho_id")
    private HorarioTrabalho horarioTrabalho;

    @OneToMany(mappedBy = "vaga")
    private Set<Consulta> consulta = new HashSet<>();

    public Vaga() {
    }

    public Vaga(Long id, LocalDateTime inicio, LocalDateTime fim, EstadoVaga estado, HorarioTrabalho horarioTrabalho) {
        this.id = id;
        this.inicio = inicio;
        this.fim = fim;
        this.estado = estado;
        this.horarioTrabalho = horarioTrabalho;
        this.medico = horarioTrabalho.getMedico();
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

    public EstadoVaga getEstado() {
        return estado;
    }

    public void setEstado(EstadoVaga estado) {
        this.estado = estado;
    }

    public Long getVersao() {
        return versao;
    }

    public Medico getMedico() {
        return medico;
    }

    public HorarioTrabalho getHorarioTrabalho() {
        return horarioTrabalho;
    }

    public void setHorarioTrabalho(HorarioTrabalho horarioTrabalho) {
        this.horarioTrabalho = horarioTrabalho;
    }

    public void setMedico(Medico medico) {
        this.medico = medico;
    }

    public Set<Consulta> getConsulta() {
        return consulta;
    }

    public boolean estaLivre() {
        return estado == EstadoVaga.LIVRE;
    }

    public boolean isFutura(LocalDateTime agora) {
        return inicio != null && inicio.isAfter(agora);
    }

    // Marks the slot as taken. The @Version field makes concurrent attempts on the same slot fail at flush time.
    public void ocupar() {
        if (!estaLivre()) {
            throw new VagaIndisponivelException();
        }
        this.estado = EstadoVaga.OCUPADA;
    }

    public void libertar() {
        if (estado != EstadoVaga.OCUPADA) {
            throw new IllegalStateException("Only an occupied slot can be released!");
        }
        this.estado = EstadoVaga.LIVRE;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Vaga vaga = (Vaga) o;
        return Objects.equals(id, vaga.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
