package it.polimi.ingsw.utils;

import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.components.ComponentPool;
import it.polimi.ingsw.model.components.Coordinates;
import it.polimi.ingsw.model.components.RotateDirection;
import it.polimi.ingsw.model.components.ShipComponent;

import java.util.HashMap;

public class ShipLoader {

    private static ShipLoader instance;

    private static Ship ship;

    private HashMap<Integer, Runnable> shipConfigs = new HashMap<>();

    private ShipLoader() {
        shipConfigs.put(1, this::loadShip1);
        shipConfigs.put(2, this::loadShip2);
        shipConfigs.put(3, this::loadShip3);
        shipConfigs.put(4, this::loadShip4);
        shipConfigs.put(5, this::loadShip5);
        shipConfigs.put(6, this::loadShip6);
        shipConfigs.put(7, this::loadShip7);
        shipConfigs.put(8, this::loadShip8);
    }

    public static ShipLoader getInstance() {
        if (instance == null) {
            instance = new ShipLoader();
        }
        return instance;
    }


    public static void loadShip(Ship myShip, int configId) {
        if(!instance.shipConfigs.containsKey(configId)) throw new IllegalArgumentException("Invalid ship configuration");
        else {
            ship = myShip;
            instance.shipConfigs.get(configId).run();
            ship = null;
        }
    }

    private void addShipComponent(int id, Coordinates coordinates, int rotationAngle) {
        try {
            ShipComponent shipComponent = ComponentPool.getTileFromAllTiles(String.valueOf(id));
            ship.setComponentAt(coordinates, shipComponent);
            ship.rotateComponentAt(coordinates, RotateDirection.CLOCKWISE, rotationAngle);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid ship component", e);
        }
    }


    private void loadShip1(){
        addShipComponent(36, new Coordinates(7, 8), 0 );
    }

    private void loadShip2(){

    }

    private void loadShip3(){

    }

    private void loadShip4(){

    }


    private void loadShip5(){

    }


    private void loadShip6(){

    }


    private void loadShip7(){

    }


    private void loadShip8(){


    }




}
