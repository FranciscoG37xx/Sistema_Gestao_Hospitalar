package com.gestaohospitalar.sistemahospitalar.prescricao.entities.dto;

import com.gestaohospitalar.sistemahospitalar.prescricao.entities.LinhaPrescricao;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.Medicamento;
import jakarta.persistence.*;

import java.util.Objects;

public class LinhaPrescricaoDTO {


    private Long id;
    private String dose;
    private String posologia;
    private int duracaoDias;
    private String nomeMedicamento;
    private String dosagemMedicamento;
    private int doseMaxDiariaMg;
    private String justificacao;

    public LinhaPrescricaoDTO() {
    }

    public LinhaPrescricaoDTO(LinhaPrescricao obj) {
        this.id = obj.getId();
        this.dose = obj.getDose();
        this.posologia = obj.getPosologia();
        this.duracaoDias = obj.getDuracaoDias();
        this.nomeMedicamento = obj.getMedicamento().getNome();
        this.dosagemMedicamento = obj.getMedicamento().getDosagem();
        this.doseMaxDiariaMg = obj.getMedicamento().getDoseMaxDiariaMg();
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

    public String getNomeMedicamento() {
        return nomeMedicamento;
    }

    public void setNomeMedicamento(String nomeMedicamento) {
        this.nomeMedicamento = nomeMedicamento;
    }

    public String getDosagemMedicamento() {
        return dosagemMedicamento;
    }

    public void setDosagemMedicamento(String dosagemMedicamento) {
        this.dosagemMedicamento = dosagemMedicamento;
    }

    public int getDoseMaxDiariaMg() {
        return doseMaxDiariaMg;
    }

    public void setDoseMaxDiariaMg(int doseMaxDiariaMg) {
        this.doseMaxDiariaMg = doseMaxDiariaMg;
    }

    public String getJustificacao() {
        return justificacao;
    }
}
