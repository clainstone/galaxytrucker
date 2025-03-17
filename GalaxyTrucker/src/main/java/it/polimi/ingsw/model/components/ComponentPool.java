package it.polimi.ingsw.model.components;

import java.util.ArrayList;

public class ComponentPool {
    private ArrayList<ShipComponent> coveredTiles;
    private ArrayList<ShipComponent> uncoveredTiles;

    public ComponentPool(ArrayList<ShipComponent> coveredTiles) {
        this.coveredTiles = new ArrayList<>(coveredTiles);
        this.uncoveredTiles = new ArrayList<>();
    }
}

/*
 * ANCORA DA REVISIONARE
 */
