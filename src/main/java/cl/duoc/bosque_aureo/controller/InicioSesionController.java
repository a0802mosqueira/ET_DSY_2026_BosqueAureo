package cl.duoc.bosque_aureo.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class InicioSesionController {

    @FXML
    private TextField txtUsuario;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Label lblError;

    @FXML
    private void onIngresar(ActionEvent event) {
        String usuario = txtUsuario.getText() == null ? "" : txtUsuario.getText().trim();
        String password = txtPassword.getText() == null ? "" : txtPassword.getText().trim();

        if (usuario.isEmpty() || password.isEmpty()) {
            lblError.setText("Completa usuario y contraseña.");
            return;
        }

        // Credenciales de prueba (luego se puede conectar a MySQL si lo deseas)
        if ("admin".equals(usuario) && "1234".equals(password)) {
            abrirPantallaPrincipal(event);
        } else {
            lblError.setText("Usuario o contraseña incorrectos.");
            txtPassword.clear();
            txtPassword.requestFocus();
        }
    }

    private void abrirPantallaPrincipal(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/duoc/bosque_aureo/hello-view.fxml")
            );
            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle("Bosque Áureo - Gestión de Arriendos");
            stage.setScene(new Scene(root));
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            lblError.setText("Error al cargar la vista principal: " + e.getMessage());
            e.printStackTrace();
        }
    }
}