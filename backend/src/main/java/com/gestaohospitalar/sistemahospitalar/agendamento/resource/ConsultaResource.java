package com.gestaohospitalar.sistemahospitalar.agendamento.resource;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Vaga;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.dto.ConsultaDTO;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.dto.VagaDTO;
import com.gestaohospitalar.sistemahospitalar.agendamento.service.ConsultaService;
import com.gestaohospitalar.sistemahospitalar.agendamento.service.VagaService;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Paciente;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.dto.PacienteDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin
@RestController
@RequestMapping(value = "/schedule")
public class ConsultaResource {


    @Autowired
    private ConsultaService service;

    @PostMapping(value = "/{vagaId}/{pacienteId}/{especialidadeId}")
    public ResponseEntity<ConsultaDTO> schedule(@PathVariable Long vagaId, @PathVariable Long pacienteId, @PathVariable Long especialidadeId) {
        Consulta obj = service.schedule(vagaId, pacienteId, especialidadeId);
        return ResponseEntity.ok().body(new ConsultaDTO(obj));
    }

    @PutMapping(value = "/{consultaId}/cancel")
    public ResponseEntity<ConsultaDTO> updateSchedule(@PathVariable Long consultaId) {
        Consulta obj = service.cancelSchedule(consultaId);
        return ResponseEntity.ok().body(new ConsultaDTO(obj));
    }

    @PutMapping(value = "/{consultaId}/reschedule/{newVagaId}")
    public ResponseEntity<ConsultaDTO> reSchedule(@PathVariable Long consultaId, @PathVariable Long newVagaId) {
        Consulta obj = service.updateSchedule(consultaId, newVagaId);
        return ResponseEntity.ok().body(new ConsultaDTO(obj));
    }
}



