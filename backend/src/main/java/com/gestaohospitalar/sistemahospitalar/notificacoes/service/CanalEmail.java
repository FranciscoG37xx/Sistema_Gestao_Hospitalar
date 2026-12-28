package com.gestaohospitalar.sistemahospitalar.notificacoes.service;

import com.gestaohospitalar.sistemahospitalar.notificacoes.entities.Notificacao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
    public class CanalEmail {
        @Autowired
        private JavaMailSender mailSender;

        public void enviar(Notificacao n) {
            SimpleMailMessage email = new SimpleMailMessage();
            email.setTo(n.getUtilizador().getEmail());
            email.setSubject(n.getTitulo());
            email.setText(n.getMensagem());

            try {
                mailSender.send(email);
            } catch (MailException e) {
                System.err.println("Falha ao enviar email: " + e.getMessage());
            }
        }
    }

