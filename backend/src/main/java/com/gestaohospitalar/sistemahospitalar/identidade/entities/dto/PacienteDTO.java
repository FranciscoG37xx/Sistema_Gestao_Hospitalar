package com.gestaohospitalar.sistemahospitalar.identidade.entities.dto;

import com.gestaohospitalar.sistemahospitalar.identidade.entities.Morada;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Paciente;

import java.io.Serializable;
import java.time.LocalDate;

public class PacienteDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String nome;
    private String numeroUtente;
    private LocalDate dataNascimento;
    private String nif;
    private Morada morada;

    public PacienteDTO() {}

    public PacienteDTO(Paciente obj) {
        this.id = obj.getId();
        this.nome = obj.getNome();
        this.numeroUtente = obj.getNumeroUtente();
        this.dataNascimento = obj.getDataNascimento();
        this.nif = obj.getNif();
        this.morada = obj.getMorada();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getNumeroUtente() {
        return numeroUtente;
    }

    public void setNumeroUtente(String numeroUtente) {
        this.numeroUtente = numeroUtente;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public String getNif() {
        return nif;
    }

    public void setNif(String nif) {
        this.nif = nif;
    }

    public Morada getMorada() {
        return morada;
    }

    public void setMorada(Morada morada) {
        this.morada = morada;
    }
}
