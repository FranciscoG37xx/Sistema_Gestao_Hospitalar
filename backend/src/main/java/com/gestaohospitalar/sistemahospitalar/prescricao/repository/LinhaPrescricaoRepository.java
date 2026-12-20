package com.gestaohospitalar.sistemahospitalar.prescricao.repository;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.LinhaPrescricao;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LinhaPrescricaoRepository extends JpaRepository<LinhaPrescricao, Long> {
}
