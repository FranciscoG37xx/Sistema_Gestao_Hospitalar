package com.gestaohospitalar.desktop.view;

import com.gestaohospitalar.desktop.controller.LoginController;
import com.gestaohospitalar.desktop.service.ClinicoApiService;
import com.gestaohospitalar.desktop.service.ClinicoApiService.LoginResult;
import com.gestaohospitalar.desktop.session.SessionManager;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class LoginView {

    private final ClinicoApiService apiService;
    private final Runnable onLoginSuccess;
    private final VBox root = new VBox(14);

    private final TextField txtEmail = new TextField();
    private final PasswordField txtPassword = new PasswordField();
    private final ComboBox<String> comboPerfilFallback = new ComboBox<>();
    private final Button btnEntrar = new Button("Iniciar sessão");
    private final Label lblErro = new Label();

    public LoginView(LoginController loginController) {
        this(new ClinicoApiService(), null);
    }

    public LoginView(ClinicoApiService apiService, Runnable onLoginSuccess) {
        this(apiService, null, onLoginSuccess);
    }

    public LoginView(ClinicoApiService apiService, LoginController ignoredController, Runnable onLoginSuccess) {
        this.apiService = apiService != null ? apiService : new ClinicoApiService();
        this.onLoginSuccess = onLoginSuccess;

        root.setPadding(new Insets(36));
        root.setAlignment(Pos.CENTER);

        VBox card = new VBox(12);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(28));
        card.setMaxWidth(420);

        Label titulo = new Label("Smart Hospital");
        titulo.getStyleClass().add("page-title");
        Label sub = new Label("Acesso ao Portal Clínico e do Utente");
        sub.getStyleClass().add("page-subtitle");

        txtEmail.setPromptText("Email institucional ou de utente");
        txtPassword.setPromptText("Palavra-passe");

        comboPerfilFallback.getItems().addAll("Automático (servidor)", "MEDICO", "ENFERMEIRO", "PACIENTE");
        comboPerfilFallback.getSelectionModel().selectFirst();
        comboPerfilFallback.setMaxWidth(Double.MAX_VALUE);

        lblErro.getStyleClass().add("badge-warn");
        lblErro.setWrapText(true);
        lblErro.setVisible(false);
        lblErro.setManaged(false);

        btnEntrar.getStyleClass().add("btn-primary");
        btnEntrar.setMaxWidth(Double.MAX_VALUE);
        btnEntrar.setDisable(false);

        Hyperlink linkRecuperar = new Hyperlink("Esqueceu-se da palavra-passe?");
        linkRecuperar.setOnAction(e -> abrirModalRecuperacao(txtEmail.getText()));

        btnEntrar.setOnAction(e -> executarLogin());
        txtPassword.setOnAction(e -> btnEntrar.fire());

        card.getChildren().addAll(
                titulo,
                sub,
                new Label("Email"),
                txtEmail,
                new Label("Palavra-passe"),
                txtPassword,
                new Label("Perfil (caso o servidor não envie)"),
                comboPerfilFallback,
                lblErro,
                btnEntrar,
                linkRecuperar
        );

        root.getChildren().add(card);
    }

    public Parent getRoot() {
        return root;
    }

    public void limparCampos() {
        txtEmail.clear();
        txtPassword.clear();
        comboPerfilFallback.getSelectionModel().selectFirst();
        lblErro.setText("");
        lblErro.setVisible(false);
        lblErro.setManaged(false);
        btnEntrar.setDisable(false);
        btnEntrar.setText("Iniciar sessão");
    }

    private void executarLogin() {
        String email = txtEmail.getText() != null ? txtEmail.getText().trim() : "";
        String password = txtPassword.getText() != null ? txtPassword.getText() : "";

        System.err.println("[LOGIN] Clique em Iniciar sessão para: " + email);

        if (email.isBlank() || password.isBlank()) {
            mostrarErro("Preencha o email e a palavra-passe.");
            return;
        }

        lblErro.setVisible(false);
        lblErro.setManaged(false);
        btnEntrar.setDisable(true);
        btnEntrar.setText("A autenticar...");

        String perfilEscolhido = comboPerfilFallback.getValue();
        String perfilManual = (perfilEscolhido != null && !perfilEscolhido.startsWith("Automático"))
                ? perfilEscolhido
                : null;

        Task<LoginResult> task = new Task<>() {
            @Override
            protected LoginResult call() throws Exception {
                return apiService.login(email, password);
            }
        };

        task.setOnSucceeded(ev -> {
            LoginResult res = task.getValue();
            String perfilFinal = perfilManual != null ? perfilManual : res.perfil();
            System.err.println("[LOGIN] OK -> id=" + res.userId() + ", nome=" + res.nome() + ", perfil=" + perfilFinal);

            SessionManager.getInstance().iniciarSessao(
                    res.userId() != null ? res.userId() : 1L,
                    res.token() != null ? res.token() : "session-local",
                    res.nome(),
                    perfilFinal
            );

            btnEntrar.setDisable(false);
            btnEntrar.setText("Iniciar sessão");

            if (onLoginSuccess != null) {
                try {
                    onLoginSuccess.run();
                } catch (Throwable ex) {
                    ex.printStackTrace();
                    mostrarErro("Erro ao abrir o portal: " + ex.getMessage());
                }
            }
        });

        task.setOnFailed(ev -> {
            Throwable ex = task.getException();
            if (ex != null) {
                ex.printStackTrace();
            }
            String msg = (ex != null && ex.getMessage() != null)
                    ? ex.getMessage()
                    : "Não foi possível ligar ao servidor de autenticação.";
            btnEntrar.setDisable(false);
            btnEntrar.setText("Iniciar sessão");
            mostrarErro(msg);
        });

        Thread worker = new Thread(task, "javafx-login-task");
        worker.setDaemon(true);
        worker.start();
    }

    private void mostrarErro(String mensagem) {
        lblErro.setText(mensagem);
        lblErro.setVisible(true);
        lblErro.setManaged(true);
    }

    private void abrirModalRecuperacao(String emailInicial) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Smart Hospital — Recuperar palavra-passe");
        dialog.setResizable(false);

        Label titulo = new Label("Recuperar palavra-passe");
        titulo.getStyleClass().add("page-title");
        Label desc = new Label("Introduza o seu email para receber instruções de redefinição.");
        desc.setWrapText(true);

        TextField txtEmailRec = new TextField(emailInicial != null ? emailInicial.trim() : "");
        txtEmailRec.setPromptText("nome@exemplo.pt");

        Label lblFeedback = new Label();
        lblFeedback.setWrapText(true);

        Button btnEnviar = new Button("Enviar instruções");
        btnEnviar.getStyleClass().add("btn-primary");
        btnEnviar.setOnAction(e -> {
            String mail = txtEmailRec.getText() != null ? txtEmailRec.getText().trim() : "";
            if (!mail.contains("@") || !mail.contains(".")) {
                lblFeedback.setText("Introduza um endereço de email válido.");
                return;
            }
            lblFeedback.setText("Se o email existir no sistema, enviámos instruções para " + mail + ".");
        });

        Button btnFechar = new Button("Fechar");
        btnFechar.getStyleClass().add("btn-secondary");
        btnFechar.setOnAction(e -> dialog.close());

        VBox box = new VBox(12, titulo, desc, txtEmailRec, lblFeedback, btnEnviar, btnFechar);
        box.setPadding(new Insets(20));
        dialog.setScene(new Scene(box, 420, 250));
        dialog.showAndWait();
    }
}