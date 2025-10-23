package it.polimi.ingsw.client.gui.viewmodel.goods;

import it.polimi.ingsw.model.Goods.GoodsColor;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class GoodsViewModel {

    private final String prefix = "/graphic/goods";

    private final String redImagePath = getClass().getResource(prefix + "/red.png").toString();
    private final String blueImagePath = getClass().getResource(prefix + "/blue.png").toString();
    private final String greenImagePath = getClass().getResource(prefix + "/green.png").toString();
    private final String yellowImagePath = getClass().getResource(prefix + "/yellow.png").toString();

    private final StringProperty imagePath = new SimpleStringProperty();

/*================================CONSTRUCTORS AREA==================================*/
    public GoodsViewModel(GoodsColor color) {
        switch (color) {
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

/*================================PUBBLIC METHODS AREA==================================*/
    public StringProperty imagePathProperty() {
        return imagePath;
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || o.getClass() != this.getClass()) return false;
        GoodsViewModel other = (GoodsViewModel) o;
        return this.imagePath.get().equals(other.imagePath.get());
    }

    @Override
    public int hashCode() {
        return imagePath.get() != null ? imagePath.get().hashCode() : 0;
    }


}
