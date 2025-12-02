package controller;

import dao.DisciplinaDAO;
import dao.ProfessorDAO;
import dao.TurmaDAO;
import javafx.beans.property.SimpleStringProperty; // Import necessário para ligar objetos
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Disciplina;
import model.Professor;
import model.Turma;
import utils.AlertaUtil;

public class TurmaController {

    // === CAMPOS DO FXML ===
    @FXML private TextField txtSemestre;
    @FXML private TextField txtHorario;
    @FXML private ComboBox<Disciplina> cbDisciplina;
    @FXML private ComboBox<Professor> cbProfessor;

    @FXML private TableView<Turma> tabela;
    @FXML private TableColumn<Turma, Long> colId;
    @FXML private TableColumn<Turma, String> colSemestre;
    @FXML private TableColumn<Turma, String> colHorario;
    // As colunas devem ser de tipo String, pois vamos exibir o NOME
    @FXML private TableColumn<Turma, String> colDisciplina;
    @FXML private TableColumn<Turma, String> colProfessor;

    // === DAOs ===
    private final TurmaDAO turmaDAO = new TurmaDAO();
    private final DisciplinaDAO disciplinaDAO = new DisciplinaDAO();
    private final ProfessorDAO professorDAO = new ProfessorDAO();

    // === LISTA DA TABELA ===
    private final ObservableList<Turma> lista = FXCollections.observableArrayList();

    // === TURMA SELECIONADA NA TABELA ===
    private Turma selecionado;

    // ==================================================================
    // INITIALIZE
    // ==================================================================
    @FXML
    private void initialize() {
        // Preenche os ComboBox
        cbDisciplina.setItems(FXCollections.observableArrayList(disciplinaDAO.findAll()));
        cbProfessor.setItems(FXCollections.observableArrayList(professorDAO.findAll()));

        // Configura as colunas da TableView
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colSemestre.setCellValueFactory(new PropertyValueFactory<>("semestre"));
        colHorario.setCellValueFactory(new PropertyValueFactory<>("horario"));

        // 🛑 CORRIGIDO: Configuração para extrair o NOME da Disciplina 🛑
        colDisciplina.setCellValueFactory(cellData -> {
            Disciplina d = cellData.getValue().getDisciplina();
            // Retorna o nome da disciplina, garantindo que o objeto não seja nulo
            return new SimpleStringProperty(d != null ? d.getNome() : "N/A");
        });

        // 🛑 CORRIGIDO: Configuração para extrair o NOME do Professor 🛑
        colProfessor.setCellValueFactory(cellData -> {
            Professor p = cellData.getValue().getProfessor();
            // Retorna o nome do professor, garantindo que o objeto não seja nulo
            return new SimpleStringProperty(p != null ? p.getNome() : "N/A");
        });

        tabela.setItems(lista);

        // Quando clica em uma linha da tabela → preenche os campos
        tabela.getSelectionModel().selectedItemProperty().addListener((obs, velho, novo) -> {
            selecionado = novo;
            if (novo != null) {
                txtSemestre.setText(novo.getSemestre());
                txtHorario.setText(novo.getHorario());
                cbDisciplina.setValue(novo.getDisciplina());
                cbProfessor.setValue(novo.getProfessor());
            } else {
                limpar(); // Limpar campos se a seleção for removida
            }
        });

        carregar(); // mostra tudo que já tem no banco
    }

    // ... (restante dos métodos [novo, salvar, remover, carregar, limpar] estão OK)

    // ==================================================================
    // BOTÕES
    // ==================================================================
    @FXML private void novo() {
        limpar();
        selecionado = null;
    }

    @FXML private void atualizarLista() {
        // Atualiza os ComboBoxes antes de carregar a lista da tabela
        cbDisciplina.setItems(FXCollections.observableArrayList(disciplinaDAO.findAll()));
        cbProfessor.setItems(FXCollections.observableArrayList(professorDAO.findAll()));
        carregar();
    }

    @FXML
    private void salvar() {
        if (txtSemestre.getText() == null || txtSemestre.getText().trim().isEmpty()) {
            AlertaUtil.erro("Digite o semestre!");
            return;
        }
        if (cbDisciplina.getValue() == null) {
            AlertaUtil.erro("Selecione uma disciplina!");
            return;
        }
        if (cbProfessor.getValue() == null) {
            AlertaUtil.erro("Selecione um professor!");
            return;
        }

        Turma t = (selecionado == null) ? new Turma() : selecionado;

        t.setSemestre(txtSemestre.getText().trim());
        t.setHorario(txtHorario.getText() != null ? txtHorario.getText().trim() : "");
        t.setDisciplina(cbDisciplina.getValue());
        t.setProfessor(cbProfessor.getValue());

        if (selecionado == null) {
            turmaDAO.create(t);
        } else {
            turmaDAO.update(t);
        }

        AlertaUtil.sucesso("Turma salva com sucesso!");
        limpar();
        carregar();
        selecionado = null;
    }

    @FXML
    private void remover() {
        Turma t = tabela.getSelectionModel().getSelectedItem();
        if (t == null) {
            AlertaUtil.aviso("Selecione uma turma na tabela para remover!");
            return;
        }

        boolean confirmou = AlertaUtil.confirmacao(
                "Excluir turma " + t.getSemestre() + " - " + t.getDisciplina().getNome() + "?");

        if (confirmou) {
            turmaDAO.delete(t.getId());
            AlertaUtil.sucesso("Turma removida!");
            carregar();
        }
    }

    // ==================================================================
    // MÉTODOS AUXILIARES
    // ==================================================================
    private void carregar() {
        lista.clear();
        // 🛑 ATENÇÃO: É crucial que TurmaDAO.findAll() use JOIN FETCH 🛑
        lista.addAll(turmaDAO.findAll());
    }

    private void limpar() {
        txtSemestre.clear();
        txtHorario.clear();
        cbDisciplina.setValue(null);
        cbProfessor.setValue(null);
    }
}