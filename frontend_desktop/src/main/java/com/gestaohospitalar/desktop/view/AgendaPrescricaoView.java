package com.gestaohospitalar.desktop.view;

import com.gestaohospitalar.desktop.service.ClinicoApiService;
import com.gestaohospitalar.desktop.service.ClinicoApiService.AlertaClinicoException;
import com.gestaohospitalar.desktop.service.ClinicoApiService.ConsultaAgenda;
import com.gestaohospitalar.desktop.service.ClinicoApiService.PrescricaoPaciente;
import com.gestaohospitalar.desktop.session.SessionManager;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class AgendaPrescricaoView {

    public enum Modo {
        AGENDA,
        PRESCRICAO,
        HISTORICO
    }

    private final ClinicoApiService apiService;
    private final Runnable onVoltarCallback;
    private final BiConsumer<Long, String> onAbrirProcesso;
    private final Runnable onAbrirRenovacoes;
    private final VBox root = new VBox(12);
    private final ScrollPane scroll = new ScrollPane();

    private Modo modoAtual = Modo.AGENDA;
    private List<ConsultaAgenda> consultasCache = List.of();
    private List<PrescricaoPaciente> prescricoesCache = List.of();

    private final Label lblDataExtenso = new Label();
    private final Label lblKpiTotal = new Label("0");
    private final Label lblKpiPresentes = new Label("0");
    private final Label lblKpiRenovacoes = new Label("0");
    private final Label lblAgora = new Label();
    private final DatePicker dpData = new DatePicker(LocalDate.now());
    private final TextField txtPesquisa = new TextField();
    private final VBox listaAgendaLinhas = new VBox(0);

    private final TextField txtPacienteId = new TextField();
    private final TextField txtConsultaId = new TextField();
    private final TextField txtMedicamentoId = new TextField();
    private final Label lblPacienteNome = new Label("Nenhum paciente selecionado");
    private final TextField txtMedicamento = new TextField();
    private final TextField txtPosologia = new TextField();
    private final ComboBox<String> comboValidade = new ComboBox<>(
            FXCollections.observableArrayList("30 dias", "60 dias", "90 dias", "6 meses")
    );
    private final VBox listaPrescricoesCards = new VBox(10);

    private final VBox listaHistoricoCards = new VBox(10);
    private final Label lblEstado = new Label();

    private final VBox painelAgenda;
    private final VBox painelPrescricao;
    private final VBox painelHistorico;

    public AgendaPrescricaoView(ClinicoApiService apiService, Runnable onVoltarCallback) {
        this(apiService, onVoltarCallback, null, null);
    }

    public AgendaPrescricaoView(ClinicoApiService apiService, BiConsumer<Long, String> onAbrirProcesso) {
        this(apiService, null, onAbrirProcesso, null);
    }

    public AgendaPrescricaoView(
            ClinicoApiService apiService,
            Runnable onVoltarCallback,
            BiConsumer<Long, String> onAbrirProcesso,
            Runnable onAbrirRenovacoes
    ) {
        this.apiService = apiService;
        this.onVoltarCallback = onVoltarCallback;
        this.onAbrirProcesso = onAbrirProcesso;
        this.onAbrirRenovacoes = onAbrirRenovacoes;
        root.setPadding(new Insets(18, 24, 16, 24));

        comboValidade.getSelectionModel().selectFirst();

        painelAgenda = criarPainelAgenda();
        painelPrescricao = criarPainelPrescricao();
        painelHistorico = criarPainelHistorico();

        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        lblEstado.setWrapText(true);
        lblEstado.setVisible(false);
        lblEstado.setManaged(false);

        root.getChildren().addAll(scroll, lblEstado);
        setModo(Modo.AGENDA);
    }

    public Parent getRoot() {
        return root;
    }

    public Modo getModoAtual() {
        return modoAtual;
    }

    public void setModo(Modo modo) {
        this.modoAtual = modo;
        esconderEstado();
        scroll.setContent(switch (modo) {
            case AGENDA -> painelAgenda;
            case PRESCRICAO -> painelPrescricao;
            case HISTORICO -> painelHistorico;
        });
        carregar();
    }

    public void abrirParaPaciente(Long pacienteId, String nomePaciente) {
        abrirParaConsulta(pacienteId, null, nomePaciente);
    }

    public void abrirParaConsulta(Long pacienteId, Long consultaId, String nomePaciente) {
        if (pacienteId != null) {
            txtPacienteId.setText(String.valueOf(pacienteId));
        }
        if (consultaId != null) {
            txtConsultaId.setText(String.valueOf(consultaId));
        }
        lblPacienteNome.setText(nomePaciente != null && !nomePaciente.isBlank()
                ? nomePaciente
                : "Paciente #" + pacienteId);
        setModo(Modo.PRESCRICAO);
    }

    public void carregarAgenda() {
        setModo(Modo.AGENDA);
    }

    public void filtrarPorTexto(String termo) {
        txtPesquisa.setText(termo == null ? "" : termo);
        if (modoAtual != Modo.AGENDA) {
            setModo(Modo.AGENDA);
        } else {
            renderAgenda();
        }
    }

    public void carregar() {
        LocalDate data = dpData.getValue() != null ? dpData.getValue() : LocalDate.now();
        atualizarCabecalhoData(data);
        String dataIso = data.format(DateTimeFormatter.ISO_LOCAL_DATE);

        Long medicoId = SessionManager.getInstance().getUserId();
        try {
            consultasCache = apiService.listarAgendaDia(medicoId, dataIso);
        } catch (Exception ex) {
            consultasCache = List.of();
            mostrarEstado("Erro ao carregar agenda: " + ex.getMessage(), true);
        }

        try {
            int pendentes = apiService.listarRenovacoesPendentes().size();
            lblKpiRenovacoes.setText(String.valueOf(pendentes));
        } catch (Exception ignored) {
            lblKpiRenovacoes.setText("0");
        }

        Long alvoPaciente = parseLongSeguro(txtPacienteId.getText());
        if (alvoPaciente == null && !consultasCache.isEmpty()) {
            alvoPaciente = consultasCache.get(0).pacienteId();
        }
        if (alvoPaciente != null) {
            try {
                prescricoesCache = apiService.listarPrescricoesPaciente(alvoPaciente);
            } catch (Exception ignored) {
                prescricoesCache = List.of();
            }
        } else {
            prescricoesCache = List.of();
        }

        atualizarKpis();
        renderAgenda();
        renderPrescricoes();
        renderHistorico();
    }

    private void atualizarCabecalhoData(LocalDate data) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("pt-PT"));
        String texto = data.format(fmt);
        lblDataExtenso.setText(Character.toUpperCase(texto.charAt(0)) + texto.substring(1));
        lblAgora.setText("• Agora: " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
    }

    private VBox criarPainelAgenda() {
        VBox box = new VBox(18);

        Label tit = new Label("Agenda do dia");
        tit.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        lblDataExtenso.getStyleClass().add("page-subtitle");

        Button btnPrev = new Button("<");
        btnPrev.getStyleClass().add("figma-btn-outline");
        btnPrev.setOnAction(e -> {
            LocalDate atual = dpData.getValue() != null ? dpData.getValue() : LocalDate.now();
            dpData.setValue(atual.minusDays(1));
            carregar();
        });

        Button btnHoje = new Button("Hoje");
        btnHoje.getStyleClass().add("figma-btn-outline");
        btnHoje.setOnAction(e -> {
            dpData.setValue(LocalDate.now());
            carregar();
        });

        Button btnNext = new Button(">");
        btnNext.getStyleClass().add("figma-btn-outline");
        btnNext.setOnAction(e -> {
            LocalDate atual = dpData.getValue() != null ? dpData.getValue() : LocalDate.now();
            dpData.setValue(atual.plusDays(1));
            carregar();
        });

        dpData.setVisible(false);
        dpData.setManaged(false);
        dpData.setOnAction(e -> carregar());

        Region spHeader = new Region();
        HBox.setHgrow(spHeader, Priority.ALWAYS);
        HBox header = new HBox(12, new VBox(2, tit, lblDataExtenso), spHeader, btnPrev, btnHoje, btnNext);
        header.setAlignment(Pos.CENTER_LEFT);

        Hyperlink linkPedidos = new Hyperlink("→  Ver pedidos");
        linkPedidos.setOnAction(e -> {
            if (onAbrirRenovacoes != null) {
                onAbrirRenovacoes.run();
            }
        });

        HBox kpis = new HBox(16,
                criarKpiCard("Consultas hoje", "📅", "kpi-icon-teal", lblKpiTotal, null),
                criarKpiCard("Pacientes presentes", "👥", "kpi-icon-green", lblKpiPresentes, null),
                criarKpiCard("Pedidos de renovação", "📋", "kpi-icon-amber", lblKpiRenovacoes, linkPedidos)
        );

        Label titTabela = new Label("Consultas");
        titTabela.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        lblAgora.getStyleClass().add("agenda-now-pill");
        Region spTab = new Region();
        HBox.setHgrow(spTab, Priority.ALWAYS);
        HBox tabHeader = new HBox(10, titTabela, spTab, lblAgora);
        tabHeader.setAlignment(Pos.CENTER_LEFT);

        txtPesquisa.setPromptText("Filtrar por paciente ou estado...");
        txtPesquisa.textProperty().addListener((obs, oldV, newV) -> renderAgenda());

        VBox tabelaCard = new VBox(0);
        tabelaCard.getStyleClass().add("agenda-table-card");
        tabelaCard.getChildren().addAll(criarCabecalhoColunas(), listaAgendaLinhas);

        box.getChildren().addAll(header, kpis, tabHeader, tabelaCard);
        return box;
    }

    private VBox criarKpiCard(String titulo, String icone, String iconeClasse, Label valor, Hyperlink acao) {
        VBox c = new VBox(10);
        c.getStyleClass().add("figma-card");
        c.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-width: 1; -fx-border-radius: 14; -fx-background-radius: 14; -fx-padding: 18 20;");
        HBox.setHgrow(c, Priority.ALWAYS);

        Label t = new Label(titulo);
        t.getStyleClass().add("page-subtitle");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Label iconBox = new Label(icone);
        iconBox.getStyleClass().addAll("kpi-icon-box", iconeClasse);

        HBox top = new HBox(8, t, sp, iconBox);
        top.setAlignment(Pos.CENTER_LEFT);

        valor.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        c.getChildren().addAll(top, valor);
        if (acao != null) {
            c.getChildren().add(acao);
        }
        return c;
    }

    private GridPane criarCabecalhoColunas() {
        GridPane head = new GridPane();
        head.getStyleClass().add("agenda-table-header");
        head.setAlignment(Pos.CENTER_LEFT);

        ColumnConstraints c0 = new ColumnConstraints(85);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setHgrow(Priority.ALWAYS);
        ColumnConstraints c2 = new ColumnConstraints(145);
        ColumnConstraints c3 = new ColumnConstraints(140);
        ColumnConstraints c4 = new ColumnConstraints(195);
        head.getColumnConstraints().addAll(c0, c1, c2, c3, c4);

        head.add(colLabel("HORA"), 0, 0);
        head.add(colLabel("PACIENTE"), 1, 0);
        head.add(colLabel("TIPO"), 2, 0);
        head.add(colLabel("ESTADO"), 3, 0);
        head.add(colLabel("AÇÃO"), 4, 0);
        return head;
    }

    private static Label colLabel(String texto) {
        Label l = new Label(texto);
        l.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #64748b;");
        return l;
    }

    private void atualizarKpis() {
        long total = consultasCache.size();
        long presentes = consultasCache.stream()
                .filter(c -> c.estado() != null
                        && (c.estado().equalsIgnoreCase("PRESENTE")
                        || c.estado().equalsIgnoreCase("CONFIRMADA")
                        || c.estado().equalsIgnoreCase("REALIZADA")))
                .count();
        lblKpiTotal.setText(String.valueOf(total));
        lblKpiPresentes.setText(String.valueOf(presentes));
    }

    private void renderAgenda() {
        listaAgendaLinhas.getChildren().clear();
        String filtro = txtPesquisa.getText() == null ? "" : txtPesquisa.getText().trim().toLowerCase();

        List<ConsultaAgenda> filtradas = consultasCache.stream()
                .filter(c -> filtro.isEmpty()
                        || (c.pacienteNome() != null && c.pacienteNome().toLowerCase().contains(filtro))
                        || (c.estado() != null && c.estado().toLowerCase().contains(filtro)))
                .toList();

        if (filtradas.isEmpty()) {
            VBox vazioBox = new VBox(4);
            vazioBox.setPadding(new Insets(24));
            Label vazio = new Label("Sem consultas agendadas para a data selecionada.");
            vazio.getStyleClass().add("page-subtitle");
            vazioBox.getChildren().add(vazio);
            listaAgendaLinhas.getChildren().add(vazioBox);
            return;
        }

        for (ConsultaAgenda c : filtradas) {
            String estadoUpper = c.estado() != null ? c.estado().toUpperCase(Locale.ROOT) : "LIVRE";
            boolean presente = "PRESENTE".equals(estadoUpper) || "EM_CURSO".equals(estadoUpper);
            boolean realizada = "REALIZADA".equals(estadoUpper) || "CONFIRMADA".equals(estadoUpper);
            boolean livre = "LIVRE".equals(estadoUpper) || c.pacienteId() == null;

            GridPane row = new GridPane();
            row.getStyleClass().add(presente ? "agenda-row-presente" : "agenda-row");
            row.setAlignment(Pos.CENTER_LEFT);

            ColumnConstraints c0 = new ColumnConstraints(85);
            ColumnConstraints c1 = new ColumnConstraints();
            c1.setHgrow(Priority.ALWAYS);
            ColumnConstraints c2 = new ColumnConstraints(145);
            ColumnConstraints c3 = new ColumnConstraints(140);
            ColumnConstraints c4 = new ColumnConstraints(195);
            row.getColumnConstraints().addAll(c0, c1, c2, c3, c4);

            Label lblHora = new Label(c.hora() != null && !c.hora().isBlank() ? c.hora() : "—");
            lblHora.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #0f172a;");

            Label avatar = new Label(livre ? "+" : iniciais(c.pacienteNome()));
            avatar.getStyleClass().add("avatar-circle");
            Label lblNome = new Label(c.pacienteNome() != null ? c.pacienteNome() : "Vaga livre");
            lblNome.setStyle("-fx-font-weight: bold; -fx-text-fill: #0f172a;");
            Label lblProc = new Label(livre
                    ? "Disponível para marcação"
                    : (c.processo() != null && !c.processo().isBlank() ? c.processo() : "Processo #" + c.pacienteId()));
            lblProc.getStyleClass().add("page-subtitle");
            HBox pacBox = new HBox(10, avatar, new VBox(1, lblNome, lblProc));
            pacBox.setAlignment(Pos.CENTER_LEFT);

            Label lblTipo = new Label(livre ? "—" : (c.tipo() != null && !c.tipo().isBlank() ? c.tipo() : "Seguimento"));
            lblTipo.setStyle("-fx-text-fill: #475569;");

            Label badge = new Label("• " + formatarEstado(estadoUpper));
            badge.getStyleClass().add(presente ? "badge-info" : (realizada || livre ? "badge-ok" : "badge-neutral"));

            HBox acaoBox = new HBox(8);
            acaoBox.setAlignment(Pos.CENTER_RIGHT);

            if (livre) {
                acaoBox.getChildren().add(new Region());
            } else if (presente || realizada) {
                Button btnAbrir = new Button((presente ? "→  " : "") + "Abrir processo");
                btnAbrir.getStyleClass().add(presente ? "btn-primary" : "figma-btn-outline");
                btnAbrir.setOnAction(e -> {
                    if (onAbrirProcesso != null) {
                        onAbrirProcesso.accept(c.pacienteId(), c.pacienteNome());
                    } else if (onVoltarCallback != null) {
                        onVoltarCallback.run();
                    }
                });
                acaoBox.getChildren().add(btnAbrir);
            } else {
                Button btnPresenca = new Button("✓  Confirmar presença");
                btnPresenca.getStyleClass().add("agenda-btn-confirm");
                btnPresenca.setDisable(c.id() == null);
                btnPresenca.setOnAction(e -> {
                    try {
                        apiService.confirmarPresencaConsulta(c.id());
                        carregar();
                        mostrarEstado("Presença confirmada.", false);
                    } catch (Exception ex) {
                        mostrarEstado("Erro ao confirmar presença: " + ex.getMessage(), true);
                    }
                });
                acaoBox.getChildren().add(btnPresenca);
            }

            row.add(lblHora, 0, 0);
            row.add(pacBox, 1, 0);
            row.add(lblTipo, 2, 0);
            row.add(badge, 3, 0);
            row.add(acaoBox, 4, 0);

            listaAgendaLinhas.getChildren().add(row);
        }
    }

    private VBox criarPainelPrescricao() {
        VBox box = new VBox(14);

        Label crumb = new Label("Agenda  >  Paciente  >  Nova prescrição");
        crumb.setStyle("-fx-font-size: 12px; -fx-text-fill: #475569;");

        Label tit = new Label("Nova prescrição");
        tit.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        lblPacienteNome.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #991b1b; -fx-font-weight: bold; -fx-font-size: 12px; -fx-background-radius: 999; -fx-padding: 4 12;");

        Region spTop = new Region();
        HBox.setHgrow(spTop, Priority.ALWAYS);
        HBox header = new HBox(12, new VBox(2, crumb, tit), spTop, lblPacienteNome);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox cardVerif = new VBox(12);
        cardVerif.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-radius: 14; -fx-background-radius: 14; -fx-padding: 20;");

        Label titVerif = new Label("Verificação clínica");
        titVerif.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label pBloq = new Label("• 1 bloqueante");
        pBloq.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #991b1b; -fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 999; -fx-padding: 3 9;");
        Label pAviso = new Label("• 1 aviso");
        pAviso.setStyle("-fx-background-color: #fef3c7; -fx-text-fill: #92400e; -fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 999; -fx-padding: 3 9;");
        Label pInfo = new Label("• 1 informação");
        pInfo.setStyle("-fx-background-color: #e0f2fe; -fx-text-fill: #075985; -fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 999; -fx-padding: 3 9;");
        Region spV = new Region();
        HBox.setHgrow(spV, Priority.ALWAYS);
        HBox verifHead = new HBox(8, titVerif, spV, pBloq, pAviso, pInfo);
        verifHead.setAlignment(Pos.CENTER_LEFT);

        Label lblBloq = new Label("⚠  BLOQUEANTE · VERIFICAÇÃO DE ALERGIA / INTERAÇÃO");
        lblBloq.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #991b1b;");

        TextArea txtJustificacao = new TextArea();
        txtJustificacao.setPromptText("Explique porque mantém este medicamento (obrigatório se houver bloqueio)...");
        txtJustificacao.setPrefRowCount(2);
        txtJustificacao.setStyle("-fx-text-fill: #0f172a;");

        CheckBox cbJustificado = new CheckBox("Manter com justificação clínica");
        cbJustificado.setStyle("-fx-text-fill: #7f1d1d; -fx-font-weight: 600;");

        VBox boxBloqueio = new VBox(8, lblBloq, txtJustificacao, cbJustificado);
        boxBloqueio.setStyle("-fx-background-color: #fef2f2; -fx-border-color: #fca5a5; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 14;");

        Label lblAviso = new Label("⚠  AVISO · DOSE MÁXIMA");
        lblAviso.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #92400e;");

        CheckBox cbAvisoDose = new CheckBox("Tomei conhecimento do aviso de dose máxima");
        cbAvisoDose.setStyle("-fx-text-fill: #78350f; -fx-font-weight: 600;");

        VBox boxAviso = new VBox(6, lblAviso, cbAvisoDose);
        boxAviso.setStyle("-fx-background-color: #fffbeb; -fx-border-color: #fcd34d; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 14;");

        cardVerif.getChildren().addAll(verifHead, boxBloqueio, boxAviso);

        VBox cardMed = new VBox(12);
        cardMed.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-radius: 14; -fx-background-radius: 14; -fx-padding: 20;");
        Label titMed = new Label("Medicamentos");
        titMed.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        txtPacienteId.setPromptText("ID paciente");
        txtConsultaId.setPromptText("ID consulta");
        txtMedicamentoId.setPromptText("ID medicamento");
        txtMedicamento.setPromptText("Medicamento e dosagem");
        txtPosologia.setPromptText("Posologia");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0,
                campoComLabel("ID Paciente", txtPacienteId),
                campoComLabel("ID Consulta", txtConsultaId),
                campoComLabel("ID Medicamento", txtMedicamentoId)
        );
        grid.addRow(1,
                campoComLabel("Medicamento", txtMedicamento),
                campoComLabel("Posologia", txtPosologia),
                campoComLabel("Validade", comboValidade)
        );

        cardMed.getChildren().addAll(titMed, grid);

        Label titPresc = new Label("Prescrições do paciente");
        titPresc.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        VBox colEsq = new VBox(14, cardVerif, cardMed, new VBox(8, titPresc, listaPrescricoesCards));
        HBox.setHgrow(colEsq, Priority.ALWAYS);

        VBox cardEmitir = new VBox(12);
        cardEmitir.setPrefWidth(290);
        cardEmitir.setMinWidth(270);
        cardEmitir.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-radius: 14; -fx-background-radius: 14; -fx-padding: 20;");

        Label titEmitir = new Label("Antes de emitir");
        titEmitir.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Label chk1 = new Label("• Resolver alerta bloqueante (justificação)");
        Label chk2 = new Label("• Confirmar aviso de dose");
        Label chk3 = new Label("• Informação revista");
        chk1.setStyle("-fx-text-fill: #991b1b; -fx-font-size: 12.5px; -fx-font-weight: 600;");
        chk2.setStyle("-fx-text-fill: #92400e; -fx-font-size: 12.5px; -fx-font-weight: 600;");
        chk3.setStyle("-fx-text-fill: #166534; -fx-font-size: 12.5px; -fx-font-weight: 600;");

        Button btnEmitir = new Button("✓  Emitir prescrição");
        btnEmitir.getStyleClass().add("btn-primary");
        btnEmitir.setMinWidth(Region.USE_PREF_SIZE);
        btnEmitir.setMaxWidth(Double.MAX_VALUE);
        btnEmitir.setOnAction(e -> {
            boolean bloqueioOk = !cbJustificado.isSelected()
                    || (txtJustificacao.getText() != null && !txtJustificacao.getText().isBlank());
            if (!bloqueioOk) {
                mostrarEstado("Indique a justificação clínica para manter o medicamento.", true);
                return;
            }
            if (!cbAvisoDose.isSelected()) {
                mostrarEstado("Confirme o aviso de dose antes de emitir.", true);
                return;
            }
            emitirPrescricao();
        });

        Button btnCancelar = new Button("Cancelar");
        btnCancelar.getStyleClass().add("figma-btn-outline");
        btnCancelar.setMinWidth(Region.USE_PREF_SIZE);
        btnCancelar.setMaxWidth(Double.MAX_VALUE);
        btnCancelar.setOnAction(e -> setModo(Modo.AGENDA));

        cardEmitir.getChildren().addAll(titEmitir, chk1, chk2, chk3, btnEmitir, btnCancelar);

        box.getChildren().addAll(header, new HBox(16, colEsq, cardEmitir));
        return box;
    }

    private static VBox campoComLabel(String texto, Control campo) {
        Label l = new Label(texto);
        l.setStyle("-fx-text-fill: #334155; -fx-font-size: 12px; -fx-font-weight: 600;");
        VBox v = new VBox(4, l, campo);
        HBox.setHgrow(v, Priority.ALWAYS);
        return v;
    }

    private void emitirPrescricao() {
        Long pacienteId = parseLongSeguro(txtPacienteId.getText());
        Long consultaId = parseLongSeguro(txtConsultaId.getText());
        Long medicamentoId = parseLongSeguro(txtMedicamentoId.getText());
        if (pacienteId == null || consultaId == null || medicamentoId == null) {
            mostrarEstado("Preencha os IDs de paciente, consulta e medicamento.", true);
            return;
        }
        String med = txtMedicamento.getText() != null ? txtMedicamento.getText().trim() : "";
        String pos = txtPosologia.getText() != null ? txtPosologia.getText().trim() : "";
        if (med.isEmpty() || pos.isEmpty()) {
            mostrarEstado("Preencha o medicamento e a posologia.", true);
            return;
        }
        try {
            Long medicoId = SessionManager.getInstance().getUserId();
            String payload = String.format(
                    "{\"pacienteId\":%d,\"medicamento\":\"%s\",\"posologia\":\"%s\",\"validade\":\"%s\"}",
                    pacienteId, escapeJson(med), escapeJson(pos), escapeJson(comboValidade.getValue())
            );
            apiService.emitirPrescricao(medicoId, consultaId, medicamentoId, payload);
            txtMedicamento.clear();
            txtPosologia.clear();
            carregar();
            mostrarEstado("Prescrição emitida com sucesso.", false);
        } catch (AlertaClinicoException ex) {
            String msg = ex.getAlertas().isEmpty()
                    ? ex.getMessage()
                    : ex.getAlertas().get(0).titulo() + ": " + ex.getAlertas().get(0).mensagem();
            mostrarEstado(msg, true);
        } catch (Exception ex) {
            mostrarEstado("Erro ao emitir prescrição: " + ex.getMessage(), true);
        }
    }

    private void renderPrescricoes() {
        listaPrescricoesCards.getChildren().clear();
        if (prescricoesCache.isEmpty()) {
            Label v = new Label("Sem prescrições registadas para este paciente.");
            v.getStyleClass().add("page-subtitle");
            listaPrescricoesCards.getChildren().add(v);
            return;
        }
        for (PrescricaoPaciente p : prescricoesCache) {
            HBox row = new HBox(12);
            row.getStyleClass().add("figma-row-card");
            row.setAlignment(Pos.CENTER_LEFT);
            VBox info = new VBox(2,
                    new Label(p.resumo()),
                    new Label(p.validade() != null && !p.validade().isBlank() ? "Validade: " + p.validade() : "Ativa")
            );
            info.getChildren().get(0).setStyle("-fx-font-weight: bold;");
            info.getChildren().get(1).getStyleClass().add("page-subtitle");
            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);
            Label b = new Label(p.estado() != null ? p.estado() : "ATIVA");
            b.getStyleClass().add("badge-info");
            row.getChildren().addAll(info, sp, b);
            listaPrescricoesCards.getChildren().add(row);
        }
    }

    private VBox criarPainelHistorico() {
        VBox card = new VBox(12);
        card.getStyleClass().add("figma-card");
        Label tit = new Label("Histórico de consultas");
        tit.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        card.getChildren().addAll(tit, listaHistoricoCards);
        return card;
    }

    private void renderHistorico() {
        listaHistoricoCards.getChildren().clear();
        if (consultasCache.isEmpty()) {
            Label v = new Label("Sem registos no histórico.");
            v.getStyleClass().add("page-subtitle");
            listaHistoricoCards.getChildren().add(v);
            return;
        }
        for (ConsultaAgenda c : consultasCache) {
            HBox linha = new HBox(12);
            linha.getStyleClass().add("figma-timeline-line");
            VBox row = new VBox(3);
            row.getStyleClass().add("figma-row-card");
            HBox.setHgrow(row, Priority.ALWAYS);
            Label b = new Label("• " + (c.estado() != null ? c.estado() : "REGISTO"));
            b.getStyleClass().add("badge-ok");
            Label t = new Label((c.pacienteNome() != null ? c.pacienteNome() : "Vaga livre")
                    + "  •  " + (c.hora() != null ? c.hora() : "—"));
            t.setStyle("-fx-font-weight: bold;");
            row.getChildren().addAll(b, t);
            linha.getChildren().add(row);
            listaHistoricoCards.getChildren().add(linha);
        }
    }

    private static String formatarEstado(String estado) {
        return switch (estado) {
            case "REALIZADA" -> "Realizada";
            case "PRESENTE" -> "Presente";
            case "EM_CURSO" -> "Em curso";
            case "LIVRE" -> "Livre";
            case "AGENDADA" -> "Agendada";
            default -> estado.charAt(0) + estado.substring(1).toLowerCase(Locale.ROOT);
        };
    }

    private void mostrarEstado(String msg, boolean erro) {
        lblEstado.setText(msg);
        lblEstado.getStyleClass().setAll(erro ? "alert-banner-error" : "badge-ok");
        lblEstado.setVisible(true);
        lblEstado.setManaged(true);
    }

    private void esconderEstado() {
        lblEstado.setVisible(false);
        lblEstado.setManaged(false);
    }

    private static Long parseLongSeguro(String val) {
        if (val == null || val.isBlank()) return null;
        try {
            return Long.parseLong(val.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static String escapeJson(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    private static String iniciais(String nome) {
        if (nome == null || nome.isBlank()) return "UT";
        String[] p = nome.trim().split("\\s+");
        if (p.length == 1) return p[0].substring(0, Math.min(2, p[0].length())).toUpperCase();
        return ("" + p[0].charAt(0) + p[p.length - 1].charAt(0)).toUpperCase();
    }
}