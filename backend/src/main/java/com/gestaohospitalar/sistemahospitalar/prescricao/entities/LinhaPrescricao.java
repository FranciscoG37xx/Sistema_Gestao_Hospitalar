package com.gestaohospitalar.sistemahospitalar.prescricao.entities;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
public class LinhaPrescricao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String dose;
    private String posologia;
    private int duracaoDias;

    @ManyToOne
    @JoinColumn(name = "prescricao_id")
    private Prescricao prescricao;

    @ManyToOne
    @JoinColumn(name = "medicamento_id")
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
