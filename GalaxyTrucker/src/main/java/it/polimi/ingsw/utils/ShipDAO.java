package it.polimi.ingsw.utils;


import it.polimi.ingsw.exceptions.NotFoundException;
import it.polimi.ingsw.model.Ship.Ship;


import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Utility class used to load ship configuration saved in resources
 */
public class ShipDAO {

    private static ShipDAO instance = new ShipDAO();
    private final String projectPath = "/saveddemoship/";


    private ShipDAO() {
        //createDirectoryIfNotExists();
    }

    public static ShipDAO getInstance() {
        if (instance == null) {
            return new ShipDAO();
        }
        return instance;
    }

    private void createDirectoryIfNotExists() {
        try {
            Path path = Paths.get(projectPath);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
        } catch (IOException e) {
            throw new RuntimeException("Cannot create directory", e);
        }
    }


    /**
     * Loads a ship object from a file.
     *
     * @param fileName the name of the file containing the serialized ship object
     * @return the deserialized Ship object
     * @throws RuntimeException if the file is not found or cannot be read
     */
    public Ship loadShip(String fileName) throws NotFoundException {
        try(
                InputStream fileInputStream = getClass().getResourceAsStream(projectPath + sanitizeFileName(fileName));
                ObjectInputStream in = new ObjectInputStream(fileInputStream);
                ){
            Ship redObject = (Ship) in.readObject();
            redObject.toEntity();
            return redObject;
        }
        catch (Exception e) {
            throw new NotFoundException("FIle not found");
        }
    }

    /**
     * Saves a Ship object to a file.
     * @param fileName the name of the file where the Ship object will be saved
     * @param ship the Ship object to be serialized and saved
     * @throws RuntimeException if an error occurs during the saving process
     */
    public void saveShip(String fileName, Ship ship) {
        String sanitizedFileName = sanitizeFileName(fileName);
        try (
                FileOutputStream fileOutputStream = new FileOutputStream(projectPath + sanitizedFileName);
                ObjectOutputStream out = new ObjectOutputStream(fileOutputStream);
        ) {
            out.writeObject(ship.clone());

        } catch (Exception e) {
            throw new RuntimeException(fileName,e);
        }
    }

    private String sanitizeFileName(String fileName) {
        return fileName.replaceAll("[^a-zA-Z0-9]", "_");
    }


}
