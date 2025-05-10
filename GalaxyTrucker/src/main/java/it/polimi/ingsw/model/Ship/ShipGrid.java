package it.polimi.ingsw.model.Ship;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.exceptions.BusyException;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.OutOfBoundException;
import it.polimi.ingsw.exceptions.*;

import it.polimi.ingsw.model.Crew.Alien;
import it.polimi.ingsw.model.Crew.AlienColor;
import it.polimi.ingsw.model.Crew.CrewMember;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Goods.GoodsColor;
import it.polimi.ingsw.model.components.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Optional;

/**
 *
 */
@JsonIgnoreProperties(value = {"ship"})
public class ShipGrid implements Serializable {
    private ArrayList<ArrayList<Optional<ShipComponent>>> configuration;
    private transient Ship ship;
    private final int height;
    private final int width;
    private ArrayList<ArrayList<Boolean>> forbiddenCoordinates;
    private static Logger logger = LogManager.getLogger(ShipGrid.class);

    public ShipGrid(Ship ship, boolean isTrialGame) {
        this.ship = ship;
        this.width = 7;
        this.height = 5;
        initializeForbiddenCoordinates(isTrialGame);
        configuration = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            ArrayList<Optional<ShipComponent>> components = new ArrayList<>();
            for (int x = 0; x < width; x++) {
                components.add(Optional.empty());
            }
            configuration.add(components);
        }
    }

    public ShipGrid() {
        this.width = 7;
        this.height = 5;
        configuration = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            ArrayList<Optional<ShipComponent>> components = new ArrayList<>();
            for (int x = 0; x < width; x++) {
                components.add(Optional.empty());
            }
            configuration.add(components);
        }
        forbiddenCoordinates = new ArrayList<>();
        initializeForbiddenCoordinates(false); //di default e' falso
    }

    public int getNumOfComponents() {
        int counter = 0;
        for (ArrayList<Optional<ShipComponent>> row : configuration) {
            for (Optional<ShipComponent> component : row) {
                if (component.isPresent()) {
                    counter++;
                }
            }
        }
        return counter;
    }

    public Ship getShip() {
        return ship;
    }

    public ArrayList<ArrayList<Optional<ShipComponent>>> getConfiguration() {
        return configuration;
    }

    public void setConfiguration(ArrayList<ArrayList<Optional<ShipComponent>>> configuration) {
        this.configuration = configuration;
    }

    public boolean isCoordinateLegal(Coordinates coordinates) {
        return forbiddenCoordinates.get(coordinates.getY()).get(coordinates.getX());
    }

    public Optional<ShipComponent> getComponentAt(Coordinates coordinates) throws InvalidIndexException {
        int x = coordinates.getX();
        int y = coordinates.getY();
        if (x < 0 || x >= width || y < 0 || y >= height) {
            throw new InvalidIndexException("Invalid coordinates");
        }
        return configuration.get(y).get(x);
    }

    public void setComponentAt(Coordinates coordinates, ShipComponent component) throws BusyException, InvalidIndexException {
        int x = coordinates.getX();
        int y = coordinates.getY();
        if (x < 0 || x >= width || y < 0 || y >= height) {
            throw new InvalidIndexException("Invalid coordinates");
        }
        if (configuration.get(y).get(x).isPresent()) {
            throw new BusyException("Busy coordinates");
        }
        configuration.get(y).set(x, Optional.of(component));
        component.setCoordinates(coordinates);

        if (component.getLoadType() == LoadType.HUMAN) {
            ((Cabin) component).connectToNearbyModules(this);
        }
        if (component.getLoadType() == LoadType.ALIEN) {
            ((AlienModule) component).connectToNearbyCabins(this);
        }
    }

    public ArrayList<Cabin> getCabins() {
        ArrayList<Cabin> listOfCabins = new ArrayList<>();
        for (ArrayList<Optional<ShipComponent>> row : configuration) {
            for (Optional<ShipComponent> optComponent : row) {
                if (optComponent.isPresent() && optComponent.get().getLoadType() == LoadType.HUMAN) {
                    listOfCabins.add((Cabin) optComponent.get());
                }
            }
        }
        return listOfCabins;
    }

    public ArrayList<CargoBay> getCargoBays() {
        ArrayList<CargoBay> cargoBays = new ArrayList<>();
        for (ArrayList<Optional<ShipComponent>> row : configuration) {
            for (Optional<ShipComponent> optComponent : row) {
                if (optComponent.isPresent() && optComponent.get().getLoadType() == LoadType.GOODS) {
                    cargoBays.add((CargoBay) optComponent.get());
                }
            }
        }
        return cargoBays;
    }

    public ArrayList<Battery> getBatteriesContainer() {
        ArrayList<Battery> batteries = new ArrayList<>();
        for (ArrayList<Optional<ShipComponent>> row : configuration) {
            for (Optional<ShipComponent> optComponent : row) {
                if (optComponent.isPresent() && optComponent.get().getLoadType() == LoadType.BATTERY) {
                    batteries.add((Battery) optComponent.get());
                }
            }
        }
        return batteries;
    }

    public ArrayList<Engine> getEngines() {
        ArrayList<Engine> engines = new ArrayList<>();
        for (ArrayList<Optional<ShipComponent>> row : configuration) {
            for (Optional<ShipComponent> optComponent : row) {
                if (optComponent.isPresent() && optComponent.get().getLoadType() == LoadType.ENGINE) {
                    engines.add((Engine) optComponent.get());
                }
            }
        }
        return engines;
    }

    public ArrayList<Shield> getShields() {
        ArrayList<Shield> shields = new ArrayList<>();
        for (ArrayList<Optional<ShipComponent>> row : configuration) {
            for (Optional<ShipComponent> optComponent : row) {
                if (optComponent.isPresent() && optComponent.get().getLoadType() == LoadType.SHIELD) {
                    shields.add((Shield) optComponent.get());
                }
            }
        }
        return shields;
    }

    public ArrayList<Cannon> getCannons() {
        ArrayList<Cannon> cannons = new ArrayList<>();
        for (ArrayList<Optional<ShipComponent>> row : configuration) {
            for (Optional<ShipComponent> optComponent : row) {
                if (optComponent.isPresent() && optComponent.get().getLoadType() == LoadType.CANNON) {
                    cannons.add((Cannon) optComponent.get());
                }
            }
        }
        return cannons;
    }

    public ShipComponent removeComponentAt(Coordinates coordinates) throws EmptyCoordinatesException, SolderedComponentException, InvalidIndexException {
        int x = coordinates.getX();
        int y = coordinates.getY();
        if (x < 0 || x >= width || y < 0 || y >= height) {
            throw new InvalidIndexException("Invalid coordinates");
        }
        Optional<ShipComponent> optionalShipComponent = configuration.get(y).get(x);
        if (optionalShipComponent.isEmpty()) {
            throw new EmptyCoordinatesException("Empty coordinates, not available");
        }
        if (optionalShipComponent.get().getIsSoldered()) {
            throw new SolderedComponentException("Soldered components cannot be removed");
        }
        configuration.get(x).set(y, Optional.empty());
        return optionalShipComponent.get();
    }

    public void rotateComponentAt(Coordinates coordinates, RotateDirection direction, int angle) throws SolderedComponentException, EmptyCoordinatesException, InvalidIndexException {
        Optional<ShipComponent> component = getComponentAt(coordinates);
        if (component.isEmpty()) {
            throw new EmptyCoordinatesException("Empty coordinates, not available");
        }
        if (component.get().getIsSoldered()) {
            throw new SolderedComponentException("Soldered components cannot be removed");
        }
        int counter = angle / 90;
        for (int i = 0; i < counter; i++) {
            component.get().rotate(direction);
        }
    }

    public ArrayList<ArrayList<Boolean>> getForbiddenCoordinates() {
        return forbiddenCoordinates;
    }

    /**
     * This method is used to create the grid associated with player's ship
     *
     * @param isTrialGame specify if this is a trial game
     */
    public void initializeForbiddenCoordinates(boolean isTrialGame) {
        ArrayList<ArrayList<Boolean>> res;
        if (isTrialGame) {
            Boolean[][] startValues = {
                    {true, true, true, false, true, true, true},
                    {true, true, false, false, false, true, true},
                    {true, false, false, false, false, false, true},
                    {true, false, false, false, false, false, true},
                    {true, false, false, true, false, false, true}};
            res = new ArrayList<>();
            for (Boolean[] level1 : startValues) {
                ArrayList<Boolean> list = new ArrayList<>(Arrays.asList(level1));
                res.add(list);
            }
        } else {
            Boolean[][] startValues = {
                    {true, true, false, true, false, true, true},
                    {true, false, false, false, false, false, true},
                    {false, false, false, false, false, false, false},
                    {false, false, false, false, false, false, false},
                    {false, false, false, true, false, false, false}
            };
            res = new ArrayList<>();
            for (Boolean[] level1 : startValues) {
                ArrayList<Boolean> list = new ArrayList<>(Arrays.asList(level1));
                res.add(list);
            }
        }
        forbiddenCoordinates = res;
    }

    /**
     * This method is used to retrieve the component at north to the given parameter
     *
     * @param component the component whose position I want to know
     * @return the component at north
     * @throws OutOfBoundException if the given param is in the northernmost row
     * @author Alessandro Palliccia
     */
    public Optional<ShipComponent> getNorthComponent(ShipComponent component) throws OutOfBoundException {
        if (!notAdjacentToNorthBorder(component)) {
            throw new OutOfBoundException("North component is out of bounds");
        }
        return getConfiguration().get(component.getCoordinates().getY() - 1).get(component.getCoordinates().getX());
    }

    /**
     * This method is used to retrieve the component at east to the given parameter
     *
     * @param component the component whose position I want to know
     * @return the component at east
     * @throws OutOfBoundException if the given param is in the easternmost row
     * @author Alessandro Palliccia
     */
    public Optional<ShipComponent> getEastComponent(ShipComponent component) throws OutOfBoundException {
        if (!notAdjacentToEastBorder(component)) {
            throw new OutOfBoundException("East component is out of bounds");
        }
        return getConfiguration().get(component.getCoordinates().getY()).get(component.getCoordinates().getX() + 1);
    }

    /**
     * This method is used to retrieve the component at south to the given parameter
     *
     * @param component the component whose position I want to know
     * @return the component at south
     * @throws OutOfBoundException if the given param is in the southernmost row
     * @author Alessandro Palliccia
     */
    public Optional<ShipComponent> getSouthComponent(ShipComponent component) throws OutOfBoundException {
        if (!notAdjacentToSouthBorder(component)) {
            throw new OutOfBoundException("South component is out of bounds");
        }
        return getConfiguration().get(component.getCoordinates().getY() + 1).get(component.getCoordinates().getX());
    }

    /**
     * This method is used to retrieve the component at west to the given parameter
     *
     * @param component the component whose position I want to know
     * @return the component at west
     * @throws OutOfBoundException if the given param is in the westernmost row
     * @author Alessandro Palliccia
     */
    public Optional<ShipComponent> getWestComponent(ShipComponent component) throws OutOfBoundException {
        if (!notAdjacentToWestBorder(component)) {
            throw new OutOfBoundException("West component is out of bounds");
        }
        return getConfiguration().get(component.getCoordinates().getY()).get(component.getCoordinates().getX() - 1);
    }

    /**
     * This method is used to know if the component is right under the top side of the ship board (so if a components got Y=0)
     *
     * @param component the component to be checked
     * @return true if the parameter is not right under the top side of the ship board
     * @author Alessandro Palliccia
     */
    public boolean notAdjacentToNorthBorder(ShipComponent component) {
        return component.getCoordinates().getY() > 0;
    }

    /**
     * This method is used to know if the component is right to the right the left side of the ship board (so if a components got X=0)
     *
     * @param component the component to be checked
     * @return true if the parameter is not right to the right of the left side of the ship board
     * @author Alessandro Palliccia
     */
    public boolean notAdjacentToWestBorder(ShipComponent component) {
        return component.getCoordinates().getX() > 0;
    }

    /**
     * This method is used to know if the component is right to top the bottom side of the ship board (so if a components got Y=height-1)
     *
     * @param component the component to be checked
     * @return true if the parameter is not right to the top of the bottom side of the ship board
     * @author Alessandro Palliccia
     */
    public boolean notAdjacentToSouthBorder(ShipComponent component) {
        return component.getCoordinates().getY() < height - 1;
    }

    /**
     * This method is used to know if the component is right to left the right side of the ship board (so if a components got X=width-1)
     *
     * @param component the component to be checked
     * @return true if the parameter is not right to the left of the right side of the ship board
     * @author Alessandro Palliccia
     */
    public boolean notAdjacentToEastBorder(ShipComponent component) {
        return component.getCoordinates().getY() < width - 1;
    }

    /**
     * Adds a human crew member to a cabin at the specified coordinates on the ship grid.
     * If the component at the given coordinates is a cabin and has available space,
     * a new crew member is added. Throws exceptions if the coordinates are invalid,
     * empty, or point to an incompatible component.
     * @param coordinates the grid coordinates where a human crew member should be added
     * @throws InvalidIndexException     if the coordinates are not valid within the ship grid
     * @throws EmptyCoordinatesException if there is no component located at the given coordinates
     */
    void addHumanAt(Coordinates coordinates) throws InvalidIndexException, EmptyCoordinatesException, AlreadyPresentException, CollectionSizeLimitExceeded {
        Optional<ShipComponent> component = getComponentAt(coordinates);
        if (component.isPresent()) {
            ShipComponent newComponent = component.get();
            if (newComponent.getLoadType().equals(LoadType.HUMAN)) {
                Cabin cabin = (Cabin) newComponent;
                 cabin.addCrewMember(new CrewMember());
            } else throw new InvalidIndexException("Not a cabin");
        } else throw new EmptyCoordinatesException("No such component");
    }

    void addAlienAt(Coordinates coordinates, AlienColor alienColor) throws InvalidIndexException, EmptyCoordinatesException, AlreadyPresentException, CollectionSizeLimitExceeded {
        Optional<ShipComponent> component = getComponentAt(coordinates);
        if (component.isPresent()) {
            try {
                if (isConnectedToModule(component.get(), alienColor)) {
                    ShipComponent newComponent = component.get();
                    if (newComponent.getLoadType().equals(LoadType.HUMAN)) {
                        Cabin cabin = (Cabin) newComponent;
                         cabin.addCrewMember(new Alien(alienColor));
                    } else throw new InvalidIndexException("Not a cabin");
                }
                else{
                    throw new InvalidIndexException("Not connected to an alien module of that color");
                }
            } catch (OutOfBoundException e) {
                logger.error("This should not happen", e);
            }
        } else throw new EmptyCoordinatesException("No such component");
    }

    /**
     * Adds goods to a cargo bay on the ship grid at the specified coordinates.
     * If the component at the given coordinates is a cargo bay and the goods are compatible,
     * the goods are added to the cargo bay.
     * @param coordinates the grid coordinates where the goods should be added
     * @param goods the goods to be added to the cargo bay
     * @throws InvalidIndexException if the coordinates are not valid within the ship grid
     *                               or if the goods are incompatible with the cargo bay
     * @throws EmptyCoordinatesException if there is no component located at the given coordinates
     * @throws BusyException if the cargo bay is currently occupied
     */
    void addGoodAt(Coordinates coordinates, Goods goods) throws InvalidIndexException, EmptyCoordinatesException, BusyException {
        Optional<ShipComponent> component = getComponentAt(coordinates);
        if (component.isPresent()) {
            ShipComponent newComponent = component.get();
            if (newComponent.getLoadType().equals(LoadType.GOODS)) {
                CargoBay cargoBay = (CargoBay) newComponent;
                if(!(goods.getColor().equals(GoodsColor.RED) && !cargoBay.getCargoHoldType().equals(CargoHoldType.SPECIAL))){
                    cargoBay.addGoods(goods);
                }
                else{
                    throw new InvalidIndexException("You can't put a red good in a not red cargo bay");
                }
            }else{
                throw new InvalidIndexException("Not a cargo bay");
            }
        }
        else{
            throw new EmptyCoordinatesException("No such component");
        }
    }

    /**
     * Removes a specific good from a cargo bay located at the specified coordinates on the ship grid.
     * If the component at the given coordinates is a cargo bay containing goods, the good at the specified
     * index is removed.
     * @param coordinates the grid coordinates of the cargo bay
     * @param index the index of the good to be removed in the cargo bay
     * @throws InvalidIndexException if the coordinates are not valid within the ship grid
     * @throws EmptyCoordinatesException if there is no component located at the given coordinates
     * @throws IndexOutOfBoundsException if the specified index exceeds the bounds of the goods collection in the cargo bay
     */
    Goods removeGoodAt(Coordinates coordinates, int index) throws InvalidIndexException, EmptyCoordinatesException, IndexOutOfBoundsException {
        Optional<ShipComponent> component = getComponentAt(coordinates);
        if (component.isPresent()) {
            ShipComponent newComponent = component.get();
            if(newComponent.getLoadType().equals(LoadType.GOODS)){
                CargoBay cargoBay = (CargoBay) newComponent;
              return  cargoBay.removeGoods(index);
            }
            else throw new InvalidIndexException("Not a cargo bay");
        }else{
            throw new EmptyCoordinatesException("No such component");
        }
    }

    /**
     * Checks if the given ship component is connected to an alien module of the specified color.
     * A connection is determined by the adjacency of the component to another component
     * that is an alien module with compatible connectors and the specified alien color.
     * @param component  the ship component to be checked for adjacency and connectivity
     * @param alienColor the specified color of the alien module to check for connectivity
     * @return true if the component is connected to an alien module of the specified color; false otherwise
     */
    boolean isConnectedToModule(ShipComponent component, AlienColor alienColor) throws OutOfBoundException{

        //NORTH CHECK
        if (notAdjacentToNorthBorder(component)) {
            Optional<ShipComponent> adjacent = getNorthComponent(component);
            if (adjacent.isPresent()) {
                ShipComponent ajdacentComponent = adjacent.get();
                if (ajdacentComponent.getLoadType().equals(LoadType.ALIEN)) {
                    AlienModule alienModule = (AlienModule) ajdacentComponent;

                    //I'm assuming that these connectors are compatible, this should be always true.
                    if (ajdacentComponent.getSouth().isConnector() && component.getNorth().isConnector() &&
                            alienModule.getColor().equals(alienColor)) return true;
                }
            }
        }
        //WEST CHECK
        if (notAdjacentToWestBorder(component)) {
            Optional<ShipComponent> adjacent = getWestComponent(component);
            if (adjacent.isPresent()) {
                ShipComponent ajdacentComponent = adjacent.get();
                if (ajdacentComponent.getLoadType().equals(LoadType.ALIEN)) {
                    AlienModule alienModule = (AlienModule) ajdacentComponent;

                    //I'm assuming that these connectors are compatible, this should be always true.
                    if (ajdacentComponent.getEast().isConnector() && component.getWest().isConnector() &&
                            alienModule.getColor().equals(alienColor)) return true;
                }
            }
        }

        //EAST CHECK
        if (notAdjacentToEastBorder(component)) {
            Optional<ShipComponent> adjacent = getEastComponent(component);
            if (adjacent.isPresent()) {
                ShipComponent ajdacentComponent = adjacent.get();
                if (ajdacentComponent.getLoadType().equals(LoadType.ALIEN)) {
                    AlienModule alienModule = (AlienModule) ajdacentComponent;

                    //I'm assuming that these connectors are compatible, this should be always true.
                    if (ajdacentComponent.getWest().isConnector() && component.getEast().isConnector() &&
                            alienModule.getColor().equals(alienColor)) return true;
                }
            }
        }

        //SOUTH CHECK
        if (notAdjacentToSouthBorder(component)) {
            Optional<ShipComponent> adjacent = getSouthComponent(component);
            if (adjacent.isPresent()) {
                ShipComponent ajdacentComponent = adjacent.get();
                if (ajdacentComponent.getLoadType().equals(LoadType.ALIEN)) {
                    AlienModule alienModule = (AlienModule) ajdacentComponent;

                    //I'm assuming that these connectors are compatible, this should be always true.
                    if (ajdacentComponent.getNorth().isConnector() && component.getSouth().isConnector() &&
                            alienModule.getColor().equals(alienColor)) return true;
                }
            }
        }

        // No purple alien modules connected
        return false;


    }


}
