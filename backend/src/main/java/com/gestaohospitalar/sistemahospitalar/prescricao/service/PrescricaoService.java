package com.gestaohospitalar.sistemahospitalar.prescricao.service;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.service.ConsultaService;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.Alergia;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.ProcessoClinico;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Medico;
import com.gestaohospitalar.sistemahospitalar.identidade.service.MedicoService;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.LinhaPrescricao;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.Medicamento;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.Prescricao;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.dto.LinhaPrescricaoDTO;
import com.gestaohospitalar.sistemahospitalar.prescricao.enums.EstadoPrescricao;
import com.gestaohospitalar.sistemahospitalar.prescricao.repository.LinhaPrescricaoRepository;
import com.gestaohospitalar.sistemahospitalar.prescricao.repository.PrescricaoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class PrescricaoService {

    @Autowired
    private PrescricaoRepository repo;

    @Autowired
    private LinhaPrescricaoRepository linhaPrescricaoRepository;

    @Autowired
    private MedicoService medicoService;

    @Autowired
    private MedicamentoService medicamentoService;

    @Autowired
    private ConsultaService consultaService;

    public Prescricao create(LinhaPrescricaoDTO linhaPrescricaoDTO, Long medicoId, Long consultaId, Long medicamentoId) {

        Medico medico = medicoService.findById(medicoId);

        Medicamento medicamento = medicamentoService.findById(medicamentoId);

        LocalDateTime initialDate = LocalDateTime.now();

        LocalDate expirationDate = initialDate.toLocalDate().plusDays(30);

        Consulta consulta = consultaService.findById(consultaId);

        ProcessoClinico processoClinico = consulta.getPaciente().getProcessoClinico();

        for(Alergia a : processoClinico.getAlergia()) {

            if(medicamento.getSubstancia().contains(a.getSubstancia())) {
                throw new IllegalStateException("Patient is allergic to one of the substances");
            }

        }

        Prescricao prescricao = new Prescricao(null, initialDate, expirationDate, EstadoPrescricao.EMITIDA, true, consulta, medico, consulta.getPaciente().getProcessoClinico());

        LinhaPrescricao linhaPrescricao = new LinhaPrescricao(null, linhaPrescricaoDTO.getDose(), linhaPrescricaoDTO.getPosologia(), linhaPrescricaoDTO.getDuracaoDias(), prescricao, medicamento);

        prescricao.getLinhaPrescricao().add(linhaPrescricao);

        repo.save(prescricao);

        linhaPrescricaoRepository.save(linhaPrescricao);

        return prescricao;
    }
}
