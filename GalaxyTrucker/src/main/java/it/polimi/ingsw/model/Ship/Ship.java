package it.polimi.ingsw.model.Ship;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreType;
import it.polimi.ingsw.exceptions.*;
import it.polimi.ingsw.model.Card.Direction;
import it.polimi.ingsw.model.Crew.AlienColor;
import it.polimi.ingsw.model.DtoStateConvertible;
import it.polimi.ingsw.model.DtoTransformingCloneable;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.components.*;
import it.polimi.ingsw.utils.MyLock;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Enum to represent the color of a Node during the BFS algorithm.
 * WHITE = not visited, GREY = visiting, BLACK = visited.
 * Used in FragmentationChecker.
 *
 * @author Alessandro Palliccia
 */
@JsonIgnoreType
enum NodeColor {
    WHITE,
    GREY,
    BLACK
}

public class Ship implements Serializable, DtoTransformingCloneable, DtoStateConvertible {
    private static final Logger logger = LogManager.getLogger(Ship.class);
    private ShipGrid shipGrid;
    private ShipDiscart shipDiscart;
    private ArrayList<ShipError> errorList;
    private MyLock lock;
    /**
     * Represents a collection of connected components within a graph structure.
     * Each connected component is represented as an ArrayList of coordinate objects.
     */
    private ArrayList<ArrayList<Coordinates>> connectedComponents;

    public Ship() {
        lock = new MyLock();
    }

    public Ship(MyLock lock, boolean isTrialGame) {
        this.lock = lock;
        this.shipGrid = new ShipGrid(isTrialGame);
        this.shipDiscart = new ShipDiscart(lock);
        errorList = new ArrayList<>();
    }

    @Override
    public Ship clone() {
        synchronized (lock) {
            try {
                Ship clone = (Ship) super.clone();
                clone.shipGrid = this.shipGrid.clone();
                clone.shipDiscart = this.shipDiscart.clone();
                clone.errorList = new ArrayList<>(this.errorList);
                if (this.connectedComponents != null) clone.connectedComponents = copyConnectedComponents();
                return clone;
            } catch (CloneNotSupportedException e) {
                logger.error("Clone not supported");
                throw new RuntimeException();
            }
        }
    }

    private ArrayList<ArrayList<Coordinates>> copyConnectedComponents() {
        ArrayList<ArrayList<Coordinates>> copy = new ArrayList<>();
        for (ArrayList<Coordinates> component : connectedComponents) {
            copy.add(new ArrayList<>(component).stream().map(Coordinates::clone).collect(Collectors.toCollection(ArrayList::new)));
        }
        return copy;
    }

    @Override
    public void toDTO() {
        //There are no dto attributes
    }

    @Override
    public void toEntity() {
        shipGrid.toEntity();
    }

    public MyLock getLock() {
        return lock;
    }

    public ArrayList<ShipError> getErrorList() {
        return errorList;
    }

    /**
     * Retrieves the reference to the list of battery containers
     *
     * @return a list containing references to all battery containers of the ship
     */
    @JsonIgnore
    public ArrayList<Battery> getBatteries() {
        return shipGrid.getBatteries();
    }

    /**
     * Retrieves the reference to the list of engines
     *
     * @return a list containing references to all engines containers of the ship
     */
    @JsonIgnore
    public ArrayList<Engine> getEngines() {
        return shipGrid.getEngines();
    }

    /**
     * Retrieves the reference to the list of cabins
     *
     * @return a list containing references to all cabins of the ship
     */
    @JsonIgnore
    public ArrayList<Cabin> getCabins() {
        return shipGrid.getCabins();
    }

    /**
     * Retrieves the reference to the list of cannons
     *
     * @return a list containing references to all cannons of the ship
     */
    @JsonIgnore
    public ArrayList<Cannon> getCannons() {
        return shipGrid.getCannons();
    }

    /**
     * Retrieves the reference to the list of shields
     *
     * @return a list containing references to all shields of the ship
     */
    @JsonIgnore
    public ArrayList<Shield> getShields() {
        return shipGrid.getShields();
    }

    /**
     * Retrieves the reference to the list of cargo bayes
     *
     * @return a list containing references to all cargo bayes of the ship
     */
    @JsonIgnore
    public ArrayList<CargoBay> getCargoBays() {
        return shipGrid.getCargoBayes();
    }

    /**
     * Executes the check of the ship controlling for every type of errors specified in game rules.
     *
     * @author Pietro Pallotta and Alessandro Palliccia
     */
    public void checkShip() {
        synchronized (lock) {
            errorList = new ArrayList<>();
            ArrayList<ArrayList<Optional<ShipComponent>>> configuration = shipGrid.getConfiguration();
            Iterator<ArrayList<Optional<ShipComponent>>> iter = configuration.iterator();
            while (iter.hasNext()) {
                for (Optional<ShipComponent> opt : iter.next()) {
                    if (opt.isPresent()) {
                        ShipComponent component = opt.get();

                        checkSmoothAdjacentConnector(component);
                        connectorMismatch(component);
                        checkEngineBlocked(component);
                        checkEngineWrongDirection(component);
                        checkCannonBlocked(component);
                        checkOutOfBounds(component);
                    }
                }
            }
            new FragmentationChecker(this, errorList).start();
        }
    }

    /**
     * This method is used to check if a component is causing an AssemblyErrorType.SMOOTH_ADJACENT_CONNECTOR.
     *
     * @param component the component which i want to check the specified error.
     * @author Alessandro Palliccia
     */
    private void checkSmoothAdjacentConnector(ShipComponent component) {

        synchronized (lock) {
            //NORTH CHECK
            if (shipGrid.notAdjacentToNorthBorder(component) && (component.getNorth().isConnector())) {
                try {
                    Optional<ShipComponent> adjacent = shipGrid.getNorthComponent(component);
                    if (adjacent.isPresent() && adjacent.get().getSouth().getType().equals(SideType.SMOOTH)) {

                        //Adds the error object to the list of errors
                        errorList.add(new ShipError(component.getCoordinates(), AssemblyErrorType.SMOOTH_ADJACENT_CONNECTOR));
                    }
                } catch (OutOfBoundException e) {
                    logger.error("Invalid exception thrown");
                }
            }
            //WEST CHECK
            if (shipGrid.notAdjacentToWestBorder(component) && (component.getWest().isConnector())) {
                try {
                    Optional<ShipComponent> adjacent = shipGrid.getWestComponent(component);
                    if (adjacent.isPresent() && adjacent.get().getEast().getType().equals(SideType.SMOOTH)) {

                        //Adds the error object to the list of errors
                        errorList.add(new ShipError(component.getCoordinates(), AssemblyErrorType.SMOOTH_ADJACENT_CONNECTOR));
                    }
                } catch (OutOfBoundException e) {
                    logger.error("Invalid exception thrown");
                }
            }
            //EAST CHECK
            if (shipGrid.notAdjacentToEastBorder(component) && (component.getEast().isConnector())) {
                try {
                    Optional<ShipComponent> adjacent = shipGrid.getEastComponent(component);
                    if (adjacent.isPresent() && adjacent.get().getWest().getType().equals(SideType.SMOOTH)) {

                        //Adds the error object to the list of errors
                        errorList.add(new ShipError(component.getCoordinates(), AssemblyErrorType.SMOOTH_ADJACENT_CONNECTOR));
                    }
                } catch (OutOfBoundException e) {
                    logger.error("Invalid exception thrown");
                }
            }
            //SOUTH CHECK
            if (shipGrid.notAdjacentToSouthBorder(component) && (component.getSouth().isConnector())) {
                try {
                    Optional<ShipComponent> adjacent = shipGrid.getSouthComponent(component);
                    if (adjacent.isPresent() && adjacent.get().getNorth().getType().equals(SideType.SMOOTH)) {

                        //Adds the error object to the list of errors
                        errorList.add(new ShipError(component.getCoordinates(), AssemblyErrorType.SMOOTH_ADJACENT_CONNECTOR));
                    }
                } catch (OutOfBoundException e) {
                    logger.error("Invalid exception thrown");
                }
            }
        }
    }

    /**
     * This method is used to check if a component is causing a CONNECTOR_MISMATCH AssemblyErrorType .
     *
     * @param component is the component on which I want to check the corresponding error
     * @author Alessandro Palliccia
     */
    private void connectorMismatch(ShipComponent component) {
        synchronized (lock) {
            //NORTH CHECK
            if (shipGrid.notAdjacentToNorthBorder(component) && (component.getNorth().getType().equals(SideType.SINGLE_CONNECTOR) || component.getNorth().getType().equals(SideType.DOUBLE_CONNECTOR))) {
                try {
                    Optional<ShipComponent> adjacent = shipGrid.getNorthComponent(component);
                    if (component.getNorth().getType().equals(SideType.SINGLE_CONNECTOR) && adjacent.isPresent() && adjacent.get().getSouth().getType().equals(SideType.DOUBLE_CONNECTOR)) {
                        errorList.add(new ShipError(component.getCoordinates(), AssemblyErrorType.CONNECTOR_MISMATCH));
                    } else if (component.getNorth().getType().equals(SideType.DOUBLE_CONNECTOR) && adjacent.isPresent() && adjacent.get().getSouth().getType().equals(SideType.SINGLE_CONNECTOR)) {
                        errorList.add(new ShipError(component.getCoordinates(), AssemblyErrorType.CONNECTOR_MISMATCH));
                    }
                } catch (OutOfBoundException e) {
                    logger.error("Invalid exception thrown");
                }
            }
            //WEST CHECK
            if (shipGrid.notAdjacentToWestBorder(component) && (component.getWest().getType().equals(SideType.SINGLE_CONNECTOR) || component.getWest().getType().equals(SideType.DOUBLE_CONNECTOR))) {
                try {
                    Optional<ShipComponent> adjacent = shipGrid.getWestComponent(component);
                    if (component.getWest().getType().equals(SideType.SINGLE_CONNECTOR) && adjacent.isPresent() && adjacent.get().getEast().getType().equals(SideType.DOUBLE_CONNECTOR)) {
                        errorList.add(new ShipError(component.getCoordinates(), AssemblyErrorType.CONNECTOR_MISMATCH));
                    } else if (component.getWest().getType().equals(SideType.DOUBLE_CONNECTOR) && adjacent.isPresent() && adjacent.get().getEast().getType().equals(SideType.SINGLE_CONNECTOR)) {
                        errorList.add(new ShipError(component.getCoordinates(), AssemblyErrorType.CONNECTOR_MISMATCH));
                    }
                } catch (OutOfBoundException e) {
                    logger.error("Invalid exception thrown");
                }
            }
            //SOUTH CHECK
            if (shipGrid.notAdjacentToSouthBorder(component) && (component.getSouth().getType().equals(SideType.SINGLE_CONNECTOR) || component.getSouth().getType().equals(SideType.DOUBLE_CONNECTOR))) {
                try {
                    Optional<ShipComponent> adjacent = shipGrid.getSouthComponent(component);
                    if (component.getSouth().getType().equals(SideType.SINGLE_CONNECTOR) && adjacent.isPresent() && adjacent.get().getNorth().getType().equals(SideType.DOUBLE_CONNECTOR)) {
                        errorList.add(new ShipError(component.getCoordinates(), AssemblyErrorType.CONNECTOR_MISMATCH));
                    } else if (component.getSouth().getType().equals(SideType.DOUBLE_CONNECTOR) && adjacent.isPresent() && adjacent.get().getNorth().getType().equals(SideType.SINGLE_CONNECTOR)) {
                        errorList.add(new ShipError(component.getCoordinates(), AssemblyErrorType.CONNECTOR_MISMATCH));
                    }
                } catch (OutOfBoundException e) {
                    logger.error("Invalid exception thrown");
                }
            }

            //EAST CHECK
            if (shipGrid.notAdjacentToEastBorder(component) && (component.getEast().getType().equals(SideType.SINGLE_CONNECTOR) || component.getEast().getType().equals(SideType.DOUBLE_CONNECTOR))) {
                try {
                    Optional<ShipComponent> adjacent = shipGrid.getEastComponent(component);
                    if (component.getEast().getType().equals(SideType.SINGLE_CONNECTOR) && adjacent.isPresent() && adjacent.get().getWest().getType().equals(SideType.DOUBLE_CONNECTOR)) {
                        errorList.add(new ShipError(component.getCoordinates(), AssemblyErrorType.CONNECTOR_MISMATCH));
                    } else if (component.getEast().getType().equals(SideType.DOUBLE_CONNECTOR) && adjacent.isPresent() && adjacent.get().getWest().getType().equals(SideType.SINGLE_CONNECTOR)) {
                        errorList.add(new ShipError(component.getCoordinates(), AssemblyErrorType.CONNECTOR_MISMATCH));
                    }
                } catch (OutOfBoundException e) {
                    logger.error("Invalid exception thrown");
                }
            }
        }
    }

    /**
     * This method is used to check if a component is causing an ENGINE_BLOCKED AssemblyErrorType.
     *
     * @param component is the component on which I want to check the corresponding error
     * @author Alessandro Palliccia
     */
    private void checkEngineBlocked(ShipComponent component) {
        //SOUTH CHECK
        synchronized (lock) {
            if (component.getLoadType().equals(LoadType.ENGINE)) {
                if (shipGrid.notAdjacentToSouthBorder(component) && component.getSouth().getType().equals(SideType.ENGINE_BACK)) {
                    try {
                        Optional<ShipComponent> adjacent = shipGrid.getSouthComponent(component);
                        if (adjacent.isPresent()) {
                            errorList.add(new ShipError(component.getCoordinates(), AssemblyErrorType.ENGINE_BLOCKED));
                        }
                    } catch (OutOfBoundException e) {
                        logger.error("Invalid exception thrown");
                    }
                }
            }
        }
    }

    /**
     * This method is used to check if a component is causing an ENGINE_WRONG_DIRECTION AssemblyErrorType.
     *
     * @param component is the component on which I want to check the corresponding error
     * @author Alessandro Palliccia
     */
    private void checkEngineWrongDirection(ShipComponent component) {
        synchronized (lock) {
            if (component.getLoadType().equals(LoadType.ENGINE)) {
                if (!component.getSouth().getType().equals(SideType.ENGINE_BACK)) {
                    errorList.add(new ShipError(component.getCoordinates(), AssemblyErrorType.ENGINE_WRONG_DIRECTION));
                }
            }
        }
    }

    /**
     * This method is used to check if a component is causing an CANNON_BLOCKED AssemblyErrorType.
     *
     * @param component is the component on which I want to check the corresponding error
     * @author Alessandro Palliccia
     */
    private void checkCannonBlocked(ShipComponent component) {

        synchronized (lock) {
            //NORTH CHECK
            if (shipGrid.notAdjacentToNorthBorder(component) && (component.getNorth().getType().equals(SideType.CANNON_HEAD))) {
                try {
                    Optional<ShipComponent> adjacent = shipGrid.getNorthComponent(component);
                    if (adjacent.isPresent()) {
                        errorList.add(new ShipError(component.getCoordinates(), AssemblyErrorType.CANNON_BLOCKED));
                    }
                } catch (OutOfBoundException e) {
                    logger.error("Invalid exception thrown");
                }
            }
            //WEST CHECK
            if (shipGrid.notAdjacentToWestBorder(component) && (component.getWest().getType().equals(SideType.CANNON_HEAD))) {
                try {
                    Optional<ShipComponent> adjacent = shipGrid.getWestComponent(component);
                    if (adjacent.isPresent()) {
                        errorList.add(new ShipError(component.getCoordinates(), AssemblyErrorType.CANNON_BLOCKED));
                    }
                } catch (OutOfBoundException e) {
                    logger.error("Invalid exception thrown");
                }
            }
            //SOUTH CHECK
            if (shipGrid.notAdjacentToSouthBorder(component) && (component.getSouth().getType().equals(SideType.CANNON_HEAD))) {
                try {
                    Optional<ShipComponent> adjacent = shipGrid.getSouthComponent(component);
                    if (adjacent.isPresent()) {
                        errorList.add(new ShipError(component.getCoordinates(), AssemblyErrorType.CANNON_BLOCKED));
                    }
                } catch (OutOfBoundException e) {
                    logger.error("Invalid exception thrown");
                }
            }
            //EAST CHECK
            if (shipGrid.notAdjacentToEastBorder(component) && (component.getEast().getType().equals(SideType.CANNON_HEAD))) {
                try {
                    Optional<ShipComponent> adjacent = shipGrid.getEastComponent(component);
                    if (adjacent.isPresent()) {
                        errorList.add(new ShipError(component.getCoordinates(), AssemblyErrorType.CANNON_BLOCKED));
                    }
                } catch (OutOfBoundException e) {
                    logger.error("Invalid exception thrown");
                }
            }
        }
    }

    /**
     * This method is used to check if a component is causing an OUT_OF_BONDS AssemblyErrorType.
     *
     * @param component is the component on which I want to check the corresponding error
     * @author Alessandro Palliccia
     */
    private void checkOutOfBounds(ShipComponent component) {
        synchronized (lock) {
            int x = component.getCoordinates().getX();
            int y = component.getCoordinates().getY();
            if (shipGrid.getForbiddenCoordinates().get(y).get(x)) {
                errorList.add(new ShipError(component.getCoordinates(), AssemblyErrorType.CANNON_BLOCKED));
            }
        }
    }

    /**
     * Calculates the number of exposed connectors of this ship.
     *
     * @return NumOfExposedConnectors the value of the exposed connectors of this ship
     * @author Pietro Pallotta
     */
    @JsonIgnore
    public int getNumOfExposedConnectors() {
        synchronized (lock) {
            int numOfExsposedConnectors = 0;
            ArrayList<ArrayList<Optional<ShipComponent>>> configuration = shipGrid.getConfiguration();
            for (ArrayList<Optional<ShipComponent>> optionals : configuration) {
                for (Optional<ShipComponent> opt : optionals) {
                    if (opt.isPresent()) {
                        ShipComponent componente = opt.get();
                        Side side = componente.getNorth();
                        if (side.isConnector()) {
                            try {
                                Optional<ShipComponent> adjacent = shipGrid.getNorthComponent(componente);
                                if (adjacent.isEmpty()) numOfExsposedConnectors++;
                            } catch (OutOfBoundException e) {
                                //this exception is thrown if the component is the one furthest north
                                numOfExsposedConnectors++;
                            }
                        }
                        side = componente.getSouth();
                        if (side.isConnector()) {
                            try {
                                Optional<ShipComponent> adjacent = shipGrid.getSouthComponent(componente);
                                if (adjacent.isEmpty()) numOfExsposedConnectors++;
                            } catch (OutOfBoundException e) {
                                //this exception is thrown if the component is the one furthest south
                                numOfExsposedConnectors++;
                            }
                        }
                        side = componente.getEast();
                        if (side.isConnector()) {
                            try {
                                Optional<ShipComponent> adjacent = shipGrid.getEastComponent(componente);
                                if (adjacent.isEmpty()) numOfExsposedConnectors++;
                            } catch (OutOfBoundException e) {
                                //this exception is thrown if the component is the one furthest east
                                numOfExsposedConnectors++;
                            }
                        }
                        side = componente.getWest();
                        if (side.isConnector()) {
                            try {
                                Optional<ShipComponent> adjacent = shipGrid.getWestComponent(componente);
                                if (adjacent.isEmpty()) numOfExsposedConnectors++;
                            } catch (OutOfBoundException e) {
                                //this exception is thrown if the component is the one furthest west
                                numOfExsposedConnectors++;
                            }
                        }

                    }
                }
            }
            return numOfExsposedConnectors;
        }
    }

    /**
     * Retrieves the ship grid associated with this ship.
     *
     * @return the instance of the ship grid
     */
    public ShipGrid getShipGrid() {
        return shipGrid;
    }

    /**
     * Retrieves the ship discard associated with this ship
     *
     * @return the instance of the ship discard
     */
    public ShipDiscart getShipDiscart() {
        return shipDiscart;
    }

    /**
     * Retrieves if the error list used to log errors on the ship is empty
     *
     * @return true if no errors have been logger in the list; false otherwise
     */
    @JsonIgnore
    public boolean isErrorListEmpty() {
        synchronized (lock) {
            return errorList.isEmpty();
        }
    }

    /**
     * Sets a ship component at the specified coordinates on the ship's grid.
     * This method first validates if the provided coordinates are within the bounds of the grid.
     * It then checks if the target coordinates are already occupied by another component.
     * If the coordinates are valid and not busy, the specified component is placed at that location.
     *
     * @param coordinates {@link Coordinates} object specifying the x and y position
     *                    where the component should be placed.
     * @param component   {@link ShipComponent} to be placed on the grid.
     * @throws BusyException         if the specified coordinates are already occupied by another component.
     * @throws InvalidIndexException if the specified coordinates (x or y) are outside the
     *                               valid bounds of the ship's grid.
     */
    public void setComponentAt(Coordinates coordinates, ShipComponent component) throws BusyException, InvalidIndexException {
        synchronized (lock) {
            shipGrid.setComponentAt(coordinates, component);
        }
    }

    /**
     * Retrieves the ship component located at the specified coordinates.
     *
     * @param coordinates the coordinates at which to look for the ship component
     * @return the ship component located at the specified coordinates
     * @throws EmptyCoordinatesException if no component is found at the given coordinates
     * @throws InvalidIndexException     if the provided coordinates are invalid
     */
    @JsonIgnore
    public ShipComponent getComponentAt(Coordinates coordinates) throws EmptyCoordinatesException, InvalidIndexException {
        synchronized (lock) {
            Optional<ShipComponent> shipComponent = shipGrid.getComponentAt(coordinates);
            if (shipComponent.isPresent()) {
                return shipComponent.get();
            }
            throw new EmptyCoordinatesException("Empty coordinates");
        }
    }

    /**
     * Removes a ship component located at the specified coordinates from the ship's configuration.
     *
     * @param coordinates the coordinates of the component to be removed
     * @return the removed ship component at the specified coordinates
     * @throws EmptyCoordinatesException  if the coordinates do not contain a ship component
     * @throws SolderedComponentException if the component at the specified coordinates is soldered and cannot be removed
     * @throws InvalidIndexException      if the specified coordinates are out of the valid bounds
     */
    public ShipComponent removeComponentAt(Coordinates coordinates) throws EmptyCoordinatesException, SolderedComponentException, InvalidIndexException {
        synchronized (lock) {
            return shipGrid.removeComponentAt(coordinates);
        }
    }

    /**
     * Rotates the component at the specified coordinates by the given angle in the specified direction.
     * Rotation is only possible if a component exists at the coordinates and is not soldered.
     * The angle is processed in 90-degree increments.
     *
     * @param coordinates The coordinates of the component to rotate.
     * @param direction   The direction of rotation.
     * @param angle       The angle of rotation in degrees, must be a multiple of 90.
     * @throws SolderedComponentException If the component at the coordinates is soldered.
     * @throws EmptyCoordinatesException  If there is no component at the specified coordinates.
     * @throws InvalidIndexException      If the coordinates are invalid .
     */
    public void rotateComponentAt(Coordinates coordinates, RotateDirection direction, int angle) throws SolderedComponentException, EmptyCoordinatesException, InvalidIndexException {
        synchronized (lock) {
            shipGrid.rotateComponentAt(coordinates, direction, angle);
        }
    }

    /**
     * Retrieves the total number of components present in the ship's grid.
     *
     * @return the total number of components in the ship's grid
     */
    @JsonIgnore
    public int getNumOfComponents() {
        synchronized (lock) {
            return shipGrid.getNumOfComponents();
        }
    }

    /**
     * Adds a human crew member at the specified coordinates on the ship's grid.
     *
     * @param coordinates the position where the human crew member will be added
     */
    public void addHumanAt(Coordinates coordinates) throws InvalidIndexException, EmptyCoordinatesException, AlreadyPresentException, CollectionSizeLimitExceeded {
        synchronized (lock) {
            shipGrid.addHumanAt(coordinates);
        }
    }

    /**
     * Adds an alien of the specified color at the given coordinates on the ship's grid.
     *
     * @param coordinates the position where the alien will be added
     * @param alienColor  the color of the alien to be added
     * @throws InvalidIndexException       if the specified coordinates are invalid
     * @throws CollectionSizeLimitExceeded if the addition exceeds the maximum allowed size of the collection
     * @throws EmptyCoordinatesException   if the specified coordinates are empty
     */
    public void addAlienAt(Coordinates coordinates, AlienColor alienColor) throws InvalidIndexException, CollectionSizeLimitExceeded, EmptyCoordinatesException {
        synchronized (lock) {
            shipGrid.addAlienAt(coordinates, alienColor);
        }
    }

    /**
     * Adds a good object at the specified coordinates on the ship's grid.
     *
     * @param coordinates the position where the good will be placed
     * @param good        the good to be added at the specified position
     * @throws InvalidIndexException     if the provided coordinates are invalid
     * @throws BusyException             if the target position is already occupied
     * @throws EmptyCoordinatesException if the provided coordinates are empty
     */
    public void addGoodAt(Coordinates coordinates, Goods good) throws InvalidIndexException, BusyException, EmptyCoordinatesException {
        synchronized (lock) {
            shipGrid.addGoodAt(coordinates, good);
        }
    }

    /**
     * Removes a specific good from a cargo bay located at the specified coordinates on the ship grid.
     * If the component at the given coordinates is a cargo bay containing goods, the good at the specified
     * index is removed.
     *
     * @param coordinates the grid coordinates of the cargo bay
     * @param index       the index of the good to be removed in the cargo bay
     * @throws InvalidIndexException     if the coordinates are not valid within the ship grid
     * @throws EmptyCoordinatesException if there is no component located at the given coordinates
     * @throws IndexOutOfBoundsException if the specified index exceeds the bounds of the goods collection in the cargo bay
     */
    public Goods removeGoodAt(Coordinates coordinates, int index) throws InvalidIndexException, IndexOutOfBoundsException, EmptyCoordinatesException {
        synchronized (lock) {
            return shipGrid.removeGoodAt(coordinates, index);
        }
    }

    /**
     * Fills all the batteries of the ship to their maximum charge.
     */
    public void fillBatteries() {
        synchronized (lock) {
            shipGrid.fillBatteries();
        }
    }

    /**
     * Returns the total number of crew members currently present in the ship.
     *
     * @return the total number of crew members in the ship
     */
    @JsonIgnore
    public int getNumOfCrewMembers() {
        synchronized (lock) {
            return shipGrid.getNumOfCrewMembers();
        }
    }

    /**
     * Determines whether a shot in the specified direction and coordinate hits a target
     * on the ship's grid.
     *
     * @param direction  the direction in which the shot is fired
     * @param coordinate the specific coordinate along the given direction to check for a hit
     * @return the coordinates of the hit if a target is present, or null if no target is hit
     */
    @JsonIgnore
    public Coordinates isHitShot(Direction direction, int coordinate) {
        synchronized (lock) {
            return shipGrid.isHitShot(direction, coordinate);
        }
    }

    /**
     * Checks for fragmentation in the current ship and updates the error map accordingly.
     *
     * @return true if fragmentation errors are detected, false otherwise
     */
    public boolean checkFragmentation() {
        synchronized (lock) {
            errorList.clear();
            new FragmentationChecker(this, errorList).start();
            ArrayList<ShipError> tmp = new ArrayList<>(errorList);
            return !tmp.isEmpty();
        }
    }

    /**
     * Calculates the firepower of the ship based on its grid configuration.
     *
     * @return the calculated firepower of the ship as a double value
     */
    public double calculateFirePower() {
        synchronized (lock) {
            return shipGrid.calculateFirePower();
        }
    }

    /**
     * Calculates and returns the engine power of the ship.
     *
     * @return the calculated engine power as a double value
     */
    public int calculateEnginePower() {
        synchronized (lock) {
            return shipGrid.calculateEnginePower();
        }
    }

    /**
     * Activates the shield of the ship using coordinates of the engine and battery components.
     *
     * @param shieldCoordinates  the coordinates of the shield
     * @param batteryCoordinates the coordinates of the battery component providing charge for the shield
     * @throws InvalidIndexException     if the shield is already active, the battery is empty, or the
     *                                   provided coordinates do not correspond to a valid shield and battery
     * @throws EmptyCoordinatesException if either the engine or battery coordinates point to an empty location
     */
    public void activateShield(Coordinates shieldCoordinates, Coordinates batteryCoordinates) throws InvalidIndexException, EmptyCoordinatesException {
        synchronized (lock) {
            shipGrid.activateShield(shieldCoordinates, batteryCoordinates);
        }
    }

    /**
     * Calculates and returns a list of directions that are protected by active shields.
     * Once a shield's directions are added, it is deactivated.
     *
     * @return an ArrayList of unique directions that are protected by active shields
     */
    public ArrayList<Direction> calcShieldProtectedDirection() {
        synchronized (lock) {
            return shipGrid.calcShieldProtectedDirections();
        }
    }

    /**
     * Activates a cannon at the specified coordinates.
     *
     * @param cannonCoordinates  the coordinates of the cannon to be activated
     * @param batteryCoordinates the coordinates of the target battery to be used
     * @throws InvalidIndexException     if the provided coordinates are invalid or out of range
     * @throws EmptyCoordinatesException if the provided coordinates are empty
     */
    public void activateCannon(Coordinates cannonCoordinates, Coordinates batteryCoordinates) throws InvalidIndexException, EmptyCoordinatesException {
        synchronized (lock) {
            shipGrid.activateCannon(cannonCoordinates, batteryCoordinates);
        }
    }

    /**
     * Activates an engine at the specified coordinates.
     *
     * @param engineCoordinates  the coordinates of the engine to be activated
     * @param batteryCoordinates the coordinates of the target battery to be used
     * @throws InvalidIndexException     if the provided coordinates are invalid or out of range
     * @throws EmptyCoordinatesException if the provided coordinates are empty
     */
    public void activateEngine(Coordinates engineCoordinates, Coordinates batteryCoordinates) throws InvalidIndexException, EmptyCoordinatesException {
        synchronized (lock) {
            shipGrid.activateEngine(engineCoordinates, batteryCoordinates);
        }
    }

    /**
     * Retrieves the list of connected components.
     *
     * @return An ArrayList of ArrayLists, where each inner list contains
     * Coordinates objects representing a connected component.
     */
    public ArrayList<ArrayList<Coordinates>> getConnectedComponent() {
        synchronized (lock) {
            return this.connectedComponents;
        }
    }

    /**
     * Sets the list of connected components.
     *
     * @param connectedComponents the list of connected components, where each connected component
     *                            is represented as a list of Coordinates.
     */
    public void setConnectedComponent(ArrayList<ArrayList<Coordinates>> connectedComponents) {

        this.connectedComponents = connectedComponents;
    }

    /**
     * Computes the connected components of the ship structure using a FragmentationChecker.
     * and saves it in Ship class attributes. Those connected components can be retrieved using
     * {@code getConnectedComponents} method.
     */
    public void calculateConnectedComponents() {
        synchronized (lock) {
            new FragmentationChecker(this, errorList).calculateConnectedComponents();
        }
    }

    /**
     * Calculates and returns a list of directions that are protected by active cannons.
     * The method checks the state and orientation of each cannon to determine the directions
     * they protect, then shutdown all double cannons
     *
     * @return an ArrayList of {@code Direction} objects representing the directions
     * protected by the cannons based on their states and configurations.
     * Returns an empty list if no directions are protected.
     */
    public ArrayList<Integer> calcCannonProtectedCoordinates(Direction direction) {
        synchronized (lock) {
            return shipGrid.calcCannonProtectedCoordinates(direction);
        }
    }

    /**
     * Removes a crew member from the cabin located at the specified coordinates.
     * If the crew member is an alien, updates the state indicating if a purple or brown alien is present.
     *
     * @param coordinates the coordinates of the cabin from which the crew member is to be removed
     * @throws InvalidIndexException     if the component at the specified coordinates is not a cabin
     * @throws EmptyCoordinatesException if there is no component at the specified coordinates
     * @throws NoSuchElementException    if there is an attempt to remove a non-existent crew member
     */
    public void removeCrewMember(Coordinates coordinates) throws InvalidIndexException, EmptyCoordinatesException, NoSuchElementException, NotFoundException {
        synchronized (lock) {
            shipGrid.removeCrewMember(coordinates);
        }
    }

    /**
     * Retrieves goods from all cargo bays, categorized by their colors.
     * The goods are processed and prioritized in the order of colors: red, yellow, green, and blue.
     * Goods at the top of the arrayList are more valuable
     *
     * @return a list of Goods objects, sorted by their prioritization based on color categories.
     */
    @JsonIgnore
    public ArrayList<Goods> getGoodsSorted() {
        synchronized (lock) {
            return shipGrid.getGoodsSorted();
        }
    }

    /**
     * Retrieves the total number of batteries' current charge.
     *
     * @return the sum of current charges of all batteries
     */
    @JsonIgnore
    public int getNumOfBatteries() {
        synchronized (lock) {
            return shipGrid.getNumOfBatteries();
        }
    }

    /**
     * Removes all goods from the ship grid.
     */
    public void removeAllGoods() {
        synchronized (lock) {
            shipGrid.removeAllGoods();
        }
    }

    /**
     * Removes all batteries from the collection by iterating through them
     * and calling the reset method on each battery.
     */
    public void removeAllBatteries() {
        synchronized (lock) {
            shipGrid.removeAllBatteries();
        }
    }

    /**
     * Removes a charge from a battery at the specified coordinates if a battery is present.
     *
     * @param coordinates the coordinates of the component to remove a battery charge from
     * @throws InvalidIndexException     if the component at the given coordinates is not a battery
     * @throws EmptyCoordinatesException if there is no component at the provided coordinates, or if the battery container
     *                                   is empty
     */
    public void removeBatteryAt(Coordinates coordinates) throws InvalidIndexException, EmptyCoordinatesException {
        synchronized (lock) {
            shipGrid.removeBatterChargeAt(coordinates);
        }
    }

    /**
     * Removes all crew members from all cabins. If a crew member is an alien,
     * checks the alien's color and updates the corresponding flags
     * indicating the presence of purple or brown aliens.
     */
    public void removeAllCrewMembers() {
        synchronized (lock) {
            shipGrid.removeAllCrewMembers();
        }
    }

    /**
     * Retrieves a list of cabins that are connected to another cabin.
     *
     * @return an ArrayList of Cabin objects that are connected to another cabin
     */
    @JsonIgnore
    public ArrayList<Cabin> getCommunicatingCabins() {
        synchronized (lock) {
            return shipGrid.getCommunicatingCabins();
        }
    }

    /**
     * Adds a starter cabin to the center of the ship grid.
     *
     * @param component the starter cabin to be set in the center of the grid.
     * @throws RuntimeException if the given component is not a starter cabin.
     */
    public void addComponentToCenter(ShipComponent component) {
        synchronized (lock) {
            shipGrid.addComponentToCenter(component);
        }
    }


    /**
     * Removes all components from the ship grid and returns them as a list.
     * This method iterates through the entire grid configuration, collects all present components,
     * clears their positions in the grid by setting them to empty, and returns the collected components.
     *
     * @return an ArrayList containing all ShipComponent objects that were present in the grid
     */
    public ArrayList<ShipComponent> removeAndGetAllComponents() {
        synchronized (lock) {
            return shipGrid.removeAndGetAllComponents();
        }
    }

    /**
     * Fulfill every cabin that does not contain an alien with humans.
     */
    public void populateShipWithHumans() {
        synchronized (lock) {
            shipGrid.populateShipWithHumans();
        }
    }

    /**
     * Removes and destroys single-tile components from the ship grid.
     * This method identifies components in the grid that consist of only a single tile, removes them
     * from the connected components list, removes their representation from the ship grid, and
     * returns a list of coordinates representing the tiles that were destroyed.
     *
     * @return An ArrayList of ShipComponent representing the single-tile components that were removed.
     */
    public ArrayList<ShipComponent> removeSingleComponents() {
        synchronized (lock) {
            ArrayList<ShipComponent> destroyedComponents = new ArrayList<>();

            calculateConnectedComponents();
            ArrayList<ArrayList<Coordinates>> connectedComponentsCopy = new ArrayList<>(connectedComponents);

            //Iterates on the copy to avoid modification exception
            for (ArrayList<Coordinates> list : connectedComponentsCopy) {
                //Means that the component is composed only by one tile (not connected to any other tile)
                if (list.size() == 1) {
                    try {

                        ShipComponent destroyedComponent = getComponentAt(list.getFirst());
                        destroyedComponent.setIsSoldered(false);

                        //Removes that tile from the ship grid
                        removeComponentAt(list.getFirst());

                        destroyedComponents.add(destroyedComponent);

                        //Removes the component composed only by one tile from the list of connected components
                        connectedComponents.remove(list);

                    } catch (Exception e) {
                        throw new RuntimeException("Should not happen", e);
                    }
                }
            }

            return destroyedComponents;
        }
    }

    /**
     * Removes a specified number of battery charges and collects their associated coordinates.
     * This method is used to perform an automatic action when the player is disconnected.
     *
     * @param number the total number of battery charges to remove
     * @return an ArrayList of Coordinates representing the locations of the removed battery charges
     * @throws RuntimeException if the specified number of charges cannot be removed
     */
    public ArrayList<Coordinates> removeBatteries(int number) {
        synchronized (lock) {
            return shipGrid.removeBatteries(number);
        }
    }

    /**
     * Removes a specified number of crew members from the cabins and returns
     * their coordinates.
     * This is commonly used to remove a given number of crew members from the ship during automatic actions
     * performed by the server when the player is disconnected
     *
     * @param number the number of crew members to be removed
     * @return an ArrayList containing the coordinates of the removed crew members
     * @throws RuntimeException if unable to find the specified number
     *                          of crew members
     */
    public ArrayList<Coordinates> removeCrewMembers(int number) {
        synchronized (lock) {
            return shipGrid.removeCrewMembers(number);
        }
    }

    /**
     * Removes the specified goods from the cargo bays and returns the coordinates of the cargo bays
     * from which the goods were removed. If any of the goods cannot be found, a RuntimeException
     * is thrown.
     * @param goodsToBeRemoved a list of goods to be removed from the cargo bays
     * @return a list of coordinates representing the locations of the cargo bays from which the goods were removed
     * @throws RuntimeException if any of the specified goods cannot be found in the cargo bays
     */
    public ArrayList<Coordinates> removeGoods(ArrayList<Goods> goodsToBeRemoved){
        synchronized (lock) {
            return shipGrid.removeGoods(goodsToBeRemoved);
        }
    }

}

/**
 * This class represents the abstraction of an agent that controls if the ship has some fragmented branches
 *
 * @author Alessandro Palliccia
 */
@JsonIgnoreType
class FragmentationChecker implements Serializable {
    private static final Logger logger = LogManager.getLogger(FragmentationChecker.class);
    private final Ship ship;
    private final ArrayList<ShipError> errorList;
    /**
     * Represents the graph used in BFS, every key represents a node, every value is a list of adjacent nodes
     * EXAMPLE :
     * Node(x=0, y=0) : List(Node(x=0, y=1), Node(x=1, y=0)) this is the base case
     * ...
     * ...
     * Nodo(x=i, y=j) : List(Node(x=i, y=j+1), Node(x=i, y=j-1), Node(x=i+1, y=j),Node(x=i-1, y=j)) generic case
     */
    HashMap<Node, LinkedList<Node>> adjacencyMap;

    /**
     * A map that associates specific coordinates in the ship's grid to corresponding nodes
     * representing ship components within a graph structure.
     */
    HashMap<Coordinates, Node> nodesMap;

    //This list is updated every time that a search has done
    /**
     * A collection of nodes that are marked as "black" during the graph BFS search() method.
     */
    HashSet<Node> blackNodes;
    /**
     * Represents the radix vertex where BFS algorithms starts
     */
    private Node radix;

    public FragmentationChecker(Ship ship, ArrayList<ShipError> errorMap) {
        this.ship = ship;
        this.errorList = errorMap;
        adjacencyMap = new HashMap<>();
        nodesMap = new HashMap<>();
        blackNodes = new HashSet<>();
    }

    /**
     * Retrieves a node corresponding to the given ship component. If the node does not yet exist,
     * it creates a new node, assigns it the specified component, and stores the node in the internal map.
     *
     * @param component the ShipComponent for which the corresponding node is to be retrieved or created
     * @return the existing or newly created Node associated with the given component
     */
    private Node getNodeOrCreate(ShipComponent component) {
        if (nodesMap.containsKey(component.getCoordinates())) {
            return nodesMap.get(component.getCoordinates());
        } else {
            Node newNode = new Node(component, NodeColor.WHITE);
            nodesMap.put(component.getCoordinates(), newNode);
            return newNode;
        }
    }

    /**
     * This method is used to create the adjacency map that is the place where the BFS algorithm is executed.
     *
     * @author Alessandro Palliccia
     */
    private void createAdjacencyMap() {
        ShipGrid shipGrid = ship.getShipGrid(); //takes a reference to the current shipgrid
        ArrayList<ArrayList<Optional<ShipComponent>>> configuration = shipGrid.getConfiguration(); //get the configuration of the current shipGrid
        Iterator<ArrayList<Optional<ShipComponent>>> iter = configuration.iterator();
        while (iter.hasNext()) {
            Iterator<Optional<ShipComponent>> iter2 = iter.next().iterator();
            while (iter2.hasNext()) {
                Optional<ShipComponent> opt = iter2.next();
                if (opt.isPresent()) {
                    ShipComponent component = opt.get();
                    Node node = getNodeOrCreate(component); //creates a new node that encapsulate the current component in the iteration
                    if (radix == null) {
                        radix = node;
                    }
                    adjacencyMap.put(node, new LinkedList<>()); //put this node inside the adjacency map as key, the value is the list of all adjacent nodes(north, south, east, west) to that given node
                    //ADDS NODE AT NORTH IF PRESENT, if the current component got another component a north insert this north component in his adjacency list
                    if (shipGrid.notAdjacentToNorthBorder(component)) { //if the node is node not right to the north border
                        try {
                            Optional<ShipComponent> adjacent = shipGrid.getNorthComponent(component);
                            if (adjacent.isPresent() && adjacent.get().getSouth().isConnector() && component.getNorth().isConnector()) { //if the node at north is not null
                                LinkedList<Node> adjacentNodes = adjacencyMap.get(node); //gets the adjacency list for that node
                                adjacentNodes.add(getNodeOrCreate(adjacent.get()));
                            }
                        } catch (OutOfBoundException e) {
                            logger.error("Invalid behavior");
                        }
                    }
                    //ADDS NODE AT WEST IF PRESENT
                    if (shipGrid.notAdjacentToWestBorder(component)) {
                        try {
                            Optional<ShipComponent> adjacent = shipGrid.getWestComponent(component);
                            if (adjacent.isPresent() && adjacent.get().getEast().isConnector() && component.getWest().isConnector()) { //if the node at north is not null
                                LinkedList<Node> adjacentNodes = adjacencyMap.get(node); //gets the adjacency list for that node
                                adjacentNodes.add(getNodeOrCreate(adjacent.get())); //puts that north node into the list of adjacent nodes
                            }
                        } catch (OutOfBoundException e) {
                            logger.error("Invalid behavior");
                        }
                    }
                    //ADDS NODE AT SOUTH IF PRESENT
                    if (shipGrid.notAdjacentToSouthBorder(component)) {
                        try {
                            Optional<ShipComponent> adjacent = shipGrid.getSouthComponent(component);
                            if (adjacent.isPresent() && adjacent.get().getNorth().isConnector() && component.getSouth().isConnector()) { //if the node at north is not null
                                LinkedList<Node> adjacentNodes = adjacencyMap.get(node); //gets the adjacency list for that node
                                adjacentNodes.add(getNodeOrCreate(adjacent.get())); //puts that north node into the list of adjacent nodes
                            }
                        } catch (OutOfBoundException e) {
                            logger.error("Invalid behavior");
                        }
                    }
                    //ADDS NODE AT EAST IF PRESENT
                    if (shipGrid.notAdjacentToEastBorder(component)) {
                        try {
                            Optional<ShipComponent> adjacent = shipGrid.getEastComponent(component);
                            if (adjacent.isPresent() && adjacent.get().getWest().isConnector() && component.getEast().isConnector()) { //if the node at north is not null
                                LinkedList<Node> adjacentNodes = adjacencyMap.get(node); //gets the adjacency list for that node
                                adjacentNodes.add(getNodeOrCreate(adjacent.get())); //puts that north node into the list of adjacent nodes
                            }
                        } catch (OutOfBoundException e) {
                            logger.error("Invalid behavior");
                        }
                    }

                }
            }
        }
    }

    /**
     * Represents the BFS algorithms.
     *
     * @author Alessandro Palliccia
     */
    private void search() {
        resetColor();
        LinkedList<Node> nodes = new LinkedList<>();
        nodes.add(radix);
        Node currNode;
        while (!nodes.isEmpty()) {
            currNode = nodes.remove();
            for (Node adjacent : adjacencyMap.get(currNode)) {
                if (adjacent.color.equals(NodeColor.WHITE)) {
                    adjacent.color = NodeColor.GREY;
                    nodes.add(adjacent);
                }
            }
            currNode.color = NodeColor.BLACK;
            blackNodes.add(currNode);
        }
    }

    /**
     * Resets the color of all nodes in the adjacency map to WHITE and clears the list of black nodes.
     * This method prepares the graph for a new traversal or state reset.
     */
    public void resetColor() {
        for (Node node : adjacencyMap.keySet()) {
            node.color = NodeColor.WHITE;
        }
        blackNodes.clear();
    }

    /**
     * This function is used to confront the result of the search algorithms with the memorized shipgrid configuration.
     *
     * @author Alessandro Palliccia
     */
    private void confrontation() {
        ArrayList<ShipComponent> componentsFounded = new ArrayList<>();
        for (Node node : adjacencyMap.keySet()) {
            if (!node.color.equals(NodeColor.WHITE)) { //WHITE = not found, so I'm adding to list only nodes that are not white.
                ShipComponent component = node.getComponent();
                componentsFounded.add(component);
            }
        }
        checkFinalOutcome(componentsFounded);
    }

    /**
     * This function is used to compare the current array of the ship grid and the one's that is the result of BFS algorithm
     *
     * @param componentsFounded the result of BFS algorithm
     * @author Alessandro Palliccia
     */
    private void checkFinalOutcome(ArrayList<ShipComponent> componentsFounded) {
        ArrayList<ShipComponent> shipComponents = flatTwoLevelArrayList(ship.getShipGrid().getConfiguration());
        if (shipComponents.size() == componentsFounded.size() && shipComponents.containsAll(componentsFounded)) {
            return;
        } else errorList.add(new ShipError(radix.getComponent().getCoordinates(), AssemblyErrorType.SHIP_FRAGMENTED));
    }

    /**
     * This function is used to convert the two-dimensional ArrayList(arrayList of arrayList) into a one dimensional one
     *
     * @param toFlatten the arrayList that has to be flattened
     * @return the flattened arrayList
     * @author Alessandro Palliccia
     */
    private ArrayList<ShipComponent> flatTwoLevelArrayList(ArrayList<ArrayList<Optional<ShipComponent>>> toFlatten) {
        return toFlatten.stream().flatMap(Collection::stream).filter(Optional::isPresent).map(Optional::get).collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * This is the public method that is used to start the logic of this class
     *
     * @author Alessandro Palliccia
     */
    public void start() {
        createAdjacencyMap();
        if (radix != null) {
            search();
            confrontation();
        }
    }

    /**
     * Identifies and returns the connected components of the ship grid. A connected component
     * is defined as a group of ship components that are directly or indirectly connected
     * through adjacent connectors. The method constructs an adjacency map and uses a search
     * algorithm to find and group these connected components.
     * Connected components can be retrieved using {@code getConnectedComponent} method
     */
    public void calculateConnectedComponents() {
        createAdjacencyMap();
        ArrayList<ArrayList<Coordinates>> connectedComponents = new ArrayList<>();
        ArrayList<Coordinates> foundComponents = new ArrayList<>();
        ShipGrid shipGrid = ship.getShipGrid();
        ArrayList<ArrayList<Optional<ShipComponent>>> configuration = shipGrid.getConfiguration();
        Iterator<ArrayList<Optional<ShipComponent>>> iter = configuration.iterator();
        while (iter.hasNext()) {
            Iterator<Optional<ShipComponent>> iter2 = iter.next().iterator();
            while (iter2.hasNext()) {
                Optional<ShipComponent> opt = iter2.next();
                if (opt.isPresent()) {
                    ShipComponent component = opt.get();

                    if (!foundComponents.contains(component.getCoordinates())) {
                        radix = new Node(component, NodeColor.WHITE);
                        search();
                        ArrayList<Coordinates> foundCoordinates = new ArrayList<>();
                        for (Node node : blackNodes) {
                            foundCoordinates.add(node.getCoordinates());
                        }
                        connectedComponents.add(foundCoordinates);
                        foundComponents.addAll(foundCoordinates);
                    }
                }
            }
        }
        ship.setConnectedComponent(connectedComponents);
    }


    /**
     * this method returns the object ship that was searched for fragmentation
     *
     * @return ship
     * @author Pietro Pallotta
     */
    public Ship getShip() {
        return ship;
    }

    public Node getRadix() {
        return radix;
    }

}

/**
 * This class is used to represents a vertex in a graph, to perform BFS.
 * Every node contains only one and one ShipComponent
 *
 * @author Alessandro Palliccia
 */
@JsonIgnoreType
class Node implements Serializable {
    /**
     * Reference to the component contained by this node
     */
    private final ShipComponent component;
    /**
     * Every node has one color, this can change during his lifetime thanks to BFS algorithm
     */
    protected NodeColor color;

    public Node(ShipComponent component, NodeColor color) {
        this.component = component;
        this.color = color;
    }

    public ShipComponent getComponent() {
        return component;
    }

    public NodeColor getColor() {
        return color;
    }

    public Coordinates getCoordinates() {
        return component.getCoordinates();
    }
}

