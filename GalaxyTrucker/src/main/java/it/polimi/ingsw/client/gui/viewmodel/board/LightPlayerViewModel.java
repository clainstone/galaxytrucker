package it.polimi.ingsw.client.gui.viewmodel.board;

import it.polimi.ingsw.client.gui.ViewModelUpdatableFromPOJO;
import it.polimi.ingsw.model.Board.LightPlayer;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class LightPlayerViewModel implements ViewModelUpdatableFromPOJO<LightPlayer> {

    private final StringProperty playerName = new SimpleStringProperty();
    private final IntegerProperty playerPosition = new SimpleIntegerProperty();

/*================================CONSTRUCTORS AREA==================================*/
    public LightPlayerViewModel() {
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public StringProperty playerNameProperty() {
        return playerName;
    }

    public IntegerProperty playerPositionProperty() {
        return playerPosition;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public void updateFromModel(LightPlayer model) {
        this.playerName.set(model.getPlayerName());
        this.playerPosition.set(model.getPlayerPos());
    }

}
