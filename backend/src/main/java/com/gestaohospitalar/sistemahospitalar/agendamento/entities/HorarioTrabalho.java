package com.gestaohospitalar.sistemahospitalar.agendamento.entities;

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
    private DayOfWeek diaSemana;
    private LocalTime horaInicio;
    private LocalTime horaFim;
    private int duracaoConsulta;
    private boolean ativo;

    @ManyToOne
    @JoinColumn(name = "medico_id")
    private Medico medico;

    @OneToMany(mappedBy = "horarioTrabalho")
    private Set<Vaga> vaga = new HashSet<>();

    private HorarioTrabalho() {}

    public HorarioTrabalho(DayOfWeek diaSemana, LocalTime horaInicio, LocalTime horaFim, int duracaoConsulta, boolean ativo, Medico medico) {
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

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        HorarioTrabalho that = (HorarioTrabalho) o;
        return duracaoConsulta == that.duracaoConsulta && ativo == that.ativo && diaSemana == that.diaSemana && Objects.equals(horaInicio, that.horaInicio) && Objects.equals(horaFim, that.horaFim);
    }

    @Override
    public int hashCode() {
        return Objects.hash(diaSemana, horaInicio, horaFim, duracaoConsulta, ativo);
    }
}
