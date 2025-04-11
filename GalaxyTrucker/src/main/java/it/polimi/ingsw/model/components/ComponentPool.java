package it.polimi.ingsw.model.components;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.exceptions.EmptyComponentPoolException;
import it.polimi.ingsw.exceptions.IncorrectIndexException;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * JAVADOC CHECKED(temp note)
 * ComponentPool class. An instance of this class represents the pool of ShipComponents that are available during the assembly phase to build the ships.
 * The ShipComponents, also called tiles, are initially "covered" and become "uncovered" when the players do not use them and instead return them to the pool.
 * @author Giosia Pacilli
 */
public class ComponentPool {
    private ArrayList<ShipComponent> coveredTiles;
    private ArrayList<ShipComponent> uncoveredTiles;


    /**
     * Class constructor.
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
     * Uncovers a randomly selected component from the pool of covered tiles.
     * @return the {@link ShipComponent} that was removed from the pool of covered tiles
     * @throws EmptyComponentPoolException if there are no components available in the covered tiles pool
     */
    public ShipComponent uncoverCoveredComponent() throws EmptyComponentPoolException{ // meglio lanciare un'eccezione se il componente non c'é
        if (coveredTiles.isEmpty()) {
            throw new EmptyComponentPoolException("There are not enough covered tiles to uncover");
        }
        Random rand = new Random();
        return coveredTiles.get(rand.nextInt(coveredTiles.size())); //quando si estrae dalle tessere coperte, la tessera estratta non va subito in quelle scoperte
    }

    /**
     * Removes a specific ShipComponent from the pool of uncovered tiles.
     * @param index the position in the pool of uncovered tiles of the ShipComponent to be removed
     * @throws IncorrectIndexException if the index position given is bigger than the number of tiles present in the pool of uncovered tiles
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
     * Adds a specific ShipComponent to the pool of uncovered tiles.
     * @param tile the {@link ShipComponent} to be added to the uncovered tiles pool
     */
    public void addUncoveredTile(ShipComponent tile) {
        uncoveredTiles.add(tile);
    }

    /**
     * This method is used by Jackson framework to reconstruct this class in the view
     * @param coveredTiles parameter to be set
     * @author Alessandro Palliccia
     */
    public void setCoveredTiles(ArrayList<ShipComponent> coveredTiles) {
        this.coveredTiles = coveredTiles;
    }

    /**
     * This method is used by Jackson framework to deserialize the state message used to display the view
     * @param uncoveredTiles parameter to be set
     * @author Alessandro Palliccia
     */
    public void setUncoveredTiles(ArrayList<ShipComponent> uncoveredTiles) {
        this.uncoveredTiles = uncoveredTiles;
    }

    /**
     * Gives access to a copy of the ArrayList of ShipComponents currently covered in the ComponentPool.
     * @return an ArrayList of ShipComponents representing the currently covered tiles
     */
    public ArrayList<ShipComponent> getCoveredTiles() {
        try {
            return new ArrayList<>(coveredTiles);
        } catch (NullPointerException e) {
            return null;
        }
    }

    /**
     * Gives access to a copy of the ArrayList of ShipComponents currently uncovered in the ComponentPool.
     * @return an ArrayList of ShipComponents representing the currently uncovered tiles
     * @author Alessandro Palliccia
     */
    public ArrayList<ShipComponent> getUncoveredTiles() {
        try {
            return new ArrayList<>(uncoveredTiles);
        } catch (NullPointerException e) {
            return null;
        }
    }

    /**
     * Instantiates all the starting ShipComponents and places them in the pool of covered tiles.
     * @author Alessandro Palliccia
     */
    public void createComponents(){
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

    /**
     * Turns a directory in a Set of Strings of the names of the files in such directory.
     * In doing so, it filters out the eventual other directory present inside the one being turned into a collection.
     * @param dir the directory to be turned into a collection of the names of the files in it
     * @return the Set of Strings of the names of the files in the directory
     * @author Alessandro Palliccia
     */
    private Set<String> listFilesUsingJavaIO(String dir) {
        return Stream.of(Objects.requireNonNull(new File(dir).listFiles()))
                .filter(file -> !file.isDirectory())
                .map(File::getName)
                .collect(Collectors.toSet());
    }


}