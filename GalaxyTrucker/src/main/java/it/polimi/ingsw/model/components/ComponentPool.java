package it.polimi.ingsw.model.components;

/**
 * @author Giosia Pacilli
 */

import java.util.ArrayList;

public class ComponentPool {
    private ArrayList<ShipComponent> coveredTiles;
    private ArrayList<ShipComponent> uncoveredTiles;

    /**
     * Constructor of ComponentPool
     * Create an ArrayList for CoveredTiles and UncoveredTiles
     * @param coveredTiles
     */
    public ComponentPool(ArrayList<ShipComponent> coveredTiles) {
        this.coveredTiles = new ArrayList<>(coveredTiles);
        this.uncoveredTiles = new ArrayList<>();
    }
}
/*
    MANCANO I METODI DA FARE
 */