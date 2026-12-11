package com.gestaohospitalar.sistemahospitalar.prescricao.repository;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.Substancia;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubstanciaRepository extends JpaRepository<Substancia, Long> {
}
