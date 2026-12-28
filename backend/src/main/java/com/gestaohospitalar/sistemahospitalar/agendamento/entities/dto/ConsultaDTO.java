package com.gestaohospitalar.sistemahospitalar.agendamento.entities.dto;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Vaga;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoConsulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoVaga;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Especialidade;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Medico;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Set;

public class ConsultaDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private EstadoConsulta estado;
    private String medico;
    private LocalDateTime horarioConsulta;
    private String especialidade;

    public ConsultaDTO() {}

    public ConsultaDTO(Consulta obj) {
        this.id = obj.getId();
        this.estado = obj.getEstado();
        this.medico = obj.getMedico().getNome();
        this.horarioConsulta = obj.getVaga().getInicio();
        if (obj.getEspecialidade() != null) {
            this.especialidade = obj.getEspecialidade().getNome();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public EstadoConsulta getEstado() {
        return estado;
    }

    public void setEstado(EstadoConsulta estado) {
        this.estado = estado;
    }


    public String getMedico() {
        return medico;
    }

    public void setMedico(String medico) {
        this.medico = medico;
    }

    public LocalDateTime getHorarioConsulta() {
        return horarioConsulta;
    }

    public void setHorarioConsulta(LocalDateTime horarioConsulta) {
        this.horarioConsulta = horarioConsulta;
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(String especialidade) {
        this.especialidade = especialidade;
    }
}
