package com.gestaohospitalar.sistemahospitalar.agendamento.resource;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Consulta;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.dto.ConsultaDTO;
import com.gestaohospitalar.sistemahospitalar.agendamento.service.ConsultaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/schedule")
public class ConsultaResource {


    @Autowired
    private ConsultaService service;

    @GetMapping(value = "/{vagaId}/{pacienteId}")
    public ResponseEntity<ConsultaDTO> schedule(@PathVariable Long vagaId, @PathVariable Long pacienteId) {
        Consulta obj = service.schedule(vagaId, pacienteId);
        return ResponseEntity.ok().body(new ConsultaDTO(obj));
    }
}



