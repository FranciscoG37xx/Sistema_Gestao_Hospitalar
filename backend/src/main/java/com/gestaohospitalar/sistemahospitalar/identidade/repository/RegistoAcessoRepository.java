package com.gestaohospitalar.sistemahospitalar.identidade.repository;

import com.gestaohospitalar.sistemahospitalar.identidade.entities.RegistoAcesso;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistoAcessoRepository extends JpaRepository<RegistoAcesso, Long> {
}
