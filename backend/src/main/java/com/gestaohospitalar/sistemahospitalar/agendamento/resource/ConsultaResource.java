package com.gestaohospitalar.sistemahospitalar.agendamento.resource;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.dto.ConsultaDTO;
import com.gestaohospitalar.sistemahospitalar.agendamento.service.ConsultaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

// No authentication exists yet: the patient is identified by the pacienteId in the path.
@RestController
@RequestMapping(value = "/schedule")
public class ConsultaResource {


    @Autowired
    private ConsultaService service;

    @PostMapping(value = "/{vagaId}/{pacienteId}")
    public ResponseEntity<ConsultaDTO> schedule(@PathVariable Long vagaId, @PathVariable Long pacienteId) {
        Consulta obj = service.schedule(vagaId, pacienteId);
        return ResponseEntity.ok().body(new ConsultaDTO(obj));
    }

    @GetMapping(value = "/patient/{pacienteId}")
    public ResponseEntity<List<ConsultaDTO>> findByPaciente(@PathVariable Long pacienteId) {
        List<Consulta> list = service.findByPacienteId(pacienteId);
        List<ConsultaDTO> listDto = list.stream().map(x -> new ConsultaDTO(x)).collect(Collectors.toList());
        return ResponseEntity.ok().body(listDto);
    }

    @PutMapping(value = "/patient/{pacienteId}/{consultaId}/cancel")
    public ResponseEntity<ConsultaDTO> cancelSchedule(@PathVariable Long pacienteId, @PathVariable Long consultaId) {
        Consulta obj = service.cancelSchedule(consultaId, pacienteId);
        return ResponseEntity.ok().body(new ConsultaDTO(obj));
    }

    @PutMapping(value = "/patient/{pacienteId}/{consultaId}/reschedule/{novaVagaId}")
    public ResponseEntity<ConsultaDTO> reSchedule(@PathVariable Long pacienteId, @PathVariable Long consultaId, @PathVariable Long novaVagaId) {
        Consulta obj = service.updateSchedule(consultaId, novaVagaId, pacienteId);
        return ResponseEntity.ok().body(new ConsultaDTO(obj));
    }
}
