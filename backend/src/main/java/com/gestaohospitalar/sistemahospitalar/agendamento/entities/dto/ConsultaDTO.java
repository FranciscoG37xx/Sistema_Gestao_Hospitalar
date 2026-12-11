package com.gestaohospitalar.sistemahospitalar.agendamento.entities.dto;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoConsulta;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Especialidade;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

public class ConsultaDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private EstadoConsulta estado;
    private Long medicoId;
    private String medico;
    private Set<String> especialidades = new HashSet<>();
    private Long vagaId;
    private LocalDateTime horarioConsulta;
    private LocalDateTime fimConsulta;

    public ConsultaDTO() {}

    public ConsultaDTO(Consulta obj) {
        this.id = obj.getId();
        this.estado = obj.getEstado();
        this.medicoId = obj.getMedico().getId();
        this.medico = obj.getMedico().getNome();
        for (Especialidade especialidade : obj.getMedico().getEspecialidade()) {
            especialidades.add(especialidade.getNome());
        }
        this.vagaId = obj.getVaga().getId();
        this.horarioConsulta = obj.getVaga().getInicio();
        this.fimConsulta = obj.getVaga().getFim();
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

    public Long getMedicoId() {
        return medicoId;
    }

    public void setMedicoId(Long medicoId) {
        this.medicoId = medicoId;
    }

    public String getMedico() {
        return medico;
    }

    public void setMedico(String medico) {
        this.medico = medico;
    }

    public Set<String> getEspecialidades() {
        return especialidades;
    }

    public void setEspecialidades(Set<String> especialidades) {
        this.especialidades = especialidades;
    }

    public Long getVagaId() {
        return vagaId;
    }

    public void setVagaId(Long vagaId) {
        this.vagaId = vagaId;
    }

    public LocalDateTime getHorarioConsulta() {
        return horarioConsulta;
    }

    public void setHorarioConsulta(LocalDateTime horarioConsulta) {
        this.horarioConsulta = horarioConsulta;
    }

    public LocalDateTime getFimConsulta() {
        return fimConsulta;
    }

    public void setFimConsulta(LocalDateTime fimConsulta) {
        this.fimConsulta = fimConsulta;
    }
}
