package it.polimi.ingsw.model.components;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import it.polimi.ingsw.exceptions.EmptyComponentPoolException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.model.DtoTransformingCloneable;
import it.polimi.ingsw.model.Player.RocketColor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * JAVADOC CHECKED(temp note)
 * ComponentPool class. An instance of this class represents the pool of ShipComponents that are available during the assembly phase to build the ships.
 * The ShipComponents, also called tiles, are initially "covered" and become "uncovered" when the players do not use them and instead return them to the pool.
 *
 * @author Giosia Pacilli
 */
public class ComponentPool implements Serializable, DtoTransformingCloneable {

    //Used to build ships faster
    private final boolean CUSTOM_MODE = false;

    private static final Logger logger = LogManager.getLogger(ComponentPool.class);
    private static HashMap<String, ShipComponent> allTilesMap = new HashMap<>();
    private ArrayList<ShipComponent> coveredTiles;
    private ArrayList<ShipComponent> uncoveredTiles;
    private HashMap<String, ShipComponent> uncoveredTilesMap = new HashMap<>();
    private ArrayList<ShipComponent> allTiles;
    private transient ArrayList<ShipComponent> starterCabins;

    /**
     * Class constructor.
     */
    public ComponentPool(ArrayList<ShipComponent> coveredTiles, ArrayList<ShipComponent> uncoveredTiles) {
        //TODO remove this comment
        //this.uncoveredTiles = uncoveredTiles;

        if (CUSTOM_MODE) {
            logger.warn("-----------CUSTOM MODE ENABLED---------------");
            logger.warn("The following components will be added to the pool of uncovered tiles:");
            logger.warn("If you are not debugging disable this in the ComponentPool class");
        }

        createComponents();
    }

    public ComponentPool() {
    }

    public static ShipComponent getTileFromAllTiles(String id) {
        ShipComponent component = allTilesMap.get(id);
        if (component != null) return component;
        else throw new RuntimeException("There are not enough covered tiles to uncover");
    }

    @Override
    public ComponentPool clone() {
        try {
            ComponentPool clone = (ComponentPool) super.clone();
            if (this.coveredTiles != null)
                clone.coveredTiles = coveredTiles.stream().map(ShipComponent::clone).collect(Collectors.toCollection(ArrayList::new));
            //TODO remove this comment
            /*
            if (this.uncoveredTiles != null)
                clone.uncoveredTiles = uncoveredTiles.stream().map(ShipComponent::clone).collect(Collectors.toCollection(ArrayList::new));

             */
            if (this.uncoveredTilesMap != null)
                clone.uncoveredTilesMap = new HashMap<>(uncoveredTilesMap.values().stream().map(ShipComponent::clone).collect(Collectors.toMap(ShipComponent::getId, c -> c)));
            if (this.allTiles != null)
                clone.allTiles = allTiles.stream().map(ShipComponent::clone).collect(Collectors.toCollection(ArrayList::new));
            return clone;
        } catch (CloneNotSupportedException e) {
            logger.error("Clone not supported", e);
            throw new RuntimeException();
        }
    }

    /**
     * Instantiates all the starting ShipComponents and places them in the pool of covered tiles.
     *
     * @author Alessandro Palliccia
     */
    private void createComponents() {

        //Add the path to the index
        ArrayList<ShipComponent> tmp = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();

        //Registers java8 module
        mapper.registerModule(new Jdk8Module());

        try (InputStream indexReader = getClass().getClassLoader().getResourceAsStream("components/index.txt");
             BufferedReader indexBufferedReader = new BufferedReader(new InputStreamReader(indexReader))
        ) {
            String fileName = indexBufferedReader.readLine();
            while (fileName != null) {

                try (
                        InputStream fileReader = getClass().getClassLoader().getResourceAsStream("components/" + fileName);
                        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(fileReader))
                ) {
                    tmp.addAll(mapper.readValue(bufferedReader, new TypeReference<ArrayList<ShipComponent>>() {
                    }));
                }

                fileName = indexBufferedReader.readLine();
            }

        } catch (Exception e) {
            logger.error(e);
            throw new RuntimeException(e);
        }
        if (!CUSTOM_MODE) {
            coveredTiles = tmp;
            coveredTiles.forEach(c -> allTilesMap.put(c.getId(), c));
        }
        else{
            coveredTiles = new ArrayList<>();
            tmp.forEach(c -> uncoveredTilesMap.put(c.getId(), c));
            tmp.forEach(c-> allTilesMap.put(c.getId(), c));
        }

        //Creates starting cabins loading them form resources
        try (InputStream reader = getClass().getClassLoader().getResourceAsStream("components/startingcabin.json");
             BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(reader))
        ) {
            starterCabins = mapper.readValue(bufferedReader, new TypeReference<ArrayList<ShipComponent>>() {
            });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }


    }

    /**
     * Gives access to a copy of the ArrayList of ShipComponents currently covered in the ComponentPool.
     *
     * @return an ArrayList of ShipComponents representing the currently covered tiles
     */
    public ArrayList<ShipComponent> getCoveredTiles() {
        return coveredTiles;
    }

    public void setCoveredTiles(ArrayList<ShipComponent> coveredTiles) {
        this.coveredTiles = coveredTiles;
    }

    /**
     * Uncovers a randomly selected component from the pool of covered tiles.
     *
     * @return the {@link ShipComponent} that was removed from the pool of covered tiles
     * @throws EmptyComponentPoolException if there are no components available in the covered tiles pool
     */
    public ShipComponent uncoverCoveredComponent() throws EmptyComponentPoolException { // meglio lanciare un'eccezione se il componente non c'é
        if (coveredTiles.isEmpty()) {
            throw new EmptyComponentPoolException();
        }
        ShipComponent component = coveredTiles.get(new Random().nextInt(coveredTiles.size()));
        coveredTiles.remove(component);
        return component;
    }

    /**
     * Removes a specific component from the pool of covered tiles if it exists in the pool.
     * This should be only used by the client to update his local model.
     *
     * @param component the shipComponent to be removed from the covered tiles pool
     */
    public void removeCoveredComponent(ShipComponent component) throws NoSuchElementException {
        if (coveredTiles.contains(component)) {
            coveredTiles.remove(component);
        } else {
            throw new NoSuchElementException();
        }
    }

    /**
     * Gives access to a copy of the ArrayList of ShipComponents currently uncovered in the ComponentPool.
     *
     * @return an ArrayList of ShipComponents representing the currently uncovered tiles
     * @author Alessandro Palliccia
     */
    public ArrayList<ShipComponent> getUncoveredTiles() {
        //TODO remove this comment
        //return uncoveredTiles;
        return new ArrayList<>(uncoveredTilesMap.values());
    }

    /**
     * Adds a specific ShipComponent to the pool of uncovered tiles.
     *
     * @param tile the {@link ShipComponent} to be added to the uncovered tiles pool
     */
    public void addUncoveredTile(ShipComponent tile) {
        //TODO remove this comment
        //uncoveredTiles.add(tile);
        uncoveredTilesMap.put(tile.getId(), tile);
    }

    /**
     * Removes a specific ShipComponent from the pool of uncovered tiles.
     *
     * @param id the id in the pool of uncovered tiles of the ShipComponent to be removed
     * @throws InvalidIndexException if the id is invalid
     */
    public ShipComponent removeUncoveredComponent(int id) throws InvalidIndexException {
        //TODO remove this comment
        /*
        for (ShipComponent component : uncoveredTiles) {
            if (Integer.parseInt(component.getId()) == id) {
                uncoveredTiles.remove(component);
                return component;
            }
        }
        */
        ShipComponent component = uncoveredTilesMap.remove(String.valueOf(id));
        if (component != null) return component;
        else throw new InvalidIndexException("There are not enough covered tiles to uncover");
    }

    /**
     * Removes a specific component from the pool of uncovered tiles if it exists in the pool.
     * This should be only used by the client to update his local model.
     *
     * @param component the shipComponent to be removed from the uncovered tiles pool
     */
    public void removeUncoveredComponent(ShipComponent component) throws NoSuchElementException {
        //TODO remove this comment
        /*
        if (uncoveredTiles.contains(component)) {
            uncoveredTiles.remove(component);
        } else {
            throw new NoSuchElementException();
        }

         */

        if (uncoveredTilesMap.containsKey(component.getId())) {
            uncoveredTilesMap.remove(component.getId());
        } else {
            throw new NoSuchElementException();
        }
    }

    /**
     * Removes and retrieves a starter cabin of the specified color from the list of starter cabins.
     *
     * @param color The {@link RocketColor} of the starter cabin to retrieve.
     * @return The {@link ShipComponent} representing the starter cabin of the specified color.
     * @throws RuntimeException if a cabin of the specified color is not found.
     */
    public ShipComponent removeAndGetStarterCabin(RocketColor color) {
        for (ShipComponent component : starterCabins) {
            Cabin cabin = (Cabin) component;
            if (cabin.getStarterColor().equals(color)) {
                starterCabins.remove(component);
                return cabin;
            }
        }
        throw new RuntimeException("Cabin not found");
    }

    /**
     * Checks whether the custom mode is enabled for the ComponentPool.
     *
     * @return true if the custom mode is enabled, false otherwise.
     */
    public boolean isCustomModeEnabled(){
        return CUSTOM_MODE;
    }

}