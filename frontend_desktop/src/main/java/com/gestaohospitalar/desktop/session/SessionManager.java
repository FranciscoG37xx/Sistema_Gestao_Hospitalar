package com.gestaohospitalar.desktop.session;

import java.time.Duration;
import java.time.Instant;
import java.util.function.Consumer;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;

public class SessionManager {

    private static final SessionManager INSTANCE = new SessionManager();
    private static final long TIMEOUT_SEGUNDOS = 15 * 60;
    private static final long AVISO_SEGUNDOS = 60;

    private Long userId;
    private String token;
    private String nome;
    private String perfil;
    private Instant ultimaAtividade = Instant.now();
    private boolean avisoMostrado = false;

    private Timeline monitor;
    private Consumer<Long> onAvisoInatividade;
    private Runnable onSessaoExpirada;

    private SessionManager() {}

    public static SessionManager getInstance() {
        return INSTANCE;
    }

    public void configurarCallbacks(Consumer<Long> onAvisoInatividade, Runnable onSessaoExpirada) {
        this.onAvisoInatividade = onAvisoInatividade;
        this.onSessaoExpirada = onSessaoExpirada;
    }

    public void iniciarSessao(String token, String nome, String perfil) {
        iniciarSessao(null, token, nome, perfil, this.onAvisoInatividade, this.onSessaoExpirada);
    }

    public void iniciarSessao(Long userId, String token, String nome, String perfil) {
        iniciarSessao(userId, token, nome, perfil, this.onAvisoInatividade, this.onSessaoExpirada);
    }

    public void iniciarSessao(Long userId, String token, String nome, String perfil,
                              Consumer<Long> onAvisoInatividade, Runnable onSessaoExpirada) {
        this.userId = userId;
        this.token = token;
        this.nome = nome;
        this.perfil = perfil;
        this.onAvisoInatividade = onAvisoInatividade;
        this.onSessaoExpirada = onSessaoExpirada;
        renovarInatividade();

        if (monitor != null) {
            monitor.stop();
        }
        monitor = new Timeline(new KeyFrame(javafx.util.Duration.seconds(1), e -> tick()));
        monitor.setCycleCount(Timeline.INDEFINITE);
        monitor.play();
    }

    public void renovarInatividade() {
        this.ultimaAtividade = Instant.now();
        this.avisoMostrado = false;
    }

    private void tick() {
        if (!isAutenticado()) {
            return;
        }
        long decorrido = Duration.between(ultimaAtividade, Instant.now()).getSeconds();
        long restante = TIMEOUT_SEGUNDOS - decorrido;

        if (restante <= 0) {
            expirarSessao();
            if (onSessaoExpirada != null) {
                Platform.runLater(onSessaoExpirada);
            }
        } else if (restante <= AVISO_SEGUNDOS) {
            if (!avisoMostrado) {
                avisoMostrado = true;
            }
            if (onAvisoInatividade != null) {
                Platform.runLater(() -> onAvisoInatividade.accept(restante));
            }
        }
    }

    public void expirarSessao() {
        this.userId = null;
        this.token = null;
        this.nome = null;
        this.perfil = null;
        this.avisoMostrado = false;
        if (monitor != null) {
            monitor.stop();
            monitor = null;
        }
    }

    public boolean isAutenticado() {
        return userId != null || (token != null && !token.isBlank());
    }

    public boolean temPerfil(String esperado) {
        return perfil != null && perfil.equalsIgnoreCase(esperado);
    }

    public Long getUserId() {
        return userId;
    }

    public String getToken() {
        return token;
    }

    public String getNome() {
        return nome;
    }

    public String getUtilizadorNome() {
        return nome;
    }

    public String getPerfil() {
        return perfil;
    }
}