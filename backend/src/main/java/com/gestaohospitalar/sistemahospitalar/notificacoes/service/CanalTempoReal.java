package com.gestaohospitalar.sistemahospitalar.notificacoes.service;

import com.gestaohospitalar.sistemahospitalar.notificacoes.entities.Notificacao;
import com.gestaohospitalar.sistemahospitalar.notificacoes.entities.dto.NotificacaoDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class CanalTempoReal {

    @Autowired
    private SimpMessagingTemplate template;

    public void enviar(Notificacao n) {
        String canal = "/topic/notifications/" + n.getUtilizador().getId() ;

        try {
            template.convertAndSend(canal, new NotificacaoDTO(n));
        } catch (MessagingException e) {
            System.err.println("Falha ao enviar em tempo real: " + e.getMessage());
        }
    }
}