package com.gestaohospitalar.sistemahospitalar.identidade.resource;

import com.gestaohospitalar.sistemahospitalar.identidade.entities.Medico;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.dto.MedicoDTO;
import com.gestaohospitalar.sistemahospitalar.identidade.service.MedicoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin
@RestController
@RequestMapping(value = "/doctors")
public class MedicoResource {

    @Autowired
    private MedicoService service;

    @GetMapping
    public ResponseEntity<List<MedicoDTO>> findAll() {
        List<Medico> list = service.findAll();
        List<MedicoDTO> listDto = list.stream().map(x -> new MedicoDTO(x)).collect(Collectors.toList());
        return ResponseEntity.ok().body(listDto);
    }
}
