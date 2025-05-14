package it.polimi.ingsw.model.components;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.exceptions.EmptyComponentPoolException;
import it.polimi.ingsw.exceptions.NotFoundException;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * JAVADOC CHECKED(temp note)
 * ComponentPool class. An instance of this class represents the pool of ShipComponents that are available during the assembly phase to build the ships.
 * The ShipComponents, also called tiles, are initially "covered" and become "uncovered" when the players do not use them and instead return them to the pool.
 *
 * @author Giosia Pacilli
 */
public class ComponentPool implements Serializable {
    private ArrayList<ShipComponent> coveredTiles;
    private ArrayList<ShipComponent> uncoveredTiles;


    /**
     * Class constructor.
     */
    public ComponentPool(ArrayList<ShipComponent> coveredTiles, ArrayList<ShipComponent> uncoveredTiles) {
        this.coveredTiles = coveredTiles;
        this.uncoveredTiles = uncoveredTiles;
        createComponents();
    }

    public ComponentPool() {
        coveredTiles = new ArrayList<>();
        uncoveredTiles = new ArrayList<>();
        createComponents();
    }

    /**
     * Gives access to a copy of the ArrayList of ShipComponents currently covered in the ComponentPool.
     *
     * @return an ArrayList of ShipComponents representing the currently covered tiles
     */
    public synchronized ArrayList<ShipComponent> getCoveredTiles() {
        return coveredTiles;
    }

    /**
     * This method is used by Jackson framework to reconstruct this class in the view
     *
     * @param coveredTiles parameter to be set
     * @author Alessandro Palliccia
     */
    public synchronized void setCoveredTiles(ArrayList<ShipComponent> coveredTiles) {
        this.coveredTiles = coveredTiles;
    }

    /**
     * Gives access to a copy of the ArrayList of ShipComponents currently uncovered in the ComponentPool.
     *
     * @return an ArrayList of ShipComponents representing the currently uncovered tiles
     * @author Alessandro Palliccia
     */
    public synchronized ArrayList<ShipComponent> getUncoveredTiles() {
        return uncoveredTiles;
    }

    /**
     * This method is used by Jackson framework to deserialize the state message used to display the view
     *
     * @param uncoveredTiles parameter to be set
     * @author Alessandro Palliccia
     */
    public synchronized void setUncoveredTiles(ArrayList<ShipComponent> uncoveredTiles) {
        this.uncoveredTiles = uncoveredTiles;
    }

    /**
     * Adds a specific ShipComponent to the pool of uncovered tiles.
     *
     * @param tile the {@link ShipComponent} to be added to the uncovered tiles pool
     */
    public synchronized void addUncoveredTile(ShipComponent tile) {
        uncoveredTiles.add(tile);
    }

    /**
     * Uncovers a randomly selected component from the pool of covered tiles.
     *
     * @return the {@link ShipComponent} that was removed from the pool of covered tiles
     * @throws EmptyComponentPoolException if there are no components available in the covered tiles pool
     */
    public synchronized ShipComponent uncoverCoveredComponent() throws EmptyComponentPoolException { // meglio lanciare un'eccezione se il componente non c'é
        if (coveredTiles.isEmpty()) {
            throw new EmptyComponentPoolException();
        }
        ShipComponent component = coveredTiles.get(new Random().nextInt(coveredTiles.size()));
        coveredTiles.remove(component);
        uncoveredTiles.add(component);
        return component;
    }

    /**
     * Removes a specific ShipComponent from the pool of uncovered tiles.
     *
     * @param index the position in the pool of uncovered tiles of the ShipComponent to be removed
     * @throws IndexOutOfBoundsException if the index position given is bigger than the number of tiles present in the pool of uncovered tiles
     */
    public synchronized ShipComponent removeUncoveredComponent(int index) throws IndexOutOfBoundsException {
        for (ShipComponent component : uncoveredTiles) {
            if (Integer.parseInt(component.getId()) == index) {
                uncoveredTiles.remove(component);
                return component;
            }
        }
        throw new IndexOutOfBoundsException("There are not enough covered tiles to uncover");
    }

    /**
     * Removes a specific component from the pool of uncovered tiles if it exists in the pool.
     * This should be only used by the client to update his local model.
     * @param component the shipComponent to be removed from the uncovered tiles pool
     */
    public synchronized void removeUncoveredComponent(ShipComponent component)throws NoSuchElementException {
        if(uncoveredTiles.contains(component)) {
            uncoveredTiles.remove(component);
        }
        else{
            throw new NoSuchElementException();
        }
    }

    /**
     * Removes a specific component from the pool of covered tiles if it exists in the pool.
     * This should be only used by the client to update his local model.
     * @param component the shipComponent to be removed from the covered tiles pool
     */
    public synchronized void removeCoveredComponent(ShipComponent component)  throws NoSuchElementException {
        if(coveredTiles.contains(component)) {
            coveredTiles.remove(component);
        }
        else{
            throw new NoSuchElementException();
        }
    }

    /**
     * Instantiates all the starting ShipComponents and places them in the pool of covered tiles.
     *
     * @author Alessandro Palliccia
     */
    public void createComponents() {
        String stdPath = "src/main/resources/components";
        Set<String> fileSet = listFilesUsingJavaIO(stdPath);
        ArrayList<ShipComponent> tmp = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();
        for (String file : fileSet) {
            try (
                    FileReader reader = new FileReader(stdPath + "/" + file);
                    BufferedReader bufferedReader = new BufferedReader(reader);
            ) {
                tmp.addAll(mapper.readValue(bufferedReader, new TypeReference<ArrayList<ShipComponent>>() {
                }));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        coveredTiles = new ArrayList<>(tmp);
    }

    /**
     * Turns a directory in a Set of Strings of the names of the files in such directory.
     * In doing so, it filters out the eventual other directory present inside the one being turned into a collection.
     *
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