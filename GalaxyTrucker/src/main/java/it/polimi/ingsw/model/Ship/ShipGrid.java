package it.polimi.ingsw.model.Ship;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.exceptions.*;
import it.polimi.ingsw.model.Card.Direction;
import it.polimi.ingsw.model.Crew.Alien;
import it.polimi.ingsw.model.Crew.AlienColor;
import it.polimi.ingsw.model.Crew.CrewMember;
import it.polimi.ingsw.model.DtoStateConvertible;
import it.polimi.ingsw.model.DtoTransformingCloneable;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.Goods.GoodsColor;
import it.polimi.ingsw.model.components.*;
import it.polimi.ingsw.utils.CoordinatesShifter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Represents the abstraction of the grid where ship components are placed. This class exposes methods
 * to set, remove, get or generally edit the configuration of tiles on the player's ship.
 *
 * @author Alessandro Palliccia, Pietro Pallotta
 */
@JsonIgnoreProperties("configuration")
public class ShipGrid implements Serializable, DtoTransformingCloneable, DtoStateConvertible {

    private static final long serialVersionUID = 1L;

    private static final Logger logger = LogManager.getLogger(ShipGrid.class);
    private final int HEIGHT = 5;
    private final int WIDTH = 7;
    private final int PURPLE_ALIEN_BONUS = 2;
    private final int BROWN_ALIEN_BONUS = 2;
    //Center coordinates in server representation of the ship grid: server coordinates are 0-based, meanwhile
    //client side coordinates are intended 4-based(X) and 5-based(Y)
    private final Coordinates CENTER_COORDINATES = new Coordinates(3, 2);
    private transient ArrayList<ArrayList<Optional<ShipComponent>>> configuration;
    private ArrayList<ArrayList<ShipComponent>> configurationNoOptional;
    private ArrayList<ArrayList<Boolean>> forbiddenCoordinates;
    private boolean isPurpleAlienPresent;
    private boolean isBrownAlienPresent;
    private double firePower;
    private double enginePower;
    private ArrayList<Direction> protectedDirections;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * class constructor
     *
     * @param isTrialGame type of the game, whether it's level 1 game or level 2.
     */
    public ShipGrid(boolean isTrialGame) {
        this.protectedDirections = new ArrayList<>();
        this.configurationNoOptional = new ArrayList<>();
        this.firePower = 0;
        this.enginePower = 0;
        initializeForbiddenCoordinates(isTrialGame);
        configuration = new ArrayList<>();
        for (int y = 0; y < HEIGHT; y++) {
            ArrayList<Optional<ShipComponent>> components = new ArrayList<>();
            for (int x = 0; x < WIDTH; x++) {
                components.add(Optional.empty());
            }
            configuration.add(components);
        }
    }

    public ShipGrid() {
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public void cloneConfiguration(ShipGrid clone) {
        ArrayList<ArrayList<Optional<ShipComponent>>> clonedConfiguration = new ArrayList<>();
        for (ArrayList<Optional<ShipComponent>> row : this.configuration) {
            ArrayList<Optional<ShipComponent>> clonedRow = new ArrayList<>();
            for (Optional<ShipComponent> componentOptional : row) {
                if (componentOptional.isPresent()) {
                    clonedRow.add(Optional.of(componentOptional.get().clone()));
                } else {
                    clonedRow.add(Optional.empty());
                }
            }
            clonedConfiguration.add(clonedRow);
        }
        clone.configuration = clonedConfiguration;
    }

    /**
     * Retrieves whether a given coordinate position is legal for component placement on the ship grid.
     *
     * @param coordinates the coordinates to check for legality
     * @return true if the position is legal for component placement, false otherwise
     */
    public boolean isCoordinateLegal(Coordinates coordinates) throws InvalidIndexException {
        if (coordinates.getX() < 0 || coordinates.getX() >= WIDTH || coordinates.getY() < 0 || coordinates.getY() >= HEIGHT) {
            throw new InvalidIndexException("Coordinates out of board limits");
        }
        return !forbiddenCoordinates.get(coordinates.getY()).get(coordinates.getX());
    }

    /**
     * Deactivates all active cannons in the current collection of cannons.
     *
     * @deprecated because unused
     */
    public void deactivateCannons() {
        ArrayList<Cannon> cannons = nonEmptyShipComponentStream(configuration).filter(c -> c.getLoadType() == LoadType.CANNON).map(c -> (Cannon) c).collect(Collectors.toCollection(ArrayList::new));
        for (Cannon cannon : cannons) {
            if (cannon.isDouble() && cannon.getIsActive()) cannon.deactivate();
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
        int x = coordinates.getX();
        int y = coordinates.getY();
        if (x < 0 || x >= WIDTH || y < 0 || y >= HEIGHT) {
            throw new InvalidIndexException("Invalid coordinates");
        }
        if (configuration.get(y).get(x).isPresent()) {
            throw new BusyException("Busy coordinates");
        }
        configuration.get(y).set(x, Optional.of(component));
        component.setCoordinates(coordinates);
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
        return component.getCoordinates().getY() < HEIGHT - 1;
    }

    /**
     * This method is used to know if the component is right to left the right side of the ship board (so if a components got X=width-1)
     *
     * @param component the component to be checked
     * @return true if the parameter is not right to the left of the right side of the ship board
     * @author Alessandro Palliccia
     */
    public boolean notAdjacentToEastBorder(ShipComponent component) {
        return component.getCoordinates().getX() < WIDTH - 1;
    }

    /**
     * Activates the engine located at the specified coordinates using the energy from the battery
     *
     * @param engineCoordinates  the coordinates of the engine to be activated
     * @param batteryCoordinates the coordinates of the battery to be used for activation
     * @throws InvalidIndexException     if the engine is not of type Engine, if the battery is not of
     *                                   type Battery, if the engine is not double, if the engine is already active, or if
     *                                   the battery container is empty
     * @throws EmptyCoordinatesException if the provided engine or battery coordinates do not correspond
     *                                   to any components
     */
    public void activateEngine(Coordinates engineCoordinates, Coordinates batteryCoordinates) throws InvalidIndexException, EmptyCoordinatesException {
        Optional<ShipComponent> engineOpt = getComponentAt(engineCoordinates);
        Optional<ShipComponent> batteryOpt = getComponentAt(batteryCoordinates);
        if (engineOpt.isPresent() && batteryOpt.isPresent()) {
            if (engineOpt.get().getLoadType().equals(LoadType.ENGINE) && batteryOpt.get().getLoadType().equals(LoadType.BATTERY)) {
                Engine engine = (Engine) engineOpt.get();
                Battery battery = (Battery) batteryOpt.get();
                if (engine.isDouble() && !engine.getIsActive() && battery.hasCharge()) {

                    //Battery charge is transformed into engine power
                    engine.activate();
                    battery.consumeOneCharge();
                } else {
                    throw new InvalidIndexException("Engine is not double, or engine is already active,or battery container is empty");
                }
            } else {
                throw new InvalidIndexException("Invalid coordinates for this command");
            }
        } else throw new EmptyCoordinatesException("Empty coordinates");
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
        Optional<ShipComponent> shieldOpt = getComponentAt(shieldCoordinates);
        Optional<ShipComponent> batteryOpt = getComponentAt(batteryCoordinates);
        if (shieldOpt.isPresent() && batteryOpt.isPresent()) {
            if (shieldOpt.get().getLoadType().equals(LoadType.SHIELD) && batteryOpt.get().getLoadType().equals(LoadType.BATTERY)) {
                Shield shield = (Shield) shieldOpt.get();
                Battery battery = (Battery) batteryOpt.get();
                if (!shield.isActive() && battery.hasCharge()) {

                    //Battery charge is transformed into shield protection
                    shield.activate();
                    battery.consumeOneCharge();

                } else throw new InvalidIndexException("Shield is already active, or battery container is empty");
            } else throw new InvalidIndexException("Invalid coordinates for this command");
        } else throw new EmptyCoordinatesException("Empty coordinates");
    }

/*================================GETTERS AREA==================================*/
    /**
     * getter of the cabins in the ship.
     *
     * @return cabins that are non empty
     */
    public ArrayList<Cabin> getCabins() {
        return nonEmptyShipComponentStream(configuration).filter(c -> c.getLoadType() == LoadType.HUMAN).map(c -> (Cabin) c).collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * getter of the batteries.
     *
     * @return non Empty batteries
     */
    public ArrayList<Battery> getBatteries() {
        return nonEmptyShipComponentStream(configuration).filter(c -> c.getLoadType() == LoadType.BATTERY).map(c -> (Battery) c).collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * getter of the cannons.
     *
     * @return the cannons activated in the ship
     */
    public ArrayList<Cannon> getCannons() {
        return nonEmptyShipComponentStream(configuration).filter(c -> c.getLoadType() == LoadType.CANNON).map(c -> (Cannon) c).collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * getter of the engines in the ship.
     *
     * @return Engines list
     */
    public ArrayList<Engine> getEngines() {
        return nonEmptyShipComponentStream(configuration).filter(c -> c.getLoadType() == LoadType.ENGINE).map(c -> (Engine) c).collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * getter of the shields.
     *
     * @return shields list
     */
    public ArrayList<Shield> getShields() {
        return nonEmptyShipComponentStream(configuration).filter(c -> c.getLoadType() == LoadType.SHIELD).map(c -> (Shield) c).collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * getter of Cargo bays.
     *
     * @return all the cargo bays in the ship
     */
    public ArrayList<CargoBay> getCargoBayes() {
        return nonEmptyShipComponentStream(configuration).filter(c -> c.getLoadType() == LoadType.GOODS).map(c -> (CargoBay) c).collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<ArrayList<ShipComponent>> getConfigurationNoOptional() {
        return configurationNoOptional;
    }

    boolean isPurpleAlienPresent() {
        return isPurpleAlienPresent;
    }

    boolean isBrownAlienPresent() {
        return isBrownAlienPresent;
    }

    int getHEIGHT() {
        return HEIGHT;
    }

    int getWIDTH() {
        return WIDTH;
    }

    ArrayList<Direction> getProtectedDirections() {
        return protectedDirections;
    }

    /**
     * Gets the number of non-empty optionals on the ship grid.
     *
     * @return the amount of non empty-optionals
     */
    int getNumOfComponents() {
        return nonEmptyShipComponentStream(configuration).toList().size();
    }

    /**
     * Retrieves the ship configuration
     *
     * @return an arraylist of an arraylist containing optionals. Every optional represents a ship component.
     * If the optional is empty, the ship component at that coordinates is considered as non-present.
     */
    public ArrayList<ArrayList<Optional<ShipComponent>>> getConfiguration() {
        return configuration;
    }

    /**
     * Retrieves the total number of human crew members on board.
     *
     * @return the total count of human crew members if present, 0 otherwise.
     */
    int getNumOfHumans() {
        return nonEmptyShipComponentStream(configuration).filter(c -> c.getLoadType() == LoadType.HUMAN).map(c -> (Cabin) c).
                mapToInt(Cabin::getNumOfHumans).sum();
    }

    /**
     * Calculates and returns the total number of crew members on board, including humans and aliens.
     *
     * @return the total count of crew members, including humans and aliens if present
     */
    int getNumOfCrewMembers() {
        int tmp = getNumOfHumans();
        if (isPurpleAlienPresent) tmp++;
        if (isBrownAlienPresent) tmp++;
        return tmp;
    }

    /**
     * Calculates and retrieves the firepower value of the entity.
     *
     * @return the firepower as a double value
     */
    public double getFirePower() {
        calculateCurrentFirePower();

        return firePower;
    }

    /**
     * Retrieves the power of the engine.
     *
     * @return the engine power as a double value
     */
    public double getEnginePower() {
        calculateCurrentEnginePower();

        return enginePower;
    }

    ArrayList<ArrayList<Boolean>> getForbiddenCoordinates() {
        return forbiddenCoordinates;
    }

    /**
     * Retrieves the total number of batteries' current charge.
     *
     * @return the sum of current charges of all batteries
     */
    int getNumOfBatteries() {
        ArrayList<Battery> batteries = nonEmptyShipComponentStream(configuration).filter(component -> component.getLoadType().equals(LoadType.BATTERY)).map(component -> (Battery) component).collect(Collectors.toCollection(ArrayList::new));
        int tmp = 0;
        for (Battery battery : batteries) {
            tmp += battery.getCurrentCharge();
        }
        return tmp;
    }

    /**
     * Retrieves the most valuable goods from all cargo bays, sorted by their colors.
     * The goods are processed and prioritized in the order of colors: red, yellow, green, and blue.
     * Goods at the top of the arrayList are more valuable
     *
     * @return a list of Goods objects, sorted by their prioritization based on color categories.
     */
    @JsonIgnore
    ArrayList<Goods> getGoodsSorted() {
        ArrayList<Goods> redList = new ArrayList<>();
        ArrayList<Goods> yellowList = new ArrayList<>();
        ArrayList<Goods> greenList = new ArrayList<>();
        ArrayList<Goods> blueList = new ArrayList<>();

        ArrayList<Goods> result = new ArrayList<>();
        ArrayList<CargoBay> cargoBayes = nonEmptyShipComponentStream(configuration).filter(component -> component.getLoadType().equals(LoadType.GOODS)).map(component -> (CargoBay) component).collect(Collectors.toCollection(ArrayList::new));
        for (CargoBay cargoBay : cargoBayes) {
            ArrayList<Goods> goods = cargoBay.getGoods();
            for (Goods good : goods) {
                switch (good.getColor()) {
                    case RED:
                        redList.add(good);
                        break;
                    case YELLOW:
                        yellowList.add(good);
                        break;
                    case GREEN:
                        greenList.add(good);
                        break;
                    case BLUE:
                        blueList.add(good);
                        break;
                }
            }
        }

        result.addAll(redList);
        result.addAll(yellowList);
        result.addAll(greenList);
        result.addAll(blueList);

        return result;
    }

    /**
     * Retrieves a list of cabins that are connected to another cabin.
     *
     * @return an ArrayList of Cabin objects that are connected to another cabin
     */
    @JsonIgnore
    ArrayList<Cabin> getCommunicatingCabins() {
        ArrayList<Cabin> cabins = nonEmptyShipComponentStream(configuration).filter(shipComponent -> shipComponent.getLoadType().equals(LoadType.HUMAN)).map(shipComponent -> (Cabin) shipComponent).collect(Collectors.toCollection(ArrayList::new));
        ArrayList<Cabin> communicatingCabins = new ArrayList<>();
        for (Cabin cabin : cabins) {
            try {
                if (isConnectedToCabin(cabin)) communicatingCabins.add(cabin);
            } catch (OutOfBoundException e) {
                logger.error("Invalid behaviour");
            }
        }
        return communicatingCabins;
    }

    /**
     * Retrieves the ship component located at the specified coordinates.
     *
     * @param coordinates the coordinates specifying the position of the component to retrieve
     * @return an Optional containing the ShipComponent if present at the specified coordinates, or an empty Optional if no component is present
     * @throws InvalidIndexException if the provided coordinates are out of bounds
     */
    Optional<ShipComponent> getComponentAt(Coordinates coordinates) throws InvalidIndexException {
        int x = coordinates.getX();
        int y = coordinates.getY();
        if (x < 0 || x >= WIDTH || y < 0 || y >= HEIGHT) {
            throw new InvalidIndexException("Invalid coordinates");
        }
        return configuration.get(y).get(x);
    }

    /**
     * Calculates the total firepower based on the active cannons and their configurations.
     * If the cannon is double and active, it gets deactivated after calculation.
     *
     * @return the total computed firepower as a double value
     */
    double calculateFirePower() {
        double tmp = 0;
        ArrayList<Cannon> cannons = nonEmptyShipComponentStream(configuration).filter(c -> c.getLoadType() == LoadType.CANNON).map(c -> (Cannon) c).collect(Collectors.toCollection(ArrayList::new));
        for (Cannon cannon : cannons) {
            if (!cannon.isDouble()) {
                if (cannon.getNorth().getType().equals(SideType.CANNON_HEAD)) tmp += 1;
                else tmp += 0.5;
            } else {
                if (cannon.getIsActive()) {
                    if (cannon.getNorth().getType().equals(SideType.CANNON_HEAD)) tmp += 2;
                    else tmp += 1;

                    //Means that every time that firepower has calculated, all double cannons were shut down
                    cannon.deactivate();
                }
            }
        }
        if (tmp > 0 && isPurpleAlienPresent) tmp += PURPLE_ALIEN_BONUS;
        this.firePower = tmp;
        return tmp;
    }

    /**
     * Calculates the total firepower based on the active cannons and their configurations.
     *
     * @return the total computed firepower as a double value
     * @author Daniele Panza
     */
    double calculateCurrentFirePower() {
        double tmp = 0;
        ArrayList<Cannon> cannons = nonEmptyShipComponentStream(configuration).filter(c -> c.getLoadType() == LoadType.CANNON).map(c -> (Cannon) c).collect(Collectors.toCollection(ArrayList::new));
        for (Cannon cannon : cannons) {
            if (!cannon.isDouble()) {
                if (cannon.getNorth().getType().equals(SideType.CANNON_HEAD)) tmp += 1;
                else tmp += 0.5;
            } else {
                if (cannon.getIsActive()) {
                    if (cannon.getNorth().getType().equals(SideType.CANNON_HEAD)) tmp += 2;
                    else tmp += 1;
                }
            }
        }
        if (tmp > 0 && isPurpleAlienPresent) tmp += PURPLE_ALIEN_BONUS;
        this.firePower = tmp;
        return tmp;
    }

    /**
     * Calculates the total engine power based on the active engines
     * If the engine is double and active, it gets deactivated after calculation.
     *
     * @return the total computed engine power as a double value
     */
    int calculateEnginePower() {
        int tmp = 0;
        ArrayList<Engine> engines = nonEmptyShipComponentStream(configuration).filter(c -> c.getLoadType() == LoadType.ENGINE).map(c -> (Engine) c).collect(Collectors.toCollection(ArrayList::new));
        for (Engine engine : engines) {
            if (!engine.isDouble()) {
                tmp += 1;
            } else {
                if (engine.getIsActive()) {
                    tmp += 2;

                    //Means that every time that engine power has calculated, all double engines were shut down
                    engine.deactivate();
                }
            }
        }
        if (tmp > 0 && isBrownAlienPresent) tmp += BROWN_ALIEN_BONUS;
        this.enginePower = tmp;
        return tmp;
    }

    /**
     * Calculates the total engine power based on the active engines
     *
     * @return the total computed engine power as a double value
     */
    int calculateCurrentEnginePower() {
        int tmp = 0;
        ArrayList<Engine> engines = nonEmptyShipComponentStream(configuration).filter(c -> c.getLoadType() == LoadType.ENGINE).map(c -> (Engine) c).collect(Collectors.toCollection(ArrayList::new));
        for (Engine engine : engines) {
            if (!engine.isDouble()) {
                tmp += 1;
            } else {
                if (engine.getIsActive()) {
                    tmp += 2;
                }
            }
        }
        if (tmp > 0 && isBrownAlienPresent) tmp += BROWN_ALIEN_BONUS;
        this.enginePower = tmp;
        return tmp;
    }

    /**
     * Calculates and returns a list of directions that are protected by active shields.
     * Once a shield's directions are added, it is deactivated.
     *
     * @return an ArrayList of unique directions that are protected by active shields
     */
    ArrayList<Direction> calcShieldProtectedDirections() {
        ArrayList<Direction> directions = new ArrayList<>();
        ArrayList<Shield> shields = nonEmptyShipComponentStream(configuration).filter(c -> c.getLoadType() == LoadType.SHIELD).map(c -> (Shield) c).collect(Collectors.toCollection(ArrayList::new));
        for (Shield shield : shields) {
            if (shield.isActive()) {
                ArrayList<Direction> shieldProtectedDirections = shield.getProtectedDirections();
                for (Direction direction : shieldProtectedDirections) {
                    if (!directions.contains(direction)) directions.add(direction);
                }
                shield.deactivate();
            }
        }
        this.protectedDirections = directions;
        return directions;
    }

    /**
     * Calculates the coordinates that cannons protect based on the specified direction.
     * This method processes the cannons to determine which coordinates are within their range of protection
     * and returns them as a list of integers.
     *
     * @param direction the direction to check for protected coordinates (e.g., TOP, LEFT, BOTTOM, RIGHT)
     * @return a list of integers representing the coordinates that are protected by the cannons. See meteor card rules.
     */
    ArrayList<Integer> calcCannonProtectedCoordinates(Direction direction) {
        ArrayList<Integer> tmp = new ArrayList<>();
        ArrayList<Cannon> cannons = nonEmptyShipComponentStream(configuration).filter(c -> c.getLoadType() == LoadType.CANNON).map(c -> (Cannon) c).collect(Collectors.toCollection(ArrayList::new));
        if (direction.equals(Direction.TOP)) {
            for (Cannon cannon : cannons) {
                if (cannon.getNorth().getType().equals(SideType.CANNON_HEAD)) {
                    //This cannon is protecting only his coordinate
                    if (!cannon.isDouble() || cannon.getIsActive()) {
                        tmp.add(cannon.getCoordinates().getX());
                        if (cannon.isDouble()) cannon.deactivate(); //disattivo subito il cannone doppio
                    }
                }
            }
        } else if (direction.equals(Direction.LEFT)) {
            for (Cannon cannon : cannons) {
                if (cannon.getWest().getType().equals(SideType.CANNON_HEAD)) {
                    //This cannon is protecting three coordinates
                    if (!cannon.isDouble() || cannon.getIsActive()) {
                        int y = cannon.getCoordinates().getY();
                        if (y - 1 >= 0) tmp.add(y - 1); //evito il controllo di coordinate potenzialmente non valide
                        tmp.add(y);
                        if (y + 1 < HEIGHT) tmp.add(y + 1);
                        if (cannon.isDouble()) cannon.deactivate();
                    }
                }
            }
        } else if (direction.equals(Direction.BOTTOM)) {
            for (Cannon cannon : cannons) {
                if (cannon.getSouth().getType().equals(SideType.CANNON_HEAD)) {
                    //This cannon is protecting three coordinates
                    if (!cannon.isDouble() || cannon.getIsActive()) {
                        int x = cannon.getCoordinates().getX();
                        if (x - 1 >= 0) tmp.add(x - 1);
                        tmp.add(x);
                        if (x + 1 < WIDTH) tmp.add(x + 1);
                        if (cannon.isDouble()) cannon.deactivate();
                    }
                }
            }
        } else if (direction.equals(Direction.RIGHT)) {
            for (Cannon cannon : cannons) {
                if (cannon.getEast().getType().equals(SideType.CANNON_HEAD)) {
                    //This cannon is protecting three coordinates
                    if (!cannon.isDouble() || cannon.getIsActive()) {
                        int y = cannon.getCoordinates().getY();
                        if (y - 1 >= 0) tmp.add(y - 1);
                        tmp.add(y);
                        if (y + 1 < HEIGHT) tmp.add(y + 1);
                        if (cannon.isDouble()) cannon.deactivate();
                    }
                }
            }
        }
        return tmp;
    }

    /**
     * Fills all the batteries of the ship to their maximum charge.
     */
    void fillBatteries() {
        ArrayList<Battery> batteries = nonEmptyShipComponentStream(configuration).filter(c -> c.getLoadType() == LoadType.BATTERY).map(c -> (Battery) c).collect(Collectors.toCollection(ArrayList::new));
        for (Battery battery : batteries) {
            battery.fillToMaxCharge();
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
    ShipComponent removeComponentAt(Coordinates coordinates) throws EmptyCoordinatesException, SolderedComponentException, InvalidIndexException {
        int x = coordinates.getX();
        int y = coordinates.getY();
        if (x < 0 || x >= WIDTH || y < 0 || y >= HEIGHT) {
            throw new InvalidIndexException("Invalid coordinates");
        }
        Optional<ShipComponent> optionalShipComponent = configuration.get(y).get(x);
        if (optionalShipComponent.isEmpty()) {
            throw new EmptyCoordinatesException("Empty coordinates, not available");
        }
        if (optionalShipComponent.get().getIsSoldered()) {
            throw new SolderedComponentException("Soldered components cannot be removed");
        }
        configuration.get(y).set(x, Optional.empty());
        return optionalShipComponent.get();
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
    void rotateComponentAt(Coordinates coordinates, RotateDirection direction, int angle) throws SolderedComponentException, EmptyCoordinatesException, InvalidIndexException {
        Optional<ShipComponent> component = getComponentAt(coordinates);
        if (component.isEmpty()) {
            throw new EmptyCoordinatesException("Empty coordinates, not available");
        }
        if (component.get().getIsSoldered()) {
            throw new SolderedComponentException("Soldered components cannot be rotated");
        }
        int counter = angle / 90;
        for (int i = 0; i < counter; i++) {
            component.get().rotate(direction);
        }
    }

    /**
     * Adds a human crew member to a cabin at the specified coordinates on the ship grid.
     * If the component at the given coordinates is a cabin and has available space,
     * a new crew member is added. Throws exceptions if the coordinates are invalid,
     * empty, or point to an incompatible component.
     *
     * @param coordinates the grid coordinates where a human crew member should be added
     * @throws InvalidIndexException     if the coordinates are not valid within the ship grid
     * @throws EmptyCoordinatesException if there is no component located at the given coordinates
     */
    void addHumanAt(Coordinates coordinates) throws InvalidIndexException, EmptyCoordinatesException, CollectionSizeLimitExceeded {
        Optional<ShipComponent> component = getComponentAt(coordinates);
        if (component.isPresent()) {
            ShipComponent newComponent = component.get();
            if (newComponent.getLoadType().equals(LoadType.HUMAN)) {
                ((Cabin) newComponent).addCrewMember(new CrewMember());
            } else throw new InvalidIndexException("Not a cabin");
        } else throw new EmptyCoordinatesException("No such component");
    }

    /**
     * Adds an alien of the specified color to a cabin located at the given coordinates.
     *
     * @param coordinates the coordinates where the alien will be added
     * @param alienColor  the color of the alien to be added
     * @throws InvalidIndexException       if the specified location is not suitable for adding an alien,
     *                                     such as an invalid cabin, a starter cabin, or lack of connection to the appropriate alien module
     * @throws EmptyCoordinatesException   if no ship component exists at the specified coordinates
     * @throws CollectionSizeLimitExceeded if adding the alien exceeds the maximum allowable size of the collection
     */
    void addAlienAt(Coordinates coordinates, AlienColor alienColor) throws InvalidIndexException, EmptyCoordinatesException, CollectionSizeLimitExceeded {
        Optional<ShipComponent> component = getComponentAt(coordinates);
        if (component.isPresent()) {
            try {
                if (isConnectedToModule(component.get(), alienColor)) {
                    ShipComponent newComponent = component.get();
                    if (newComponent.getLoadType().equals(LoadType.HUMAN)) {
                        Cabin cabin = (Cabin) newComponent;
                        if (!cabin.getIsStarter()) {
                            cabin.addCrewMember(new Alien(alienColor));
                            if (alienColor.equals(AlienColor.PURPLE)) isPurpleAlienPresent = true;
                            else isBrownAlienPresent = true;
                        } else throw new InvalidIndexException("You can't put an alien in a starter cabin");
                    } else throw new InvalidIndexException("Not a cabin");
                } else {
                    throw new InvalidIndexException("Not connected to an alien module of that color");
                }
            } catch (OutOfBoundException e) {
                logger.error("This should not happen", e);
            }
        } else throw new EmptyCoordinatesException("No such component");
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
    void removeCrewMember(Coordinates coordinates) throws InvalidIndexException, EmptyCoordinatesException, NotFoundException {
        Optional<ShipComponent> component = getComponentAt(coordinates);
        if (component.isPresent()) {
            ShipComponent newComponent = component.get();
            if (newComponent.getLoadType().equals(LoadType.HUMAN)) {
                Cabin cabin = (Cabin) newComponent;
                CrewMember crewMember = cabin.removeCrewMember();
                if (crewMember.isAlien()) {
                    Alien alien = (Alien) crewMember;
                    if (alien.getColor().equals(AlienColor.PURPLE)) {
                        isPurpleAlienPresent = false;
                    } else {
                        isBrownAlienPresent = false;
                    }
                }
            } else throw new InvalidIndexException("Not a cabin");
        } else throw new EmptyCoordinatesException("No such component");
    }

    /**
     * Adds goods to a cargo bay on the ship grid at the specified coordinates.
     * If the component at the given coordinates is a cargo bay and the goods are compatible,
     * the goods are added to the cargo bay.
     *
     * @param coordinates the grid coordinates where the goods should be added
     * @param goods       the goods to be added to the cargo bay
     * @throws InvalidIndexException     if the coordinates are not valid within the ship grid
     *                                   or if the goods are incompatible with the cargo bay
     * @throws EmptyCoordinatesException if there is no component located at the given coordinates
     * @throws BusyException             if the cargo bay is currently occupied
     */
    void addGoodAt(Coordinates coordinates, Goods goods) throws InvalidIndexException, EmptyCoordinatesException, BusyException {
        Optional<ShipComponent> component = getComponentAt(coordinates);
        if (component.isPresent()) {
            ShipComponent newComponent = component.get();
            if (newComponent.getLoadType().equals(LoadType.GOODS)) {
                CargoBay cargoBay = (CargoBay) newComponent;
                if (!(goods.getColor().equals(GoodsColor.RED) && !cargoBay.getCargoHoldType().equals(CargoHoldType.SPECIAL))) {
                    if (cargoBay.getGoods().size() >= cargoBay.getCapacity()) {
                        throw new BusyException("Cargo bay is full");
                    }
                    cargoBay.addGoods(goods);
                } else {
                    throw new InvalidIndexException("You can't put a red good in a not red cargo bay");
                }
            } else {
                throw new InvalidIndexException("Not a cargo bay");
            }
        } else {
            throw new EmptyCoordinatesException("No such component");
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
    Goods removeGoodAt(Coordinates coordinates, int index) throws InvalidIndexException, EmptyCoordinatesException, IndexOutOfBoundsException {
        Optional<ShipComponent> component = getComponentAt(coordinates);
        if (component.isPresent()) {
            ShipComponent newComponent = component.get();
            if (newComponent.getLoadType().equals(LoadType.GOODS)) {
                CargoBay cargoBay = (CargoBay) newComponent;
                return cargoBay.removeGoods(index);
            } else throw new InvalidIndexException("Not a cargo bay");
        } else {
            throw new EmptyCoordinatesException("No such component");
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
    void removeBatterChargeAt(Coordinates coordinates) throws InvalidIndexException, EmptyCoordinatesException {
        Optional<ShipComponent> component = getComponentAt(coordinates);
        if (component.isPresent()) {
            ShipComponent newComponent = component.get();
            if (newComponent.getLoadType().equals(LoadType.BATTERY)) {
                Battery battery = (Battery) newComponent;
                if (battery.hasCharge()) battery.consumeOneCharge();
                else throw new EmptyCoordinatesException("That battery is out of charge");
            } else {
                throw new InvalidIndexException("Not a battery");
            }
        } else {
            throw new EmptyCoordinatesException("No such component");
        }
    }

    /**
     * Activates a cannon if it meets the required conditions and uses a charge from the corresponding battery.
     * This operation ensures the cannon and battery have valid configurations and that sufficient resources are available.
     *
     * @param cannonCoordinates  the coordinates of the cannon to be activated
     * @param batteryCoordinates the coordinates of the battery associated with the cannon
     * @throws InvalidIndexException     if the provided coordinates or the configuration do not allow for the operation by game rules
     * @throws EmptyCoordinatesException if either the cannon or battery coordinates do not reference a valid component
     */
    void activateCannon(Coordinates cannonCoordinates, Coordinates batteryCoordinates) throws InvalidIndexException, EmptyCoordinatesException {
        Optional<ShipComponent> cannonOpt = getComponentAt(cannonCoordinates);
        Optional<ShipComponent> batteryOpt = getComponentAt(batteryCoordinates);
        if (cannonOpt.isPresent() && batteryOpt.isPresent()) {
            if (cannonOpt.get().getLoadType().equals(LoadType.CANNON) && batteryOpt.get().getLoadType().equals(LoadType.BATTERY)) {
                Cannon cannon = (Cannon) cannonOpt.get();
                Battery battery = (Battery) batteryOpt.get();
                if (cannon.isDouble() && !cannon.getIsActive() && battery.hasCharge()) {

                    //Battery charge is transformed into cannon firepower
                    cannon.activate();
                    battery.consumeOneCharge();
                } else {
                    throw new InvalidIndexException("Cannon is not double, or cannon is already active, or battery container is empty");
                }
            } else throw new InvalidIndexException("Invalid coordinates for this command");
        } else {
            throw new EmptyCoordinatesException("Empty coordinates");
        }
    }

    /**
     * Determines if the shot hits a target and returns hit coordinates or null.
     *
     * @param direction  the firing direction
     * @param coordinate the starting coordinate
     * @return coordinates of hit component or null if missed
     */
    Coordinates isHitShot(Direction direction, int coordinate) {
        if (alwaysMissed(direction, coordinate)) {
            return null;
        }

        Coordinates searchCoordinates;
        java.util.function.Function<Coordinates, Coordinates> shifter;

        switch (direction) {
            case TOP:
                searchCoordinates = new Coordinates(coordinate, 0);
                shifter = CoordinatesShifter::shiftDown;
                break;
            case BOTTOM:
                searchCoordinates = new Coordinates(coordinate, HEIGHT - 1);
                shifter = CoordinatesShifter::shiftUp;
                break;
            case LEFT:
                searchCoordinates = new Coordinates(0, coordinate);
                shifter = CoordinatesShifter::shiftRight;
                break;
            case RIGHT:
                searchCoordinates = new Coordinates(WIDTH - 1, coordinate);
                shifter = CoordinatesShifter::shiftLeft;
                break;
            default:
                return null;
        }

        try {
            //If reeached ship grid bounds
            while (searchCoordinates.getX() >= 0 && searchCoordinates.getX() < WIDTH &&
                    searchCoordinates.getY() >= 0 && searchCoordinates.getY() < HEIGHT) {

                Optional<ShipComponent> component = getComponentAt(searchCoordinates);
                if (component.isPresent()) {
                    //if the component is present, is the hit component
                    return component.get().getCoordinates();
                }

                searchCoordinates = shifter.apply(searchCoordinates);
            }
            //That direction was empty
            return null;
        } catch (InvalidIndexException e) {
            return null;
        }
    }

    /**
     * Checks if the given ship component is connected to an alien module of the specified color.
     * A connection is determined by the adjacency of the component to another component
     * that is an alien module with compatible connectors and the specified alien color.
     *
     * @param component  the ship component to be checked for adjacency and connectivity
     * @param alienColor the specified color of the alien module to check for connectivity
     * @return true if the component is connected to an alien module of the specified color; false otherwise
     */
    boolean isConnectedToModule(ShipComponent component, AlienColor alienColor) throws OutOfBoundException {

        if (notAdjacentToNorthBorder(component)) {
            Optional<ShipComponent> adjacent = getNorthComponent(component);
            if (adjacent.isPresent()) {
                ShipComponent adjacentComponent = adjacent.get();
                if (adjacentComponent.getLoadType().equals(LoadType.ALIEN)) {
                    AlienModule alienModule = (AlienModule) adjacentComponent;

                    //I'm assuming that these connectors are compatible, this should be always true.
                    if (adjacentComponent.getSouth().isConnector() && component.getNorth().isConnector() && alienModule.getColor().equals(alienColor))
                        return true;
                }
            }
        }

        if (notAdjacentToWestBorder(component)) {
            Optional<ShipComponent> adjacent = getWestComponent(component);
            if (adjacent.isPresent()) {
                ShipComponent adjacentComponent = adjacent.get();
                if (adjacentComponent.getLoadType().equals(LoadType.ALIEN)) {
                    AlienModule alienModule = (AlienModule) adjacentComponent;

                    //I'm assuming that these connectors are compatible, this should be always true.
                    if (adjacentComponent.getEast().isConnector() && component.getWest().isConnector() && alienModule.getColor().equals(alienColor))
                        return true;
                }
            }
        }

        if (notAdjacentToEastBorder(component)) {
            Optional<ShipComponent> adjacent = getEastComponent(component);
            if (adjacent.isPresent()) {
                ShipComponent adjacentComponent = adjacent.get();
                if (adjacentComponent.getLoadType().equals(LoadType.ALIEN)) {
                    AlienModule alienModule = (AlienModule) adjacentComponent;

                    //I'm assuming that these connectors are compatible, this should be always true.
                    if (adjacentComponent.getWest().isConnector() && component.getEast().isConnector() && alienModule.getColor().equals(alienColor))
                        return true;
                }
            }
        }

        if (notAdjacentToSouthBorder(component)) {
            Optional<ShipComponent> adjacent = getSouthComponent(component);
            if (adjacent.isPresent()) {
                ShipComponent adjacentComponent = adjacent.get();
                if (adjacentComponent.getLoadType().equals(LoadType.ALIEN)) {
                    AlienModule alienModule = (AlienModule) adjacentComponent;

                    //I'm assuming that these connectors are compatible, this should be always true.
                    if (adjacentComponent.getNorth().isConnector() && component.getSouth().isConnector() && alienModule.getColor().equals(alienColor))
                        return true;
                }
            }
        }
        return false;
    }

    /**
     * Removes all goods from the cargo bays by resetting each cargo bay.
     */
    void removeAllGoods() {
        ArrayList<CargoBay> cargoBayes = nonEmptyShipComponentStream(configuration).filter(component -> component.getLoadType().equals(LoadType.GOODS)).map(component -> (CargoBay) component).collect(Collectors.toCollection(ArrayList::new));
        for (CargoBay cargoBay : cargoBayes) {
            cargoBay.reset();
        }
    }

    /**
     * Removes all batteries from the collection by iterating through them
     * and calling the reset method on each battery.
     */
    void removeAllBatteries() {
        ArrayList<Battery> batteries = nonEmptyShipComponentStream(configuration).filter(component -> component.getLoadType().equals(LoadType.BATTERY)).map(component -> (Battery) component).collect(Collectors.toCollection(ArrayList::new));
        for (Battery battery : batteries) {
            battery.reset();
        }
    }

    /**
     * Removes all crew members from all cabins. If a crew member is an alien,
     * checks the alien's color and updates the corresponding flags
     * indicating the presence of purple or brown aliens.
     */
    void removeAllCrewMembers() {
        ArrayList<Cabin> cabins = nonEmptyShipComponentStream(configuration).filter(shipComponent -> shipComponent.getLoadType().equals(LoadType.HUMAN)).map(shipComponent -> (Cabin) shipComponent).collect(Collectors.toCollection(ArrayList::new));
        for (Cabin cabin : cabins) {
            LinkedList<CrewMember> members = cabin.getCrewMembers();
            if (!members.isEmpty() && members.getFirst().isAlien()) {
                Alien alien = (Alien) members.getFirst();
                if (alien.getColor().equals(AlienColor.PURPLE)) {
                    isPurpleAlienPresent = false;
                } else if (alien.getColor().equals(AlienColor.BROWN)) {
                    isBrownAlienPresent = false;
                }
            }
            members.clear();
        }
        isPurpleAlienPresent = false;
        isBrownAlienPresent = false;
    }

    /**
     * Determines whether the given ship component is directly connected to a cabin.
     * The method checks all four cardinal directions (north, west, east, and south) to find an adjacent cabin.
     *
     * @param component the ship component to be checked for adjacency to a cabin
     * @return true if the given component is adjacent to a cabin; false otherwise
     * @throws OutOfBoundException if the component is outside the bounds of the ship grid
     */
    @JsonIgnore
    boolean isConnectedToCabin(ShipComponent component) throws OutOfBoundException {
        //NORTH CHECK
        if (notAdjacentToNorthBorder(component)) {
            Optional<ShipComponent> adjacent = getNorthComponent(component);
            if (adjacent.isPresent()) {
                ShipComponent adjacentComponent = adjacent.get();
                if (adjacentComponent.getLoadType().equals(LoadType.HUMAN)) return true;
            }
        }
        //WEST CHECK
        if (notAdjacentToWestBorder(component)) {
            Optional<ShipComponent> adjacent = getWestComponent(component);
            if (adjacent.isPresent()) {
                ShipComponent adjacentComponent = adjacent.get();
                if (adjacentComponent.getLoadType().equals(LoadType.HUMAN)) return true;
            }
        }

        //EAST CHECK
        if (notAdjacentToEastBorder(component)) {
            Optional<ShipComponent> adjacent = getEastComponent(component);
            if (adjacent.isPresent()) {
                ShipComponent adjacentComponent = adjacent.get();
                if (adjacentComponent.getLoadType().equals(LoadType.HUMAN)) return true;
            }
        }

        //SOUTH CHECK
        if (notAdjacentToSouthBorder(component)) {
            Optional<ShipComponent> adjacent = getSouthComponent(component);
            if (adjacent.isPresent()) {
                ShipComponent adjacentComponent = adjacent.get();
                return adjacentComponent.getLoadType().equals(LoadType.HUMAN);
            }
        }
        return false;
    }

    /**
     * Adds a starter cabin to the center of the ship grid.
     *
     * @param component the starter cabin to be set in the center of the grid.
     * @throws RuntimeException if the given component is not a starter cabin.
     */
    void addComponentToCenter(ShipComponent component) {
        try {
            if (component.getLoadType().equals(LoadType.HUMAN)) {
                Cabin cabin = (Cabin) component;
                if (cabin.getIsStarter()) {
                    setComponentAt(CENTER_COORDINATES, component);
                } else throw new RuntimeException("Cabin must be a starter one");
            } else throw new RuntimeException("Component must be of type human");
        } catch (BusyException | InvalidIndexException e) {
            throw new RuntimeException("Invalid behaviour", e);
        }
    }

    /**
     * Removes all components from the ship grid and returns them as a list.
     * This method iterates through the entire grid configuration, collects all present components,
     * clears their positions in the grid by setting them to empty, and returns the collected components.
     *
     * @return an ArrayList containing all ShipComponent objects that were present in the grid
     */
    ArrayList<ShipComponent> removeAndGetAllComponents() {
        ArrayList<ShipComponent> tmp = new ArrayList<>();
        for (ArrayList<Optional<ShipComponent>> list : configuration) {
            for (Optional<ShipComponent> comp : list) {
                if (comp.isPresent()) {
                    tmp.add(comp.get());
                    list.set(list.indexOf(comp), Optional.empty());
                }
            }
        }
        return tmp;
    }

    /**
     * Fulfill every cabin that does not contain an alien with humans.
     */
    void populateShipWithHumans() {
        ArrayList<Cabin> cabins = nonEmptyShipComponentStream(configuration).filter(shipComponent -> shipComponent.getLoadType().equals(LoadType.HUMAN)).map(shipComponent -> (Cabin) shipComponent).collect(Collectors.toCollection(ArrayList::new));
        for (Cabin cabin : cabins) {
            cabin.fullFill();
        }
    }

    /**
     * Removes a specified number of battery charges and collects their associated coordinates.
     * This is commonly used to remove a given number of batteries from the ship during automatic actions
     * performed by the server when the player is disconnected
     *
     * @param number the total number of battery charges to remove
     * @return an ArrayList of Coordinates representing the locations of the removed battery charges
     * @throws RuntimeException if the specified number of charges cannot be removed
     */
    ArrayList<Coordinates> removeBatteries(int number) {
        ArrayList<Coordinates> coordinates = new ArrayList<>();
        ArrayList<Battery> batteries = nonEmptyShipComponentStream(configuration).filter(component -> component.getLoadType().equals(LoadType.BATTERY)).map(component -> (Battery) component).collect(Collectors.toCollection(ArrayList::new));
        for (Battery battery : batteries) {
            int batteryCharge = battery.getCurrentCharge();
            while (battery.getCurrentCharge() > 0) {
                battery.consumeOneCharge();
                number--;
                coordinates.add(battery.getCoordinates());
                if (number == 0) return coordinates;
            }
        }
        throw new RuntimeException("Unable to find batteries");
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
    ArrayList<Coordinates> removeCrewMembers(int number) {
        ArrayList<Coordinates> coordinates = new ArrayList<>();
        ArrayList<Cabin> cabins = nonEmptyShipComponentStream(configuration).filter(shipComponent -> shipComponent.getLoadType().equals(LoadType.HUMAN)).map(shipComponent -> (Cabin) shipComponent).collect(Collectors.toCollection(ArrayList::new));
        for (Cabin cabin : cabins) {
            while (!cabin.isEmpty()) {
                try {
                    removeCrewMember(cabin.getCoordinates());
                    number--;
                    coordinates.add(cabin.getCoordinates());
                    if (number == 0) return coordinates;
                } catch (Exception e) {
                    throw new RuntimeException("Unable to find crew members");
                }

            }
        }
        throw new RuntimeException("Unable to find crew members");
    }

    /**
     * Removes the specified goods from the cargo bays and returns the coordinates of the cargo bays
     * from which the goods were removed. If any of the goods cannot be found, a RuntimeException
     * is thrown.
     *
     * @param goodsToBeRemoved a list of goods to be removed from the cargo bays
     * @return a list of coordinates representing the locations of the cargo bays from which the goods were removed
     * @throws RuntimeException if any of the specified goods cannot be found in the cargo bays
     */
    ArrayList<Coordinates> removeGoods(ArrayList<Goods> goodsToBeRemoved) {
        ArrayList<Coordinates> coordinates = new ArrayList<>();
        ArrayList<CargoBay> cargoBayes = nonEmptyShipComponentStream(configuration).filter(component -> component.getLoadType().equals(LoadType.GOODS)).map(component -> (CargoBay) component).collect(Collectors.toCollection(ArrayList::new));
        for (CargoBay cargoBay : cargoBayes) {
            ArrayList<Goods> copy = new ArrayList<>(goodsToBeRemoved);
            for (Goods good : copy) {
                if (cargoBay.isEmpty()) break;
                else if (cargoBay.containsGoods(good)) {
                    cargoBay.removeGoods(good);
                    goodsToBeRemoved.remove(good);
                    coordinates.add(cargoBay.getCoordinates());
                    if (goodsToBeRemoved.isEmpty()) return coordinates;
                }
            }
        }
        throw new RuntimeException("Unable to find goods");
    }

    private void cloneForbiddenCoordinates(ShipGrid clone) {
        clone.forbiddenCoordinates = new ArrayList<>();
        for (ArrayList<Boolean> row : forbiddenCoordinates) {
            clone.forbiddenCoordinates.add(new ArrayList<>(row));
        }
    }

    private void cloneConfigurationNoOptional(ShipGrid clone) {
        clone.configurationNoOptional = new ArrayList<>();
        for (ArrayList<ShipComponent> row : configurationNoOptional) {
            clone.configurationNoOptional.add(new ArrayList<>(row).stream().map((a) -> {
                if (a != null) return a.clone();
                else return null;
            }).collect(Collectors.toCollection(ArrayList::new)));
        }
    }

    /**
     * This method is used to create the grid associated with player's ship
     *
     * @param isTrialGame specify if this is a trial game
     */
    private void initializeForbiddenCoordinates(boolean isTrialGame) {
        ArrayList<ArrayList<Boolean>> res;
        if (isTrialGame) {
            Boolean[][] startValues = {{true, true, true, false, true, true, true}, {true, true, false, false, false, true, true}, {true, false, false, false, false, false, true}, {true, false, false, false, false, false, true}, {true, false, false, true, false, false, true}};
            res = new ArrayList<>();
            for (Boolean[] level1 : startValues) {
                ArrayList<Boolean> list = new ArrayList<>(Arrays.asList(level1));
                res.add(list);
            }
        } else {
            Boolean[][] startValues = {{true, true, false, true, false, true, true}, {true, false, false, false, false, false, true}, {false, false, false, false, false, false, false}, {false, false, false, false, false, false, false}, {false, false, false, true, false, false, false}};
            res = new ArrayList<>();
            for (Boolean[] level1 : startValues) {
                ArrayList<Boolean> list = new ArrayList<>(Arrays.asList(level1));
                res.add(list);
            }
        }
        forbiddenCoordinates = res;
    }

    /**
     * Determines if a given coordinate in a specific direction is always outside the range of a cannon shot or a meteor.
     *
     * @param direction  the direction to check
     * @param coordinate the coordinate value to evaluate
     * @return true if the coordinate is always out of bounds for the direction, false otherwise
     */
    private boolean alwaysMissed(Direction direction, int coordinate) {
        if ((direction.equals(Direction.BOTTOM) || direction.equals(Direction.TOP)) && (coordinate < 0 || coordinate >= WIDTH)) {
            return true;
        }
        if ((direction.equals(Direction.LEFT) || direction.equals(Direction.RIGHT)) && (coordinate < 0 || coordinate >= HEIGHT)) {
            return true;
        }
        return false;
    }

    private Stream<ShipComponent> nonEmptyShipComponentStream(ArrayList<ArrayList<Optional<ShipComponent>>> configuration) {
        return configuration.stream().flatMap(Collection::stream).filter(Optional::isPresent).map(Optional::get);
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public ShipGrid clone() {
        try {
            //Converts the class into a serializable version
            toDTO();
            ShipGrid clone = (ShipGrid) super.clone();
            clone.isPurpleAlienPresent = this.isPurpleAlienPresent;
            clone.isBrownAlienPresent = this.isBrownAlienPresent;
            clone.firePower = this.firePower;
            clone.enginePower = this.enginePower;
            clone.protectedDirections = new ArrayList<>(this.protectedDirections);

            if (this.forbiddenCoordinates != null) cloneForbiddenCoordinates(clone);
            if (this.configurationNoOptional != null) cloneConfigurationNoOptional(clone);
            if (this.configuration != null) cloneConfiguration(clone);
            return clone;
        } catch (CloneNotSupportedException e) {
            logger.error("Clone not supported");
            throw new RuntimeException();
        }
    }

    @Override
    public void toDTO() {
        ArrayList<ArrayList<ShipComponent>> res = new ArrayList<>();

        for (ArrayList<Optional<ShipComponent>> row : configuration) {
            ArrayList<ShipComponent> tmp = new ArrayList<>();
            for (Optional<ShipComponent> cell : row) {
                if (cell.isPresent()) {
                    tmp.add(cell.get());
                } else {
                    tmp.add(null);
                }
            }
            res.add(tmp);
        }
        configurationNoOptional = res;
    }

    @Override
    public void toEntity() {
        ArrayList<ArrayList<Optional<ShipComponent>>> res = new ArrayList<>();
        for (ArrayList<ShipComponent> row : configurationNoOptional) {
            ArrayList<Optional<ShipComponent>> tmp = new ArrayList<>();
            for (ShipComponent cell : row) {
                if (cell != null) {
                    tmp.add(Optional.of(cell));
                } else {
                    tmp.add(Optional.empty());
                }
            }
            res.add(tmp);
        }
        configuration = res;
    }
}
