package com.gestaohospitalar.sistemahospitalar.agendamento.service;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.PedidoListaEspera;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Vaga;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoPedidoEspera;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoVaga;
import com.gestaohospitalar.sistemahospitalar.agendamento.repository.PedidoListaEsperaRepository;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Paciente;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
public class ListaEsperaTest extends AgendamentoTestBase{
    @Autowired
    private PedidoListaEsperaRepository repoEspera;

    @Test
    void vagaLibertadaVaiParaPedidoMaisAntigo(){
        Paciente pacienteC = novoPaciente();
        Vaga vaga = novaVaga(daquiA(3), EstadoVaga.LIVRE);
        Consulta consulta = consultaService.schedule(vaga.getId(), paciente.getId());
        PedidoListaEspera pedidoB = repoEspera.save(new PedidoListaEspera(null , LocalDate.now() , LocalDateTime.now().minusDays(2), LocalDate.now().plusDays(10) , EstadoPedidoEspera.ATIVO , outroPaciente , medico , null , null ));
        PedidoListaEspera pedidoC = repoEspera.save(new PedidoListaEspera(null , LocalDate.now() , LocalDateTime.now().minusDays(1), LocalDate.now().plusDays(10), EstadoPedidoEspera.ATIVO , pacienteC , medico , null , null ));
        consultaService.cancelSchedule(consulta.getId(), paciente.getId());
        assertEquals(EstadoVaga.OCUPADA, recarregar(vaga).getEstado());
        assertEquals(EstadoPedidoEspera.ATENDIDO,repoEspera.findById(pedidoB.getId()).orElseThrow().getEstado() );
        assertEquals(EstadoPedidoEspera.ATIVO,repoEspera.findById(pedidoC.getId()).orElseThrow().getEstado() );
    }
    @Test
    void consultaCanceladaVaiParaProximoDaFila(){
        Paciente pacienteC = novoPaciente();
        Vaga vaga = novaVaga(daquiA(3), EstadoVaga.LIVRE);
        Consulta consulta = consultaService.schedule(vaga.getId(), paciente.getId());
        PedidoListaEspera pedidoB = repoEspera.save(new PedidoListaEspera(null , LocalDate.now() , LocalDateTime.now().minusDays(2), LocalDate.now().plusDays(10) , EstadoPedidoEspera.ATIVO , outroPaciente , medico , null , null ));
        PedidoListaEspera pedidoC = repoEspera.save(new PedidoListaEspera(null , LocalDate.now() , LocalDateTime.now().minusDays(1), LocalDate.now().plusDays(10), EstadoPedidoEspera.ATIVO , pacienteC , medico , null , null ));
        consultaService.cancelSchedule(consulta.getId(), paciente.getId());
        assertEquals(EstadoVaga.OCUPADA, recarregar(vaga).getEstado());
        Consulta consultaB =  repoEspera.findById(pedidoB.getId()).orElseThrow().getConsulta();
        consultaService.cancelSchedule(consultaB.getId(), outroPaciente.getId());
        assertEquals(EstadoVaga.OCUPADA, recarregar(vaga).getEstado());
        assertEquals(EstadoPedidoEspera.ATENDIDO,repoEspera.findById(pedidoC.getId()).orElseThrow().getEstado() );

    }
}
