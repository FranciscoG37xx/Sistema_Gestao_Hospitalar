package com.gestaohospitalar.sistemahospitalar.clinico.resource;

import com.gestaohospitalar.sistemahospitalar.clinico.entities.Diagnostico;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.dto.DiagnosticoDTO;
import com.gestaohospitalar.sistemahospitalar.clinico.service.DiagnosticoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/diagnostic")
public class DiagnosticoResource {

    @Autowired
    private DiagnosticoService service;

    @PostMapping(value = "/{medicoId}/{pacienteId}")
    public ResponseEntity<DiagnosticoDTO> create(@RequestBody DiagnosticoDTO diagnosticoDTO, @PathVariable Long medicoId, @PathVariable Long pacienteId) {

        Diagnostico obj = service.create(diagnosticoDTO, medicoId, pacienteId);
        return ResponseEntity.ok().body(new DiagnosticoDTO(obj));
    }
}
