package com.gestaohospitalar.sistemahospitalar.identidade.entities;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.ProcessoClinico;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.enums.Perfil;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Paciente extends Utilizador {

    @Column(name = "numero_utente", nullable = false, length = 20, unique = true)
    private String numeroUtente;
    @Column(name = "data_nascimento", nullable = false)
    private LocalDate dataNascimento;
    @Column(length = 9, unique = true)
    private String nif;
    @Column(length = 20)
    private String telefone;

    @Embedded
    private Morada morada;

    @OneToMany(mappedBy = "paciente")
    private Set<Consulta> consultas = new HashSet<>();

    @OneToOne(mappedBy = "paciente")
    private ProcessoClinico processoClinico;

    public Paciente() {}

    public Paciente(Long id, String nome, String email, String passwordHash, boolean ativo, String numeroUtente, LocalDate dataNascimento, String nif, Morada morada, ProcessoClinico processoClinico) {
        super(id, nome, email, passwordHash, ativo, Perfil.PACIENTE);
        this.numeroUtente = numeroUtente;
        this.dataNascimento = dataNascimento;
        this.nif = nif;
        this.morada = morada;
        setProcessoClinico(processoClinico);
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

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public Morada getMorada() {
        return morada;
    }

    public void setMorada(Morada morada) {
        this.morada = morada;
    }

    public Set<Consulta> getConsultas() {
        return consultas;
    }

    public ProcessoClinico getProcessoClinico() {
        return processoClinico;
    }

    public void setProcessoClinico(ProcessoClinico processoClinico) {
        this.processoClinico = processoClinico;
        if (processoClinico != null && processoClinico.getPaciente() != this) {
            processoClinico.setPaciente(this);
        }
    }
}

