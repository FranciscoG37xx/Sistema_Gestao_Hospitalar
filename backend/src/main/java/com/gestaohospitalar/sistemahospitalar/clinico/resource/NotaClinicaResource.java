package com.gestaohospitalar.sistemahospitalar.clinico.resource;

import com.gestaohospitalar.sistemahospitalar.clinico.entities.NotaClinica;
import com.gestaohospitalar.sistemahospitalar.clinico.entities.dto.NotaClinicaDTO;
import com.gestaohospitalar.sistemahospitalar.clinico.service.NotaClinicaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/notes")
public class NotaClinicaResource {

    @Autowired
    private NotaClinicaService service;

    @PostMapping(value = "/{medicoId}/{consultaId}")
    public ResponseEntity<NotaClinicaDTO> create(@RequestBody NotaClinicaDTO notaClinicaDTO, @PathVariable Long medicoId, @PathVariable Long consultaId) {
        NotaClinica obj = service.create(notaClinicaDTO, medicoId, consultaId);
        return ResponseEntity.ok().body(new NotaClinicaDTO(obj));
    }

    @PutMapping(value = "/{medicoId}/{notaClinicaId}")
    public ResponseEntity<NotaClinicaDTO> update(@RequestBody NotaClinicaDTO notaClinicaDTO, @PathVariable Long medicoId, @PathVariable Long notaClinicaId) {
        NotaClinica obj = service.update(notaClinicaDTO, medicoId, notaClinicaId);
        return ResponseEntity.ok().body(new NotaClinicaDTO(obj));
    }

}
