package com.gestaohospitalar.sistemahospitalar.agendamento.repository;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoConsulta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {

    List<Consulta> findByPacienteIdOrderByVagaInicioDesc(Long pacienteId);

    List<Consulta> findByEstadoAndLembreteEnviadoFalseAndVagaInicioBetween(EstadoConsulta estado , LocalDateTime de , LocalDateTime ate);

    long countByVagaId(Long vagaId);
}
