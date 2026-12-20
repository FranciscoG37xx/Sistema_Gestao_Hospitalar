package com.gestaohospitalar.sistemahospitalar.prescricao.service;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.service.ConsultaService;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.Alergia;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.ProcessoClinico;
import com.gestaohospitalar.sistemahospitalar.exceptions.services.ClinicalAlertException;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Medico;
import com.gestaohospitalar.sistemahospitalar.identidade.service.MedicoService;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.LinhaPrescricao;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.Medicamento;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.Prescricao;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.dto.LinhaPrescricaoDTO;
import com.gestaohospitalar.sistemahospitalar.prescricao.enums.EstadoPrescricao;
import com.gestaohospitalar.sistemahospitalar.prescricao.repository.LinhaPrescricaoRepository;
import com.gestaohospitalar.sistemahospitalar.prescricao.repository.PrescricaoRepository;
import com.gestaohospitalar.sistemahospitalar.validacao.entities.AlertaClinico;
import com.gestaohospitalar.sistemahospitalar.validacao.entities.enums.NivelAlerta;
import com.gestaohospitalar.sistemahospitalar.validacao.repository.AlertaClinicoRepository;
import com.gestaohospitalar.sistemahospitalar.validacao.service.MotorRegrasClinicasService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PrescricaoService {

    @Autowired
    private PrescricaoRepository repo;

    @Autowired
    private AlertaClinicoRepository alertaClinicoRepository;

    @Autowired
    private LinhaPrescricaoRepository linhaPrescricaoRepository;

    @Autowired
    private MedicoService medicoService;

    @Autowired
    private MedicamentoService medicamentoService;

    @Autowired
    private ConsultaService consultaService;

    @Autowired
    private MotorRegrasClinicasService motorRegrasClinicasService;


    public Prescricao create(LinhaPrescricaoDTO linhaPrescricaoDTO, Long medicoId, Long consultaId, Long medicamentoId) {

        Medico medico = medicoService.findById(medicoId);

        Medicamento medicamento = medicamentoService.findById(medicamentoId);

        LocalDateTime initialDate = LocalDateTime.now();

        LocalDate expirationDate = initialDate.toLocalDate().plusDays(30);

        Consulta consulta = consultaService.findById(consultaId);

        ProcessoClinico processoClinico = consulta.getPaciente().getProcessoClinico();

        Prescricao prescricao = new Prescricao(null, initialDate, expirationDate, EstadoPrescricao.EMITIDA, true, consulta, medico, consulta.getPaciente().getProcessoClinico());

        LinhaPrescricao linhaPrescricao = new LinhaPrescricao(null, linhaPrescricaoDTO.getDose(), linhaPrescricaoDTO.getPosologia(), linhaPrescricaoDTO.getDuracaoDias(), prescricao, medicamento);

        prescricao.getLinhaPrescricao().add(linhaPrescricao);

        List<AlertaClinico> alertaClinico = motorRegrasClinicasService.verify(linhaPrescricao, processoClinico);

        for(AlertaClinico a : alertaClinico) {
            NivelAlerta nivel = a.getNivel();

            if(nivel == NivelAlerta.BLOQUEANTE || nivel == NivelAlerta.AVISO) {
                if(linhaPrescricaoDTO.getJustificacao() == null) {
                    if(a.getRegra().equals("DOSAGE")) {
                        throw new ClinicalAlertException(alertaClinico, "No justification for dosage provided");
                    } else if (a.getRegra().equals("ALLERGY")) {
                        throw new ClinicalAlertException(alertaClinico, "No justification provided to prescript allergic medication");
                    } else {
                        throw new ClinicalAlertException(alertaClinico, "No justification provided");
                    }
                } else {
                    a.setJustificacao(linhaPrescricaoDTO.getJustificacao());
                    a.setConfirmadoEm(LocalDateTime.now());
                    a.setMedico(medico);
                }
            }
        }

        repo.save(prescricao);

        alertaClinicoRepository.saveAll(alertaClinico);

        linhaPrescricaoRepository.save(linhaPrescricao);

        return prescricao;
    }
}
