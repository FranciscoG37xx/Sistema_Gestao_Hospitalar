package com.gestaohospitalar.sistemahospitalar.identidade.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.HorarioTrabalho;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Vaga;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.Diagnostico;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.NotaClinica;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.RevisaoNota;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.enums.Perfil;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.Prescricao;
import com.gestaohospitalar.sistemahospitalar.validacao.entities.AlertaClinico;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;

import java.util.HashSet;
import java.util.Set;

@Entity
public class Medico extends ProfissionalSaude{


        @ManyToMany
        @JoinTable(
            name = "medico_especialidade",
            joinColumns = @JoinColumn(name = "medico_id"),
            inverseJoinColumns = @JoinColumn(name = "especialidade_id")
        )
    private Set<Especialidade> especialidade = new HashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "medico")
    private Set<Vaga> vaga = new HashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "medico")
    private Set<HorarioTrabalho> horarioTrabalho = new HashSet<>();

    @OneToMany(mappedBy = "medico")
    private Set<Consulta> consulta = new HashSet<>();

    @OneToMany(mappedBy = "medico")
    private Set<NotaClinica> notaClinica = new HashSet<>();

    @OneToMany(mappedBy = "medico")
     private Set<RevisaoNota> revisaoNota = new HashSet<>();

    @OneToMany(mappedBy = "medico")
    private Set<Diagnostico> diagnostico = new HashSet<>();

    @OneToMany(mappedBy = "medico")
    private Set<Prescricao> prescricao = new HashSet<>();

    @OneToMany(mappedBy = "medico")
    private Set<AlertaClinico> alertaClinico = new HashSet<>();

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

    public Set<NotaClinica> getNotaClinica() {
        return notaClinica;
    }

    public Set<RevisaoNota> getRevisaoNota() {
        return revisaoNota;
    }

    public Set<Diagnostico> getDiagnostico() {
        return diagnostico;
    }

    public Set<Consulta> getConsulta() {
        return consulta;
    }

    public Set<Prescricao> getPrescricao() {
        return prescricao;
    }

    public Set<AlertaClinico> getAlertaClinico() {
        return alertaClinico;
    }
}
