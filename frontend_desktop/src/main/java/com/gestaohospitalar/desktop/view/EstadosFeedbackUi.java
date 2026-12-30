package com.gestaohospitalar.desktop.view;

import java.util.function.Consumer;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.util.Duration;

public final class EstadosFeedbackUi {

    public enum TipoEstado {
        HORARIO_OCUPADO,
        SESSAO_A_TERMINAR,
        SESSAO_TERMINADA,
        ACESSO_NEGADO
    }

    public record AvisoSessaoHandle(VBox card, Timeline timeline, Runnable parar) {}

    private static final String CARD_STYLE =
            "-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-width: 1; "
            + "-fx-border-radius: 16; -fx-background-radius: 16; -fx-padding: 24; "
            + "-fx-effect: dropshadow(gaussian, rgba(15,23,42,0.12), 24, 0, 0, 10);";

    private static final String BTN_PRIMARY =
            "-fx-background-color: #0f766e; -fx-text-fill: #ffffff; -fx-font-weight: bold; "
            + "-fx-background-radius: 10; -fx-padding: 10 18; -fx-cursor: hand; -fx-font-size: 13px;";

    private static final String BTN_OUTLINE =
            "-fx-background-color: #ffffff; -fx-text-fill: #0f172a; -fx-border-color: #cbd5e1; "
            + "-fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 10 16; -fx-font-weight: 600; "
            + "-fx-cursor: hand; -fx-font-size: 13px;";

    private EstadosFeedbackUi() {}

    public static VBox criarCardEstado(
            TipoEstado tipo,
            String tituloJanela,
            String textoPrimario,
            Runnable onPrimario,
            String textoSecundario,
            Runnable onSecundario,
            Runnable onFechar
    ) {
        VBox shell = new VBox(0);
        shell.setMaxWidth(440);
        shell.setStyle(CARD_STYLE);

        if (tituloJanela != null && !tituloJanela.isBlank()) {
            HBox topBar = new HBox(8);
            topBar.setAlignment(Pos.CENTER_LEFT);
            topBar.setPadding(new Insets(0, 0, 14, 0));
            topBar.setStyle("-fx-border-color: transparent transparent #f1f5f9 transparent;");

            Label marca = new Label("Smart Hospital — " + tituloJanela);
            marca.setStyle("-fx-font-size: 12px; -fx-font-weight: 600; -fx-text-fill: #475569;");
            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);
            topBar.getChildren().addAll(criarIcone("CORACAO", "#0f766e", 14, 0.65), marca, sp);

            if (onFechar != null) {
                Button btnX = new Button("×");
                btnX.setStyle("-fx-background-color: transparent; -fx-text-fill: #64748b; -fx-font-size: 14px; -fx-cursor: hand; -fx-padding: 0 4;");
                btnX.setOnAction(e -> onFechar.run());
                topBar.getChildren().add(btnX);
            }
            shell.getChildren().add(topBar);
        }

        VBox body = new VBox(12);
        body.setPadding(new Insets(tituloJanela != null ? 14 : 0, 0, 0, 0));

        ConfigVisual cfg = configPara(tipo);
        StackPane icBox = criarIconeBox(cfg.icone(), cfg.bg(), cfg.fg(), 42, 0.95);

        Label lblTit = new Label(cfg.tituloDefault());
        lblTit.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Label lblDesc = new Label(cfg.descricaoDefault());
        lblDesc.setWrapText(true);
        lblDesc.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");

        body.getChildren().addAll(icBox, lblTit, lblDesc);

        HBox acoes = new HBox(10);
        acoes.setAlignment(Pos.CENTER_RIGHT);
        acoes.setPadding(new Insets(6, 0, 0, 0));

        if (textoSecundario != null && onSecundario != null) {
            Button btnSec = new Button(textoSecundario);
            btnSec.setStyle(BTN_OUTLINE);
            btnSec.setOnAction(e -> onSecundario.run());
            acoes.getChildren().add(btnSec);
        }

        Button btnPri = new Button(textoPrimario != null ? textoPrimario : cfg.acaoDefault());
        btnPri.setStyle(BTN_PRIMARY);
        btnPri.setOnAction(e -> {
            if (onPrimario != null) onPrimario.run();
        });
        acoes.getChildren().add(btnPri);

        body.getChildren().add(acoes);
        shell.getChildren().add(body);
        return shell;
    }

    public static AvisoSessaoHandle criarCardSessaoAVencer(
            int segundosIniciais,
            String tituloJanela,
            Runnable onTerminar,
            Runnable onContinuar,
            Runnable onFechar
    ) {
        VBox shell = criarCardEstado(
                TipoEstado.SESSAO_A_TERMINAR,
                tituloJanela,
                "Continuar sessão",
                null,
                "Terminar",
                onTerminar,
                onFechar
        );

        VBox body = (VBox) shell.getChildren().get(shell.getChildren().size() - 1);
        HBox timerBox = new HBox(8);
        timerBox.setAlignment(Pos.CENTER_LEFT);
        timerBox.setStyle("-fx-background-color: #fffbeb; -fx-border-color: #fde68a; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 9 12;");

        final int[] restante = {Math.max(1, segundosIniciais)};
        Label lblTempo = new Label(formatarTempo(restante[0]));
        lblTempo.setStyle("-fx-font-weight: bold; -fx-text-fill: #92400e; -fx-font-size: 13px;");
        Label lblSulfixo = new Label("até terminar a sessão");
        lblSulfixo.setStyle("-fx-text-fill: #b45309; -fx-font-size: 12px;");
        timerBox.getChildren().addAll(criarIcone("RELOGIO", "#d97706", 15, 0.72), lblTempo, lblSulfixo);

        body.getChildren().add(body.getChildren().size() - 1, timerBox);

        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            restante[0]--;
            if (restante[0] <= 0) {
                lblTempo.setText("00:00");
                if (onTerminar != null) onTerminar.run();
            } else {
                lblTempo.setText(formatarTempo(restante[0]));
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();

        HBox acoes = (HBox) body.getChildren().get(body.getChildren().size() - 1);
        Button btnPri = (Button) acoes.getChildren().get(acoes.getChildren().size() - 1);
        btnPri.setOnAction(e -> {
            timeline.stop();
            if (onContinuar != null) onContinuar.run();
        });

        return new AvisoSessaoHandle(shell, timeline, timeline::stop);
    }

    public static HBox criarToastConfirmacao(String titulo, String mensagem, Runnable onFechar) {
        HBox toast = new HBox(12);
        toast.setMaxWidth(360);
        toast.setAlignment(Pos.TOP_LEFT);
        toast.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-radius: 12; "
                + "-fx-background-radius: 12; -fx-padding: 14 16; "
                + "-fx-effect: dropshadow(gaussian, rgba(15,23,42,0.14), 18, 0, 0, 6);");

        StackPane ic = criarIconeBox("CHECK", "#ecfdf5", "#0f766e", 30, 0.78);
        Label t = new Label(titulo);
        t.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #0f172a;");
        Label m = new Label(mensagem);
        m.setWrapText(true);
        m.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
        VBox txt = new VBox(2, t, m);
        HBox.setHgrow(txt, Priority.ALWAYS);

        Button btnX = new Button("×");
        btnX.setStyle("-fx-background-color: transparent; -fx-text-fill: #94a3b8; -fx-cursor: hand; -fx-padding: 0 2;");
        btnX.setOnAction(e -> {
            if (onFechar != null) onFechar.run();
        });

        toast.getChildren().addAll(ic, txt, btnX);
        return toast;
    }

    private static String formatarTempo(int segundos) {
        int m = segundos / 60;
        int s = segundos % 60;
        return String.format("%02d:%02d", m, s);
    }

    private record ConfigVisual(String icone, String bg, String fg, String tituloDefault, String descricaoDefault, String acaoDefault) {}

    private static ConfigVisual configPara(TipoEstado tipo) {
        return switch (tipo) {
            case HORARIO_OCUPADO -> new ConfigVisual(
                    "CALENDARIO", "#fef2f2", "#dc2626",
                    "Horário já ocupado",
                    "Este horário acabou de ser reservado por outra pessoa. Escolha outro horário disponível.",
                    "→ Ver horários livres"
            );
            case SESSAO_A_TERMINAR -> new ConfigVisual(
                    "RELOGIO", "#fffbeb", "#d97706",
                    "A sua sessão vai terminar",
                    "Por inatividade, a sessão termina dentro de 1 minuto.",
                    "Continuar sessão"
            );
            case SESSAO_TERMINADA -> new ConfigVisual(
                    "CADEADO", "#f1f5f9", "#475569",
                    "Sessão terminada",
                    "Por segurança, terminámos a sua sessão após 15 minutos sem atividade. Inicie sessão para continuar.",
                    "→ Iniciar sessão"
            );
            case ACESSO_NEGADO -> new ConfigVisual(
                    "BLOQUEIO", "#fef2f2", "#dc2626",
                    "Acesso negado",
                    "Não tem permissão para ver este processo clínico. Esta tentativa foi registada.",
                    "Voltar à agenda"
            );
        };
    }

    private static StackPane criarIconeBox(String tipo, String bg, String fg, double size, double scale) {
        StackPane box = new StackPane();
        box.setMinSize(size, size);
        box.setPrefSize(size, size);
        box.setMaxSize(size, size);
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-background-color: " + bg + "; -fx-background-radius: 10;");
        box.getChildren().add(criarIcone(tipo, fg, size * 0.6, scale));
        return box;
    }

    private static StackPane criarIcone(String tipo, String fg, double size, double scale) {
        StackPane box = new StackPane();
        box.setMinSize(size, size);
        box.setPrefSize(size, size);
        box.setMaxSize(size, size);
        box.setAlignment(Pos.CENTER);

        SVGPath path = new SVGPath();
        path.setContent(switch (tipo) {
            case "CALENDARIO" -> "M4 6a2 2 0 0 1 2-2h12a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6zm0 4h16M8 2v4M16 2v4";
            case "RELOGIO" -> "M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zm0-12v4l3 2";
            case "CADEADO" -> "M6 11h12a2 2 0 0 1 2 2v7a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2v-7a2 2 0 0 1 2-2zm2 0V7a4 4 0 0 1 8 0v4";
            case "BLOQUEIO" -> "M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zM6.5 6.5l11 11";
            case "CHECK" -> "M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zm-3.5-8.8 2.3 2.3 4.7-4.8";
            default -> "M12 20s-7.5-4.8-9.2-9.6A5.2 5.2 0 0 1 12 6.4a5.2 5.2 0 0 1 9.2 4C19.5 15.2 12 20 12 20z";
        });
        path.setFill(Color.TRANSPARENT);
        path.setStroke(Color.web(fg));
        path.setStrokeWidth(1.8);
        path.setScaleX(scale);
        path.setScaleY(scale);
        box.getChildren().add(path);
        return box;
    }

    public static void mostrarToastEmOverlay(StackPane host, String titulo, String mensagem, Consumer<HBox> onMounted) {
        HBox[] holder = new HBox[1];
        HBox toast = criarToastConfirmacao(titulo, mensagem, () -> {
            if (holder[0] != null) host.getChildren().remove(holder[0]);
        });
        holder[0] = toast;
        StackPane.setAlignment(toast, Pos.TOP_RIGHT);
        StackPane.setMargin(toast, new Insets(18, 22, 0, 0));
        host.getChildren().add(toast);
        if (onMounted != null) onMounted.accept(toast);
    }
}