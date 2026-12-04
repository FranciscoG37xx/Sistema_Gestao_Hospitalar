package com.gestaohospitalar.desktop.view;

import com.gestaohospitalar.desktop.controller.LoginController;
import com.gestaohospitalar.desktop.session.SessionManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class LoginView {

    private final VBox root;
    private final Label avisoSessaoExpiradaLabel;
    private final Label erroLabel;
    private final TextField emailField;
    private final PasswordField passwordField;
    private final Button entrarButton;

    public LoginView(LoginController controller) {
        this.root = new VBox(12);
        this.root.setPadding(new Insets(28));
        this.root.setAlignment(Pos.CENTER);
        this.root.setMaxWidth(400);

        Label titulo = new Label("Módulo Clínico — Iniciar Sessão");
        titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        this.avisoSessaoExpiradaLabel = new Label("A sua sessão expirou por inatividade ou tempo limite. Inicie sessão novamente.");
        this.avisoSessaoExpiradaLabel.setWrapText(true);
        this.avisoSessaoExpiradaLabel.setStyle(
                "-fx-background-color: #fff3cd; -fx-text-fill: #664d03; -fx-padding: 10; -fx-background-radius: 6;"
        );
        this.avisoSessaoExpiradaLabel.setVisible(false);
        this.avisoSessaoExpiradaLabel.setManaged(false);

        this.emailField = new TextField();
        this.emailField.setPromptText("Email profissional (ex: enfermeiro@hospital.pt)");

        this.passwordField = new PasswordField();
        this.passwordField.setPromptText("Palavra-passe");

        this.erroLabel = new Label();
        this.erroLabel.setWrapText(true);
        this.erroLabel.setStyle("-fx-text-fill: #b02a37; -fx-font-weight: bold;");
        this.erroLabel.setVisible(false);
        this.erroLabel.setManaged(false);

        this.entrarButton = new Button("Entrar");
        this.entrarButton.setMaxWidth(Double.MAX_VALUE);
        this.entrarButton.setDefaultButton(true);

        this.entrarButton.setOnAction(e -> {
            limparErro();
            controller.autenticar(
                    emailField.getText(),
                    passwordField.getText(),
                    () -> {
                        entrarButton.setDisable(true);
                        emailField.setDisable(true);
                        passwordField.setDisable(true);
                    },
                    () -> {
                        entrarButton.setDisable(false);
                        emailField.setDisable(false);
                        passwordField.setDisable(false);
                    },
                    this::mostrarErro
            );
        });

        this.root.getChildren().addAll(
                titulo,
                avisoSessaoExpiradaLabel,
                emailField,
                passwordField,
                erroLabel,
                entrarButton
        );

        atualizarAvisoSessaoExpirada();
    }

    public Parent getRoot() {
        return root;
    }

    public void atualizarAvisoSessaoExpirada() {
        boolean expirada = SessionManager.getInstance().isSessaoExpirada();
        avisoSessaoExpiradaLabel.setVisible(expirada);
        avisoSessaoExpiradaLabel.setManaged(expirada);
        if (expirada) {
            SessionManager.getInstance().limparAvisoSessaoExpirada();
        }
    }

    private void mostrarErro(String mensagem) {
        erroLabel.setText(mensagem);
        erroLabel.setVisible(true);
        erroLabel.setManaged(true);
    }

    private void limparErro() {
        erroLabel.setText("");
        erroLabel.setVisible(false);
        erroLabel.setManaged(false);
    }
}