// controller/CursoController.java
package controller;

import dao.CursoDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Curso;
import utils.AlertaUtil;

public class CursoController {

    @FXML private TextField txtNome;
    @FXML private TextField txtCargaHoraria;
    @FXML private TableView<Curso> tabelaCursos;
    @FXML private TableColumn<Curso, Long> colId;
    @FXML private TableColumn<Curso, String> colNome;
    @FXML private TableColumn<Curso, Integer> colCarga;

    private final CursoDAO dao = new CursoDAO();
    private final ObservableList<Curso> lista = FXCollections.observableArrayList();
    private Curso selecionado;

    @FXML private void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colCarga.setCellValueFactory(new PropertyValueFactory<>("cargaHoraria"));
        tabelaCursos.setItems(lista);

        tabelaCursos.getSelectionModel().selectedItemProperty().addListener((obs, old, novo) -> {
            selecionado = novo;
            if (novo != null) {
                txtNome.setText(novo.getNome());
                txtCargaHoraria.setText(String.valueOf(novo.getCargaHoraria()));
            }
        });

        carregar();
    }

    @FXML private void novo() { limpar(); selecionado = null; }
    @FXML private void atualizarLista() { carregar(); }

    @FXML private void salvar() {
        if (txtNome.getText().trim().isEmpty() || txtCargaHoraria.getText().trim().isEmpty()) {
            AlertaUtil.erro("Preencha todos os campos!");
            return;
        }

        try {
            String nome = txtNome.getText().trim();
            int carga = Integer.parseInt(txtCargaHoraria.getText().trim());

            if (selecionado == null) {
                Curso novo = new Curso(nome, carga);
                dao.create(novo);
                AlertaUtil.sucesso("Curso salvo!");
            } else {
                selecionado.setNome(nome);
                selecionado.setCargaHoraria(carga);
                dao.update(selecionado);
                AlertaUtil.sucesso("Curso atualizado!");
            }

            limpar();
            carregar();
            selecionado = null;

        } catch (NumberFormatException e) {
            AlertaUtil.erro("Carga horária deve ser número!");
        } catch (Exception e) {
            AlertaUtil.erro("Erro ao salvar: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML private void remover() {
        Curso c = tabelaCursos.getSelectionModel().getSelectedItem();
        if (c == null) {
            AlertaUtil.aviso("Selecione um curso!");
            return;
        }
        if (AlertaUtil.confirmacao("Excluir curso " + c.getNome() + "?")) {
            try {
                dao.delete(c.getId());
                AlertaUtil.sucesso("Removido!");
                carregar();
                limpar(); // ✅ ADICIONADO: Limpa os campos após remover
            } catch (Exception e) {
                AlertaUtil.erro("Erro ao remover: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private void carregar() {
        try {
            lista.clear();
            // ✅ MANTIDO: findAll() é suficiente aqui (não precisa das disciplinas)
            lista.addAll(dao.findAll());
        } catch (Exception e) {
            AlertaUtil.erro("Erro ao carregar cursos: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void limpar() {
        txtNome.clear();
        txtCargaHoraria.clear();
        tabelaCursos.getSelectionModel().clearSelection(); // ✅ ADICIONADO: Limpa seleção da tabela
        selecionado = null; // ✅ ADICIONADO: Reseta o curso selecionado
    }
}