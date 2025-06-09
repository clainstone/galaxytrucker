package it.polimi.ingsw.view.gui.viewmodel.board;


import it.polimi.ingsw.model.Board.Dice;
import it.polimi.ingsw.view.gui.ViewModelUpdatableFromPOJO;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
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
