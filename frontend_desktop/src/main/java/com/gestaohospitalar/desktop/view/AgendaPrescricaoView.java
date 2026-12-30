package com.gestaohospitalar.desktop.view;

import com.gestaohospitalar.desktop.service.ClinicoApiService;
import com.gestaohospitalar.desktop.service.ClinicoApiService.AlertaClinicoException;
import com.gestaohospitalar.desktop.service.ClinicoApiService.ConsultaAgenda;
import com.gestaohospitalar.desktop.service.ClinicoApiService.ConflitoVagaException;
import com.gestaohospitalar.desktop.session.SessionManager;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class AgendaPrescricaoView {

    private static final Map<String, Long> MEDICAMENTO_IDS = Map.of(
            "Clavamox", 1L,
            "Ben-u-ron", 2L,
            "Brufen", 3L
    );

    private final ClinicoApiService apiService;
    private final Runnable onLogout;

    private final BorderPane root;
    private final Label estadoLabel;
    private final TableView<ConsultaAgenda> tabelaAgenda;
    private final DatePicker dataPicker;

    private final TextField consultaIdField;
    private final TextField pacienteNomeField;
    private final ComboBox<String> medicamentoCombo;
    private final TextField doseField;
    private final TextField posologiaField;
    private final TextField duracaoDiasField;
    private final DatePicker validadePicker;
    private final CheckBox renovavelCheck;

    public AgendaPrescricaoView(ClinicoApiService apiService, Runnable onLogout) {
        this.apiService = apiService;
        this.onLogout = onLogout;
        this.root = new BorderPane();
        this.root.setPadding(new Insets(18));

        this.estadoLabel = new Label();
        this.estadoLabel.setWrapText(true);
        this.estadoLabel.setVisible(false);
        this.estadoLabel.setManaged(false);

        this.dataPicker = new DatePicker(LocalDate.of(2026, 11, 29));
        this.tabelaAgenda = new TableView<>();

        this.consultaIdField = new TextField("1");
        this.pacienteNomeField = new TextField("Maria");
        this.medicamentoCombo = new ComboBox<>(FXCollections.observableArrayList(
                "Clavamox", "Ben-u-ron", "Brufen"
        ));
        this.medicamentoCombo.setValue("Clavamox");
        this.doseField = new TextField("875 mg + 125 mg");
        this.posologiaField = new TextField("1 comp 12/12h");
        this.duracaoDiasField = new TextField("7");
        this.validadePicker = new DatePicker(LocalDate.now().plusDays(30));
        this.renovavelCheck = new CheckBox("Prescrição renovável");

        Label titulo = new Label("Módulo Médico — Agenda e Prescrição");
        titulo.getStyleClass().add("page-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnSair = new Button("Terminar sessão");
        btnSair.getStyleClass().add("btn-secondary");
        btnSair.setOnAction(e -> {
            if (this.onLogout != null) {
                this.onLogout.run();
            }
        });

        HBox topo = new HBox(10, titulo, spacer, btnSair);
        topo.setAlignment(Pos.CENTER_LEFT);
        topo.setPadding(new Insets(0, 0, 12, 0));

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getTabs().addAll(criarTabAgenda(), criarTabPrescricao());

        VBox centro = new VBox(10, estadoLabel, tabs);
        VBox.setVgrow(tabs, Priority.ALWAYS);

        this.root.setTop(topo);
        this.root.setCenter(centro);
    }

    private Tab criarTabAgenda() {
        Button btnCarregar = new Button("Carregar agenda");
        btnCarregar.getStyleClass().add("btn-primary");
        btnCarregar.setOnAction(e -> carregarAgenda());

        Button btnPresenca = new Button("Confirmar presença");
        btnPresenca.getStyleClass().add("btn-secondary");
        btnPresenca.setOnAction(e -> confirmarPresencaSelecionada());

        HBox barra = new HBox(10, new Label("Data:"), dataPicker, btnCarregar, btnPresenca);
        barra.setAlignment(Pos.CENTER_LEFT);

        TableColumn<ConsultaAgenda, String> colHora = new TableColumn<>("Hora");
        colHora.setCellValueFactory(d -> new SimpleStringProperty(safe(d.getValue().hora())));
        colHora.setPrefWidth(90);

        TableColumn<ConsultaAgenda, String> colPaciente = new TableColumn<>("Paciente");
        colPaciente.setCellValueFactory(d -> new SimpleStringProperty(safe(d.getValue().pacienteNome())));
        colPaciente.setPrefWidth(210);

        TableColumn<ConsultaAgenda, String> colProcesso = new TableColumn<>("Processo");
        colProcesso.setCellValueFactory(d -> new SimpleStringProperty(safe(d.getValue().processo())));
        colProcesso.setPrefWidth(130);

        TableColumn<ConsultaAgenda, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(safe(d.getValue().tipo())));
        colTipo.setPrefWidth(130);

        TableColumn<ConsultaAgenda, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(safe(d.getValue().estado())));
        colEstado.setPrefWidth(130);

        tabelaAgenda.getColumns().clear();
        tabelaAgenda.getColumns().add(colHora);
        tabelaAgenda.getColumns().add(colPaciente);
        tabelaAgenda.getColumns().add(colProcesso);
        tabelaAgenda.getColumns().add(colTipo);
        tabelaAgenda.getColumns().add(colEstado);

        tabelaAgenda.getSelectionModel().selectedItemProperty().addListener((obs, oldV, sel) -> {
            if (sel != null) {
                if (sel.id() != null) {
                    consultaIdField.setText(String.valueOf(sel.id()));
                }
                if (sel.pacienteNome() != null && !sel.pacienteNome().isBlank()) {
                    pacienteNomeField.setText(sel.pacienteNome());
                }
            }
        });

        VBox box = new VBox(10, barra, tabelaAgenda);
        box.setPadding(new Insets(12));
        VBox.setVgrow(tabelaAgenda, Priority.ALWAYS);
        return new Tab("Agenda do dia", box);
    }

    private Tab criarTabPrescricao() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(12));

        int r = 0;
        grid.add(new Label("ID Consulta:"), 0, r);
        grid.add(consultaIdField, 1, r++);

        grid.add(new Label("Nome Paciente:"), 0, r);
        grid.add(pacienteNomeField, 1, r++);

        grid.add(new Label("Medicamento:"), 0, r);
        grid.add(medicamentoCombo, 1, r++);

        grid.add(new Label("Dose:"), 0, r);
        grid.add(doseField, 1, r++);

        grid.add(new Label("Posologia:"), 0, r);
        grid.add(posologiaField, 1, r++);

        grid.add(new Label("Duração (dias):"), 0, r);
        grid.add(duracaoDiasField, 1, r++);

        grid.add(new Label("Validade:"), 0, r);
        grid.add(validadePicker, 1, r++);

        grid.add(renovavelCheck, 1, r++);

        Button btnEmitir = new Button("Emitir prescrição");
        btnEmitir.getStyleClass().add("btn-primary");
        btnEmitir.setOnAction(e -> emitirPrescricao(null));

        VBox box = new VBox(12, grid, btnEmitir);
        box.setPadding(new Insets(12));
        return new Tab("Nova prescrição", box);
    }

    public Parent getRoot() {
        return root;
    }

    public void carregarAgenda() {
        Long medicoId = SessionManager.getInstance().getUserId();
        if (medicoId == null) {
            mostrarEstado("Sessão sem ID de médico associado. Verifique o retorno do /login.", true);
            return;
        }
        String dataIso = (dataPicker.getValue() != null ? dataPicker.getValue() : LocalDate.now()).toString();

        try {
            List<ConsultaAgenda> consultas = apiService.listarAgendaDia(medicoId, dataIso);
            tabelaAgenda.setItems(FXCollections.observableArrayList(consultas));
            esconderEstado();
        } catch (ClinicoApiService.SessaoExpiradaException ex) {
            FeedbackDialogs.mostrarSessaoTerminada();
            if (onLogout != null) onLogout.run();
        } catch (ClinicoApiService.AcessoNegadoException ex) {
            FeedbackDialogs.mostrarAcessoNegado(ex.getMessage());
        } catch (ConflitoVagaException ex) {
            FeedbackDialogs.mostrarConflitoVaga();
        } catch (Exception ex) {
            mostrarEstado("Não foi possível carregar a agenda: " + ex.getMessage(), true);
        }
    }

    private void confirmarPresencaSelecionada() {
        ConsultaAgenda sel = tabelaAgenda.getSelectionModel().getSelectedItem();
        if (sel == null || sel.id() == null) {
            mostrarEstado("Selecione uma consulta na tabela para confirmar presença.", true);
            return;
        }
        try {
            apiService.confirmarPresencaConsulta(sel.id());
            carregarAgenda();
            mostrarEstado("Presença confirmada para " + safe(sel.pacienteNome()) + ".", false);
        } catch (ConflitoVagaException ex) {
            FeedbackDialogs.mostrarConflitoVaga();
            carregarAgenda();
        } catch (ClinicoApiService.AcessoNegadoException ex) {
            FeedbackDialogs.mostrarAcessoNegado(ex.getMessage());
        } catch (ClinicoApiService.SessaoExpiradaException ex) {
            FeedbackDialogs.mostrarSessaoTerminada();
            if (onLogout != null) onLogout.run();
        } catch (Exception ex) {
            mostrarEstado("Erro ao confirmar presença: " + ex.getMessage(), true);
        }
    }

    private void emitirPrescricao(String justificacaoClinica) {
        Long medicoId = SessionManager.getInstance().getUserId();
        if (medicoId == null) {
            mostrarEstado("Sessão sem ID de médico associado.", true);
            return;
        }

        Long consultaId;
        try {
            consultaId = Long.parseLong(consultaIdField.getText().trim());
        } catch (NumberFormatException ex) {
            mostrarEstado("O ID da consulta tem de ser numérico.", true);
            return;
        }

        String medNome = safe(medicamentoCombo.getValue());
        Long medicamentoId = MEDICAMENTO_IDS.getOrDefault(medNome, 1L);

        int duracaoDias = 7;
        try {
            String rawDur = duracaoDiasField.getText().trim();
            if (!rawDur.isEmpty()) {
                duracaoDias = Integer.parseInt(rawDur);
            }
        } catch (NumberFormatException ex) {
            mostrarEstado("A duração tem de ser numérica.", true);
            return;
        }

        String validadeStr = validadePicker.getValue() != null
                ? validadePicker.getValue().toString()
                : LocalDate.now().plusDays(30).toString();

        String payload = String.format(
                "{\"dose\":\"%s\",\"posologia\":\"%s\",\"duracaoDias\":%d,\"validade\":\"%s\",\"renovavel\":%s,\"justificacaoClinica\":%s}",
                escape(doseField.getText().trim()),
                escape(posologiaField.getText().trim()),
                duracaoDias,
                escape(validadeStr),
                renovavelCheck.isSelected(),
                justificacaoClinica == null ? "null" : "\"" + escape(justificacaoClinica) + "\""
        );

        try {
            apiService.emitirPrescricao(medicoId, consultaId, medicamentoId, payload);
            mostrarEstado("Prescrição emitida com sucesso.", false);
            Alert ok = new Alert(Alert.AlertType.INFORMATION);
            ok.setTitle("Prescrição emitida");
            ok.setHeaderText(null);
            ok.setContentText("A prescrição foi registada com sucesso.");
            ok.showAndWait();
        } catch (AlertaClinicoException ex) {
            NovaPrescricaoDialog dialog = new NovaPrescricaoDialog(pacienteNomeField.getText().trim(), ex.getAlertas());
            Optional<String> justificacao = dialog.showAndWait();
            if (justificacao.isPresent()) {
                emitirPrescricao(justificacao.get());
            } else {
                mostrarEstado("Emissão cancelada após alertas clínicos.", true);
            }
        } catch (ClinicoApiService.AcessoNegadoException ex) {
            FeedbackDialogs.mostrarAcessoNegado(ex.getMessage());
        } catch (ClinicoApiService.SessaoExpiradaException ex) {
            FeedbackDialogs.mostrarSessaoTerminada();
            if (onLogout != null) onLogout.run();
        } catch (Exception ex) {
            mostrarEstado("Erro ao emitir prescrição: " + ex.getMessage(), true);
        }
    }

    private void mostrarEstado(String msg, boolean erro) {
        estadoLabel.setText(msg);
        estadoLabel.setStyle(erro
                ? "-fx-background-color: #f8d7da; -fx-text-fill: #842029; -fx-padding: 8; -fx-background-radius: 6;"
                : "-fx-background-color: #d1e7dd; -fx-text-fill: #0f5132; -fx-padding: 8; -fx-background-radius: 6;");
        estadoLabel.setVisible(true);
        estadoLabel.setManaged(true);
    }

    private void esconderEstado() {
        estadoLabel.setText("");
        estadoLabel.setVisible(false);
        estadoLabel.setManaged(false);
    }

    private static String safe(String v) {
        return v == null || v.isBlank() ? "—" : v;
    }

    private static String escape(String v) {
        return v.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}