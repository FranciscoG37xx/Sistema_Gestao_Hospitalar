package com.gestaohospitalar.sistemahospitalar.identidade.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import jakarta.persistence.*;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
public class Especialidade implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100, unique = true)
    private String nome;

    @JsonIgnore
    @OneToMany(mappedBy = "especialidade")
    private Set<Consulta> consulta = new HashSet<>();

    private Especialidade() {}

    public Especialidade(Long id, String nome) {
        this.id = id;
        this.nome = nome;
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

    public Set<Consulta> getConsulta() {
        return consulta;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;

        Especialidade that = (Especialidade) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

}
