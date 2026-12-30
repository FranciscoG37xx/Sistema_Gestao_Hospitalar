package com.gestaohospitalar.sistemahospitalar.prescricao.entities;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
public class LinhaPrescricao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 50)
    private String dose;
    @Column(nullable = false, length = 150)
    private String posologia;
    @Column(name = "duracao_dias", nullable = false)
    private int duracaoDias;

    @ManyToOne
    @JoinColumn(name = "prescricao_id", nullable = false)
    private Prescricao prescricao;

    @ManyToOne
    @JoinColumn(name = "medicamento_id", nullable = false)
    private Medicamento medicamento;

    public LinhaPrescricao() {
    }

    public LinhaPrescricao(Long id, String dose, String posologia, int duracaoDias, Prescricao prescricao, Medicamento medicamento) {
        this.id = id;
        this.dose = dose;
        this.posologia = posologia;
        this.duracaoDias = duracaoDias;
        this.prescricao = prescricao;
        this.medicamento = medicamento;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDose() {
        return dose;
    }

    public void setDose(String dose) {
        this.dose = dose;
    }

    public String getPosologia() {
        return posologia;
    }

    public void setPosologia(String posologia) {
        this.posologia = posologia;
    }

    public int getDuracaoDias() {
        return duracaoDias;
    }

    public void setDuracaoDias(int duracaoDias) {
        this.duracaoDias = duracaoDias;
    }

    public Prescricao getPrescricao() {
        return prescricao;
    }

    public void setPrescricao(Prescricao prescricao) {
        this.prescricao = prescricao;
    }

    public Medicamento getMedicamento() {
        return medicamento;
    }

    public void setMedicamento(Medicamento medicamento) {
        this.medicamento = medicamento;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        LinhaPrescricao that = (LinhaPrescricao) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
