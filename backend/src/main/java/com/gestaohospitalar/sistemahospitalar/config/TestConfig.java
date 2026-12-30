package com.gestaohospitalar.sistemahospitalar.config;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.HorarioTrabalho;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Vaga;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoConsulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoVaga;
import com.gestaohospitalar.sistemahospitalar.agendamento.repository.ConsultaRepository;
import com.gestaohospitalar.sistemahospitalar.agendamento.repository.HorarioTrabalhoRepository;
import com.gestaohospitalar.sistemahospitalar.agendamento.repository.VagaRepository;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.Alergia;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.AtribuicaoClinica;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.ProcessoClinico;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.enums.Gravidade;
import com.gestaohospitalar.sistemahospitalar.clinico.repository.AlergiaRepository;
import com.gestaohospitalar.sistemahospitalar.clinico.repository.AtribuicaoClinicaRepository;
import com.gestaohospitalar.sistemahospitalar.clinico.repository.ProcessoClinicoRepository;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Especialidade;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Medico;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Morada;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Paciente;
import com.gestaohospitalar.sistemahospitalar.identidade.repository.EspecialidadeRepository;
import com.gestaohospitalar.sistemahospitalar.identidade.repository.MedicoRepository;
import com.gestaohospitalar.sistemahospitalar.identidade.repository.PacienteRepository;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.Medicamento;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.Substancia;
import com.gestaohospitalar.sistemahospitalar.prescricao.repository.MedicamentoRepository;
import com.gestaohospitalar.sistemahospitalar.prescricao.repository.SubstanciaRepository;
import com.gestaohospitalar.sistemahospitalar.validacao.entities.AlertaClinico;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;

@Configuration
@Profile("test")
public class TestConfig implements CommandLineRunner {

    @Autowired
    private PacienteRepository pacienteRepository;
    @Autowired
    private EspecialidadeRepository especialidadeRepo;
    @Autowired
    private MedicoRepository medicoRepo;
    @Autowired
    private HorarioTrabalhoRepository horarioTrabalhoRepo;
    @Autowired
    private VagaRepository vagaRepo;
    @Autowired
    private ConsultaRepository consultaRepo;
    @Autowired
    private ProcessoClinicoRepository processoClinicoRepo;
    @Autowired
    private SubstanciaRepository substanciaRepository;
    @Autowired
    private AlergiaRepository alergiaRepository;
    @Autowired
    private MedicamentoRepository medicamentoRepository;
    @Autowired
    private AtribuicaoClinicaRepository atribuicaoClinicaRepository;


    @Override
    public void run(String... args) throws Exception {

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(10);

        Morada m1 = new Morada("Praceta de Goa", "3800-000", "Aveiro");

        Substancia s1 = new Substancia(null, "Amoxicilina");
        Substancia s2 = new Substancia(null, "Ácido clavulânico");
        Substancia s3 = new Substancia(null, "Paracetamol");
        Substancia s4 = new Substancia(null, "Ibuprofeno");

        substanciaRepository.saveAll(Arrays.asList(s1, s2, s3, s4));

        Medicamento medi1 = new Medicamento(null,  "Clavamox"  , "875 mg + 125 mg",  3000);
        Medicamento medi2 = new Medicamento(null, "Ben-u-ron"  , "1000 mg",  4000);
        Medicamento medi3 = new Medicamento(null, "Brufen"  , "400 mg",  2400);


        medi1.getSubstancia().add(s1);
        medi1.getSubstancia().add(s2);
        medi2.getSubstancia().add(s3);
        medi3.getSubstancia().add(s4);

        medicamentoRepository.saveAll(Arrays.asList(medi1, medi2, medi3));


        ProcessoClinico pc1 = new ProcessoClinico(null, "13122", LocalDate.now());
        ProcessoClinico pc2 = new ProcessoClinico(null, "16122", LocalDate.now());

        Paciente p1 = new Paciente(null, "Maria", "maria@gmail.com", encoder.encode("1010"), true, "15476621", LocalDate.parse("1999-10-19"), "250854856", m1, null);
        Paciente p2 = new Paciente(null, "Fabio", "fabio@gmail.com", encoder.encode("1011"), true, "11239183", LocalDate.parse("2001-03-12"), "213982713", m1, null);

        pacienteRepository.saveAll(Arrays.asList(p1, p2));
        p1.setProcessoClinico(pc1);
        p2.setProcessoClinico(pc2);
        processoClinicoRepo.saveAll(Arrays.asList(pc1, pc2));

        Alergia a1 = new Alergia(null, Gravidade.GRAVE, "Reação anafilática em 2020", pc1);
        a1.setSubstancia(s1);
        alergiaRepository.save(a1);


        Especialidade e1 = new Especialidade(null, "Cardiologia");
        Especialidade e2 = new Especialidade(null, "Pneumologia");


        especialidadeRepo.saveAll(Arrays.asList(e1, e2));

        Medico med1 = new Medico(null, "Henrique", "henrique@gmail.com", encoder.encode("1010"), true, "131622");
        Medico med2 = new Medico(null, "Jony", "jony@gmail.com", encoder.encode("1010"), true, "111322");


        Collections.addAll(med1.getEspecialidade(), e1, e2);
        med2.getEspecialidade().add(e2);

        medicoRepo.saveAll(Arrays.asList(med1, med2));

        AtribuicaoClinica atribuicaoClinica = new AtribuicaoClinica(LocalDate.of(2020, 10, 12), null, pc1, med1);

        atribuicaoClinicaRepository.save(atribuicaoClinica);

        HorarioTrabalho h1 = new HorarioTrabalho(null, DayOfWeek.MONDAY, LocalTime.parse("10:10"), LocalTime.parse("12:45"), 30, true, med1);
        HorarioTrabalho h2 = new HorarioTrabalho(null, DayOfWeek.TUESDAY, LocalTime.parse("10:10"), LocalTime.parse("12:45"), 30, true, med1);
        HorarioTrabalho h3 = new HorarioTrabalho(null, DayOfWeek.WEDNESDAY, LocalTime.parse("10:10"), LocalTime.parse("12:45"), 30, true, med1);

        HorarioTrabalho h4 = new HorarioTrabalho(null, DayOfWeek.WEDNESDAY, LocalTime.parse("10:10"), LocalTime.parse("12:45"), 30, true, med2);
        HorarioTrabalho h5 = new HorarioTrabalho(null, DayOfWeek.TUESDAY, LocalTime.parse("10:10"), LocalTime.parse("12:45"), 30, true, med2);


        horarioTrabalhoRepo.saveAll(Arrays.asList(h1,h2,h3,h4,h5));

        Vaga v1 = new Vaga(null, LocalDateTime.parse("2026-11-29T11:34:50"), LocalDateTime.parse("2026-11-29T12:04:50"), EstadoVaga.LIVRE, h1);
        Vaga v2 = new Vaga(null, LocalDateTime.parse("2026-11-30T11:34:50"), LocalDateTime.parse("2026-11-29T12:04:50"), EstadoVaga.LIVRE, h5);
        vagaRepo.saveAll(Arrays.asList(v1,v2));

        Consulta c1 = new Consulta(null, EstadoConsulta.AGENDADA, LocalDateTime.now(), false, v1, med2, p1, e1);

        consultaRepo.save(c1);

        v1.setEstado(EstadoVaga.OCUPADA);

        vagaRepo.save(v1);



    }
}
