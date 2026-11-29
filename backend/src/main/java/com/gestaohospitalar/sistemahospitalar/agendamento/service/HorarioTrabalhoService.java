package com.gestaohospitalar.sistemahospitalar.agendamento.service;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.HorarioTrabalho;
import com.gestaohospitalar.sistemahospitalar.agendamento.repository.HorarioTrabalhoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class HorarioTrabalhoService {

    @Autowired
    private HorarioTrabalhoRepository repo;

    public List<HorarioTrabalho> findByMedicoId(Long id) {
        List<HorarioTrabalho> obj = repo.findByMedicoId(id);
        return obj;
    }
}
