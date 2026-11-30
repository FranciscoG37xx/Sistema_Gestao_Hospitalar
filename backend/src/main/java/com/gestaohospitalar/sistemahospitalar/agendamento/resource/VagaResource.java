package com.gestaohospitalar.sistemahospitalar.agendamento.resource;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.HorarioTrabalho;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Vaga;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoVaga;
import com.gestaohospitalar.sistemahospitalar.agendamento.service.HorarioTrabalhoService;
import com.gestaohospitalar.sistemahospitalar.agendamento.service.VagaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping(value = "/slots")
public class VagaResource {


    @Autowired
    private VagaService service;

    @GetMapping(value = "/doctor/{id}/{inicioDia}")
    public ResponseEntity<List<Vaga>> findByMedicoId(@PathVariable Long id, @PathVariable LocalDate inicioDia) {
        List<Vaga> obj = service.findByMedicoIdAndEstadoAndInicioBetween(id, inicioDia);
        return ResponseEntity.ok().body(obj);
    }
}



