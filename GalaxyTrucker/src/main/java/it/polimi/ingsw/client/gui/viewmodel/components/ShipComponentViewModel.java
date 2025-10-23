package it.polimi.ingsw.client.gui.viewmodel.components;

import it.polimi.ingsw.client.gui.ViewModelUpdatableFromPOJO;
import it.polimi.ingsw.client.gui.panes.component.ShipComponentView;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.LoadType;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.model.components.Side;
import javafx.beans.property.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.URL;

public abstract class ShipComponentViewModel implements ViewModelUpdatableFromPOJO<ShipComponent> {
    private final static Logger logger = LogManager.getLogger(ShipComponentViewModel.class);

    private final StringProperty id = new SimpleStringProperty();
    private final ObjectProperty<Side> north = new SimpleObjectProperty<>();
    private final ObjectProperty<Side> south = new SimpleObjectProperty<>();
    private final ObjectProperty<Side> east = new SimpleObjectProperty<>();
    private final ObjectProperty<Side> west = new SimpleObjectProperty<>();
    private final ObjectProperty<Coordinates> coordinates = new SimpleObjectProperty<>();
    private final ObjectProperty<LoadType> loadType = new SimpleObjectProperty<>();
    private final StringProperty name = new SimpleStringProperty();
    private final BooleanProperty isSoldered = new SimpleBooleanProperty();
    private final BooleanProperty canBePutBack = new SimpleBooleanProperty();
    private final IntegerProperty rotationAngle = new SimpleIntegerProperty();
    // Specific property to hold the image path, determined by LocalModel logic
    private final StringProperty imagePath = new SimpleStringProperty();
    private final URL backImagePath = getClass().getResource("/graphic/tiles/GT-new_tiles_16_for web157.jpg");
    private ShipComponent componentModel;

/*================================CONSTRUCTORS AREA==================================*/
    public ShipComponentViewModel(String imagePath, String id) {
        this.imagePath.set(imagePath);
        this.id.set(id);
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public StringProperty idProperty() {
        return id;
    }

    public ObjectProperty<Side> northProperty() {
        return north;
    }

    public ObjectProperty<Side> southProperty() {
        return south;
    }

    public ObjectProperty<Side> eastProperty() {
        return east;
    }

    public ObjectProperty<Side> westProperty() {
        return west;
    }

    public ObjectProperty<Coordinates> coordinatesProperty() {
        return coordinates;
    }

    public ObjectProperty<LoadType> loadTypeProperty() {
        return loadType;
    }

    public StringProperty nameProperty() {
        return name;
    }

    public BooleanProperty isSolderedProperty() {
        return isSoldered;
    }

    public BooleanProperty canBePutBackProperty() {
        return canBePutBack;
    }

    public StringProperty imagePathProperty() {
        return imagePath;
    }

    public IntegerProperty rotationAngleProperty() {
        return rotationAngle;
    }

/*================================GETTERS AREA==================================*/
    public String getBackImagePath() {
        return backImagePath.toString();
    }

    public abstract ShipComponentView getView();

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public void updateFromModel(ShipComponent shipComponent) {
        this.componentModel = shipComponent;
        this.id.set(shipComponent.getId());
        this.north.set(shipComponent.getNorth());
        this.south.set(shipComponent.getSouth());
        this.east.set(shipComponent.getEast());
        this.west.set(shipComponent.getWest());
        this.coordinates.set(shipComponent.getCoordinates());
        this.loadType.set(shipComponent.getLoadType());
        this.name.set(shipComponent.getName());
        this.isSoldered.set(shipComponent.getIsSoldered());
        this.canBePutBack.set(shipComponent.canBePutBack());
        this.rotationAngle.set(shipComponent.getRotationAngle());
    }

    @Override
    public boolean equals(Object o) {
        if (o == null) return false;
        if (o == this) return true;
        if (o.getClass() != this.getClass()) return false;
        ShipComponentViewModel other = (ShipComponentViewModel) o;
        return this.id.get().equals(other.id.get());
    }

    @Override
    public int hashCode() {
        return this.id.get().hashCode();
    }

}
