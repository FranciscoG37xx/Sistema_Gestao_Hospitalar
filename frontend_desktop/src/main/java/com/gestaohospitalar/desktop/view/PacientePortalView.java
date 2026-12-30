package com.gestaohospitalar.desktop.view;

import com.gestaohospitalar.desktop.service.ClinicoApiService;
import com.gestaohospitalar.desktop.service.ClinicoApiService.ConsultaAgenda;
import com.gestaohospitalar.desktop.service.ClinicoApiService.PrescricaoPaciente;
import com.gestaohospitalar.desktop.session.SessionManager;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javafx.collections.FXCollections;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

public class PacientePortalView {

    public enum Secao {
        INICIO,
        MARCAR_CONSULTA,
        CONSULTAS,
        PRESCRICOES,
        PROCESSO,
        NOTIFICACOES,
        DADOS_PESSOAIS
    }

    private enum TipoIcone {
        CALENDARIO_PLUS,
        CALENDARIO_CHECK,
        CHECK_CIRCULO,
        SINO,
        X_CIRCULO,
        PILULA,
        DOCUMENTO,
        RELOGIO,
        RENOVAR,
        DOWNLOAD,
        ESTETOSCOPIO,
        GRAFICO,
        FRASCO,
        CHECK_SIMPLES,
        FECHAR,
        SETA_DIREITA,
        INFO,
        ALERTA,
        CORACAO,
        PIN_MAPA,
        EMAIL,
        LAPIS,
        OLHO
    }

    private record PrescricaoItem(
            Long id,
            String medicamento,
            String posologia,
            String medico,
            String validade,
            String estado
    ) {
        String resumo() {
            return medicamento != null && !medicamento.isBlank() ? medicamento : "Prescrição";
        }
    }

    private record NotificacaoItem(
            Long id,
            String titulo,
            String mensagem,
            String tempoRelativo,
            boolean lida,
            TipoIcone icone,
            String bg,
            String fg
    ) {}

    private static final String CARD_STYLE =
            "-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-width: 1; -fx-border-radius: 14; -fx-background-radius: 14; -fx-padding: 20;";
    private static final String BTN_PRIMARY =
            "-fx-background-color: #0f766e; -fx-text-fill: #ffffff; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 9 16; -fx-cursor: hand;";
    private static final String BTN_OUTLINE =
            "-fx-background-color: #ffffff; -fx-text-fill: #0f172a; -fx-border-color: #cbd5e1; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 7 14; -fx-font-weight: 600; -fx-cursor: hand;";
    private static final String COMBO_BARE_STYLE =
            "-fx-background-color: transparent; -fx-border-width: 0; -fx-padding: 6 4 6 2;";
    private static final String COMBO_WRAP_STYLE =
            "-fx-background-color: #ffffff; -fx-border-color: #cbd5e1; -fx-border-width: 1; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 0 6 0 10;";

    private final ClinicoApiService apiService;
    private final StackPane root = new StackPane();
    private final VBox conteudoRoot = new VBox(12);
    private final StackPane modalOverlay = new StackPane();
    private final ScrollPane scroll = new ScrollPane();
    private final VBox host = new VBox(18);
    private final Label lblEstado = new Label();

    private Secao secaoAtual = Secao.INICIO;
    private Consumer<Secao> onSecaoAlterada;

    private String especialidadeSel = "Cardiologia";
    private String medicoSel = "Dr.ª Helena Sousa";
    private String diaSel = "Seg, 23 nov";
    private String horaSel = "10:30";
    private boolean emListaEspera = true;

    private List<ConsultaAgenda> consultasCache = new ArrayList<>();
    private List<PrescricaoItem> prescricoesCache = new ArrayList<>();
    private List<NotificacaoItem> notificacoesCache = new ArrayList<>();
    private int prescricaoSelecionadaIdx = 0;

    private final TextField txtMorada = new TextField("Rua das Flores, 120, 2.º Esq.");
    private final TextField txtCodigoPostal = new TextField("4050-262");
    private final TextField txtLocalidade = new TextField("Porto");
    private final TextField txtTelefone = new TextField("912345678");
    private final TextField txtEmail = new TextField("ana.martins@email.pt");

    private boolean appConsulta = true;
    private boolean emailConsulta = true;
    private boolean appEspera = true;
    private boolean emailEspera = true;
    private boolean appRenov = true;
    private boolean emailRenov = false;

    public PacientePortalView(ClinicoApiService apiService) {
        this.apiService = apiService;
        conteudoRoot.setPadding(new Insets(20, 26, 16, 26));
        conteudoRoot.setStyle("-fx-background-color: #f8fafc;");

        host.setFillWidth(true);
        scroll.setContent(host);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        lblEstado.setWrapText(true);
        lblEstado.setVisible(false);
        lblEstado.setManaged(false);
        conteudoRoot.getChildren().addAll(scroll, lblEstado);

        modalOverlay.setStyle("-fx-background-color: rgba(15, 23, 42, 0.45);");
        modalOverlay.setAlignment(Pos.CENTER);
        modalOverlay.setVisible(false);
        modalOverlay.setManaged(false);

        root.getChildren().addAll(conteudoRoot, modalOverlay);

        inicializarFallback();
        abrirSecao(Secao.INICIO);
    }

    public Parent getRoot() {
        return root;
    }

    public void setOnSecaoAlterada(Consumer<Secao> callback) {
        this.onSecaoAlterada = callback;
    }

    public void abrirSecao(Secao secao) {
        this.secaoAtual = secao;
        fecharModal();
        esconderEstado();
        carregarDadosSilenciosos();
        renderSecao();
        if (onSecaoAlterada != null) {
            onSecaoAlterada.accept(secao);
        }
    }

    public void carregar() {
        abrirSecao(secaoAtual);
    }

    private void inicializarFallback() {
        consultasCache = new ArrayList<>(List.of(
                new ConsultaAgenda(1L, 10L, "Qui, 19 nov", "Ana Martins", "Cardiologia · 10:30 · 30 min", "AGENDADA", "30 min"),
                new ConsultaAgenda(2L, 10L, "Qua, 3 dez", "Ana Martins", "Ortopedia · 15:00 · 30 min", "ATRIBUIDA_ESPERA", "30 min")
        ));
        prescricoesCache = new ArrayList<>(List.of(
                new PrescricaoItem(1L, "Atorvastatina 20 mg", "1x/dia · 1 comprimido ao jantar", "Dr.ª H. Sousa", "22 nov", "TERMINA_5_DIAS"),
                new PrescricaoItem(2L, "Metformina 850 mg", "Às refeições", "Dr.ª H. Sousa", "30 nov", "PEDIDO_PENDENTE"),
                new PrescricaoItem(3L, "Ibuprofeno 400 mg", "Em caso de dor", "Dr.ª H. Sousa", "15 jan", "NAO_RENOVAVEL")
        ));
        notificacoesCache = new ArrayList<>(List.of(
                new NotificacaoItem(1L, "Vaga atribuída: Ortopedia", "Marcámos a sua consulta com o Dr. Rui Costa para quarta-feira, 3 de dezembro, às 15:00. Se a data não lhe servir, pode cancelar.", "Há 5 minutos", false, TipoIcone.CALENDARIO_CHECK, "#ecfdf5", "#0f766e"),
                new NotificacaoItem(2L, "Renovação aprovada", "A Dr.ª Helena Sousa aprovou a renovação de Metformina 850 mg. A nova prescrição já está disponível.", "Hoje, 09:12", false, TipoIcone.CHECK_CIRCULO, "#ecfdf5", "#059669"),
                new NotificacaoItem(3L, "Lembrete de consulta", "Amanhã, quinta-feira, às 10:30: Cardiologia com a Dr.ª Helena Sousa, Edifício A, piso 2.", "Ontem, 10:30", false, TipoIcone.SINO, "#eff6ff", "#2563eb"),
                new NotificacaoItem(4L, "Renovação recusada", "O pedido de renovação de Ibuprofeno 400 mg foi recusado. Motivo: é necessária uma consulta de reavaliação.", "12 nov", true, TipoIcone.X_CIRCULO, "#fef2f2", "#dc2626")
        ));
    }

    private void carregarDadosSilenciosos() {
        Long pacienteId = SessionManager.getInstance().getUserId();
        if (pacienteId == null || apiService == null) return;
        try {
            List<PrescricaoPaciente> apiList = apiService.listarPrescricoesPaciente(pacienteId);
            if (apiList != null && !apiList.isEmpty()) {
                List<PrescricaoItem> convertidas = new ArrayList<>();
                for (PrescricaoPaciente p : apiList) {
                    convertidas.add(converterPrescricao(p));
                }
                prescricoesCache = convertidas;
            }
        } catch (Exception ignored) {
        }
    }

    private static PrescricaoItem converterPrescricao(PrescricaoPaciente p) {
        if (p == null) {
            return new PrescricaoItem(null, "Prescrição", "Conforme indicação", "Dr.ª H. Sousa", "—", "ATIVA");
        }
        Long id = lerLong(p, "id", null);
        String resumo = lerString(p, "resumo", p.toString());
        String posologia = lerString(p, "posologia", "Conforme prescrição ativa");
        String medico = lerString(p, "medico", "Dr.ª H. Sousa");
        String validade = lerString(p, "validade", "—");
        String estado = lerString(p, "estado", "ATIVA");
        return new PrescricaoItem(id, resumo, posologia, medico, validade, estado);
    }

    private static Long lerLong(Object target, String metodo, Long fallback) {
        try {
            Method m = target.getClass().getMethod(metodo);
            Object val = m.invoke(target);
            return val instanceof Long l ? l : fallback;
        } catch (Exception ignored) {
            return fallback;
        }
    }

    private static String lerString(Object target, String metodo, String fallback) {
        try {
            Method m = target.getClass().getMethod(metodo);
            Object val = m.invoke(target);
            return val != null ? val.toString() : fallback;
        } catch (Exception ignored) {
            return fallback;
        }
    }

    private static StackPane criarIconeBox(TipoIcone tipo, String bgHex, String fgHex, double boxSize, double iconScale) {
        StackPane box = new StackPane();
        box.setMinSize(boxSize, boxSize);
        box.setPrefSize(boxSize, boxSize);
        box.setMaxSize(boxSize, boxSize);
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-background-color: " + bgHex + "; -fx-background-radius: 10;");

        SVGPath path = new SVGPath();
        path.setContent(svgPathPara(tipo));
        path.setFill(Color.TRANSPARENT);
        path.setStroke(Color.web(fgHex));
        path.setStrokeWidth(1.8);
        path.setScaleX(iconScale);
        path.setScaleY(iconScale);

        box.getChildren().add(path);
        return box;
    }

    private static String svgPathPara(TipoIcone tipo) {
        return switch (tipo) {
            case CALENDARIO_PLUS ->
                    "M4 6a2 2 0 0 1 2-2h12a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6zm0 4h16M8 2v4M16 2v4M12 12v5M9.5 14.5h5";
            case CALENDARIO_CHECK ->
                    "M4 6a2 2 0 0 1 2-2h12a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6zm0 4h16M8 2v4M16 2v4M12 12v4M10 14h4";
            case CHECK_CIRCULO ->
                    "M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zm-3.5-8.8 2.3 2.3 4.7-4.8";
            case SINO ->
                    "M18 16v-5a6 6 0 1 0-12 0v5l-2 2h16l-2-2zm-8.3 2a2.5 2.5 0 0 0 4.6 0";
            case X_CIRCULO ->
                    "M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zM9.5 9.5l5 5m0-5-5 5";
            case PILULA ->
                    "M10.6 13.4 13.4 10.6m-2.8-4.2 6.8 6.8a4 4 0 0 1-5.6 5.6L4.8 12a4 4 0 0 1 5.8-5.6z";
            case DOCUMENTO ->
                    "M6 3h8l4 4v14H6V3zm8 0v4h4M9 11h6M9 15h6";
            case RELOGIO ->
                    "M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zm0-12v4l3 2";
            case RENOVAR ->
                    "M20 11a8 8 0 0 0-14.5-4.5L4 8m0-4v4h4M4 13a8 8 0 0 0 14.5 4.5L20 16m0 4v-4h-4";
            case DOWNLOAD ->
                    "M12 4v12m0 0-4-4m4 4 4-4M5 20h14";
            case ESTETOSCOPIO ->
                    "M6 4v6a5 5 0 0 0 10 0V4m-5 11v2a4 4 0 0 0 8 0v-3";
            case GRAFICO ->
                    "M4 18V6m0 12h16M7 14l3-3 3 2 5-6";
            case FRASCO ->
                    "M9 3h6M10 3v5l-4 9a2 2 0 0 0 1.8 3h8.4a2 2 0 0 0 1.8-3l-4-9V3M8 14h8";
            case CHECK_SIMPLES ->
                    "M5 12.5 9.5 17 19 7";
            case FECHAR ->
                    "M6 6l12 12M18 6 6 18";
            case SETA_DIREITA ->
                    "m9 6 6 6-6 6";
            case INFO ->
                    "M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zm0-11v0m0 3v4";
            case ALERTA ->
                    "M12 4 3 19h18L12 4zm0 6v4m0 3v0";
            case CORACAO ->
                    "M12 20s-7.5-4.8-9.2-9.6A5.2 5.2 0 0 1 12 6.4a5.2 5.2 0 0 1 9.2 4C19.5 15.2 12 20 12 20z";
            case PIN_MAPA ->
                    "M12 21s-6-5.6-6-10.5a6 6 0 1 1 12 0C18 15.4 12 21 12 21zm0-8.5a2 2 0 1 0 0-4 2 2 0 0 0 0 4z";
            case EMAIL ->
                    "M4 6h16v12H4V6zm0 1 8 6 8-6";
            case LAPIS ->
                    "M16.5 3.5a2.1 2.1 0 0 1 3 3L8 18l-4 1 1-4L16.5 3.5z";
            case OLHO ->
                    "M2.5 12s3.8-6.5 9.5-6.5S21.5 12 21.5 12s-3.8 6.5-9.5 6.5S2.5 12 2.5 12zm9.5-3a3 3 0 1 0 0 6 3 3 0 0 0 0-6z";
        };
    }

    private void renderSecao() {
        host.getChildren().clear();
        switch (secaoAtual) {
            case INICIO -> renderInicio();
            case MARCAR_CONSULTA -> renderMarcarConsulta();
            case CONSULTAS -> renderMinhasConsultas(true);
            case PRESCRICOES -> renderPrescricoes();
            case PROCESSO -> renderHistorico();
            case NOTIFICACOES -> renderNotificacoes("TODAS");
            case DADOS_PESSOAIS -> renderDadosPessoais();
        }
    }

    private void mostrarModalConfirmacao(
            TipoIcone icone,
            String iconeBg,
            String iconeCor,
            String titulo,
            String descricao,
            String avisoAmbar,
            String textoSecundario,
            String textoPrimario,
            String estiloPrimario,
            Runnable onConfirmar
    ) {
        VBox dialog = new VBox(14);
        dialog.setMaxWidth(450);
        dialog.setAlignment(Pos.CENTER_LEFT);
        dialog.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 18; -fx-padding: 26; -fx-effect: dropshadow(gaussian, rgba(15,23,42,0.22), 28, 0, 0, 12);");

        StackPane ic = criarIconeBox(icone, iconeBg, iconeCor, 46, 1.15);

        Label tit = new Label(titulo);
        tit.setWrapText(true);
        tit.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Label desc = new Label(descricao);
        desc.setWrapText(true);
        desc.setStyle("-fx-font-size: 13px; -fx-text-fill: #475569;");

        dialog.getChildren().addAll(ic, tit, desc);

        if (avisoAmbar != null && !avisoAmbar.isBlank()) {
            HBox av = new HBox(10, criarIconeBox(TipoIcone.ALERTA, "transparent", "#d97706", 20, 0.8), new Label(avisoAmbar));
            av.setAlignment(Pos.CENTER_LEFT);
            ((Label) av.getChildren().get(1)).setWrapText(true);
            ((Label) av.getChildren().get(1)).setStyle("-fx-text-fill: #92400e; -fx-font-size: 12px;");
            av.setStyle("-fx-background-color: #fffbeb; -fx-border-color: #fde68a; -fx-background-radius: 10; -fx-padding: 12 14;");
            dialog.getChildren().add(av);
        }

        Button btnSec = new Button(textoSecundario);
        btnSec.setMaxWidth(Double.MAX_VALUE);
        btnSec.setStyle("-fx-background-color: #ffffff; -fx-text-fill: #0f172a; -fx-border-color: #cbd5e1; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 11 16; -fx-font-weight: 600; -fx-cursor: hand;");
        btnSec.setOnAction(e -> fecharModal());

        Button btnPri = new Button(textoPrimario);
        btnPri.setMaxWidth(Double.MAX_VALUE);
        btnPri.setStyle(estiloPrimario);
        btnPri.setOnAction(e -> {
            fecharModal();
            if (onConfirmar != null) {
                onConfirmar.run();
            }
        });

        HBox botoes = new HBox(12, btnSec, btnPri);
        HBox.setHgrow(btnSec, Priority.ALWAYS);
        HBox.setHgrow(btnPri, Priority.ALWAYS);
        dialog.getChildren().add(botoes);

        modalOverlay.getChildren().setAll(dialog);
        modalOverlay.setVisible(true);
        modalOverlay.setManaged(true);
    }

    private void fecharModal() {
        modalOverlay.getChildren().clear();
        modalOverlay.setVisible(false);
        modalOverlay.setManaged(false);
    }

    // ================= 03 · INÍCIO =================
    private void renderInicio() {
        String nomeCompleto = SessionManager.getInstance().getNome();
        String primeiroNome = (nomeCompleto == null || nomeCompleto.isBlank())
                ? "Ana" : nomeCompleto.trim().split("\\s+")[0];

        Label tit = new Label("Bom dia, " + primeiroNome);
        tit.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label sub = new Label("Tem " + consultasCache.size() + " consulta marcada e 2 pedidos em curso.");
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");

        Button btnMarcar = new Button("+  Marcar consulta");
        btnMarcar.setStyle(BTN_PRIMARY);
        btnMarcar.setOnAction(e -> abrirSecao(Secao.MARCAR_CONSULTA));

        Region spTop = new Region();
        HBox.setHgrow(spTop, Priority.ALWAYS);
        HBox topHeader = new HBox(12, new VBox(2, tit, sub), spTop, btnMarcar);
        topHeader.setAlignment(Pos.CENTER_LEFT);

        VBox hero = new VBox(12);
        hero.setStyle("-fx-background-color: linear-gradient(to right, #0f766e, #115e59); -fx-background-radius: 16; -fx-padding: 22;");
        HBox.setHgrow(hero, Priority.ALWAYS);

        VBox dataBox = new VBox(2);
        dataBox.setAlignment(Pos.CENTER);
        dataBox.setStyle("-fx-background-color: rgba(255,255,255,0.16); -fx-background-radius: 12; -fx-padding: 14 18;");
        Label dSem = new Label("QUI");
        dSem.setStyle("-fx-text-fill: #ccfbf1; -fx-font-size: 11px; -fx-font-weight: bold;");
        Label dNum = new Label("19");
        dNum.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 26px; -fx-font-weight: bold;");
        Label dMes = new Label("NOV");
        dMes.setStyle("-fx-text-fill: #ccfbf1; -fx-font-size: 11px; -fx-font-weight: bold;");
        dataBox.getChildren().addAll(dSem, dNum, dMes);

        Label tagProx = new Label("PRÓXIMA CONSULTA");
        tagProx.setStyle("-fx-text-fill: #ccfbf1; -fx-font-size: 11px; -fx-font-weight: bold;");
        Label pillAg = new Label("• Agendada");
        pillAg.setStyle("-fx-background-color: rgba(255,255,255,0.2); -fx-text-fill: #ffffff; -fx-font-size: 11px; -fx-background-radius: 999; -fx-padding: 2 9;");
        Label heroTit = new Label("Cardiologia");
        heroTit.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 24px; -fx-font-weight: bold;");
        Label heroMed = new Label("com Dr.ª Helena Sousa");
        heroMed.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 13px;");
        Label heroMeta = new Label("10:30 · 30 min    ·    Edifício A · Piso 2 · Gabinete 12");
        heroMeta.setStyle("-fx-text-fill: #ccfbf1; -fx-font-size: 12px;");

        Button bRem = new Button("Remarcar");
        bRem.setStyle("-fx-background-color: #ffffff; -fx-text-fill: #0f172a; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 7 14; -fx-cursor: hand;");
        bRem.setOnAction(e -> abrirSecao(Secao.MARCAR_CONSULTA));

        Button bCanc = new Button("Cancelar");
        bCanc.setStyle("-fx-background-color: rgba(255,255,255,0.14); -fx-text-fill: #ffffff; -fx-border-color: rgba(255,255,255,0.35); -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 7 14; -fx-cursor: hand;");
        bCanc.setOnAction(e -> confirmarCancelamento("Qui, 19 nov", "Cardiologia de quinta-feira, 19 de novembro, às 10:30"));

        Label lembrete = new Label("Lembrete por email na véspera");
        lembrete.setStyle("-fx-text-fill: #ccfbf1; -fx-font-size: 12px;");

        HBox heroTags = new HBox(8, tagProx, pillAg);
        heroTags.setAlignment(Pos.CENTER_LEFT);
        HBox heroBtns = new HBox(10, bRem, bCanc, lembrete);
        heroBtns.setAlignment(Pos.CENTER_LEFT);
        VBox heroInfo = new VBox(6, heroTags, heroTit, heroMed, heroMeta, heroBtns);

        HBox heroRow = new HBox(18, dataBox, heroInfo);
        heroRow.setAlignment(Pos.CENTER_LEFT);
        hero.getChildren().add(heroRow);

        VBox acoesCard = new VBox(10);
        acoesCard.setPrefWidth(320);
        acoesCard.setMinWidth(290);
        acoesCard.setStyle(CARD_STYLE);
        Label titAc = new Label("Ações rápidas");
        titAc.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        acoesCard.getChildren().addAll(
                titAc,
                criarAcaoRapida(TipoIcone.CALENDARIO_PLUS, "Marcar uma consulta", "Escolha especialidade e horário", () -> abrirSecao(Secao.MARCAR_CONSULTA)),
                criarAcaoRapida(TipoIcone.PILULA, "Ver / renovar prescrições", prescricoesCache.size() + " prescrições ativas", () -> abrirSecao(Secao.PRESCRICOES)),
                criarAcaoRapida(TipoIcone.DOCUMENTO, "Ver histórico clínico", "Consultas, exames e diagnósticos", () -> abrirSecao(Secao.PROCESSO))
        );

        HBox rowTop = new HBox(18, hero, acoesCard);
        rowTop.setAlignment(Pos.TOP_LEFT);

        VBox esperaCard = new VBox(12);
        esperaCard.setStyle(CARD_STYLE);
        HBox.setHgrow(esperaCard, Priority.ALWAYS);
        Label titEsp = new Label("Lista de espera");
        titEsp.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label pillEsp = new Label("• " + (emListaEspera ? "1 pedido ativo" : "Sem pedidos"));
        pillEsp.setStyle("-fx-background-color: #dcfce7; -fx-text-fill: #166534; -fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 999; -fx-padding: 3 9;");
        Region spE = new Region();
        HBox.setHgrow(spE, Priority.ALWAYS);
        HBox headEsp = new HBox(8, titEsp, spE, pillEsp);
        headEsp.setAlignment(Pos.CENTER_LEFT);

        HBox espRow = new HBox(12);
        espRow.setAlignment(Pos.CENTER_LEFT);
        espRow.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 12 14;");
        Label espTit = new Label("Ortopedia · qualquer médico");
        espTit.setStyle("-fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label espSub = new Label("Disponibilidade: 20 nov – 5 dez");
        espSub.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
        Region spER = new Region();
        HBox.setHgrow(spER, Priority.ALWAYS);
        Button btnSairLista = new Button(emListaEspera ? "Sair da lista" : "Entrar na lista");
        btnSairLista.setStyle(BTN_OUTLINE);
        btnSairLista.setOnAction(e -> {
            emListaEspera = !emListaEspera;
            mostrarEstado(emListaEspera ? "Inscrito na lista de espera." : "Removido da lista de espera.", false);
            renderSecao();
        });
        espRow.getChildren().addAll(criarIconeBox(TipoIcone.RELOGIO, "#fef3c7", "#d97706", 36, 0.95), new VBox(2, espTit, espSub), spER, btnSairLista);

        Label notaEsp = new Label("Se ficar livre uma vaga, marcamos a consulta automaticamente e avisamos por email.");
        notaEsp.setWrapText(true);
        notaEsp.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
        esperaCard.getChildren().addAll(headEsp, espRow, notaEsp);

        VBox prescCard = new VBox(12);
        prescCard.setStyle(CARD_STYLE);
        HBox.setHgrow(prescCard, Priority.ALWAYS);
        Label titPr = new Label("Prescrições");
        titPr.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Hyperlink verTodas = new Hyperlink("Ver todas");
        verTodas.setOnAction(e -> abrirSecao(Secao.PRESCRICOES));
        Region spP = new Region();
        HBox.setHgrow(spP, Priority.ALWAYS);
        HBox headPr = new HBox(8, titPr, spP, verTodas);
        headPr.setAlignment(Pos.CENTER_LEFT);

        VBox listaPr = new VBox(8);
        for (int i = 0; i < Math.min(2, prescricoesCache.size()); i++) {
            PrescricaoItem p = prescricoesCache.get(i);
            HBox r = new HBox(10);
            r.setAlignment(Pos.CENTER_LEFT);
            r.setStyle("-fx-border-color: transparent transparent #f1f5f9 transparent; -fx-padding: 0 0 8 0;");
            Label pTit = new Label(p.resumo());
            pTit.setStyle("-fx-font-weight: bold; -fx-text-fill: #0f172a;");
            Label pPos = new Label(p.posologia());
            pPos.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
            Region spR = new Region();
            HBox.setHgrow(spR, Priority.ALWAYS);
            StackPane icP = criarIconeBox(TipoIcone.PILULA, "#ecfdf5", "#0f766e", 34, 0.9);
            if ("PEDIDO_PENDENTE".equalsIgnoreCase(p.estado())) {
                Label badge = new Label("• Pendente");
                badge.setStyle("-fx-background-color: #fef3c7; -fx-text-fill: #92400e; -fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 999; -fx-padding: 3 10;");
                r.getChildren().addAll(icP, new VBox(2, pTit, pPos), spR, badge);
            } else {
                Button btnPedir = new Button("Pedir renovação");
                btnPedir.setGraphic(criarIconeBox(TipoIcone.RENOVAR, "transparent", "#0f172a", 16, 0.72));
                btnPedir.setStyle(BTN_OUTLINE);
                btnPedir.setOnAction(e -> confirmarRenovacao(p));
                r.getChildren().addAll(icP, new VBox(2, pTit, pPos), spR, btnPedir);
            }
            listaPr.getChildren().add(r);
        }
        prescCard.getChildren().addAll(headPr, listaPr);

        HBox rowBot = new HBox(18, esperaCard, prescCard);
        host.getChildren().addAll(topHeader, rowTop, rowBot);
    }

    private HBox criarAcaoRapida(TipoIcone icone, String titulo, String subtitulo, Runnable acao) {
        HBox box = new HBox(12);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 11 14; -fx-cursor: hand;");
        StackPane ic = criarIconeBox(icone, "#ecfdf5", "#0f766e", 36, 0.95);
        Label t = new Label(titulo);
        t.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #0f172a;");
        Label s = new Label(subtitulo);
        s.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #64748b;");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        StackPane seta = criarIconeBox(TipoIcone.SETA_DIREITA, "transparent", "#94a3b8", 18, 0.75);
        box.getChildren().addAll(ic, new VBox(1, t, s), sp, seta);
        box.setOnMouseClicked(e -> acao.run());
        return box;
    }

    // ================= 04 · MARCAR CONSULTA =================
    private void renderMarcarConsulta() {
        Label tit = new Label("Marcar consulta");
        tit.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label sub = new Label("Escolha a especialidade, o dia e o horário que lhe dá mais jeito.");
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");

        Region spStep1 = new Region();
        Region spStep2 = new Region();
        HBox.setHgrow(spStep1, Priority.ALWAYS);
        HBox.setHgrow(spStep2, Priority.ALWAYS);
        HBox stepper = new HBox(10,
                pillPasso("✓", "Especialidade e médico", true),
                spStep1,
                pillPasso("2", "Data e hora", true),
                spStep2,
                pillPasso("3", "Confirmar", false)
        );
        stepper.setAlignment(Pos.CENTER_LEFT);

        VBox card1 = new VBox(12);
        card1.setStyle(CARD_STYLE);
        Label t1 = new Label("1 · Especialidade e médico");
        t1.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Region spC1 = new Region();
        HBox.setHgrow(spC1, Priority.ALWAYS);
        Hyperlink btnAlterar = new Hyperlink("Alterar");
        btnAlterar.setGraphic(criarIconeBox(TipoIcone.LAPIS, "transparent", "#0f766e", 16, 0.7));
        btnAlterar.setStyle("-fx-text-fill: #0f766e; -fx-font-weight: bold;");
        HBox headC1 = new HBox(8, t1, spC1, btnAlterar);
        headC1.setAlignment(Pos.CENTER_LEFT);

        ComboBox<String> cbEsp = new ComboBox<>(FXCollections.observableArrayList("Cardiologia", "Ortopedia", "Medicina Geral", "Dermatologia"));
        cbEsp.setValue(especialidadeSel);
        cbEsp.setMaxWidth(Double.MAX_VALUE);
        cbEsp.setStyle(COMBO_BARE_STYLE);

        ComboBox<String> cbMed = new ComboBox<>(FXCollections.observableArrayList("Dr.ª Helena Sousa", "Dr. Rui Costa", "Dr.ª Sofia Mendes"));
        cbMed.setValue(medicoSel);
        cbMed.setMaxWidth(Double.MAX_VALUE);
        cbMed.setStyle(COMBO_BARE_STYLE);

        cbEsp.setOnAction(e -> {
            especialidadeSel = cbEsp.getValue();
            renderSecao();
        });
        cbMed.setOnAction(e -> {
            medicoSel = cbMed.getValue();
            renderSecao();
        });

        HBox espWrap = new HBox(8, criarIconeBox(TipoIcone.CORACAO, "transparent", "#94a3b8", 18, 0.72), cbEsp);
        espWrap.setAlignment(Pos.CENTER_LEFT);
        espWrap.setStyle(COMBO_WRAP_STYLE);
        HBox.setHgrow(cbEsp, Priority.ALWAYS);
        HBox.setHgrow(espWrap, Priority.ALWAYS);

        HBox medWrap = new HBox(8, criarIconeBox(TipoIcone.ESTETOSCOPIO, "transparent", "#94a3b8", 18, 0.72), cbMed);
        medWrap.setAlignment(Pos.CENTER_LEFT);
        medWrap.setStyle(COMBO_WRAP_STYLE);
        HBox.setHgrow(cbMed, Priority.ALWAYS);
        HBox.setHgrow(medWrap, Priority.ALWAYS);

        VBox bEsp = new VBox(4, new Label("Especialidade"), espWrap);
        HBox.setHgrow(bEsp, Priority.ALWAYS);
        VBox bMed = new VBox(4, new Label("Médico"), medWrap);
        HBox.setHgrow(bMed, Priority.ALWAYS);
        card1.getChildren().addAll(headC1, new HBox(12, bEsp, bMed));

        VBox card2 = new VBox(14);
        card2.setStyle(CARD_STYLE);
        Label t2 = new Label("2 · Data e hora");
        t2.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        HBox diasRow = new HBox(10);
        String[][] dias = {
                {"Seg", "23", "4 vagas", "Seg, 23 nov"},
                {"Ter", "24", "2 vagas", "Ter, 24 nov"},
                {"Qua", "25", "Sem vagas", "Qua, 25 nov"},
                {"Qui", "26", "5 vagas", "Qui, 26 nov"},
                {"Sex", "27", "1 vaga", "Sex, 27 nov"}
        };
        for (String[] d : dias) {
            boolean ativo = diaSel.equals(d[3]);
            boolean semVagas = "Sem vagas".equals(d[2]);
            VBox dc = new VBox(2);
            dc.setAlignment(Pos.CENTER);
            HBox.setHgrow(dc, Priority.ALWAYS);
            dc.setStyle(ativo
                    ? "-fx-background-color: #0f766e; -fx-border-color: #0f766e; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 12 8; -fx-cursor: hand;"
                    : "-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 12 8; -fx-cursor: hand;");
            Label l1 = new Label(d[0]);
            Label l2 = new Label(d[1]);
            Label l3 = new Label(d[2]);
            l1.setStyle("-fx-font-size: 11.5px; -fx-text-fill: " + (ativo ? "#ccfbf1" : "#64748b") + ";");
            l2.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + (ativo ? "#ffffff" : "#0f172a") + ";");
            l3.setStyle("-fx-font-size: 11px; -fx-text-fill: " + (ativo ? "#ccfbf1" : (semVagas ? "#94a3b8" : "#15803d")) + ";");
            dc.getChildren().addAll(l1, l2, l3);
            dc.setOnMouseClicked(e -> {
                diaSel = d[3];
                renderSecao();
            });
            diasRow.getChildren().add(dc);
        }

        HBox horasRow = new HBox(8);
        for (String h : List.of("09:00", "09:30", "10:30", "11:00", "14:00", "15:30")) {
            Button bh = new Button(h);
            boolean sel = h.equals(horaSel);
            bh.setStyle(sel
                    ? "-fx-background-color: #ecfdf5; -fx-text-fill: #0f766e; -fx-font-weight: bold; -fx-border-color: #0f766e; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 8 16; -fx-cursor: hand;"
                    : BTN_OUTLINE);
            bh.setOnAction(e -> {
                horaSel = h;
                renderSecao();
            });
            horasRow.getChildren().add(bh);
        }
        card2.getChildren().addAll(t2, diasRow, new Label("Horários livres · " + diaSel), horasRow);

        VBox colEsq = new VBox(14, card1, card2);
        HBox.setHgrow(colEsq, Priority.ALWAYS);

        VBox resumo = new VBox(12);
        resumo.setPrefWidth(300);
        resumo.setMinWidth(280);
        resumo.setStyle(CARD_STYLE);
        Label titR = new Label("Resumo da marcação");
        titR.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        HBox infoEmail = new HBox(10,
                criarIconeBox(TipoIcone.EMAIL, "transparent", "#2563eb", 18, 0.78),
                new Label("Receberá um email de confirmação e um lembrete 24 horas antes.")
        );
        infoEmail.setAlignment(Pos.CENTER_LEFT);
        ((Label) infoEmail.getChildren().get(1)).setWrapText(true);
        ((Label) infoEmail.getChildren().get(1)).setStyle("-fx-text-fill: #1d4ed8; -fx-font-size: 12px;");
        infoEmail.setStyle("-fx-background-color: #eff6ff; -fx-background-radius: 8; -fx-padding: 10 12;");

        Button btnConf = new Button("Confirmar marcação");
        btnConf.setGraphic(criarIconeBox(TipoIcone.CHECK_SIMPLES, "transparent", "#ffffff", 16, 0.72));
        btnConf.setMaxWidth(Double.MAX_VALUE);
        btnConf.setStyle(BTN_PRIMARY);
        btnConf.setOnAction(e -> {
            consultasCache.add(0, new ConsultaAgenda(
                    (long) (consultasCache.size() + 100),
                    SessionManager.getInstance().getUserId(),
                    diaSel,
                    SessionManager.getInstance().getNome(),
                    especialidadeSel + " · " + horaSel + " · 30 min",
                    "AGENDADA",
                    "30 min"
            ));
            mostrarEstado("Consulta marcada para " + diaSel + " às " + horaSel + ".", false);
            abrirSecao(Secao.CONSULTAS);
        });

        resumo.getChildren().addAll(
                titR,
                linhaResumoComIcone(TipoIcone.CORACAO, "Especialidade", especialidadeSel),
                linhaResumoComIcone(TipoIcone.ESTETOSCOPIO, "Médico", medicoSel),
                linhaResumoComIcone(TipoIcone.CALENDARIO_CHECK, "Data e hora", diaSel + " · " + horaSel),
                linhaResumoComIcone(TipoIcone.PIN_MAPA, "Local", "Edifício A · Piso 2"),
                infoEmail,
                btnConf
        );

        host.getChildren().addAll(new VBox(2, tit, sub), stepper, new HBox(18, colEsq, resumo));
    }

    private static HBox linhaResumoComIcone(TipoIcone icone, String k, String v) {
        StackPane ic = criarIconeBox(icone, "#f0fdfa", "#0f766e", 34, 0.85);
        return new HBox(10, ic, linhaResumo(k, v));
    }

    private static VBox linhaResumo(String k, String v) {
        Label lk = new Label(k);
        lk.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #64748b;");
        Label lv = new Label(v);
        lv.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        return new VBox(1, lk, lv);
    }

    private static HBox pillPasso(String num, String txt, boolean ativo) {
        Label n = new Label(num);
        n.setStyle(ativo
                ? "-fx-background-color: #0f766e; -fx-text-fill: #ffffff; -fx-font-weight: bold; -fx-background-radius: 999; -fx-min-width: 24; -fx-min-height: 24; -fx-alignment: CENTER;"
                : "-fx-background-color: #e2e8f0; -fx-text-fill: #64748b; -fx-font-weight: bold; -fx-background-radius: 999; -fx-min-width: 24; -fx-min-height: 24; -fx-alignment: CENTER;");
        Label l = new Label(txt);
        l.setStyle("-fx-font-weight: bold; -fx-text-fill: " + (ativo ? "#0f172a" : "#94a3b8") + ";");
        HBox h = new HBox(8, n, l);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    // ================= 05 · AS MINHAS CONSULTAS =================
    private void renderMinhasConsultas(boolean proximas) {
        Label tit = new Label("As minhas consultas");
        tit.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label sub = new Label("Acompanhe, remarque ou cancele as suas consultas.");
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");

        Button btnNova = new Button("+  Marcar nova consulta");
        btnNova.setStyle(BTN_PRIMARY);
        btnNova.setOnAction(e -> abrirSecao(Secao.MARCAR_CONSULTA));

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox top = new HBox(12, new VBox(2, tit, sub), sp, btnNova);
        top.setAlignment(Pos.CENTER_LEFT);

        Button bProx = new Button("Próximas (" + consultasCache.size() + ")");
        Button bAnt = new Button("Anteriores");
        bProx.setStyle(proximas ? "-fx-background-color: #e2e8f0; -fx-text-fill: #0f172a; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 7 14;" : BTN_OUTLINE);
        bAnt.setStyle(!proximas ? "-fx-background-color: #e2e8f0; -fx-text-fill: #0f172a; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 7 14;" : BTN_OUTLINE);
        bProx.setOnAction(e -> { host.getChildren().clear(); renderMinhasConsultas(true); });
        bAnt.setOnAction(e -> { host.getChildren().clear(); renderMinhasConsultas(false); });

        Button btnFiltrar = new Button("Filtrar");
        btnFiltrar.setStyle(BTN_OUTLINE);
        Region spTabs = new Region();
        HBox.setHgrow(spTabs, Priority.ALWAYS);
        HBox tabsBar = new HBox(8, bProx, bAnt, spTabs, btnFiltrar);
        tabsBar.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(0);
        card.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-radius: 14; -fx-background-radius: 14;");

        HBox cab = new HBox(14);
        cab.setStyle("-fx-background-color: #f8fafc; -fx-border-color: transparent transparent #e2e8f0 transparent; -fx-padding: 12 20; -fx-background-radius: 14 14 0 0;");
        Label h1 = new Label("DATA E HORA");
        h1.setPrefWidth(210);
        Label h2 = new Label("ESTADO");
        Region spH = new Region();
        HBox.setHgrow(spH, Priority.ALWAYS);
        Label h3 = new Label("AÇÕES");
        for (Label h : List.of(h1, h2, h3)) {
            h.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #64748b;");
        }
        cab.getChildren().addAll(h1, h2, spH, h3);
        card.getChildren().add(cab);

        if (!proximas || consultasCache.isEmpty()) {
            Label v = new Label("Sem consultas anteriores registadas.");
            v.setStyle("-fx-padding: 20; -fx-text-fill: #64748b;");
            card.getChildren().add(v);
        } else {
            for (ConsultaAgenda c : consultasCache) {
                HBox row = new HBox(14);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setStyle("-fx-border-color: transparent transparent #f1f5f9 transparent; -fx-padding: 16 20;");

                Label cHora = new Label(c.hora());
                cHora.setStyle("-fx-font-weight: bold; -fx-text-fill: #0f172a;");
                Label cTipo = new Label(c.tipo() != null ? c.tipo() : "Consulta");
                cTipo.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
                VBox dHora = new VBox(2, cHora, cTipo);
                dHora.setPrefWidth(210);

                boolean espera = "ATRIBUIDA_ESPERA".equalsIgnoreCase(c.estado());
                Label badge = new Label("• " + (espera ? "Atribuída pela lista de espera" : "Agendada"));
                badge.setStyle("-fx-background-color: #dcfce7; -fx-text-fill: #166534; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-background-radius: 999; -fx-padding: 4 10;");

                Region spR = new Region();
                HBox.setHgrow(spR, Priority.ALWAYS);

                Button btnRem = new Button("Remarcar");
                btnRem.setStyle(BTN_OUTLINE);
                btnRem.setOnAction(e -> abrirSecao(Secao.MARCAR_CONSULTA));

                Button btnCanc = new Button("Cancelar");
                btnCanc.setStyle("-fx-background-color: transparent; -fx-text-fill: #dc2626; -fx-font-weight: bold; -fx-cursor: hand;");
                btnCanc.setOnAction(e -> confirmarCancelamento(c.hora(), (c.tipo() != null ? c.tipo() : "Consulta") + " · " + c.hora()));

                row.getChildren().addAll(dHora, badge, spR, btnRem, btnCanc);
                card.getChildren().add(row);
            }
        }

        HBox rodapeInfo = new HBox(10,
                criarIconeBox(TipoIcone.INFO, "transparent", "#2563eb", 18, 0.78),
                new Label("Pode cancelar ou remarcar consultas até 24 horas antes do horário marcado.")
        );
        rodapeInfo.setAlignment(Pos.CENTER_LEFT);
        ((Label) rodapeInfo.getChildren().get(1)).setStyle("-fx-text-fill: #1e40af; -fx-font-size: 12px;");
        rodapeInfo.setStyle("-fx-background-color: #eff6ff; -fx-background-radius: 10; -fx-padding: 12 16;");

        host.getChildren().addAll(top, tabsBar, card, rodapeInfo);
    }

    private void confirmarCancelamento(String tituloData, String detalhe) {
        mostrarModalConfirmacao(
                TipoIcone.FECHAR,
                "#fef2f2",
                "#dc2626",
                "Cancelar a consulta de " + tituloData + "?",
                "A consulta de " + detalhe + ", será cancelada.",
                "Esta ação não pode ser desfeita. O horário fica disponível para outros pacientes.",
                "Manter consulta",
                "Sim, cancelar",
                "-fx-background-color: #dc2626; -fx-text-fill: #ffffff; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 11 16; -fx-cursor: hand;",
                () -> {
                    if (!consultasCache.isEmpty()) {
                        consultasCache.remove(0);
                    }
                    mostrarEstado("Consulta cancelada com sucesso.", false);
                    renderSecao();
                }
        );
    }

    // ================= 06 · PRESCRIÇÕES =================
    private void renderPrescricoes() {
        Label tit = new Label("As minhas prescrições");
        tit.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label sub = new Label("Consulte a medicação ativa e peça renovações ao seu médico.");
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");

        Button btnDesc = new Button("Descarregar todas");
        btnDesc.setGraphic(criarIconeBox(TipoIcone.DOWNLOAD, "transparent", "#0f172a", 16, 0.72));
        btnDesc.setStyle(BTN_OUTLINE);
        btnDesc.setOnAction(e -> mostrarEstado("Resumo de prescrições preparado para descarga.", false));

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox top = new HBox(12, new VBox(2, tit, sub), sp, btnDesc);
        top.setAlignment(Pos.CENTER_LEFT);

        VBox tabela = new VBox(0);
        tabela.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-radius: 14; -fx-background-radius: 14;");

        HBox cab = new HBox(14);
        cab.setStyle("-fx-background-color: #f8fafc; -fx-border-color: transparent transparent #e2e8f0 transparent; -fx-padding: 12 20; -fx-background-radius: 14 14 0 0;");
        Label hMed = new Label("MEDICAMENTO"); hMed.setPrefWidth(240);
        Label hPos = new Label("POSOLOGIA"); hPos.setPrefWidth(130);
        Label hMedc = new Label("MÉDICO"); hMedc.setPrefWidth(130);
        Label hVal = new Label("VÁLIDA ATÉ"); hVal.setPrefWidth(95);
        Region spH = new Region(); HBox.setHgrow(spH, Priority.ALWAYS);
        Label hRen = new Label("RENOVAÇÃO");
        for (Label h : List.of(hMed, hPos, hMedc, hVal, hRen)) {
            h.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #64748b;");
        }
        cab.getChildren().addAll(hMed, hPos, hMedc, hVal, spH, hRen);
        tabela.getChildren().add(cab);

        if (prescricaoSelecionadaIdx >= prescricoesCache.size()) {
            prescricaoSelecionadaIdx = 0;
        }
        PrescricaoItem selecionada = prescricoesCache.isEmpty() ? null : prescricoesCache.get(prescricaoSelecionadaIdx);

        for (int i = 0; i < prescricoesCache.size(); i++) {
            final int idx = i;
            PrescricaoItem p = prescricoesCache.get(i);
            HBox row = new HBox(14);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setStyle("-fx-border-color: transparent transparent #f1f5f9 transparent; -fx-padding: 16 20; -fx-cursor: hand;");
            row.setOnMouseClicked(e -> {
                prescricaoSelecionadaIdx = idx;
                renderSecao();
            });

            StackPane ic = criarIconeBox(TipoIcone.PILULA, "#ecfdf5", "#0f766e", 36, 0.92);

            Label mTit = new Label(p.resumo());
            mTit.setStyle("-fx-font-weight: bold; -fx-text-fill: #0f172a;");
            Label mSub = new Label(p.posologia());
            mSub.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
            VBox medBox = new VBox(2, mTit, mSub);
            medBox.setPrefWidth(200);

            Label posCurta = new Label(p.posologia().split("·")[0].trim());
            posCurta.setPrefWidth(130);
            posCurta.setStyle("-fx-text-fill: #334155; -fx-font-size: 12.5px;");

            Label medLabel = new Label(p.medico());
            medLabel.setPrefWidth(130);
            medLabel.setStyle("-fx-text-fill: #334155; -fx-font-size: 12.5px;");

            Label val = new Label(p.validade() != null ? p.validade() : "—");
            val.setPrefWidth(95);
            val.setStyle("-fx-text-fill: #334155; -fx-font-size: 12.5px;");

            Region spR = new Region();
            HBox.setHgrow(spR, Priority.ALWAYS);

            HBox renBox = new HBox(8);
            renBox.setAlignment(Pos.CENTER_RIGHT);

            String est = p.estado() != null ? p.estado().toUpperCase(Locale.ROOT) : "";
            if ("PEDIDO_PENDENTE".equals(est)) {
                Label bPend = new Label("• Pedido pendente");
                bPend.setStyle("-fx-background-color: #dbeafe; -fx-text-fill: #1d4ed8; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-background-radius: 999; -fx-padding: 4 12;");
                renBox.getChildren().add(bPend);
            } else if ("NAO_RENOVAVEL".equals(est)) {
                Label bNao = new Label("• Não renovável");
                bNao.setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #64748b; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-background-radius: 999; -fx-padding: 4 12;");
                renBox.getChildren().add(bNao);
            } else {
                Label bFim = new Label("• Termina em 5 dias");
                bFim.setStyle("-fx-background-color: #ffedd5; -fx-text-fill: #c2410c; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-background-radius: 999; -fx-padding: 4 10;");
                Button btnRen = new Button("Pedir renovação");
                btnRen.setGraphic(criarIconeBox(TipoIcone.RENOVAR, "transparent", "#0f766e", 16, 0.72));
                btnRen.setStyle("-fx-background-color: #ccfbf1; -fx-text-fill: #0f766e; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 6 12; -fx-cursor: hand;");
                btnRen.setOnAction(e -> {
                    e.consume();
                    confirmarRenovacao(p);
                });
                renBox.getChildren().addAll(bFim, btnRen);
            }

            Button btnDl = new Button();
            btnDl.setGraphic(criarIconeBox(TipoIcone.DOWNLOAD, "transparent", "#0f172a", 16, 0.72));
            btnDl.setStyle(BTN_OUTLINE);
            btnDl.setOnAction(e -> {
                e.consume();
                mostrarEstado("Receita de " + p.resumo() + " preparada para descarga.", false);
            });
            renBox.getChildren().add(btnDl);

            row.getChildren().addAll(ic, medBox, posCurta, medLabel, val, spR, renBox);
            tabela.getChildren().add(row);
        }

        VBox detalhe = new VBox(12);
        detalhe.setStyle(CARD_STYLE);
        Label titD = new Label("Detalhe da prescrição");
        titD.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label bRen = new Label("• Renovável");
        bRen.setStyle("-fx-background-color: #dcfce7; -fx-text-fill: #166534; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-background-radius: 999; -fx-padding: 3 10;");
        Region spD = new Region();
        HBox.setHgrow(spD, Priority.ALWAYS);
        HBox headD = new HBox(8, titD, spD, bRen);
        headD.setAlignment(Pos.CENTER_LEFT);
        detalhe.getChildren().add(headD);

        if (selecionada != null) {
            VBox b1 = linhaResumo("Medicamento", selecionada.resumo());
            VBox b2 = linhaResumo("Posologia", selecionada.posologia());
            VBox b3 = linhaResumo("Prescrita por", selecionada.medico() + " · 23 out 2026");
            VBox b4 = linhaResumo("Validade", "Até " + selecionada.validade() + " 2026");
            HBox boxes = new HBox(12, b1, b2, b3, b4);
            boxes.getChildren().forEach(n -> {
                HBox.setHgrow(n, Priority.ALWAYS);
                n.setStyle("-fx-background-color: #f8fafc; -fx-padding: 12 14; -fx-background-radius: 10;");
            });
            detalhe.getChildren().add(boxes);
        }

        host.getChildren().addAll(top, tabela, detalhe);
    }

    private void confirmarRenovacao(PrescricaoItem p) {
        mostrarModalConfirmacao(
                TipoIcone.RENOVAR,
                "#f0fdfa",
                "#0f766e",
                "Pedir renovação de " + p.resumo() + "?",
                "O pedido será enviado à Dr.ª Helena Sousa. Receberá a resposta por email.",
                null,
                "Voltar",
                "Enviar pedido",
                BTN_PRIMARY,
                () -> {
                    int idx = prescricoesCache.indexOf(p);
                    if (idx >= 0) {
                        prescricoesCache.set(idx, new PrescricaoItem(
                                p.id(), p.medicamento(), p.posologia(), p.medico(), p.validade(), "PEDIDO_PENDENTE"
                        ));
                    }
                    mostrarEstado("Pedido de renovação enviado para " + p.resumo() + ".", false);
                    renderSecao();
                }
        );
    }

    // ================= 07 · HISTÓRICO CLÍNICO =================
    private void renderHistorico() {
        Label tit = new Label("Histórico clínico");
        tit.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label sub = new Label("Consultas, diagnósticos e exames registados no seu processo.");
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");

        Button btnPdf = new Button("Descarregar PDF");
        btnPdf.setGraphic(criarIconeBox(TipoIcone.DOWNLOAD, "transparent", "#0f172a", 16, 0.72));
        btnPdf.setStyle(BTN_OUTLINE);
        btnPdf.setOnAction(e -> mostrarEstado("Exportação de histórico em PDF iniciada.", false));

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox top = new HBox(12, new VBox(2, tit, sub), sp, btnPdf);
        top.setAlignment(Pos.CENTER_LEFT);

        VBox filtros = new VBox(4);
        filtros.setStyle(CARD_STYLE);
        ComboBox<String> cbTipo = new ComboBox<>(FXCollections.observableArrayList("Todos os tipos", "Consultas", "Diagnósticos", "Exames"));
        cbTipo.getSelectionModel().selectFirst();
        DatePicker dpDe = new DatePicker(LocalDate.of(2026, 1, 1));
        DatePicker dpAte = new DatePicker(LocalDate.now());
        Button btnAplicar = new Button("Aplicar filtros");
        btnAplicar.setStyle(BTN_PRIMARY);
        btnAplicar.setOnAction(e -> mostrarEstado("Filtros aplicados.", false));
        HBox rowF = new HBox(12,
                new VBox(4, new Label("Tipo"), cbTipo),
                new VBox(4, new Label("De"), dpDe),
                new VBox(4, new Label("Até"), dpAte),
                new VBox(4, new Label(" "), btnAplicar)
        );
        rowF.setAlignment(Pos.BOTTOM_LEFT);
        filtros.getChildren().add(rowF);

        VBox timeline = new VBox(14);
        timeline.setStyle(CARD_STYLE);
        timeline.getChildren().addAll(
                eventoHistorico("OUTUBRO 2026", TipoIcone.ESTETOSCOPIO, "#ecfdf5", "#0f766e", "Consulta de Cardiologia", "Dr.ª Helena Sousa · avaliação de dor torácica.", "12 out 2026", "• Consulta", "#dcfce7", "#166534", false, true),
                eventoHistorico("", TipoIcone.GRAFICO, "#fffbeb", "#d97706", "Diagnóstico registado", "Hipertensão essencial (I10).", "12 out 2026", "• Diagnóstico", "#fef3c7", "#92400e", false, true),
                eventoHistorico("SETEMBRO 2026", TipoIcone.FRASCO, "#eff6ff", "#2563eb", "Análises clínicas", "Perfil lipídico e glicemia · resultados disponíveis.", "3 set 2026", "• Exame", "#e0f2fe", "#075985", true, true),
                eventoHistorico("JUNHO 2026", TipoIcone.ESTETOSCOPIO, "#ecfdf5", "#0f766e", "Consulta de Medicina Geral", "Dr. Rui Costa · check-up anual.", "20 jun 2026", "• Consulta", "#dcfce7", "#166534", false, false)
        );

        host.getChildren().addAll(top, filtros, timeline);
    }

    private VBox eventoHistorico(
            String grupo,
            TipoIcone ic,
            String icBg,
            String icFg,
            String tit,
            String desc,
            String data,
            String tag,
            String bg,
            String fg,
            boolean mostrarResultados,
            boolean comLinha
    ) {
        VBox box = new VBox(6);
        if (!grupo.isBlank()) {
            Label g = new Label(grupo);
            g.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #94a3b8;");
            box.getChildren().add(g);
        }

        StackPane icBox = criarIconeBox(ic, icBg, icFg, 40, 0.95);
        Region linha = new Region();
        linha.setPrefWidth(2);
        linha.setMinWidth(2);
        linha.setMaxWidth(2);
        linha.setStyle(comLinha ? "-fx-background-color: #e2e8f0;" : "-fx-background-color: transparent;");
        VBox.setVgrow(linha, Priority.ALWAYS);
        VBox rail = new VBox(4, icBox, linha);
        rail.setAlignment(Pos.TOP_CENTER);

        Label lTit = new Label(tit);
        lTit.setStyle("-fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label lDesc = new Label(desc);
        lDesc.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #475569;");

        HBox dataRow = new HBox(6,
                criarIconeBox(TipoIcone.CALENDARIO_CHECK, "transparent", "#64748b", 15, 0.65),
                new Label(data)
        );
        dataRow.setAlignment(Pos.CENTER_LEFT);
        ((Label) dataRow.getChildren().get(1)).setStyle("-fx-font-size: 11.5px; -fx-text-fill: #64748b;");

        VBox info = new VBox(3, lTit, lDesc, dataRow);
        if (mostrarResultados) {
            Button btnRes = new Button("Ver resultados");
            btnRes.setGraphic(criarIconeBox(TipoIcone.OLHO, "transparent", "#0f766e", 15, 0.68));
            btnRes.setStyle("-fx-background-color: #ecfdf5; -fx-text-fill: #0f766e; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 5 12; -fx-cursor: hand;");
            btnRes.setOnAction(e -> mostrarEstado("Resultados de análises clínicas abertos.", false));
            info.getChildren().add(btnRes);
        }

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label badge = new Label(tag);
        badge.setStyle("-fx-background-color: " + bg + "; -fx-text-fill: " + fg + "; -fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 999; -fx-padding: 3 10;");

        HBox row = new HBox(12, rail, info, sp, badge);
        row.setAlignment(Pos.TOP_LEFT);
        box.getChildren().add(row);
        return box;
    }

    // ================= 08 · NOTIFICAÇÕES =================
    private void renderNotificacoes(String filtro) {
        Label tit = new Label("Notificações");
        tit.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label sub = new Label("Avisos sobre consultas, vagas e prescrições.");
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");

        Button btnMarcarTodas = new Button("Marcar todas como lidas");
        btnMarcarTodas.setGraphic(criarIconeBox(TipoIcone.CHECK_SIMPLES, "transparent", "#0f766e", 16, 0.72));
        btnMarcarTodas.setStyle("-fx-background-color: transparent; -fx-text-fill: #0f766e; -fx-font-weight: bold; -fx-cursor: hand;");
        btnMarcarTodas.setOnAction(e -> {
            notificacoesCache = notificacoesCache.stream()
                    .map(n -> new NotificacaoItem(n.id(), n.titulo(), n.mensagem(), n.tempoRelativo(), true, n.icone(), n.bg(), n.fg()))
                    .toList();
            mostrarEstado("Todas as notificações foram marcadas como lidas.", false);
            renderSecao();
        });

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox top = new HBox(12, new VBox(2, tit, sub), sp, btnMarcarTodas);
        top.setAlignment(Pos.CENTER_LEFT);

        long porLer = notificacoesCache.stream().filter(n -> !n.lida()).count();
        Button bTodas = new Button("Todas");
        Button bPorLer = new Button("Por ler (" + porLer + ")");
        bTodas.setStyle("TODAS".equals(filtro) ? "-fx-background-color: #e2e8f0; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 6 14;" : BTN_OUTLINE);
        bPorLer.setStyle("POR_LER".equals(filtro) ? "-fx-background-color: #e2e8f0; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 6 14;" : BTN_OUTLINE);
        bTodas.setOnAction(e -> { host.getChildren().clear(); renderNotificacoes("TODAS"); });
        bPorLer.setOnAction(e -> { host.getChildren().clear(); renderNotificacoes("POR_LER"); });

        VBox lista = new VBox(10);
        HBox.setHgrow(lista, Priority.ALWAYS);
        for (NotificacaoItem n : notificacoesCache) {
            if ("POR_LER".equals(filtro) && n.lida()) continue;
            HBox card = new HBox(14);
            card.setAlignment(Pos.CENTER_LEFT);
            card.setStyle(CARD_STYLE);

            StackPane ic = criarIconeBox(n.icone(), n.bg(), n.fg(), 42, 0.98);

            Label nTit = new Label(n.titulo());
            nTit.setStyle("-fx-font-weight: bold; -fx-text-fill: #0f172a;");
            HBox titRow = new HBox(6, nTit);
            titRow.setAlignment(Pos.CENTER_LEFT);
            if (!n.lida()) {
                Label dot = new Label("•");
                dot.setStyle("-fx-text-fill: #0d9488; -fx-font-size: 16px;");
                titRow.getChildren().add(dot);
            }

            Label nMsg = new Label(n.mensagem());
            nMsg.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #475569;");
            nMsg.setWrapText(true);
            Label nTempo = new Label(n.tempoRelativo());
            nTempo.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #94a3b8;");
            VBox txt = new VBox(3, titRow, nMsg, nTempo);
            Region spN = new Region();
            HBox.setHgrow(spN, Priority.ALWAYS);
            Button btnVer = new Button("Ver");
            btnVer.setStyle(BTN_OUTLINE);
            btnVer.setOnAction(e -> abrirSecao(Secao.CONSULTAS));
            card.getChildren().addAll(ic, txt, spN, btnVer);
            lista.getChildren().add(card);
        }

        VBox prefs = new VBox(10);
        prefs.setPrefWidth(360);
        prefs.setMinWidth(340);
        prefs.setStyle(CARD_STYLE);

        Label titPref = new Label("Como quer ser avisado");
        titPref.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label subPref = new Label("Escolha onde recebe cada tipo de aviso.");
        subPref.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");

        GridPane cabPrefs = new GridPane();
        cabPrefs.setHgap(14);
        cabPrefs.setPadding(new Insets(4, 0, 6, 0));
        cabPrefs.setStyle("-fx-border-color: transparent transparent #e2e8f0 transparent;");

        ColumnConstraints ccTipo = new ColumnConstraints();
        ccTipo.setHgrow(Priority.ALWAYS);
        ColumnConstraints ccApp = new ColumnConstraints(48);
        ccApp.setHalignment(HPos.CENTER);
        ColumnConstraints ccEmail = new ColumnConstraints(52);
        ccEmail.setHalignment(HPos.CENTER);
        cabPrefs.getColumnConstraints().addAll(ccTipo, ccApp, ccEmail);

        Label colTipo = new Label("TIPO");
        colTipo.setStyle("-fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: #94a3b8;");
        Label colApp = new Label("APP");
        colApp.setMaxWidth(Double.MAX_VALUE);
        colApp.setAlignment(Pos.CENTER);
        colApp.setStyle("-fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: #94a3b8;");
        Label colEmail = new Label("EMAIL");
        colEmail.setMaxWidth(Double.MAX_VALUE);
        colEmail.setAlignment(Pos.CENTER);
        colEmail.setStyle("-fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: #94a3b8;");

        cabPrefs.add(colTipo, 0, 0);
        cabPrefs.add(colApp, 1, 0);
        cabPrefs.add(colEmail, 2, 0);

        Button btnGuardarPref = new Button("Guardar preferências");
        btnGuardarPref.setMaxWidth(Double.MAX_VALUE);
        btnGuardarPref.setStyle(BTN_PRIMARY);
        btnGuardarPref.setOnAction(e -> mostrarEstado("Preferências de notificação guardadas.", false));

        prefs.getChildren().addAll(
                new VBox(2, titPref, subPref),
                cabPrefs,
                linhaPrefSwitch("Lembretes de consulta", appConsulta, v -> appConsulta = v, emailConsulta, v -> emailConsulta = v),
                linhaPrefSwitch("Vagas da lista de espera", appEspera, v -> appEspera = v, emailEspera, v -> emailEspera = v),
                linhaPrefSwitch("Renovações de prescrição", appRenov, v -> appRenov = v, emailRenov, v -> emailRenov = v),
                btnGuardarPref
        );

        host.getChildren().addAll(top, new HBox(8, bTodas, bPorLer), new HBox(18, lista, prefs));
    }

    private static StackPane criarToggleSwitch(boolean inicial, Consumer<Boolean> onChange) {
        final boolean[] estado = {inicial};

        Region track = new Region();
        track.setPrefSize(44, 24);
        track.setMinSize(44, 24);
        track.setMaxSize(44, 24);

        Region thumb = new Region();
        thumb.setPrefSize(18, 18);
        thumb.setMinSize(18, 18);
        thumb.setMaxSize(18, 18);
        thumb.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 999;");

        StackPane switchPane = new StackPane(track, thumb);
        switchPane.setPrefSize(44, 24);
        switchPane.setMinSize(44, 24);
        switchPane.setMaxSize(44, 24);
        switchPane.setStyle("-fx-cursor: hand;");

        Runnable aplicarVisual = () -> {
            if (estado[0]) {
                track.setStyle("-fx-background-color: #0f766e; -fx-background-radius: 999;");
                StackPane.setAlignment(thumb, Pos.CENTER_RIGHT);
                StackPane.setMargin(thumb, new Insets(0, 3, 0, 0));
            } else {
                track.setStyle("-fx-background-color: #cbd5e1; -fx-background-radius: 999;");
                StackPane.setAlignment(thumb, Pos.CENTER_LEFT);
                StackPane.setMargin(thumb, new Insets(0, 0, 0, 3));
            }
        };
        aplicarVisual.run();

        switchPane.setOnMouseClicked(e -> {
            estado[0] = !estado[0];
            aplicarVisual.run();
            if (onChange != null) {
                onChange.accept(estado[0]);
            }
        });

        return switchPane;
    }

    private static GridPane linhaPrefSwitch(
            String nome,
            boolean valorApp,
            Consumer<Boolean> onApp,
            boolean valorEmail,
            Consumer<Boolean> onEmail
    ) {
        GridPane row = new GridPane();
        row.setHgap(14);
        row.setPadding(new Insets(10, 0, 10, 0));
        row.setStyle("-fx-border-color: transparent transparent #f1f5f9 transparent;");

        ColumnConstraints ccTipo = new ColumnConstraints();
        ccTipo.setHgrow(Priority.ALWAYS);
        ColumnConstraints ccApp = new ColumnConstraints(48);
        ccApp.setHalignment(HPos.CENTER);
        ColumnConstraints ccEmail = new ColumnConstraints(52);
        ccEmail.setHalignment(HPos.CENTER);
        row.getColumnConstraints().addAll(ccTipo, ccApp, ccEmail);

        Label l = new Label(nome);
        l.setStyle("-fx-font-weight: 600; -fx-font-size: 13px; -fx-text-fill: #0f172a;");
        l.setWrapText(true);
        GridPane.setValignment(l, VPos.CENTER);

        StackPane swApp = criarToggleSwitch(valorApp, onApp);
        StackPane swEmail = criarToggleSwitch(valorEmail, onEmail);
        GridPane.setValignment(swApp, VPos.CENTER);
        GridPane.setValignment(swEmail, VPos.CENTER);

        row.add(l, 0, 0);
        row.add(swApp, 1, 0);
        row.add(swEmail, 2, 0);
        return row;
    }

    // ================= 09 · DADOS PESSOAIS =================
    private void renderDadosPessoais() {
        Label tit = new Label("Dados pessoais");
        tit.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label sub = new Label("Mantenha os seus contactos atualizados para receber avisos.");
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");

        VBox cardPerfil = new VBox(8);
        cardPerfil.setStyle(CARD_STYLE);
        String nome = SessionManager.getInstance().getNome();
        if (nome == null || nome.isBlank()) nome = "Ana Martins";
        Label av = new Label(iniciais(nome));
        av.setStyle("-fx-background-color: #ccfbf1; -fx-text-fill: #0f766e; -fx-font-weight: bold; -fx-font-size: 16px; -fx-background-radius: 999; -fx-min-width: 48; -fx-min-height: 48; -fx-alignment: CENTER;");
        Label lNome = new Label(nome);
        lNome.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label lMeta = new Label("Paciente desde março de 2021 · Utente n.º 000 000 000");
        lMeta.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #64748b;");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label badge = new Label("• Conta verificada");
        badge.setStyle("-fx-background-color: #dcfce7; -fx-text-fill: #166534; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-background-radius: 999; -fx-padding: 4 10;");
        HBox r = new HBox(12, av, new VBox(2, lNome, lMeta), sp, badge);
        r.setAlignment(Pos.CENTER_LEFT);
        cardPerfil.getChildren().add(r);

        VBox cardId = new VBox(10);
        cardId.setStyle(CARD_STYLE);
        Label tId = new Label("Identificação");
        tId.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        TextField tfNome = new TextField(nome);
        tfNome.setDisable(true);
        TextField tfUtente = new TextField("000 000 000");
        tfUtente.setDisable(true);
        TextField tfNasc = new TextField("14/03/1972");
        tfNasc.setDisable(true);
        HBox rowId = new HBox(12,
                new VBox(4, new Label("Nome"), tfNome),
                new VBox(4, new Label("N.º de utente"), tfUtente),
                new VBox(4, new Label("Data de nascimento"), tfNasc)
        );
        rowId.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));
        cardId.getChildren().addAll(tId, rowId);

        VBox cardCont = new VBox(12);
        cardCont.setStyle(CARD_STYLE);
        Label tC = new Label("Contactos");
        tC.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        HBox rowCpLoc = new HBox(12,
                new VBox(4, new Label("Código postal"), txtCodigoPostal),
                new VBox(4, new Label("Localidade"), txtLocalidade)
        );
        HBox.setHgrow(rowCpLoc.getChildren().get(1), Priority.ALWAYS);
        HBox rowTelEmail = new HBox(12,
                new VBox(4, new Label("Telefone"), txtTelefone),
                new VBox(4, new Label("Email"), txtEmail)
        );
        rowTelEmail.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));

        Button btnGuardar = new Button("Guardar contactos");
        btnGuardar.setStyle(BTN_PRIMARY);
        btnGuardar.setOnAction(e -> {
            String tel = txtTelefone.getText() != null ? txtTelefone.getText().replaceAll("\\D", "") : "";
            if (tel.length() != 9) {
                mostrarEstado("Introduza um número de telefone válido com 9 dígitos.", true);
                return;
            }
            mostrarEstado("Contactos atualizados com sucesso.", false);
        });

        cardCont.getChildren().addAll(
                tC,
                new VBox(4, new Label("Morada"), txtMorada),
                rowCpLoc,
                rowTelEmail,
                btnGuardar
        );

        host.getChildren().addAll(new VBox(2, tit, sub), cardPerfil, cardId, cardCont);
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
        if (nome == null || nome.isBlank()) return "AM";
        String[] p = nome.trim().split("\\s+");
        if (p.length == 1) return p[0].substring(0, Math.min(2, p[0].length())).toUpperCase(Locale.ROOT);
        return ("" + p[0].charAt(0) + p[p.length - 1].charAt(0)).toUpperCase(Locale.ROOT);
    }
}