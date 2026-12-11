package com.gestaohospitalar.sistemahospitalar.agendamento.entities;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoConsulta;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.NotaClinica;
import com.gestaohospitalar.sistemahospitalar.exceptions.services.ConsultaNaoAlteravelException;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Medico;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Paciente;
import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
public class Consulta implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private EstadoConsulta estado;
    private LocalDateTime criadaEm;
    private boolean lembreteEnviado;

    @ManyToOne
    @JoinColumn(name = "vaga_id")
    private Vaga vaga;

    @ManyToOne
    @JoinColumn(name = "medico_id")
    private Medico medico;

    @ManyToOne
    @JoinColumn(name = "paciente_id")
    private Paciente paciente;

    @OneToMany(mappedBy = "consulta")
    private Set<NotaClinica> notaClinica = new HashSet<>();

    public Consulta() {
    }

    public Consulta(Long id, EstadoConsulta estado, LocalDateTime criadaEm, boolean lembreteEnviado, Vaga vaga, Medico medico, Paciente paciente) {
        this.id = id;
        this.estado = estado;
        this.criadaEm = criadaEm;
        this.lembreteEnviado = lembreteEnviado;
        this.vaga = vaga;
        this.medico = medico;
        this.paciente = paciente;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public EstadoConsulta getEstado() {
        return estado;
    }

    public void setEstado(EstadoConsulta estado) {
        this.estado = estado;
    }

    public LocalDateTime getCriadaEm() {
        return criadaEm;
    }

    public void setCriadaEm(LocalDateTime criadaEm) {
        this.criadaEm = criadaEm;
    }

    public boolean isLembreteEnviado() {
        return lembreteEnviado;
    }

    public void setLembreteEnviado(boolean lembreteEnviado) {
        this.lembreteEnviado = lembreteEnviado;
    }

    public Vaga getVaga() {
        return vaga;
    }

    public void setVaga(Vaga vaga) {
        this.vaga = vaga;
    }

    public Medico getMedico() {
        return medico;
    }

    public void setMedico(Medico medico) {
        this.medico = medico;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public Set<NotaClinica> getNotaClinica() {
        return notaClinica;
    }

    // Only scheduled appointments whose slot has not started yet can be rescheduled or cancelled.
    public boolean podeSerAlterada() {
        return podeSerAlterada(LocalDateTime.now());
    }

    public boolean podeSerAlterada(LocalDateTime agora) {
        return estado == EstadoConsulta.AGENDADA && vaga != null && vaga.isFutura(agora);
    }

    // Links a new appointment to the slot it occupies (the slot itself is occupied by the caller).
    public void associarVaga(Vaga vaga) {
        this.vaga = vaga;
        this.medico = vaga.getMedico();
    }

    // Moves the appointment to another slot of the same doctor. Returns the previous slot so it can be released.
    public Vaga remarcar(Vaga novaVaga) {
        if (!podeSerAlterada()) {
            throw new ConsultaNaoAlteravelException();
        }
        if (medico == null || novaVaga.getMedico() == null || !Objects.equals(medico.getId(), novaVaga.getMedico().getId())) {
            throw new ConsultaNaoAlteravelException("Appointment can only be rescheduled to a slot of the same doctor");
        }
        Vaga anterior = this.vaga;
        this.vaga = novaVaga;
        return anterior;
    }

    public void cancelar() {
        if (!podeSerAlterada()) {
            throw new ConsultaNaoAlteravelException();
        }
        this.estado = EstadoConsulta.CANCELADA;
    }

    public void confirmarPresenca() {
        if (estado != EstadoConsulta.AGENDADA) {
            throw new IllegalStateException("Only scheduled appointments can have their attendance confirmed!");
        }
        this.estado = EstadoConsulta.PRESENCA_CONFIRMADA;
    }

    public void concluir() {
        if (estado != EstadoConsulta.AGENDADA && estado != EstadoConsulta.PRESENCA_CONFIRMADA) {
            throw new IllegalStateException("Only scheduled appointments can be completed!");
        }
        this.estado = EstadoConsulta.REALIZADA;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Consulta consulta = (Consulta) o;
        return Objects.equals(id, consulta.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
