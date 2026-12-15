package com.gestaohospitalar.desktop.view;

import com.gestaohospitalar.desktop.controller.PacientesEnfermeiroController;
import com.gestaohospitalar.desktop.service.ClinicoApiService.PacienteAtribuido;
import com.gestaohospitalar.desktop.session.SessionManager;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class PacientesEnfermeiroView {

    private final BorderPane root;
    private final PacientesEnfermeiroController controller;
    private final Label utilizadorLabel;
    private final Label avisoLabel;
    private final TableView<PacienteAtribuido> tabelaPacientes;
    private final Button atualizarButton;
    private final Label pacienteSelecionadoLabel;
    private final ListView<String> listaNotasView;
    private final TextField medicoIdField;
    private final TextArea novaNotaArea;
    private final Button guardarNotaButton;

    private PacienteAtribuido pacienteAtual;

    public PacientesEnfermeiroView(PacientesEnfermeiroController controller) {
        this.controller = controller;
        this.root = new BorderPane();
        this.root.setPadding(new Insets(20));

        this.utilizadorLabel = new Label();
        this.utilizadorLabel.getStyleClass().add("page-title");

        Label badgeClinico = new Label("Módulo Clínico");
        badgeClinico.getStyleClass().add("badge-warn");

        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);

        this.atualizarButton = new Button("Atualizar");
        this.atualizarButton.getStyleClass().add("btn-primary");
        this.atualizarButton.setOnAction(e -> carregar());

        Button sairButton = new Button("Terminar sessão");
        sairButton.getStyleClass().add("btn-secondary");
        sairButton.setOnAction(e -> controller.logout());

        HBox topo = new HBox(10, utilizadorLabel, badgeClinico, espaco, atualizarButton, sairButton);
        topo.setAlignment(Pos.CENTER_LEFT);
        topo.setPadding(new Insets(0, 0, 12, 0));

        this.avisoLabel = new Label();
        this.avisoLabel.setWrapText(true);
        alternarVisibilidade(this.avisoLabel, false);

        this.tabelaPacientes = new TableView<>();
        this.tabelaPacientes.setEditable(false);
        this.tabelaPacientes.setPlaceholder(new Label("Sem pacientes disponíveis."));
        this.tabelaPacientes.getStyleClass().add("card");

        TableColumn<PacienteAtribuido, String> colNome = new TableColumn<>("Paciente");
        colNome.setCellValueFactory(data -> new SimpleStringProperty(valorSeguro(data.getValue().nome())));
        colNome.setPrefWidth(180);

        TableColumn<PacienteAtribuido, String> colUtente = new TableColumn<>("Nº Utente");
        colUtente.setCellValueFactory(data -> new SimpleStringProperty(valorSeguro(data.getValue().numeroUtente())));
        colUtente.setPrefWidth(130);

        TableColumn<PacienteAtribuido, String> colEstado = new TableColumn<>("Processo");
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(valorSeguro(data.getValue().estadoClinico())));
        colEstado.setPrefWidth(150);

        TableColumn<PacienteAtribuido, String> colRegisto = new TableColumn<>("Identificação");
        colRegisto.setCellValueFactory(data -> new SimpleStringProperty(valorSeguro(data.getValue().quarto())));
        colRegisto.setPrefWidth(150);

        tabelaPacientes.getColumns().add(colNome);
        tabelaPacientes.getColumns().add(colUtente);
        tabelaPacientes.getColumns().add(colEstado);
        tabelaPacientes.getColumns().add(colRegisto);

        tabelaPacientes.getSelectionModel().selectedItemProperty().addListener((obs, antigo, selecionado) -> {
            this.pacienteAtual = selecionado;
            selecionarPaciente(selecionado);
        });

        VBox painelEsquerdo = new VBox(10, avisoLabel, tabelaPacientes);
        VBox.setVgrow(tabelaPacientes, Priority.ALWAYS);

        this.pacienteSelecionadoLabel = new Label("Selecione um paciente para ver o registo clínico");
        this.pacienteSelecionadoLabel.setStyle("-fx-font-weight: bold;");

        this.listaNotasView = new ListView<>();
        this.listaNotasView.setPlaceholder(new Label("Sem notas clínicas registadas."));
        VBox.setVgrow(listaNotasView, Priority.ALWAYS);

        this.medicoIdField = new TextField("3");
        this.medicoIdField.setPromptText("ID Clínico (ex.: 3)");
        this.medicoIdField.setPrefWidth(110);

        this.novaNotaArea = new TextArea();
        this.novaNotaArea.setPromptText("Escreva uma nova nota clínica...");
        this.novaNotaArea.setPrefRowCount(3);
        this.novaNotaArea.setWrapText(true);

        this.guardarNotaButton = new Button("Guardar nota");
        this.guardarNotaButton.getStyleClass().add("btn-primary");
        this.guardarNotaButton.setDisable(true);
        this.guardarNotaButton.setOnAction(e -> submeterNota());

        HBox linhaClinico = new HBox(8, new Label("ID Clínico:"), medicoIdField, guardarNotaButton);
        linhaClinico.setAlignment(Pos.CENTER_LEFT);

        VBox painelDireito = new VBox(10, pacienteSelecionadoLabel, listaNotasView, linhaClinico, novaNotaArea);
        painelDireito.setPrefWidth(360);
        painelDireito.getStyleClass().add("card");
        painelDireito.setPadding(new Insets(14));

        HBox centro = new HBox(14, painelEsquerdo, painelDireito);
        HBox.setHgrow(painelEsquerdo, Priority.ALWAYS);

        this.root.setTop(topo);
        this.root.setCenter(centro);
    }

    public Parent getRoot() {
        return root;
    }

    public void carregar() {
        String nome = SessionManager.getInstance().getUtilizadorNome();
        String perfil = SessionManager.getInstance().getPerfil();
        utilizadorLabel.setText("Processos Clínicos — " + (nome != null ? nome : "Utilizador")
                + (perfil != null ? " (" + perfil + ")" : ""));

        esconderAviso();

        controller.carregarPacientes(
                () -> atualizarButton.setDisable(true),
                () -> atualizarButton.setDisable(false),
                this::preencherTabela,
                this::mostrarAcessoNegado,
                this::mostrarErro
        );
    }

    private void selecionarPaciente(PacienteAtribuido paciente) {
        if (paciente == null || paciente.id() == null) {
            pacienteSelecionadoLabel.setText("Selecione um paciente para ver o registo clínico");
            listaNotasView.getItems().clear();
            guardarNotaButton.setDisable(true);
            return;
        }

        pacienteSelecionadoLabel.setText("Registo Clínico — " + valorSeguro(paciente.nome()) + " (#" + paciente.id() + ")");
        guardarNotaButton.setDisable(false);

        controller.carregarNotasPaciente(
                paciente.id(),
                null,
                null,
                notas -> {
                    List<String> linhas = notas.stream()
                            .map(n -> {
                                String cabecalho = (n.dataHora() != null && !n.dataHora().isBlank())
                                        ? "[" + n.dataHora() + "] "
                                        : "";
                                String autor = (n.autor() != null && !n.autor().isBlank())
                                        ? " (" + n.autor() + ")"
                                        : "";
                                return cabecalho + valorSeguro(n.texto()) + autor;
                            })
                            .toList();
                    listaNotasView.setItems(FXCollections.observableArrayList(linhas));
                },
                this::mostrarErro
        );
    }

    private void submeterNota() {
        if (pacienteAtual == null || pacienteAtual.id() == null) {
            mostrarErro("Selecione primeiro um paciente.");
            return;
        }

        Long medicoId;
        try {
            medicoId = Long.parseLong(medicoIdField.getText().trim());
        } catch (NumberFormatException ex) {
            mostrarErro("O ID clínico tem de ser um número válido (ex.: 3 ou 4).");
            return;
        }

        String textoNota = novaNotaArea.getText();
        esconderAviso();

        controller.criarNotaClinica(
                medicoId,
                pacienteAtual.id(),
                textoNota,
                () -> guardarNotaButton.setDisable(true),
                () -> guardarNotaButton.setDisable(false),
                criada -> {
                    novaNotaArea.clear();
                    selecionarPaciente(pacienteAtual);
                },
                this::mostrarErro
        );
    }

    private void preencherTabela(List<PacienteAtribuido> pacientes) {
        tabelaPacientes.setItems(FXCollections.observableArrayList(pacientes != null ? pacientes : List.of()));
    }

    private void mostrarAcessoNegado(String mensagem) {
        tabelaPacientes.getItems().clear();
        avisoLabel.setText(mensagem);
        avisoLabel.getStyleClass().removeAll("alert-restricted");
        avisoLabel.setStyle("-fx-background-color: #f8d7da; -fx-text-fill: #842029; -fx-font-weight: bold; -fx-padding: 10; -fx-background-radius: 6;");
        alternarVisibilidade(avisoLabel, true);
    }

    private void mostrarErro(String mensagem) {
        avisoLabel.setText(mensagem);
        avisoLabel.setStyle("");
        avisoLabel.getStyleClass().removeAll("alert-restricted");
        avisoLabel.getStyleClass().add("alert-restricted");
        alternarVisibilidade(avisoLabel, true);
    }

    private void esconderAviso() {
        avisoLabel.setText("");
        avisoLabel.setStyle("");
        avisoLabel.getStyleClass().removeAll("alert-restricted");
        alternarVisibilidade(avisoLabel, false);
    }

    private void alternarVisibilidade(Label label, boolean visivel) {
        label.setVisible(visivel);
        label.setManaged(visivel);
    }

    private static String valorSeguro(String valor) {
        return valor != null ? valor : "—";
    }
}