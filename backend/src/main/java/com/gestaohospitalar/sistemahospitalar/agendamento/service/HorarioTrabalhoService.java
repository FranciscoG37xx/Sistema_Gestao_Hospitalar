package com.gestaohospitalar.sistemahospitalar.agendamento.service;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.HorarioTrabalho;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.dto.HorarioTrabalhoDTO;
import com.gestaohospitalar.sistemahospitalar.agendamento.repository.HorarioTrabalhoRepository;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Medico;
import com.gestaohospitalar.sistemahospitalar.identidade.service.MedicoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.temporal.ChronoUnit;

import java.util.List;
import java.util.Optional;

@Service
public class HorarioTrabalhoService {

    @Autowired
    private HorarioTrabalhoRepository repo;

    @Autowired
    private MedicoService medicoService;

    @Autowired
    private VagaService vagaService;

    public HorarioTrabalho findById(Long id) {
        Optional<HorarioTrabalho> obj = repo.findById(id);
        return obj.get();
    }

    public List<HorarioTrabalho> findByMedicoId(Long id) {
        List<HorarioTrabalho> obj = repo.findByMedicoId(id);
        return obj;
    }

    public HorarioTrabalho create(HorarioTrabalhoDTO horarioDto, Long medicoId) {

        Medico medico = medicoService.findById(medicoId);
        HorarioTrabalho horarioTrabalho = new HorarioTrabalho(null, horarioDto.getDiaSemana(), horarioDto.getHoraInicio(), horarioDto.getHoraFim(), horarioDto.getDuracaoConsulta(), true, medico);

        repo.save(horarioTrabalho);

        vagaService.createSlots(horarioTrabalho);

        return horarioTrabalho;
    }

    public HorarioTrabalho update(HorarioTrabalhoDTO horarioDto, Long horarioId) {

        HorarioTrabalho horario = findById(horarioId);


        horario.setDiaSemana(horarioDto.getDiaSemana());
        horario.setHoraInicio(horarioDto.getHoraInicio());
        horario.setHoraFim(horarioDto.getHoraFim());
        horario.setDuracaoConsulta(horarioDto.getDuracaoConsulta());

        repo.save(horario);

        vagaService.blockSlotsOutsideSchedule(horario);

        vagaService.createSlots(horario);

        return horario;

    }
}
