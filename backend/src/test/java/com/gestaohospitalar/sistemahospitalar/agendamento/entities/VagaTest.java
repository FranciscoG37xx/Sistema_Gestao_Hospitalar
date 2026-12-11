package com.gestaohospitalar.sistemahospitalar.agendamento.entities;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoVaga;
import com.gestaohospitalar.sistemahospitalar.exceptions.services.VagaIndisponivelException;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Medico;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class VagaTest {

    private Vaga novaVaga(EstadoVaga estado, LocalDateTime inicio) {
        Medico medico = new Medico(null, "Medico", "m@test.pt", "x", true, "1");
        medico.setId(1L);
        HorarioTrabalho horario = new HorarioTrabalho(null, DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(12, 0), 30, true, medico);
        return new Vaga(null, inicio, inicio.plusMinutes(30), estado, horario);
    }

    @Test
    void ocuparVagaLivreMarcaComoOcupada() {
        Vaga vaga = novaVaga(EstadoVaga.LIVRE, LocalDateTime.now().plusDays(1));
        assertTrue(vaga.estaLivre());

        vaga.ocupar();

        assertEquals(EstadoVaga.OCUPADA, vaga.getEstado());
        assertFalse(vaga.estaLivre());
    }

    @Test
    void ocuparVagaOcupadaOuBloqueadaFalha() {
        assertThrows(VagaIndisponivelException.class, () -> novaVaga(EstadoVaga.OCUPADA, LocalDateTime.now().plusDays(1)).ocupar());
        assertThrows(VagaIndisponivelException.class, () -> novaVaga(EstadoVaga.BLOQUEADA, LocalDateTime.now().plusDays(1)).ocupar());
    }

    @Test
    void libertarVagaOcupadaVoltaALivre() {
        Vaga vaga = novaVaga(EstadoVaga.OCUPADA, LocalDateTime.now().plusDays(1));

        vaga.libertar();

        assertEquals(EstadoVaga.LIVRE, vaga.getEstado());
    }

    @Test
    void libertarVagaNaoOcupadaFalha() {
        assertThrows(IllegalStateException.class, () -> novaVaga(EstadoVaga.LIVRE, LocalDateTime.now().plusDays(1)).libertar());
    }

    @Test
    void isFuturaComparaComAgora() {
        LocalDateTime agora = LocalDateTime.now();
        assertTrue(novaVaga(EstadoVaga.LIVRE, agora.plusHours(1)).isFutura(agora));
        assertFalse(novaVaga(EstadoVaga.LIVRE, agora.minusHours(1)).isFutura(agora));
    }
}
