package com.gestaohospitalar.sistemahospitalar.prescricao.resource;

import com.gestaohospitalar.sistemahospitalar.prescricao.entities.Prescricao;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.dto.LinhaPrescricaoDTO;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.dto.PrescricaoDTO;
import com.gestaohospitalar.sistemahospitalar.prescricao.service.PrescricaoService;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/prescriptions")
public class PrescricaoResource {

    @Autowired
    private PrescricaoService service;

    @PostMapping(value = "/{medicoId}/{consultaId}/{medicamentoId}")
    public ResponseEntity<PrescricaoDTO> create(@RequestBody LinhaPrescricaoDTO linhaPrescricaoDTO, @PathVariable Long medicoId, @PathVariable Long consultaId , @PathVariable Long medicamentoId) {
        Prescricao obj = service.create(linhaPrescricaoDTO, medicoId, consultaId, medicamentoId);
        return ResponseEntity.ok().body(new PrescricaoDTO(obj));
    }
}
