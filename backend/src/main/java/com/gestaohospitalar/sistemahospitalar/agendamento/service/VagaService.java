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
}
