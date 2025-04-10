package it.polimi.ingsw.model.Ship;

import it.polimi.ingsw.exceptions.OutOfBoundException;
import it.polimi.ingsw.model.components.*;
import it.polimi.ingsw.model.others.Alien;
import it.polimi.ingsw.model.others.AlienColor;
import it.polimi.ingsw.model.others.CrewMember;
import it.polimi.ingsw.model.player.Player;

import java.util.*;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;


public class Ship {
    private Player p1;
    private ShipGrid shipgrid;
    private ShipDiscart shipdiscart;
    private float firePower;
    private int enginePower;
    private int crewMembers;
    private int HumanCrewMembers;
    private boolean isPurpleAlienPresent;
    private boolean isBrownAlienPresent;
    private int numOfGoods;
    private int batteryCharges;
    private int numOfExsposedConnectors;
    //private AssemblyErrorType type;
    private ConcurrentHashMap<ShipComponent, AssemblyErrorType> ErrorMap;


    /**
     * @deprecated
     */
    public Ship() {

    }

    public Ship(Player player){
        p1 = player;
        this.firePower = 0;
        this.enginePower = 0;
        this.crewMembers = 0;
        this.HumanCrewMembers = 0;
        this.isBrownAlienPresent = false;
        this.isPurpleAlienPresent = false;
        this.numOfGoods = 0;
        this.batteryCharges = 0;
        this.numOfExsposedConnectors = 0;
        this.shipgrid = new ShipGrid(this,p1.getGame().isTrial());
        this.shipdiscart = new ShipDiscart();
        ErrorMap = new ConcurrentHashMap<>();
    }

    public void setFirePower(int firePower) {

        this.firePower = firePower;
    }


    public void setEnginePower(int enginePower) {

        this.enginePower = enginePower;
    }

    /**
     * this method returns the total firepower of the ship
     * @return firepower
     * @author Pietro Pallotta
     */
    public float getFirePower() {
        ArrayList<Cannon> listofcannons = shipgrid.getCannons();
        for (Cannon cannon : listofcannons) {
            firePower += cannon.calculateFirepower();
        }
        return firePower;
    }

    /**
     * this method returns the total engine power of the sbip
     * @return enginepower
     * @author Pietro Pallotta
     */
    public int getEnginePower() {
        ArrayList<Engine> listOfEngines = shipgrid.getEngines();
        for (Engine engine : listOfEngines) {
            enginePower += engine.calculatePower();
        }
        return enginePower;
    }

    /**
     * this method add a crewMember to a cabin
     * @param cabin
     * @param crewMember
     * @author Pietro Pallotta
     */
    public void setCrewMembers(Cabin cabin, CrewMember crewMember) {
        cabin.addCrewMember(crewMember);
    }

    /**
     * this method get the total number of the crewMembers inside the ship
     * @return crewMembers
     * @author Pietro Pallotta
     */
    public int getCrewMembers() {
        ArrayList<Cabin> listOfCabin = shipgrid.getCabins();
        for (Cabin cabin : listOfCabin) {
            crewMembers += cabin.getCrewMembers().size();
        }
        return crewMembers;
    }

    /**
     * this method sum up all the HumanCrewMembers inside the ship
     * @author Pietro Pallotta
     */
    public void sumHumanCrewMembers() {
        HumanCrewMembers = 0;
        ArrayList<Cabin> listOfCabin = shipgrid.getCabins();
        for (Cabin cabin : listOfCabin) {
            for (CrewMember crewMember : cabin.getCrewMembers()) {
                if (!crewMember.getAlien()) {
                    HumanCrewMembers++;
                }
            }
        }
    }

    /**
     * this method add a HumancrewMember to a cabin
     * @param cabin
     * @param crewMember
     * @author Pietro Pallotta
     */
    public void setHumanCrewMembers(Cabin cabin, CrewMember crewMember) {
        if (!crewMember.getAlien()) {
            cabin.addCrewMember(crewMember);
        }
    }

    /**
     * this method returns the number of HumanCrewMembers
     * @return HumanCrewMembers
     * @author Pietro Pallotta
     */
    public int getHumanCrewMembers() {
        return HumanCrewMembers;
    }

    /**
     * this method check if a Purple Alien is present
     * @return true or false
     * @author Pietro Pallotta
     */
    public boolean getisPurplePresent() {
        ArrayList<Cabin> list = shipgrid.getCabins();
        for (Cabin cabin : list) {
            List<Alien> listAlien = (List<Alien>) cabin.getCrewMembers().stream().filter(c -> c.getAlien());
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
     * @return true or false
     * @author Pietro Pallotta
     */
    public boolean getisPurplePresent(Cabin cabin) {
        List<Alien> list = (List<Alien>) cabin.getCrewMembers().stream().filter(c -> c.getAlien());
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
     * @return true or false
     * @author Pietro Pallotta
     */
    public boolean getisBrownPresent() {
        ArrayList<Cabin> list = shipgrid.getCabins();
        for (Cabin cabin : list) {
            List<Alien> listAlien = (List<Alien>) cabin.getCrewMembers().stream().filter(c -> c.getAlien());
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
     * @return true or false
     * @author Pietro Pallotta
     */
    public boolean getisBrownPresent(Cabin cabin) {
        List<Alien> list = (List<Alien>) cabin.getCrewMembers().stream().filter(c -> c.getAlien());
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
     * @return numOfGoods
     * @author Pietro Pallotta
     */
    public int getNumOfGoods() {
        return numOfGoods;
    }

    /**
     * this method allows you to book a component from the component pool
     * @author Pietro Pallotta
     */
    public void bookComponent() {
        ShipComponent component = p1.getGame().getFlightBoard().getComponentPool().uncoverCoveredComponent();
        p1.getPlayerHand().setCurrentTile(component);//suggerisco aggiunta dello stato di un componente, lo stato di "holding a component"
    }

    /**
     * this method gives the total charge of the ship
     * @return batteryCharges
     * @author Pietro Pallotta
     */
    public int getBatteryCharges() {
        batteryCharges = 0;
        ArrayList<Battery> list = shipgrid.getBatteriesContainer();
        for (Battery battery : list) {
            batteryCharges += battery.getCurrentCharge();
        }
        return batteryCharges;
    }

    // é necessario considerare i casi in cui i componenti limitrofi siano optional vuoti, e quando accedi a tessere fuori la griglia 7x5

    /**
     * this method checks for Errors inside the ship by using multiples threads and uses a Map ErrorMap to take track of them
     * @author Pietro Pallotta and Alessandro Palliccia
     */
    public void checkShip() {
        //Map<ShipComponent, AssemblyErrorType> ErrorMap = new HashMap<>(); l'ho spostata fuori cosi la vedono anche i sottometodi
        ArrayList<ArrayList<Optional<ShipComponent>>> configuration = shipgrid.getConfiguration();
        Iterator<ArrayList<Optional<ShipComponent>>> iter = configuration.iterator();
        AtomicInteger brownAlienCount = new AtomicInteger(0);//This variable is used to check the amount of brown aliens in this ship : ATOMICINTEGER because I want to upload this value inside globalAlienCounterAdder function. In addition AtomicInteger is thread safe.
        AtomicInteger purpleAlienCount = new AtomicInteger(0);//This variable is used to check the amount of brownAlien in this ship
        while (iter.hasNext()) {
            Iterator<Optional<ShipComponent>> iter2 = iter.next().iterator();
            while (iter2.hasNext()) {
                Optional<ShipComponent> opt = iter2.next();
                if (opt.isPresent()) {
                    ShipComponent componente = opt.get();
                    //CONTROL SMOOTH_ADJACENT_CONNECTOR(mancavano i connettori universali)
                    //PARTONO I THREAD CHE CONTROLLANO IN PARALLELO TUTTI GLI ERRORI POSSIBLI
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
                        checkExcessAlienCabinAndStarterAlienCabin(componente);
                    }).start();
                    //checkExcessAlienCabinAndStarterAlienCabin(componente);
                    //CHECKS IF THERE IS AN ALIEN IN A CABIN NOT CONNECTED TO ANY MODULE
                    new Thread(() -> {
                        checkAlienInCabinNotConnectedToModule(componente);
                    }).start();
                    //checkAlienInCabinNotConnectedToModule(componente);
                    //CHECKS WHETER THERE ARE TOO MANY OR TOO FEW HUMANS IN A CABIN
                    new Thread(() -> {
                        checkTooManyHumans(componente);
                    }).start();
                    //checkTooManyHumans(componente);
                    //CHECKS IF THERE IS AN ALIEN OF A COLOR THAT DOES NOT CORRISPOND TO ANY OF THE CONNECTED MODULES
                    new Thread(() -> {
                        checkInvalidAlienColor(componente);
                    }).start();
                    //checkInvalidAlienColor(componente);
                    //CHECKS IF THERE ARE ALIENS MIXED WITH HUMANS
                    new Thread(() -> {
                        checkMixingHumansAndAliens(componente);
                    }).start();
                    //checkMixingHumansAndAliens(componente);
                    //CHECKS IF THE CABIN IS EMPTY
                    new Thread(() -> {
                        checkEmptyCabin(componente);
                    }).start();
                    //checkEmptyCabin(componente);
                    //CHECKS IF THERE ARE TWO ALIEN OF DIFFERENT COLORS OR TOO MANY ALIENS IN A CABIN
                    new Thread(() -> {
                        checkInvalidAlienNumber(componente);
                    }).start();
                    //checkInvalidAlienNumber(componente);
                    //ADDER FOR ALIEN COUNTERS
                    new Thread(() -> {
                        globalAlienCounterAdder(componente, purpleAlienCount, brownAlienCount);
                    }).start();
                    //globalAlienCounterAdder(componente, purpleAlienCount, brownAlienCount);
                    //SHIP FRAGMENTETION CHECK
                    new Thread(() -> {
                        new FragmentationChecker(this, ErrorMap).start();
                    }).start();
                    //new FragmentationChecker(this, ErrorMap).start();
                }
            }
        }
    }

    /**
     * this method Calculate the number of Exposed connectors on the ship
     * @return NumOfExsposedConnectors
     * @author Pietro Pallotta
     */
    public int getNumOfExsposedConnectors() {
			/*
			da completare l'algoritmo per trovare tutti i componenti esposti
			*/
        int numOfExsposedConnectors = 0;
        ArrayList<ArrayList<Optional<ShipComponent>>> configuration = shipgrid.getConfiguration();
        Iterator<ArrayList<Optional<ShipComponent>>> iter = configuration.iterator();
        while (iter.hasNext()) {
            Iterator<Optional<ShipComponent>> iter2 = iter.next().iterator();
            while (iter2.hasNext()) {
                Optional<ShipComponent> opt = iter2.next();
                if (opt.isPresent()) {
                    ShipComponent componente = opt.get();
                    Coordinates CoordinateComponenete = componente.getCoordinates();
                    if (componente.getNorth().getType().equals(SideType.SINGLE_CONNECTOR)) {
                        if (configuration.get(CoordinateComponenete.getY() - 1).get(CoordinateComponenete.getX()).isEmpty()) {
                            numOfExsposedConnectors++;
                        }
                    }
                    if (componente.getSouth().getType().equals(SideType.SINGLE_CONNECTOR)) {
                        if (configuration.get(CoordinateComponenete.getY() + 1).get(CoordinateComponenete.getX()).isEmpty()) {
                            numOfExsposedConnectors++;
                        }
                    }
                    if (componente.getWest().getType().equals(SideType.SINGLE_CONNECTOR)) {
                        if (configuration.get(CoordinateComponenete.getY()).get(CoordinateComponenete.getX() - 1).isEmpty()) {
                            numOfExsposedConnectors++;
                        }
                    }
                    if (componente.getEast().getType().equals(SideType.SINGLE_CONNECTOR)) {
                        if (configuration.get(CoordinateComponenete.getY()).get(CoordinateComponenete.getX() + 1).isEmpty()) {
                            numOfExsposedConnectors++;
                        }
                    }
                    if (componente.getNorth().getType().equals(SideType.DOUBLE_CONNECTOR)) {
                        if (configuration.get(CoordinateComponenete.getY() - 1).get(CoordinateComponenete.getX()).isEmpty()) {
                            numOfExsposedConnectors += 2;
                        }
                    }
                    if (componente.getSouth().getType().equals(SideType.DOUBLE_CONNECTOR)) {
                        if (configuration.get(CoordinateComponenete.getY() + 1).get(CoordinateComponenete.getX()).isEmpty()) {
                            numOfExsposedConnectors += 2;
                        }
                    }
                    if (componente.getWest().getType().equals(SideType.DOUBLE_CONNECTOR)) {
                        if (configuration.get(CoordinateComponenete.getY()).get(CoordinateComponenete.getX() - 1).isEmpty()) {
                            numOfExsposedConnectors += 2;
                        }
                    }
                    if (componente.getEast().getType().equals(SideType.DOUBLE_CONNECTOR)) {
                        if (configuration.get(CoordinateComponenete.getY()).get(CoordinateComponenete.getX() + 1).isEmpty()) {
                            numOfExsposedConnectors += 2;
                        }
                    }
                }
            }
        }
        this.numOfExsposedConnectors = numOfExsposedConnectors;
        return numOfExsposedConnectors;
    }



    //il set player è inutile personalmente in quanto il player ha un attributo ship, non ha senso settare la ship al player
    //se il player ha già una ship
    //il get player invece potrebbe avere senso
    public void setP1(Player player) {
        p1 = player;
    }

    public Player getP1() {
        return p1;
    }

    public ShipGrid getShipgrid() {
        return shipgrid;
    }

    public ShipDiscart getShipdiscart() {
        return shipdiscart;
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
        return shipgrid.getConfiguration().get(component.getCoordinates().getY() - 1).get(component.getCoordinates().getX());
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
        if (component.getCoordinates().getX() == shipgrid.getWidth() - 1)
            throw new OutOfBoundException("East component is out of bounds");
        return shipgrid.getConfiguration().get(component.getCoordinates().getY()).get(component.getCoordinates().getX() + 1);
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
        if (component.getCoordinates().getY() == shipgrid.getHeight() - 1)
            throw new OutOfBoundException("South component is out of bounds");
        return shipgrid.getConfiguration().get(component.getCoordinates().getY() + 1).get(component.getCoordinates().getX());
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
        return shipgrid.getConfiguration().get(component.getCoordinates().getY()).get(component.getCoordinates().getX() - 1);
    }

    /**
     * This method is used to know if the component is right under the top side of the ship board (so if a components got Y=0)
     *
     * @param component
     * @return true if the parameter is not right under the top side of the ship board
     * @author Alessandro Palliccia
     */
    protected boolean notAdjacentToNorthBorder(ShipComponent component) {
        if (component.getCoordinates().getY() > 0) return true;
        return false;
    }

    /**
     * This method is used to know if the component is right to the right the left side of the ship board (so if a components got X=0)
     *
     * @param component
     * @return true if the parameter is not right to the right of the left side of the ship board
     * @author Alessandro Palliccia
     */
    protected boolean notAdjacentToWestBorder(ShipComponent component) {
        if (component.getCoordinates().getX() > 0) return true;
        return false;
    }

    /**
     * This method is used to know if the component is right to top the bottom side of the ship board (so if a components got Y=height-1)
     *
     * @param component
     * @return true if the parameter is not right to the top of the bottom side of the ship board
     * @author Alessandro Palliccia
     */
    protected boolean notAdjacentToSouthBorder(ShipComponent component) {
        if (component.getCoordinates().getY() < shipgrid.getHeight() - 1) return true;
        return false;
    }

    /**
     * This method is used to know if the component is right to left the right side of the ship board (so if a components got X=width-1)
     *
     * @param component
     * @return true if the parameter is not right to the left of the right side of the ship board
     * @author Alessandro Palliccia
     */
    protected boolean notAdjacentToEastBorder(ShipComponent component) {
        if (component.getCoordinates().getY() < shipgrid.getWidth() - 1) return true;
        return false;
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
        if (notAdjacentToNorthBorder(componente) && (componente.getNorth().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getNorth().getType().equals(SideType.DOUBLE_CONNECTOR) || componente.getNorth().getType().equals(SideType.UNIVERSAL_CONNECTOR))) {
            try {
                Optional<ShipComponent> adjacent = getNorthComponent(componente);
                if (adjacent.isPresent() && adjacent.get().getSouth().getType().equals(SideType.SMOOTH)) { // devi anche verificare che il componente a nord non sia un optional vuoto
                    ErrorMap.put(componente, AssemblyErrorType.SMOOTH_ADJACENT_CONNECTOR);
                }
            } catch (OutOfBoundException e) {
                System.out.println(e.getMessage());
            }
        }
        //WEST CHECK
        //I check if this side is a connector before entering in the try block : It's more efficient
        if (notAdjacentToWestBorder(componente) && (componente.getWest().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getWest().getType().equals(SideType.DOUBLE_CONNECTOR) || componente.getWest().getType().equals(SideType.UNIVERSAL_CONNECTOR))) {
            try {
                Optional<ShipComponent> adjacent = getWestComponent(componente);
                if (adjacent.isPresent() && adjacent.get().getEast().getType().equals(SideType.SMOOTH)) {
                    ErrorMap.put(componente, AssemblyErrorType.SMOOTH_ADJACENT_CONNECTOR);
                }
            } catch (OutOfBoundException e) {
                System.out.println(e.getMessage());
            }
        }
        //EAST CHECK
        //I check if this side is a connector before entering in the try block : It's more efficient
        if (notAdjacentToEastBorder(componente) && (componente.getEast().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getEast().getType().equals(SideType.DOUBLE_CONNECTOR) || componente.getEast().getType().equals(SideType.UNIVERSAL_CONNECTOR))) {
            try {
                Optional<ShipComponent> adjacent = getEastComponent(componente);
                if (adjacent.isPresent() && adjacent.get().getWest().getType().equals(SideType.SMOOTH)) {
                    ErrorMap.put(componente, AssemblyErrorType.SMOOTH_ADJACENT_CONNECTOR);
                }
            } catch (OutOfBoundException e) {
                System.out.println(e.getMessage());
            }
        }
        //SOUTH CHECK
        //I check if this side is a connector before entering in the try block : It's more efficient
        if (notAdjacentToSouthBorder(componente) && (componente.getSouth().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getSouth().getType().equals(SideType.DOUBLE_CONNECTOR) || componente.getSouth().getType().equals(SideType.UNIVERSAL_CONNECTOR))) {
            try {
                Optional<ShipComponent> adjacent = getSouthComponent(componente);
                if (adjacent.isPresent() && adjacent.get().getNorth().getType().equals(SideType.SMOOTH)) {
                    ErrorMap.put(componente, AssemblyErrorType.SMOOTH_ADJACENT_CONNECTOR);
                }
            } catch (OutOfBoundException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    /**
     * This method is used to check if a component is causing an SMOOTH_ADJACENT_CONNECTOR AssemblyErrorType .
     * @param componente is the component on which I want to check the corresponding error
     * @author Alessandro Palliccia
     * @author Alessandro Palliccia
     */
    private void connectorMismatch(ShipComponent componente) {
        //NORTH CHECK
        //I check if this side is a connector before entering in the try block : It's more efficient
        if (notAdjacentToNorthBorder(componente) && (componente.getNorth().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getNorth().getType().equals(SideType.DOUBLE_CONNECTOR))) {
            try {
                Optional<ShipComponent> adjacent = getNorthComponent(componente);
                if (componente.getNorth().getType().equals(SideType.SINGLE_CONNECTOR) && adjacent.isPresent() && adjacent.get().getSouth().getType().equals(SideType.DOUBLE_CONNECTOR)) {
                    ErrorMap.put(componente, AssemblyErrorType.CONNECTOR_MISMATCH);
                } else if (componente.getNorth().getType().equals(SideType.DOUBLE_CONNECTOR) && adjacent.isPresent() && adjacent.get().getSouth().getType().equals(SideType.SINGLE_CONNECTOR)) {
                    ErrorMap.put(componente, AssemblyErrorType.CONNECTOR_MISMATCH);
                }
            } catch (OutOfBoundException e) {
                System.out.println(e.getMessage());
            }
        }
        //WEST CHECK
        //I check if this side is a connector before entering in the try block : It's more efficient
        if (notAdjacentToWestBorder(componente) && (componente.getWest().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getWest().getType().equals(SideType.DOUBLE_CONNECTOR))) {
            try {
                Optional<ShipComponent> adjacent = getWestComponent(componente);
                if (componente.getWest().getType().equals(SideType.SINGLE_CONNECTOR) && adjacent.isPresent() && adjacent.get().getEast().getType().equals(SideType.DOUBLE_CONNECTOR)) {
                    ErrorMap.put(componente, AssemblyErrorType.CONNECTOR_MISMATCH);
                } else if (componente.getWest().getType().equals(SideType.DOUBLE_CONNECTOR) && adjacent.isPresent() && adjacent.get().getEast().getType().equals(SideType.SINGLE_CONNECTOR)) {
                    ErrorMap.put(componente, AssemblyErrorType.CONNECTOR_MISMATCH);
                }
            } catch (OutOfBoundException e) {
                System.out.println(e.getMessage());
            }
        }
        //SOUTH CHECK
        //I check if this side is a connector before entering in the try block : It's more efficient
        if (notAdjacentToSouthBorder(componente) && (componente.getSouth().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getSouth().getType().equals(SideType.DOUBLE_CONNECTOR))) {
            try {
                Optional<ShipComponent> adjacent = getSouthComponent(componente);
                if (componente.getSouth().getType().equals(SideType.SINGLE_CONNECTOR) && adjacent.isPresent() && adjacent.get().getNorth().getType().equals(SideType.DOUBLE_CONNECTOR)) {
                    ErrorMap.put(componente, AssemblyErrorType.CONNECTOR_MISMATCH);
                } else if (componente.getSouth().getType().equals(SideType.DOUBLE_CONNECTOR) && adjacent.isPresent() && adjacent.get().getNorth().getType().equals(SideType.SINGLE_CONNECTOR)) {
                    ErrorMap.put(componente, AssemblyErrorType.CONNECTOR_MISMATCH);
                }
            } catch (OutOfBoundException e) {
                System.out.println(e.getMessage());
            }
        }

        //EAST CHECK
        //I check if this side is a connector before entering in the try block : It's more efficient
        if (notAdjacentToEastBorder(componente) && (componente.getEast().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getEast().getType().equals(SideType.DOUBLE_CONNECTOR))) {
            try {
                Optional<ShipComponent> adjacent = getEastComponent(componente);
                if (componente.getEast().getType().equals(SideType.SINGLE_CONNECTOR) && adjacent.isPresent() && adjacent.get().getWest().getType().equals(SideType.DOUBLE_CONNECTOR)) {
                    ErrorMap.put(componente, AssemblyErrorType.CONNECTOR_MISMATCH);
                } else if (componente.getEast().getType().equals(SideType.DOUBLE_CONNECTOR) && adjacent.isPresent() && adjacent.get().getWest().getType().equals(SideType.SINGLE_CONNECTOR)) {
                    ErrorMap.put(componente, AssemblyErrorType.CONNECTOR_MISMATCH);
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
            if (notAdjacentToSouthBorder(componente) && componente.getSouth().getType().equals(SideType.ENGINE_BACK)) {
                try {
                    Optional<ShipComponent> adjacent = getSouthComponent(componente);
                    if (adjacent.isPresent()) {
                        ErrorMap.put(componente, AssemblyErrorType.ENGINE_BLOCKED);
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
                ErrorMap.put(componente, AssemblyErrorType.ENGINE_BLOCKED);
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
        if (notAdjacentToNorthBorder(componente) && (componente.getNorth().getType().equals(SideType.CANNON_HEAD))) {
            try {
                Optional<ShipComponent> adjacent = getNorthComponent(componente);
                if (adjacent.isPresent()) {
                    ErrorMap.put(componente, AssemblyErrorType.CANNON_BLOCKED);
                }
            } catch (OutOfBoundException e) {
                System.out.println(e.getMessage());
            }
        }
        //WEST CHECK
        if (notAdjacentToWestBorder(componente) && (componente.getWest().getType().equals(SideType.CANNON_HEAD))) {
            try {
                Optional<ShipComponent> adjacent = getWestComponent(componente);
                if (adjacent.isPresent()) {
                    ErrorMap.put(componente, AssemblyErrorType.CANNON_BLOCKED);
                }
            } catch (OutOfBoundException e) {
                System.out.println(e.getMessage());
            }
        }
        //SOUTH CHECK
        if (notAdjacentToSouthBorder(componente) && (componente.getSouth().getType().equals(SideType.CANNON_HEAD))) {
            try {
                Optional<ShipComponent> adjacent = getNorthComponent(componente);
                if (adjacent.isPresent()) {
                    ErrorMap.put(componente, AssemblyErrorType.CANNON_BLOCKED);
                }
            } catch (OutOfBoundException e) {
                System.out.println(e.getMessage());
            }
        }
        //EAST CHECK
        if (notAdjacentToEastBorder(componente) && (componente.getEast().getType().equals(SideType.CANNON_HEAD))) {
            try {
                Optional<ShipComponent> adjacent = getEastComponent(componente);
                if (adjacent.isPresent()) {
                    ErrorMap.put(componente, AssemblyErrorType.CANNON_BLOCKED);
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
        if (!shipgrid.getForbiddenCoordinates().get(y).get(x)) {
            ErrorMap.put(componente, AssemblyErrorType.OUT_OF_BOUNDS);
        }
    }

    /**
     * This method is used to check if a component is causing an INVALID_ALIEN_CABIN AssemblyErrorType .
     *
     * @param componente is the component on which I want to check the corresponding error
     * @author Alessandro Palliccia
     */
    private void checkInvalidAlienCabin(ShipComponent componente) {
        if (componente.getLoadType().equals(LoadType.ALIEN)) {
            //NORTH CHECK
            if (notAdjacentToNorthBorder(componente)) {
                try {
                    Optional<ShipComponent> adjacent = getNorthComponent(componente);
                    if (adjacent.isPresent()) {
                        if (adjacent.get().getLoadType().equals(LoadType.HUMAN)) return;
                    }
                } catch (OutOfBoundException e) {
                    System.out.println(e.getMessage());
                }
            }
            //WEST CHECK
            if (notAdjacentToWestBorder(componente)) {
                try {
                    Optional<ShipComponent> adjacent = getWestComponent(componente);
                    if (adjacent.isPresent()) {
                        if (adjacent.get().getLoadType().equals(LoadType.HUMAN)) return;
                    }
                } catch (OutOfBoundException e) {
                    System.out.println(e.getMessage());
                }
            }
            //SOUTH CHECK
            if (notAdjacentToSouthBorder(componente)) {
                try {
                    Optional<ShipComponent> adjacent = getSouthComponent(componente);
                    if (adjacent.isPresent()) {
                        if (adjacent.get().getLoadType().equals(LoadType.HUMAN)) return;
                    }
                } catch (OutOfBoundException e) {
                    System.out.println(e.getMessage());
                }
            }
            //EAST CHECK
            if (notAdjacentToEastBorder(componente)) {
                try {
                    Optional<ShipComponent> adjacent = getEastComponent(componente);
                    if (adjacent.isPresent()) {
                        if (adjacent.get().getLoadType().equals(LoadType.HUMAN)) return;
                    }
                } catch (OutOfBoundException e) {
                    System.out.println(e.getMessage());
                }
            }
            ErrorMap.put(componente, AssemblyErrorType.INVALID_ALIEN_CABIN);
            return;
        }
    }

    /**
     * This method is used to check if a component is causing an EXCESS_ALIENS AssemblyErrorType .
     *
     * @param componente is the component on which I want to check the corresponding error
     * @author Alessandro Palliccia
     */
    private void checkExcessAlienCabinAndStarterAlienCabin(ShipComponent componente) {
        if (componente.getLoadType().equals(LoadType.HUMAN)) {
            Cabin cabin = (Cabin) componente;
            List<CrewMember> crewMembers = cabin.getCrewMembers();
            int counter = 0;
            for (CrewMember crewMember : crewMembers) {
                if (crewMember.getAlien()) counter++;
                if (counter == 2) {
                    ErrorMap.put(componente, AssemblyErrorType.EXCESS_ALIENS);
                }
            }
            if (cabin.getIsStarter()) {
                for (CrewMember crewMember : crewMembers) {
                    if (crewMember.getAlien()) ErrorMap.put(componente, AssemblyErrorType.STARTER_CABIN_ALIEN);
                    return;
                }
            }
        }
    }
    //Da rivedere per Daniele.

    /**
     * This method is used to check if a component is causing an ALIEN_IN_CABIN_NOT_CONNECTED_TO_MODULE AssemblyErrorType.
     *
     * @param componente is the component on which I want to check the corresponding error
     * @author Alessandro Palliccia
     */
    private void checkAlienInCabinNotConnectedToModule(ShipComponent componente) {
        if (componente.getLoadType().equals(LoadType.HUMAN)) {
            Cabin cabin = (Cabin) componente; //
            if (cabin.getModules().isEmpty()) {
                for (CrewMember crewMember : cabin.getCrewMembers()) {
                    if (crewMember.getAlien())
                        ErrorMap.put(componente, AssemblyErrorType.ALIEN_IN_CABIN_NOT_CONNECTED_TO_MODULE);
                }

            }
        }
    }

    /**
     * This method is used to check if a component is causing an TOO_MANY_HUMANS AssemblyErrorType.
     *
     * @param componente is the component on which I want to check the corresponding error
     * @author Alessandro Palliccia
     */
    private void checkTooManyHumans(ShipComponent componente) {
        if (componente.getLoadType().equals(LoadType.HUMAN)) {
            Cabin cabin = (Cabin) componente;
            int humanCounter = 0;
            int alienCounter = 0;
            for (CrewMember crewMember : cabin.getCrewMembers()) {
                if (crewMember.getAlien()) {
                    alienCounter++;
                } else humanCounter++;
            }
            if (alienCounter == 0 && humanCounter != 2) {
                ErrorMap.put(componente, AssemblyErrorType.TOO_MANY_HUMANS);
            }
        }
    }

    /**
     * This method is used to check if a component is causing an INVALID_ALIEN_COLOR AssemblyErrorType.
     *
     * @param componente is the component on which I want to check the corresponding error
     * @author Alessandro Palliccia
     */
    //Ogni errore deve essere generalizzato nel senso, che quando verifichiamo un errore dobbiamo tenere conto di tutti possibili casi non permessi dagli altri errori
    //ad esempio quando controllo che non ci siano alieni di un colore che non corrisponde a nessuno dei moduli vitali connessi, ipotizzo che ci possano essere
    //anche piú di un alieno all'interno della lista di crew members
    private void checkInvalidAlienColor(ShipComponent componente) {
        if (componente.getLoadType().equals(LoadType.HUMAN)) {
            Cabin cabin = (Cabin) componente;
            for (CrewMember crewMember : cabin.getCrewMembers()) {
                if (crewMember.getAlien()) {
                    Alien alien = (Alien) crewMember;
                    boolean flag = false;
                    for (AlienModule module : cabin.getModules()) {
                        if (alien.getColor().equals(module.getColor())) {
                            flag = true;
                            break;
                        }
                    }
                    if (!flag) ErrorMap.put(componente, AssemblyErrorType.INVALID_ALIEN_COLOR);
                    return;
                }
            }
        }
    }

    /**
     * This method is used to check if a component is causing an MIXING_HUMANS_AND_ALIENS AssemblyErrorType.
     *
     * @param componente is the component on which I want to check the corresponding error
     */

    private void checkMixingHumansAndAliens(ShipComponent componente) {
        if (componente.getLoadType().equals(LoadType.HUMAN)) {
            boolean humanPresent = false;
            boolean aliensPresent = false;
            Cabin cabin = (Cabin) componente;
            for (CrewMember member : cabin.getCrewMembers()) {
                if (member.getAlien()) {
                    aliensPresent = true;
                } else humanPresent = true;
                if (aliensPresent && aliensPresent == humanPresent)
                    ErrorMap.put(componente, AssemblyErrorType.MIXING_HUMANS_AND_ALIENS);
            }
        }
    }

    /**
     * This method is used to check if a component is causing an EMPTY_CABIN AssemblyErrorType.
     *
     * @param componente is the component on which I want to check the corresponding error
     */

    private void checkEmptyCabin(ShipComponent componente) {
        if (componente.getLoadType().equals(LoadType.HUMAN)) {
            Cabin cabin = (Cabin) componente;
            if (cabin.getCrewMembers().isEmpty()) {
                ErrorMap.put(componente, AssemblyErrorType.EMPTY_CABIN);
            }
        }
    }

    /**
     * This method is used to check if a component is causing an INVALID_ALIEN_NUMBERS, TOO_MANY_ALIENS AssemblyErrorType.
     *
     * @param componente is the component on which I want to check the corresponding error
     */

    private void checkInvalidAlienNumber(ShipComponent componente) {
        if (componente.getLoadType().equals(LoadType.HUMAN)) {
            Cabin cabin = (Cabin) componente;
            int purpleCounter = 0;
            int brownCounter = 0;
            for (CrewMember member : cabin.getCrewMembers()) {
                if (member.getAlien()) {
                    Alien alien = (Alien) member;
                    if (alien.getColor().equals(AlienColor.BROWN)) brownCounter++;
                    else purpleCounter++;
                    if (purpleCounter == 1 && brownCounter == 1) {
                        ErrorMap.put(componente, AssemblyErrorType.INVALID_ALIEN_NUMBERS);
                    } else if (purpleCounter == 2 || brownCounter == 2) {
                        ErrorMap.put(componente, AssemblyErrorType.TOO_MANY_ALIENS);
                    }
                }
            }
        }
    }

    /**
     * This method is used as an adder
     *
     * @param componente    the component where I want to check the amount of aliens
     * @param brownCounter  global counter for brown aliens
     * @param purpleCounter global counter for purple aliens
     * @author Alessandro Palliccia
     */

    private void globalAlienCounterAdder(ShipComponent componente, AtomicInteger brownCounter, AtomicInteger purpleCounter) {
        if (componente.getLoadType().equals(LoadType.HUMAN)) {
            Cabin cabin = (Cabin) componente;
            for (CrewMember member : cabin.getCrewMembers()) {
                if (member.getAlien()) {
                    Alien alien = (Alien) member;
                    if (alien.getColor().equals(AlienColor.BROWN)) brownCounter.addAndGet(1);
                    else purpleCounter.addAndGet(1);
                }
            }
        }
    }

    /**
     * this method returns the ErrorMap, the ErrorMap links an ErrorType to a component
     *
     * @return ErrorMap
     * @author Pietro Pallotta
     */
    public ConcurrentHashMap<ShipComponent, AssemblyErrorType> getErrorMap() {
        return ErrorMap;
    }
}


/**
 * This class represents the abstraction of an agent that controls if the ship has some fragmented branches
 * @author Alessandro Palliccia
 */

class FragmentationChecker {
    private Ship ship;
    private Map<ShipComponent, AssemblyErrorType> errorMap;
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
    Map<Node, LinkedList<Node>> adjacencyMap;

    public FragmentationChecker(Ship ship, Map<ShipComponent, AssemblyErrorType> errorMap) {
        this.ship = ship;
        this.errorMap = errorMap;
    }

    /**
     * This method is used to create the adjacency map that is the place where BFS algorithm is executed.
     * @author Alessandro Palliccia
     */

    private void createAdjacencyMap() {
        ShipGrid shipGrid = ship.getShipgrid(); //takes a reference to the current shipgrid
        adjacencyMap = new HashMap<>(); //create the new adjacencyMap(explanation above)
        ArrayList<ArrayList<Optional<ShipComponent>>> configuration = shipGrid.getConfiguration(); //get the configuration of the current shipGrid
        Iterator<ArrayList<Optional<ShipComponent>>> iter = configuration.iterator();
        while (iter.hasNext()) {
            Iterator<Optional<ShipComponent>> iter2 = iter.next().iterator();
            while (iter2.hasNext()) {
                Optional<ShipComponent> opt = iter2.next();
                if (opt.isPresent()) {
                    ShipComponent component = opt.get();
                    Node node = new Node(component, NodeColor.WHITE); //creates a new node that encapsulate the current component in the iteration
                    radix = node; //set this node as radix. Every time that an iteration takes out a not empty optional this value is updated, that's not so smart but it's only useful to have a reference to a single node where to start
                    //with BFS algorithm
                    adjacencyMap.put(node, new LinkedList<>()); //put this node inside the adjacency map as key, the value is the list of all adjacent nodes(north, south, east, west) to that given node
                    Coordinates coordinates = component.getCoordinates();
                    //ADDS NODE AT NORTH IF PRESENT, if the current component got another component a north insert this north component in his adjacency list
                    if (ship.notAdjacentToNorthBorder(component)) { //if the node is node not right to the north border
                        try {
                            Optional<ShipComponent> adjacent = ship.getNorthComponent(component);
                            if (adjacent.isPresent()) { //if the node at north is not null
                                LinkedList<Node> adjacentNodes = adjacencyMap.get(node); //gets the adjacency list for that node
                                adjacentNodes.add(new Node(adjacent.get(), NodeColor.WHITE)); //puts that north node into the list of adjacent nodes
                            }
                        } catch (OutOfBoundException e) {
                            System.out.println(e.getMessage());
                        }
                    }
                    //ADDS NODE AT WEST IF PRESENT
                    if (ship.notAdjacentToWestBorder(component)) {
                        try {
                            Optional<ShipComponent> adjacent = ship.getWestComponent(component);
                            if (adjacent.isPresent()) { //if the node at north is not null
                                LinkedList<Node> adjacentNodes = adjacencyMap.get(node); //gets the adjacency list for that node
                                adjacentNodes.add(new Node(adjacent.get(), NodeColor.WHITE)); //puts that north node into the list of adjacent nodes
                            }
                        } catch (OutOfBoundException e) {
                            System.out.println(e.getMessage());
                        }
                    }
                    //ADDS NODE AT SOUTH IF PRESENT
                    if (ship.notAdjacentToSouthBorder(component)) {
                        try {
                            Optional<ShipComponent> adjacent = ship.getSouthComponent(component);
                            if (adjacent.isPresent()) { //if the node at north is not null
                                LinkedList<Node> adjacentNodes = adjacencyMap.get(node); //gets the adjacency list for that node
                                adjacentNodes.add(new Node(adjacent.get(), NodeColor.WHITE)); //puts that north node into the list of adjacent nodes
                            }
                        } catch (OutOfBoundException e) {
                            System.out.println(e.getMessage());
                        }
                    }
                    //ADDS NODE AT EAST IF PRESENT
                    if (ship.notAdjacentToEastBorder(component)) {
                        try {
                            Optional<ShipComponent> adjacent = ship.getEastComponent(component);
                            if (adjacent.isPresent()) { //if the node at north is not null
                                LinkedList<Node> adjacentNodes = adjacencyMap.get(node); //gets the adjacency list for that node
                                adjacentNodes.add(new Node(adjacent.get(), NodeColor.WHITE)); //puts that north node into the list of adjacent nodes
                            }
                        } catch (OutOfBoundException e) {
                            System.out.println(e.getMessage());
                        }
                    }

                }

            }
        }
    }

    /**
     * Represents the BFS algorithms application to this scenario, see online documentation.
     *
     * @author Alessandro Palliccia
     */
    private void search() {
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
        }
    }

    /**
     * This function is used to confront the result of the search algorithms with the memorized shipgrid configuration.
     * @author Alessandro Palliccia
     */
    private void confrontation() {
        ArrayList<ShipComponent> componentsFounded = new ArrayList<>();
        for (Node node : adjacencyMap.keySet()) {
            if (!node.color.equals(NodeColor.WHITE)) { //WHITE = not founded, so I'm adding to list only nodes that are not white.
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
        errorMap.put(radix.getComponent(), AssemblyErrorType.SHIP_FRAGMENTED);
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
     * @author Alessandro Palliccia
     */
    public void start() {
        createAdjacencyMap();
        search();
        confrontation();
    }

    /**
     * this method returns the object ship that was searched for fragmentation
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
    public Map<ShipComponent, AssemblyErrorType> getErrorMap() {
        return errorMap;
    }
}

/**
 * This class is used to represents a vertex in a graph, to perform BFS.
 * Every node contains only one and one ShipComponent
 * @author Alessandro Palliccia
 */

class Node {
    /**
     * Reference to the component contained by this node
     */
    private ShipComponent component;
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
}

/**
 * Enum to represent the color of a Node during the BFS algorithm.
 * WHITE = not visited, GREY = visiting, BLACK = visited.
 * Used in FragmentationChecker.
 *
 * @author Alessandro Palliccia
 */
enum NodeColor {
    WHITE,
    GREY,
    BLACK
}

