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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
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

    public PacientesEnfermeiroView(PacientesEnfermeiroController controller) {
        this.controller = controller;
        this.root = new BorderPane();
        this.root.setPadding(new Insets(20));

        this.utilizadorLabel = new Label();
        this.utilizadorLabel.getStyleClass().add("page-title");

        Label badgeLeitura = new Label("Apenas leitura");
        badgeLeitura.getStyleClass().add("badge-warn");

        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);

        this.atualizarButton = new Button("Atualizar");
        this.atualizarButton.getStyleClass().add("btn-primary");
        this.atualizarButton.setOnAction(e -> carregar());

        Button sairButton = new Button("Terminar sessão");
        sairButton.getStyleClass().add("btn-secondary");
        sairButton.setOnAction(e -> controller.logout());

        HBox topo = new HBox(10, utilizadorLabel, badgeLeitura, espaco, atualizarButton, sairButton);
        topo.setAlignment(Pos.CENTER_LEFT);
        topo.setPadding(new Insets(0, 0, 12, 0));

        this.avisoLabel = new Label();
        this.avisoLabel.setWrapText(true);
        alternarVisibilidade(this.avisoLabel, false);

        this.tabelaPacientes = new TableView<>();
        this.tabelaPacientes.setEditable(false);
        this.tabelaPacientes.setPlaceholder(new Label("Sem pacientes atribuídos para consulta."));
        this.tabelaPacientes.getStyleClass().add("card");

        TableColumn<PacienteAtribuido, String> colNome = new TableColumn<>("Paciente");
        colNome.setCellValueFactory(data -> new SimpleStringProperty(valorSeguro(data.getValue().nome())));
        colNome.setPrefWidth(180);

        TableColumn<PacienteAtribuido, String> colUtente = new TableColumn<>("Nº Utente");
        colUtente.setCellValueFactory(data -> new SimpleStringProperty(valorSeguro(data.getValue().numeroUtente())));
        colUtente.setPrefWidth(130);

        TableColumn<PacienteAtribuido, String> colEstado = new TableColumn<>("Estado Clínico");
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(valorSeguro(data.getValue().estadoClinico())));
        colEstado.setPrefWidth(150);

        TableColumn<PacienteAtribuido, String> colQuarto = new TableColumn<>("Localização / Cama");
        colQuarto.setCellValueFactory(data -> new SimpleStringProperty(valorSeguro(data.getValue().quarto())));
        colQuarto.setPrefWidth(180);

        tabelaPacientes.getColumns().add(colNome);
        tabelaPacientes.getColumns().add(colUtente);
        tabelaPacientes.getColumns().add(colEstado);
        tabelaPacientes.getColumns().add(colQuarto);

        VBox centro = new VBox(10, avisoLabel, tabelaPacientes);
        VBox.setVgrow(tabelaPacientes, Priority.ALWAYS);

        this.root.setTop(topo);
        this.root.setCenter(centro);
    }

    public Parent getRoot() {
        return root;
    }

    public void carregar() {
        String nome = SessionManager.getInstance().getUtilizadorNome();
        String perfil = SessionManager.getInstance().getPerfil();
        utilizadorLabel.setText("Pacientes Atribuídos — " + (nome != null ? nome : "Utilizador")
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
        tabelaPacientes.getItems().clear();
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