package com.gestaohospitalar.sistemahospitalar.agendamento.service;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VagaServiceTest {

    private static final LocalDate SEGUNDA = LocalDate.of(2026, 12, 14);
    private static final LocalDate FIM_4_SEMANAS = SEGUNDA.plusWeeks(4).minusDays(1);

    @Test
    void geraCincoVagasPorSegundaDuranteQuatroSemanas() {
        List<LocalDateTime> inicios = VagaService.calcularInicios(
                DayOfWeek.MONDAY, LocalTime.of(10, 10), LocalTime.of(12, 45), 30, SEGUNDA, FIM_4_SEMANAS);

        assertEquals(20, inicios.size());
        assertEquals(LocalDateTime.of(2026, 12, 14, 10, 10), inicios.get(0));
        assertEquals(LocalDateTime.of(2027, 1, 4, 12, 10), inicios.get(19));
    }

    @Test
    void soGeraNoDiaDaSemanaDoHorario() {
        List<LocalDateTime> inicios = VagaService.calcularInicios(
                DayOfWeek.WEDNESDAY, LocalTime.of(14, 0), LocalTime.of(16, 0), 20, SEGUNDA, FIM_4_SEMANAS);

        assertEquals(24, inicios.size());
        assertTrue(inicios.stream().allMatch(i -> i.getDayOfWeek() == DayOfWeek.WEDNESDAY));
    }

    @Test
    void ultimaConsultaTemDeCaberAntesDaHoraDeFim() {
        List<LocalDateTime> inicios = VagaService.calcularInicios(
                DayOfWeek.MONDAY, LocalTime.of(10, 10), LocalTime.of(12, 45), 30, SEGUNDA, SEGUNDA);

        assertEquals(List.of(
                LocalDateTime.of(2026, 12, 14, 10, 10),
                LocalDateTime.of(2026, 12, 14, 10, 40),
                LocalDateTime.of(2026, 12, 14, 11, 10),
                LocalDateTime.of(2026, 12, 14, 11, 40),
                LocalDateTime.of(2026, 12, 14, 12, 10)), inicios);
    }

    @Test
    void horarioInvalidoNaoGeraNada() {
        assertTrue(VagaService.calcularInicios(
                DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(12, 0), 0, SEGUNDA, FIM_4_SEMANAS).isEmpty());
        assertTrue(VagaService.calcularInicios(
                DayOfWeek.MONDAY, LocalTime.of(12, 0), LocalTime.of(9, 0), 30, SEGUNDA, FIM_4_SEMANAS).isEmpty());
    }
}