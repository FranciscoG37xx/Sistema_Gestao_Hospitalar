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
        this.utilizadorLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        Label badgeLeitura = new Label("Apenas leitura");
        badgeLeitura.setStyle(
                "-fx-background-color: #e9ecef; -fx-text-fill: #495057; -fx-padding: 4 8; -fx-background-radius: 4;"
        );

        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);

        this.atualizarButton = new Button("Atualizar");
        this.atualizarButton.setOnAction(e -> carregar());

        Button sairButton = new Button("Terminar sessão");
        sairButton.setOnAction(e -> controller.logout());

        HBox topo = new HBox(10, utilizadorLabel, badgeLeitura, espaco, atualizarButton, sairButton);
        topo.setAlignment(Pos.CENTER_LEFT);
        topo.setPadding(new Insets(0, 0, 12, 0));

        this.avisoLabel = new Label();
        this.avisoLabel.setWrapText(true);
        this.avisoLabel.setVisible(false);
        this.avisoLabel.setManaged(false);

        this.tabelaPacientes = new TableView<>();
        this.tabelaPacientes.setEditable(false);
        this.tabelaPacientes.setPlaceholder(new Label("Sem pacientes atribuídos para consulta."));

        TableColumn<PacienteAtribuido, String> colNome = new TableColumn<>("Paciente");
        colNome.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().nome()));
        colNome.setPrefWidth(180);

        TableColumn<PacienteAtribuido, String> colUtente = new TableColumn<>("Nº Utente");
        colUtente.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().numeroUtente()));
        colUtente.setPrefWidth(130);

        TableColumn<PacienteAtribuido, String> colEstado = new TableColumn<>("Estado Clínico");
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().estadoClinico()));
        colEstado.setPrefWidth(150);

        TableColumn<PacienteAtribuido, String> colQuarto = new TableColumn<>("Localização / Cama");
        colQuarto.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().quarto()));
        colQuarto.setPrefWidth(180);

        this.tabelaPacientes.getColumns().add(colNome);
        this.tabelaPacientes.getColumns().add(colUtente);
        this.tabelaPacientes.getColumns().add(colEstado);
        this.tabelaPacientes.getColumns().add(colQuarto);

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
        tabelaPacientes.setItems(FXCollections.observableArrayList(pacientes));
    }

    private void mostrarAcessoNegado(String mensagem) {
        tabelaPacientes.getItems().clear();
        avisoLabel.setText(mensagem);
        avisoLabel.setStyle(
                "-fx-background-color: #f8d7da; -fx-text-fill: #842029; -fx-font-weight: bold; -fx-padding: 10; -fx-background-radius: 6;"
        );
        avisoLabel.setVisible(true);
        avisoLabel.setManaged(true);
    }

    private void mostrarErro(String mensagem) {
        avisoLabel.setText(mensagem);
        avisoLabel.setStyle(
                "-fx-background-color: #fff3cd; -fx-text-fill: #664d03; -fx-padding: 10; -fx-background-radius: 6;"
        );
        avisoLabel.setVisible(true);
        avisoLabel.setManaged(true);
    }

    private void esconderAviso() {
        avisoLabel.setText("");
        avisoLabel.setVisible(false);
        avisoLabel.setManaged(false);
    }
}