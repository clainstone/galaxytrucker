package it.polimi.ingsw.model.Ship;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonIgnoreType;
import it.polimi.ingsw.exceptions.*;
import it.polimi.ingsw.model.Card.Direction;
import it.polimi.ingsw.model.Goods.Goods;
import it.polimi.ingsw.model.components.*;
import it.polimi.ingsw.model.Crew.*;
import it.polimi.ingsw.model.Player.Player;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.Serializable;
import java.util.*;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;


@JsonIgnoreProperties(value = {"p1"})
public class Ship implements Serializable {
    private transient Player p1; //sarebbe piu' chiaro rinominarlo player
    private ShipGrid shipGrid;
    private ShipDiscart shipDiscart;
    private float firePower; // lo toglierei perche' ogni volta va ricalcolato per evitare errori -> lascerei il metodo
    private int enginePower; // lo toglierei perche' ogni volta va ricalcolato per evitare errori -> lascerei il metodo
    private int crewMembers;  // lo toglierei perche' ogni volta va ricalcolato per evitare errori -> lascerei il metodo
    private int humanCrewMembers;  // lo toglierei perche' ogni volta va ricalcolato per evitare errori -> lascerei il metodo
    private boolean isPurpleAlienPresent; // lo toglierei perche' ogni volta va ricalcolato per evitare errori -> lascerei il metodo
    private boolean isBrownAlienPresent; // lo toglierei perche' ogni volta va ricalcolato per evitare errori -> lascerei il metodo
    private int numOfGoods;  // lo toglierei perche' ogni volta va ricalcolato per evitare errori -> lascerei il metodo
    private int batteryCharges;  // lo toglierei perche' ogni volta va ricalcolato per evitare errori -> lascerei il metodo
    private ConcurrentHashMap<Coordinates, AssemblyErrorType> ErrorMap;

    /**
     * Represents a collection of connected components within a graph structure.
     * Each connected component is represented as an ArrayList of coordinate objects.
     */
    private ArrayList<ArrayList<Coordinates>> connectedComponents;

    private static Logger logger = LogManager.getLogger(Ship.class);

    public Ship() {
    }

    public Ship(Player player) {
        p1 = player;
        this.firePower = 0;
        this.enginePower = 0;
        this.crewMembers = 0;
        this.humanCrewMembers = 0;
        this.isBrownAlienPresent = false;
        this.isPurpleAlienPresent = false;
        this.numOfGoods = 0;
        this.batteryCharges = 0;
        this.shipGrid = new ShipGrid(this, p1.getGame().isTrial());
        this.shipDiscart = new ShipDiscart();
        ErrorMap = new ConcurrentHashMap<>();
    }

    public void setFirePower(int firePower) {
        this.firePower = firePower;
    }

    public void setEnginePower(int enginePower) {
        this.enginePower = enginePower;
    }


    /**
     * this method returns the total engine power of the sbip
     *
     * @return enginepower
     * @author Pietro Pallotta
     */
    public int getEnginePower() {
        enginePower = 0; // se non veniva resettato, dopo piu' chiamate incrementava
        ArrayList<Engine> listOfEngines = shipGrid.getEngines();
        for (Engine engine : listOfEngines) {
            enginePower += engine.calculatePower();
        }
        return enginePower;
    }

    /**
     * this method get the total number of the crewMembers inside the ship
     *
     * @return crewMembers
     * @author Pietro Pallotta
     */
    public int getCrewMembers() {
        return shipGrid.getNumOfCrewMembers();
    }
    //Unirei questi due metodi mettendoci un parametro per contare o meno gli alieni

    /**
     * this method sum up all the HumanCrewMembers inside the ship
     *
     * @author Pietro Pallotta
     */
    public void sumHumanCrewMembers() {
        humanCrewMembers = 0;
        ArrayList<Cabin> listOfCabin = shipGrid.getCabins();
        for (Cabin cabin : listOfCabin) {
            for (CrewMember crewMember : cabin.getCrewMembers()) {
                if (!crewMember.isAlien()) {
                    humanCrewMembers++;
                }
            }
        }
    }

    /**
     * this method returns the number of HumanCrewMembers
     *
     * @return HumanCrewMembers
     * @author Pietro Pallotta
     */
    public int getHumanCrewMembers() {
        return humanCrewMembers; //cosa cambia da prima?
    }

    /**
     * this method check if a Purple Alien is present
     *
     * @return true or false
     * @author Pietro Pallotta
     */
    public boolean getIsPurplePresent() {
        ArrayList<Cabin> list = shipGrid.getCabins();
        for (Cabin cabin : list) {
            List<Alien> listAlien = (List<Alien>) cabin.getCrewMembers().stream().filter(c -> c.isAlien());
            for (Alien crewMember : listAlien) {
                if (crewMember.getColor() == AlienColor.PURPLE) {
                    isPurpleAlienPresent = true;
                    return true;
                }
            }
        }
        isPurpleAlienPresent = false;
        return false;
    }

    /**
     * this method check if a Purple Alien is present in a cabin
     *
     * @return true or false
     * @author Pietro Pallotta
     */
    public boolean getIsPurplePresent(Cabin cabin) {
        List<Alien> list = (List<Alien>) cabin.getCrewMembers().stream().filter(c -> c.isAlien());
        for (Alien crewMember : list) {
            if (crewMember.getColor() == AlienColor.PURPLE) {
                isPurpleAlienPresent = true;
                return true;
            }
        }
        isPurpleAlienPresent = false;
        return false;
    }

    /**
     * this method check if a brown Alien is present
     *
     * @return true or false
     * @author Pietro Pallotta
     */
    public boolean getIsBrownPresent() {
        ArrayList<Cabin> list = shipGrid.getCabins();
        for (Cabin cabin : list) {
            List<Alien> listAlien = (List<Alien>) cabin.getCrewMembers().stream().filter(c -> c.isAlien());
            for (Alien crewMember : listAlien) {
                if (crewMember.getColor() == AlienColor.BROWN) {
                    isBrownAlienPresent = true;
                    return true;
                }
            }
        }
        isBrownAlienPresent = false;
        return false;
    }

    /**
     * this method check if a brown Alien is present in a cabin
     *
     * @return true or false
     * @author Pietro Pallotta
     */
    public boolean getIsBrownPresent(Cabin cabin) {
        List<Alien> list = (List<Alien>) cabin.getCrewMembers().stream().filter(c -> c.isAlien());
        for (Alien crewMember : list) {
            if (crewMember.getColor() == AlienColor.BROWN) {
                isBrownAlienPresent = true;
                return true;
            }
        }
        isBrownAlienPresent = false;
        return false;
    }


    /**
     * this method returns the num of total goods inside the ship
     *
     * @return numOfGoods
     * @author Pietro Pallotta
     */
    public int getNumOfGoods() {
        return numOfGoods; // sarebbe da ricalcolare ogni volta come negli altri casi
    }

    /**
     * this method gives the total charge of the ship
     *
     * @return batteryCharges
     * @author Pietro Pallotta
     */
    public int getBatteryCharges() {
        batteryCharges = 0; // stesso ragionamento per degli altri casi
        ArrayList<Battery> list = shipGrid.getBatteries();
        for (Battery battery : list) {
            batteryCharges += battery.getCurrentCharge();
        }
        return batteryCharges;
    }

    public ArrayList<Battery> getBatteries() {
        return shipGrid.getBatteries();
    }

    public ArrayList<Engine> getEngines() {
        return shipGrid.getEngines();
    }

    public ArrayList<Cabin> getCabins() {
        return shipGrid.getCabins();
    }

    public ArrayList<Cannon> getCannons() {
        return shipGrid.getCannons();
    }

    public ArrayList<Shield> getShields() {
        return shipGrid.getShields();
    }

    public ArrayList<CargoBay> getCargoBays() {
        return shipGrid.getCargoBayes();
    }

    /**
     * Returns the list of all battery containers of the ship
     */
    public ArrayList<Battery> getBatteriesContainer() {
        return shipGrid.getBatteries();
    }

    //public ArrayList<Cabin> getCabins() {}

    // é necessario considerare i casi in cui i componenti limitrofi siano optional vuoti, e quando accedi a tessere fuori la griglia 7x5

    /**
     * this method checks for Errors inside the ship by using multiples threads and uses a Map ErrorMap to take track of them
     *
     * @author Pietro Pallotta and Alessandro Palliccia
     */
    public void checkShip() {
        ErrorMap = new ConcurrentHashMap<>();
        ArrayList<ArrayList<Optional<ShipComponent>>> configuration = shipGrid.getConfiguration();
        Iterator<ArrayList<Optional<ShipComponent>>> iter = configuration.iterator();
        AtomicInteger brownAlienCount = new AtomicInteger(0);//This variable is used to check the amount of brown aliens in this ship : ATOMICINTEGER because I want to upload this value inside globalAlienCounterAdder function. In addition AtomicInteger is thread safe.
        AtomicInteger purpleAlienCount = new AtomicInteger(0);//This variable is used to check the amount of brownAlien in this ship
        while (iter.hasNext()) {
            for (Optional<ShipComponent> opt : iter.next()) {
                if (opt.isPresent()) {
                    ShipComponent componente = opt.get();
                    new Thread(() -> {
                        checkSmoothAdjacentConnector(componente);
                    }).start();
                    //checkSmoothAdjacentConnector(componente);
                    //CONTROL CONNECTOR MISMATCH
                    new Thread(() -> {
                        connectorMismatch(componente);
                    }).start();
                    //connectorMismatch(componente);
                    //CHECKS ENGINE ERRORS
                    new Thread(() -> {
                        checkEngineBlocked(componente);
                    }).start();
                    //checkEngineBlocked(componente);
                    //CHECKS ENGINE WRONG DIRECTION
                    new Thread(() -> {
                        checkEngineWrongDirection(componente);
                    }).start();
                    //checkEngineWrongDirection(componente);
                    //CHECKS CANNON ERRORS
                    new Thread(() -> {
                        checkCannonBlocked(componente);
                    }).start();
                    //checkCannonBlocked(componente);
                    //CHECKS IF OUT OF BONDS
                    new Thread(() -> {
                        checkOutOfBounds(componente);
                    }).start();
                    //checkOutOfBounds(componente);
                    //CHECKS IF THERE ARE TOO MANY ALIENS IN A CABIN, OR IF THE STARTED CABIN IS POPULATED BY ALIENS
                    new Thread(() -> {
                        new FragmentationChecker(this, ErrorMap).start();
                    }).start();
                    //new FragmentationChecker(this, ErrorMap).start();
                }
            }
        }
    }
    // ha senso ricontrollare tutta la nave ogni volta? nel senso, l'errore di piazzare un cannone male o un engine male andrebbe controllato solo all'inizio, migliorando cosi di efficienza

    /**
     * Calculates the number of exposed connectors of this ship.
     *
     * @return NumOfExposedConnectors the value of the exposed connectors of this ship
     * @author Pietro Pallotta
     */
    public int getNumOfExposedConnectors() {
        //DA SISTEMARE, un connettore singolo penalizza tanto quanto uno doppio
        int numOfExsposedConnectors = 0;
        ArrayList<ArrayList<Optional<ShipComponent>>> configuration = shipGrid.getConfiguration();
        for (ArrayList<Optional<ShipComponent>> optionals : configuration) {
            for (Optional<ShipComponent> opt : optionals) {
                if (opt.isPresent()) {
                    ShipComponent componente = opt.get();
                    Side side = componente.getNorth();
                    if (side.getType().equals(SideType.SINGLE_CONNECTOR) || side.getType().equals(SideType.DOUBLE_CONNECTOR) || side.getType().equals(SideType.UNIVERSAL_CONNECTOR)) {
                        try {
                            Optional<ShipComponent> adjacent = shipGrid.getNorthComponent(componente);
                            if (adjacent.isEmpty()) numOfExsposedConnectors++;
                        } catch (OutOfBoundException e) {
                            //this exception is thrown if the component is the one furthest north
                            numOfExsposedConnectors++;
                        }
                    }
                    side = componente.getSouth();
                    if (side.getType().equals(SideType.SINGLE_CONNECTOR) || side.getType().equals(SideType.DOUBLE_CONNECTOR) || side.getType().equals(SideType.UNIVERSAL_CONNECTOR)) {
                        try {
                            Optional<ShipComponent> adjacent = shipGrid.getSouthComponent(componente);
                            if (adjacent.isEmpty()) numOfExsposedConnectors++;
                        } catch (OutOfBoundException e) {
                            //this exception is thrown if the component is the one furthest south
                            numOfExsposedConnectors++;
                        }
                    }
                    side = componente.getEast();
                    if (side.getType().equals(SideType.SINGLE_CONNECTOR) || side.getType().equals(SideType.DOUBLE_CONNECTOR) || side.getType().equals(SideType.UNIVERSAL_CONNECTOR)) {
                        try {
                            Optional<ShipComponent> adjacent = shipGrid.getEastComponent(componente);
                            if (adjacent.isEmpty()) numOfExsposedConnectors++;
                        } catch (OutOfBoundException e) {
                            //this exception is thrown if the component is the one furthest east
                            numOfExsposedConnectors++;
                        }
                    }
                    side = componente.getWest();
                    if (side.getType().equals(SideType.SINGLE_CONNECTOR) || side.getType().equals(SideType.DOUBLE_CONNECTOR) || side.getType().equals(SideType.UNIVERSAL_CONNECTOR)) {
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

    //il set player è inutile personalmente in quanto il player ha un attributo ship, non ha senso settare la ship al player
    //se il player ha già una ship
    //il get player invece potrebbe avere senso
    //Anche secondo me, il player ha una ship, non il viceversa
    public void setP1(Player player) {
        p1 = player;
    }

    public Player getP1() {
        return p1;
    }

    public ShipGrid getShipgrid() {
        return shipGrid;
    }

    public ShipDiscart getShipdiscart() {
        return shipDiscart;
    }

    /**
     * This method is used to check if a component is causing an AssemblyErrorType.SMOOTH_ADJACENT_CONNECTOR.
     *
     * @param componente is the component on which I want to check the corresponding error
     * @author Alessandro Palliccia
     */
    private void checkSmoothAdjacentConnector(ShipComponent componente) {
        //NORTH CHECK
        //I check if this side is a connector before entering in the try block : It's more efficient
        if (shipGrid.notAdjacentToNorthBorder(componente) && (componente.getNorth().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getNorth().getType().equals(SideType.DOUBLE_CONNECTOR) || componente.getNorth().getType().equals(SideType.UNIVERSAL_CONNECTOR))) {
            try {
                Optional<ShipComponent> adjacent = shipGrid.getNorthComponent(componente);
                if (adjacent.isPresent() && adjacent.get().getSouth().getType().equals(SideType.SMOOTH)) { // devi anche verificare che il componente a nord non sia un optional vuoto
                    ErrorMap.put(componente.getCoordinates(), AssemblyErrorType.SMOOTH_ADJACENT_CONNECTOR);
                }
            } catch (OutOfBoundException e) {
                System.out.println(e.getMessage());
            }
        }
        //WEST CHECK
        //I check if this side is a connector before entering in the try block : It's more efficient
        if (shipGrid.notAdjacentToWestBorder(componente) && (componente.getWest().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getWest().getType().equals(SideType.DOUBLE_CONNECTOR) || componente.getWest().getType().equals(SideType.UNIVERSAL_CONNECTOR))) {
            try {
                Optional<ShipComponent> adjacent = shipGrid.getWestComponent(componente);
                if (adjacent.isPresent() && adjacent.get().getEast().getType().equals(SideType.SMOOTH)) {
                    ErrorMap.put(componente.getCoordinates(), AssemblyErrorType.SMOOTH_ADJACENT_CONNECTOR);
                }
            } catch (OutOfBoundException e) {
                System.out.println(e.getMessage());
            }
        }
        //EAST CHECK
        //I check if this side is a connector before entering in the try block : It's more efficient
        if (shipGrid.notAdjacentToEastBorder(componente) && (componente.getEast().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getEast().getType().equals(SideType.DOUBLE_CONNECTOR) || componente.getEast().getType().equals(SideType.UNIVERSAL_CONNECTOR))) {
            try {
                Optional<ShipComponent> adjacent = shipGrid.getEastComponent(componente);
                if (adjacent.isPresent() && adjacent.get().getWest().getType().equals(SideType.SMOOTH)) {
                    ErrorMap.put(componente.getCoordinates(), AssemblyErrorType.SMOOTH_ADJACENT_CONNECTOR);
                }
            } catch (OutOfBoundException e) {
                System.out.println(e.getMessage());
            }
        }
        //SOUTH CHECK
        //I check if this side is a connector before entering in the try block : It's more efficient
        if (shipGrid.notAdjacentToSouthBorder(componente) && (componente.getSouth().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getSouth().getType().equals(SideType.DOUBLE_CONNECTOR) || componente.getSouth().getType().equals(SideType.UNIVERSAL_CONNECTOR))) {
            try {
                Optional<ShipComponent> adjacent = shipGrid.getSouthComponent(componente);
                if (adjacent.isPresent() && adjacent.get().getNorth().getType().equals(SideType.SMOOTH)) {
                    ErrorMap.put(componente.getCoordinates(), AssemblyErrorType.SMOOTH_ADJACENT_CONNECTOR);
                }
            } catch (OutOfBoundException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    /**
     * This method is used to check if a component is causing an SMOOTH_ADJACENT_CONNECTOR AssemblyErrorType .
     *
     * @param componente is the component on which I want to check the corresponding error
     * @author Alessandro Palliccia
     */
    private void connectorMismatch(ShipComponent componente) {
        //NORTH CHECK
        //I check if this side is a connector before entering in the try block : It's more efficient
        if (shipGrid.notAdjacentToNorthBorder(componente) && (componente.getNorth().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getNorth().getType().equals(SideType.DOUBLE_CONNECTOR))) {
            try {
                Optional<ShipComponent> adjacent = shipGrid.getNorthComponent(componente);
                if (componente.getNorth().getType().equals(SideType.SINGLE_CONNECTOR) && adjacent.isPresent() && adjacent.get().getSouth().getType().equals(SideType.DOUBLE_CONNECTOR)) {
                    ErrorMap.put(componente.getCoordinates(), AssemblyErrorType.CONNECTOR_MISMATCH);
                } else if (componente.getNorth().getType().equals(SideType.DOUBLE_CONNECTOR) && adjacent.isPresent() && adjacent.get().getSouth().getType().equals(SideType.SINGLE_CONNECTOR)) {
                    ErrorMap.put(componente.getCoordinates(), AssemblyErrorType.CONNECTOR_MISMATCH);
                }
            } catch (OutOfBoundException e) {
                System.out.println(e.getMessage());
            }
        }
        //WEST CHECK
        //I check if this side is a connector before entering in the try block : It's more efficient
        if (shipGrid.notAdjacentToWestBorder(componente) && (componente.getWest().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getWest().getType().equals(SideType.DOUBLE_CONNECTOR))) {
            try {
                Optional<ShipComponent> adjacent = shipGrid.getWestComponent(componente);
                if (componente.getWest().getType().equals(SideType.SINGLE_CONNECTOR) && adjacent.isPresent() && adjacent.get().getEast().getType().equals(SideType.DOUBLE_CONNECTOR)) {
                    ErrorMap.put(componente.getCoordinates(), AssemblyErrorType.CONNECTOR_MISMATCH);
                } else if (componente.getWest().getType().equals(SideType.DOUBLE_CONNECTOR) && adjacent.isPresent() && adjacent.get().getEast().getType().equals(SideType.SINGLE_CONNECTOR)) {
                    ErrorMap.put(componente.getCoordinates(), AssemblyErrorType.CONNECTOR_MISMATCH);
                }
            } catch (OutOfBoundException e) {
                System.out.println(e.getMessage());
            }
        }
        //SOUTH CHECK
        //I check if this side is a connector before entering in the try block : It's more efficient
        if (shipGrid.notAdjacentToSouthBorder(componente) && (componente.getSouth().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getSouth().getType().equals(SideType.DOUBLE_CONNECTOR))) {
            try {
                Optional<ShipComponent> adjacent = shipGrid.getSouthComponent(componente);
                if (componente.getSouth().getType().equals(SideType.SINGLE_CONNECTOR) && adjacent.isPresent() && adjacent.get().getNorth().getType().equals(SideType.DOUBLE_CONNECTOR)) {
                    ErrorMap.put(componente.getCoordinates(), AssemblyErrorType.CONNECTOR_MISMATCH);
                } else if (componente.getSouth().getType().equals(SideType.DOUBLE_CONNECTOR) && adjacent.isPresent() && adjacent.get().getNorth().getType().equals(SideType.SINGLE_CONNECTOR)) {
                    ErrorMap.put(componente.getCoordinates(), AssemblyErrorType.CONNECTOR_MISMATCH);
                }
            } catch (OutOfBoundException e) {
                System.out.println(e.getMessage());
            }
        }

        //EAST CHECK
        //I check if this side is a connector before entering in the try block : It's more efficient
        if (shipGrid.notAdjacentToEastBorder(componente) && (componente.getEast().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getEast().getType().equals(SideType.DOUBLE_CONNECTOR))) {
            try {
                Optional<ShipComponent> adjacent = shipGrid.getEastComponent(componente);
                if (componente.getEast().getType().equals(SideType.SINGLE_CONNECTOR) && adjacent.isPresent() && adjacent.get().getWest().getType().equals(SideType.DOUBLE_CONNECTOR)) {
                    ErrorMap.put(componente.getCoordinates(), AssemblyErrorType.CONNECTOR_MISMATCH);
                } else if (componente.getEast().getType().equals(SideType.DOUBLE_CONNECTOR) && adjacent.isPresent() && adjacent.get().getWest().getType().equals(SideType.SINGLE_CONNECTOR)) {
                    ErrorMap.put(componente.getCoordinates(), AssemblyErrorType.CONNECTOR_MISMATCH);
                }
            } catch (OutOfBoundException e) {
                System.out.println(e.getMessage());
            }
        }

    }

    /**
     * This method is used to check if a component is causing an ENGINE_BLOCKED AssemblyErrorType .
     *
     * @param componente is the component on which I want to check the corresponding error
     * @author Alessandro Palliccia
     */
    private void checkEngineBlocked(ShipComponent componente) {
        //SOUTH CHECK
        if (componente.getLoadType().equals(LoadType.ENGINE)) {
            if (shipGrid.notAdjacentToSouthBorder(componente) && componente.getSouth().getType().equals(SideType.ENGINE_BACK)) {
                try {
                    Optional<ShipComponent> adjacent = shipGrid.getSouthComponent(componente);
                    if (adjacent.isPresent()) {
                        ErrorMap.put(componente.getCoordinates(), AssemblyErrorType.ENGINE_BLOCKED);
                    }
                } catch (OutOfBoundException e) {
                    System.out.println(e.getMessage());
                }
            }
        }
    }

    /**
     * This method is used to check if a component is causing an ENGINE_WRONG_DIRECTION AssemblyErrorType .
     *
     * @param componente is the component on which I want to check the corresponding error
     * @author Alessandro Palliccia
     */
    private void checkEngineWrongDirection(ShipComponent componente) {
        if (componente.getLoadType().equals(LoadType.ENGINE)) {
            if (!componente.getSouth().getType().equals(SideType.ENGINE_BACK)) {
                ErrorMap.put(componente.getCoordinates(), AssemblyErrorType.ENGINE_BLOCKED);
            }
        }
    }

    /**
     * This method is used to check if a component is causing an CANNON_BLOCKED AssemblyErrorType .
     *
     * @param componente is the component on which I want to check the corresponding error
     * @author Alessandro Palliccia
     */
    private void checkCannonBlocked(ShipComponent componente) {
        //NORTH CHECK
        if (shipGrid.notAdjacentToNorthBorder(componente) && (componente.getNorth().getType().equals(SideType.CANNON_HEAD))) {
            try {
                Optional<ShipComponent> adjacent = shipGrid.getNorthComponent(componente);
                if (adjacent.isPresent()) {
                    ErrorMap.put(componente.getCoordinates(), AssemblyErrorType.CANNON_BLOCKED);
                }
            } catch (OutOfBoundException e) {
                System.out.println(e.getMessage());
            }
        }
        //WEST CHECK
        if (shipGrid.notAdjacentToWestBorder(componente) && (componente.getWest().getType().equals(SideType.CANNON_HEAD))) {
            try {
                Optional<ShipComponent> adjacent = shipGrid.getWestComponent(componente);
                if (adjacent.isPresent()) {
                    ErrorMap.put(componente.getCoordinates(), AssemblyErrorType.CANNON_BLOCKED);
                }
            } catch (OutOfBoundException e) {
                System.out.println(e.getMessage());
            }
        }
        //SOUTH CHECK
        if (shipGrid.notAdjacentToSouthBorder(componente) && (componente.getSouth().getType().equals(SideType.CANNON_HEAD))) {
            try {
                Optional<ShipComponent> adjacent = shipGrid.getSouthComponent(componente);
                if (adjacent.isPresent()) {
                    ErrorMap.put(componente.getCoordinates(), AssemblyErrorType.CANNON_BLOCKED);
                }
            } catch (OutOfBoundException e) {
                System.out.println(e.getMessage());
            }
        }
        //EAST CHECK
        if (shipGrid.notAdjacentToEastBorder(componente) && (componente.getEast().getType().equals(SideType.CANNON_HEAD))) {
            try {
                Optional<ShipComponent> adjacent = shipGrid.getEastComponent(componente);
                if (adjacent.isPresent()) {
                    ErrorMap.put(componente.getCoordinates(), AssemblyErrorType.CANNON_BLOCKED);
                }
            } catch (OutOfBoundException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    /**
     * This method is used to check if a component is causing an OUT_OF_BONDS AssemblyErrorType .
     *
     * @param componente is the component on which I want to check the corresponding error
     * @author Alessandro Palliccia
     */
    private void checkOutOfBounds(ShipComponent componente) {
        int x = componente.getCoordinates().getX();
        int y = componente.getCoordinates().getY();
        if (!shipGrid.getForbiddenCoordinates().get(y).get(x)) {
            ErrorMap.put(componente.getCoordinates(), AssemblyErrorType.OUT_OF_BOUNDS);
        }
    }

    /**
     * this method returns the ErrorMap, the ErrorMap links an ErrorType to a component
     *
     * @return ErrorMap
     * @author Pietro Pallotta
     */
    public ConcurrentHashMap<Coordinates, AssemblyErrorType> getErrorMap() {
        return ErrorMap;
    }

    public void setComponentAt(Coordinates coordinates, ShipComponent component) throws BusyException, InvalidIndexException {
        shipGrid.setComponentAt(coordinates, component);
    }

    /**
     * Retrieves the ship component located at the specified coordinates.
     *
     * @param coordinates the coordinates at which to look for the ship component
     * @return the ship component located at the specified coordinates
     * @throws EmptyCoordinatesException if no component is found at the given coordinates
     * @throws InvalidIndexException     if the provided coordinates are invalid
     */
    public ShipComponent getComponentAt(Coordinates coordinates) throws EmptyCoordinatesException, InvalidIndexException {
        Optional<ShipComponent> shipComponent = shipGrid.getComponentAt(coordinates);
        if (shipComponent.isPresent()) {
            return shipComponent.get();
        }
        throw new EmptyCoordinatesException("Empty coordinates");
    }

    public ShipComponent removeComponentAt(Coordinates coordinates) throws EmptyCoordinatesException, SolderedComponentException, InvalidIndexException {
        return shipGrid.removeComponentAt(coordinates);
    }

    public void rotateComponentAt(Coordinates coordinates, RotateDirection direction, int angle) throws SolderedComponentException, EmptyCoordinatesException, InvalidIndexException {
        shipGrid.rotateComponentAt(coordinates, direction, angle);
    }

    /**
     * Retrieves the total number of components present in the ship's grid.
     *
     * @return the total number of components in the ship's grid
     */
    public synchronized int getNumOfComponents() {
        return shipGrid.getNumOfComponents();
    }


    /**
     * Adds a human crew member at the specified coordinates on the ship's grid.
     *
     * @param coordinates the position where the human crew member will be added
     */
    public synchronized void addHumanAt(Coordinates coordinates) throws InvalidIndexException, EmptyCoordinatesException, AlreadyPresentException, CollectionSizeLimitExceeded {
        shipGrid.addHumanAt(coordinates);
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
    public synchronized void addAlienAt(Coordinates coordinates, AlienColor alienColor) throws InvalidIndexException, CollectionSizeLimitExceeded, EmptyCoordinatesException {
        shipGrid.addAlienAt(coordinates, alienColor);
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
    public synchronized void addGoodAt(Coordinates coordinates, Goods good) throws InvalidIndexException, BusyException, EmptyCoordinatesException {
        shipGrid.addGoodAt(coordinates, good);
    }

    public Goods removeGoodAt(Coordinates coordinates, int index) throws InvalidIndexException, IndexOutOfBoundsException, EmptyCoordinatesException {
        return shipGrid.removeGoodAt(coordinates, index);
    }

    /**
     * Fills all the batteries of the ship to their maximum charge.
     */
    public synchronized void fillBatteries() {
        shipGrid.fillBatteries();
    }

    /**
     * Returns the total number of crew members currently present in the ship.
     *
     * @return the total number of crew members in the ship
     */
    public synchronized int getNumOfCrewMembers() {
        return shipGrid.getNumOfCrewMembers();
    }

    /**
     * Determines whether a shot in the specified direction and coordinate hits a target
     * on the ship's grid.
     *
     * @param direction  the direction in which the shot is fired
     * @param coordinate the specific coordinate along the given direction to check for a hit
     * @return the coordinates of the hit if a target is present, or null if no target is hit
     */
    public synchronized Coordinates isHitShot(Direction direction, int coordinate) {
        return shipGrid.isHitShot(direction, coordinate);
    }

    /**
     * Checks for fragmentation in the current ship and updates the error map accordingly.
     *
     * @return true if fragmentation errors are detected, false otherwise
     */
    public synchronized boolean checkFragmentation() {
        ErrorMap.clear();
        new FragmentationChecker(this, ErrorMap).start();
        HashMap<Coordinates, AssemblyErrorType> tmp = new HashMap<>(ErrorMap);
        ErrorMap.clear();
        return !tmp.isEmpty();
    }

    /**
     * Calculates the firepower of the ship based on its grid configuration.
     *
     * @return the calculated firepower of the ship as a double value
     */
    public synchronized double calculateFirePower() {
        return shipGrid.calculateFirePower();
    }

    /**
     * Calculates and returns the engine power of the ship.
     *
     * @return the calculated engine power as a double value
     */
    public synchronized double calculateEnginePower() {
        return shipGrid.calculateEnginePower();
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
    public synchronized void activateShield(Coordinates shieldCoordinates, Coordinates batteryCoordinates) throws InvalidIndexException, EmptyCoordinatesException {
        shipGrid.activateShield(shieldCoordinates, batteryCoordinates);
    }

    /**
     * Calculates and returns a list of directions that are protected by active shields.
     * Once a shield's directions are added, it is deactivated.
     *
     * @return an ArrayList of unique directions that are protected by active shields
     */
    public ArrayList<Direction> calcShieldProtectedDirection() {
        return shipGrid.calcShieldProtectedDirections();
    }

    /**
     * Calculates and retrieves the list of directions covered by cannons.
     *
     * @return An ArrayList of Direction objects representing the protected directions.
     */
    public ArrayList<Integer> calcCannonProtectedDirection(Direction direction) {
        return shipGrid.calcCannonProtectedCoordinates(direction);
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
        shipGrid.activateCannon(cannonCoordinates, batteryCoordinates);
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
        shipGrid.activateEngine(engineCoordinates, batteryCoordinates);
    }

    /**
     * Retrieves the list of connected components.
     *
     * @return An ArrayList of ArrayLists, where each inner list contains
     * Coordinates objects representing a connected component.
     */
    public ArrayList<ArrayList<Coordinates>> getConnectedComponent() {
        return this.connectedComponents;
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
        new FragmentationChecker(this, ErrorMap).getConnectedComponents();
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
        return shipGrid.calcCannonProtectedCoordinates(direction);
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
    public void removeCrewMember(Coordinates coordinates) throws InvalidIndexException, EmptyCoordinatesException, NoSuchElementException {
        shipGrid.removeCrewMember(coordinates);
    }

    /**
     * Retrieves the most valuable goods from all cargo bays, categorized by their colors.
     * The goods are processed and prioritized in the order of colors: red, yellow, green, and blue.
     * Goods at the top of the arrayList are more valuable
     *
     * @return a list of Goods objects, sorted by their prioritization based on color categories.
     */
    public synchronized ArrayList<Goods> getMostValuableGoods() {
        return shipGrid.getMostValuableGoods();
    }

    /**
     * Retrieves the total number of batteries' current charge.
     *
     * @return the sum of current charges of all batteries
     */
    public int getNumOfBatteries() {
        return shipGrid.getNumOfBatteries();
    }

    /**
     * Removes all goods from the ship grid.
     */
    public synchronized void removeAllGoods(){
        shipGrid.removeAllGoods();
    }

    /**
     * Removes all batteries from the collection by iterating through them
     * and calling the reset method on each battery.
     */
    public void removeAllBatteries(){
        shipGrid.removeAllBatteries();
    }

    /**
     * Removes a charge from a battery at the specified coordinates if a battery is present.
     *
     * @param coordinates the coordinates of the component to remove a battery charge from
     * @throws InvalidIndexException if the component at the given coordinates is not a battery
     * @throws EmptyCoordinatesException if there is no component at the provided coordinates, or if the battery container
     *                                   is empty
     */
    public void removeBatteryAt(Coordinates coordinates) throws InvalidIndexException, EmptyCoordinatesException {
        shipGrid.removeBatteryAt(coordinates);
    }
}

/**
 * This class represents the abstraction of an agent that controls if the ship has some fragmented branches
 *
 * @author Alessandro Palliccia
 */
@JsonIgnoreType
class FragmentationChecker {
    private final Ship ship;
    private final Map<Coordinates, AssemblyErrorType> errorMap;
    /**
     * Represents the radix vertex where BFS algorithms starts
     */
    private Node radix;
    /**
     * <pre>
     * Represents the graph used in BFS, every key represents a node, every value is a list of adjacent nodes
     *
     * EXAMPLE :
     *     Node(x=0, y=0) : List(Node(x=0, y=1), Node(x=1, y=0)) this is the base case
     *     ...
     *     ...
     *     Nodo(x=i, y=j) : List(Node(x=i, y=j+1), Node(x=i, y=j-1), Node(x=i+1, y=j),Node(x=i-1, y=j)) generic case
     *    </pre>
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

    private static Logger logger = LogManager.getLogger(FragmentationChecker.class);

    public FragmentationChecker(Ship ship, Map<Coordinates, AssemblyErrorType> errorMap) {
        this.ship = ship;
        this.errorMap = errorMap;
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
        ShipGrid shipGrid = ship.getShipgrid(); //takes a reference to the current shipgrid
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
                    //set this node as radix. Every time that an iteration takes out a not empty optional this value is updated, that's not so smart but it's only useful to have a reference to a single node where to start
                    //with BFS algorithm
                    adjacencyMap.put(node, new LinkedList<>()); //put this node inside the adjacency map as key, the value is the list of all adjacent nodes(north, south, east, west) to that given node
                    Coordinates coordinates = component.getCoordinates();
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
        ArrayList<ShipComponent> shipComponents = flatTwoLevelArrayList(ship.getShipgrid().getConfiguration());
        if (shipComponents.size() == componentsFounded.size() && shipComponents.containsAll(componentsFounded)) return;
        errorMap.put(radix.getComponent().getCoordinates(), AssemblyErrorType.SHIP_FRAGMENTED);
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
        search();
        confrontation();
    }

    /**
     * Identifies and returns the connected components of the ship grid. A connected component
     * is defined as a group of ship components that are directly or indirectly connected
     * through adjacent connectors. The method constructs an adjacency map and uses a search
     * algorithm to find and group these connected components.
     *
     * @return An ArrayList of connected components, where each connected component is represented
     * as an ArrayList of Coordinates.
     */
    public ArrayList<ArrayList<Coordinates>> getConnectedComponents() {
        createAdjacencyMap();
        ArrayList<ArrayList<Coordinates>> connectedComponents = new ArrayList<>();
        ArrayList<Coordinates> foundComponents = new ArrayList<>();
        ShipGrid shipGrid = ship.getShipgrid();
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
        return connectedComponents;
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

    /**
     * this method return the ErrorMap of the fragmented part of the ship, it will tell to the user which fragmentation of the ship is an Error and it cannot be used
     *
     * @return ErrorMap
     * @author Pietro Pallotta
     */
    public Map<Coordinates, AssemblyErrorType> getErrorMap() {
        return errorMap;
    }
}

/**
 * This class is used to represents a vertex in a graph, to perform BFS.
 * Every node contains only one and one ShipComponent
 *
 * @author Alessandro Palliccia
 */
@JsonIgnoreType
class Node {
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

