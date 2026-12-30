package com.gestaohospitalar.desktop.view;

import com.gestaohospitalar.desktop.service.ClinicoApiService;
import com.gestaohospitalar.desktop.service.ClinicoApiService.BlocoHorario;
import com.gestaohospitalar.desktop.service.ClinicoApiService.ConflitoVagaException;
import com.gestaohospitalar.desktop.service.ClinicoApiService.PedidoRenovacao;
import com.gestaohospitalar.desktop.session.SessionManager;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class RenovacoesHorariosView {

    private final ClinicoApiService apiService;
    private final Runnable onLogout;

    private final BorderPane root;
    private final Label estadoLabel;

    private final ListView<PedidoRenovacao> listaRenovacoes;
    private final Label detalheRenovacao;
    private final TextArea motivoRecusaArea;

    private final TableView<BlocoHorario> tabelaHorarios;
    private final ComboBox<String> diaSemanaCombo;
    private final TextField inicioField;
    private final TextField fimField;
    private final TextField duracaoField;

    public RenovacoesHorariosView(ClinicoApiService apiService, Runnable onLogout) {
        this.apiService = apiService;
        this.onLogout = onLogout;
        this.root = new BorderPane();
        this.root.setPadding(new Insets(18));

        Label titulo = new Label("Módulo Médico — Renovações e Horário");
        titulo.getStyleClass().add("page-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnSair = new Button("Terminar sessão");
        btnSair.getStyleClass().add("btn-secondary");
        btnSair.setOnAction(e -> {
            if (this.onLogout != null) this.onLogout.run();
        });

        HBox topo = new HBox(10, titulo, spacer, btnSair);
        topo.setAlignment(Pos.CENTER_LEFT);
        topo.setPadding(new Insets(0, 0, 12, 0));

        this.estadoLabel = new Label();
        this.estadoLabel.setWrapText(true);
        this.estadoLabel.setVisible(false);
        this.estadoLabel.setManaged(false);

        this.listaRenovacoes = new ListView<>();
        this.detalheRenovacao = new Label("Selecione um pedido de renovação.");
        this.detalheRenovacao.setWrapText(true);
        this.motivoRecusaArea = new TextArea();
        this.motivoRecusaArea.setPromptText("Motivo da recusa (obrigatório para recusar)...");
        this.motivoRecusaArea.setPrefRowCount(3);

        this.tabelaHorarios = new TableView<>();
        this.diaSemanaCombo = new ComboBox<>(FXCollections.observableArrayList(
                "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY"
        ));
        this.diaSemanaCombo.setValue("MONDAY");
        this.inicioField = new TextField("09:00");
        this.fimField = new TextField("12:00");
        this.duracaoField = new TextField("30");

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getTabs().addAll(criarTabRenovacoes(), criarTabHorarios());

        VBox centro = new VBox(10, estadoLabel, tabs);
        VBox.setVgrow(tabs, Priority.ALWAYS);

        this.root.setTop(topo);
        this.root.setCenter(centro);
    }

    private Tab criarTabRenovacoes() {
        Button btnAtualizar = new Button("Atualizar");
        btnAtualizar.getStyleClass().add("btn-primary");
        btnAtualizar.setOnAction(e -> carregarRenovacoes());

        listaRenovacoes.getSelectionModel().selectedItemProperty().addListener((obs, oldV, sel) -> {
            if (sel == null) {
                detalheRenovacao.setText("Selecione um pedido de renovação.");
                return;
            }
            detalheRenovacao.setText(String.format(
                    "Paciente: %s (#%s)%nMedicamento: %s%nPosologia: %s%nResumo clínico: %s",
                    safe(sel.pacienteNome()), sel.pacienteId(), safe(sel.medicamento()),
                    safe(sel.posologia()), safe(sel.resumoClinico())
            ));
        });

        Button btnAprovar = new Button("Aprovar e emitir");
        btnAprovar.getStyleClass().add("btn-primary");
        btnAprovar.setOnAction(e -> decidir(true));

        Button btnRecusar = new Button("Recusar");
        btnRecusar.getStyleClass().add("btn-secondary");
        btnRecusar.setOnAction(e -> decidir(false));

        VBox detalheBox = new VBox(10, detalheRenovacao, motivoRecusaArea, new HBox(10, btnAprovar, btnRecusar));
        detalheBox.setPrefWidth(360);
        detalheBox.getStyleClass().add("card");
        detalheBox.setPadding(new Insets(12));

        HBox split = new HBox(12, listaRenovacoes, detalheBox);
        HBox.setHgrow(listaRenovacoes, Priority.ALWAYS);

        VBox box = new VBox(10, btnAtualizar, split);
        box.setPadding(new Insets(12));
        VBox.setVgrow(split, Priority.ALWAYS);
        return new Tab("Pedidos de renovação", box);
    }

    private Tab criarTabHorarios() {
        TableColumn<BlocoHorario, String> colDia = new TableColumn<>("Dia");
        colDia.setCellValueFactory(d -> new SimpleStringProperty(safe(d.getValue().diaSemana())));
        colDia.setPrefWidth(140);

        TableColumn<BlocoHorario, String> colInicio = new TableColumn<>("Início");
        colInicio.setCellValueFactory(d -> new SimpleStringProperty(safe(d.getValue().inicio())));
        colInicio.setPrefWidth(100);

        TableColumn<BlocoHorario, String> colFim = new TableColumn<>("Fim");
        colFim.setCellValueFactory(d -> new SimpleStringProperty(safe(d.getValue().fim())));
        colFim.setPrefWidth(100);

        TableColumn<BlocoHorario, String> colDur = new TableColumn<>("Duração (min)");
        colDur.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().duracaoMinutos())));
        colDur.setPrefWidth(130);

        tabelaHorarios.getColumns().clear();
        tabelaHorarios.getColumns().add(colDia);
        tabelaHorarios.getColumns().add(colInicio);
        tabelaHorarios.getColumns().add(colFim);
        tabelaHorarios.getColumns().add(colDur);

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.add(new Label("Dia:"), 0, 0);
        form.add(diaSemanaCombo, 1, 0);
        form.add(new Label("Início:"), 2, 0);
        form.add(inicioField, 3, 0);
        form.add(new Label("Fim:"), 0, 1);
        form.add(fimField, 1, 1);
        form.add(new Label("Duração:"), 2, 1);
        form.add(duracaoField, 3, 1);

        Button btnGuardar = new Button("Guardar e gerar vagas");
        btnGuardar.getStyleClass().add("btn-primary");
        btnGuardar.setOnAction(e -> guardarHorario());

        VBox box = new VBox(12, tabelaHorarios, form, btnGuardar);
        box.setPadding(new Insets(12));
        VBox.setVgrow(tabelaHorarios, Priority.ALWAYS);
        return new Tab("Horário de trabalho", box);
    }

    public Parent getRoot() {
        return root;
    }

    public void carregarTudo() {
        carregarRenovacoes();
        carregarHorarios();
    }

    private void carregarRenovacoes() {
        try {
            List<PedidoRenovacao> itens = apiService.listarRenovacoesPendentes();
            listaRenovacoes.setItems(FXCollections.observableArrayList(itens));
            esconderEstado();
        } catch (ClinicoApiService.SessaoExpiradaException ex) {
            FeedbackDialogs.mostrarSessaoTerminada();
            if (onLogout != null) onLogout.run();
        } catch (ClinicoApiService.AcessoNegadoException ex) {
            FeedbackDialogs.mostrarAcessoNegado(ex.getMessage());
        } catch (Exception ex) {
            mostrarEstado("Não foi possível carregar renovações: " + ex.getMessage(), true);
        }
    }

    private void decidir(boolean aprovar) {
        PedidoRenovacao sel = listaRenovacoes.getSelectionModel().getSelectedItem();
        if (sel == null || sel.id() == null) {
            mostrarEstado("Selecione um pedido de renovação.", true);
            return;
        }
        String motivo = motivoRecusaArea.getText();
        if (!aprovar && (motivo == null || motivo.isBlank())) {
            mostrarEstado("Indique um motivo obrigatório para recusar a renovação.", true);
            return;
        }
        try {
            apiService.decidirRenovacao(sel.id(), aprovar, motivo);
            motivoRecusaArea.clear();
            carregarRenovacoes();
            mostrarEstado(aprovar ? "Renovação aprovada e emitida." : "Renovação recusada.", false);
        } catch (ClinicoApiService.SessaoExpiradaException ex) {
            FeedbackDialogs.mostrarSessaoTerminada();
            if (onLogout != null) onLogout.run();
        } catch (ClinicoApiService.AcessoNegadoException ex) {
            FeedbackDialogs.mostrarAcessoNegado(ex.getMessage());
        } catch (Exception ex) {
            mostrarEstado("Erro ao decidir renovação: " + ex.getMessage(), true);
        }
    }

    private void carregarHorarios() {
        Long medicoId = SessionManager.getInstance().getUserId();
        if (medicoId == null) return;
        try {
            tabelaHorarios.setItems(FXCollections.observableArrayList(apiService.listarHorarios(medicoId)));
        } catch (Exception ex) {
            mostrarEstado("Não foi possível carregar horários: " + ex.getMessage(), true);
        }
    }

    private void guardarHorario() {
        Long medicoId = SessionManager.getInstance().getUserId();
        if (medicoId == null) {
            mostrarEstado("Sessão sem ID de médico.", true);
            return;
        }
        String dur = duracaoField.getText().trim().isEmpty() ? "30" : duracaoField.getText().trim();
        String payload = String.format(
                "{\"diaSemana\":\"%s\",\"inicio\":\"%s\",\"fim\":\"%s\",\"duracaoMinutos\":%s}",
                diaSemanaCombo.getValue(), inicioField.getText().trim(), fimField.getText().trim(), dur
        );
        try {
            apiService.guardarEGerarVagas(medicoId, payload);
            carregarHorarios();
            mostrarEstado("Horário guardado e vagas geradas.", false);
        } catch (ConflitoVagaException ex) {
            FeedbackDialogs.mostrarConflitoVaga();
        } catch (ClinicoApiService.AcessoNegadoException ex) {
            FeedbackDialogs.mostrarAcessoNegado(ex.getMessage());
        } catch (ClinicoApiService.SessaoExpiradaException ex) {
            FeedbackDialogs.mostrarSessaoTerminada();
            if (onLogout != null) onLogout.run();
        } catch (Exception ex) {
            mostrarEstado("Erro ao guardar horário: " + ex.getMessage(), true);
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
}