package com.gestaohospitalar.sistemahospitalar.agendamento.resource;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.HorarioTrabalho;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.Vaga;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.dto.VagaDTO;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoVaga;
import com.gestaohospitalar.sistemahospitalar.agendamento.service.HorarioTrabalhoService;
import com.gestaohospitalar.sistemahospitalar.agendamento.service.VagaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping(value = "/slots")
public class VagaResource {


    @Autowired
    private VagaService service;

    @GetMapping(value = "/doctor/{id}/{data}")
    public ResponseEntity<List<VagaDTO>> findByMedicoId(@PathVariable Long id, @PathVariable LocalDate data) {
        List<Vaga> obj = service.findByMedicoIdAndEstadoAndInicioBetween(id, data);
        List<VagaDTO> objDto = obj.stream().map(x -> new VagaDTO(x)).collect(Collectors.toList());
        return ResponseEntity.ok().body(objDto);
    }

    @PostMapping(value = "/doctor/{id}/generate")
    public ResponseEntity<Map<String, Integer>> gerarVagas(@PathVariable Long id) {
        int criadas = service.gerarVagasProximas4Semanas(id);
        return ResponseEntity.ok().body(Map.of("vagasCriadas", criadas));
    }
}