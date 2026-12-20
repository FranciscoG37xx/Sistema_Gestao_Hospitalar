package com.gestaohospitalar.sistemahospitalar.validacao.service;

import com.gestaohospitalar.sistemahospitalar.clinico.entities.Alergia;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.ProcessoClinico;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.LinhaPrescricao;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.Medicamento;
import com.gestaohospitalar.sistemahospitalar.validacao.entities.AlertaClinico;
import com.gestaohospitalar.sistemahospitalar.validacao.entities.enums.NivelAlerta;
import com.gestaohospitalar.sistemahospitalar.validacao.repository.AlertaClinicoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class MotorRegrasClinicasService {

    @Autowired
    private AlertaClinicoRepository repo;

    public List<AlertaClinico> verify(LinhaPrescricao linhaPrescricao, ProcessoClinico processoClinico) {

        List<AlertaClinico> alertaClinico = new ArrayList<>();

        Medicamento medicamento = linhaPrescricao.getMedicamento();


        for(Alergia a : processoClinico.getAlergia()) {


            if(medicamento.getSubstancia().contains(a.getSubstancia())) {
                AlertaClinico alerta = new AlertaClinico(null, "Patient allergic to the substance", NivelAlerta.BLOQUEANTE, "ALLERGY", null, null, linhaPrescricao.getPrescricao(), null);
                alertaClinico.add(alerta);
            }
        }

        if(Integer.parseInt(linhaPrescricao.getDose()) > medicamento.getDoseMaxDiariaMg()) {
            AlertaClinico alerta = new AlertaClinico(null, "Maximum dosage reached for this medication", NivelAlerta.AVISO, "DOSAGE", null, null, linhaPrescricao.getPrescricao(), null);
            alertaClinico.add(alerta);
        }

        alertaClinico.sort(Comparator.comparing(AlertaClinico::getNivel));

        return alertaClinico;
    }
}
