package com.gestaohospitalar.sistemahospitalar.prescricao.repository;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.Medicamento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicamentoRepository extends JpaRepository<Medicamento, Long> {
}
