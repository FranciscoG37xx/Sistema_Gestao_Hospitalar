package com.gestaohospitalar.sistemahospitalar.prescricao.entities;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
public class Medicamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    private String dosagem;
    private int doseMaxDiariaMg;

    @OneToMany(mappedBy = "medicamento")
    private Set<LinhaPrescricao> linhaPrescricao = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "tb_medicamento_substancia")
    private Set<Substancia> substancia = new HashSet<>();

    public Medicamento() {
    }

    public Medicamento(Long id, String nome, String dosagem, int doseMaxDiariaMg) {
        this.id = id;
        this.nome = nome;
        this.dosagem = dosagem;
        this.doseMaxDiariaMg = doseMaxDiariaMg;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDosagem() {
        return dosagem;
    }

    public int getDoseMaxDiariaMg() {
        return doseMaxDiariaMg;
    }

    public Set<LinhaPrescricao> getLinhaPrescricao() {
        return linhaPrescricao;
    }

    public Set<Substancia> getSubstancia() {
        return substancia;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setDosagem(String dosagem) {
        this.dosagem = dosagem;
    }

    public void setDoseMaxDiariaMg(int doseMaxDiariaMg) {
        this.doseMaxDiariaMg = doseMaxDiariaMg;
    }
}
