package it.polimi.ingsw.client.gui.viewmodel.board;


import it.polimi.ingsw.model.Board.Dice;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

public class DiceViewModel {
    private static final ObjectProperty<ConcreteDiceViewModel> firstDice = new SimpleObjectProperty<>();
    private static final ObjectProperty<ConcreteDiceViewModel> secondDice = new SimpleObjectProperty<>();
    private static DiceViewModel instance;

    private DiceViewModel() {
        firstDice.set(new ConcreteDiceViewModel());
        secondDice.set(new ConcreteDiceViewModel());
    }

    public static DiceViewModel getInstance() {
        if (instance == null) {
            instance = new DiceViewModel();
        }
        return instance;
    }


    public void updateFromModel(Dice model) {
        firstDice.get().updateFromModel(model.getFirstDice());
        secondDice.get().updateFromModel(model.getSecondDice());
    }

}
