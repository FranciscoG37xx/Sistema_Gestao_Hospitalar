package com.gestaohospitalar.sistemahospitalar.identidade.repository;

import com.gestaohospitalar.sistemahospitalar.identidade.entities.Utilizador;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UtilizadorRepository extends JpaRepository<Utilizador, Long> {

    Utilizador findByEmail(String email);
}
