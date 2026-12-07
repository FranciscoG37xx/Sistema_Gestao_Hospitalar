package com.gestaohospitalar.sistemahospitalar.agendamento.service;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.HorarioTrabalho;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Vaga;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoVaga;
import com.gestaohospitalar.sistemahospitalar.agendamento.repository.HorarioTrabalhoRepository;
import com.gestaohospitalar.sistemahospitalar.agendamento.repository.VagaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class VagaService {

    public static final int SEMANAS_A_GERAR = 4;

    @Autowired
    private VagaRepository repo;

    @Autowired
    private HorarioTrabalhoRepository horarioTrabalhoRepo;

    public List<Vaga> findByMedicoIdAndEstadoAndInicioBetween(Long id, LocalDate data) {
        List<Vaga> obj = repo.findByMedicoIdAndEstadoAndInicioBetween(id, EstadoVaga.LIVRE, data.atStartOfDay(), data.atTime(LocalTime.MAX));
        return obj;
    }

    public Vaga findById(Long id) {
        Optional<Vaga> obj = repo.findById(id);
        return obj.get();
    }


    @Transactional
    public int gerarVagasProximas4Semanas(Long medicoId) {
        LocalDate hoje = LocalDate.now();
        LocalDate ultimoDia = hoje.plusWeeks(SEMANAS_A_GERAR).minusDays(1);
        return gerarVagas(medicoId, hoje, ultimoDia);
    }

    @Transactional
    public int gerarVagas(Long medicoId, LocalDate de, LocalDate ate) {
        List<HorarioTrabalho> horarios = horarioTrabalhoRepo.findByMedicoId(medicoId);

        Set<LocalDateTime> iniciosQueJaExistem = new HashSet<>();
        List<Vaga> existentes = repo.findByMedicoIdAndInicioBetween(
                medicoId, de.atStartOfDay(), ate.plusDays(1).atStartOfDay());
        for (Vaga vagaExistente : existentes) {
            iniciosQueJaExistem.add(vagaExistente.getInicio());
        }

        LocalDateTime agora = LocalDateTime.now();
        List<Vaga> novas = new ArrayList<>();

        for (HorarioTrabalho horario : horarios) {
            if (!horario.isAtivo()) {
                continue;
            }
            List<LocalDateTime> inicios = calcularInicios(
                    horario.getDiaSemana(),
                    horario.getHoraInicio(),
                    horario.getHoraFim(),
                    horario.getDuracaoConsulta(),
                    de, ate);

            for (LocalDateTime inicio : inicios) {
                if (inicio.isBefore(agora)) {
                    continue;
                }
                if (!iniciosQueJaExistem.add(inicio)) {
                    continue;
                }
                LocalDateTime fim = inicio.plusMinutes(horario.getDuracaoConsulta());
                novas.add(new Vaga(null, inicio, fim, EstadoVaga.LIVRE, horario));
            }
        }

        repo.saveAll(novas);
        return novas.size();
    }

    static List<LocalDateTime> calcularInicios(DayOfWeek diaSemana, LocalTime horaInicio, LocalTime horaFim,
                                               int duracaoMinutos, LocalDate de, LocalDate ate) {
        List<LocalDateTime> inicios = new ArrayList<>();
        if (duracaoMinutos <= 0 || !horaFim.isAfter(horaInicio)) {
            return inicios;
        }

        for (LocalDate dia = de; !dia.isAfter(ate); dia = dia.plusDays(1)) {
            if (dia.getDayOfWeek() != diaSemana) {
                continue;
            }
            LocalDateTime inicio = dia.atTime(horaInicio);
            LocalDateTime fimDoBloco = dia.atTime(horaFim);

            while (!inicio.plusMinutes(duracaoMinutos).isAfter(fimDoBloco)) {
                inicios.add(inicio);
                inicio = inicio.plusMinutes(duracaoMinutos);
            }
        }
        return inicios;
    }
}