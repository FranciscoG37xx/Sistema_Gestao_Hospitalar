package com.gestaohospitalar.sistemahospitalar.identidade.service;

import com.gestaohospitalar.sistemahospitalar.clinico.entities.ProcessoClinico;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.dto.ProcessoClinicoDTO;
import com.gestaohospitalar.sistemahospitalar.clinico.repository.AtribuicaoClinicaRepository;
import com.gestaohospitalar.sistemahospitalar.exceptions.services.AccessDeniedException;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Medico;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Paciente;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.RegistoAcesso;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Utilizador;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.dto.PacienteDTO;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.enums.Perfil;
import com.gestaohospitalar.sistemahospitalar.identidade.repository.PacienteRepository;
import com.gestaohospitalar.sistemahospitalar.identidade.repository.RegistoAcessoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PacienteService {

    @Autowired
    private PacienteRepository repo;

    @Autowired
    private AtribuicaoClinicaRepository atribuicaoClinicaRepository;

    @Autowired
    private RegistoAcessoRepository registoAcessoRepository;

    @Autowired
    private MedicoService medicoService;

    public List<Paciente> findAll() {
        return repo.findAll();
    }

    public Paciente findById(Long id) {
        Optional<Paciente> obj = repo.findById(id);
        return obj.get();
    }

    public ProcessoClinico findClinicalProcess(Long doctorId, Long patientId) {

        Paciente paciente = findById(patientId);

        Medico medico = medicoService.findById(doctorId);

        boolean isThereAnyClinicalProcess = atribuicaoClinicaRepository.existsByProfissionalSaudeIdAndProcessoClinicoId(doctorId, paciente.getProcessoClinico().getId());

        ProcessoClinico processoClinico = paciente.getProcessoClinico();

        RegistoAcesso registoAcesso = new RegistoAcesso(null, LocalDateTime.now(), "VIEW", "CLINICAL_PROCESS", isThereAnyClinicalProcess, medico, processoClinico);

        registoAcessoRepository.save(registoAcesso);

        if(isThereAnyClinicalProcess) {
            return processoClinico;
        } else {
            throw new AccessDeniedException(paciente);
        }
    }
    
}


