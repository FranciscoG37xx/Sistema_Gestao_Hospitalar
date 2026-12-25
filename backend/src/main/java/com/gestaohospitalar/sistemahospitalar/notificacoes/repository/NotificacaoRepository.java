package com.gestaohospitalar.sistemahospitalar.notificacoes.repository;

import com.gestaohospitalar.sistemahospitalar.notificacoes.entities.Notificacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificacaoRepository extends JpaRepository<Notificacao , Long> {
    List<Notificacao> findByUtilizadorIdOrderByCriadaEmDesc(Long utilizadorId);
    Long countByUtilizadorIdAndLidaFalse(Long utilizadorId);

    List<Notificacao> id(Long id);
}
