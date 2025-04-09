package it.polimi.ingsw.model.components;

import it.polimi.ingsw.exceptions.EmptyComponentPoolException;
import it.polimi.ingsw.exceptions.IncorrectIndexException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;


/**
 * Manage the pool of the available ship component during the assembly phase.
 * Component are initially "covered" and "uncovered" when selected.
 * @author Giosia Pacilli
 */

public class ComponentPool {
    private ArrayList<ShipComponent> coveredTiles;
    private ArrayList<ShipComponent> uncoveredTiles;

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
     * Uncovers a randomly selected component from the pool of covered tiles and moves it
     * to the pool of uncovered tiles.
     * @return the uncovered {@link ShipComponent} that was moved from the covered pool
     *         to the uncovered pool.
     * @throws EmptyComponentPoolException if there are no components available in
     *         the covered tiles pool.
     */
    public ShipComponent uncoverCoveredComponent() throws EmptyComponentPoolException{ // meglio lanciare un'eccezione se il componente non c'é
        if (coveredTiles.isEmpty()) {
            throw new EmptyComponentPoolException("There are not enough covered tiles to uncover");
        }
        Random rand = new Random();
        return coveredTiles.get(rand.nextInt(coveredTiles.size())); //quando si estrae dalle tessere coperte, la tessera estratta non va subito in quelle scoperte
    }

    /**
     * Internal auxiliary method to remove a component caught from the UncoveredTiles.
     * @param index the position in the coveredTiles.
     */
    //si puó mettere un'eccezione che rende il tutto piú semplice
    //rimuove la tessera e poi che ci fa???
    public ShipComponent removeUncoveredComponent(int index) throws IncorrectIndexException {
        if(index >= coveredTiles.size()) {
            throw new IncorrectIndexException("Incorrect index : there is no such number of uncovered tiles");
        }
        return coveredTiles.remove(index);
    }

    /**
     * Non coerente:
     * Quando si utilizza un componente ci sono tre alternative:
     * Si posiziona nella griglia
     * Si lascia nella griglia dei prenotati
     * Si rimette nella component pool scoperta
     *
     */
   // public void addUncoveredTile(ShipComponent tile) {
      //  uncoveredTiles.add(tile);
    //}


    /**
     * This method is used by Jackson framework to reconstruct this class in the view
     * @param coveredTiles parameter to be set
     */
    public void setCoveredTiles(ArrayList<ShipComponent> coveredTiles) {
        this.coveredTiles = coveredTiles;
    }


    /**
     * This method is used by Jackson framework to deserialize the state message used to display the view
     * @param uncoveredTiles parameter to be set
     */
    public void setUncoveredTiles(ArrayList<ShipComponent> uncoveredTiles) {
        this.uncoveredTiles = uncoveredTiles;
    }

    /**
     * This method is used by Jackson framework to deserialize the state message used to display the view
     * @param uncoveredComponent the {@link ShipComponent} to be added to the uncovered tiles pool
     */
    public void putUncoveredComponent(ShipComponent uncoveredComponent) {
        uncoveredTiles.add(uncoveredComponent);
    }


    /**
     * Retrieves the list of ship components currently covered in the tile pool.
     * Used by Jackson framework to serialize into a json
     * @return an  ArrayList  ShipComponent objects representing the covered tiles.
     */
    public ArrayList<ShipComponent> getCoveredTiles() {
        try {
            return new ArrayList<>(coveredTiles);
        } catch (NullPointerException e) {
            return null;
        }
    }


    /**
     * Retrieves the list of ship components that have been uncovered from the pool.
     * Used by Jackson framework to serialize into a json
     * @return an ArrayList of {@link ShipComponent} objects representing the currently uncovered tiles.
     */
    public ArrayList<ShipComponent> getUncoveredTiles() {
        try {
            return new ArrayList<>(uncoveredTiles);
        } catch (NullPointerException e) {
            return null;
        }
    }




}