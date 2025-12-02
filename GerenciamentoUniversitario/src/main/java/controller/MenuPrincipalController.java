package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.layout.VBox;
import java.io.IOException;

public class MenuPrincipalController {

    @FXML
    private VBox mainVBox; // O VBox central do BorderPane no FXML

    // Método auxiliar para carregar o FXML da tela
    private void carregarTela(String fxmlPath) {
        try {
            // Limpa o conteúdo central e carrega o novo FXML
            // 🎯 Usando getClass() para resolver o caminho relativo ao pacote do Controller
            // Se o FXML estiver na raiz do resources, o código original estaria correto.
            // Se o FXML estiver em resources/view/, a string do caminho deve ser corrigida.
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Node tela = loader.load();
            mainVBox.getChildren().clear();
            mainVBox.getChildren().add(tela);
        } catch (IOException e) {
            e.printStackTrace();
            // Implementar AlertaUtil.erro aqui
        }
    }

    // Handlers para os itens do MenuBar

    @FXML
    void handleAbrirCursos() {
        // CORRIGIDO: Adicionado /view/
        carregarTela("/view/CursoCadastro.fxml");
    }

    @FXML
    void handleAbrirProfessores() {
        // CORRIGIDO: Adicionado /view/
        carregarTela("/view/ProfessorCadastro.fxml");
    }

    @FXML
    void handleAbrirDisciplinas() {
        // CORRIGIDO: Adicionado /view/
        carregarTela("/view/DisciplinaCadastro.fxml");
    }

    @FXML
    void handleAbrirTurmas() {
        // CORRIGIDO: Adicionado /view/
        carregarTela("/view/TurmaCadastro.fxml");
    }
}