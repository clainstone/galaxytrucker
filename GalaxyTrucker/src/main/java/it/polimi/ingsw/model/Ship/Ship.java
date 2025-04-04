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
		private boolean isBrownAlienPresent;
		private int numOfGoods;
		private int	batteryCharges;
		private int numOfExsposedConnectors;
		private AssemblyErrorType type;

		public Ship(){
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
				List<Alien> listAlien = (List<Alien>) cabin.getCrewMembers().stream().filter(c -> c.isAlien());
				for(Alien crewMember: listAlien) {
					if (crewMember.getColor() == AlienColor.PURPLE) {
						isPurpleAlienPresent = true;
						return true;
					}
				}
			}
			isPurpleAlienPresent = false;
			return false;
        }


		public boolean isPurplePresent(Cabin cabin){
			List<Alien> list = (List<Alien>) cabin.getCrewMembers().stream().filter(c -> c.isAlien());
			for(Alien crewMember: list){
				if(crewMember.getColor()== AlienColor.PURPLE){
					isPurpleAlienPresent = true;
					return true;
				}
			}
			isPurpleAlienPresent = false;
			return false;
		}


		public boolean isBrownPresent(){
			ArrayList<Cabin> list = shipgrid.getCabins();
			for(Cabin cabin: list){
				List<Alien> listAlien = (List<Alien>) cabin.getCrewMembers().stream().filter(c -> c.isAlien());
				for(Alien crewMember: listAlien) {
					if (crewMember.getColor() == AlienColor.BROWN) {
						isBrownAlienPresent = true;
						return true;
					}
				}
			}
			isBrownAlienPresent = false;
			return false;
		}


		public boolean isBrownPresent(Cabin cabin){
			List<Alien> list = (List<Alien>) cabin.getCrewMembers().stream().filter(c -> c.isAlien());
			for(Alien crewMember: list){
				if(crewMember.getColor()== AlienColor.BROWN){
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
			ArrayList<ArrayList<Optional<ShipComponent>>> configuration = shipgrid.getConfiguration();
			Iterator<ArrayList<Optional<ShipComponent>>> iter = configuration.iterator();
			while(iter.hasNext()){
				Iterator<Optional<ShipComponent>> iter2 = iter.next().iterator();
				while(iter2.hasNext()){
					Optional<ShipComponent> opt = iter2.next();
                    if (opt.isPresent()) {
						ShipComponent componente = opt.get();
						Coordinates CoordinateComponenete = componente.getCoordinates();
						//still some work to do


						//CONTROL SMOOTH_ADJACENT_CONNECTOR
						//


						if(componente.getNorth().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getNorth().getType().equals(SideType.DOUBLE_CONNECTOR)){
							try{
								if(configuration.get(CoordinateComponenete.getY()-1).get(CoordinateComponenete.getX()).get().getSouth().getType().equals(SideType.SMOOTH)){
									ErrorMap.put(componente, AssemblyErrorType.SMOOTH_ADJACENT_CONNECTOR);
								}
							}catch (Exception e){
								System.out.println("accanto al componente c'è il vuoto");
							}
						}
						if(componente.getWest().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getWest().getType().equals(SideType.DOUBLE_CONNECTOR)){
							try{
								if(configuration.get(CoordinateComponenete.getY()).get(CoordinateComponenete.getX()-1).get().getEast().getType().equals(SideType.SMOOTH)){
									ErrorMap.put(componente, AssemblyErrorType.SMOOTH_ADJACENT_CONNECTOR);
								}
							}catch (Exception e){
								System.out.println("accanto al componente c'è il vuoto");
							}
						}
						if(componente.getEast().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getEast().getType().equals(SideType.DOUBLE_CONNECTOR)){
							try{
								if(configuration.get(CoordinateComponenete.getY()).get(CoordinateComponenete.getX()+1).get().getWest().getType().equals(SideType.SMOOTH)){
									ErrorMap.put(componente, AssemblyErrorType.SMOOTH_ADJACENT_CONNECTOR);
								}
							}catch (Exception e){
								System.out.println("accanto al componente c'è il vuoto");
							}
						}
						if(componente.getSouth().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getSouth().getType().equals(SideType.DOUBLE_CONNECTOR)){
							try{
								if(configuration.get(CoordinateComponenete.getY()+1).get(CoordinateComponenete.getX()).get().getNorth().getType().equals(SideType.SMOOTH)){
									ErrorMap.put(componente, AssemblyErrorType.SMOOTH_ADJACENT_CONNECTOR);
								}
							}catch (Exception e){
								System.out.println("accanto al componente c'è il vuoto");
							}
						}


						//CONTROLL CONNECTOR MISMATCH
						//
						try {
							if ((componente.getNorth().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getNorth().getType().equals(SideType.DOUBLE_CONNECTOR)) && !componente.getNorth().equals(configuration.get(CoordinateComponenete.getY() - 1).get(CoordinateComponenete.getX()).get().getSouth()) || configuration.get(CoordinateComponenete.getY() - 1).get(CoordinateComponenete.getX()).get().getSouth().getType().equals(SideType.UNIVERSAL_CONNECTOR)) {
								ErrorMap.put(componente, AssemblyErrorType.CONNECTOR_MISMATCH);
							}
						}
						catch(Exception e){
							System.out.println("il componente si trova nella punta della nave");
						}
						try {
							if ((componente.getSouth().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getSouth().getType().equals(SideType.DOUBLE_CONNECTOR)) && !componente.getSouth().equals(configuration.get(CoordinateComponenete.getY()+1).get(CoordinateComponenete.getX()).get().getNorth()) || configuration.get(CoordinateComponenete.getY() + 1).get(CoordinateComponenete.getX()).get().getNorth().getType().equals(SideType.UNIVERSAL_CONNECTOR)) {
								ErrorMap.put(componente, AssemblyErrorType.CONNECTOR_MISMATCH);
							}
						}
						catch(Exception e){
							System.out.println("il componente si trova sotto la nave");
						}
						try {
							if ((componente.getWest().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getWest().getType().equals(SideType.DOUBLE_CONNECTOR)) && !componente.getWest().equals(configuration.get(CoordinateComponenete.getY()).get(CoordinateComponenete.getX() - 1).get().getEast()) || configuration.get(CoordinateComponenete.getY()).get(CoordinateComponenete.getX() - 1).get().getEast().getType().equals(SideType.UNIVERSAL_CONNECTOR)) {
								ErrorMap.put(componente, AssemblyErrorType.CONNECTOR_MISMATCH);
							}
						} catch (Exception e) {
							System.out.println("il componente non ha nulla alla sua sinistra");
						}
						try {
							if ((componente.getEast().getType().equals(SideType.SINGLE_CONNECTOR) || componente.getEast().getType().equals(SideType.DOUBLE_CONNECTOR)) && !componente.getEast().equals(configuration.get(CoordinateComponenete.getY()).get(CoordinateComponenete.getX() +1 ).get().getWest()) || configuration.get(CoordinateComponenete.getY()).get(CoordinateComponenete.getX()+1).get().getWest().getType().equals(SideType.UNIVERSAL_CONNECTOR)) {
								ErrorMap.put(componente, AssemblyErrorType.CONNECTOR_MISMATCH);
							}
						} catch (Exception e) {
							System.out.println("il componente non ha nulla alla sua destra");
						}

						//CHECK ENGINE ERRORS

						if(componente.getLoadType().equals(LoadType.ENGINE)){
							if(componente.getSouth().getType().equals(SideType.ENGINE_BACK)){
								if(configuration.get(CoordinateComponenete.getY()-1).get(CoordinateComponenete.getX()).isPresent()){
									ErrorMap.put(componente, AssemblyErrorType.ENGINE_BLOCKED);
								}
							}
							else {
								ErrorMap.put(componente, AssemblyErrorType.ENGINE_WRONG_DIRECTION);
							}
						}

						//CHECK CANNON ERRORS

						if(componente.getLoadType().equals(LoadType.CANNON)){
							if(componente.getNorth().getType().equals(SideType.CANNON_HEAD)){
								if(configuration.get(CoordinateComponenete.getY()-1).get(CoordinateComponenete.getX()).isPresent()){
									ErrorMap.put(componente, AssemblyErrorType.CANNON_BLOCKED);
								}
							}
							if(componente.getSouth().getType().equals(SideType.CANNON_HEAD)){
								if(configuration.get(CoordinateComponenete.getY()+1).get(CoordinateComponenete.getX()).isPresent()){
									ErrorMap.put(componente, AssemblyErrorType.CANNON_BLOCKED);
								}
							}
							if(componente.getEast().getType().equals(SideType.CANNON_HEAD)){
								if(configuration.get(CoordinateComponenete.getY()).get(CoordinateComponenete.getX()+1).isPresent()){
									ErrorMap.put(componente, AssemblyErrorType.CANNON_BLOCKED);
								}
							}
							if(componente.getWest().getType().equals(SideType.CANNON_HEAD)){
								if(configuration.get(CoordinateComponenete.getY()).get(CoordinateComponenete.getX()-1).isPresent()){
									ErrorMap.put(componente, AssemblyErrorType.CANNON_BLOCKED);
								}
							}
						}

					}
					else {
						continue;
					}
                }
			}
			return ErrorMap;
			// DA COMPLETARE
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
						if(componente.getNorth().getType().equals(SideType.SINGLE_CONNECTOR)){
							if(configuration.get(CoordinateComponenete.getY()-1).get(CoordinateComponenete.getX()).isEmpty()){
								numOfExsposedConnectors++;
							}
						}
						if(componente.getSouth().getType().equals(SideType.SINGLE_CONNECTOR)){
							if(configuration.get(CoordinateComponenete.getY()+1).get(CoordinateComponenete.getX()).isEmpty()){
								numOfExsposedConnectors++;
							}
						}
						if(componente.getWest().getType().equals(SideType.SINGLE_CONNECTOR)){
							if(configuration.get(CoordinateComponenete.getY()).get(CoordinateComponenete.getX()-1).isEmpty()){
								numOfExsposedConnectors++;
							}
						}
						if(componente.getEast().getType().equals(SideType.SINGLE_CONNECTOR)){
							if(configuration.get(CoordinateComponenete.getY()).get(CoordinateComponenete.getX()+1).isEmpty()){
								numOfExsposedConnectors++;
							}
						}
						if(componente.getNorth().getType().equals(SideType.DOUBLE_CONNECTOR)){
							if(configuration.get(CoordinateComponenete.getY()-1).get(CoordinateComponenete.getX()).isEmpty()){
								numOfExsposedConnectors+=2;
							}
						}
						if(componente.getSouth().getType().equals(SideType.DOUBLE_CONNECTOR)){
							if(configuration.get(CoordinateComponenete.getY()+1).get(CoordinateComponenete.getX()).isEmpty()){
								numOfExsposedConnectors+=2;
							}
						}
						if(componente.getWest().getType().equals(SideType.DOUBLE_CONNECTOR)){
							if(configuration.get(CoordinateComponenete.getY()).get(CoordinateComponenete.getX()-1).isEmpty()){
								numOfExsposedConnectors+=2;
							}
						}
						if(componente.getEast().getType().equals(SideType.DOUBLE_CONNECTOR)){
							if(configuration.get(CoordinateComponenete.getY()).get(CoordinateComponenete.getX()+1).isEmpty()){
								numOfExsposedConnectors+=2;
							}
						}
					}
				}
			}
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

