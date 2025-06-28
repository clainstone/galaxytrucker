package it.polimi.ingsw.client.gui.viewmodel.board;


import it.polimi.ingsw.model.Board.Dice;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;

public class DiceViewModel {
    private final ConcreteDiceViewModel firstDice;
    private final ConcreteDiceViewModel secondDice;
    private static DiceViewModel instance;
    private BooleanProperty updated = new SimpleBooleanProperty(false);

    private DiceViewModel() {
        firstDice = new ConcreteDiceViewModel();
        secondDice = new ConcreteDiceViewModel();
    }

    public static DiceViewModel getInstance() {
        if (instance == null) {
            instance = new DiceViewModel();
        }
        return instance;
    }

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

}
