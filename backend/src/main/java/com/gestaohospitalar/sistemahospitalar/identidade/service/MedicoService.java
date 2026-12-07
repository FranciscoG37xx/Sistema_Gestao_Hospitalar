package com.gestaohospitalar.sistemahospitalar.identidade.service;

import com.gestaohospitalar.sistemahospitalar.identidade.entities.Especialidade;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Medico;
import com.gestaohospitalar.sistemahospitalar.identidade.repository.EspecialidadeRepository;
import com.gestaohospitalar.sistemahospitalar.identidade.repository.MedicoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MedicoService
{

    @Autowired
    private MedicoRepository repo;

    public List<Medico> findAll() {
        return repo.findAll();
    }
    
    public Medico findById(Long medicoId) {
        return repo.findById(medicoId).get();
    }
}
