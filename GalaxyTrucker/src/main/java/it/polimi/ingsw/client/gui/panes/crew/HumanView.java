package it.polimi.ingsw.client.gui.panes.crew;

import it.polimi.ingsw.client.gui.viewmodel.crew.HumanViewModel;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

public class HumanView extends Pane {

    private HumanViewModel model;


/*================================CONSTRUCTORS AREA==================================*/
    public HumanView() {
        model = new HumanViewModel();
        Image image = new Image(model.imagePathProperty().get());
        ImageView imageView = new ImageView(image);
        imageView.setPreserveRatio(false);
        imageView.setSmooth(true);
        imageView.setCache(true);

        imageView.fitWidthProperty().bind(this.widthProperty());
        imageView.fitHeightProperty().bind(this.heightProperty());
        this.getChildren().add(imageView);

    }

/*================================PUBBLIC METHODS AREA==================================*/
    public static HumanView createHumanView() {
        return new HumanView();
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public boolean equals(Object obj) {
        if (obj == null) return false;
        if (obj == this) return true;
        if (obj.getClass() != HumanView.class) return false;
        HumanView other = (HumanView) obj;
        return this.model.equals(other.model);
    }

}
