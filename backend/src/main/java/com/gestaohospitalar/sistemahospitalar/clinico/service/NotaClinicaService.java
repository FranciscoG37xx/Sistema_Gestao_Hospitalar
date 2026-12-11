package com.gestaohospitalar.sistemahospitalar.clinico.service;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.HorarioTrabalho;
import com.gestaohospitalar.sistemahospitalar.agendamento.service.ConsultaService;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.NotaClinica;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.ProcessoClinico;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.RevisaoNota;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.dto.NotaClinicaDTO;
import com.gestaohospitalar.sistemahospitalar.clinico.repository.NotaClinicaRepository;
import com.gestaohospitalar.sistemahospitalar.clinico.repository.RevisaoNotaRepository;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Medico;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Paciente;
import com.gestaohospitalar.sistemahospitalar.identidade.service.MedicoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class NotaClinicaService {

    @Autowired
    private NotaClinicaRepository repo;

    @Autowired
    private RevisaoNotaRepository revisaoNotaRepository;

    @Autowired
    private MedicoService medicoService;

    @Autowired
    private ConsultaService consultaService;

    public NotaClinica findById(Long id) {
        Optional<NotaClinica> obj = repo.findById(id);
        return obj.get();
    }

    public NotaClinica create(NotaClinicaDTO notaClinicaDto, Long medicoId, Long consultaId) {

        Medico medico = medicoService.findById(medicoId);

        Consulta consulta = consultaService.findById(consultaId);

        ProcessoClinico processoClinico = consulta.getPaciente().getProcessoClinico();

        NotaClinica notaClinica = new NotaClinica(null, notaClinicaDto.getTexto() , LocalDateTime.now(), medico, processoClinico, consulta);

        repo.save(notaClinica);

        return notaClinica;
    }

    public NotaClinica update(NotaClinicaDTO notaClinicaDTO, Long medicoId, Long notaClinicaId) {

        NotaClinica notaClinica = findById(notaClinicaId);

        Medico medico = medicoService.findById(medicoId);

        RevisaoNota revisaoNota = new RevisaoNota(notaClinica.getTexto(), LocalDateTime.now(), notaClinica, medico);

        notaClinica.setTexto(notaClinicaDTO.getTexto());

        repo.save(notaClinica);
        revisaoNotaRepository.save(revisaoNota);

        return notaClinica;
    }
}
