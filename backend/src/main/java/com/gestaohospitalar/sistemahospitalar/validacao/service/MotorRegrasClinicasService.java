package com.gestaohospitalar.sistemahospitalar.validacao.service;

import com.gestaohospitalar.sistemahospitalar.clinico.entities.Alergia;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.ProcessoClinico;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.LinhaPrescricao;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.Medicamento;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.Substancia;
import com.gestaohospitalar.sistemahospitalar.validacao.entities.AlertaClinico;
import com.gestaohospitalar.sistemahospitalar.validacao.entities.enums.NivelAlerta;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class MotorRegrasClinicasService {

    public List<AlertaClinico> verify(LinhaPrescricao linhaPrescricao, ProcessoClinico processoClinico) {

        List<AlertaClinico> alertaClinico = new ArrayList<>();

        if (linhaPrescricao == null) {
            return alertaClinico;
        }

        Medicamento medicamento = linhaPrescricao.getMedicamento();
        if (medicamento == null) {
            return alertaClinico;
        }

        Set<Substancia> substanciasMedicamento = medicamento.getSubstancia();
        if (substanciasMedicamento != null && !substanciasMedicamento.isEmpty()
                && processoClinico != null && processoClinico.getAlergia() != null) {
            for (Alergia a : processoClinico.getAlergia()) {
                Substancia substanciaAlergia = (a != null) ? a.getSubstancia() : null;
                if (substanciaAlergia != null && substanciasMedicamento.contains(substanciaAlergia)) {
                    AlertaClinico alerta = new AlertaClinico(
                            null,
                            "Patient allergic to the substance",
                            NivelAlerta.BLOQUEANTE,
                            "ALLERGY",
                            null,
                            null,
                            linhaPrescricao.getPrescricao(),
                            null
                    );
                    alertaClinico.add(alerta);
                }
            }
        }

        String doseStr = linhaPrescricao.getDose();
        if (doseStr != null && !doseStr.isBlank()) {
            try {
                int doseMg = Integer.parseInt(doseStr.replaceAll("[^0-9-]", ""));
                if (doseMg > medicamento.getDoseMaxDiariaMg()) {
                    AlertaClinico alerta = new AlertaClinico(
                            null,
                            "Maximum dosage reached for this medication",
                            NivelAlerta.AVISO,
                            "DOSAGE",
                            null,
                            null,
                            linhaPrescricao.getPrescricao(),
                            null
                    );
                    alertaClinico.add(alerta);
                }
            } catch (NumberFormatException ignored) {
                // Evita rebentar se a dose não tiver valor numérico válido
            }
        }

        alertaClinico.sort((a, b) -> {
            NivelAlerta n1 = (a != null) ? a.getNivel() : null;
            NivelAlerta n2 = (b != null) ? b.getNivel() : null;
            if (Objects.equals(n1, n2)) {
                return 0;
            }
            if (n1 == null) {
                return 1;
            }
            if (n2 == null) {
                return -1;
            }
            return n1.compareTo(n2);
        });

        return alertaClinico;
    }
}