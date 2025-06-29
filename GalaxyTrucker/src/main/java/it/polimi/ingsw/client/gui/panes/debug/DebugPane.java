package it.polimi.ingsw.client.gui.panes.debug;

import it.polimi.ingsw.client.gui.panes.card.CardView;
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
    private double SCALING_FACTOR = 0.5;
    private String lastId;

    public DebugPane() {
        root = new VBox();
        root.minWidthProperty().bind(this.widthProperty().multiply(SCALING_FACTOR));
        root.minHeightProperty().bind(this.heightProperty().multiply(SCALING_FACTOR));

        Button button = new Button("Show");
        button.setMinWidth(100);
        button.setMinHeight(50);
        button.setOnAction(e -> {
            try{
                for(int i=1;i<=40;i++){
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle(Integer.toString(i) + " Card" );
                    alert.getDialogPane().setContent(CardView.createCardView(Integer.toString(i)));
                    alert.show();
                }
            } catch (Exception ignored) {
                ignored.printStackTrace();
            }
        });
        root.getChildren().addAll( button);
        this.getChildren().add(root);
    }


}
