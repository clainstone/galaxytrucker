package it.polimi.ingsw.client.gui.viewmodel.goods;

import it.polimi.ingsw.model.Goods.GoodsColor;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class GoodsViewModel {

    private final String prefix = "graphic/goods";

    private final String redImagePath = prefix+"/red.png";
    private final String blueImagePath = prefix+"/blue.png";
    private final String greenImagePath = prefix+"/green.png";
    private final String yellowImagePath = prefix+"/yellow.png";

    private final StringProperty imagePath = new SimpleStringProperty();

    public GoodsViewModel(GoodsColor color) {
        switch (color){
            case BLUE -> {
                imagePath.set(blueImagePath);
            }
            case GREEN -> {
                imagePath.set(greenImagePath);
            }
            case RED -> {
                imagePath.set(redImagePath);
            }
            case YELLOW -> {
                imagePath.set(yellowImagePath);
            }
        }
    }

    public StringProperty imagePathProperty(){
        return imagePath;
    }
}
