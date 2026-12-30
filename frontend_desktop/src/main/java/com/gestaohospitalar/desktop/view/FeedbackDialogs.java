package com.gestaohospitalar.desktop.view;

import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;

public final class FeedbackDialogs {

    private FeedbackDialogs() {}

    public static void mostrarAcessoNegado(String detalhe) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Smart Hospital — Acesso negado");
        alert.setHeaderText("Acesso negado");
        alert.setContentText(detalhe != null && !detalhe.isBlank()
                ? detalhe
                : "Não tem permissão para ver este processo clínico. Esta tentativa foi registada.");
        alert.showAndWait();
    }

    public static void mostrarConflitoVaga() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Horário já ocupado");
        alert.setHeaderText("Horário já ocupado");
        alert.setContentText("Este horário acabou de ser reservado por outra pessoa. Escolha outro horário disponível.");
        alert.showAndWait();
    }

    public static boolean mostrarAvisoInatividade(long segundosRestantes) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Smart Hospital — Sessão");
        alert.setHeaderText("A sua sessão vai terminar");
        alert.setContentText(String.format("Por inatividade, a sessão termina em %02d:%02d.",
                segundosRestantes / 60, segundosRestantes % 60));

        ButtonType continuar = new ButtonType("Continuar sessão", ButtonBar.ButtonData.OK_DONE);
        ButtonType terminar = new ButtonType("Terminar", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(continuar, terminar);

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == continuar;
    }

    public static void mostrarSessaoTerminada() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Smart Hospital — Sessão");
        alert.setHeaderText("Sessão terminada");
        alert.setContentText("Por segurança, terminámos a sua sessão após 15 minutos sem atividade. Inicie sessão para continuar.");
        alert.showAndWait();
    }
}