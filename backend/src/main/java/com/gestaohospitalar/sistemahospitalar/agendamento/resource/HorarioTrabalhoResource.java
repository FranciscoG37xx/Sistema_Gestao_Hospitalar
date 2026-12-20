package com.gestaohospitalar.sistemahospitalar.agendamento.resource;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.HorarioTrabalho;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.dto.HorarioTrabalhoDTO;
import com.gestaohospitalar.sistemahospitalar.agendamento.service.HorarioTrabalhoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping(value = "/doctor/{id}")
    public ResponseEntity<HorarioTrabalhoDTO> create(@RequestBody HorarioTrabalhoDTO horarioDto, @PathVariable Long id) {
        HorarioTrabalho obj = service.create(horarioDto, id);
        return ResponseEntity.ok().body(new HorarioTrabalhoDTO(obj));
    }

    @PutMapping(value = "/{horarioId}")
    public ResponseEntity<HorarioTrabalhoDTO> update(@RequestBody HorarioTrabalhoDTO horarioDto, @PathVariable Long horarioId) {
        HorarioTrabalho obj = service.update(horarioDto, horarioId);
        return ResponseEntity.ok().body(new HorarioTrabalhoDTO(obj));
    }
}



