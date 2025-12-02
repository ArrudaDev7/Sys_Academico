package org.sys_academico.Controller;

import javafx.beans.property.SimpleLongProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.sys_academico.Dao.CursoDAO;
import org.sys_academico.Model.Curso;
import org.sys_academico.Utils.Alertas;

public class CursoController {

    @FXML private TableView<Curso> tabelaCursos;
    @FXML private TableColumn<Curso, Long> colId;
    @FXML private TableColumn<Curso, String> colNome, colCarga;
    @FXML private TextField txtNome, txtCarga;

    private final CursoDAO cursoDAO = new CursoDAO();
    private final ObservableList<Curso> listaCursos = FXCollections.observableArrayList();
    private Curso cursoSelecionado = null;

    @FXML
    public void initialize() {
        tabelaCursos.setItems(listaCursos);
        configurarTabela();
        carregarListaSilencioso();

        tabelaCursos.getSelectionModel().selectedItemProperty().addListener((obs, old, novo) -> {
            cursoSelecionado = novo;
            if (novo != null) {
                txtNome.setText(novo.getNome());
                txtCarga.setText(String.valueOf(novo.getCargaHoraria()));
            } else {
                limparCampos();
            }
        });
    }

    private void configurarTabela() {
        colId.setCellValueFactory(cell -> new SimpleLongProperty(cell.getValue().getId()).asObject());
        colNome.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getNome()));
        colCarga.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(String.valueOf(cell.getValue().getCargaHoraria())));
    }

    private void carregarListaSilencioso() {
        listaCursos.clear();
        listaCursos.addAll(cursoDAO.findAll());
    }

    @FXML private void novo() {
        tabelaCursos.getSelectionModel().clearSelection();
        limparCampos();
        cursoSelecionado = null;
    }

    @FXML private void salvar() {
        if (txtNome.getText().trim().isEmpty() || txtCarga.getText().trim().isEmpty()) {
            Alertas.mostrarAlerta("Erro", "Preencha todos os campos!", Alert.AlertType.WARNING);
            return;
        }
        try {
            Curso novoCurso = new Curso(txtNome.getText().trim(), Integer.parseInt(txtCarga.getText().trim()));
            cursoDAO.create(novoCurso);
            listaCursos.add(novoCurso);
            novo();
            Alertas.sucesso("Curso criado com sucesso!");
        } catch (NumberFormatException e) {
            Alertas.mostrarAlerta("Erro", "Carga horária deve ser número!", Alert.AlertType.ERROR);
        }
    }

    @FXML private void atualizar() {
        if (cursoSelecionado == null) {
            Alertas.mostrarAlerta("Atenção", "Selecione um curso para atualizar!", Alert.AlertType.WARNING);
            return;
        }
        if (txtNome.getText().trim().isEmpty() || txtCarga.getText().trim().isEmpty()) {
            Alertas.mostrarAlerta("Erro", "Preencha todos os campos!", Alert.AlertType.WARNING);
            return;
        }
        try {
            cursoSelecionado.setNome(txtNome.getText().trim());
            cursoSelecionado.setCargaHoraria(Integer.parseInt(txtCarga.getText().trim()));
            cursoDAO.update(cursoSelecionado);

            int index = listaCursos.indexOf(cursoSelecionado);
            listaCursos.set(index, cursoSelecionado);

            Alertas.sucesso("Curso atualizado com sucesso!");
        } catch (NumberFormatException e) {
            Alertas.mostrarAlerta("Erro", "Carga horária deve ser número!", Alert.AlertType.ERROR);
        }
    }

    @FXML private void excluir() {
        if (cursoSelecionado == null) {
            Alertas.mostrarAlerta("Atenção", "Selecione um curso!", Alert.AlertType.WARNING);
            return;
        }
        if (Alertas.confirmar("Confirmação", "Excluir curso \"" + cursoSelecionado.getNome() + "\"?")) {
            cursoDAO.delete(cursoSelecionado);
            listaCursos.remove(cursoSelecionado);
            novo();
            Alertas.sucesso("Curso excluído com sucesso!");
        }
    }

    @FXML private void recarregarLista() {
        Long idSelecionado = cursoSelecionado != null ? cursoSelecionado.getId() : null;
        listaCursos.clear();
        listaCursos.addAll(cursoDAO.findAll());

        if (idSelecionado != null) {
            listaCursos.stream()
                    .filter(c -> c.getId().equals(idSelecionado))
                    .findFirst()
                    .ifPresent(c -> tabelaCursos.getSelectionModel().select(c));
        }

        Alertas.sucesso("Lista recarregada com sucesso!");
    }

    private void limparCampos() {
        txtNome.clear();
        txtCarga.clear();
    }
}