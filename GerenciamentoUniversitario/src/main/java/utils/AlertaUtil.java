package utils;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;

public class AlertaUtil {
    public static void erro(String msg) {
        alert(Alert.AlertType.ERROR, "Erro", msg);
    }
    public static void sucesso(String msg) {
        alert(Alert.AlertType.INFORMATION, "Sucesso", msg);
    }
    public static void aviso(String msg) {
        alert(Alert.AlertType.WARNING, "Atenção", msg);
    }
    public static boolean confirmacao(String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setHeaderText(null);
        a.setContentText(msg);
        return a.showAndWait().filter(r -> r == ButtonType.OK).isPresent();
    }
    private static void alert(Alert.AlertType tipo, String titulo, String msg) {
        Alert a = new Alert(tipo);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}