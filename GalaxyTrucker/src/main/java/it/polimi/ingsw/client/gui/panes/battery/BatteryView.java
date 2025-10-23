package it.polimi.ingsw.client.gui.panes.battery;

import it.polimi.ingsw.client.gui.AppConstants;
import it.polimi.ingsw.client.gui.viewmodel.battery.BatteryViewModel;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

public class BatteryView extends Pane {

    private BatteryViewModel model;

/*================================CONSTRUCTORS AREA==================================*/
    public BatteryView() {
        model = new BatteryViewModel();
        Image image = new Image(model.imagePathProperty().get());
        ImageView imageView = new ImageView(image);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        imageView.setCache(true);


        imageView.setFitWidth(AppConstants.BATTERY_WIDTH);
        imageView.setFitHeight(AppConstants.BATTERY_HEIGHT);

        getChildren().add(imageView);

    }


/*================================PUBBLIC METHODS AREA==================================*/
    public static BatteryView createBatteryView() {
        return new BatteryView();
    }


/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public boolean equals(Object obj) {
        if (obj == null) return false;
        if (obj == this) return true;
        if (obj.getClass() != BatteryView.class) return false;
        BatteryView other = (BatteryView) obj;
        return this.model.equals(other.model);
    }


}
