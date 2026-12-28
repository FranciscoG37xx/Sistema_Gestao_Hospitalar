package com.gestaohospitalar.sistemahospitalar.agendamento.service;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Vaga;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoConsulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoVaga;
import com.gestaohospitalar.sistemahospitalar.agendamento.repository.ConsultaRepository;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Especialidade;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Paciente;
import com.gestaohospitalar.sistemahospitalar.identidade.service.EspecialidadeService;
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

    @Autowired
    private EspecialidadeService especialidadeService;

    public Consulta findById(Long id) {
        Optional<Consulta> obj = repo.findById(id);
        return obj.get();
    }

    public Consulta schedule(Long vagaId, Long pacienteId, Long especialidadeId) {
        Vaga vaga = vagaService.findById(vagaId);
        Paciente paciente = pacienteService.findById(pacienteId);
        Especialidade especialidade = especialidadeService.findById(especialidadeId);

        if(vaga.getEstado() != EstadoVaga.LIVRE) {
            throw new IllegalStateException("Slot already booked!");
        }

        Consulta consulta = new Consulta(null, EstadoConsulta.AGENDADA, LocalDateTime.now(), false, vaga, vaga.getMedico(), paciente, especialidade);

        vaga.setEstado(EstadoVaga.OCUPADA);

        repo.save(consulta);

        return consulta;

    }

    public Consulta cancelSchedule(Long consultaId) {

        Consulta consulta = findById(consultaId);

        Vaga vaga =  consulta.getVaga();

        if(consulta.getEstado() != EstadoConsulta.AGENDADA)
        {
            throw new IllegalStateException("Appointment has already taken place or is already not booked!");
        }

        consulta.setEstado(EstadoConsulta.CANCELADA);
        vaga.setEstado(EstadoVaga.LIVRE);

        repo.save(consulta);

        return consulta;
    }

    public Consulta updateSchedule(Long consultaId, Long vagaId) {

        Consulta consulta = findById(consultaId);

        Vaga vaga = consulta.getVaga();

        Especialidade especialidade = consulta.getEspecialidade();

        if(consulta.getEstado() != EstadoConsulta.AGENDADA)
        {
            throw new IllegalStateException("Appointment has already taken place or is already not booked!");
        }

        Vaga newVaga = vagaService.findById(vagaId);
        Paciente paciente = consulta.getPaciente();

        if(newVaga.getEstado() != EstadoVaga.LIVRE) {
            throw new IllegalStateException("Slot already booked!");
        }

        consulta.setEstado(EstadoConsulta.CANCELADA);
        vaga.setEstado(EstadoVaga.LIVRE);

        repo.save(consulta);

        Consulta newConsulta = new Consulta(null, EstadoConsulta.AGENDADA, LocalDateTime.now(), false, newVaga, newVaga.getMedico(), paciente, especialidade);

        newVaga.setEstado(EstadoVaga.OCUPADA);

        repo.save(newConsulta);

        return newConsulta;
    }

}
