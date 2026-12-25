package com.gestaohospitalar.sistemahospitalar.agendamento.service;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Vaga;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoConsulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoVaga;
import com.gestaohospitalar.sistemahospitalar.notificacoes.service.TarefasAgendadas;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class LembreteTest extends AgendamentoTestBase{
    @Autowired
    private TarefasAgendadas tarefasAgendadas ;

    @Test
    void enviaLembreteApenasParaConsultasAgendadasEm24h(){
        Vaga vagaA = novaVaga(LocalDateTime.now().plusHours(12) , EstadoVaga.OCUPADA);
        Vaga vagaB = novaVaga(LocalDateTime.now().plusDays(3) , EstadoVaga.OCUPADA);
        Vaga vagaC = novaVaga(LocalDateTime.now().plusHours(13) , EstadoVaga.OCUPADA) ;
        Consulta consultaA = consultaExistente(paciente, vagaA, EstadoConsulta.AGENDADA);
        Consulta consultaB = consultaExistente(paciente , vagaB , EstadoConsulta.AGENDADA);
        Consulta consultaC = consultaExistente(paciente , vagaC , EstadoConsulta.CANCELADA);
        tarefasAgendadas.enviarLembretes();
        tarefasAgendadas.enviarLembretes();
        assertTrue(recarregar(consultaA).isLembreteEnviado());
        assertFalse(recarregar(consultaB).isLembreteEnviado());
        assertFalse(recarregar(consultaC).isLembreteEnviado());


    }
}
