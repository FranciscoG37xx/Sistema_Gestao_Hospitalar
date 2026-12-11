package com.gestaohospitalar.sistemahospitalar.clinico.repository;

import com.gestaohospitalar.sistemahospitalar.clinico.entities.Diagnostico;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiagnosticoRepository extends JpaRepository<Diagnostico, Long> {
}
