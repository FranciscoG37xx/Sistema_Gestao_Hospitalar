package com.gestaohospitalar.sistemahospitalar.agendamento.service;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Vaga;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoVaga;
import com.gestaohospitalar.sistemahospitalar.exceptions.services.VagaIndisponivelException;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Paciente;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ConsultaConcorrenciaTest extends AgendamentoTestBase {

    @Autowired
    private PlatformTransactionManager transactionManager;

    /** Two patients book the same slot at the same moment: exactly one booking is confirmed. */
    @Test
    void duasThreadsMarcamAMesmaVaga() throws Exception {
        Vaga vaga = novaVaga(daquiA(5), EstadoVaga.LIVRE);
        Paciente p1 = paciente;
        Paciente p2 = outroPaciente;

        CyclicBarrier partida = new CyclicBarrier(2);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<Future<Object>> resultados = new ArrayList<>();
            for (Paciente p : List.of(p1, p2)) {
                resultados.add(executor.submit(() -> {
                    partida.await();
                    try {
                        return consultaService.schedule(vaga.getId(), p.getId());
                    } catch (RuntimeException e) {
                        return e;
                    }
                }));
            }

            int sucessos = 0;
            int indisponiveis = 0;
            for (Future<Object> f : resultados) {
                Object r = f.get(30, TimeUnit.SECONDS);
                if (r instanceof VagaIndisponivelException) {
                    indisponiveis++;
                } else if (r instanceof Throwable t) {
                    fail("Unexpected exception: " + t);
                } else {
                    sucessos++;
                }
            }

            assertEquals(1, sucessos);
            assertEquals(1, indisponiveis);
            assertEquals(1, consultaRepo.countByVagaId(vaga.getId()));
            assertEquals(EstadoVaga.OCUPADA, recarregar(vaga).getEstado());
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * Deterministic version of the race: transaction A reads the slot while it is still free,
     * transaction B books it and commits, then A tries to book with its stale copy.
     * The @Version check must reject A and roll back its appointment.
     */
    @Test
    void conflitoDeVersaoDevolveVagaIndisponivel() {
        Vaga vaga = novaVaga(daquiA(6), EstadoVaga.LIVRE);
        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        ExecutorService outraThread = Executors.newSingleThreadExecutor();

        try {
            assertThrows(VagaIndisponivelException.class, () -> tx.executeWithoutResult(status -> {
                // A: load the slot while it is still LIVRE (version 0) into this transaction.
                Vaga copiaDesatualizada = vagaRepo.findById(vaga.getId()).orElseThrow();
                assertEquals(EstadoVaga.LIVRE, copiaDesatualizada.getEstado());

                // B: another patient books and commits in its own transaction.
                try {
                    outraThread.submit(() -> consultaService.schedule(vaga.getId(), outroPaciente.getId())).get(30, TimeUnit.SECONDS);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }

                // A: tries to book using the stale copy.
                consultaService.schedule(vaga.getId(), paciente.getId());
            }));
        } finally {
            outraThread.shutdownNow();
        }

        assertEquals(1, consultaRepo.countByVagaId(vaga.getId()));
        assertEquals(EstadoVaga.OCUPADA, recarregar(vaga).getEstado());
        assertTrue(consultaService.findByPacienteId(paciente.getId()).isEmpty());
    }
}
