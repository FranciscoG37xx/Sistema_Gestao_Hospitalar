package com.gestaohospitalar.desktop;

import com.gestaohospitalar.desktop.controller.LoginController;
import com.gestaohospitalar.desktop.service.ClinicoApiService;
import com.gestaohospitalar.desktop.session.SessionManager;
import com.gestaohospitalar.desktop.view.FeedbackDialogs;
import com.gestaohospitalar.desktop.view.LoginView;
import com.gestaohospitalar.desktop.view.MainShellView;
import java.net.URL;
import java.util.concurrent.atomic.AtomicBoolean;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    private Stage stage;
    private ClinicoApiService apiService;
    private LoginView loginView;
    private MainShellView mainShellView;
    private final AtomicBoolean avisoAberto = new AtomicBoolean(false);

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        this.stage.setTitle("Sistema de Gestão Hospitalar — Login");

        this.apiService = new ClinicoApiService();

        SessionManager.getInstance().configurarCallbacks(
                this::tratarAvisoInatividade,
                () -> Platform.runLater(() -> {
                    FeedbackDialogs.mostrarSessaoTerminada();
                    abrirLogin();
                })
        );

        LoginController loginController = new LoginController(apiService, this::abrirVistaClinica);
        this.loginView = new LoginView(apiService, loginController, this::abrirVistaClinica);

        Scene scene = new Scene(loginView.getRoot(), 1240, 760);
        aplicarFolhasEstilo(scene);

        this.stage.setScene(scene);
        this.stage.show();
    }

    private void aplicarFolhasEstilo(Scene scene) {
        if (scene == null) return;

        String[] candidatos = {
                "/css/styles.css",
                "/css/app.css",
                "/styles.css"
        };

        URL cssUrl = null;
        for (String caminho : candidatos) {
            cssUrl = getClass().getResource(caminho);
            if (cssUrl != null) {
                System.out.println("CSS carregado: " + caminho);
                break;
            }
        }

        if (cssUrl != null) {
            scene.getStylesheets().setAll(cssUrl.toExternalForm());
        } else {
            System.err.println("AVISO: Nenhum ficheiro CSS encontrado em /css/styles.css, /css/app.css ou /styles.css");
        }
    }

    private void tratarAvisoInatividade(long segundosRestantes) {
        if (!avisoAberto.compareAndSet(false, true)) {
            return;
        }
        Platform.runLater(() -> {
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
        });
    }

    private void abrirVistaClinica() {
        Runnable acao = () -> {
            String perfil = SessionManager.getInstance().getPerfil();
            this.mainShellView = new MainShellView(apiService, this::abrirLogin);

            if (stage.getScene() != null) {
                stage.getScene().setRoot(mainShellView.getRoot());
                aplicarFolhasEstilo(stage.getScene());
            }

            if ("MEDICO".equalsIgnoreCase(perfil) || "CLINICO".equalsIgnoreCase(perfil)) {
                stage.setTitle("Sistema de Gestão Hospitalar — Médico");
                mainShellView.navegarPara(MainShellView.Rota.AGENDA);
            } else if ("ENFERMEIRO".equalsIgnoreCase(perfil)) {
                stage.setTitle("Sistema de Gestão Hospitalar — Enfermeiro");
                mainShellView.navegarPara(MainShellView.Rota.ENFERMEIRO_PACIENTES);
            } else if ("PACIENTE".equalsIgnoreCase(perfil)) {
                stage.setTitle("Sistema de Gestão Hospitalar — Portal do Paciente");
                mainShellView.navegarPara(MainShellView.Rota.PACIENTE_INICIO);
            } else {
                stage.setTitle("Sistema de Gestão Hospitalar — Módulo Clínico");
                mainShellView.navegarPara(MainShellView.Rota.AGENDA);
            }
        };

        if (Platform.isFxApplicationThread()) {
            acao.run();
        } else {
            Platform.runLater(acao);
        }
    }

    private void abrirLogin() {
        Runnable acao = () -> {
            avisoAberto.set(false);
            SessionManager.getInstance().expirarSessao();
            loginView.limparCampos();
            stage.setTitle("Sistema de Gestão Hospitalar — Login");
            if (stage.getScene() != null) {
                stage.getScene().setRoot(loginView.getRoot());
                aplicarFolhasEstilo(stage.getScene());
            }
        };

        if (Platform.isFxApplicationThread()) {
            acao.run();
        } else {
            Platform.runLater(acao);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}