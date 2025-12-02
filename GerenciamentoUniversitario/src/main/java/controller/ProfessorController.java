package controller;

import dao.ProfessorDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Professor;
import utils.AlertaUtil;

public class ProfessorController {

    // === CAMPOS DO FXML ===
    @FXML private TextField txtNome;
    @FXML private TextField txtEmail;
    @FXML private TextField txtFormacao;
    @FXML private TextField txtSalario; // Deve ser sincronizado com o FXML

    // === COLUNAS DA TABELA ===
    @FXML private TableView<Professor> tabela;
    @FXML private TableColumn<Professor, Long> colId;
    @FXML private TableColumn<Professor, String> colNome;
    @FXML private TableColumn<Professor, String> colEmail;
    @FXML private TableColumn<Professor, String> colFormacao;
    @FXML private TableColumn<Professor, Double> colSalario; // Deve ser sincronizado com o FXML

    private final ProfessorDAO dao = new ProfessorDAO();
    private final ObservableList<Professor> lista = FXCollections.observableArrayList();
    private Professor selecionado;

    @FXML
    private void initialize() {
        // Configura as colunas da tabela
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colFormacao.setCellValueFactory(new PropertyValueFactory<>("formacao"));
        colSalario.setCellValueFactory(new PropertyValueFactory<>("salario")); // Linha que falhava

        tabela.setItems(lista);

        tabela.getSelectionModel().selectedItemProperty().addListener((obs, velho, novo) -> {
            selecionado = novo;
            if (novo != null) {
                txtNome.setText(novo.getNome());
                txtEmail.setText(novo.getEmail());
                txtFormacao.setText(novo.getFormacao());
                txtSalario.setText(String.valueOf(novo.getSalario()));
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
        carregar();
    }

    @FXML
    private void salvar() {
        if (txtNome.getText() == null || txtNome.getText().trim().isEmpty()) {
            AlertaUtil.erro("O nome do professor é obrigatório!");
            return;
        }

        double salario = 0.0;
        try {
            if (!txtSalario.getText().trim().isEmpty()) {
                salario = Double.parseDouble(txtSalario.getText().trim().replace(",", "."));
            }
        } catch (NumberFormatException e) {
            AlertaUtil.erro("Salário inválido. Use apenas números.");
            return;
        }

        Professor p = selecionado == null ? new Professor() : selecionado;
        p.setNome(txtNome.getText().trim());
        p.setEmail(txtEmail.getText() != null ? txtEmail.getText().trim() : "");
        p.setFormacao(txtFormacao.getText() != null ? txtFormacao.getText().trim() : "");
        p.setSalario(salario);

        if (selecionado == null) {
            dao.create(p);
        } else {
            dao.update(p);
        }

        AlertaUtil.sucesso("Professor salvo com sucesso!");
        limpar();
        carregar();
        selecionado = null;
    }

    @FXML
    private void remover() {
        Professor p = tabela.getSelectionModel().getSelectedItem();
        if (p == null) {
            AlertaUtil.aviso("Selecione um professor para remover!");
            return;
        }
        if (AlertaUtil.confirmacao("Tem certeza que deseja excluir o professor \"" + p.getNome() + "\"?")) {
            dao.delete(p.getId());
            AlertaUtil.sucesso("Professor removido!");
            carregar();
        }
    }

    private void carregar() {
        lista.clear();
        lista.addAll(dao.findAll());
    }

    private void limpar() {
        txtNome.clear();
        txtEmail.clear();
        txtFormacao.clear();
        txtSalario.clear();
    }
}