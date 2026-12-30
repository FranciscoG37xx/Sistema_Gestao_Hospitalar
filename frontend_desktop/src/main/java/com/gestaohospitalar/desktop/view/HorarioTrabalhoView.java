package com.gestaohospitalar.desktop.view;

import com.gestaohospitalar.desktop.service.ClinicoApiService;
import com.gestaohospitalar.desktop.service.ClinicoApiService.BlocoHorario;
import com.gestaohospitalar.desktop.session.SessionManager;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class HorarioTrabalhoView {

    private static final List<String> DIAS_API = List.of("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY");
    private static final List<String> DIAS_CURTOS = List.of("Seg", "Ter", "Qua", "Qui", "Sex");
    private static final List<String> DIAS_LONGOS = List.of("Segunda-feira", "Terça-feira", "Quarta-feira", "Quinta-feira", "Sexta-feira");

    private final ClinicoApiService apiService;
    private final VBox root = new VBox(12);
    private final ScrollPane scroll = new ScrollPane();

    private final GridPane grelhaSemanal = new GridPane();
    private final ComboBox<String> comboDia = new ComboBox<>(FXCollections.observableArrayList(DIAS_LONGOS));
    private final TextField txtInicio = new TextField("10:00");
    private final TextField txtFim = new TextField("13:00");
    private final ComboBox<String> comboDuracao = new ComboBox<>(
            FXCollections.observableArrayList("15 minutos", "20 minutos", "30 minutos", "45 minutos", "60 minutos")
    );
    private final Label lblConflito = new Label();
    private final Label lblVagasNovas = new Label("0");
    private final Label lblEstado = new Label();

    private List<BlocoHorario> blocosAtuais = new ArrayList<>();

    public HorarioTrabalhoView(ClinicoApiService apiService) {
        this.apiService = apiService;
        root.setPadding(new Insets(20, 24, 16, 24));
        root.setStyle("-fx-background-color: #f8fafc;");

        comboDia.getSelectionModel().selectFirst();
        comboDuracao.getSelectionModel().select("30 minutos");

        Label tit = new Label("Horário de trabalho");
        tit.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label sub = new Label("Defina os seus períodos de consulta. As vagas são geradas automaticamente.");
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");

        // Cartão esquerdo: Horário semanal
        VBox cardSemana = new VBox(14);
        cardSemana.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-radius: 14; -fx-background-radius: 14; -fx-padding: 20;");
        HBox.setHgrow(cardSemana, Priority.ALWAYS);

        Label titSem = new Label("Horário semanal");
        titSem.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label legenda = new Label("■  Períodos de consulta");
        legenda.setStyle("-fx-font-size: 12px; -fx-text-fill: #0f766e; -fx-font-weight: bold;");
        Region spSem = new Region();
        HBox.setHgrow(spSem, Priority.ALWAYS);
        HBox topSem = new HBox(10, titSem, spSem, legenda);
        topSem.setAlignment(Pos.CENTER_LEFT);

        cardSemana.getChildren().addAll(topSem, grelhaSemanal);

        // Coluna direita: Adicionar bloco + Gerar vagas
        VBox colDireita = new VBox(14);
        colDireita.setPrefWidth(320);
        colDireita.setMinWidth(300);

        VBox cardBloco = new VBox(10);
        cardBloco.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-radius: 14; -fx-background-radius: 14; -fx-padding: 20;");
        Label titBloco = new Label("Adicionar bloco");
        titBloco.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        comboDia.setMaxWidth(Double.MAX_VALUE);
        comboDuracao.setMaxWidth(Double.MAX_VALUE);

        HBox rowHoras = new HBox(10,
                new VBox(4, new Label("Início"), txtInicio),
                new VBox(4, new Label("Fim"), txtFim)
        );
        HBox.setHgrow(rowHoras.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(rowHoras.getChildren().get(1), Priority.ALWAYS);

        lblConflito.setWrapText(true);
        lblConflito.setStyle("-fx-background-color: #fef2f2; -fx-text-fill: #b91c1c; -fx-border-color: #fecaca; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10 12; -fx-font-size: 12px;");
        lblConflito.setVisible(false);
        lblConflito.setManaged(false);

        comboDia.setOnAction(e -> verificarPreviewConflito());
        txtInicio.textProperty().addListener((o, a, b) -> verificarPreviewConflito());
        txtFim.textProperty().addListener((o, a, b) -> verificarPreviewConflito());
        comboDuracao.setOnAction(e -> atualizarContadorVagas());

        Button btnAddBloco = new Button("+  Adicionar bloco");
        btnAddBloco.setMaxWidth(Double.MAX_VALUE);
        btnAddBloco.setStyle("-fx-background-color: #ffffff; -fx-text-fill: #0f172a; -fx-border-color: #cbd5e1; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 9 14; -fx-font-weight: bold; -fx-cursor: hand;");
        btnAddBloco.setOnAction(e -> adicionarBlocoLocal());

        cardBloco.getChildren().addAll(
                titBloco,
                new Label("Dia da semana"), comboDia,
                rowHoras,
                new Label("Duração da consulta"), comboDuracao,
                lblConflito,
                btnAddBloco
        );

        VBox cardGerar = new VBox(10);
        cardGerar.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-radius: 14; -fx-background-radius: 14; -fx-padding: 20;");
        Label titGerar = new Label("Gerar vagas");
        titGerar.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label subGerar = new Label("Próximas 4 semanas");
        subGerar.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");

        lblVagasNovas.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: #0f766e;");
        Label lblVagasTxt = new Label("vagas novas");
        lblVagasTxt.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");
        HBox rowVagas = new HBox(8, lblVagasNovas, lblVagasTxt);
        rowVagas.setAlignment(Pos.BASELINE_LEFT);

        Label infoBox = new Label("ⓘ  As consultas já marcadas não são afetadas.");
        infoBox.setWrapText(true);
        infoBox.setMaxWidth(Double.MAX_VALUE);
        infoBox.setStyle("-fx-background-color: #eff6ff; -fx-text-fill: #1d4ed8; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10 12; -fx-font-size: 12px;");

        Button btnGuardarGerar = new Button("✦  Guardar e gerar vagas");
        btnGuardarGerar.setMaxWidth(Double.MAX_VALUE);
        btnGuardarGerar.setStyle("-fx-background-color: #0f766e; -fx-text-fill: #ffffff; -fx-background-radius: 8; -fx-padding: 11 16; -fx-font-weight: bold; -fx-cursor: hand;");
        btnGuardarGerar.setOnAction(e -> guardarNoServidor());

        cardGerar.getChildren().addAll(titGerar, subGerar, rowVagas, infoBox, btnGuardarGerar);
        colDireita.getChildren().addAll(cardBloco, cardGerar);

        HBox layout = new HBox(18, cardSemana, colDireita);
        layout.setAlignment(Pos.TOP_LEFT);

        VBox conteudo = new VBox(16, new VBox(2, tit, sub), layout);
        scroll.setContent(conteudo);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        lblEstado.setWrapText(true);
        lblEstado.setVisible(false);
        lblEstado.setManaged(false);

        root.getChildren().addAll(scroll, lblEstado);
    }

    public Parent getRoot() {
        return root;
    }

    public void carregar() {
        esconderEstado();
        Long medicoId = SessionManager.getInstance().getUserId();
        try {
            blocosAtuais = new ArrayList<>(apiService.listarHorarios(medicoId));
        } catch (Exception ex) {
            blocosAtuais = new ArrayList<>();
            mostrarEstado("Erro ao carregar horário: " + ex.getMessage(), true);
        }
        renderGrelhaSemanal();
        verificarPreviewConflito();
        atualizarContadorVagas();
    }

    private void renderGrelhaSemanal() {
        grelhaSemanal.getChildren().clear();
        grelhaSemanal.getColumnConstraints().clear();
        grelhaSemanal.setHgap(10);
        grelhaSemanal.setVgap(0);

        ColumnConstraints colHora = new ColumnConstraints(52);
        grelhaSemanal.getColumnConstraints().add(colHora);
        for (int d = 0; d < 5; d++) {
            ColumnConstraints c = new ColumnConstraints();
            c.setHgrow(Priority.ALWAYS);
            c.setPercentWidth(18.5);
            grelhaSemanal.getColumnConstraints().add(c);
        }

        // Cabeçalhos Seg..Sex
        for (int d = 0; d < 5; d++) {
            Label head = new Label(DIAS_CURTOS.get(d));
            head.setMaxWidth(Double.MAX_VALUE);
            head.setAlignment(Pos.CENTER);
            head.setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #334155; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 7 0;");
            GridPane.setMargin(head, new Insets(0, 0, 10, 0));
            grelhaSemanal.add(head, d + 1, 0);
        }

        // Linhas das 08:00 às 17:00
        for (int h = 8; h <= 17; h++) {
            int row = h - 7;
            Label lblH = new Label(String.format("%02d:00", h));
            lblH.setStyle("-fx-font-size: 11px; -fx-text-fill: #94a3b8;");
            lblH.setMinHeight(42);
            lblH.setAlignment(Pos.TOP_LEFT);
            grelhaSemanal.add(lblH, 0, row);

            for (int d = 0; d < 5; d++) {
                Pane cell = new Pane();
                cell.setMinHeight(42);
                cell.setStyle("-fx-border-color: #f1f5f9 transparent transparent transparent;");
                grelhaSemanal.add(cell, d + 1, row);
            }
        }

        // Desenhar blocos existentes
        for (BlocoHorario b : blocosAtuais) {
            int diaIdx = DIAS_API.indexOf(b.diaSemana() != null ? b.diaSemana().toUpperCase() : "");
            if (diaIdx < 0) continue;
            LocalTime ini = parseHora(b.inicio(), LocalTime.of(9, 0));
            LocalTime fim = parseHora(b.fim(), LocalTime.of(12, 0));
            int startRow = Math.max(1, Math.min(10, ini.getHour() - 7));
            int span = Math.max(1, Math.min(11 - startRow, fim.getHour() - ini.getHour()));

            VBox blocoBox = new VBox(2);
            blocoBox.setStyle("-fx-background-color: #ecfdf5; -fx-border-color: #0f766e; -fx-border-width: 0 0 0 3; -fx-background-radius: 8; -fx-border-radius: 8; -fx-padding: 8 10;");
            Label l1 = new Label("Consultas");
            l1.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #0f766e;");
            Label l2 = new Label(b.inicio() + " – " + b.fim());
            l2.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #0f766e;");
            blocoBox.getChildren().addAll(l1, l2);

            grelhaSemanal.add(blocoBox, diaIdx + 1, startRow, 1, span);
        }
    }

    private void verificarPreviewConflito() {
        int diaIdx = comboDia.getSelectionModel().getSelectedIndex();
        if (diaIdx < 0) return;
        String diaApi = DIAS_API.get(diaIdx);
        LocalTime ini = parseHora(txtInicio.getText(), null);
        LocalTime fim = parseHora(txtFim.getText(), null);
        if (ini == null || fim == null || !fim.isAfter(ini)) {
            lblConflito.setVisible(false);
            lblConflito.setManaged(false);
            return;
        }
        for (BlocoHorario b : blocosAtuais) {
            if (diaApi.equalsIgnoreCase(b.diaSemana())) {
                LocalTime bIni = parseHora(b.inicio(), LocalTime.MIN);
                LocalTime bFim = parseHora(b.fim(), LocalTime.MIN);
                if (ini.isBefore(bFim) && fim.isAfter(bIni)) {
                    lblConflito.setText("⚠  Este período sobrepõe-se a outro bloco de " + DIAS_LONGOS.get(diaIdx).toLowerCase() + " (" + b.inicio() + "–" + b.fim() + ").");
                    lblConflito.setVisible(true);
                    lblConflito.setManaged(true);
                    return;
                }
            }
        }
        lblConflito.setVisible(false);
        lblConflito.setManaged(false);
    }

    private void adicionarBlocoLocal() {
        int diaIdx = comboDia.getSelectionModel().getSelectedIndex();
        if (diaIdx < 0) return;
        LocalTime ini = parseHora(txtInicio.getText(), null);
        LocalTime fim = parseHora(txtFim.getText(), null);
        if (ini == null || fim == null || !fim.isAfter(ini)) {
            mostrarEstado("Introduza horas válidas no formato HH:mm (ex.: 14:00 e 17:00).", true);
            return;
        }
        if (lblConflito.isVisible()) {
            mostrarEstado("Resolva a sobreposição de horário antes de adicionar o bloco.", true);
            return;
        }
        int dur = parseDuracao();
        blocosAtuais.add(new BlocoHorario(
                null,
                DIAS_API.get(diaIdx),
                ini.format(DateTimeFormatter.ofPattern("HH:mm")),
                fim.format(DateTimeFormatter.ofPattern("HH:mm")),
                dur
        ));
        esconderEstado();
        renderGrelhaSemanal();
        atualizarContadorVagas();
    }

    private void guardarNoServidor() {
        Long medicoId = SessionManager.getInstance().getUserId();
        if (blocosAtuais.isEmpty()) {
            mostrarEstado("Adicione pelo menos um bloco semanal antes de guardar.", true);
            return;
        }
        try {
            BlocoHorario ultimo = blocosAtuais.get(blocosAtuais.size() - 1);
            String payload = String.format(
                    "{\"diaSemana\":\"%s\",\"horaInicio\":\"%s\",\"horaFim\":\"%s\",\"duracaoConsulta\":%d}",
                    ultimo.diaSemana(), ultimo.inicio(), ultimo.fim(), ultimo.duracaoMinutos()
            );
            apiService.guardarEGerarVagas(medicoId, payload);
            carregar();
            mostrarEstado("Horário guardado e vagas geradas com sucesso.", false);
        } catch (Exception ex) {
            mostrarEstado("Erro ao guardar horário: " + ex.getMessage(), true);
        }
    }

    private void atualizarContadorVagas() {
        int totalPorSemana = 0;
        for (BlocoHorario b : blocosAtuais) {
            LocalTime ini = parseHora(b.inicio(), LocalTime.of(9, 0));
            LocalTime fim = parseHora(b.fim(), LocalTime.of(12, 0));
            long mins = java.time.Duration.between(ini, fim).toMinutes();
            int dur = b.duracaoMinutos() > 0 ? b.duracaoMinutos() : 30;
            if (mins > 0) totalPorSemana += (int) (mins / dur);
        }
        lblVagasNovas.setText(String.valueOf(totalPorSemana * 4));
    }

    private int parseDuracao() {
        String val = comboDuracao.getValue();
        if (val == null) return 30;
        try {
            return Integer.parseInt(val.split("\\s+")[0]);
        } catch (Exception e) {
            return 30;
        }
    }

    private static LocalTime parseHora(String s, LocalTime fallback) {
        if (s == null || s.isBlank()) return fallback;
        try {
            String clean = s.trim();
            if (clean.length() >= 5) clean = clean.substring(0, 5);
            return LocalTime.parse(clean, DateTimeFormatter.ofPattern("HH:mm"));
        } catch (Exception e) {
            return fallback;
        }
    }

    private void mostrarEstado(String msg, boolean erro) {
        lblEstado.setText(msg);
        lblEstado.setStyle(erro
                ? "-fx-background-color: #fef2f2; -fx-text-fill: #b91c1c; -fx-border-color: #fecaca; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10 14; -fx-font-weight: bold;"
                : "-fx-background-color: #dcfce7; -fx-text-fill: #15803d; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10 14; -fx-font-weight: bold;");
        lblEstado.setVisible(true);
        lblEstado.setManaged(true);
    }

    private void esconderEstado() {
        lblEstado.setVisible(false);
        lblEstado.setManaged(false);
    }
}