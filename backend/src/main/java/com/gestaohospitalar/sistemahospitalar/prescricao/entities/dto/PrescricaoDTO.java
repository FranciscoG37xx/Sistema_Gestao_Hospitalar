package com.gestaohospitalar.sistemahospitalar.prescricao.entities.dto;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.ProcessoClinico;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Medico;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.LinhaPrescricao;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.Prescricao;
import com.gestaohospitalar.sistemahospitalar.prescricao.enums.EstadoPrescricao;
import com.gestaohospitalar.sistemahospitalar.validacao.entities.AlertaClinico;
import com.gestaohospitalar.sistemahospitalar.validacao.entities.dto.AlertaClinicoDTO;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

public class PrescricaoDTO {

    private Long id;
    private LocalDate validade;
    private EstadoPrescricao estado;
    private boolean renovavel;
    private Set<LinhaPrescricaoDTO> linhaPrescricaoDTO  = new HashSet<>();

    private Set<AlertaClinicoDTO> alertas = new HashSet<>();

    public PrescricaoDTO() {
    }

    public PrescricaoDTO(Prescricao obj) {
        this.id = obj.getId();
        this.validade = obj.getValidade();
        this.estado = obj.getEstado();
        this.renovavel = obj.isRenovavel();
        for(LinhaPrescricao lp : obj.getLinhaPrescricao()) {
            LinhaPrescricaoDTO lpDTO = new LinhaPrescricaoDTO(lp);
            linhaPrescricaoDTO.add(lpDTO);
        }
        for(AlertaClinico a : obj.getAlertaClinico()) {
            AlertaClinicoDTO alertasDTO = new AlertaClinicoDTO(a);
            alertas.add(alertasDTO);
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getValidade() {
        return validade;
    }

    public void setValidade(LocalDate validade) {
        this.validade = validade;
    }

    public EstadoPrescricao getEstado() {
        return estado;
    }

    public void setEstado(EstadoPrescricao estado) {
        this.estado = estado;
    }

    public boolean isRenovavel() {
        return renovavel;
    }

    public void setRenovavel(boolean renovavel) {
        this.renovavel = renovavel;
    }

    public Set<LinhaPrescricaoDTO> getLinhaPrescricaoDTO() {
        return linhaPrescricaoDTO;
    }

    public Set<AlertaClinicoDTO> getAlertas() {
        return alertas;
    }
}
