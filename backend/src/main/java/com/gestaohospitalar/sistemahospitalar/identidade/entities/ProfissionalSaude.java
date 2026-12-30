package com.gestaohospitalar.sistemahospitalar.identidade.entities;

import com.gestaohospitalar.sistemahospitalar.clinico.entities.AtribuicaoClinica;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.enums.Perfil;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;

import java.util.HashSet;
import java.util.Set;

@Entity
abstract public class ProfissionalSaude extends Utilizador {

    @jakarta.persistence.Column(name = "numero_cedula", nullable = false, length = 20, unique = true)
    private String numeroCedula;

    @OneToMany(mappedBy = "profissionalSaude")
    private Set<AtribuicaoClinica> atribuicaoClinica = new HashSet<>();

    public ProfissionalSaude() {}

    public ProfissionalSaude(Long id, String nome, String email, String passwordHash, boolean ativo, Perfil perfil, String numeroCelula) {
        super(id, nome, email, passwordHash, ativo, perfil);
        this.numeroCedula = numeroCelula;
    }

    public String getNumeroCelula() {
        return numeroCedula;
    }

    public Set<AtribuicaoClinica> getAtribuicaoClinica() {
        return atribuicaoClinica;
    }

    public void setNumeroCelula(String numeroCelula) {
        this.numeroCedula = numeroCelula;
    }
}
