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
        this.root.setMaxWidth(420);
        this.root.getStyleClass().add("card");

        Label titulo = new Label("Módulo Clínico — Iniciar Sessão");
        titulo.getStyleClass().add("page-title");

        this.avisoSessaoExpiradaLabel = new Label(
                "A sua sessão expirou por inatividade ou tempo limite. Inicie sessão novamente."
        );
        this.avisoSessaoExpiradaLabel.setWrapText(true);
        this.avisoSessaoExpiradaLabel.getStyleClass().add("alert-restricted");
        alternarVisibilidade(this.avisoSessaoExpiradaLabel, false);

        this.emailField = new TextField();
        this.emailField.setPromptText("Email profissional (ex: enfermeiro@hospital.pt)");
        this.emailField.setPrefHeight(38);

        this.passwordField = new PasswordField();
        this.passwordField.setPromptText("Palavra-passe");
        this.passwordField.setPrefHeight(38);

        this.erroLabel = new Label();
        this.erroLabel.setWrapText(true);
        this.erroLabel.setStyle("-fx-text-fill: #b02a37; -fx-font-weight: bold;");
        alternarVisibilidade(this.erroLabel, false);

        this.entrarButton = new Button("Entrar");
        this.entrarButton.setMaxWidth(Double.MAX_VALUE);
        this.entrarButton.setPrefHeight(40);
        this.entrarButton.setDefaultButton(true);
        this.entrarButton.getStyleClass().add("btn-primary");

        this.entrarButton.setOnAction(e -> {
            limparErro();
            controller.autenticar(
                    emailField.getText(),
                    passwordField.getText(),
                    () -> definirEstadoCarregando(true),
                    () -> definirEstadoCarregando(false),
                    mensagem -> {
                        passwordField.clear();
                        mostrarErro(mensagem);
                    }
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
        alternarVisibilidade(avisoSessaoExpiradaLabel, expirada);
        if (expirada) {
            passwordField.clear();
            limparErro();
            SessionManager.getInstance().limparAvisoSessaoExpirada();
        }
    }

    private void definirEstadoCarregando(boolean carregando) {
        entrarButton.setDisable(carregando);
        emailField.setDisable(carregando);
        passwordField.setDisable(carregando);
    }

    private void mostrarErro(String mensagem) {
        erroLabel.setText(mensagem);
        alternarVisibilidade(erroLabel, true);
    }

    private void limparErro() {
        erroLabel.setText("");
        alternarVisibilidade(erroLabel, false);
    }

    private void alternarVisibilidade(Label label, boolean visivel) {
        label.setVisible(visivel);
        label.setManaged(visivel);
    }
}