package it.polimi.ingsw.model.Ship;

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
		private boolean isOrangeAlienPresent;
		private int numOfGoods;
		private int	batteryCharges;
		private int numOfExsposedConnectors;
		private AssemblyErrorType type;

		public Ship(){
			this.firePower = 0;
			this.enginePower = 0;
			this.crewMembers = 0;
			this.HumanCrewMembers = 0;
			this.isOrangeAlienPresent = false;
			this.isPurpleAlienPresent = false;
			this.numOfGoods = 0;
			this.batteryCharges = 0;
			this.numOfExsposedConnectors = 0;
			this.shipgrid = new ShipGrid(new ArrayList<ArrayList<Boolean>>());
			this.shipdiscart = new ShipDiscart();
		}


		public void setFire(int firePower){

			this.firePower = firePower;
		}


		public void setEnginePower(int enginePower){

			this.enginePower = enginePower;
		}


		public float getFirePower(){
			ArrayList<Cannon> listofcannons = shipgrid.getCannons();
			for (Cannon cannon : listofcannons){
				firePower+= cannon.calculateFirepower();
			}
			return firePower;
		}


		public int getEnginePower(){
			ArrayList<Engine> listOfEngines = shipgrid.getEngines();
			for (Engine engine : listOfEngines){
				enginePower+= engine.calculatePower();
			}
			return enginePower;
		}


		public void setCrewMembers(Cabin cabin, CrewMember crewMember){
			cabin.addCrewMember(crewMember);
		}


		public int getCrewMembers(){
			ArrayList<Cabin> listOfCabin = shipgrid.getCabins();
			for (Cabin cabin : listOfCabin){
				crewMembers+=cabin.getCrewMembers().size();
			}
			return crewMembers;
		}


		public void sumHumanCrewMembers(){
			HumanCrewMembers = 0;
			ArrayList<Cabin> listOfCabin = shipgrid.getCabins();
			for (Cabin cabin : listOfCabin){
				for (CrewMember crewMember: cabin.getCrewMembers()){
					if(!crewMember.isAlien()){
						HumanCrewMembers++;
					}
				}
			}
		}


		public void setHumanCrewMembers(Cabin cabin, CrewMember crewMember){
			if(!crewMember.isAlien()){
				cabin.addCrewMember(crewMember);
			}
		}


		public int getHumanCrewMembers() {
			return HumanCrewMembers;
		}


		public boolean isPurplePresent(){
            ArrayList<Cabin> list = shipgrid.getCabins();
			for(Cabin cabin: list){
				List<Alien> listAlien = (List<Alien>) cabin.getCrewMembers().stream().filter(c -> c.isAlien()==true);
				for(Alien crewMember: listAlien) {
					if (crewMember.getColor() == AlienColor.PURPLE) {
						return true;
					}
				}
			}
			return false;
        }


		public boolean isPurplePresent(Cabin cabin){
			List<Alien> list = (List<Alien>) cabin.getCrewMembers().stream().filter(c -> c.isAlien()==true);
			for(Alien crewMember: list){
				if(crewMember.getColor()== AlienColor.PURPLE){
					return true;
				}
			}
			return false;
		}


		public boolean isBrownPresent(){
			ArrayList<Cabin> list = shipgrid.getCabins();
			for(Cabin cabin: list){
				List<Alien> listAlien = (List<Alien>) cabin.getCrewMembers().stream().filter(c -> c.isAlien()==true);
				for(Alien crewMember: listAlien) {
					if (crewMember.getColor() == AlienColor.BROWN) {
						return true;
					}
				}
			}
			return false;
		}


		public boolean isBrownPresent(Cabin cabin){
			List<Alien> list = (List<Alien>) cabin.getCrewMembers().stream().filter(c -> c.isAlien()==true);
			for(Alien crewMember: list){
				if(crewMember.getColor()== AlienColor.BROWN){
					return true;
				}
			}
			return false;
		}

		public int getNumOfGoods() {
			return numOfGoods;
		}


		public void bookComponent(ShipComponent component){  //suggerisco aggiunta dello stato di un componente, lo stato di "holding a component"

		}


		public int sumBatteryCharges(){
			batteryCharges = 0;
			ArrayList<Battery> list = shipgrid.getBatteriesContainer();
			for(Battery battery: list){
				batteryCharges+=battery.getCurrentCharge();
			}
			return batteryCharges;
		}

		public int getBatteryCharges(){
			return batteryCharges;
		}


		public Map<ShipComponent, AssemblyErrorType> checkShip(){
			Map<ShipComponent, AssemblyErrorType> ErrorMap = new HashMap<>();
			Iterator<ArrayList<Optional<ShipComponent>>> iter = shipgrid.getConfiguration().iterator();
			while(iter.hasNext()){
				Iterator<Optional<ShipComponent>> iter2 = iter.next().iterator();
				while(iter2.hasNext()){
					Optional<ShipComponent> opt = iter2.next();
                    if (opt.isPresent()) {
						ShipComponent componente = opt.get();
						Coordinates CoordinateComponenete = componente.getCoordinates();

					}
					else {
						continue;
					}
                }
			}
			return ErrorMap;
			// DA COMPLETARE
		}


		public void setNumOfExsposedConnectors(int numOfExsposedConnectors){
			/*
			da completare l'algoritmo per trovare tutti i componenti esposti
			*/
			this.numOfExsposedConnectors = numOfExsposedConnectors;
		}


		public int getNumOfExsposedConnectors(){
				return numOfExsposedConnectors;
		}


		//il set player è inutile personalmente in quanto il player ha un attributo ship, non ha senso settare la ship al player
		//se il player ha già una ship
		//il get player invece potrebbe avere senso
		public void setP1(Player player){
				p1 = player;
		}

		public Player getP1(){
				return p1;
		}

		public ShipGrid getShipgrid() {
			return shipgrid;
		}

		public ShipDiscart getShipdiscart() {
			return shipdiscart;
		}
}


//CODICE DA FINIRE

