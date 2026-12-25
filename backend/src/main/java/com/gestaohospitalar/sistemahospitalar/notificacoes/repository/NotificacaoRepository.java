package com.gestaohospitalar.sistemahospitalar.notificacoes.repository;

import com.gestaohospitalar.sistemahospitalar.notificacoes.entities.Notificacao;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificacaoRepository extends JpaRepository<Notificacao , Long> {


}
