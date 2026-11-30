package com.gestaohospitalar.sistemahospitalar.agendamento.resource;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.HorarioTrabalho;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.dto.HorarioTrabalhoDTO;
import com.gestaohospitalar.sistemahospitalar.agendamento.service.HorarioTrabalhoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping(value = "/schedules")
public class HorarioTrabalhoResource {


    @Autowired
    private HorarioTrabalhoService service;

    @GetMapping(value = "/doctor/{id}")
    public ResponseEntity<List<HorarioTrabalhoDTO>> findByMedicoId(@PathVariable Long id) {
        List<HorarioTrabalho> obj = service.findByMedicoId(id);
        List<HorarioTrabalhoDTO> objDto = obj.stream().map(x -> new HorarioTrabalhoDTO(x)).collect(Collectors.toList());
        return ResponseEntity.ok().body(objDto);
    }
}



