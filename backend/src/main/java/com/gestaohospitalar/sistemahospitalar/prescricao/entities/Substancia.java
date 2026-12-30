package com.gestaohospitalar.sistemahospitalar.prescricao.entities;

import com.gestaohospitalar.sistemahospitalar.clinico.entities.Alergia;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
public class Substancia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 150, unique = true)
    private String nome;

    @ManyToMany(mappedBy = "substancia")
    private Set<Medicamento> medicamento = new HashSet<>();

    @OneToMany(mappedBy = "substancia")
    private Set<Alergia> alergia = new HashSet<>();

    public Substancia() {
    }

    public Substancia(Long id, String nome) {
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

    public Set<Medicamento> getMedicamento() {
        return medicamento;
    }

    public void setMedicamento(Set<Medicamento> medicamento) {
        this.medicamento = medicamento;
    }

    public Set<Alergia> getAlergia() {
        return alergia;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Substancia that = (Substancia) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
