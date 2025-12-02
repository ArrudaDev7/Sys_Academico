package org.sys_academico.Controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.AnchorPane;

import java.io.IOException;

public class MainController {

    @FXML
    private AnchorPane conteudoPane;

    @FXML
    private void abrirCursos() {
        carregarTela("/org/sys_academico/view/CursoView.fxml");
    }

    @FXML
    private void abrirProfessores() {
        carregarTela("/org/sys_academico/view/ProfessorView.fxml");
    }

    @FXML
    private void abrirDisciplinas() {
        carregarTela("/org/sys_academico/view/DisciplinaView.fxml");
    }

    @FXML
    private void abrirTurmas() {
        carregarTela("/org/sys_academico/view/TurmaView.fxml");
    }

    @FXML
    private void abrirRelatorioCursos() { /* TODO */ }

    @FXML
    private void abrirRelatorioProfessores() { /* TODO */ }

    @FXML
    private void abrirRelatorioDisciplinas() { /* TODO */ }

    @FXML
    private void abrirRelatorioTurmas() { /* TODO */ }

    @FXML
    private void abrirSobre() { /* TODO */ }

    @FXML
    private void sair() {
        System.exit(0);
    }


    private void carregarTela(String caminhoFXML) {
        try {
            Parent tela = FXMLLoader.load(getClass().getResource(caminhoFXML));
            conteudoPane.getChildren().clear();
            conteudoPane.getChildren().add(tela);

            // Ajusta para ocupar todo o espaço
            AnchorPane.setTopAnchor(tela, 0.0);
            AnchorPane.setBottomAnchor(tela, 0.0);
            AnchorPane.setLeftAnchor(tela, 0.0);
            AnchorPane.setRightAnchor(tela, 0.0);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
