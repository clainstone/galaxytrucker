package it.polimi.ingsw.client.gui.viewmodel.board;

import it.polimi.ingsw.model.Board.ConcreteDice;
import it.polimi.ingsw.client.gui.ViewModelUpdatableFromPOJO;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

public class ConcreteDiceViewModel implements ViewModelUpdatableFromPOJO<ConcreteDice> {

    private final IntegerProperty currValue = new SimpleIntegerProperty(1);


    public ConcreteDiceViewModel() {

    }

    @Override
    public void updateFromModel(ConcreteDice pojo) {
        currValue.set(pojo.getValue());
    }
}
