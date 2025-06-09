package it.polimi.ingsw.client.gui.panes.dialog;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.ParallelTransition;

import java.util.function.Consumer; // For callbacks

/**
 * A custom dialog implemented as a VBox Node, designed to be placed
 * as an overlay on top of a StackPane. It communicates user choices
 * via a BooleanProperty and a callback.
 */
public class CustomDialog extends VBox {

    private final Label messageLabel;
    private final BooleanProperty confirmed = new SimpleBooleanProperty(false);
    private Consumer<Boolean> onDialogCloseCallback;

    private Pane overlayNode;

    public CustomDialog(String message, String yesLabel, String noLabel) {

        this.setAlignment(Pos.CENTER);
        this.setSpacing(20);
        this.setPadding(new Insets(25));
        this.setPrefSize(400, 200);
        this.setStyle("-fx-background-color: #f0f0f0; -fx-border-color: #ccc; -fx-border-width: 2; -fx-background-radius: 8; -fx-border-radius: 8;");

        // --- UI Components ---
        messageLabel = new Label(message);
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(350);
        messageLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #333;");

        HBox buttonBox = new HBox(15); // Spacing between buttons
        buttonBox.setAlignment(Pos.CENTER);

        // Yes Button
        Button yesButton = new Button(yesLabel);
        yesButton.setPrefWidth(120);
        yesButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 5;");
        yesButton.setOnMouseClicked(event -> {
            System.out.println("Yes Button Clicked!");
            confirmed.set(true);
            triggerClose();
        });

        // No Button
        Button noButton = new Button(noLabel);
        noButton.setPrefWidth(120);
        noButton.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 5;");
        noButton.setOnMouseClicked(event -> {
            confirmed.set(false);
            triggerClose();
        });

        buttonBox.getChildren().addAll(yesButton, noButton);

        // Add components to the VBox
        this.getChildren().addAll(messageLabel, buttonBox);

        // Initially hide for animation
        this.setOpacity(0);
        this.setScaleX(0.8);
        this.setScaleY(0.8);
    }


    private void triggerClose() {
        if (onDialogCloseCallback != null) {
            System.out.println("Calling onDialogCloseCallback...");
            onDialogCloseCallback.accept(confirmed.get()); // Notifica listener del risultato
        }
    }


    public void setOnDialogClose(Consumer<Boolean> callback) {
        this.onDialogCloseCallback = callback;
    }


    public BooleanProperty confirmedProperty() {
        return confirmed;
    }


    public void show(StackPane rootStackPane) {
        // Create the overlay specific to this dialog instance
        overlayNode = new Pane();
        overlayNode.setStyle("-fx-background-color: rgba(0, 0, 0, 0.4);");
        overlayNode.setMouseTransparent(false);

        StackPane.setAlignment(this, Pos.CENTER);

        // Add overlay and dialog to the StackPane
        rootStackPane.getChildren().addAll(overlayNode, this);



        // Animate dialog appearance
        FadeTransition fadeIn = new FadeTransition(Duration.millis(300), this);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);

        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(300), this);
        scaleIn.setFromX(0.8);
        scaleIn.setFromY(0.8);
        scaleIn.setToX(1);
        scaleIn.setToY(1);

        ParallelTransition transition = new ParallelTransition(fadeIn, scaleIn);
        transition.play();
    }


    public void hide(StackPane rootStackPane) {
        // Animate dialog disappearance
        FadeTransition fadeOut = new FadeTransition(Duration.millis(200), this);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);

        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(200), this);
        scaleOut.setFromX(1);
        scaleOut.setFromY(1);
        scaleOut.setToX(0.8);
        scaleOut.setToY(0.8);

        ParallelTransition transition = new ParallelTransition(fadeOut, scaleOut);
        transition.setOnFinished(event -> {
            rootStackPane.getChildren().removeAll(this, overlayNode);
            rootStackPane.setDisable(false);
            overlayNode = null;
        });
        transition.play();
    }



    public static void showInfoDialog(StackPane rootStackPane, String title, String message) {
        CustomDialog dialog = new CustomDialog(message, "OK", "");
        dialog.setPrefSize(350, 150); // Smaller size for info dialog

        dialog.setOnDialogClose(confirmed -> {
            dialog.hide(rootStackPane);
        });
        dialog.show(rootStackPane);
    }


    public static void showConfirmationDialog(StackPane rootStackPane, String title, String message, Consumer<Boolean> onConfirm) {
        CustomDialog dialog = new CustomDialog(message, "Yes", "No"); // Yes and No buttons

        dialog.setOnDialogClose(confirmed -> {
            dialog.hide(rootStackPane);
            onConfirm.accept(confirmed);
        });
        dialog.show(rootStackPane);
    }
}