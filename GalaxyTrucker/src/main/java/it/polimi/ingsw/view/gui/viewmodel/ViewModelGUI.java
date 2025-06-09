package it.polimi.ingsw.view.gui.viewmodel;

import it.polimi.ingsw.network.NetworkTechnology;
import it.polimi.ingsw.view.gui.viewmodel.eventregistry.EventRegistryViewModel;
import it.polimi.ingsw.view.gui.viewmodel.game.GameViewModel;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class ViewModelGUI {
    private static final StringProperty username = new SimpleStringProperty();
    private static final ObjectProperty<NetworkTechnology> netWorkTechnology = new SimpleObjectProperty<>();

    private ViewModelGUI(){

    }

    public void start(){
        GameViewModel.start();
    }



    public static StringProperty usernameProperty(){
        return username;
    }

    public static ObjectProperty<NetworkTechnology> playerIDProperty(){
        return netWorkTechnology;
    }

    public static void updateUsername(String username){
        ViewModelGUI.username.set(username);
    }
}
