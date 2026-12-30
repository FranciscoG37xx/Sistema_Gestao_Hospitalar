package com.gestaohospitalar.desktop.view;

import com.gestaohospitalar.desktop.service.ClinicoApiService.AlertaClinicoDTO;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;

public class NovaPrescricaoDialog extends Dialog<String> {

    public NovaPrescricaoDialog(String pacienteNome, List<AlertaClinicoDTO> alertas) {
        setTitle("Verificação clínica — Nova prescrição");
        setHeaderText("Alertas encontrados para " + pacienteNome);

        VBox content = new VBox(10);
        content.setPadding(new Insets(12));

        boolean temBloqueante = false;
        for (AlertaClinicoDTO alerta : alertas) {
            Label lbl = new Label("[" + alerta.nivel() + "] " + alerta.titulo() + " — " + alerta.mensagem());
            lbl.setWrapText(true);
            lbl.getStyleClass().add(alerta.bloqueante() ? "badge-danger" : "badge-warn");
            content.getChildren().add(lbl);
            if (alerta.bloqueante()) {
                temBloqueante = true;
            }
        }

        CheckBox chkDose = new CheckBox("Tomei conhecimento dos avisos clínicos e assumo a prescrição");
        TextArea txtJustificacao = new TextArea();
        txtJustificacao.setPromptText("Justificação clínica (obrigatória para manter alerta bloqueante)...");
        txtJustificacao.setPrefRowCount(3);
        txtJustificacao.setVisible(temBloqueante);
        txtJustificacao.setManaged(temBloqueante);

        content.getChildren().addAll(chkDose, txtJustificacao);
        getDialogPane().setContent(content);

        ButtonType emitirType = new ButtonType("Emitir prescrição", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(emitirType, ButtonType.CANCEL);

        Button btnEmitir = (Button) getDialogPane().lookupButton(emitirType);
        final boolean bloqueanteFinal = temBloqueante;

        Runnable validar = () -> {
            boolean okDose = chkDose.isSelected();
            boolean okJust = !bloqueanteFinal || !txtJustificacao.getText().trim().isEmpty();
            btnEmitir.setDisable(!(okDose && okJust));
        };

        chkDose.selectedProperty().addListener((obs, o, n) -> validar.run());
        txtJustificacao.textProperty().addListener((obs, o, n) -> validar.run());
        validar.run();

        setResultConverter(btn -> btn == emitirType ? txtJustificacao.getText().trim() : null);
    }
}