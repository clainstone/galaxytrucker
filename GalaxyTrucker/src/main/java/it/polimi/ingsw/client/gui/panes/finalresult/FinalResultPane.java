package it.polimi.ingsw.client.gui.panes.finalresult;


import it.polimi.ingsw.client.LocalModel;
import it.polimi.ingsw.client.gui.GUIClientController;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.ScoreBoard;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;

import java.util.ArrayList;

public class FinalResultPane extends StackPane {

    private final String RED = "\u001B[31m";
    private final String GREEN = "\u001B[32m";
    private final String YELLOW = "\u001B[33m";
    private final String BLUE = "\u001B[34m";
    private final String PURPLE = "\u001B[35m";
    private final String CYAN = "\u001B[36m";
    private final String WHITE = "\u001B[37m";
    private final String RESET = "\u001B[0m";
    private Pane finalResultPane;

/*================================CONSTRUCTORS AREA==================================*/
    public FinalResultPane() {
        finalResultPane = createFinalResultsNode();
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public void show() {
        createDialog(finalResultPane);
    }

    private Pane createFinalResultsNode() {
        final String TROPHY_EMOJI = "🏆";

        VBox mainContainer = new VBox(15);
        mainContainer.setPadding(new Insets(20));

        Label title = new Label("GAME RESULTS:");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        title.setTextFill(Color.DARKBLUE);
        mainContainer.getChildren().add(title);

        ArrayList<Player> players = new ArrayList<>(LocalModel.getInstance().getGame().getActivePlayerList());
        players.addAll(LocalModel.getInstance().getGame().getDefeatedPlayersList());

        for (Player player : players) {
            if (player != null) {
                VBox playerInfoBox = new VBox(5);
                playerInfoBox.setPadding(new Insets(10, 0, 0, 0));

                ScoreBoard scoreBoard = player.getScoreBoard();
                String rocketInfo = "🚀";

                Label playerNameLabel = new Label(player.getNickname() + ": " + rocketInfo);
                playerNameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));

                VBox scoreDetails = new VBox(2);
                scoreDetails.setPadding(new Insets(0, 0, 0, 20));
                scoreDetails.getChildren().addAll(
                        new Label("Credits from adventure cards: " + scoreBoard.getCreditsFromCards()),
                        new Label("Credits from selling goods: " + scoreBoard.getCreditsFromSelling()),
                        new Label("Arrival order bonus: " + scoreBoard.getArrivalOrderBonus()),
                        new Label("Lost components: " + scoreBoard.getLostComponents())
                );

                playerInfoBox.getChildren().addAll(playerNameLabel, scoreDetails);

                if (scoreBoard.isWonCutestShip()) {
                    Label prizeLabel = new Label("Won the cutest ship prize! " + TROPHY_EMOJI);
                    prizeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
                    prizeLabel.setTextFill(Color.ORANGE);
                    prizeLabel.setPadding(new Insets(5, 0, 0, 20));
                    playerInfoBox.getChildren().add(prizeLabel);
                }

                mainContainer.getChildren().add(playerInfoBox);
            }
        }

        return mainContainer;
    }

    private void createDialog(Pane pane) {
        Alert alert = new Alert(Alert.AlertType.NONE);
        alert.getDialogPane().setContent(pane);
        alert.getDialogPane().setMinWidth(600);
        alert.getDialogPane().setMinHeight(400);
        alert.initModality(Modality.APPLICATION_MODAL);
        alert.setTitle("GAME RESULTS");
        ButtonType closeButton = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
        alert.getButtonTypes().add(closeButton);
        alert.showAndWait();
        GUIClientController.getInstance().exit();

    }

}
