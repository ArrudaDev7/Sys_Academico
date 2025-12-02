package org.sys_academico.Controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.sys_academico.Dao.CursoDAO;
import org.sys_academico.Dao.DisciplinaDAO;
import org.sys_academico.Model.Curso;
import org.sys_academico.Model.Disciplina;
import org.sys_academico.Utils.Alertas;

public class DisciplinaController {

    @FXML private TextField txtNome;
    @FXML private TextArea txtDescricao;
    @FXML private ComboBox<Curso> cbCurso;
    @FXML private TableView<Disciplina> tabelaDisciplinas;
    @FXML private TableColumn<Disciplina, Long> colId;
    @FXML private TableColumn<Disciplina, String> colNome, colDescricao, colCurso;

    private final DisciplinaDAO disciplinaDAO = new DisciplinaDAO();
    private final CursoDAO cursoDAO = new CursoDAO();
    private final ObservableList<Disciplina> listaDisciplinas = FXCollections.observableArrayList();
    private Disciplina disciplinaSelecionada = null;

    @FXML
    public void initialize() {
        tabelaDisciplinas.setItems(listaDisciplinas);
        configurarComboCurso();
        configurarTabela();
        carregarListaSilencioso(); // ← SEM ALERT AO ABRIR

        tabelaDisciplinas.getSelectionModel().selectedItemProperty().addListener((obs, old, novo) -> {
            disciplinaSelecionada = novo;
            if (novo != null) {
                txtNome.setText(novo.getNome());
                txtDescricao.setText(novo.getDescricao() != null ? novo.getDescricao() : "");
                cbCurso.setValue(novo.getCurso());
            } else {
                limparCampos();
            }
        });
    }

    private void configurarComboCurso() {
        cbCurso.setItems(FXCollections.observableArrayList(cursoDAO.findAll()));
        cbCurso.setCellFactory(lv -> new ListCell<Curso>() {
            @Override protected void updateItem(Curso c, boolean empty) {
                super.updateItem(c, empty);
                setText(empty || c == null ? null : c.getNome());
            }
        });
        cbCurso.setButtonCell(new ListCell<Curso>() {
            @Override protected void updateItem(Curso c, boolean empty) {
                super.updateItem(c, empty);
                setText(empty || c == null ? null : c.getNome());
            }
        });
    }

    private void configurarTabela() {
        colId.setCellValueFactory(cell -> new javafx.beans.property.SimpleLongProperty(cell.getValue().getId()).asObject());
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colDescricao.setCellValueFactory(new PropertyValueFactory<>("descricao"));
        colCurso.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getCurso() != null ? cell.getValue().getCurso().getNome() : ""));
    }

    private void carregarListaSilencioso() {
        listaDisciplinas.clear();
        listaDisciplinas.addAll(disciplinaDAO.findAll());
    }

    @FXML private void novo() {
        tabelaDisciplinas.getSelectionModel().clearSelection();
        limparCampos();
        disciplinaSelecionada = null;
    }

    @FXML private void salvar() {
        if (txtNome.getText().trim().isEmpty() || cbCurso.getValue() == null) {
            Alertas.mostrarAlerta("Erro", "Nome e curso obrigatórios!", Alert.AlertType.WARNING);
            return;
        }
        Disciplina nova = new Disciplina();
        nova.setNome(txtNome.getText().trim());
        nova.setDescricao(txtDescricao.getText().trim());
        nova.setCurso(cbCurso.getValue());
        disciplinaDAO.create(nova);
        listaDisciplinas.add(nova);
        novo();
        Alertas.sucesso("Disciplina criada com sucesso!");
    }

    @FXML private void atualizar() {
        if (disciplinaSelecionada == null) {
            Alertas.mostrarAlerta("Atenção", "Selecione uma disciplina para atualizar!", Alert.AlertType.WARNING);
            return;
        }
        if (txtNome.getText().trim().isEmpty() || cbCurso.getValue() == null) {
            Alertas.mostrarAlerta("Erro", "Nome e curso obrigatórios!", Alert.AlertType.WARNING);
            return;
        }
        disciplinaSelecionada.setNome(txtNome.getText().trim());
        disciplinaSelecionada.setDescricao(txtDescricao.getText().trim());
        disciplinaSelecionada.setCurso(cbCurso.getValue());
        disciplinaDAO.update(disciplinaSelecionada);

        int index = listaDisciplinas.indexOf(disciplinaSelecionada);
        listaDisciplinas.set(index, disciplinaSelecionada);

        Alertas.sucesso("Disciplina atualizada com sucesso!");
    }

    @FXML
    private void excluir() {
        if (disciplinaSelecionada == null) {
            Alertas.mostrarAlerta("Atenção", "Selecione uma disciplina!", Alert.AlertType.WARNING);
            return;
        }
        if (Alertas.confirmar("Excluir?", "Excluir permanentemente \"" + disciplinaSelecionada.getNome() + "\"?")) {
            listaDisciplinas.remove(disciplinaSelecionada);
            disciplinaDAO.delete(disciplinaSelecionada);
            novo();
            Alertas.sucesso("Disciplina excluída com sucesso!");
        }
    }

    @FXML private void recarregarLista() {
        Long idSelecionado = disciplinaSelecionada != null ? disciplinaSelecionada.getId() : null;
        listaDisciplinas.clear();
        listaDisciplinas.addAll(disciplinaDAO.findAll());

        if (idSelecionado != null) {
            listaDisciplinas.stream()
                    .filter(d -> d.getId().equals(idSelecionado))
                    .findFirst()
                    .ifPresent(d -> tabelaDisciplinas.getSelectionModel().select(d));
        }
        Alertas.sucesso("Lista recarregada com sucesso!");
    }

    private void limparCampos() {
        txtNome.clear();
        txtDescricao.clear();
        cbCurso.setValue(null);
    }
}