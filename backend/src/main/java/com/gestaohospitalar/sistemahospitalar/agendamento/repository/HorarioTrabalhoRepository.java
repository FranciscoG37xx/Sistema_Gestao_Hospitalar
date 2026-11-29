package com.gestaohospitalar.sistemahospitalar.agendamento.repository;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.HorarioTrabalho;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HorarioTrabalhoRepository extends JpaRepository<HorarioTrabalho, Long> {


    List<HorarioTrabalho> findByMedicoId(Long id);
}
