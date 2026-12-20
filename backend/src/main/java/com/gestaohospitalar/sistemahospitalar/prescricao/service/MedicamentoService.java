package com.gestaohospitalar.sistemahospitalar.prescricao.service;

import com.gestaohospitalar.sistemahospitalar.prescricao.entities.Medicamento;
import com.gestaohospitalar.sistemahospitalar.prescricao.repository.MedicamentoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MedicamentoService {

    @Autowired
    private MedicamentoRepository medicamentoRepository;

    public Medicamento findById(Long id) {
        return medicamentoRepository.findById(id).get();
    }
}
