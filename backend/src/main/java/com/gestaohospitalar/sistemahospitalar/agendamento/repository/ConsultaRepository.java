package com.gestaohospitalar.sistemahospitalar.agendamento.repository;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {

    List<Consulta> findByPacienteIdOrderByVagaInicioDesc(Long pacienteId);

    long countByVagaId(Long vagaId);
}
