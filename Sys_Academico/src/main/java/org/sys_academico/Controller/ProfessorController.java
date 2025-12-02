package org.sys_academico.Controller;

import javafx.beans.property.SimpleLongProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.sys_academico.Dao.ProfessorDAO;
import org.sys_academico.Model.Professor;
import org.sys_academico.Utils.Alertas;

public class ProfessorController {

    @FXML private TextField txtNome, txtEmail, txtFormacao;
    @FXML private TableView<Professor> tabelaProfessores;
    @FXML private TableColumn<Professor, Long> colId;
    @FXML private TableColumn<Professor, String> colNome, colEmail, colFormacao;

    private final ProfessorDAO professorDAO = new ProfessorDAO();
    private final ObservableList<Professor> listaProfessores = FXCollections.observableArrayList();
    private Professor professorSelecionado = null;

    @FXML
    public void initialize() {
        tabelaProfessores.setItems(listaProfessores);
        configurarTabela();
        carregarListaSilencioso();

        tabelaProfessores.getSelectionModel().selectedItemProperty().addListener((obs, old, novo) -> {
            professorSelecionado = novo;
            if (novo != null) {
                txtNome.setText(novo.getNome());
                txtEmail.setText(novo.getEmail());
                txtFormacao.setText(novo.getFormacao() != null ? novo.getFormacao() : "");
            } else {
                limparCampos();
            }
        });
    }

    private void configurarTabela() {
        colId.setCellValueFactory(cell -> new SimpleLongProperty(cell.getValue().getId()).asObject());
        colNome.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getNome()));
        colEmail.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getEmail()));
        colFormacao.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getFormacao() != null ? cell.getValue().getFormacao() : ""));
    }

    private void carregarListaSilencioso() {
        listaProfessores.clear();
        listaProfessores.addAll(professorDAO.findAll());
    }

    @FXML private void novo() {
        tabelaProfessores.getSelectionModel().clearSelection();
        limparCampos();
        professorSelecionado = null;
    }

    @FXML private void salvar() {
        if (txtNome.getText().trim().isEmpty() || txtEmail.getText().trim().isEmpty()) {
            Alertas.mostrarAlerta("Erro", "Nome e e-mail obrigatórios!", Alert.AlertType.WARNING);
            return;
        }
        Professor novo = new Professor();
        novo.setNome(txtNome.getText().trim());
        novo.setEmail(txtEmail.getText().trim());
        novo.setFormacao(txtFormacao.getText().trim());
        professorDAO.create(novo);
        listaProfessores.add(novo);
        novo();
        Alertas.sucesso("Professor criado com sucesso!");
    }

    @FXML private void atualizar() {
        if (professorSelecionado == null) {
            Alertas.mostrarAlerta("Atenção", "Selecione um professor para atualizar!", Alert.AlertType.WARNING);
            return;
        }
        if (txtNome.getText().trim().isEmpty() || txtEmail.getText().trim().isEmpty()) {
            Alertas.mostrarAlerta("Erro", "Nome e e-mail obrigatórios!", Alert.AlertType.WARNING);
            return;
        }
        professorSelecionado.setNome(txtNome.getText().trim());
        professorSelecionado.setEmail(txtEmail.getText().trim());
        professorSelecionado.setFormacao(txtFormacao.getText().trim());
        professorDAO.update(professorSelecionado);

        int index = listaProfessores.indexOf(professorSelecionado);
        listaProfessores.set(index, professorSelecionado);

        Alertas.sucesso("Professor atualizado com sucesso!");
    }

    @FXML private void excluir() {
        if (professorSelecionado == null) {
            Alertas.mostrarAlerta("Atenção", "Selecione um professor!", Alert.AlertType.WARNING);
            return;
        }
        if (Alertas.confirmar("Confirmação", "Excluir \"" + professorSelecionado.getNome() + "\"?")) {
            professorDAO.delete(professorSelecionado);
            listaProfessores.remove(professorSelecionado);
            novo();
            Alertas.sucesso("Professor excluído com sucesso!");
        }
    }

    @FXML private void recarregarLista() {
        Long idSelecionado = professorSelecionado != null ? professorSelecionado.getId() : null;
        listaProfessores.clear();
        listaProfessores.addAll(professorDAO.findAll());

        if (idSelecionado != null) {
            listaProfessores.stream()
                    .filter(p -> p.getId().equals(idSelecionado))
                    .findFirst()
                    .ifPresent(p -> tabelaProfessores.getSelectionModel().select(p));
        }
        Alertas.sucesso("Lista recarregada com sucesso!");
    }

    private void limparCampos() {
        txtNome.clear(); txtEmail.clear(); txtFormacao.clear();
    }
}