package view;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import utils.JPAUtil;
import java.io.IOException;

public class MainApp extends Application {

    // Este método é chamado para iniciar a interface gráfica
    @Override
    public void start(Stage primaryStage) throws IOException {
        try {
            // Carrega o FXML do menu principal
            Parent root = FXMLLoader.load(getClass().getResource("/view/MenuPrincipal.fxml"));

            Scene scene = new Scene(root);

            // Configura a janela principal (Stage)
            primaryStage.setTitle("Sistema de Gerenciamento Universitário");
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
            // Se o FXML não carregar, a aplicação falha aqui
        }
    }

    // Este método é chamado quando a aplicação é encerrada
    @Override
    public void stop() throws Exception {
        super.stop();
        // Garante que o EntityManagerFactory do JPA seja fechado ao encerrar o sistema
        JPAUtil.close();
        System.out.println("Aplicação encerrada. Conexão com DB fechada.");
    }

    // O método main é o ponto de entrada da JVM
    public static void main(String[] args) {
        // Lança a aplicação JavaFX
        launch(args);
    }
}