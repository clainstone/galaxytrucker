package it.polimi.ingsw.view.gui.viewmodel.board;


import it.polimi.ingsw.model.Board.Dice;
import it.polimi.ingsw.view.gui.ViewModelUpdatableFromPOJO;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

public class DiceViewModel implements ViewModelUpdatableFromPOJO<Dice> {

    private final IntegerProperty currValue = new SimpleIntegerProperty();

    public DiceViewModel() {

    }

    public IntegerProperty currValueProperty() {
        return currValue;
    }

    @Override
    public void updateFromModel(Dice model) {
        this.currValue.set(model.getCurrValue());
    }

}
