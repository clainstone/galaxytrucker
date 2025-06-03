package it.polimi.ingsw.view.gui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class HelloWorld extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Crea un'etichetta (Label) con il testo "Hello, JavaFX!"
        Label helloLabel = new Label("Hello, JavaFX!");

        // Crea un layout StackPane. Questo layout impila i nodi uno sopra l'altro,
        // centrando il figlio principale di default.
        StackPane root = new StackPane();
        root.getChildren().add(helloLabel); // Aggiunge l'etichetta al layout

        // Crea una scena (Scene) con il layout radice e le dimensioni specificate.
        // Una scena è un contenitore per tutti i contenuti della tua applicazione.
        Scene scene = new Scene(root, 300, 200);

        // Imposta il titolo della finestra (Stage).
        primaryStage.setTitle("My First JavaFX App");

        // Imposta la scena per lo stage principale.
        primaryStage.setScene(scene);

        // Mostra lo stage.
        primaryStage.show();
    }

    public static void main(String[] args) {
        // Il metodo launch() avvia l'applicazione JavaFX.
        // Questo è il modo standard per avviare un'applicazione JavaFX.
        launch(args);
    }
}
