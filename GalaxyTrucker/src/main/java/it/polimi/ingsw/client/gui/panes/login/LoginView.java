package it.polimi.ingsw.client.gui.panes.login;

import it.polimi.ingsw.client.gui.panes.dialog.CustomDialog;
import it.polimi.ingsw.client.gui.panes.View;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;

import java.util.function.Consumer;

public class LoginView implements View {

    private final StackPane root = new StackPane();

    public LoginView() {
        LoginPane loginPane = new LoginPane();
        root.getChildren().add(loginPane);
    }

    @Override
    public Pane getRoot(){
        return root;
    }

    @Override
    public void showConfirmationDialog(String title, String message, Consumer<Boolean> onConfirm) {
        CustomDialog.showConfirmationDialog(root, title, message, onConfirm);
    }


}
