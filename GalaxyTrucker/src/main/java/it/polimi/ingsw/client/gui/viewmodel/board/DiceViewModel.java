package it.polimi.ingsw.client.gui.viewmodel.board;


import it.polimi.ingsw.model.Board.Dice;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

public class DiceViewModel {

    private static final ObjectProperty<ConcreteDiceViewModel> firstDice = new SimpleObjectProperty<>();
    private static final ObjectProperty<ConcreteDiceViewModel> secondDice = new SimpleObjectProperty<>();

    public DiceViewModel() {

    }


    public static void updateFromModel(Dice model) {
        firstDice.get().updateFromModel(model.getFirstDice());
        secondDice.get().updateFromModel(model.getSecondDice());
    }

}
