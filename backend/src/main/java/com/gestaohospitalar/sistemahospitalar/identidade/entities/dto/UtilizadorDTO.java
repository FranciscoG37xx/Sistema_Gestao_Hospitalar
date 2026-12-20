package com.gestaohospitalar.sistemahospitalar.identidade.entities.dto;

import com.gestaohospitalar.sistemahospitalar.identidade.entities.Utilizador;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.enums.Perfil;

public class UtilizadorDTO {
    private Long id;
    private String nome;
    private Perfil perfil;


    public UtilizadorDTO() {}

    public UtilizadorDTO(Utilizador obj) {
        this.id = obj.getId();
        this.nome = obj.getNome();
        this.perfil = obj.getPerfil();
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

    public Perfil getPerfil() {
        return perfil;
    }

    public void setPerfil(Perfil perfil) {
        this.perfil = perfil;
    }
}
