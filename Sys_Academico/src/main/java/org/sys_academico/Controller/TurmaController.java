package org.sys_academico.Controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.sys_academico.Dao.DisciplinaDAO;
import org.sys_academico.Dao.ProfessorDAO;
import org.sys_academico.Dao.TurmaDAO;
import org.sys_academico.Model.Disciplina;
import org.sys_academico.Model.Professor;
import org.sys_academico.Model.Turma;
import org.sys_academico.Utils.Alertas;

public class TurmaController {

    @FXML private TextField txtSemestre, txtHorario;
    @FXML private ComboBox<Disciplina> cbDisciplina;
    @FXML private ComboBox<Professor> cbProfessor;
    @FXML private TableView<Turma> tabelaTurmas;
    @FXML private TableColumn<Turma, Long> colId;
    @FXML private TableColumn<Turma, String> colSemestre, colHorario, colDisciplina, colProfessor;

    private final TurmaDAO turmaDAO = new TurmaDAO();
    private final DisciplinaDAO disciplinaDAO = new DisciplinaDAO();
    private final ProfessorDAO professorDAO = new ProfessorDAO();
    private final ObservableList<Turma> listaTurmas = FXCollections.observableArrayList();
    private Turma turmaSelecionada = null;

    @FXML
    public void initialize() {
        tabelaTurmas.setItems(listaTurmas);
        configurarCombos();
        configurarTabela();
        carregarListaSilencioso();

        tabelaTurmas.getSelectionModel().selectedItemProperty().addListener((obs, old, novo) -> {
            turmaSelecionada = novo;
            if (novo != null) {
                txtSemestre.setText(novo.getSemestre());
                txtHorario.setText(novo.getHorario());
                cbDisciplina.setValue(novo.getDisciplina());
                cbProfessor.setValue(novo.getProfessor());
            } else {
                limparCampos();
            }
        });
    }

    private void configurarCombos() {
        cbDisciplina.setItems(FXCollections.observableArrayList(disciplinaDAO.findAll()));
        cbProfessor.setItems(FXCollections.observableArrayList(professorDAO.findAll()));

        cbDisciplina.setCellFactory(lv -> new ListCell<Disciplina>() {
            @Override protected void updateItem(Disciplina d, boolean empty) {
                super.updateItem(d, empty);
                setText(empty || d == null ? null : d.getNome());
            }
        });
        cbDisciplina.setButtonCell(new ListCell<Disciplina>() {
            @Override protected void updateItem(Disciplina d, boolean empty) {
                super.updateItem(d, empty);
                setText(empty || d == null ? null : d.getNome());
            }
        });

        cbProfessor.setCellFactory(lv -> new ListCell<Professor>() {
            @Override protected void updateItem(Professor p, boolean empty) {
                super.updateItem(p, empty);
                setText(empty || p == null ? null : p.getNome());
            }
        });
        cbProfessor.setButtonCell(new ListCell<Professor>() {
            @Override protected void updateItem(Professor p, boolean empty) {
                super.updateItem(p, empty);
                setText(empty || p == null ? null : p.getNome());
            }
        });
    }

    private void configurarTabela() {
        colId.setCellValueFactory(cell -> new javafx.beans.property.SimpleLongProperty(cell.getValue().getId()).asObject());
        colSemestre.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getSemestre()));
        colHorario.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getHorario()));
        colDisciplina.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getDisciplina() != null ? cell.getValue().getDisciplina().getNome() : ""));
        colProfessor.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getProfessor() != null ? cell.getValue().getProfessor().getNome() : ""));
    }

    private void carregarListaSilencioso() {
        listaTurmas.clear();
        listaTurmas.addAll(turmaDAO.findAll());
    }

    @FXML private void novo() {
        tabelaTurmas.getSelectionModel().clearSelection();
        limparCampos();
        turmaSelecionada = null;
    }

    @FXML private void salvar() {
        if (txtSemestre.getText().trim().isEmpty() || txtHorario.getText().trim().isEmpty() ||
                cbDisciplina.getValue() == null || cbProfessor.getValue() == null) {
            Alertas.mostrarAlerta("Erro", "Preencha todos os campos!", Alert.AlertType.WARNING);
            return;
        }
        Turma nova = new Turma();
        nova.setSemestre(txtSemestre.getText().trim());
        nova.setHorario(txtHorario.getText().trim());
        nova.setDisciplina(cbDisciplina.getValue());
        nova.setProfessor(cbProfessor.getValue());
        turmaDAO.create(nova);
        listaTurmas.add(nova);
        novo();
        Alertas.sucesso("Turma criada com sucesso!");
    }

    @FXML private void atualizar() {
        if (turmaSelecionada == null) {
            Alertas.mostrarAlerta("Atenção", "Selecione uma turma para atualizar!", Alert.AlertType.WARNING);
            return;
        }
        if (txtSemestre.getText().trim().isEmpty() || txtHorario.getText().trim().isEmpty() ||
                cbDisciplina.getValue() == null || cbProfessor.getValue() == null) {
            Alertas.mostrarAlerta("Erro", "Preencha todos os campos!", Alert.AlertType.WARNING);
            return;
        }
        turmaSelecionada.setSemestre(txtSemestre.getText().trim());
        turmaSelecionada.setHorario(txtHorario.getText().trim());
        turmaSelecionada.setDisciplina(cbDisciplina.getValue());
        turmaSelecionada.setProfessor(cbProfessor.getValue());
        turmaDAO.update(turmaSelecionada);

        int index = listaTurmas.indexOf(turmaSelecionada);
        listaTurmas.set(index, turmaSelecionada);

        Alertas.sucesso("Turma atualizada com sucesso!");
    }

    @FXML private void excluir() {
        if (turmaSelecionada == null) {
            Alertas.mostrarAlerta("Atenção", "Selecione uma turma!", Alert.AlertType.WARNING);
            return;
        }
        if (Alertas.confirmar("Confirmação", "Excluir turma do semestre " + turmaSelecionada.getSemestre() + "?")) {
            turmaDAO.delete(turmaSelecionada);
            listaTurmas.remove(turmaSelecionada);
            novo();
            Alertas.sucesso("Turma excluída com sucesso!");
        }
    }

    @FXML private void recarregarLista() {
        Long idSelecionado = turmaSelecionada != null ? turmaSelecionada.getId() : null;
        listaTurmas.clear();
        listaTurmas.addAll(turmaDAO.findAll());

        if (idSelecionado != null) {
            listaTurmas.stream()
                    .filter(t -> t.getId().equals(idSelecionado))
                    .findFirst()
                    .ifPresent(t -> tabelaTurmas.getSelectionModel().select(t));
        }
        Alertas.sucesso("Lista recarregada com sucesso!");
    }

    private void limparCampos() {
        txtSemestre.clear();
        txtHorario.clear();
        cbDisciplina.setValue(null);
        cbProfessor.setValue(null);
    }
}