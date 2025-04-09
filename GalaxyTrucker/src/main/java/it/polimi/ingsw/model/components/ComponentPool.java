package it.polimi.ingsw.model.components;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.exceptions.EmptyComponentPoolException;
import it.polimi.ingsw.exceptions.IncorrectIndexException;
import it.polimi.ingsw.model.card.Card;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;


/**
 * Manage the pool of the available ship component during the assembly phase.
 * Component are initially "covered" and "uncovered" when selected.
 * @author Giosia Pacilli
 */

public class ComponentPool {
    private ArrayList<ShipComponent> coveredTiles;
    private ArrayList<ShipComponent> uncoveredTiles;


    /**
     * This constructor is used to create an instance of the model, in particular it allocates all components
     * @param coveredTiles
     * @param uncoveredTiles
     */
    public ComponentPool(ArrayList<ShipComponent> coveredTiles, ArrayList<ShipComponent> uncoveredTiles) {
        createComponents();
    }

    /**
     * Default constructor
     */
    public ComponentPool() {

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


    private void createComponents(){
        String stdPath = "src/main/resources/components";
        Set<String> fileSet = listFilesUsingJavaIO(stdPath);
        ArrayList<ShipComponent> tmp = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();
        for(String file : fileSet){
            try(
                    FileReader reader = new FileReader(stdPath + "/" + file);
                    BufferedReader bufferedReader = new BufferedReader(reader);
            ){
                tmp.addAll(mapper.readValue(bufferedReader, new TypeReference<ArrayList<ShipComponent>>(){}));
            }
            catch (Exception e){
                e.printStackTrace();
            }
        }
        coveredTiles = new ArrayList<>(tmp);
    }

    public Set<String> listFilesUsingJavaIO(String dir) {
        return Stream.of(Objects.requireNonNull(new File(dir).listFiles()))
                .filter(file -> !file.isDirectory())
                .map(File::getName)
                .collect(Collectors.toSet());
    }




}