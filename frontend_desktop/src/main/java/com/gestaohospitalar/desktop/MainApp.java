package com.gestaohospitalar.desktop;

import com.gestaohospitalar.desktop.controller.LoginController;
import com.gestaohospitalar.desktop.controller.PacientesEnfermeiroController;
import com.gestaohospitalar.desktop.service.ClinicoApiService;
import com.gestaohospitalar.desktop.session.SessionManager;
import com.gestaohospitalar.desktop.view.LoginView;
import com.gestaohospitalar.desktop.view.PacientesEnfermeiroView;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

public class MainApp extends Application {

    private Stage stage;
    private LoginView loginView;
    private PacientesEnfermeiroView pacientesView;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        this.stage.setTitle("Sistema de Gestão Hospitalar — Módulo Clínico");

        ClinicoApiService apiService = new ClinicoApiService();

        SessionManager.getInstance().setOnSessionExpiredCallback(() ->
                Platform.runLater(this::mostrarLogin)
        );

        LoginController loginController = new LoginController(apiService, this::mostrarListaPacientes);
        this.loginView = new LoginView(loginController);

        PacientesEnfermeiroController pacientesController =
                new PacientesEnfermeiroController(apiService, this::mostrarLogin);
        this.pacientesView = new PacientesEnfermeiroView(pacientesController);

        mostrarLogin();
        this.stage.show();
    }

    private void mostrarLogin() {
        loginView.atualizarAvisoSessaoExpirada();
        Scene scene = new Scene(loginView.getRoot(), 460, 340);
        aplicarEstilos(scene);
        stage.setScene(scene);
    }

    private void mostrarListaPacientes() {
        Scene scene = new Scene(pacientesView.getRoot(), 720, 460);
        aplicarEstilos(scene);
        scene.addEventFilter(MouseEvent.ANY, e -> SessionManager.getInstance().renovarInatividade());
        scene.addEventFilter(KeyEvent.ANY, e -> SessionManager.getInstance().renovarInatividade());
        stage.setScene(scene);
        pacientesView.carregar();
    }

    private void aplicarEstilos(Scene scene) {
        var cssUrl = getClass().getResource("/css/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}