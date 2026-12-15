package com.gestaohospitalar.desktop;

import com.gestaohospitalar.desktop.controller.LoginController;
import com.gestaohospitalar.desktop.controller.PacientesEnfermeiroController;
import com.gestaohospitalar.desktop.service.ClinicoApiService;
import com.gestaohospitalar.desktop.session.SessionManager;
import com.gestaohospitalar.desktop.view.LoginView;
import com.gestaohospitalar.desktop.view.PacientesEnfermeiroView;
import java.net.URL;
import javafx.application.Application;
import javafx.scene.Scene;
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

        this.loginView = new LoginView(
                new LoginController(apiService, this::abrirVistaClinica)
        );

        this.pacientesView = new PacientesEnfermeiroView(
                new PacientesEnfermeiroController(apiService, this::abrirLogin)
        );

        Scene scene = new Scene(loginView.getRoot(), 1024, 640);
        URL cssUrl = getClass().getResource("/css/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        this.stage.setScene(scene);
        this.stage.show();
    }

    private void abrirVistaClinica() {
        if (stage.getScene() != null) {
            stage.getScene().setRoot(pacientesView.getRoot());
        }
        pacientesView.carregar();
    }

    private void abrirLogin() {
        SessionManager.getInstance().expirarSessao();
        loginView.limparCampos();
        if (stage.getScene() != null) {
            stage.getScene().setRoot(loginView.getRoot());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}