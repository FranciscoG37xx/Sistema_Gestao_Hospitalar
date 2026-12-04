package com.gestaohospitalar.sistemahospitalar.agendamento.service;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Vaga;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoConsulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoVaga;
import com.gestaohospitalar.sistemahospitalar.agendamento.repository.ConsultaRepository;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Paciente;
import com.gestaohospitalar.sistemahospitalar.identidade.service.PacienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class ConsultaService {

    @Autowired
    private ConsultaRepository repo;

    @Autowired
    private VagaService vagaService;

    @Autowired
    private PacienteService pacienteService;

    public Consulta findById(Long id) {
        Optional<Consulta> obj = repo.findById(id);
        return obj.get();
    }

    public Consulta schedule(Long vagaId, Long pacienteId) {
        Vaga vaga = vagaService.findById(vagaId);
        Paciente paciente = pacienteService.findById(pacienteId);

        if(vaga.getEstado() != EstadoVaga.LIVRE) {
            throw new IllegalStateException("Slot already booked!");
        }

        Consulta consulta = new Consulta(null, EstadoConsulta.AGENDADA, LocalDateTime.now(), false, vaga, vaga.getMedico(), paciente);

        vaga.setEstado(EstadoVaga.OCUPADA);
        vaga.setConsulta(consulta);

        repo.save(consulta);

        return consulta;

    }

}
