package com.gestaohospitalar.desktop.view;

import com.gestaohospitalar.desktop.controller.LoginController;
import com.gestaohospitalar.desktop.service.ClinicoApiService;
import com.gestaohospitalar.desktop.service.ClinicoApiService.LoginResult;
import com.gestaohospitalar.desktop.session.SessionManager;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

public class LoginView {

    private enum TipoIcone {
        CORACAO,
        DIAMANTE,
        CHECK,
        ESCUDO,
        SINO,
        RELOGIO,
        EMAIL,
        CALENDARIO,
        OLHO,
        ALERTA,
        SETA_DIREITA
    }

    private static final String BTN_PRIMARY =
            "-fx-background-color: #0f766e; -fx-text-fill: #ffffff; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 11 18; -fx-cursor: hand; -fx-font-size: 13.5px;";
    private static final String BTN_SECONDARY =
            "-fx-background-color: #ffffff; -fx-text-fill: #0f172a; -fx-border-color: #cbd5e1; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 10 16; -fx-font-weight: 600; -fx-cursor: hand; -fx-font-size: 13px;";
    private static final String INPUT_WRAP =
            "-fx-background-color: #ffffff; -fx-border-color: #cbd5e1; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 0 8 0 10;";
    private static final String INPUT_WRAP_ERRO =
            "-fx-background-color: #ffffff; -fx-border-color: #ef4444; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 0 8 0 10;";
    private static final String INPUT_BARE =
            "-fx-background-color: transparent; -fx-border-width: 0; -fx-padding: 10 6; -fx-font-size: 13px;";

    private final ClinicoApiService apiService;
    private final Runnable onLoginSuccess;
    private final StackPane root = new StackPane();
    private final HBox mainLayout = new HBox();
    private final VBox leftBrand = new VBox(18);
    private final StackPane formHost = new StackPane();
    private final StackPane recuperacaoOverlay = new StackPane();

    private final TextField txtEmail = new TextField();
    private final PasswordField txtPassword = new PasswordField();
    private final Button btnEntrar = new Button("Entrar");
    private final Label lblErroLogin = new Label();

    public LoginView(LoginController loginController) {
        this(new ClinicoApiService(), null);
    }

    public LoginView(ClinicoApiService apiService, Runnable onLoginSuccess) {
        this(apiService, null, onLoginSuccess);
    }

    public LoginView(ClinicoApiService apiService, LoginController ignoredController, Runnable onLoginSuccess) {
        this.apiService = apiService != null ? apiService : new ClinicoApiService();
        this.onLoginSuccess = onLoginSuccess;

        HBox.setHgrow(leftBrand, Priority.ALWAYS);
        HBox.setHgrow(formHost, Priority.ALWAYS);
        leftBrand.setPrefWidth(540);
        leftBrand.setMinWidth(380);

        formHost.setPrefWidth(640);
        formHost.setAlignment(Pos.CENTER);
        formHost.setStyle("-fx-background-color: #ffffff;");

        configurarMarca(false);
        mostrarFormularioLogin();
        mainLayout.getChildren().addAll(leftBrand, formHost);

        recuperacaoOverlay.setStyle("-fx-background-color: rgba(15, 23, 42, 0.45);");
        recuperacaoOverlay.setAlignment(Pos.CENTER);
        recuperacaoOverlay.setVisible(false);
        recuperacaoOverlay.setManaged(false);

        root.getChildren().addAll(mainLayout, recuperacaoOverlay);
    }

    public Parent getRoot() {
        return root;
    }

    public void limparCampos() {
        txtEmail.clear();
        txtPassword.clear();
        esconderErro(lblErroLogin);
        btnEntrar.setDisable(false);
        btnEntrar.setText("Entrar");
        fecharRecuperacao();
        configurarMarca(false);
        mostrarFormularioLogin();
    }

    private void configurarMarca(boolean modoRegisto) {
        leftBrand.getChildren().clear();
        leftBrand.getStyleClass().setAll("login-brand-pane");
        leftBrand.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f766e, #115e59, #0d9488); -fx-padding: 40;");

        HBox logoBox = new HBox(10,
                criarIcone(TipoIcone.CORACAO, "#ffffff", 18, 0.8),
                new Label("Smart Hospital")
        );
        logoBox.setAlignment(Pos.CENTER_LEFT);
        ((Label) logoBox.getChildren().get(1)).setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        Label subLogo = new Label("Hospital digital");
        subLogo.setStyle("-fx-text-fill: #ccfbf1; -fx-font-size: 13px;");

        HBox pillPortal = new HBox(8,
                criarIcone(modoRegisto ? TipoIcone.CORACAO : TipoIcone.DIAMANTE, "#ffffff", 15, 0.68),
                new Label("Portal do Paciente")
        );
        pillPortal.setAlignment(Pos.CENTER_LEFT);
        ((Label) pillPortal.getChildren().get(1)).setStyle("-fx-text-fill: #ffffff; -fx-font-size: 12.5px; -fx-font-weight: 600;");
        pillPortal.setStyle("-fx-background-color: rgba(255,255,255,0.14); -fx-background-radius: 999; -fx-padding: 7 14;");
        HBox pillWrap = new HBox(pillPortal);

        Label headline = new Label(modoRegisto
                ? "Crie a sua conta no Portal\ndo Paciente."
                : "Os seus cuidados de\nsaúde, num só lugar.");
        headline.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 30px; -fx-font-weight: bold;");

        Label desc = new Label(modoRegisto
                ? "Com a conta pode marcar consultas, consultar prescrições e acompanhar o seu histórico clínico."
                : "Marque consultas, consulte prescrições, acompanhe processos clínicos e gerencie a agenda hospitalar a qualquer hora.");
        desc.setStyle("-fx-text-fill: #ccfbf1; -fx-font-size: 13.5px;");
        desc.setWrapText(true);

        VBox features = modoRegisto
                ? new VBox(10,
                        criarPill(TipoIcone.ESCUDO, "Os seus dados protegidos e encriptados"),
                        criarPill(TipoIcone.SINO, "Lembretes automáticos por email"),
                        criarPill(TipoIcone.RELOGIO, "Disponível 24 horas por dia")
                )
                : new VBox(10,
                        criarPill(TipoIcone.CHECK, "Marque e acompanhe consultas em poucos cliques"),
                        criarPill(TipoIcone.CHECK, "Peça e aprove renovações de prescrições"),
                        criarPill(TipoIcone.CHECK, "Acesso auditado e seguro ao histórico clínico")
                );

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label footer = new Label("© 2026 Smart Hospital  •  Política de Privacidade  •  Ajuda");
        footer.setStyle("-fx-text-fill: #ccfbf1; -fx-font-size: 12px;");

        leftBrand.getChildren().addAll(new VBox(2, logoBox, subLogo), pillWrap, headline, desc, features, spacer, footer);
    }

    private HBox criarPill(TipoIcone icone, String texto) {
        HBox box = new HBox(10,
                criarIcone(icone, "#ccfbf1", 18, 0.78),
                new Label(texto)
        );
        box.setAlignment(Pos.CENTER_LEFT);
        ((Label) box.getChildren().get(1)).setStyle("-fx-text-fill: #ffffff; -fx-font-size: 13px;");
        box.setStyle("-fx-background-color: rgba(255,255,255,0.14); -fx-background-radius: 10; -fx-padding: 11 14;");
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    private void mostrarFormularioLogin() {
        configurarMarca(false);

        VBox box = new VBox(12);
        box.setMaxWidth(420);
        box.setPrefWidth(420);
        box.setAlignment(Pos.CENTER_LEFT);

        Label titulo = new Label("Iniciar sessão");
        titulo.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label sub = new Label("Bem-vindo de volta. Introduza os seus dados para continuar.");
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");
        sub.setWrapText(true);

        lblErroLogin.setWrapText(true);
        lblErroLogin.setMaxWidth(Double.MAX_VALUE);
        esconderErro(lblErroLogin);

        txtEmail.setPromptText("ana.martins@email.pt");
        txtEmail.setStyle(INPUT_BARE);
        HBox emailWrap = envolverCampo(TipoIcone.EMAIL, txtEmail, null);

        txtPassword.setPromptText("••••••••");
        txtPassword.setStyle(INPUT_BARE);
        txtPassword.setMaxWidth(Double.MAX_VALUE);
        TextField txtPassVisivel = new TextField();
        txtPassVisivel.setPromptText("••••••••");
        txtPassVisivel.setStyle(INPUT_BARE);
        txtPassVisivel.setMaxWidth(Double.MAX_VALUE);
        txtPassVisivel.textProperty().bindBidirectional(txtPassword.textProperty());
        txtPassVisivel.setVisible(false);
        txtPassVisivel.setManaged(false);

        StackPane passStack = new StackPane(txtPassword, txtPassVisivel);
        passStack.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(passStack, Priority.ALWAYS);

        Button btnTogglePass = criarBotaoOlho(() -> {
            boolean mostrar = !txtPassVisivel.isVisible();
            txtPassVisivel.setVisible(mostrar);
            txtPassVisivel.setManaged(mostrar);
            txtPassword.setVisible(!mostrar);
            txtPassword.setManaged(!mostrar);
        });
        HBox passWrap = new HBox(8, passStack, btnTogglePass);
        passWrap.setAlignment(Pos.CENTER_LEFT);
        passWrap.setStyle(INPUT_WRAP);

        Hyperlink linkEsqueci = new Hyperlink("Esqueci-me da palavra-passe");
        linkEsqueci.setStyle("-fx-text-fill: #0f766e; -fx-font-weight: 600;");
        linkEsqueci.setOnAction(e -> abrirRecuperacao(txtEmail.getText()));
        HBox rowEsqueci = new HBox(new Region(), linkEsqueci);
        HBox.setHgrow(rowEsqueci.getChildren().get(0), Priority.ALWAYS);

        btnEntrar.setGraphic(criarIcone(TipoIcone.SETA_DIREITA, "#ffffff", 16, 0.72));
        btnEntrar.setStyle(BTN_PRIMARY);
        btnEntrar.setMaxWidth(Double.MAX_VALUE);
        btnEntrar.setOnAction(e -> executarLogin());
        txtPassword.setOnAction(e -> btnEntrar.fire());

        HBox sepRow = new HBox(10, new Separator(), new Label("OU"), new Separator());
        sepRow.setAlignment(Pos.CENTER);
        ((Label) sepRow.getChildren().get(1)).setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 11.5px;");
        HBox.setHgrow(sepRow.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(sepRow.getChildren().get(2), Priority.ALWAYS);

        Button btnGoogle = new Button("G   Continuar com Google");
        btnGoogle.setStyle(BTN_SECONDARY);
        btnGoogle.setMaxWidth(Double.MAX_VALUE);
        btnGoogle.setOnAction(e -> mostrarErro(lblErroLogin,
                "Autenticação Google indisponível neste ambiente. Utilize o seu email institucional ou de utente."));

        Hyperlink linkCriar = new Hyperlink("Criar conta");
        linkCriar.setStyle("-fx-text-fill: #0f766e; -fx-font-weight: bold;");
        linkCriar.setOnAction(e -> mostrarFormularioRegisto());
        Label lblSemConta = new Label("Ainda não tem conta?");
        lblSemConta.setStyle("-fx-text-fill: #64748b;");
        HBox footerRow = new HBox(4, lblSemConta, linkCriar);
        footerRow.setAlignment(Pos.CENTER);

        box.getChildren().addAll(
                titulo, sub,
                lblErroLogin,
                new VBox(4, labelCampo("Email"), emailWrap),
                new VBox(4, labelCampo("Palavra-passe"), passWrap),
                rowEsqueci,
                btnEntrar,
                sepRow,
                btnGoogle,
                footerRow
        );

        StackPane centerWrap = new StackPane(box);
        centerWrap.setAlignment(Pos.CENTER);
        centerWrap.setPadding(new Insets(16, 0, 16, 0));

        ScrollPane sp = new ScrollPane(centerWrap);
        sp.setFitToWidth(true);
        sp.setFitToHeight(true);
        sp.setStyle("-fx-background-color: #ffffff; -fx-background: #ffffff; -fx-border-color: transparent;");
        formHost.setPadding(new Insets(28, 44, 28, 44));
        formHost.getChildren().setAll(sp);
    }

    private void mostrarFormularioRegisto() {
        configurarMarca(true);

        VBox box = new VBox(11);
        box.setMaxWidth(450);
        box.setPrefWidth(450);
        box.setAlignment(Pos.CENTER_LEFT);

        Label titulo = new Label("Criar conta");
        titulo.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label sub = new Label("Leva menos de 2 minutos.");
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");

        Button btnGoogleReg = new Button("G   Registar com Google");
        btnGoogleReg.setStyle(BTN_SECONDARY);
        btnGoogleReg.setMaxWidth(Double.MAX_VALUE);

        HBox sepRow = new HBox(10, new Separator(), new Label("ou com email"), new Separator());
        sepRow.setAlignment(Pos.CENTER);
        ((Label) sepRow.getChildren().get(1)).setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 11.5px;");
        HBox.setHgrow(sepRow.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(sepRow.getChildren().get(2), Priority.ALWAYS);

        VBox avisoBox = criarBannerAviso(
                "Não encontrámos este n.º de utente",
                "Confirme o número no Cartão de Cidadão ou dirija-se à receção do hospital para fazer a inscrição."
        );
        avisoBox.setVisible(false);
        avisoBox.setManaged(false);

        TextField txtNome = new TextField();
        txtNome.setPromptText("Ana Martins");
        txtNome.setStyle(INPUT_BARE);
        HBox nomeWrap = envolverCampo(null, txtNome, null);

        TextField txtUtente = new TextField();
        txtUtente.setPromptText("123 456 789");
        txtUtente.setStyle(INPUT_BARE);
        HBox utenteWrap = envolverCampo(null, txtUtente, null);

        TextField txtNasc = new TextField();
        txtNasc.setPromptText("dd/mm/aaaa");
        txtNasc.setStyle(INPUT_BARE);
        HBox nascWrap = envolverCampo(null, txtNasc, criarIcone(TipoIcone.CALENDARIO, "#94a3b8", 16, 0.72));

        VBox colUtente = new VBox(4, labelCampo("N.º de utente"), utenteWrap);
        VBox colNasc = new VBox(4, labelCampo("Data de nascimento"), nascWrap);
        HBox.setHgrow(colUtente, Priority.ALWAYS);
        HBox.setHgrow(colNasc, Priority.ALWAYS);
        HBox rowUtente = new HBox(10, colUtente, colNasc);

        TextField txtEmailReg = new TextField();
        txtEmailReg.setPromptText("nome@email.pt");
        txtEmailReg.setStyle(INPUT_BARE);
        HBox emailRegWrap = envolverCampo(TipoIcone.EMAIL, txtEmailReg, null);

        PasswordField txtPass1 = new PasswordField();
        txtPass1.setPromptText("Mín. 8 caracteres");
        txtPass1.setStyle(INPUT_BARE);
        txtPass1.setMaxWidth(Double.MAX_VALUE);
        TextField txtPass1Vis = new TextField();
        txtPass1Vis.setPromptText("Mín. 8 caracteres");
        txtPass1Vis.setStyle(INPUT_BARE);
        txtPass1Vis.setMaxWidth(Double.MAX_VALUE);
        txtPass1Vis.textProperty().bindBidirectional(txtPass1.textProperty());
        txtPass1Vis.setVisible(false);
        txtPass1Vis.setManaged(false);
        StackPane p1Stack = new StackPane(txtPass1, txtPass1Vis);
        p1Stack.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(p1Stack, Priority.ALWAYS);
        HBox p1Wrap = new HBox(6, p1Stack, criarBotaoOlho(() -> {
            boolean m = !txtPass1Vis.isVisible();
            txtPass1Vis.setVisible(m);
            txtPass1Vis.setManaged(m);
            txtPass1.setVisible(!m);
            txtPass1.setManaged(!m);
        }));
        p1Wrap.setAlignment(Pos.CENTER_LEFT);
        p1Wrap.setStyle(INPUT_WRAP);

        PasswordField txtPass2 = new PasswordField();
        txtPass2.setPromptText("Repetir");
        txtPass2.setStyle(INPUT_BARE);
        txtPass2.setMaxWidth(Double.MAX_VALUE);
        TextField txtPass2Vis = new TextField();
        txtPass2Vis.setPromptText("Repetir");
        txtPass2Vis.setStyle(INPUT_BARE);
        txtPass2Vis.setMaxWidth(Double.MAX_VALUE);
        txtPass2Vis.textProperty().bindBidirectional(txtPass2.textProperty());
        txtPass2Vis.setVisible(false);
        txtPass2Vis.setManaged(false);
        StackPane p2Stack = new StackPane(txtPass2, txtPass2Vis);
        p2Stack.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(p2Stack, Priority.ALWAYS);
        HBox p2Wrap = new HBox(6, p2Stack, criarBotaoOlho(() -> {
            boolean m = !txtPass2Vis.isVisible();
            txtPass2Vis.setVisible(m);
            txtPass2Vis.setManaged(m);
            txtPass2.setVisible(!m);
            txtPass2.setManaged(!m);
        }));
        p2Wrap.setAlignment(Pos.CENTER_LEFT);
        p2Wrap.setStyle(INPUT_WRAP);

        VBox colP1 = new VBox(4, labelCampo("Palavra-passe"), p1Wrap);
        VBox colP2 = new VBox(4, labelCampo("Confirmar palavra-passe"), p2Wrap);
        HBox.setHgrow(colP1, Priority.ALWAYS);
        HBox.setHgrow(colP2, Priority.ALWAYS);
        HBox rowPass = new HBox(10, colP1, colP2);

        CheckBox cbRgpd = new CheckBox("Li e aceito a Política de Privacidade e autorizo o tratamento dos meus dados de saúde para a prestação de cuidados.");
        cbRgpd.setWrapText(true);
        cbRgpd.setStyle("-fx-text-fill: #475569; -fx-font-size: 12px;");

        btnGoogleReg.setOnAction(e -> atualizarBanner(avisoBox,
                "Registo com Google indisponível",
                "Utilize o formulário com o seu n.º de utente para validar o registo."));

        Button btnCriar = new Button("Criar conta");
        btnCriar.setStyle(BTN_PRIMARY);
        btnCriar.setMaxWidth(Double.MAX_VALUE);
        btnCriar.setOnAction(e -> {
            String nome = txtNome.getText() != null ? txtNome.getText().trim() : "";
            String utente = txtUtente.getText() != null ? txtUtente.getText().replaceAll("\\D", "") : "";
            String mail = txtEmailReg.getText() != null ? txtEmailReg.getText().trim() : "";
            String p1 = txtPass1.getText() != null ? txtPass1.getText() : "";
            String p2 = txtPass2.getText() != null ? txtPass2.getText() : "";

            utenteWrap.setStyle(INPUT_WRAP);

            if (nome.isBlank() || utente.isBlank() || mail.isBlank()) {
                atualizarBanner(avisoBox,
                        "Campos obrigatórios em falta",
                        "Preencha o nome completo, o n.º de utente e o email para continuar.");
                return;
            }
            if (utente.length() != 9) {
                utenteWrap.setStyle(INPUT_WRAP_ERRO);
                atualizarBanner(avisoBox,
                        "Não encontrámos este n.º de utente",
                        "Confirme o número no Cartão de Cidadão ou dirija-se à receção do hospital para fazer a inscrição.");
                return;
            }
            if (p1.length() < 8 || !p1.equals(p2)) {
                atualizarBanner(avisoBox,
                        "Palavra-passe inválida",
                        "A palavra-passe deve ter pelo menos 8 caracteres e coincidir na confirmação.");
                return;
            }
            if (!cbRgpd.isSelected()) {
                atualizarBanner(avisoBox,
                        "Autorização necessária",
                        "Aceite a Política de Privacidade para criar a sua conta.");
                return;
            }

            utenteWrap.setStyle(INPUT_WRAP_ERRO);
            atualizarBanner(avisoBox,
                    "Não encontrámos este n.º de utente",
                    "Confirme o número no Cartão de Cidadão ou dirija-se à receção do hospital para fazer a inscrição.");
        });

        Hyperlink linkLogin = new Hyperlink("Iniciar sessão");
        linkLogin.setStyle("-fx-text-fill: #0f766e; -fx-font-weight: bold;");
        linkLogin.setOnAction(e -> mostrarFormularioLogin());
        Label lblJaTem = new Label("Já tem conta?");
        lblJaTem.setStyle("-fx-text-fill: #64748b;");
        HBox footer = new HBox(4, lblJaTem, linkLogin);
        footer.setAlignment(Pos.CENTER);

        box.getChildren().addAll(
                titulo, sub,
                btnGoogleReg,
                sepRow,
                avisoBox,
                new VBox(4, labelCampo("Nome completo"), nomeWrap),
                rowUtente,
                new VBox(4, labelCampo("Email"), emailRegWrap),
                rowPass,
                cbRgpd,
                btnCriar,
                footer
        );

        StackPane centerWrap = new StackPane(box);
        centerWrap.setAlignment(Pos.CENTER);
        centerWrap.setPadding(new Insets(16, 0, 16, 0));

        ScrollPane sp = new ScrollPane(centerWrap);
        sp.setFitToWidth(true);
        sp.setFitToHeight(true);
        sp.setStyle("-fx-background-color: #ffffff; -fx-background: #ffffff; -fx-border-color: transparent;");
        formHost.setPadding(new Insets(24, 44, 24, 44));
        formHost.getChildren().setAll(sp);
    }

    private void executarLogin() {
        String email = txtEmail.getText() != null ? txtEmail.getText().trim() : "";
        String password = txtPassword.getText() != null ? txtPassword.getText() : "";

        if (email.isBlank() || password.isBlank()) {
            mostrarErro(lblErroLogin, "Não foi possível iniciar sessão\nO email ou a palavra-passe estão incorretos. Verifique os dados e tente novamente.");
            return;
        }

        esconderErro(lblErroLogin);
        btnEntrar.setDisable(true);
        btnEntrar.setText("A autenticar...");

        Task<LoginResult> task = new Task<>() {
            @Override
            protected LoginResult call() throws Exception {
                return apiService.login(email, password);
            }
        };

        task.setOnSucceeded(ev -> {
            LoginResult res = task.getValue();
            SessionManager.getInstance().iniciarSessao(
                    res.userId() != null ? res.userId() : 1L,
                    res.token() != null ? res.token() : "session-local",
                    res.nome(),
                    res.perfil()
            );
            btnEntrar.setDisable(false);
            btnEntrar.setText("Entrar");
            if (onLoginSuccess != null) {
                onLoginSuccess.run();
            }
        });

        task.setOnFailed(ev -> {
            btnEntrar.setDisable(false);
            btnEntrar.setText("Entrar");
            mostrarErro(lblErroLogin, "Não foi possível iniciar sessão\nO email ou a palavra-passe estão incorretos. Verifique os dados e tente novamente.");
        });

        Thread worker = new Thread(task, "javafx-login-task");
        worker.setDaemon(true);
        worker.start();
    }

    private static VBox criarBannerAviso(String titulo, String detalhe) {
        Label t = new Label(titulo);
        t.setStyle("-fx-font-weight: bold; -fx-font-size: 12.5px; -fx-text-fill: #991b1b;");
        Label d = new Label(detalhe);
        d.setWrapText(true);
        d.setStyle("-fx-font-size: 12px; -fx-text-fill: #b91c1c;");
        HBox row = new HBox(10,
                criarIcone(TipoIcone.ALERTA, "#dc2626", 18, 0.78),
                new VBox(2, t, d)
        );
        row.setAlignment(Pos.TOP_LEFT);
        VBox box = new VBox(row);
        box.setStyle("-fx-background-color: #fef2f2; -fx-border-color: #fecaca; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 11 13;");
        return box;
    }

    private static void atualizarBanner(VBox box, String titulo, String detalhe) {
        HBox row = (HBox) box.getChildren().get(0);
        VBox texto = (VBox) row.getChildren().get(1);
        ((Label) texto.getChildren().get(0)).setText(titulo);
        ((Label) texto.getChildren().get(1)).setText(detalhe);
        box.setVisible(true);
        box.setManaged(true);
    }

    private static HBox envolverCampo(TipoIcone esq, TextField campo, StackPane dir) {
        HBox wrap = new HBox(8);
        wrap.setAlignment(Pos.CENTER_LEFT);
        wrap.setStyle(INPUT_WRAP);
        if (esq != null) {
            StackPane ic = criarIcone(esq, "#94a3b8", 16, 0.72);
            StackPane.setAlignment(ic, Pos.CENTER);
            wrap.getChildren().add(ic);
        }
        campo.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(campo, Priority.ALWAYS);
        wrap.getChildren().add(campo);
        if (dir != null) {
            StackPane.setAlignment(dir, Pos.CENTER);
            wrap.getChildren().add(dir);
        }
        return wrap;
    }

    private static Button criarBotaoOlho(Runnable acao) {
        Button b = new Button();
        b.setGraphic(criarIcone(TipoIcone.OLHO, "#64748b", 16, 0.72));
        b.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-padding: 4;");
        b.setOnAction(e -> acao.run());
        return b;
    }

    private static Label labelCampo(String texto) {
        Label l = new Label(texto);
        l.setStyle("-fx-font-size: 12.5px; -fx-font-weight: 600; -fx-text-fill: #334155;");
        return l;
    }

    private static void mostrarErro(Label lbl, String msg) {
        lbl.setText(msg);
        lbl.setStyle("-fx-background-color: #fef2f2; -fx-text-fill: #991b1b; -fx-border-color: #fecaca; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 10 13; -fx-font-weight: 600;");
        lbl.setVisible(true);
        lbl.setManaged(true);
    }

    private static void esconderErro(Label lbl) {
        lbl.setText("");
        lbl.setVisible(false);
        lbl.setManaged(false);
    }

    private void abrirRecuperacao(String emailInicial) {
        RecuperarPalavraPasseView recView = new RecuperarPalavraPasseView();
        recView.setOnVoltarLogin(this::fecharRecuperacao);
        recView.setOnPedidoCodigo(email -> {
            if (email != null && !email.isBlank()) {
                txtEmail.setText(email.trim());
            }
        });

        recuperacaoOverlay.getChildren().setAll(recView.getRoot());
        recuperacaoOverlay.setVisible(true);
        recuperacaoOverlay.setManaged(true);
    }

    private void fecharRecuperacao() {
        recuperacaoOverlay.getChildren().clear();
        recuperacaoOverlay.setVisible(false);
        recuperacaoOverlay.setManaged(false);
    }

    private static StackPane criarIcone(TipoIcone tipo, String corHex, double size, double scale) {
        StackPane box = new StackPane();
        box.setMinSize(size, size);
        box.setPrefSize(size, size);
        box.setMaxSize(size, size);
        box.setAlignment(Pos.CENTER);

        SVGPath path = new SVGPath();
        path.setContent(svgPathPara(tipo));
        path.setFill(Color.TRANSPARENT);
        path.setStroke(Color.web(corHex));
        path.setStrokeWidth(1.8);
        path.setScaleX(scale);
        path.setScaleY(scale);

        box.getChildren().add(path);
        return box;
    }

    private static String svgPathPara(TipoIcone tipo) {
        return switch (tipo) {
            case CORACAO ->
                    "M12 20s-7.5-4.8-9.2-9.6A5.2 5.2 0 0 1 12 6.4a5.2 5.2 0 0 1 9.2 4C19.5 15.2 12 20 12 20z";
            case DIAMANTE ->
                    "M12 3 20 12l-8 9-8-9 8-9z";
            case CHECK ->
                    "M5 12.5 9.5 17 19 7";
            case ESCUDO ->
                    "M12 3 5 6v6c0 5 3 8.2 7 9.5 4-1.3 7-4.5 7-9.5V6l-7-3z";
            case SINO ->
                    "M18 16v-5a6 6 0 1 0-12 0v5l-2 2h16l-2-2zm-8.3 2a2.5 2.5 0 0 0 4.6 0";
            case RELOGIO ->
                    "M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zm0-12v4l3 2";
            case EMAIL ->
                    "M4 6h16v12H4V6zm0 1 8 6 8-6";
            case CALENDARIO ->
                    "M4 6a2 2 0 0 1 2-2h12a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6zm0 4h16M8 2v4M16 2v4";
            case OLHO ->
                    "M2.5 12s3.8-6.5 9.5-6.5S21.5 12 21.5 12s-3.8 6.5-9.5 6.5S2.5 12 2.5 12zm9.5-3a3 3 0 1 0 0 6 3 3 0 0 0 0-6z";
            case ALERTA ->
                    "M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zm0-11v5m0 3v0";
            case SETA_DIREITA ->
                    "M5 12h14m-5-5 5 5-5 5";
        };
    }
}