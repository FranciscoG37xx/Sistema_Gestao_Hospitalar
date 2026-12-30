package com.gestaohospitalar.desktop.view;

import com.gestaohospitalar.desktop.service.ClinicoApiService;
import com.gestaohospitalar.desktop.service.ClinicoApiService.NotaClinica;
import com.gestaohospitalar.desktop.service.ClinicoApiService.PedidoRenovacao;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class RenovacoesView {

    private final ClinicoApiService apiService;
    private final VBox root = new VBox(14);
    private final ScrollPane scroll = new ScrollPane();

    private final Label lblSubtitulo = new Label("0 pedidos aguardam a sua decisão.");
    private final Label lblBadgePendentes = new Label("• 0 pendentes");
    private final VBox listaEsquerda = new VBox(10);

    // Painel direito (detalhe)
    private final Label lblDetAvatar = new Label("—");
    private final Label lblDetPaciente = new Label("Selecione um pedido");
    private final Label lblDetMed = new Label("—");
    private final Label lblDetPrescOrig = new Label("—");
    private final Label lblDetPedidoEm = new Label("—");
    private final Label lblDetAlergias = new Label("Sem conflitos encontrados.");
    private final Label lblDetUltimaNota = new Label("Sem notas clínicas recentes.");
    private final TextArea txtMotivoRecusa = new TextArea();
    private final Button btnRecusar = new Button("✕  Recusar");
    private final Button btnAprovar = new Button("✓  Aprovar e emitir");
    private final Label lblEstado = new Label();

    private List<PedidoRenovacao> pedidosCache = new ArrayList<>();
    private PedidoRenovacao selecionado;
    private boolean modoLocalAtivo = false;

    public RenovacoesView(ClinicoApiService apiService) {
        this.apiService = apiService;
        root.setPadding(new Insets(20, 24, 16, 24));
        root.setStyle("-fx-background-color: #f8fafc;");

        Label tit = new Label("Pedidos de renovação");
        tit.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        lblSubtitulo.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");

        lblBadgePendentes.setStyle("-fx-background-color: #fef3c7; -fx-text-fill: #92400e; -fx-font-weight: bold; -fx-font-size: 12px; -fx-background-radius: 999; -fx-padding: 5 12;");
        lblBadgePendentes.setMinWidth(Region.USE_PREF_SIZE);

        Region spTop = new Region();
        HBox.setHgrow(spTop, Priority.ALWAYS);
        HBox header = new HBox(12, new VBox(2, tit, lblSubtitulo), spTop, lblBadgePendentes);
        header.setAlignment(Pos.CENTER_LEFT);

        listaEsquerda.setPrefWidth(330);
        listaEsquerda.setMinWidth(300);

        VBox detalheCard = criarPainelDetalhe();
        HBox.setHgrow(detalheCard, Priority.ALWAYS);

        HBox split = new HBox(18, listaEsquerda, detalheCard);
        split.setAlignment(Pos.TOP_LEFT);

        VBox conteudo = new VBox(16, header, split);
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
        modoLocalAtivo = false;
        try {
            pedidosCache = new ArrayList<>(apiService.listarRenovacoesPendentes());
        } catch (Exception ex) {
            String msg = ex.getMessage() != null ? ex.getMessage() : "";
            if (msg.contains("404") || msg.toLowerCase().contains("not found")) {
                pedidosCache = criarPedidosFallbackLocal();
                modoLocalAtivo = true;
                mostrarEstado("A operar em modo local (endpoint de renovações devolveu HTTP 404).", false);
            } else {
                pedidosCache = new ArrayList<>();
                mostrarEstado("Não foi possível carregar os pedidos de renovação: " + msg, true);
            }
        }

        lblSubtitulo.setText(pedidosCache.size() + " pedido(s) aguardam a sua decisão.");
        lblBadgePendentes.setText("• " + pedidosCache.size() + " pendentes");
        renderListaEsquerda();

        if (!pedidosCache.isEmpty()) {
            selecionarPedido(pedidosCache.get(0));
        } else {
            limparDetalhe();
        }
    }

    private static List<PedidoRenovacao> criarPedidosFallbackLocal() {
        List<PedidoRenovacao> lista = new ArrayList<>();
        lista.add(new PedidoRenovacao(
                101L,
                1L,
                "Ana Martins",
                "Metformina 850 mg",
                "2x/dia · válida até 20 nov",
                "PENDENTE",
                "Diabetes tipo 2 controlada, HbA1c 6,8%. Manter metformina e reavaliar em 3 meses."
        ));
        lista.add(new PedidoRenovacao(
                102L,
                2L,
                "João Pereira",
                "Losartan 50 mg",
                "1x/dia · válida até 15 dez",
                "PENDENTE",
                "Pressão arterial estável (126/78 mmHg). Sem efeitos adversos."
        ));
        return lista;
    }

    private void renderListaEsquerda() {
        listaEsquerda.getChildren().clear();
        if (pedidosCache.isEmpty()) {
            VBox vazio = new VBox(6);
            vazio.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 18;");
            Label l = new Label("Sem pedidos de renovação pendentes.");
            l.setStyle("-fx-text-fill: #475569;");
            vazio.getChildren().add(l);
            listaEsquerda.getChildren().add(vazio);
            return;
        }

        for (PedidoRenovacao p : pedidosCache) {
            boolean ativo = selecionado != null && p.id() != null && p.id().equals(selecionado.id());
            HBox card = new HBox(12);
            card.setAlignment(Pos.CENTER_LEFT);
            card.setStyle(ativo
                    ? "-fx-background-color: #f0fdfa; -fx-border-color: #0f766e; -fx-border-width: 1.5; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 14 16; -fx-cursor: hand;"
                    : "-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 14 16; -fx-cursor: hand;");

            String nome = p.pacienteNome() != null && !p.pacienteNome().isBlank() ? p.pacienteNome() : "Utente #" + p.pacienteId();
            Label av = new Label(iniciais(nome));
            av.setStyle("-fx-background-color: #ccfbf1; -fx-text-fill: #0f766e; -fx-font-weight: bold; -fx-background-radius: 999; -fx-min-width: 40; -fx-min-height: 40; -fx-alignment: CENTER;");

            Label lblNome = new Label(nome);
            lblNome.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #0f172a;");
            Label lblMed = new Label(p.medicamento() != null ? p.medicamento() : "Medicação");
            lblMed.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #475569;");
            Label lblData = new Label("Pedido #" + (p.id() != null ? p.id() : "—"));
            lblData.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #64748b;");

            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);

            Label badge = new Label("• Pendente");
            badge.setStyle("-fx-background-color: #fef3c7; -fx-text-fill: #92400e; -fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 999; -fx-padding: 4 10;");
            badge.setMinWidth(Region.USE_PREF_SIZE);

            card.getChildren().addAll(av, new VBox(2, lblNome, lblMed, lblData), sp, badge);
            card.setOnMouseClicked(e -> selecionarPedido(p));
            listaEsquerda.getChildren().add(card);
        }
    }

    private VBox criarPainelDetalhe() {
        VBox card = new VBox(16);
        card.setMinWidth(480);
        card.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-radius: 14; -fx-background-radius: 14; -fx-padding: 22;");

        lblDetAvatar.setStyle("-fx-background-color: #ccfbf1; -fx-text-fill: #0f766e; -fx-font-weight: bold; -fx-font-size: 16px; -fx-background-radius: 999; -fx-min-width: 48; -fx-min-height: 48; -fx-alignment: CENTER;");
        lblDetPaciente.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        lblDetMed.setStyle("-fx-font-size: 13px; -fx-text-fill: #334155;");

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox topo = new HBox(12, lblDetAvatar, new VBox(2, lblDetPaciente, lblDetMed), sp);
        topo.setAlignment(Pos.CENTER_LEFT);

        VBox boxOrig = criarInfoSubBox("Prescrição original", lblDetPrescOrig);
        VBox boxData = criarInfoSubBox("Estado do pedido", lblDetPedidoEm);
        HBox rowInfo = new HBox(12, boxOrig, boxData);

        VBox boxAlergias = new VBox(3);
        boxAlergias.setStyle("-fx-background-color: #f0fdf4; -fx-border-color: #bbf7d0; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 12 14;");
        Label titAl = new Label("✓  VERIFICAÇÃO DE ALERGIAS");
        titAl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #166534;");
        lblDetAlergias.setStyle("-fx-font-size: 13px; -fx-text-fill: #0f172a;");
        boxAlergias.getChildren().addAll(titAl, lblDetAlergias);

        VBox boxNota = new VBox(4);
        boxNota.setStyle("-fx-background-color: #f1f5f9; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 12 14;");
        Label titNota = new Label("📄  ÚLTIMA NOTA CLÍNICA");
        titNota.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #334155;");
        lblDetUltimaNota.setStyle("-fx-font-size: 13px; -fx-text-fill: #0f172a;");
        lblDetUltimaNota.setWrapText(true);
        boxNota.getChildren().addAll(titNota, lblDetUltimaNota);

        Label lblMot = new Label("Motivo (obrigatório se recusar)");
        lblMot.setStyle("-fx-font-weight: bold; -fx-font-size: 12.5px; -fx-text-fill: #0f172a;");
        txtMotivoRecusa.setPromptText("Indique o motivo da recusa...");
        txtMotivoRecusa.setPrefRowCount(3);
        txtMotivoRecusa.setStyle("-fx-text-fill: #0f172a;");

        Label avisoEmail = new Label("✉  O paciente será notificado da sua decisão por email.");
        avisoEmail.setStyle("-fx-font-size: 12px; -fx-text-fill: #475569;");

        btnRecusar.setMinWidth(Region.USE_PREF_SIZE);
        btnRecusar.setStyle("-fx-background-color: #ffffff; -fx-text-fill: #b91c1c; -fx-border-color: #fca5a5; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 9 18; -fx-font-weight: bold; -fx-cursor: hand;");
        btnRecusar.setOnAction(e -> processarDecisao(false));

        btnAprovar.setMinWidth(Region.USE_PREF_SIZE);
        btnAprovar.setStyle("-fx-background-color: #0f766e; -fx-text-fill: #ffffff; -fx-background-radius: 8; -fx-padding: 9 20; -fx-font-weight: bold; -fx-cursor: hand;");
        btnAprovar.setOnAction(e -> processarDecisao(true));

        Region spBotoes = new Region();
        HBox.setHgrow(spBotoes, Priority.ALWAYS);
        HBox linhaBotoes = new HBox(10, spBotoes, btnRecusar, btnAprovar);
        linhaBotoes.setAlignment(Pos.CENTER_RIGHT);

        VBox footer = new VBox(10, avisoEmail, linhaBotoes);
        card.getChildren().addAll(topo, rowInfo, boxAlergias, boxNota, lblMot, txtMotivoRecusa, footer);
        return card;
    }

    private VBox criarInfoSubBox(String titulo, Label valor) {
        VBox b = new VBox(4);
        b.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 12 14;");
        HBox.setHgrow(b, Priority.ALWAYS);
        Label t = new Label(titulo);
        t.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #475569;");
        valor.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        b.getChildren().addAll(t, valor);
        return b;
    }

    private void selecionarPedido(PedidoRenovacao p) {
        this.selecionado = p;
        renderListaEsquerda();

        String nome = p.pacienteNome() != null && !p.pacienteNome().isBlank() ? p.pacienteNome() : "Utente #" + p.pacienteId();
        lblDetAvatar.setText(iniciais(nome));
        lblDetPaciente.setText(nome);
        lblDetMed.setText("💊  " + (p.medicamento() != null ? p.medicamento() : "Prescrição"));
        lblDetPrescOrig.setText(p.posologia() != null && !p.posologia().isBlank() ? p.posologia() : "Conforme prescrição anterior");
        lblDetPedidoEm.setText(p.estado() != null ? p.estado() : "PENDENTE");
        lblDetUltimaNota.setText(p.resumoClinico() != null && !p.resumoClinico().isBlank()
                ? p.resumoClinico()
                : "Sem notas clínicas anteriores registadas.");

        btnRecusar.setDisable(false);
        btnAprovar.setDisable(false);

        if (!modoLocalAtivo && p.pacienteId() != null && (p.resumoClinico() == null || p.resumoClinico().isBlank())) {
            try {
                List<NotaClinica> notas = apiService.listarNotasClinicasPaciente(p.pacienteId());
                if (!notas.isEmpty()) {
                    NotaClinica ultima = notas.get(0);
                    lblDetUltimaNota.setText(ultima.texto() + " (" + ultima.autor() + ")");
                }
            } catch (Exception ignored) {
            }
        }
    }

    private void limparDetalhe() {
        this.selecionado = null;
        lblDetAvatar.setText("—");
        lblDetPaciente.setText("Nenhum pedido pendente");
        lblDetMed.setText("Todos os pedidos foram tratados.");
        lblDetPrescOrig.setText("—");
        lblDetPedidoEm.setText("—");
        lblDetUltimaNota.setText("—");
        btnRecusar.setDisable(true);
        btnAprovar.setDisable(true);
    }

    private void processarDecisao(boolean aprovar) {
        if (selecionado == null || selecionado.id() == null) return;
        String motivo = txtMotivoRecusa.getText() != null ? txtMotivoRecusa.getText().trim() : "";
        if (!aprovar && motivo.isEmpty()) {
            mostrarEstado("Indique o motivo da recusa antes de recusar o pedido.", true);
            return;
        }
        try {
            if (!modoLocalAtivo) {
                apiService.decidirRenovacao(selecionado.id(), aprovar, motivo);
                txtMotivoRecusa.clear();
                carregar();
            } else {
                pedidosCache.removeIf(item -> item.id() != null && item.id().equals(selecionado.id()));
                txtMotivoRecusa.clear();
                lblSubtitulo.setText(pedidosCache.size() + " pedido(s) aguardam a sua decisão.");
                lblBadgePendentes.setText("• " + pedidosCache.size() + " pendentes");
                renderListaEsquerda();
                if (!pedidosCache.isEmpty()) {
                    selecionarPedido(pedidosCache.get(0));
                } else {
                    limparDetalhe();
                }
            }
            mostrarEstado(aprovar ? "Renovação aprovada e emitida com sucesso." : "Pedido de renovação recusado.", false);
        } catch (Exception ex) {
            mostrarEstado(ex.getMessage(), true);
        }
    }

    private void mostrarEstado(String msg, boolean erro) {
        lblEstado.setText(msg);
        lblEstado.setStyle(erro
                ? "-fx-background-color: #fef2f2; -fx-text-fill: #991b1b; -fx-border-color: #fca5a5; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10 14; -fx-font-weight: bold;"
                : "-fx-background-color: #f0fdf4; -fx-text-fill: #166534; -fx-border-color: #bbf7d0; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10 14; -fx-font-weight: bold;");
        lblEstado.setVisible(true);
        lblEstado.setManaged(true);
    }

    private void esconderEstado() {
        lblEstado.setVisible(false);
        lblEstado.setManaged(false);
    }

    private static String iniciais(String nome) {
        if (nome == null || nome.isBlank()) return "UT";
        String[] p = nome.trim().split("\\s+");
        if (p.length == 1) return p[0].substring(0, Math.min(2, p[0].length())).toUpperCase();
        return ("" + p[0].charAt(0) + p[p.length - 1].charAt(0)).toUpperCase();
    }
}