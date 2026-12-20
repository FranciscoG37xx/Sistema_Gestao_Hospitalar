package com.gestaohospitalar.sistemahospitalar.agendamento.entities.dto;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.HorarioTrabalho;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.LocalTime;

public class HorarioTrabalhoDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private DayOfWeek diaSemana;
    private LocalTime horaInicio;
    private LocalTime horaFim;
    private int duracaoConsulta;

    public HorarioTrabalhoDTO() {}

    public HorarioTrabalhoDTO(HorarioTrabalho obj) {
        this.id = obj.getId();
        this.diaSemana = obj.getDiaSemana();
        this.horaInicio = obj.getHoraInicio();
        this.horaFim = obj.getHoraFim();
        this.duracaoConsulta = obj.getDuracaoConsulta();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public DayOfWeek getDiaSemana() {
        return diaSemana;
    }

    public void setDiaSemana(DayOfWeek diaSemana) {
        this.diaSemana = diaSemana;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public LocalTime getHoraFim() {
        return horaFim;
    }

    public void setHoraFim(LocalTime horaFim) {
        this.horaFim = horaFim;
    }

    public int getDuracaoConsulta() {
        return duracaoConsulta;
    }

    public void setDuracaoConsulta(int duracaoConsulta) {
        this.duracaoConsulta = duracaoConsulta;
    }
}
