package it.polimi.ingsw.model.Ship;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.exceptions.BusyCoordinatesException;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.OutOfBoundException;
import it.polimi.ingsw.exceptions.*;

import it.polimi.ingsw.model.Crew.Alien;
import it.polimi.ingsw.model.components.*;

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
    public void setComponentAt(Coordinates coordinates, ShipComponent component) throws BusyCoordinatesException, InvalidIndexException {
        int x = coordinates.getX();
        int y = coordinates.getY();
        if (x < 0 || x >= width || y < 0 || y >= height) {
            throw new InvalidIndexException("Invalid coordinates");
        }
        if(configuration.get(y).get(x).isPresent()) {
            throw new BusyCoordinatesException("Busy coordinates");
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
        if (!notAdjacentToNorthBorder(component)){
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
        if (!notAdjacentToEastBorder(component)){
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
        if (!notAdjacentToSouthBorder(component)){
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
}
