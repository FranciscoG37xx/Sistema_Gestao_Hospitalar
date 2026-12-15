package com.gestaohospitalar.desktop.session;

import java.time.Duration;
import java.time.Instant;

public class SessionManager {

    private static final SessionManager INSTANCE = new SessionManager();
    private static final Duration TIMEOUT_INATIVIDADE = Duration.ofMinutes(30);

    private String token;
    private String utilizadorNome;
    private String perfil;
    private Instant ultimaAtividade;

    private SessionManager() {
    }

    public static SessionManager getInstance() {
        return INSTANCE;
    }

    public void iniciarSessao(String token, String utilizadorNome, String perfil) {
        this.token = token;
        this.utilizadorNome = utilizadorNome;
        this.perfil = perfil != null ? perfil.trim().toUpperCase() : "CLINICO";
        this.ultimaAtividade = Instant.now();
    }

    public void expirarSessao() {
        this.token = null;
        this.utilizadorNome = null;
        this.perfil = null;
        this.ultimaAtividade = null;
    }

    public void renovarInatividade() {
        if (this.token != null && !this.token.isBlank()) {
            this.ultimaAtividade = Instant.now();
        }
    }

    public boolean isAutenticado() {
        if (token == null || token.isBlank()) {
            return false;
        }
        if (ultimaAtividade != null && Duration.between(ultimaAtividade, Instant.now()).compareTo(TIMEOUT_INATIVIDADE) > 0) {
            expirarSessao();
            return false;
        }
        return true;
    }

    public boolean temPerfil(String perfilEsperado) {
        if (!isAutenticado() || perfilEsperado == null) {
            return false;
        }
        return perfilEsperado.equalsIgnoreCase(this.perfil);
    }

    public String getToken() {
        return token;
    }

    public String getUtilizadorNome() {
        return utilizadorNome;
    }

    public String getPerfil() {
        return perfil;
    }
}