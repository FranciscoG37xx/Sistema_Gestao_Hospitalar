package com.gestaohospitalar.desktop.view;

import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

public class RecuperarPalavraPasseView {

    private enum Passo {
        EMAIL,
        CODIGO,
        NOVA_PASS,
        CONCLUIDO
    }

    private enum TipoIcone {
        CADEADO,
        EMAIL,
        CHAVE,
        CHECK_CIRCULO,
        SETA_ESQUERDA,
        ALERTA
    }

    private static final String CARD_STYLE =
            "-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-width: 1; -fx-border-radius: 16; -fx-background-radius: 16; -fx-padding: 28;";
    private static final String BTN_PRIMARY =
            "-fx-background-color: #0f766e; -fx-text-fill: #ffffff; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 11 18; -fx-cursor: hand;";
    private static final String BTN_OUTLINE =
            "-fx-background-color: #ffffff; -fx-text-fill: #0f172a; -fx-border-color: #cbd5e1; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 10 16; -fx-font-weight: 600; -fx-cursor: hand;";
    private static final String INPUT_STYLE =
            "-fx-background-color: #ffffff; -fx-border-color: #cbd5e1; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 10 12; -fx-font-size: 13.5px;";

    private final VBox root = new VBox(18);
    private final VBox host = new VBox(18);
    private final Label lblFeedback = new Label();

    private Passo passoAtual = Passo.EMAIL;
    private String emailGuardado = "";
    private Runnable onVoltarLogin;
    private Consumer<String> onPedidoCodigo;

    public RecuperarPalavraPasseView() {
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(32, 24, 32, 24));
        root.setStyle("-fx-background-color: #f8fafc;");

        host.setMaxWidth(520);
        host.setFillWidth(true);

        lblFeedback.setWrapText(true);
        lblFeedback.setVisible(false);
        lblFeedback.setManaged(false);

        root.getChildren().addAll(host, lblFeedback);
        render();
    }

    public Parent getRoot() {
        return root;
    }

    public void setOnVoltarLogin(Runnable callback) {
        this.onVoltarLogin = callback;
    }

    public void setOnPedidoCodigo(Consumer<String> callback) {
        this.onPedidoCodigo = callback;
    }

    private void render() {
        host.getChildren().clear();
        host.getChildren().add(criarStepper());

        VBox card = new VBox(16);
        card.setStyle(CARD_STYLE);

        switch (passoAtual) {
            case EMAIL -> construirPassoEmail(card);
            case CODIGO -> construirPassoCodigo(card);
            case NOVA_PASS -> construirPassoNovaPass(card);
            case CONCLUIDO -> construirPassoConcluido(card);
        }

        host.getChildren().add(card);
    }

    private HBox criarStepper() {
        int ativoIdx = switch (passoAtual) {
            case EMAIL -> 0;
            case CODIGO -> 1;
            case NOVA_PASS, CONCLUIDO -> 2;
        };

        Region sp1 = new Region();
        Region sp2 = new Region();
        HBox.setHgrow(sp1, Priority.ALWAYS);
        HBox.setHgrow(sp2, Priority.ALWAYS);

        HBox bar = new HBox(10,
                pillPasso(ativoIdx > 0 ? "✓" : "1", "Email", ativoIdx >= 0),
                sp1,
                pillPasso(ativoIdx > 1 ? "✓" : "2", "Código", ativoIdx >= 1),
                sp2,
                pillPasso(passoAtual == Passo.CONCLUIDO ? "✓" : "3", "Nova passe", ativoIdx >= 2)
        );
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    private static HBox pillPasso(String num, String texto, boolean ativo) {
        Label n = new Label(num);
        n.setAlignment(Pos.CENTER);
        n.setStyle(ativo
                ? "-fx-background-color: #0f766e; -fx-text-fill: #ffffff; -fx-font-weight: bold; -fx-background-radius: 999; -fx-min-width: 24; -fx-min-height: 24;"
                : "-fx-background-color: #e2e8f0; -fx-text-fill: #64748b; -fx-font-weight: bold; -fx-background-radius: 999; -fx-min-width: 24; -fx-min-height: 24;");
        Label l = new Label(texto);
        l.setStyle("-fx-font-weight: bold; -fx-font-size: 12.5px; -fx-text-fill: " + (ativo ? "#0f172a" : "#94a3b8") + ";");
        HBox box = new HBox(8, n, l);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private void construirPassoEmail(VBox card) {
        HBox header = criarHeader(
                TipoIcone.CADEADO,
                "Recuperar palavra-passe",
                "Introduza o email associado à sua conta para receber um código de recuperação."
        );

        TextField txtEmail = new TextField(emailGuardado);
        txtEmail.setPromptText("ex.: marta.sousa@hospital.teste");
        txtEmail.setStyle(INPUT_STYLE);

        HBox info = criarAviso(
                TipoIcone.EMAIL,
                "#eff6ff",
                "#1d4ed8",
                "Se o email existir no sistema, enviamos instruções válidas por 15 minutos."
        );

        Button btnEnviar = new Button("Enviar código");
        btnEnviar.setMaxWidth(Double.MAX_VALUE);
        btnEnviar.setStyle(BTN_PRIMARY);
        btnEnviar.setOnAction(e -> {
            String valor = txtEmail.getText() != null ? txtEmail.getText().trim() : "";
            if (!valor.contains("@") || !valor.contains(".")) {
                mostrarFeedback("Introduza um endereço de email válido.", true);
                return;
            }
            emailGuardado = valor;
            esconderFeedback();
            if (onPedidoCodigo != null) {
                onPedidoCodigo.accept(emailGuardado);
            }
            passoAtual = Passo.CODIGO;
            render();
        });

        card.getChildren().addAll(
                header,
                new VBox(6, labelCampo("Email institucional ou de paciente"), txtEmail),
                info,
                btnEnviar,
                criarRodapeVoltar()
        );
    }

    private void construirPassoCodigo(VBox card) {
        HBox header = criarHeader(
                TipoIcone.EMAIL,
                "Verificar código",
                "Enviámos um código de confirmação para " + emailGuardado + "."
        );

        TextField txtCodigo = new TextField();
        txtCodigo.setPromptText("Código de 6 dígitos (ex.: 482910)");
        txtCodigo.setStyle(INPUT_STYLE);

        Button btnValidar = new Button("Validar código");
        btnValidar.setMaxWidth(Double.MAX_VALUE);
        btnValidar.setStyle(BTN_PRIMARY);
        btnValidar.setOnAction(e -> {
            String cod = txtCodigo.getText() != null ? txtCodigo.getText().trim() : "";
            if (cod.length() < 4) {
                mostrarFeedback("Introduza o código de verificação recebido.", true);
                return;
            }
            esconderFeedback();
            passoAtual = Passo.NOVA_PASS;
            render();
        });

        HBox acoesSec = new HBox(10);
        Button btnVoltarPasso = new Button("Alterar email");
        btnVoltarPasso.setStyle(BTN_OUTLINE);
        btnVoltarPasso.setOnAction(e -> {
            passoAtual = Passo.EMAIL;
            render();
        });

        Hyperlink btnReenviar = new Hyperlink("Reenviar código");
        btnReenviar.setStyle("-fx-text-fill: #0f766e; -fx-font-weight: bold;");
        btnReenviar.setOnAction(e -> mostrarFeedback("Novo código reenviado para " + emailGuardado + ".", false));

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        acoesSec.setAlignment(Pos.CENTER_LEFT);
        acoesSec.getChildren().addAll(btnVoltarPasso, sp, btnReenviar);

        card.getChildren().addAll(
                header,
                new VBox(6, labelCampo("Código de verificação"), txtCodigo),
                btnValidar,
                acoesSec
        );
    }

    private void construirPassoNovaPass(VBox card) {
        HBox header = criarHeader(
                TipoIcone.CHAVE,
                "Definir nova palavra-passe",
                "Escolha uma palavra-passe forte com pelo menos 8 caracteres."
        );

        PasswordField pfNova = new PasswordField();
        pfNova.setPromptText("Nova palavra-passe");
        pfNova.setStyle(INPUT_STYLE);

        PasswordField pfConf = new PasswordField();
        pfConf.setPromptText("Confirmar palavra-passe");
        pfConf.setStyle(INPUT_STYLE);

        HBox dica = criarAviso(
                TipoIcone.ALERTA,
                "#fffbeb",
                "#92400e",
                "Recomendado: maiúsculas, minúsculas, números e um símbolo (ex.: Teste123!)."
        );

        Button btnGuardar = new Button("Guardar palavra-passe");
        btnGuardar.setMaxWidth(Double.MAX_VALUE);
        btnGuardar.setStyle(BTN_PRIMARY);
        btnGuardar.setOnAction(e -> {
            String p1 = pfNova.getText() != null ? pfNova.getText() : "";
            String p2 = pfConf.getText() != null ? pfConf.getText() : "";
            if (p1.length() < 8) {
                mostrarFeedback("A palavra-passe deve ter pelo menos 8 caracteres.", true);
                return;
            }
            if (!p1.equals(p2)) {
                mostrarFeedback("As palavras-passe não coincidem.", true);
                return;
            }
            esconderFeedback();
            passoAtual = Passo.CONCLUIDO;
            render();
        });

        card.getChildren().addAll(
                header,
                new VBox(6, labelCampo("Nova palavra-passe"), pfNova),
                new VBox(6, labelCampo("Confirmar palavra-passe"), pfConf),
                dica,
                btnGuardar,
                criarRodapeVoltar()
        );
    }

    private void construirPassoConcluido(VBox card) {
        HBox header = criarHeader(
                TipoIcone.CHECK_CIRCULO,
                "Palavra-passe atualizada",
                "A sua palavra-passe foi redefinida com sucesso. Já pode iniciar sessão."
        );

        Button btnLogin = new Button("Voltar ao início de sessão");
        btnLogin.setMaxWidth(Double.MAX_VALUE);
        btnLogin.setStyle(BTN_PRIMARY);
        btnLogin.setOnAction(e -> {
            passoAtual = Passo.EMAIL;
            if (onVoltarLogin != null) {
                onVoltarLogin.run();
            }
        });

        card.getChildren().addAll(header, btnLogin);
    }

    private HBox criarHeader(TipoIcone tipo, String titulo, String subtitulo) {
        StackPane ic = criarIconeBox(tipo, "#ecfdf5", "#0f766e", 46, 1.05);
        Label t = new Label(titulo);
        t.setStyle("-fx-font-size: 21px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label s = new Label(subtitulo);
        s.setWrapText(true);
        s.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");
        HBox h = new HBox(14, ic, new VBox(3, t, s));
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    private HBox criarAviso(TipoIcone tipo, String bg, String cor, String texto) {
        StackPane ic = criarIconeBox(tipo, "transparent", cor, 18, 0.78);
        Label l = new Label(texto);
        l.setWrapText(true);
        l.setStyle("-fx-text-fill: " + cor + "; -fx-font-size: 12px;");
        HBox box = new HBox(10, ic, l);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setStyle("-fx-background-color: " + bg + "; -fx-background-radius: 10; -fx-padding: 11 13;");
        return box;
    }

    private HBox criarRodapeVoltar() {
        Hyperlink link = new Hyperlink("Voltar ao login");
        link.setGraphic(criarIconeBox(TipoIcone.SETA_ESQUERDA, "transparent", "#0f766e", 16, 0.72));
        link.setStyle("-fx-text-fill: #0f766e; -fx-font-weight: bold;");
        link.setOnAction(e -> {
            esconderFeedback();
            passoAtual = Passo.EMAIL;
            if (onVoltarLogin != null) {
                onVoltarLogin.run();
            }
        });
        HBox box = new HBox(link);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    private static Label labelCampo(String texto) {
        Label l = new Label(texto);
        l.setStyle("-fx-font-size: 12.5px; -fx-font-weight: 600; -fx-text-fill: #334155;");
        return l;
    }

    private void mostrarFeedback(String msg, boolean erro) {
        lblFeedback.setMaxWidth(520);
        lblFeedback.setText(msg);
        lblFeedback.setStyle(erro
                ? "-fx-background-color: #fef2f2; -fx-text-fill: #991b1b; -fx-border-color: #fca5a5; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 10 14; -fx-font-weight: bold;"
                : "-fx-background-color: #f0fdf4; -fx-text-fill: #166534; -fx-border-color: #bbf7d0; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 10 14; -fx-font-weight: bold;");
        lblFeedback.setVisible(true);
        lblFeedback.setManaged(true);
    }

    private void esconderFeedback() {
        lblFeedback.setVisible(false);
        lblFeedback.setManaged(false);
    }

    private static StackPane criarIconeBox(TipoIcone tipo, String bgHex, String fgHex, double boxSize, double scale) {
        StackPane box = new StackPane();
        box.setMinSize(boxSize, boxSize);
        box.setPrefSize(boxSize, boxSize);
        box.setMaxSize(boxSize, boxSize);
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-background-color: " + bgHex + "; -fx-background-radius: 12;");

        SVGPath path = new SVGPath();
        path.setContent(svgPathPara(tipo));
        path.setFill(Color.TRANSPARENT);
        path.setStroke(Color.web(fgHex));
        path.setStrokeWidth(1.8);
        path.setScaleX(scale);
        path.setScaleY(scale);

        box.getChildren().add(path);
        return box;
    }

    private static String svgPathPara(TipoIcone tipo) {
        return switch (tipo) {
            case CADEADO ->
                    "M6 11h12a2 2 0 0 1 2 2v7a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2v-7a2 2 0 0 1 2-2zm2 0V7a4 4 0 0 1 8 0v4";
            case EMAIL ->
                    "M4 6h16v12H4V6zm0 1 8 6 8-6";
            case CHAVE ->
                    "M15 12a5 5 0 1 0-4.7 3.3L8 17.6V20h2.4l1.3-1.3V17h1.7l1.6-1.6A5 5 0 0 0 15 12zm1-2a1 1 0 1 1 0 2 1 1 0 0 1 0-2z";
            case CHECK_CIRCULO ->
                    "M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zm-3.5-8.8 2.3 2.3 4.7-4.8";
            case SETA_ESQUERDA ->
                    "m15 18-6-6 6-6";
            case ALERTA ->
                    "M12 4 3 19h18L12 4zm0 6v4m0 3v0";
        };
    }
}