package com.gestaohospitalar.sistemahospitalar.agendamento.repository;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Vaga;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoVaga;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface VagaRepository extends JpaRepository<Vaga, Long> {

    List<Vaga> findByMedicoIdAndEstadoAndInicioBetween(Long id, EstadoVaga estado, LocalDateTime inicioDia, LocalDateTime fimDia);

    Boolean existsByMedicoIdAndInicio(Long medicoId, LocalDateTime inicioDia);

    List<Vaga> findByHorarioTrabalhoIdAndEstado(Long horarioId, EstadoVaga estado);

    Boolean existsByMedicoIdAndFimAfterAndInicioBefore(Long id, LocalDateTime inicio, LocalDateTime fim);
}
