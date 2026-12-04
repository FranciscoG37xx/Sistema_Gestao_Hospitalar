package com.gestaohospitalar.sistemahospitalar.identidade.entities;

import com.gestaohospitalar.sistemahospitalar.identidade.entities.enums.Perfil;
import jakarta.persistence.Entity;

@Entity
abstract public class ProfissionalSaude extends Utilizador {

    private String numeroCedula;

    public ProfissionalSaude() {}

    public ProfissionalSaude(Long id, String nome, String email, String passwordHash, boolean ativo, Perfil perfil, String numeroCelula) {
        super(id, nome, email, passwordHash, ativo, perfil);
        this.numeroCedula = numeroCelula;
    }

    public String getNumeroCelula() {
        return numeroCedula;
    }

    public void setNumeroCelula(String numeroCelula) {
        this.numeroCedula = numeroCelula;
    }
}
