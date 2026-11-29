package com.gestaohospitalar.sistemahospitalar.identidade.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.HorarioTrabalho;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Vaga;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.enums.Perfil;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;

import java.util.HashSet;
import java.util.Set;

@Entity
public class Medico extends ProfissionalSaude{


    @ManyToMany
    @JoinTable(name = "tb_medico_especialidade")
    private Set<Especialidade> especialidade = new HashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "medico")
    private Set<Vaga> vaga = new HashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "medico")
    private Set<HorarioTrabalho> horarioTrabalho = new HashSet<>();

    public Medico() {}

    public Medico(Long id, String nome, String email, String passwordHash, boolean ativo, String numeroCelula) {
        super(id, nome, email, passwordHash, ativo, Perfil.MEDICO, numeroCelula);
    }

    public Set<Especialidade> getEspecialidade() {
        return especialidade;
    }

    public Set<Vaga> getVaga() {
        return vaga;
    }

    public Set<HorarioTrabalho> getHorarioTrabalho() {
        return horarioTrabalho;
    }
}
