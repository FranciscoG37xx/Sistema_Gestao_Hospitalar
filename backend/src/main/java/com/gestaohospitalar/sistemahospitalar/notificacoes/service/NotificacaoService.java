package com.gestaohospitalar.sistemahospitalar.notificacoes.service;

import com.gestaohospitalar.sistemahospitalar.identidade.entities.Utilizador;
import com.gestaohospitalar.sistemahospitalar.notificacoes.entities.Notificacao;
import com.gestaohospitalar.sistemahospitalar.notificacoes.entities.enums.Prioridade;
import com.gestaohospitalar.sistemahospitalar.notificacoes.entities.enums.TipoNotificacao;
import com.gestaohospitalar.sistemahospitalar.notificacoes.repository.NotificacaoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificacaoService {
    @Autowired
    private NotificacaoRepository repo ;
    @Autowired
    private CanalEmail canal ;
    @Autowired
    private CanalTempoReal canalTempoReal ;

    public Notificacao notificar(Utilizador u, TipoNotificacao tipo, Prioridade prioridade, String titulo, String mensagem){
        Notificacao notificacao = new Notificacao(null , u , tipo , prioridade , titulo , mensagem , null , false , LocalDateTime.now()  ) ;
        repo.save(notificacao);
        canalTempoReal.enviar(notificacao);
        canal.enviar(notificacao);
        return notificacao ;
    }
    public List<Notificacao> listar(Long utilizadorId) {
        return repo.findByUtilizadorIdOrderByCriadaEmDesc(utilizadorId);
    }
    public long contarNaoLidas(Long utilizadorId) {
        return repo.countByUtilizadorIdAndLidaFalse(utilizadorId);
    }
    public Notificacao marcarComoLida(Long id) {
       Notificacao notificacao = repo.findById(id).orElseThrow();
       notificacao.marcarComoLida();
       repo.save(notificacao);
       return notificacao;
    }

}
