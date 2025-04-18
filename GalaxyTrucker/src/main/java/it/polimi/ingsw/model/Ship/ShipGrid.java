package it.polimi.ingsw.model.Ship;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.exceptions.BusyCoordinatesException;
import it.polimi.ingsw.exceptions.EmptyCoordinatesException;
import it.polimi.ingsw.exceptions.OutOfBoundException;
import it.polimi.ingsw.exceptions.*;

import it.polimi.ingsw.model.components.*;

import javax.swing.text.html.Option;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Optional;

import static javax.lang.model.type.TypeKind.NULL;

/**
 *
 */
@JsonIgnoreProperties(value = {"ship"})
public class ShipGrid {
    private ArrayList<ArrayList<Optional<ShipComponent>>> configuration;
    private Ship ship;
    private int numOfComponents;
    private int height;       //the height of the grid should be a constant
    private int width;        //the width of the grid should also be a constant
    private ArrayList<ArrayList<Boolean>> forbiddenCoordinates; //viene creata dentro il costruttore in base al tipo di gioco

    /*
    /**
     * Game constructor
     * @param forbiddenCoordinates
     * @deprecated
     */

    /*
    public ShipGrid(ArrayList<ArrayList<Boolean>> forbiddenCoordinates){ // bisogna selezionare in base al tipo di game
        this.width = 7;
        this.height = 5;
        this.forbiddenCoordinates = forbiddenCoordinates;
    }

     */

    public ShipGrid(Ship ship, boolean isTrialGame) {
        this.ship = ship;
        initializeForbiddenCoordinates(isTrialGame);
        numOfComponents = 0;
        this.width = 7;
        this.height = 5;
        configuration = new ArrayList<>(5);
        for (int i = 0; i < this.width; i++) {
            ArrayList<Optional<ShipComponent>> components = new ArrayList<Optional<ShipComponent>>(7);
            for (int j = 0; j < this.height; j++) {
                components.add(Optional.empty());
            }
            configuration.add(components);
        }
        /*
        forbiddenCoordinates = new ArrayList<>(5);
        for(int i=0; i<this.width; i++){

            for(int j=0; j<this.height; j++){

            }
        }
        */
    }


    /**
     * @deprecated
     */
    public ShipGrid() {
        this.width = 7;
        this.height = 5;
        configuration = new ArrayList<>(5);
        for (int i = 0; i < this.width; i++) {
            ArrayList<Optional<ShipComponent>> components = new ArrayList<Optional<ShipComponent>>(7);
            for (int j = 0; j < this.height; j++) {
                components.add(Optional.empty());
            }
            configuration.add(components);
        }
    }
    // the coordinate x will look at the index of the second iteration,
    // the coordinate y will look at the index of the first
        /*
           array:[ [ ] [ ] [ ],
                   [ ] [ ] [ ],
                   [ ] [ ] [ ]]
        */


    public int getNumOfComponents() {
        int counter = 0;
        for (ArrayList<Optional<ShipComponent>> optionals : configuration) {
            ArrayList<Optional<ShipComponent>> list;
            list = optionals;
            for (Optional<ShipComponent> component : list) {
                // if (!component.get().equals(NULL)) { non va bene perché se il valore non é presente lancia un eccezione ed il metodo di blocca
                //bisogna usare Optional.ifPresent()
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

    /*
                                 getship e setship inutili

    public void setShip(Ship ship){
        this.ship = ship;
    }
    */
    public void setNumOfComponents(int numOfComponents) {
        this.numOfComponents = numOfComponents;
    }

    public boolean isCoordinateLegal(Coordinates coordinates) {
        return forbiddenCoordinates.get(coordinates.getY()).get(coordinates.getX());
    }

    public void setConfiguration(ArrayList<ArrayList<Optional<ShipComponent>>> configuration, Coordinates coordinates, Optional<ShipComponent> shipComponent) {
        ArrayList<ArrayList<Optional<ShipComponent>>> configuration1 = configuration;
        configuration1.get(coordinates.getY()).set(coordinates.getX(), shipComponent);
        this.configuration = configuration1;

    }

    public ArrayList<Cabin> getCabins() {
        ArrayList<Cabin> listOfCabins = new ArrayList<>();
        for (ArrayList<Optional<ShipComponent>> optionals : configuration) {
            ArrayList<Optional<ShipComponent>> list;
            list = optionals;
            for (Optional<ShipComponent> component : list) {
                if (component.isPresent()) {
                    if (component.get().getLoadType() == LoadType.HUMAN) {
                        listOfCabins.add((Cabin) component.get());
                    }
                }
            }
        }
        return listOfCabins;
    }

    public ArrayList<CargoBay> getCargoBays() {
        ArrayList<CargoBay> listOfCargoBays = new ArrayList<>();
        for (ArrayList<Optional<ShipComponent>> optionals : configuration) {
            ArrayList<Optional<ShipComponent>> list;
            list = optionals;
            for (Optional<ShipComponent> component : list) {
                if (component.isPresent()) {
                    if (component.get().getLoadType() == LoadType.GOODS) {
                        listOfCargoBays.add((CargoBay) component.get());
                    }
                }
            }
        }
        return listOfCargoBays;
    }

    public ArrayList<Battery> getBatteriesContainer() {
        ArrayList<Battery> listOfBatteriesContainer = new ArrayList<>();
        for (ArrayList<Optional<ShipComponent>> optionals : configuration) {
            ArrayList<Optional<ShipComponent>> list;
            list = optionals;
            for (Optional<ShipComponent> component : list) {
                if (component.isPresent()) {
                    if (component.get().getLoadType() == LoadType.BATTERY) {
                        listOfBatteriesContainer.add((Battery) component.get());
                    }
                }
            }
        }
        return listOfBatteriesContainer;
    }

    public ArrayList<Engine> getEngines() {
        ArrayList<Engine> listOfEngines = new ArrayList<>();
        for (ArrayList<Optional<ShipComponent>> optionals : configuration) {
            ArrayList<Optional<ShipComponent>> list;
            list = optionals;
            for (Optional<ShipComponent> component : list) {
                if (component.isPresent()) {
                    if (component.get().getLoadType() == LoadType.ENGINE) {
                        listOfEngines.add((Engine) component.get());
                    }
                }
            }
        }
        return listOfEngines;
    }

    public ArrayList<Shield> getShields() {
        ArrayList<Shield> listOfShields = new ArrayList<>();
        for (ArrayList<Optional<ShipComponent>> optionals : configuration) {
            ArrayList<Optional<ShipComponent>> list;
            list = optionals;
            for (Optional<ShipComponent> component : list) {
                if (component.isPresent()) {
                    if (component.get().getLoadType() == LoadType.SHIELD) {
                        listOfShields.add((Shield) component.get());
                    }
                }
            }
        }
        return listOfShields;
    }

    public ArrayList<Cannon> getCannons() {
        ArrayList<Cannon> listOfCannons = new ArrayList<>();
        for (ArrayList<Optional<ShipComponent>> optionals : configuration) {
            ArrayList<Optional<ShipComponent>> list;
            list = optionals;
            for (Optional<ShipComponent> component : list) {
                if (component.isPresent()) {
                    if (component.get().getLoadType() == LoadType.CANNON) {
                        listOfCannons.add((Cannon) component.get());
                    }
                }
            }
        }
        return listOfCannons;
    }

    public Optional<ShipComponent> getComponentAt(Coordinates coordinates) throws InvalidCoordinatesException {
        int x = coordinates.getX();
        int y = coordinates.getY();
        if (x > 0 && x <= width && y > 0 && y <= height) {
            return configuration.get(coordinates.getY()).get(coordinates.getX());
        } else {
            throw new InvalidCoordinatesException("Invalid coordinates");
        }
    }

    public void setComponentAt(Coordinates coordinates, ShipComponent component) throws BusyCoordinatesException, InvalidCoordinatesException {
        int x = coordinates.getX();
        int y = coordinates.getY();
        if (!(x > 0 && x <= width && y > 0 && y <= height)) {
            throw new InvalidCoordinatesException("Invalid coordinates");
        } else if (configuration.get(coordinates.getY()).get(coordinates.getX()).isEmpty()) {
            this.configuration.get(coordinates.getY()).set(coordinates.getX(), Optional.of(component));
            component.setCoordinates(coordinates); // é necessario anche impostare le coordinate
            numOfComponents++;
            component.setIsSoldered(false);
            if (component.getLoadType() == LoadType.HUMAN) {
                Cabin cabin = (Cabin) component;
                cabin.connectToNearbyModules(this);
            }
            if (component.getLoadType() == LoadType.ALIEN) {
                AlienModule module = (AlienModule) component;
                module.connectToNearbyCabins(this);
            }
        } else {
            throw new BusyCoordinatesException("Busy coordinates not available");
        }

    }

    public ShipComponent removeComponentAt(Coordinates coordinates) throws EmptyCoordinatesException, SolderedComponentException, InvalidCoordinatesException {
        int x = coordinates.getX();
        int y = coordinates.getY();
        if (!(x > 0 && x <= width && y > 0 && y <= height)) {
            throw new InvalidCoordinatesException("Invalid coordinates");
        }
        if (configuration.get(coordinates.getY()).get(coordinates.getX()).isEmpty()) {
            throw new EmptyCoordinatesException("Empty coordinates, not available");
        } else if (configuration.get(coordinates.getY()).get(coordinates.getX()).get().getIsSoldered()) {
            throw new SolderedComponentException("Soldered components cannot be removed");
        }
        return configuration.get(coordinates.getY()).get(coordinates.getX()).get();
    }

    public void rotateComponentAt(Coordinates coordinates, RotateDirection direction, int angle) throws SolderedComponentException, EmptyCoordinatesException, InvalidCoordinatesException {
        int x = coordinates.getX();
        int y = coordinates.getY();
        if (getComponentAt(coordinates).isEmpty()) {
            throw new EmptyCoordinatesException("Empty coordinates, not available");
        } else if (getComponentAt(coordinates).get().getIsSoldered()) {
            throw new SolderedComponentException("Soldered components cannot be removed");
        }
        int counter;
        ShipComponent component = getComponentAt(coordinates).get();
        counter = angle / 90;
        for (int i = 0; i < counter; i++) {
            component.rotate(direction);
        }
    }


    public ArrayList<ArrayList<Optional<ShipComponent>>> getConfiguration() {
        return configuration;
    }

    public int getHeight() {
        return height;
    }

    public int getWidth() {
        return width;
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
            Boolean[][] startvalues = {{true, true, true, false, true, true, true},
                    {true, true, false, false, false, true, true},
                    {true, false, false, false, false, false, true},
                    {true, false, false, false, false, false, true},
                    {true, false, false, true, false, false, true}};
            res = new ArrayList<>();
            for (Boolean[] level1 : startvalues) {
                ArrayList<Boolean> list = new ArrayList<>(Arrays.asList(level1));
                res.add(list);
            }
        } else {
            Boolean[][] startvalues = {{true, true, false, true, false, true, true},
                    {true, false, false, false, false, false, true},
                    {false, false, false, false, false, false, false},
                    {false, false, false, false, false, false, false},
                    {false, false, false, true, false, false, false}};
            res = new ArrayList<>();
            for (Boolean[] level1 : startvalues) {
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
        if (component.getCoordinates().getY() == 0) throw new OutOfBoundException("North component is out of bounds");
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
        if (component.getCoordinates().getX() == width - 1)
            throw new OutOfBoundException("East component is out of bounds");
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
        if (component.getCoordinates().getY() == height - 1)
            throw new OutOfBoundException("South component is out of bounds");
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
        if (component.getCoordinates().getX() == 0) throw new OutOfBoundException("West component is out of bounds");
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
        if (component.getCoordinates().getY() > 0) return true;
        return false;
    }

    /**
     * This method is used to know if the component is right to the right the left side of the ship board (so if a components got X=0)
     *
     * @param component the component to be checked
     * @return true if the parameter is not right to the right of the left side of the ship board
     * @author Alessandro Palliccia
     */
    public boolean notAdjacentToWestBorder(ShipComponent component) {
        if (component.getCoordinates().getX() > 0) return true;
        return false;
    }

    /**
     * This method is used to know if the component is right to top the bottom side of the ship board (so if a components got Y=height-1)
     *
     * @param component the component to be checked
     * @return true if the parameter is not right to the top of the bottom side of the ship board
     * @author Alessandro Palliccia
     */
    public boolean notAdjacentToSouthBorder(ShipComponent component) {
        if (component.getCoordinates().getY() < height - 1) return true;
        return false;
    }

    /**
     * This method is used to know if the component is right to left the right side of the ship board (so if a components got X=width-1)
     *
     * @param component the component to be checked
     * @return true if the parameter is not right to the left of the right side of the ship board
     * @author Alessandro Palliccia
     */
    public boolean notAdjacentToEastBorder(ShipComponent component) {
        if (component.getCoordinates().getY() < width - 1) return true;
        return false;
    }
}
