package com.gestaohospitalar.desktop.view;

import com.gestaohospitalar.desktop.service.ClinicoApiService;
import com.gestaohospitalar.desktop.service.ClinicoApiService.PedidoRenovacao;
import java.util.ArrayList;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class RenovacoesView {

    private final ClinicoApiService apiService;
    private final VBox root = new VBox(12);
    private final ListView<PedidoRenovacao> listaPedidos = new ListView<>();
    private final TextField txtMotivoRecusa = new TextField();
    private final Label lblEstado = new Label();
    private boolean modoLocal = false;
    private final List<PedidoRenovacao> pedidosLocais = new ArrayList<>();

    public RenovacoesView(ClinicoApiService apiService) {
        this.apiService = apiService;
        root.setPadding(new Insets(18));

        Label titulo = new Label("Pedidos de Renovação de Receituário");
        titulo.getStyleClass().add("page-title");

        listaPedidos.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(PedidoRenovacao item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText("#" + item.id() + " • " + item.pacienteNome() + " — " + item.medicamento()
                            + " (" + item.posologia() + ") [" + item.estado() + "]");
                }
            }
        });

        txtMotivoRecusa.setPromptText("Motivo obrigatório em caso de recusa...");
        txtMotivoRecusa.setPrefWidth(360);

        Button btnAprovar = new Button("Aprovar renovação");
        btnAprovar.getStyleClass().add("btn-primary");
        btnAprovar.setOnAction(e -> decidir(true));

        Button btnRecusar = new Button("Recusar renovação");
        btnRecusar.getStyleClass().add("btn-secondary");
        btnRecusar.setOnAction(e -> decidir(false));

        root.getChildren().addAll(
                titulo,
                listaPedidos,
                new HBox(10, txtMotivoRecusa, btnAprovar, btnRecusar),
                lblEstado
        );
    }

    public Parent getRoot() {
        return root;
    }

    public void carregar() {
        lblEstado.setText("");
        try {
            List<PedidoRenovacao> remotos = apiService.listarRenovacoesPendentes();
            modoLocal = false;
            listaPedidos.setItems(FXCollections.observableArrayList(remotos));
        } catch (Exception ex) {
            modoLocal = true;
            if (pedidosLocais.isEmpty()) {
                pedidosLocais.add(new PedidoRenovacao(101L, 1L, "Utente Exemplo", "Atorvastatina 20mg", "1 comp. à noite", "PENDENTE", "Medicação crónica"));
            }
            listaPedidos.setItems(FXCollections.observableArrayList(pedidosLocais));
            lblEstado.setText("A operar em modo de sessão local (endpoint /prescriptions/renovacoes indisponível no backend).");
        }
    }

    private void decidir(boolean aprovar) {
        PedidoRenovacao sel = listaPedidos.getSelectionModel().getSelectedItem();
        if (sel == null) {
            lblEstado.setText("Selecione um pedido de renovação.");
            return;
        }
        String motivo = txtMotivoRecusa.getText() != null ? txtMotivoRecusa.getText().trim() : "";
        if (!aprovar && motivo.isBlank()) {
            lblEstado.setText("Indique o motivo obrigatório para recusar a renovação.");
            return;
        }

        if (modoLocal) {
            pedidosLocais.remove(sel);
            listaPedidos.setItems(FXCollections.observableArrayList(pedidosLocais));
            txtMotivoRecusa.clear();
            lblEstado.setText(aprovar ? "Renovação #" + sel.id() + " aprovada na sessão." : "Renovação #" + sel.id() + " recusada: " + motivo);
            return;
        }

        try {
            apiService.decidirRenovacao(sel.id(), aprovar, motivo);
            txtMotivoRecusa.clear();
            carregar();
            lblEstado.setText(aprovar ? "Renovação aprovada." : "Renovação recusada.");
        } catch (Exception ex) {
            lblEstado.setText("Erro ao processar renovação: " + ex.getMessage());
        }
    }
}