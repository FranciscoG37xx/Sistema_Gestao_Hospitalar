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

@Service
public class VagaService {

    @Autowired
    private VagaRepository repo;

    public List<Vaga> findByMedicoIdAndEstadoAndInicioBetween(Long id, LocalDate inicioDia) {
        List<Vaga> obj = repo.findByMedicoIdAndEstadoAndInicioBetween(id, EstadoVaga.LIVRE, inicioDia.atStartOfDay(), inicioDia.atTime(LocalTime.MAX));
        return obj;
    }
}
