package org.example.motosur;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

// clase principal que inicia la aplicación MotorSur
public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        // carga la ventana principal
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource(
                        "/org/example/motosur/view/main-view.fxml"
                )
        );

        Parent root = loader.load();

        // crea la escena
        Scene scene = new Scene(root);

        // busca y aplica el archivo CSS
        URL archivoCSS = getClass().getResource(
                "/org/example/motosur/css/main.css"
        );

        if (archivoCSS != null) {
            scene.getStylesheets().add(archivoCSS.toExternalForm());
        } else {
            throw new IOException("No se encontró el archivo main.css.");
        }

        // configura la ventana
        stage.setTitle("MotorSur - Gestión de vehículos");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);

        // muestra la ventana
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

