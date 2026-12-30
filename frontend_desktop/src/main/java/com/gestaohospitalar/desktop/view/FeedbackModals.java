package com.gestaohospitalar.desktop.view;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

public final class FeedbackModals {

    private FeedbackModals() {}

    public static void mostrarHorarioOcupado(Runnable onVerHorariosLivres) {
        Stage dialog = criarModalBase("Smart Hospital — Horário já ocupado");
        Label titulo = new Label("Horário já ocupado");
        titulo.getStyleClass().add("page-title");
        Label msg = new Label("Este horário acabou de ser reservado por outra pessoa. Escolha outro horário disponível.");
        msg.setWrapText(true);

        Button btnVerLivres = new Button("Ver horários livres");
        btnVerLivres.getStyleClass().add("btn-primary");
        btnVerLivres.setOnAction(e -> {
            dialog.close();
            if (onVerHorariosLivres != null) {
                onVerHorariosLivres.run();
            }
        });

        VBox box = new VBox(12, titulo, msg, btnVerLivres);
        box.setPadding(new Insets(20));
        dialog.setScene(new Scene(box, 420, 190));
        dialog.showAndWait();
    }

    public static void mostrarConsultaMarcada(String resumoDataHora) {
        Stage dialog = criarModalBase("Smart Hospital — Consulta marcada");
        Label titulo = new Label("Consulta marcada");
        titulo.getStyleClass().add("page-title");
        Label msg = new Label("Consulta marcada para " + resumoDataHora + ". Enviámos a confirmação por email.");
        msg.setWrapText(true);

        Button btnOk = new Button("Concluir");
        btnOk.getStyleClass().add("btn-primary");
        btnOk.setOnAction(e -> dialog.close());

        VBox box = new VBox(12, titulo, msg, btnOk);
        box.setPadding(new Insets(20));
        dialog.setScene(new Scene(box, 420, 180));
        dialog.showAndWait();
    }

    public static void mostrarAcessoNegado(Runnable onVoltar) {
        mostrarAcessoNegado("Não tem permissão para ver este processo clínico. Esta tentativa foi registada.", onVoltar);
    }

    public static void mostrarAcessoNegado(String detalhe, Runnable onVoltar) {
        Stage dialog = criarModalBase("Smart Hospital — Acesso negado");
        Label titulo = new Label("Acesso negado");
        titulo.getStyleClass().add("page-title");
        Label msg = new Label(detalhe != null && !detalhe.isBlank()
                ? detalhe
                : "Não tem permissão para ver este processo clínico. Esta tentativa foi registada.");
        msg.setWrapText(true);

        Button btnVoltar = new Button("Voltar");
        btnVoltar.getStyleClass().add("btn-primary");
        btnVoltar.setOnAction(e -> {
            dialog.close();
            if (onVoltar != null) {
                onVoltar.run();
            }
        });

        VBox box = new VBox(12, titulo, msg, btnVoltar);
        box.setPadding(new Insets(20));
        dialog.setScene(new Scene(box, 420, 195));
        dialog.showAndWait();
    }

    public static void mostrarSessaoTerminada() {
        Stage dialog = criarModalBase("Smart Hospital — Sessão terminada");
        Label titulo = new Label("Sessão terminada");
        titulo.getStyleClass().add("page-title");
        Label msg = new Label("A sua sessão expirou por inatividade ou autenticação inválida. Inicie sessão novamente.");
        msg.setWrapText(true);

        Button btnOk = new Button("Ok");
        btnOk.getStyleClass().add("btn-primary");
        btnOk.setOnAction(e -> dialog.close());

        VBox box = new VBox(12, titulo, msg, btnOk);
        box.setPadding(new Insets(20));
        dialog.setScene(new Scene(box, 420, 185));
        dialog.showAndWait();
    }

    public static void mostrarAvisoSessao(Runnable onContinuar, Runnable onTerminar) {
        Stage dialog = criarModalBase("Smart Hospital — Sessão");
        Label titulo = new Label("A sua sessão vai terminar");
        titulo.getStyleClass().add("page-title");
        Label sub = new Label("Por inatividade, a sessão termina dentro de 1 minuto.");
        Label contador = new Label("00:59 até terminar a sessão");
        contador.getStyleClass().add("badge-warn");

        final int[] segundos = {59};
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            segundos[0]--;
            if (segundos[0] <= 0) {
                dialog.close();
                if (onTerminar != null) {
                    onTerminar.run();
                }
            } else {
                contador.setText(String.format("00:%02d até terminar a sessão", segundos[0]));
            }
        }));
        timeline.setCycleCount(60);
        timeline.play();

        Button btnTerminar = new Button("Terminar");
        btnTerminar.getStyleClass().add("btn-secondary");
        btnTerminar.setOnAction(e -> {
            timeline.stop();
            dialog.close();
            if (onTerminar != null) {
                onTerminar.run();
            }
        });

        Button btnContinuar = new Button("Continuar sessão");
        btnContinuar.getStyleClass().add("btn-primary");
        btnContinuar.setOnAction(e -> {
            timeline.stop();
            dialog.close();
            if (onContinuar != null) {
                onContinuar.run();
            }
        });

        VBox box = new VBox(12, titulo, sub, contador, new HBox(10, btnTerminar, btnContinuar));
        box.setPadding(new Insets(20));
        dialog.setScene(new Scene(box, 430, 210));
        dialog.showAndWait();
    }

    private static Stage criarModalBase(String title) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(title);
        dialog.setResizable(false);
        return dialog;
    }
}