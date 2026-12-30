package com.gestaohospitalar.sistemahospitalar.prescricao.entities;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.ProcessoClinico;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Medico;
import com.gestaohospitalar.sistemahospitalar.prescricao.enums.EstadoPrescricao;
import com.gestaohospitalar.sistemahospitalar.validacao.entities.AlertaClinico;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
public class Prescricao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "data_emissao")
    private LocalDateTime dataEmissao;
    private LocalDate validade;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private EstadoPrescricao estado;
    @Column(nullable = false)
    private boolean renovavel;

    @OneToMany(mappedBy = "prescricao")
    private Set<LinhaPrescricao> linhaPrescricao = new HashSet<>();

    @ManyToOne
    @JoinColumn(name = "consulta_id", nullable = false)
    private Consulta consulta;

    @ManyToOne
    @JoinColumn(name = "medico_id", nullable = false)
    private Medico medico;

    @ManyToOne
    @JoinColumn(name = "processo_clinico_id", nullable = false)
    private ProcessoClinico processoClinico;

    @OneToMany(mappedBy = "prescricao")
    private Set<AlertaClinico> alertaClinico = new HashSet<>();

    public Prescricao() {
    }

    public Prescricao(Long id, LocalDateTime dataEmissao, LocalDate validade, EstadoPrescricao estado, boolean renovavel, Consulta consulta, Medico medico, ProcessoClinico processoClinico) {
        this.id = id;
        this.dataEmissao = dataEmissao;
        this.validade = validade;
        this.estado = estado;
        this.renovavel = renovavel;
        this.consulta = consulta;
        this.medico = medico;
        this.processoClinico = processoClinico;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getDataEmissao() {
        return dataEmissao;
    }

    public void setDataEmissao(LocalDateTime dataEmissao) {
        this.dataEmissao = dataEmissao;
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

    public Set<LinhaPrescricao> getLinhaPrescricao() {
        return linhaPrescricao;
    }


    public Consulta getConsulta() {
        return consulta;
    }

    public void setConsulta(Consulta consulta) {
        this.consulta = consulta;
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

    public Set<AlertaClinico> getAlertaClinico() {
        return alertaClinico;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Prescricao that = (Prescricao) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
