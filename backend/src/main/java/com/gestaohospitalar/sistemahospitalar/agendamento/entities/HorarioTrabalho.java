package com.gestaohospitalar.sistemahospitalar.agendamento.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Medico;
import jakarta.persistence.*;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
public class HorarioTrabalho implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    @Column(name = "dia_semana", nullable = false, length = 9)
    private DayOfWeek diaSemana;
    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;
    @Column(name = "hora_fim", nullable = false)
    private LocalTime horaFim;
    @Column(name = "duracao_consulta_min", nullable = false)
    private int duracaoConsulta;
    @Column(nullable = false)
    private boolean ativo;

    @ManyToOne
    @JoinColumn(name = "medico_id", nullable = false)
    private Medico medico;

    @JsonIgnore
    @OneToMany(mappedBy = "horarioTrabalho")
    private Set<Vaga> vaga = new HashSet<>();

    private HorarioTrabalho() {}

    public HorarioTrabalho(Long id, DayOfWeek diaSemana, LocalTime horaInicio, LocalTime horaFim, int duracaoConsulta, boolean ativo, Medico medico) {
        this.id = id;
        this.diaSemana = diaSemana;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
        this.duracaoConsulta = duracaoConsulta;
        this.ativo = ativo;
        this.medico = medico;
    }

    public Long getId() {
        return id;
    }

    public DayOfWeek getDiaSemana() {
        return diaSemana;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public LocalTime getHoraFim() {
        return horaFim;
    }

    public int getDuracaoConsulta() {
        return duracaoConsulta;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public Medico getMedico() {
        return medico;
    }

    public Set<Vaga> getVaga() {
        return vaga;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setDiaSemana(DayOfWeek diaSemana) {
        this.diaSemana = diaSemana;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public void setHoraFim(LocalTime horaFim) {
        this.horaFim = horaFim;
    }

    public void setDuracaoConsulta(int duracaoConsulta) {
        this.duracaoConsulta = duracaoConsulta;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public void setMedico(Medico medico) {
        this.medico = medico;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        HorarioTrabalho that = (HorarioTrabalho) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
