package com.gestaohospitalar.sistemahospitalar.validacao.entities;

import com.gestaohospitalar.sistemahospitalar.identidade.entities.Medico;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.Prescricao;
import com.gestaohospitalar.sistemahospitalar.validacao.entities.enums.NivelAlerta;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
public class AlertaClinico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 500)
    private String mensagem;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private NivelAlerta nivel;
    @Column(nullable = false, length = 60)
    private String regra;
    @Column(length = 1000)
    private String justificacao;
    @Column(name = "confirmado_em")
    private LocalDateTime confirmadoEm;

    @ManyToOne
    @JoinColumn(name = "prescricao_id", nullable = false)
    private Prescricao prescricao;

    @ManyToOne
    @JoinColumn(name = "justificado_por_id")
    private Medico medico;

    public AlertaClinico() {
    }

    public AlertaClinico(Long id, String mensagem, NivelAlerta nivel, String regra, String justificacao, LocalDateTime confirmadoEm, Prescricao prescricao, Medico medico) {
        this.id = id;
        this.mensagem = mensagem;
        this.nivel = nivel;
        this.regra = regra;
        this.justificacao = justificacao;
        this.confirmadoEm = confirmadoEm;
        this.prescricao = prescricao;
        this.medico = medico;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }

    public String getRegra() {
        return regra;
    }

    public void setRegra(String regra) {
        this.regra = regra;
    }

    public String getJustificacao() {
        return justificacao;
    }

    public void setJustificacao(String justificacao) {
        this.justificacao = justificacao;
    }

    public LocalDateTime getConfirmadoEm() {
        return confirmadoEm;
    }

    public void setConfirmadoEm(LocalDateTime confirmadoEm) {
        this.confirmadoEm = confirmadoEm;
    }

    public Prescricao getPrescricao() {
        return prescricao;
    }

    public void setPrescricao(Prescricao prescricao) {
        this.prescricao = prescricao;
    }

    public NivelAlerta getNivel() {
        return nivel;
    }

    public void setNivel(NivelAlerta nivel) {
        this.nivel = nivel;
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
        AlertaClinico that = (AlertaClinico) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
