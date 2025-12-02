package org.sys_academico.Utils;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;

public class Alertas {

    public static void mostrarAlerta(String titulo, String mensagem, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    public static void mostrar(String mensagem) {
        mostrarAlerta("Atenção", mensagem, Alert.AlertType.WARNING);
    }

    public static void sucesso(String mensagem) {
        mostrarAlerta("Sucesso", mensagem, Alert.AlertType.INFORMATION);
    }

    public static void erro(String mensagem) {
        mostrarAlerta("Erro", mensagem, Alert.AlertType.ERROR);
    }

    public static boolean confirmar(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
}