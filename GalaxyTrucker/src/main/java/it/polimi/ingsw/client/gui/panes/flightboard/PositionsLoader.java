package it.polimi.ingsw.client.gui.panes.flightboard;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

public class PositionsLoader {
    private static PositionsLoader instance;
    private final HashMap<Integer, RocketPositionPanePosition> positionsLevelTwo;
    private final HashMap<Integer, RocketPositionPanePosition> positionsTrial;


/*================================CONSTRUCTORS AREA==================================*/
    private PositionsLoader() {
        positionsLevelTwo = new HashMap<>();
        positionsTrial = new HashMap<>();
        loadPositions();
    }

/*================================GETTERS AREA==================================*/
    public static PositionsLoader getInstance() {
        if (instance == null)
            instance = new PositionsLoader();
        return instance;
    }

    public HashMap<Integer, RocketPositionPanePosition> getPositionsLevelTwo() {
        return positionsLevelTwo;
    }

    public HashMap<Integer, RocketPositionPanePosition> getPositionsTrial() {
        return positionsTrial;
    }

    private void loadPositions() {
        ArrayList<RocketPositionPanePosition> tmp = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();
        try (InputStream inputStream = Objects.requireNonNull(getClass().getResourceAsStream("/layout/rocketpositionpanesleveltwo.json"));
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))
        ) {
            tmp.addAll(mapper.readValue(reader, new TypeReference<ArrayList<RocketPositionPanePosition>>() {
            }));
            for (RocketPositionPanePosition position : tmp) {
                positionsLevelTwo.put(position.getOrdinal(), position);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        mapper = new ObjectMapper();
        tmp = new ArrayList<>();
        try (InputStream inputStream = Objects.requireNonNull(getClass().getResourceAsStream("/layout/rocketpositionpanestrial.json"));
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))
        ) {
            tmp.addAll(mapper.readValue(reader, new TypeReference<ArrayList<RocketPositionPanePosition>>() {
            }));
            for (RocketPositionPanePosition position : tmp) {
                positionsTrial.put(position.getOrdinal(), position);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }


    }


}
