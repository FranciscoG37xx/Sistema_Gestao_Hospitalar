package com.gestaohospitalar.desktop;

import com.gestaohospitalar.desktop.controller.LoginController;
import com.gestaohospitalar.desktop.controller.PacientesEnfermeiroController;
import com.gestaohospitalar.desktop.service.ClinicoApiService;
import com.gestaohospitalar.desktop.session.SessionManager;
import com.gestaohospitalar.desktop.view.AgendaPrescricaoView;
import com.gestaohospitalar.desktop.view.FeedbackDialogs;
import com.gestaohospitalar.desktop.view.LoginView;
import com.gestaohospitalar.desktop.view.PacientesEnfermeiroView;
import java.net.URL;
import java.util.concurrent.atomic.AtomicBoolean;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    private Stage stage;
    private ClinicoApiService apiService;
    private LoginView loginView;
    private PacientesEnfermeiroView pacientesView;
    private AgendaPrescricaoView agendaPrescricaoView;
    private final AtomicBoolean avisoAberto = new AtomicBoolean(false);

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        this.stage.setTitle("Sistema de Gestão Hospitalar — Login");

        this.apiService = new ClinicoApiService();

        SessionManager.getInstance().configurarCallbacks(
                this::tratarAvisoInatividade,
                () -> {
                    FeedbackDialogs.mostrarSessaoTerminada();
                    abrirLogin();
                }
        );

        this.loginView = new LoginView(
                new LoginController(apiService, this::abrirVistaClinica)
        );

        this.pacientesView = new PacientesEnfermeiroView(
                new PacientesEnfermeiroController(apiService, this::abrirLogin)
        );

        this.agendaPrescricaoView = new AgendaPrescricaoView(apiService, this::abrirLogin);

        Scene scene = new Scene(loginView.getRoot(), 1120, 680);
        URL cssUrl = getClass().getResource("/css/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        this.stage.setScene(scene);
        this.stage.show();
    }

    private void tratarAvisoInatividade(long segundosRestantes) {
        if (!avisoAberto.compareAndSet(false, true)) {
            return;
        }
        try {
            boolean continuar = FeedbackDialogs.mostrarAvisoInatividade(segundosRestantes);
            if (continuar) {
                SessionManager.getInstance().renovarInatividade();
            } else {
                abrirLogin();
            }
        } finally {
            avisoAberto.set(false);
        }
    }

    private void abrirVistaClinica() {
        String perfil = SessionManager.getInstance().getPerfil();
        if ("MEDICO".equalsIgnoreCase(perfil)) {
            if (stage.getScene() != null) {
                stage.getScene().setRoot(agendaPrescricaoView.getRoot());
            }
            stage.setTitle("Sistema de Gestão Hospitalar — Médico");
            agendaPrescricaoView.carregarAgenda();
            return;
        }

        if (stage.getScene() != null) {
            stage.getScene().setRoot(pacientesView.getRoot());
        }
        if ("ENFERMEIRO".equalsIgnoreCase(perfil)) {
            stage.setTitle("Sistema de Gestão Hospitalar — Enfermagem");
        } else {
            stage.setTitle("Sistema de Gestão Hospitalar — Módulo Clínico");
        }
        pacientesView.carregar();
    }

    private void abrirLogin() {
        SessionManager.getInstance().expirarSessao();
        loginView.limparCampos();
        stage.setTitle("Sistema de Gestão Hospitalar — Login");
        if (stage.getScene() != null) {
            stage.getScene().setRoot(loginView.getRoot());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}