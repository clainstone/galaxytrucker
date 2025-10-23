package it.polimi.ingsw.client.gui.panes.imageregistry;

import it.polimi.ingsw.client.gui.panes.component.ItemPaneType;
import it.polimi.ingsw.client.gui.viewmodel.battery.BatteryViewModel;
import it.polimi.ingsw.client.gui.viewmodel.crew.AlienViewModel;
import it.polimi.ingsw.client.gui.viewmodel.crew.HumanViewModel;
import it.polimi.ingsw.client.gui.viewmodel.goods.GoodsViewModel;
import it.polimi.ingsw.client.gui.viewmodel.rocket.RocketViewModel;
import it.polimi.ingsw.model.Crew.AlienColor;
import it.polimi.ingsw.model.Goods.GoodsColor;
import it.polimi.ingsw.model.Player.RocketColor;
import javafx.scene.image.Image;

import java.util.HashMap;

public class ImageRegistry {

    private static ImageRegistry instance;
    private HashMap<ItemPaneType, Image> imagesMap;

/*================================CONSTRUCTORS AREA==================================*/
    private ImageRegistry() {
        imagesMap = new HashMap<>();

        for (GoodsColor color : GoodsColor.values()) {
            GoodsViewModel model = new GoodsViewModel(color);
            Image image = new Image(model.imagePathProperty().get());
            ItemPaneType itemPaneType = getItemPaneType(color);
            if (itemPaneType != null) imagesMap.put(itemPaneType, image);
        }

        for (RocketColor rocketColor : RocketColor.values()) {
            RocketViewModel rocketViewModel = new RocketViewModel(rocketColor);
            Image image = new Image(rocketViewModel.imagePathProperty().get());
            ItemPaneType itemPaneType = getItemPaneType(rocketColor);
            if (itemPaneType != null) imagesMap.put(itemPaneType, image);
        }

        BatteryViewModel batteryViewModel = new BatteryViewModel();
        Image image = new Image(batteryViewModel.imagePathProperty().get());
        imagesMap.put(ItemPaneType.BATTERY, image);

        AlienViewModel alienViewModel = new AlienViewModel(AlienColor.PURPLE);
        Image image1 = new Image(alienViewModel.imagePathProperty().get());
        imagesMap.put(ItemPaneType.PURPLE_ALIEN, image1);

        alienViewModel = new AlienViewModel(AlienColor.BROWN);
        Image image2 = new Image(alienViewModel.imagePathProperty().get());
        imagesMap.put(ItemPaneType.BROWN_ALIEN, image2);

        HumanViewModel humanViewModel = new HumanViewModel();
        Image image3 = new Image(humanViewModel.imagePathProperty().get());
        imagesMap.put(ItemPaneType.HUMAN, image3);
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public Image getImage(ItemPaneType itemPaneType) {
        return imagesMap.get(itemPaneType);
    }

/*================================GETTERS AREA==================================*/
    public static ImageRegistry getInstance() {
        if (instance == null)
            instance = new ImageRegistry();
        return instance;
    }

    private ItemPaneType getItemPaneType(GoodsColor color) {
        switch (color) {
            case RED:
                return ItemPaneType.RED_GOOD;
            case BLUE:
                return ItemPaneType.BLUE_GOOD;
            case GREEN:
                return ItemPaneType.GREEN_GOOD;
            case YELLOW:
                return ItemPaneType.YELLOW_GOOD;
            default:
                return null;
        }
    }

    private ItemPaneType getItemPaneType(RocketColor color) {
        switch (color) {
            case RED:
                return ItemPaneType.RED_ROCKET;
            case BLUE:
                return ItemPaneType.BLUE_ROCKET;
            case GREEN:
                return ItemPaneType.GREEN_ROCKET;
            case YELLOW:
                return ItemPaneType.YELLOW_ROCKET;
            default:
                return null;
        }
    }

}
