package it.polimi.ingsw.client.gui.viewmodel;

import it.polimi.ingsw.client.gui.viewmodel.game.GameViewModel;
import it.polimi.ingsw.network.NetworkTechnology;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class ViewModelGUI {
    private static ViewModelGUI instance;

    private final StringProperty username = new SimpleStringProperty();
    private final ObjectProperty<NetworkTechnology> netWorkTechnology = new SimpleObjectProperty<>();

    private ViewModelGUI() {
    }

    public static ViewModelGUI getInstance() {
        if (instance == null) {
            instance = new ViewModelGUI();
        }
        return instance;
    }

    public void start() {
        GameViewModel.start();
    }

    public StringProperty usernameProperty() {
        return username;
    }

    public ObjectProperty<NetworkTechnology> playerIDProperty() {
        return netWorkTechnology;
    }

    public void updateUsername(String username) {
        ViewModelGUI.getInstance().username.set(username);
    }
}
