package com.gestaohospitalar.sistemahospitalar.clinico.service;

import com.gestaohospitalar.sistemahospitalar.clinico.entities.Diagnostico;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.ProcessoClinico;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.dto.DiagnosticoDTO;
import com.gestaohospitalar.sistemahospitalar.clinico.repository.DiagnosticoRepository;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Medico;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Paciente;
import com.gestaohospitalar.sistemahospitalar.identidade.service.MedicoService;
import com.gestaohospitalar.sistemahospitalar.identidade.service.PacienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class DiagnosticoService {

    @Autowired
    private DiagnosticoRepository repo;

    @Autowired
    private MedicoService medicoService;

    @Autowired
    private PacienteService pacienteService;

    public Diagnostico create(DiagnosticoDTO diagnosticoDto, Long medicoId, Long pacienteId) {

        Medico medico = medicoService.findById(medicoId);

        Paciente paciente = pacienteService.findById(pacienteId);

        ProcessoClinico processoClinico = paciente.getProcessoClinico();

        Diagnostico diagnostico = new Diagnostico(null, diagnosticoDto.getCodigoCID(), diagnosticoDto.getDescricao(), LocalDate.now(), processoClinico, medico);

        repo.save(diagnostico);

        return diagnostico;
    }
}
