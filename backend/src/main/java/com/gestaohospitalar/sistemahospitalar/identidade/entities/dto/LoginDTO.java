package com.gestaohospitalar.sistemahospitalar.identidade.entities.dto;

import com.gestaohospitalar.sistemahospitalar.identidade.entities.Utilizador;

public class LoginDTO {

    private String email;
    private String password;

    public LoginDTO() {}

    public LoginDTO(Utilizador obj) {
        this.email = obj.getEmail();
        this.password = obj.getPasswordHash();
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }
}
