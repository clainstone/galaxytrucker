package it.polimi.ingsw.client.gui.panes.debug;

import it.polimi.ingsw.client.gui.viewmodel.components.ComponentPoolViewModel;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DialogPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;


public class DebugPane extends StackPane {

    private VBox root;
    private TextField textField;
    private double SCALING_FACTOR = 0.5;
    private String lastId;

    public DebugPane() {

        textField = new TextField();
        root = new VBox();
        root.minWidthProperty().bind(this.widthProperty().multiply(SCALING_FACTOR));
        root.minHeightProperty().bind(this.heightProperty().multiply(SCALING_FACTOR));

        Button submitButton = new Button("Submit");
        submitButton.setOnAction(e -> {
            try {
                String id = textField.getText();
                int integer = Integer.parseInt(id);
                if (integer > 0 && integer < 156) {
                    lastId = id;
                    Alert dialog = new Alert(Alert.AlertType.INFORMATION, "ID: " + id);
                    dialog.setGraphic( ComponentPoolViewModel.getInstance().getViewById(id));
                    dialog.initModality(Modality.NONE);
                    dialog.showAndWait();
                } else {
                    Alert dialog = new Alert(Alert.AlertType.ERROR, "Invalid ID");
                    dialog.showAndWait();
                }
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Invalid ID").showAndWait();
            }
        });

        Button next = new Button();
        next.setOnAction((e)->{
            int lastIdInt = Integer.parseInt(lastId);
            lastIdInt++;
            lastId = Integer.toString(lastIdInt);
            Alert dialog = new Alert(Alert.AlertType.INFORMATION, "ID: " + lastIdInt);
            dialog.setGraphic( ComponentPoolViewModel.getInstance().getViewById(Integer.toString(lastIdInt)));
            dialog.initModality(Modality.NONE);
            dialog.showAndWait();
        });

        root.getChildren().addAll(textField,submitButton, next);
        this.getChildren().add(root);
    }


}
