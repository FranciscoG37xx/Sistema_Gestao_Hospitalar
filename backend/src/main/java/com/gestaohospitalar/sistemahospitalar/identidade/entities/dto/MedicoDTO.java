package com.gestaohospitalar.sistemahospitalar.identidade.entities.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Especialidade;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Medico;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

@JsonPropertyOrder({"id", "nome", "especialidades"})
public class MedicoDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String nome;
    private Set<String> especialidades = new HashSet<>();


    public MedicoDTO() {}

    public MedicoDTO(Medico obj) {
        this.id = obj.getId();
        this.nome = obj.getNome();
        for (Especialidade especialidade : obj.getEspecialidade()) {
            especialidades.add(especialidade.getNome());
        }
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

    public Set<String> getEspecialidades() {
        return especialidades;
    }
}
