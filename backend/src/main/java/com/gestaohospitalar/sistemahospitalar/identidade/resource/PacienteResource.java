package com.gestaohospitalar.sistemahospitalar.identidade.resource;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.dto.ConsultaDTO;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.NotaClinica;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.ProcessoClinico;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.dto.NotaClinicaDTO;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.dto.ProcessoClinicoDTO;
import com.gestaohospitalar.sistemahospitalar.clinico.repository.AtribuicaoClinicaRepository;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Medico;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Paciente;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.dto.PacienteDTO;
import com.gestaohospitalar.sistemahospitalar.identidade.service.MedicoService;
import com.gestaohospitalar.sistemahospitalar.identidade.service.PacienteService;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.Prescricao;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.dto.PrescricaoDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping(value = "/patients")
public class PacienteResource {

    @Autowired
    private PacienteService service;

    @Autowired
    private MedicoService medicoService;

    @GetMapping
    public ResponseEntity<List<PacienteDTO>> findAll() {
        List<Paciente> list = service.findAll();
        List<PacienteDTO> listDto = list.stream().map(x -> new PacienteDTO(x)).collect(Collectors.toList());
        return ResponseEntity.ok().body(listDto);
    }

    @GetMapping(value = "/{id}")
    public ResponseEntity<PacienteDTO> findById(@PathVariable Long id) {
        Paciente obj = service.findById(id);
        return ResponseEntity.ok().body(new PacienteDTO(obj));
    }

    @GetMapping(value = "/{id}/appointments")
    public ResponseEntity<Set<ConsultaDTO>> findAllAppointments(@PathVariable Long id) {
        Paciente obj = service.findById(id);
        Set<Consulta> list = obj.getConsultas();
        Set<ConsultaDTO> listDto = list.stream().map(x -> new ConsultaDTO(x)).collect(Collectors.toSet());
        return ResponseEntity.ok().body(listDto);
    }

    @GetMapping(value = "/{id}/notes")
    public ResponseEntity<Set<NotaClinicaDTO>> findAllNotes(@PathVariable Long id) {
        Paciente obj = service.findById(id);
        Set<NotaClinica> list = obj.getProcessoClinico().getNotaClinica();
        Set<NotaClinicaDTO> listDto = list.stream().map(x -> new NotaClinicaDTO(x)).collect(Collectors.toSet());
        return ResponseEntity.ok().body(listDto);
    }

    @GetMapping(value = "/prescriptions/{id}")
    public ResponseEntity<Set<PrescricaoDTO>> findALlPrescriptions(@PathVariable Long id) {
        Paciente obj = service.findById(id);
        Set<Prescricao> list = obj.getProcessoClinico().getPrescricao();
        Set<PrescricaoDTO> listDto = list.stream().map(x -> new PrescricaoDTO(x)).collect(Collectors.toSet());
        return ResponseEntity.ok().body(listDto);
    }

    @GetMapping(value = "/{patientId}/clinical/{doctorId}")
    public ResponseEntity<ProcessoClinicoDTO> getPatientClinicalProccess(@PathVariable Long patientId, @PathVariable Long doctorId) {
        ProcessoClinico obj = service.findClinicalProcess(doctorId, patientId);
        return ResponseEntity.ok().body(new ProcessoClinicoDTO(obj));
    }
}
