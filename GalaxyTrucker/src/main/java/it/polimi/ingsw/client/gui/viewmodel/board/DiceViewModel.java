package it.polimi.ingsw.client.gui.viewmodel.board;


import it.polimi.ingsw.model.Board.Dice;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

public class DiceViewModel {
    private static DiceViewModel instance;
    private final ConcreteDiceViewModel firstDice;
    private final ConcreteDiceViewModel secondDice;
    private BooleanProperty updated = new SimpleBooleanProperty(false);

/*================================CONSTRUCTORS AREA==================================*/
    private DiceViewModel() {
        firstDice = new ConcreteDiceViewModel();
        secondDice = new ConcreteDiceViewModel();
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public ConcreteDiceViewModel firstDice() {
        return firstDice;
    }

    public ConcreteDiceViewModel secondDice() {
        return secondDice;
    }

    public void updateFromModel(Dice model) {
        firstDice.updateFromModel(model.getFirstDice());
        secondDice.updateFromModel(model.getSecondDice());
        updated.set(true);
        updated.setValue(false);
    }

    public BooleanProperty updatedProperty() {
        return updated;
    }

/*================================GETTERS AREA==================================*/
    public static DiceViewModel getInstance() {
        if (instance == null) {
            instance = new DiceViewModel();
        }
        return instance;
    }

}
