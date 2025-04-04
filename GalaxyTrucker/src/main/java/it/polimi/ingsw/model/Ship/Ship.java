package it.polimi.ingsw.model.Ship;

import it.polimi.ingsw.exceptions.OutOfBoundException;
import it.polimi.ingsw.model.components.*;
import it.polimi.ingsw.model.others.Alien;
import it.polimi.ingsw.model.others.AlienColor;
import it.polimi.ingsw.model.others.CrewMember;
import it.polimi.ingsw.model.player.Player;

import java.util.*;
import java.util.List;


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
	private AssemblyErrorType type;
	private Map<ShipComponent, AssemblyErrorType> ErrorMap;

	public Ship() {
		this.firePower = 0;
		this.enginePower = 0;
		this.crewMembers = 0;
		this.HumanCrewMembers = 0;
		this.isBrownAlienPresent = false;
		this.isPurpleAlienPresent = false;
		this.numOfGoods = 0;
		this.batteryCharges = 0;
		this.numOfExsposedConnectors = 0;
		this.shipgrid = new ShipGrid(new ArrayList<ArrayList<Boolean>>());
		this.shipdiscart = new ShipDiscart();
		ErrorMap = new HashMap<>();
	}


	public void setFire(int firePower) {

		this.firePower = firePower;
	}


	public void setEnginePower(int enginePower) {

		this.enginePower = enginePower;
	}


	public float getFirePower() {
		ArrayList<Cannon> listofcannons = shipgrid.getCannons();
		for (Cannon cannon : listofcannons) {
			firePower += cannon.calculateFirepower();
		}
		return firePower;
	}


	public int getEnginePower() {
		ArrayList<Engine> listOfEngines = shipgrid.getEngines();
		for (Engine engine : listOfEngines) {
			enginePower += engine.calculatePower();
		}
		return enginePower;
	}


	public void setCrewMembers(Cabin cabin, CrewMember crewMember) {
		cabin.addCrewMember(crewMember);
	}


	public int getCrewMembers() {
		ArrayList<Cabin> listOfCabin = shipgrid.getCabins();
		for (Cabin cabin : listOfCabin) {
			crewMembers += cabin.getCrewMembers().size();
		}
		return crewMembers;
	}


	public void sumHumanCrewMembers() {
		HumanCrewMembers = 0;
		ArrayList<Cabin> listOfCabin = shipgrid.getCabins();
		for (Cabin cabin : listOfCabin) {
			for (CrewMember crewMember : cabin.getCrewMembers()) {
				if (!crewMember.isAlien()) {
					HumanCrewMembers++;
				}
			}
		}
	}


	public void setHumanCrewMembers(Cabin cabin, CrewMember crewMember) {
		if (!crewMember.isAlien()) {
			cabin.addCrewMember(crewMember);
		}
	}


	public int getHumanCrewMembers() {
		return HumanCrewMembers;
	}


	public boolean isPurplePresent() {
		ArrayList<Cabin> list = shipgrid.getCabins();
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


	public boolean isPurplePresent(Cabin cabin) {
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


	public boolean isBrownPresent() {
		ArrayList<Cabin> list = shipgrid.getCabins();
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


	public boolean isBrownPresent(Cabin cabin) {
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

	public int getNumOfGoods() {
		return numOfGoods;
	}


	public void bookComponent(ShipComponent component) {  //suggerisco aggiunta dello stato di un componente, lo stato di "holding a component"

	}


	public int sumBatteryCharges() {
		batteryCharges = 0;
		ArrayList<Battery> list = shipgrid.getBatteriesContainer();
		for (Battery battery : list) {
			batteryCharges += battery.getCurrentCharge();
		}
		return batteryCharges;
	}

	public int getBatteryCharges() {
		return batteryCharges;
	}

	// é necessario considerare i casi in cui i componenti limitrofi siano optional vuoti
	public void checkShip() {
		//Map<ShipComponent, AssemblyErrorType> ErrorMap = new HashMap<>(); l'ho spostata fuori cosi la vedono anche i sottometodi
		ArrayList<ArrayList<Optional<ShipComponent>>> configuration = shipgrid.getConfiguration();
		Iterator<ArrayList<Optional<ShipComponent>>> iter = configuration.iterator();
		while (iter.hasNext()) {
			Iterator<Optional<ShipComponent>> iter2 = iter.next().iterator();
			while (iter2.hasNext()) {
				Optional<ShipComponent> opt = iter2.next();
				if (opt.isPresent()) {
					ShipComponent componente = opt.get();
					//CONTROL SMOOTH_ADJACENT_CONNECTOR(mancavano i connettori universali)
					//INIZIANO LE FUNZIONI PER I CONTROLLI
					checkSmoothAdjacentConnector(componente);
					//CONTROL CONNECTOR MISMATCH
					connectorMismatch(componente);
					//CHECK ENGINE ERRORS
					checkEngineBlocked(componente);
					//CHECK ENGINE WRONG DIRECTION
					checkEngineWrongDirection(componente);
					//CHECK CANNON ERRORS
					checkCannonBlocked(componente);
					//CHECK IF OUT OF BONDS
					checkOutOfBounds(componente);
				}
			}
		}
	}


	public void setNumOfExsposedConnectors() {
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
	}


	public int getNumOfExsposedConnectors() {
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
	 */
	public Optional<ShipComponent> getWestComponent(ShipComponent component) throws OutOfBoundException {
		if (component.getCoordinates().getX() == 0) throw new OutOfBoundException("West component is out of bounds");
		return shipgrid.getConfiguration().get(component.getCoordinates().getY()).get(component.getCoordinates().getX() - 1);
	}

	/**
	 * This method is used to check if a component is causing an AssemblyErrorType.SMOOTH_ADJACENT_CONNECTOR.
	 *
	 * @param componente is the component on which I want to check the corresponding error
	 */
	private void checkSmoothAdjacentConnector(ShipComponent componente) {
		//NORTH CHECK
		//I check if this side is a connector before entering in the try block : It's more efficient
		if (componente.getCoordinates().getY() > 0 && (componente.getNorth().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getNorth().getType().equals(SideType.DOUBLE_CONNECTOR) || componente.getNorth().getType().equals(SideType.UNIVERSAL_CONNECTOR))) {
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
		if (componente.getCoordinates().getX() > 0 && (componente.getWest().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getWest().getType().equals(SideType.DOUBLE_CONNECTOR) || componente.getWest().getType().equals(SideType.UNIVERSAL_CONNECTOR))) {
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
		if (componente.getCoordinates().getX() < shipgrid.getWidth() - 1 && (componente.getEast().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getEast().getType().equals(SideType.DOUBLE_CONNECTOR) || componente.getEast().getType().equals(SideType.UNIVERSAL_CONNECTOR))) {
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
		if (componente.getCoordinates().getY() < shipgrid.getHeight() - 1 && (componente.getSouth().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getSouth().getType().equals(SideType.DOUBLE_CONNECTOR) || componente.getSouth().getType().equals(SideType.UNIVERSAL_CONNECTOR))) {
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
	 *
	 * @param componente is the component on which I want to check the corresponding error
	 */
	private void connectorMismatch(ShipComponent componente) {
		//NORTH CHECK
		//I check if this side is a connector before entering in the try block : It's more efficient
		if (componente.getCoordinates().getY() > 0 && (componente.getNorth().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getNorth().getType().equals(SideType.DOUBLE_CONNECTOR))) {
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
		if (componente.getCoordinates().getX() > 0 && (componente.getWest().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getWest().getType().equals(SideType.DOUBLE_CONNECTOR))) {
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
		if (componente.getCoordinates().getY() < shipgrid.getHeight() - 1 && (componente.getSouth().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getSouth().getType().equals(SideType.DOUBLE_CONNECTOR))) {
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
		if (componente.getCoordinates().getX() < shipgrid.getWidth() - 1 && (componente.getEast().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getEast().getType().equals(SideType.DOUBLE_CONNECTOR))) {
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
	 */
	private void checkEngineBlocked(ShipComponent componente) {
		//SOUTH CHECK
		if (componente.getLoadType().equals(LoadType.ENGINE)) {
			if (componente.getCoordinates().getY() < shipgrid.getHeight() - 1 && componente.getSouth().getType().equals(SideType.ENGINE_BACK)) {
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
	 */
	private void checkCannonBlocked(ShipComponent componente) {
		//NORTH CHECK
		if (componente.getCoordinates().getY() > 0 && (componente.getNorth().getType().equals(SideType.CANNON_HEAD))) {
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
		if (componente.getCoordinates().getX() > 0 && (componente.getWest().getType().equals(SideType.CANNON_HEAD))) {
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
		if (componente.getCoordinates().getY() < shipgrid.getHeight() - 1 && (componente.getSouth().getType().equals(SideType.CANNON_HEAD))) {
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
		if (componente.getCoordinates().getX() < shipgrid.getWidth() - 1 && (componente.getEast().getType().equals(SideType.CANNON_HEAD))) {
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
	 */
	private void checkInvalidAlienCabin(ShipComponent componente) {
		if(componente.getLoadType().equals(LoadType.ALIEN)) {
			//NORTH CHECK
			if(componente.getCoordinates().getY()>0){
				try {
					Optional<ShipComponent> adjacent = getNorthComponent(componente);
					if(adjacent.isPresent()){
						if(adjacent.get().getLoadType().equals(LoadType.HUMAN)) return;
					}
				}
				catch (OutOfBoundException e) {
					System.out.println(e.getMessage());
				}
			}
			//WEST CHECK
			if(componente.getCoordinates().getX()>0){
				try {
					Optional<ShipComponent> adjacent = getWestComponent(componente);
					if(adjacent.isPresent()){
						if(adjacent.get().getLoadType().equals(LoadType.HUMAN)) return;
					}
				}
				catch (OutOfBoundException e) {
					System.out.println(e.getMessage());
				}
			}
			//SOUTH CHECK
			if(componente.getCoordinates().getY()<shipgrid.getHeight() - 1){
				try {
					Optional<ShipComponent> adjacent = getSouthComponent(componente);
					if(adjacent.isPresent()){
						if(adjacent.get().getLoadType().equals(LoadType.HUMAN)) return;
					}
				}
				catch (OutOfBoundException e) {
					System.out.println(e.getMessage());
				}
			}
			//EAST CHECK
			if(componente.getCoordinates().getX()<shipgrid.getWidth() - 1){
				try {
					Optional<ShipComponent> adjacent = getEastComponent(componente);
					if(adjacent.isPresent()){
						if(adjacent.get().getLoadType().equals(LoadType.HUMAN)) return;
					}
				}
				catch (OutOfBoundException e) {
					System.out.println(e.getMessage());
				}
			}
			ErrorMap.put(componente, AssemblyErrorType.INVALID_ALIEN_CABIN);
			return;
		}
	}
}


//CODICE DA FINIRE

