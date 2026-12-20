package com.gestaohospitalar.sistemahospitalar.identidade.resource;

import com.gestaohospitalar.sistemahospitalar.identidade.entities.Utilizador;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.dto.LoginDTO;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.dto.UtilizadorDTO;
import com.gestaohospitalar.sistemahospitalar.identidade.service.UtilizadorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin
@RestController
public class UtilizadorResource {

    @Autowired
    private UtilizadorService service;

    @PostMapping(value = "/login")
    public ResponseEntity<UtilizadorDTO> login(@RequestBody LoginDTO loginDTO) {
        Utilizador obj = service.login(loginDTO.getEmail(), loginDTO.getPassword());
        return ResponseEntity.ok().body(new UtilizadorDTO(obj));
    }
}
