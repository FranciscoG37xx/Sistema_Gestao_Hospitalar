package com.gestaohospitalar.sistemahospitalar.clinico.repository;

import com.gestaohospitalar.sistemahospitalar.clinico.entities.AtribuicaoClinica;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AtribuicaoClinicaRepository extends JpaRepository<AtribuicaoClinica, Long> {

    boolean existsByProfissionalSaudeIdAndProcessoClinicoId(Long profissionalSaudeId, Long processoClinicoId);
}
