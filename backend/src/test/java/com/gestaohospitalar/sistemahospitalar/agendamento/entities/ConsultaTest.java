package com.gestaohospitalar.sistemahospitalar.agendamento.entities;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoConsulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoVaga;
import com.gestaohospitalar.sistemahospitalar.exceptions.services.ConsultaNaoAlteravelException;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Medico;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class ConsultaTest {

    private Medico medico(long id) {
        Medico medico = new Medico(null, "Medico " + id, "m" + id + "@test.pt", "x", true, "1");
        medico.setId(id);
        return medico;
    }

    private Vaga vaga(Medico medico, LocalDateTime inicio, EstadoVaga estado) {
        HorarioTrabalho horario = new HorarioTrabalho(null, DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(12, 0), 30, true, medico);
        return new Vaga(null, inicio, inicio.plusMinutes(30), estado, horario);
    }

    private Consulta consulta(EstadoConsulta estado, Vaga vaga) {
        return new Consulta(null, estado, LocalDateTime.now(), false, vaga, vaga.getMedico(), null);
    }

    @Test
    void novaConsultaNaoTemLembreteEnviado() {
        Consulta consulta = consulta(EstadoConsulta.AGENDADA, vaga(medico(1), LocalDateTime.now().plusDays(1), EstadoVaga.OCUPADA));
        assertFalse(new Consulta().isLembreteEnviado());
        assertFalse(consulta.isLembreteEnviado());
    }

    @Test
    void podeSerAlteradaSoSeAgendadaEFutura() {
        Medico m = medico(1);
        LocalDateTime amanha = LocalDateTime.now().plusDays(1);
        LocalDateTime ontem = LocalDateTime.now().minusDays(1);

        assertTrue(consulta(EstadoConsulta.AGENDADA, vaga(m, amanha, EstadoVaga.OCUPADA)).podeSerAlterada());
        assertFalse(consulta(EstadoConsulta.AGENDADA, vaga(m, ontem, EstadoVaga.OCUPADA)).podeSerAlterada());
        assertFalse(consulta(EstadoConsulta.REALIZADA, vaga(m, amanha, EstadoVaga.OCUPADA)).podeSerAlterada());
        assertFalse(consulta(EstadoConsulta.CANCELADA, vaga(m, amanha, EstadoVaga.LIVRE)).podeSerAlterada());
        assertFalse(consulta(EstadoConsulta.PRESENCA_CONFIRMADA, vaga(m, amanha, EstadoVaga.OCUPADA)).podeSerAlterada());
    }

    @Test
    void cancelarConsultaFuturaPassaACancelada() {
        Consulta consulta = consulta(EstadoConsulta.AGENDADA, vaga(medico(1), LocalDateTime.now().plusDays(1), EstadoVaga.OCUPADA));

        consulta.cancelar();

        assertEquals(EstadoConsulta.CANCELADA, consulta.getEstado());
    }

    @Test
    void cancelarConsultaPassadaRealizadaOuCanceladaFalha() {
        Medico m = medico(1);
        assertThrows(ConsultaNaoAlteravelException.class,
                () -> consulta(EstadoConsulta.AGENDADA, vaga(m, LocalDateTime.now().minusDays(1), EstadoVaga.OCUPADA)).cancelar());
        assertThrows(ConsultaNaoAlteravelException.class,
                () -> consulta(EstadoConsulta.REALIZADA, vaga(m, LocalDateTime.now().plusDays(1), EstadoVaga.OCUPADA)).cancelar());
        assertThrows(ConsultaNaoAlteravelException.class,
                () -> consulta(EstadoConsulta.CANCELADA, vaga(m, LocalDateTime.now().plusDays(1), EstadoVaga.LIVRE)).cancelar());
    }

    @Test
    void remarcarTrocaAVagaEDevolveAAnterior() {
        Medico m = medico(1);
        Vaga antiga = vaga(m, LocalDateTime.now().plusDays(1), EstadoVaga.OCUPADA);
        Vaga nova = vaga(m, LocalDateTime.now().plusDays(2), EstadoVaga.OCUPADA);
        Consulta consulta = consulta(EstadoConsulta.AGENDADA, antiga);

        Vaga devolvida = consulta.remarcar(nova);

        assertSame(antiga, devolvida);
        assertSame(nova, consulta.getVaga());
        assertEquals(EstadoConsulta.AGENDADA, consulta.getEstado());
    }

    @Test
    void remarcarParaOutroMedicoFalha() {
        Consulta consulta = consulta(EstadoConsulta.AGENDADA, vaga(medico(1), LocalDateTime.now().plusDays(1), EstadoVaga.OCUPADA));
        Vaga outraVaga = vaga(medico(2), LocalDateTime.now().plusDays(2), EstadoVaga.LIVRE);

        assertThrows(ConsultaNaoAlteravelException.class, () -> consulta.remarcar(outraVaga));
    }

    @Test
    void remarcarConsultaPassadaFalha() {
        Medico m = medico(1);
        Consulta consulta = consulta(EstadoConsulta.AGENDADA, vaga(m, LocalDateTime.now().minusDays(1), EstadoVaga.OCUPADA));

        assertThrows(ConsultaNaoAlteravelException.class, () -> consulta.remarcar(vaga(m, LocalDateTime.now().plusDays(1), EstadoVaga.LIVRE)));
    }

    @Test
    void confirmarPresencaEConcluir() {
        Consulta consulta = consulta(EstadoConsulta.AGENDADA, vaga(medico(1), LocalDateTime.now().plusDays(1), EstadoVaga.OCUPADA));

        consulta.confirmarPresenca();
        assertEquals(EstadoConsulta.PRESENCA_CONFIRMADA, consulta.getEstado());

        consulta.concluir();
        assertEquals(EstadoConsulta.REALIZADA, consulta.getEstado());

        assertThrows(IllegalStateException.class, consulta::confirmarPresenca);
    }
}
