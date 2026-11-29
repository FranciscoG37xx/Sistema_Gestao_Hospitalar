package com.gestaohospitalar.sistemahospitalar.agendamento.resource;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.HorarioTrabalho;
import com.gestaohospitalar.sistemahospitalar.agendamento.service.HorarioTrabalhoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(value = "/schedules")
public class HorarioTrabalhoResource {


    @Autowired
    private HorarioTrabalhoService service;

    @GetMapping(value = "/doctor/{id}")
    public ResponseEntity<List<HorarioTrabalho>> findByMedicoId(@PathVariable Long id) {
        List<HorarioTrabalho> obj = service.findByMedicoId(id);
        return ResponseEntity.ok().body(obj);
    }
}



