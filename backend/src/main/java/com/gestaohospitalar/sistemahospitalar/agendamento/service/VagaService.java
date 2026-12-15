package com.gestaohospitalar.sistemahospitalar.agendamento.service;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.HorarioTrabalho;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Vaga;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoVaga;
import com.gestaohospitalar.sistemahospitalar.agendamento.repository.HorarioTrabalhoRepository;
import com.gestaohospitalar.sistemahospitalar.agendamento.repository.VagaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class VagaService {

    @Autowired
    private VagaRepository repo;

    public List<Vaga> findByMedicoIdAndEstadoAndInicioBetween(Long id, LocalDate data) {
        List<Vaga> obj = repo.findByMedicoIdAndEstadoAndInicioBetween(id, EstadoVaga.LIVRE, data.atStartOfDay(), data.atTime(LocalTime.MAX));
        return obj;
    }

    public Vaga findById(Long id) {
        Optional<Vaga> obj = repo.findById(id);
        return obj.get();
    }

    public List<Vaga> createSlots(HorarioTrabalho horario) {

        List<Vaga> vagas = new ArrayList<>();

        LocalDate localDate = LocalDate.now().with(TemporalAdjusters.nextOrSame(horario.getDiaSemana()));


        // To repeat to the whole month
        for(int i = 0; i < 4; i++) {

            // To be verified if when month ends, it gets to the next
            LocalDate sameDayOfWeek = localDate.plusDays(i*7);
            // To start at the same time in the beginning of every week
            LocalDateTime startSlot = sameDayOfWeek.atTime(horario.getHoraInicio());
            LocalDateTime endSlot = startSlot.plusMinutes(horario.getDuracaoConsulta());
            LocalDateTime endShift = sameDayOfWeek.atTime(horario.getHoraFim());


            while (!startSlot.plusMinutes(horario.getDuracaoConsulta()).isAfter(endShift)) {
                boolean isDuplicated = repo.existsByMedicoIdAndFimAfterAndInicioBefore(horario.getMedico().getId(), startSlot, endSlot);

                Vaga vaga = new Vaga(null, startSlot, startSlot.plusMinutes(horario.getDuracaoConsulta()), EstadoVaga.LIVRE, horario);
                startSlot = startSlot.plus(horario.getDuracaoConsulta(), ChronoUnit.MINUTES);
                endSlot = endSlot.plus(horario.getDuracaoConsulta(), ChronoUnit.MINUTES);

                if(!isDuplicated) {

                    vagas.add(vaga);

                    repo.save(vaga);
                };
            }

        }



        return vagas;
    }

    public void blockSlotsOutsideSchedule(HorarioTrabalho horario) {

        List<Vaga> freeSlots = repo.findByHorarioTrabalhoIdAndEstado(horario.getId(), EstadoVaga.LIVRE);

        for(Vaga v : freeSlots) {
            if(v.getInicio().getDayOfWeek() != horario.getDiaSemana() || v.getInicio().toLocalTime().isBefore(horario.getHoraInicio()) || v.getFim().toLocalTime().isAfter(horario.getHoraFim())) {
                v.setEstado(EstadoVaga.BLOQUEADA);
                repo.save(v);
            }
        }
    }

}
