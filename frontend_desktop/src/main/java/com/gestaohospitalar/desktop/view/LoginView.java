package com.gestaohospitalar.desktop.view;

import com.gestaohospitalar.desktop.controller.LoginController;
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
    private final LoginController controller;
    private final TextField emailField;
    private final PasswordField passwordField;
    private final Button entrarButton;
    private final Label erroLabel;

    public LoginView(LoginController controller) {
        this.controller = controller;
        this.root = new VBox(12);
        this.root.setAlignment(Pos.CENTER);
        this.root.setPadding(new Insets(32));

        VBox card = new VBox(12);
        card.setMaxWidth(380);
        card.setPadding(new Insets(24));
        card.getStyleClass().add("card");

        Label titulo = new Label("Módulo Clínico");
        titulo.getStyleClass().add("page-title");

        Label subtitulo = new Label("Inicie sessão para aceder aos processos clínicos.");
        subtitulo.setWrapText(true);

        this.emailField = new TextField();
        this.emailField.setPromptText("Email (ex.: enfermeiro@hospital.pt)");

        this.passwordField = new PasswordField();
        this.passwordField.setPromptText("Palavra-passe");
        this.passwordField.setOnAction(e -> submeter());

        this.erroLabel = new Label();
        this.erroLabel.setWrapText(true);
        this.erroLabel.getStyleClass().add("alert-restricted");
        alternarVisibilidade(this.erroLabel, false);

        this.entrarButton = new Button("Entrar");
        this.entrarButton.getStyleClass().add("btn-primary");
        this.entrarButton.setMaxWidth(Double.MAX_VALUE);
        this.entrarButton.setOnAction(e -> submeter());

        card.getChildren().addAll(titulo, subtitulo, emailField, passwordField, erroLabel, entrarButton);
        this.root.getChildren().add(card);
    }

    public Parent getRoot() {
        return root;
    }

    public void limparCampos() {
        emailField.clear();
        passwordField.clear();
        esconderErro();
    }

    private void submeter() {
        esconderErro();
        controller.autenticar(
                emailField.getText(),
                passwordField.getText(),
                () -> entrarButton.setDisable(true),
                () -> entrarButton.setDisable(false),
                this::mostrarErro
        );
    }

    private void mostrarErro(String mensagem) {
        erroLabel.setText(mensagem);
        alternarVisibilidade(erroLabel, true);
    }

    private void esconderErro() {
        erroLabel.setText("");
        alternarVisibilidade(erroLabel, false);
    }

    private static void alternarVisibilidade(Label label, boolean visivel) {
        label.setVisible(visivel);
        label.setManaged(visivel);
    }
}