package it.polimi.ingsw.client.gui.animation;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.util.Duration;

public class AnimationSetter {

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Configures a hover animation on a node that triggers a scaling effect when the mouse enters its bounds.
     *
     * @param node                 The Node to which the hover animation is applied.
     * @param scaleTransition      The primary ScaleTransition used to perform the scaling animation on mouse entered.
     * @param dualeScaleTransition An optional secondary ScaleTransition that will be stopped if active.
     * @param scaleFactor          The scaling factor to which the node is scaled when the animation is triggered.
     * @throws IllegalStateException if the provided scaleTransition is null.
     */
    public static void onEnterAnimation(Node node, ScaleTransition scaleTransition, ScaleTransition dualeScaleTransition, double scaleFactor) {
        node.setOnMouseEntered(e -> {
            if (scaleTransition != null) {
                scaleTransition.setToX(scaleFactor);
                scaleTransition.setToY(scaleFactor);
                if (dualeScaleTransition != null) dualeScaleTransition.stop();
                scaleTransition.play();
            } else throw new IllegalStateException("ScaleTransition not found");
        });
    }

    /**
     * Configures an exit animation on a node that triggers a scaling effect when the mouse exits its bounds.
     *
     * @param node                 The Node to which the exit animation is applied.
     * @param scaleTransition      The primary ScaleTransition used to perform the scaling animation when the mouse exits.
     * @param dualeScaleTransition An optional secondary ScaleTransition that will be stopped if active.
     * @throws IllegalStateException if the provided scaleTransition is null.
     */
    public static void onExitAnimation(Node node, ScaleTransition scaleTransition, ScaleTransition dualeScaleTransition) {
        node.setOnMouseExited(e -> {
            if (scaleTransition != null) {
                scaleTransition.setToX(1);
                scaleTransition.setToY(1);
                if (dualeScaleTransition != null) dualeScaleTransition.stop();
                scaleTransition.play();
            } else throw new IllegalStateException("ScaleTransition not found");
        });
    }


    public static void onPressedAnimation(Node node, double opacityReduction) {
        node.setOnMousePressed((e) -> {
            double opacity = node.getOpacity();
            node.setOpacity(opacity * opacityReduction);
        });
    }

    public static void onReleasedAnimation(Node node) {
        node.setOnMouseReleased((e) -> {
            node.setOpacity(1);
        });
    }

    public static void labelAnimation(Pane node, Label label) {
        label.setOpacity(0);
        FadeTransition fadeIn = new FadeTransition(Duration.millis(300), label);
        FadeTransition fadeOut = new FadeTransition(Duration.millis(300), label);
        PauseTransition pauseTransition = new PauseTransition(Duration.millis(3000));
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        node.getChildren().add(label);
        fadeIn.setOnFinished((e) -> {
            pauseTransition.setOnFinished((e1) -> {
                fadeOut.setOnFinished((e2) -> {
                    node.getChildren().remove(label);
                });
                fadeOut.play();
            });
            pauseTransition.play();

        });
        fadeIn.play();
    }

    public static FadeTransition getFadeInTransition(Node node, double duration) {
        FadeTransition fadeIn = new FadeTransition(Duration.millis(duration), node);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        return fadeIn;
    }

    public static FadeTransition getFadeOutTransition(Node node, double duration) {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(duration), node);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        return fadeOut;
    }

}





