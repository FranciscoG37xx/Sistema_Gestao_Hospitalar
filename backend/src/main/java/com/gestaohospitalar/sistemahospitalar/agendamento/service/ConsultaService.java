package com.gestaohospitalar.sistemahospitalar.agendamento.service;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.PedidoListaEspera;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Vaga;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoConsulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoPedidoEspera;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoVaga;
import com.gestaohospitalar.sistemahospitalar.agendamento.repository.ConsultaRepository;
import com.gestaohospitalar.sistemahospitalar.agendamento.repository.PedidoListaEsperaRepository;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Especialidade;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Paciente;
import com.gestaohospitalar.sistemahospitalar.identidade.service.EspecialidadeService;
import com.gestaohospitalar.sistemahospitalar.identidade.service.PacienteService;
import com.gestaohospitalar.sistemahospitalar.notificacoes.entities.enums.Prioridade;
import com.gestaohospitalar.sistemahospitalar.notificacoes.entities.enums.TipoNotificacao;
import com.gestaohospitalar.sistemahospitalar.notificacoes.service.NotificacaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class ConsultaService {

    @Autowired
    private ConsultaRepository repo;

    @Autowired
    private VagaService vagaService;

    @Autowired
    private PacienteService pacienteService;

    @Autowired
    private EspecialidadeService especialidadeService;

    @Autowired
    private PedidoListaEsperaRepository repoEspera;

    @Autowired
    private NotificacaoService serviceNoti;

    public Consulta findById(Long id) {
        Optional<Consulta> obj = repo.findById(id);
        return obj.get();
    }

    @Transactional
    public Consulta schedule(Long vagaId, Long pacienteId, Long especialidadeId) {
        Especialidade especialidade = especialidadeService.findById(especialidadeId);
        return criarConsulta(vagaId, pacienteId, especialidade);
    }

    private Consulta criarConsulta(Long vagaId, Long pacienteId, Especialidade especialidade) {
        Vaga vaga = vagaService.findById(vagaId);
        Paciente paciente = pacienteService.findById(pacienteId);

        if (vaga.getEstado() != EstadoVaga.LIVRE) {
            throw new IllegalStateException("Slot already booked!");
        }

        Consulta consulta = new Consulta(null, EstadoConsulta.AGENDADA, LocalDateTime.now(), false, vaga, vaga.getMedico(), paciente, especialidade);

        vaga.setEstado(EstadoVaga.OCUPADA);

        repo.save(consulta);

        return consulta;
    }

    @Transactional
    public Consulta cancelSchedule(Long consultaId) {

        Consulta consulta = findById(consultaId);

        Vaga vaga = consulta.getVaga();

        if (consulta.getEstado() != EstadoConsulta.AGENDADA) {
            throw new IllegalStateException("Appointment has already taken place or is already not booked!");
        }

        consulta.setEstado(EstadoConsulta.CANCELADA);
        vaga.setEstado(EstadoVaga.LIVRE);

        // Release the unique active slot before inserting a replacement.
        repo.saveAndFlush(consulta);
        atribuirVagaLibertada(vaga);

        return consulta;
    }

    @Transactional
    public Consulta updateSchedule(Long consultaId, Long vagaId) {

        Consulta consulta = findById(consultaId);

        Vaga vaga = consulta.getVaga();

        Especialidade especialidade = consulta.getEspecialidade();

        if (consulta.getEstado() != EstadoConsulta.AGENDADA) {
            throw new IllegalStateException("Appointment has already taken place or is already not booked!");
        }

        Vaga newVaga = vagaService.findById(vagaId);
        Paciente paciente = consulta.getPaciente();

        if (newVaga.getEstado() != EstadoVaga.LIVRE) {
            throw new IllegalStateException("Slot already booked!");
        }

        consulta.setEstado(EstadoConsulta.CANCELADA);
        vaga.setEstado(EstadoVaga.LIVRE);

        // Release the unique active slot before inserting a replacement.
        repo.saveAndFlush(consulta);

        Consulta newConsulta = new Consulta(null, EstadoConsulta.AGENDADA, LocalDateTime.now(), false, newVaga, newVaga.getMedico(), paciente, especialidade);

        newVaga.setEstado(EstadoVaga.OCUPADA);

        repo.save(newConsulta);

        atribuirVagaLibertada(vaga);

        return newConsulta;
    }

    private void atribuirVagaLibertada(Vaga vaga) {
        if (!vaga.getInicio().isAfter(LocalDateTime.now())) {
            return;
        }
        List<PedidoListaEspera> listaAtivosAsc = repoEspera.findByEstadoOrderByDataPedidoAsc(EstadoPedidoEspera.ATIVO);
        for (PedidoListaEspera pedido : listaAtivosAsc) {
            if (pedido.eCompativel(vaga)) {
                Consulta novaConsulta = criarConsulta(vaga.getId(), pedido.getPaciente().getId(), pedido.getEspecialidade());
                pedido.atender(novaConsulta);
                repoEspera.save(pedido);
                DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");
                String mensagem = "Foi-lhe atribuída uma consulta com " + vaga.getMedico().getNome() + " no dia " + vaga.getInicio().format(formato) + ".";
                serviceNoti.notificar(pedido.getPaciente(), TipoNotificacao.VAGA_ATRIBUIDA, Prioridade.ALTA, "Vaga atribuída", mensagem);
                return;
            }
        }
    }
}