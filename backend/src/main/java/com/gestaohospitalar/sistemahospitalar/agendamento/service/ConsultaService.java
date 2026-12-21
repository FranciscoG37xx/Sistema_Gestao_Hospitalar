package com.gestaohospitalar.sistemahospitalar.agendamento.service;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.PedidoListaEspera;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Vaga;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoConsulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoPedidoEspera;
import com.gestaohospitalar.sistemahospitalar.agendamento.repository.ConsultaRepository;
import com.gestaohospitalar.sistemahospitalar.agendamento.repository.PedidoListaEsperaRepository;
import com.gestaohospitalar.sistemahospitalar.exceptions.services.AcessoNegadoException;
import com.gestaohospitalar.sistemahospitalar.exceptions.services.ConsultaNaoAlteravelException;
import com.gestaohospitalar.sistemahospitalar.exceptions.services.ResourceNotFoundException;
import com.gestaohospitalar.sistemahospitalar.exceptions.services.VagaIndisponivelException;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Paciente;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Utilizador;
import com.gestaohospitalar.sistemahospitalar.identidade.service.PacienteService;
import com.gestaohospitalar.sistemahospitalar.notificacoes.entities.enums.Prioridade;
import com.gestaohospitalar.sistemahospitalar.notificacoes.entities.enums.TipoNotificacao;
import com.gestaohospitalar.sistemahospitalar.notificacoes.service.NotificacaoService;
import jakarta.persistence.OptimisticLockException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

@Service
public class ConsultaService {

    @Autowired
    private ConsultaRepository repo;

    @Autowired
    private VagaService vagaService;

    @Autowired
    private PacienteService pacienteService;

    @Autowired
    private PedidoListaEsperaRepository repoEspera;
    @Autowired
    private NotificacaoService serviceNoti;

    public Consulta findById(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<Consulta> findByPacienteId(Long pacienteId) {
        pacienteService.findById(pacienteId);
        return repo.findByPacienteIdOrderByVagaInicioDesc(pacienteId);
    }

    @Transactional
    public Consulta schedule(Long vagaId, Long pacienteId) {
        Paciente paciente = pacienteService.findById(pacienteId);
        Consulta consulta = new Consulta(null, EstadoConsulta.AGENDADA, LocalDateTime.now(), false, null, null, paciente);
        return reservarVaga(vagaId, consulta);
    }

    @Transactional
    public Consulta cancelSchedule(Long consultaId, Long pacienteId) {
        Consulta consulta = findById(consultaId);
        verificarDono(consulta, pacienteId);

        consulta.cancelar();
        libertarVaga(consulta.getVaga());

        return repo.save(consulta);
    }

    @Transactional
    public Consulta updateSchedule(Long consultaId, Long novaVagaId, Long pacienteId) {
        Consulta consulta = findById(consultaId);
        verificarDono(consulta, pacienteId);

        if (!consulta.podeSerAlterada()) {
            throw new ConsultaNaoAlteravelException();
        }

        Vaga vagaAntiga = consulta.getVaga();

        // Reserve the new slot first: if this fails the whole transaction rolls back
        // and the patient keeps the original slot.
        reservarVaga(novaVagaId, consulta);

        libertarVaga(vagaAntiga);

        return consulta;
    }

    /**
     * "Reservar vaga (transação)": occupies the slot and links it to the appointment
     * (a new one when booking, an existing one when rescheduling).
     * Throws VagaIndisponivelException ("vaga indisponível") and rolls back if the slot is not free,
     * is in the past, or was taken concurrently (optimistic lock on Vaga.versao).
     */
    @Transactional
    public Consulta reservarVaga(Long vagaId, Consulta consulta) {
        Vaga vaga = vagaService.findById(vagaId);

        if (!vaga.estaLivre() || !vaga.isFutura(LocalDateTime.now())) {
            throw new VagaIndisponivelException();
        }

        vaga.ocupar();

        if (consulta.getVaga() == null) {
            consulta.associarVaga(vaga);
        } else {
            consulta.remarcar(vaga);
        }

        try {
            // Flush now so a version conflict surfaces here and not only at commit time.
            return repo.saveAndFlush(consulta);
        } catch (ObjectOptimisticLockingFailureException | OptimisticLockException e) {
            throw new VagaIndisponivelException();
        }
    }

    /**
     * Single place where a slot is released and becomes available again.
     * Task 20 (waiting list) should hook in here to offer the released slot
     * to the oldest compatible request.
     */
    @Transactional
    public void libertarVaga(Vaga vaga  ) {
        vaga.libertar();
        vagaService.save(vaga);
        List<PedidoListaEspera> listaAtivosAsc = repoEspera.findByEstadoOrderByDataPedidoAsc(EstadoPedidoEspera.ATIVO);
        for(PedidoListaEspera pedido : listaAtivosAsc){
            if(pedido.eCompativel(vaga)){
                Consulta novaConsulta = schedule(vaga.getId() , pedido.getPaciente().getId());
                pedido.atender(novaConsulta);
                repoEspera.save(pedido);
                DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");
                String mensagem = "Foi-lhe atribuída uma consulta com " + vaga.getMedico().getNome() + " no dia " + vaga.getInicio().format(formato) + ".";
                serviceNoti.notificar(pedido.getPaciente(), TipoNotificacao.VAGA_ATRIBUIDA , Prioridade.ALTA , "Vaga Atribuida" , mensagem );
                return ;
            }
        }
    }

    private void verificarDono(Consulta consulta, Long pacienteId) {
        if (consulta.getPaciente() == null || !Objects.equals(consulta.getPaciente().getId(), pacienteId)) {
            throw new AcessoNegadoException();
        }
    }
}
