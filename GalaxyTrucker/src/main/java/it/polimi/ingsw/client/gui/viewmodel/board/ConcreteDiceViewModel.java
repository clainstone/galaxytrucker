package it.polimi.ingsw.client.gui.viewmodel.board;

import it.polimi.ingsw.model.Board.ConcreteDice;
import it.polimi.ingsw.client.gui.ViewModelUpdatableFromPOJO;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.scene.image.Image;

import java.net.URL;
import java.util.HashMap;

public class ConcreteDiceViewModel implements ViewModelUpdatableFromPOJO<ConcreteDice> {

    private final IntegerProperty currValue = new SimpleIntegerProperty(1);
    private final String prefix = "/graphic/dice";
    private final HashMap<Integer, String> diceImages = new HashMap<>();

    public ConcreteDiceViewModel() {
        diceImages.put(1, prefix+"/1.png");
        diceImages.put(2, prefix+"/2.png");
        diceImages.put(3, prefix+"/3.png");
        diceImages.put(4, prefix+"/4.png");
        diceImages.put(5, prefix+"/5.png");
        diceImages.put(6, prefix+"/6.png");
    }

    public IntegerProperty currValueProperty() {
        return currValue;
    }

    public Image getImage(){
        return new Image(getClass().getResource(diceImages.get(currValue.get())).toExternalForm());
    }

    @Override
    public void updateFromModel(ConcreteDice pojo) {
        currValue.set(pojo.getValue());
    }
}
