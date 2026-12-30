package com.gestaohospitalar.sistemahospitalar.agendamento.service;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.HorarioTrabalho;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Vaga;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoConsulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoVaga;
import com.gestaohospitalar.sistemahospitalar.agendamento.repository.ConsultaRepository;
import com.gestaohospitalar.sistemahospitalar.agendamento.repository.HorarioTrabalhoRepository;
import com.gestaohospitalar.sistemahospitalar.agendamento.repository.VagaRepository;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Medico;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Morada;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Paciente;
import com.gestaohospitalar.sistemahospitalar.identidade.repository.MedicoRepository;
import com.gestaohospitalar.sistemahospitalar.identidade.repository.PacienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicInteger;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Especialidade;
import com.gestaohospitalar.sistemahospitalar.identidade.repository.EspecialidadeRepository;


abstract class AgendamentoTestBase {

    private static final AtomicInteger SEQ = new AtomicInteger(java.util.concurrent.ThreadLocalRandom.current().nextInt(10000000, 90000000));

    @Autowired
    protected ConsultaService consultaService;
    @Autowired
    protected ConsultaRepository consultaRepo;
    @Autowired
    protected VagaRepository vagaRepo;
    @Autowired
    protected MedicoRepository medicoRepo;
    @Autowired
    protected PacienteRepository pacienteRepo;
    @Autowired
    protected HorarioTrabalhoRepository horarioRepo;

    @Autowired
    protected EspecialidadeRepository especialidadeRepo;

    protected Especialidade especialidade;

    protected Medico medico;
    protected HorarioTrabalho horario;
    protected Paciente paciente;
    protected Paciente outroPaciente;

    @BeforeEach
    void criarDadosBase() {
        int n = SEQ.incrementAndGet();
        especialidade = especialidadeRepo.save(new Especialidade(null, "Especialidade " + n));
        medico = medicoRepo.save(new Medico(null, "Medico " + n, "medico" + n + "@test.pt", "x", true, "C" + n));
        horario = horarioRepo.save(new HorarioTrabalho(null, DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(12, 0), 30, true, medico));
        paciente = novoPaciente();
        outroPaciente = novoPaciente();
    }

    protected Paciente novoPaciente() {
        int n = SEQ.incrementAndGet();
        Morada morada = new Morada("Rua", "3800-000", "Aveiro");
        return pacienteRepo.save(new Paciente(null, "Paciente " + n, "paciente" + n + "@test.pt", "x", true, "U" + n, LocalDate.of(1990, 1, 1), "N" + n, morada , null ));
    }

    protected Vaga novaVaga(LocalDateTime inicio, EstadoVaga estado) {
        return novaVaga(horario, inicio, estado);
    }

    protected Vaga novaVaga(HorarioTrabalho h, LocalDateTime inicio, EstadoVaga estado) {
        return vagaRepo.save(new Vaga(null, inicio, inicio.plusMinutes(30), estado, h));
    }

    protected LocalDateTime daquiA(int dias) {
        return LocalDateTime.now().plusDays(dias).withSecond(0).withNano(0);
    }

    /** Creates an appointment directly in the database (e.g. in the past or already completed). */
    protected Consulta consultaExistente(Paciente p, Vaga vaga, EstadoConsulta estado) {
        return consultaRepo.save(new Consulta(null, estado, LocalDateTime.now(), false, vaga, vaga.getMedico(), p, especialidade));
    }

    protected Vaga recarregar(Vaga vaga) {
        return vagaRepo.findById(vaga.getId()).orElseThrow();
    }

    protected Consulta recarregar(Consulta consulta) {
        return consultaRepo.findById(consulta.getId()).orElseThrow();
    }
}
