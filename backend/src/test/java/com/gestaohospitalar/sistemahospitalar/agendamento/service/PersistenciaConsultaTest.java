package com.gestaohospitalar.sistemahospitalar.agendamento.service;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoConsulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoVaga;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PersistenciaConsultaTest extends AgendamentoTestBase {
    @Test
    void marcarRecusarDuplicadoCancelarEApagar() {
        var vaga = novaVaga(daquiA(5), EstadoVaga.LIVRE);
        var consulta = consultaService.schedule(vaga.getId(), paciente.getId(), especialidade.getId());
        assertEquals(EstadoVaga.OCUPADA, recarregar(vaga).getEstado());
        assertEquals(especialidade.getId(), recarregar(consulta).getEspecialidade().getId());
        assertThrows(IllegalStateException.class, () ->
                consultaService.schedule(vaga.getId(), outroPaciente.getId(), especialidade.getId()));
        var erro = assertThrows(DataIntegrityViolationException.class, () ->
                consultaExistente(outroPaciente, vaga, EstadoConsulta.AGENDADA));
        assertTrue(erro.getMostSpecificCause().getMessage().contains("uq_consulta_vaga_ativa"));
        consultaService.cancelSchedule(consulta.getId());
        assertEquals(EstadoConsulta.CANCELADA, recarregar(consulta).getEstado());
        assertEquals(EstadoVaga.LIVRE, recarregar(vaga).getEstado());
        consultaRepo.deleteById(consulta.getId());
        assertFalse(consultaRepo.existsById(consulta.getId()));
    }
}
