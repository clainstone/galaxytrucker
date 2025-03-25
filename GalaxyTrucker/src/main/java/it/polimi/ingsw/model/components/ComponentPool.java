package it.polimi.ingsw.model.components;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


/**
 * Manage the pool of the available ship component during the assembly phase.
 * Component are initially "covered" and "uncovered" when selected.
 * @author Giosia Pacilli
 */

public class ComponentPool {
    private final ArrayList<ShipComponent> coveredTiles;
    private final ArrayList<ShipComponent> uncoveredTiles;

    /**
     * Constructor of a ComponentPool with initial covered components.
     * Initially the covered components are shuffled to ensure randomness.
     * @param coveredTiles initial components covered
     */
    public ComponentPool(ArrayList<ShipComponent> coveredTiles) {
        this.coveredTiles = new ArrayList<>(coveredTiles);
        this.uncoveredTiles = new ArrayList<>();
        Collections.shuffle(this.coveredTiles);
    }

    /**
     * Get a random Component from the uncoveredTile.
     * @return the reveled component or {@code null} if the coveredTiles is empty
     */

    public ShipComponent uncoveredTile() {
        if (coveredTiles.isEmpty()) {
            return null;
        }
        ShipComponent randomComponent = coveredTiles.remove(0);
        uncoveredTiles.add(randomComponent);
        return randomComponent;
    }

    /**
     * Internal auxiliary method to remove a component caught from the UncoveredTiles.
     * @param index the position in the coveredTiles.
     */
    private void removeCoveredTiles(int index) {
        if (index >= 0 && index < coveredTiles.size()) {
            coveredTiles.remove(index);
        }
    }

    /**
     * Non coerente:
     * Quando si utilizza un componente ci sono tre alternative:
     * Si posiziona nella griglia
     * Si lascia nella griglia dei prenotati
     * Si rimette nella component pool scoperta
     *
     */
    public void addUncoveredTile(ShipComponent tile) {
        uncoveredTiles.add(tile);
    }

    /**
     * Gets an UnCovered component from the UnCoveredPool
     * @param index the index of the component
     * @return the component or null if the componentPool is empty
     */
    public ShipComponent getUncoveredTile(int index) {
        if (index >= 0 && index < uncoveredTiles.size()) {
            return uncoveredTiles.get(index);
        }
        return null;
    }
}