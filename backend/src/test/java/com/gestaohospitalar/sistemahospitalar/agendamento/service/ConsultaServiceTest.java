package com.gestaohospitalar.sistemahospitalar.agendamento.service;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.HorarioTrabalho;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Vaga;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoConsulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoVaga;
import com.gestaohospitalar.sistemahospitalar.exceptions.services.AcessoNegadoException;
import com.gestaohospitalar.sistemahospitalar.exceptions.services.ConsultaNaoAlteravelException;
import com.gestaohospitalar.sistemahospitalar.exceptions.services.ResourceNotFoundException;
import com.gestaohospitalar.sistemahospitalar.exceptions.services.VagaIndisponivelException;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Medico;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ConsultaServiceTest extends AgendamentoTestBase {

    // ---- Tarefa 18: marcar ----

    @Test
    void marcarVagaLivreCriaConsultaEOcupaVaga() {
        Vaga vaga = novaVaga(daquiA(3), EstadoVaga.LIVRE);

        Consulta consulta = consultaService.schedule(vaga.getId(), paciente.getId());

        assertNotNull(consulta.getId());
        assertEquals(EstadoConsulta.AGENDADA, consulta.getEstado());
        assertFalse(consulta.isLembreteEnviado());
        assertEquals(medico.getId(), consulta.getMedico().getId());
        assertEquals(EstadoVaga.OCUPADA, recarregar(vaga).getEstado());

        List<Consulta> doPaciente = consultaService.findByPacienteId(paciente.getId());
        assertTrue(doPaciente.stream().anyMatch(c -> c.getId().equals(consulta.getId())));
    }

    @Test
    void marcarVagaOcupadaFalha() {
        Vaga vaga = novaVaga(daquiA(3), EstadoVaga.LIVRE);
        consultaService.schedule(vaga.getId(), paciente.getId());

        assertThrows(VagaIndisponivelException.class, () -> consultaService.schedule(vaga.getId(), outroPaciente.getId()));
        assertEquals(1, consultaRepo.countByVagaId(vaga.getId()));
    }

    @Test
    void marcarVagaBloqueadaOuPassadaFalha() {
        Vaga bloqueada = novaVaga(daquiA(3), EstadoVaga.BLOQUEADA);
        Vaga passada = novaVaga(daquiA(-1), EstadoVaga.LIVRE);

        assertThrows(VagaIndisponivelException.class, () -> consultaService.schedule(bloqueada.getId(), paciente.getId()));
        assertThrows(VagaIndisponivelException.class, () -> consultaService.schedule(passada.getId(), paciente.getId()));
        assertEquals(0, consultaRepo.countByVagaId(bloqueada.getId()));
        assertEquals(EstadoVaga.LIVRE, recarregar(passada).getEstado());
    }

    @Test
    void marcarVagaInexistenteDevolveNotFound() {
        assertThrows(ResourceNotFoundException.class, () -> consultaService.schedule(-1L, paciente.getId()));
    }

    // ---- Tarefa 19: cancelar ----

    @Test
    void cancelarConsultaFuturaLibertaVagaEMantemHistorico() {
        Vaga vaga = novaVaga(daquiA(3), EstadoVaga.LIVRE);
        Consulta consulta = consultaService.schedule(vaga.getId(), paciente.getId());

        consultaService.cancelSchedule(consulta.getId(), paciente.getId());

        assertEquals(EstadoConsulta.CANCELADA, recarregar(consulta).getEstado());
        assertEquals(EstadoVaga.LIVRE, recarregar(vaga).getEstado());

        // The released slot is immediately bookable again.
        Consulta nova = consultaService.schedule(vaga.getId(), outroPaciente.getId());
        assertEquals(EstadoConsulta.AGENDADA, nova.getEstado());
    }

    @Test
    void cancelarConsultaPassadaFalha() {
        Vaga vaga = novaVaga(daquiA(-2), EstadoVaga.OCUPADA);
        Consulta consulta = consultaExistente(paciente, vaga, EstadoConsulta.AGENDADA);

        assertThrows(ConsultaNaoAlteravelException.class, () -> consultaService.cancelSchedule(consulta.getId(), paciente.getId()));
        assertEquals(EstadoConsulta.AGENDADA, recarregar(consulta).getEstado());
        assertEquals(EstadoVaga.OCUPADA, recarregar(vaga).getEstado());
    }

    @Test
    void cancelarConsultaRealizadaFalha() {
        Vaga vaga = novaVaga(daquiA(2), EstadoVaga.OCUPADA);
        Consulta consulta = consultaExistente(paciente, vaga, EstadoConsulta.REALIZADA);

        assertThrows(ConsultaNaoAlteravelException.class, () -> consultaService.cancelSchedule(consulta.getId(), paciente.getId()));
        assertEquals(EstadoConsulta.REALIZADA, recarregar(consulta).getEstado());
        assertEquals(EstadoVaga.OCUPADA, recarregar(vaga).getEstado());
    }

    @Test
    void cancelarConsultaDeOutroPacienteFalha() {
        Vaga vaga = novaVaga(daquiA(3), EstadoVaga.LIVRE);
        Consulta consulta = consultaService.schedule(vaga.getId(), paciente.getId());

        assertThrows(AcessoNegadoException.class, () -> consultaService.cancelSchedule(consulta.getId(), outroPaciente.getId()));
        assertEquals(EstadoConsulta.AGENDADA, recarregar(consulta).getEstado());
        assertEquals(EstadoVaga.OCUPADA, recarregar(vaga).getEstado());
    }

    // ---- Tarefa 19: remarcar ----

    @Test
    void remarcarComSucessoTrocaVagas() {
        Vaga antiga = novaVaga(daquiA(3), EstadoVaga.LIVRE);
        Vaga nova = novaVaga(daquiA(4), EstadoVaga.LIVRE);
        Consulta consulta = consultaService.schedule(antiga.getId(), paciente.getId());

        Consulta remarcada = consultaService.updateSchedule(consulta.getId(), nova.getId(), paciente.getId());

        assertEquals(consulta.getId(), remarcada.getId());
        Consulta reloaded = recarregar(consulta);
        assertEquals(nova.getId(), reloaded.getVaga().getId());
        assertEquals(EstadoConsulta.AGENDADA, reloaded.getEstado());
        assertEquals(EstadoVaga.OCUPADA, recarregar(nova).getEstado());
        assertEquals(EstadoVaga.LIVRE, recarregar(antiga).getEstado());
    }

    @Test
    void remarcarParaVagaOcupadaMantemOriginal() {
        Vaga original = novaVaga(daquiA(3), EstadoVaga.LIVRE);
        Vaga ocupada = novaVaga(daquiA(4), EstadoVaga.LIVRE);
        Consulta consulta = consultaService.schedule(original.getId(), paciente.getId());
        consultaService.schedule(ocupada.getId(), outroPaciente.getId());

        assertThrows(VagaIndisponivelException.class,
                () -> consultaService.updateSchedule(consulta.getId(), ocupada.getId(), paciente.getId()));

        Consulta reloaded = recarregar(consulta);
        assertEquals(original.getId(), reloaded.getVaga().getId());
        assertEquals(EstadoConsulta.AGENDADA, reloaded.getEstado());
        assertEquals(EstadoVaga.OCUPADA, recarregar(original).getEstado());
        assertEquals(1, consultaRepo.countByVagaId(ocupada.getId()));
    }

    @Test
    void remarcarParaOutroMedicoMantemOriginal() {
        Medico outroMedico = medicoRepo.save(new Medico(null, "Outro", "outro" + System.nanoTime() + "@test.pt", "x", true, "Z"));
        HorarioTrabalho outroHorario = horarioRepo.save(new HorarioTrabalho(null, DayOfWeek.FRIDAY, LocalTime.of(9, 0), LocalTime.of(12, 0), 30, true, outroMedico));
        Vaga original = novaVaga(daquiA(3), EstadoVaga.LIVRE);
        Vaga doOutroMedico = novaVaga(outroHorario, daquiA(4), EstadoVaga.LIVRE);
        Consulta consulta = consultaService.schedule(original.getId(), paciente.getId());

        assertThrows(ConsultaNaoAlteravelException.class,
                () -> consultaService.updateSchedule(consulta.getId(), doOutroMedico.getId(), paciente.getId()));

        assertEquals(original.getId(), recarregar(consulta).getVaga().getId());
        assertEquals(EstadoVaga.OCUPADA, recarregar(original).getEstado());
        assertEquals(EstadoVaga.LIVRE, recarregar(doOutroMedico).getEstado());
    }

    @Test
    void remarcarConsultaCanceladaFalha() {
        Vaga vaga = novaVaga(daquiA(3), EstadoVaga.LIVRE);
        Vaga nova = novaVaga(daquiA(4), EstadoVaga.LIVRE);
        Consulta consulta = consultaService.schedule(vaga.getId(), paciente.getId());
        consultaService.cancelSchedule(consulta.getId(), paciente.getId());

        assertThrows(ConsultaNaoAlteravelException.class,
                () -> consultaService.updateSchedule(consulta.getId(), nova.getId(), paciente.getId()));
        assertEquals(EstadoVaga.LIVRE, recarregar(nova).getEstado());
    }
}
