package controller;

import dao.CursoDAO;
import dao.DisciplinaDAO;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Curso;
import model.Disciplina;
import utils.AlertaUtil;

public class DisciplinaController {

    @FXML private TextField txtNome;
    @FXML private TextField txtDescricao;
    @FXML private ComboBox<Curso> cbCurso;

    @FXML private TableView<Disciplina> tabela;
    @FXML private TableColumn<Disciplina, Long> colId;
    @FXML private TableColumn<Disciplina, String> colNome;
    @FXML private TableColumn<Disciplina, String> colDescricao;
    @FXML private TableColumn<Disciplina, String> colCurso;

    private final DisciplinaDAO dao = new DisciplinaDAO();
    private final CursoDAO cursoDAO = new CursoDAO();
    private final ObservableList<Disciplina> lista = FXCollections.observableArrayList();
    private Disciplina selecionado;

    @FXML
    private void initialize() {
        // Configura as colunas da tabela
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colDescricao.setCellValueFactory(new PropertyValueFactory<>("descricao"));
        // Acesso ao Curso que agora está carregado (EAGER) graças ao JOIN FETCH no DAO
        colCurso.setCellValueFactory(cellData -> {
            Curso c = cellData.getValue().getCurso();
            return new SimpleStringProperty(c != null ? c.getNome() : "");
        });

        tabela.setItems(lista);

        // Preenche o ComboBox de cursos
        cbCurso.setItems(FXCollections.observableArrayList(cursoDAO.findAll()));

        // Quando seleciona uma linha da tabela
        tabela.getSelectionModel().selectedItemProperty().addListener((obs, velho, novo) -> {
            selecionado = novo;
            if (novo != null) {
                txtNome.setText(novo.getNome());
                txtDescricao.setText(novo.getDescricao());
                cbCurso.setValue(novo.getCurso());
            } else {
                limpar();
            }
        });

        carregar();
    }

    @FXML
    private void novo() {
        limpar();
        selecionado = null;
    }

    @FXML
    private void atualizarLista() {
        // Atualiza a lista de cursos antes de carregar a tabela, garantindo dados recentes
        cbCurso.setItems(FXCollections.observableArrayList(cursoDAO.findAll()));
        carregar();
    }

    @FXML
    private void salvar() {
        if (txtNome.getText() == null || txtNome.getText().trim().isEmpty()) {
            AlertaUtil.erro("O nome da disciplina é obrigatório!");
            return;
        }
        if (cbCurso.getValue() == null) {
            AlertaUtil.erro("Selecione um curso!");
            return;
        }

        Disciplina d = selecionado == null ? new Disciplina() : selecionado;
        d.setNome(txtNome.getText().trim());
        d.setDescricao(txtDescricao.getText() != null ? txtDescricao.getText().trim() : "");
        d.setCurso(cbCurso.getValue());

        if (selecionado == null) {
            dao.create(d);
        } else {
            dao.update(d);
        }

        AlertaUtil.sucesso("Disciplina salva com sucesso!");
        limpar();
        carregar();
        selecionado = null;
    }

    @FXML
    private void remover() {
        Disciplina d = tabela.getSelectionModel().getSelectedItem();
        if (d == null) {
            AlertaUtil.aviso("Selecione uma disciplina para remover!");
            return;
        }
        if (AlertaUtil.confirmacao("Tem certeza que deseja excluir a disciplina \"" + d.getNome() + "\"?")) {
            dao.delete(d.getId());
            AlertaUtil.sucesso("Disciplina removida!");
            carregar();
        }
    }

    private void carregar() {
        lista.clear();
        // Usa o DAO corrigido com JOIN FETCH
        lista.addAll(dao.findAll());
    }

    private void limpar() {
        txtNome.clear();
        txtDescricao.clear();
        cbCurso.setValue(null);
    }
}