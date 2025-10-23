package it.polimi.ingsw.client.gui.panes.flightboard;

import it.polimi.ingsw.client.gui.viewmodel.board.DiceViewModel;
import javafx.scene.control.Alert;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;

public class DiceHBox extends HBox {

    private ImageView imageView1;
    private ImageView imageView2;


/*================================CONSTRUCTORS AREA==================================*/
    public DiceHBox() {
        initializeImages();
        setupLayout();
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public void show() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Dices");
        alert.initModality(Modality.NONE);
        alert.getDialogPane().setContent(this);
        alert.show();
    }

    private void initializeImages() {
        imageView1 = new ImageView(DiceViewModel.getInstance().firstDice().getImage());
        imageView2 = new ImageView(DiceViewModel.getInstance().secondDice().getImage());

        imageView1.setFitWidth(200);
        imageView1.setFitHeight(200);
        imageView1.setPreserveRatio(true);

        imageView2.setFitWidth(200);
        imageView2.setFitHeight(200);
        imageView2.setPreserveRatio(true);
    }

    private void setupLayout() {
        this.getChildren().addAll(imageView1, imageView2);
        this.setSpacing(20);
        this.setAlignment(javafx.geometry.Pos.CENTER);
    }
}
