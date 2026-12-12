package com.gestaohospitalar.desktop.session;

import java.util.Objects;
import java.util.Timer;
import java.util.TimerTask;

public class SessionManager {

    private static final long INACTIVITY_TIMEOUT_MS = 15L * 60L * 1000L; // 15 minutos

    private static SessionManager instance;

    private String token;
    private String utilizadorNome;
    private String perfil;
    private boolean sessaoExpirada;
    private Timer inactivityTimer;
    private Runnable onSessionExpiredCallback;

    private SessionManager() {
    }

    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public synchronized void setOnSessionExpiredCallback(Runnable callback) {
        this.onSessionExpiredCallback = callback;
    }

    public synchronized void iniciarSessao(String token, String utilizadorNome, String perfil) {
        this.token = token;
        this.utilizadorNome = utilizadorNome;
        this.perfil = perfil;
        this.sessaoExpirada = false;
        renovarInatividade();
    }

    public synchronized void renovarInatividade() {
        if (!isAutenticado()) {
            return;
        }
        cancelarTimer();
        inactivityTimer = new Timer("session-inactivity-timer", true);
        inactivityTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                expirarSessao();
            }
        }, INACTIVITY_TIMEOUT_MS);
    }

    public void expirarSessao() {
        Runnable cb;
        synchronized (this) {
            limparDadosSessao(true);
            cb = this.onSessionExpiredCallback;
        }
        if (cb != null) {
            cb.run();
        }
    }

    public synchronized void terminarSessao() {
        limparDadosSessao(false);
    }

    private void limparDadosSessao(boolean expirada) {
        cancelarTimer();
        this.token = null;
        this.utilizadorNome = null;
        this.perfil = null;
        this.sessaoExpirada = expirada;
    }

    private void cancelarTimer() {
        if (inactivityTimer != null) {
            inactivityTimer.cancel();
            inactivityTimer = null;
        }
    }

    public synchronized boolean isAutenticado() {
        return token != null && !token.isBlank();
    }

    public synchronized String getToken() {
        return token;
    }

    public synchronized String getUtilizadorNome() {
        return utilizadorNome;
    }

    public synchronized String getPerfil() {
        return perfil;
    }

    public synchronized boolean isSessaoExpirada() {
        return sessaoExpirada;
    }

    public synchronized void limparAvisoSessaoExpirada() {
        this.sessaoExpirada = false;
    }

    public synchronized boolean temPerfil(String perfilEsperado) {
        return perfil != null && perfilEsperado != null
                && Objects.equals(perfil.toUpperCase(), perfilEsperado.toUpperCase());
    }
}