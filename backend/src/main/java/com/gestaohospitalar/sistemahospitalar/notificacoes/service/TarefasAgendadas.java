package com.gestaohospitalar.sistemahospitalar.notificacoes.service;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoConsulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.repository.ConsultaRepository;
import com.gestaohospitalar.sistemahospitalar.notificacoes.entities.enums.Prioridade;
import com.gestaohospitalar.sistemahospitalar.notificacoes.entities.enums.TipoNotificacao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class TarefasAgendadas {
    @Autowired
    private ConsultaRepository repoConsulta;
    @Autowired
    private NotificacaoService serviceNoti;

    @Scheduled(fixedRate = 15 , timeUnit = TimeUnit.MINUTES)
    @Transactional
    public void enviarLembretes(){
        LocalDateTime agora = LocalDateTime.now();
        List<Consulta> consultas = repoConsulta.findByEstadoAndLembreteEnviadoFalseAndVagaInicioBetween(EstadoConsulta.AGENDADA , agora , agora.plusHours(24));
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");
        for (Consulta c : consultas){
            String mensagem = "Tem uma consulta com " + c.getMedico().getNome() + " no dia " + c.getVaga().getInicio().format(formato) + ".";
            serviceNoti.notificar(c.getPaciente(), TipoNotificacao.LEMBRETE_CONSULTA , Prioridade.NORMAL , "Lembrete Consulta" , mensagem );
            c.setLembreteEnviado(true);
            repoConsulta.save(c);
        }
    }
}
