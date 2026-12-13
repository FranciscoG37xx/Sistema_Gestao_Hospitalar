package com.gestaohospitalar.sistemahospitalar.identidade.service;

import com.gestaohospitalar.sistemahospitalar.identidade.entities.Utilizador;
import com.gestaohospitalar.sistemahospitalar.identidade.repository.UtilizadorRepository;
import jdk.jshell.execution.Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UtilizadorService {

    @Autowired
    private UtilizadorRepository repo;

    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(10);

    public Utilizador login(String email, String password) {
        Utilizador user = repo.findByEmail(email);
        if(user == null) {
            throw new IllegalStateException("Email and/or password are incorrect");
        }
        if(encoder.matches(password, user.getPasswordHash())) {
            return user;
        } else {
            throw new IllegalStateException("Email and/or password are incorrect");
        }
    }
}
