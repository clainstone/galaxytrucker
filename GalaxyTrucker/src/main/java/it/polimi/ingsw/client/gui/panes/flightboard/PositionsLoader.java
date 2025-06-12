package it.polimi.ingsw.client.gui.panes.flightboard;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.client.LocalModel;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

public class PositionsLoader {
    private static PositionsLoader instance;
    private final String prefix = "/layout";
    private final String rocketPositionPanesLevelTwoPath = "/rocketpositionpanesleveltwo.json";
    private final String rocketPositionPanesTrial = "/rocketpositionpanestrial.json";
    private final HashMap<Integer, RocketPositionPanePosition> positionsLevelTwo;
    private final HashMap<Integer, RocketPositionPanePosition> positionsTrial;



    private PositionsLoader(){
        positionsLevelTwo = new HashMap<>();
        positionsTrial = new HashMap<>();
        loadPositions();
    }

    public static PositionsLoader getInstance(){
        if(instance == null)
            instance = new PositionsLoader();
        return instance;
    }

    private void loadPositions(){
        ArrayList<RocketPositionPanePosition> tmp = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();
        try(InputStream inputStream = Objects.requireNonNull(getClass().getResourceAsStream(prefix + rocketPositionPanesLevelTwoPath));
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))
        ){
            tmp.addAll(mapper.readValue(reader, new TypeReference<ArrayList<RocketPositionPanePosition>>() {
            }));
            for(RocketPositionPanePosition position : tmp){
                positionsLevelTwo.put(position.getOrdinal(), position);
            }
        }
        catch(Exception e){
            throw new RuntimeException(e);
        }
        mapper = new ObjectMapper();
        tmp = new ArrayList<>();
        try(InputStream inputStream = Objects.requireNonNull(getClass().getResourceAsStream(prefix + rocketPositionPanesTrial));
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))
        ){
            tmp.addAll(mapper.readValue(reader, new TypeReference<ArrayList<RocketPositionPanePosition>>() {
            }));
            for(RocketPositionPanePosition position : tmp){
                positionsTrial.put(position.getOrdinal(), position);
            }
        }
        catch(Exception e){
            throw new RuntimeException(e);
        }


    }


    public HashMap<Integer, RocketPositionPanePosition> getPositionsLevelTwo(){
        return positionsLevelTwo;
    }
    public HashMap<Integer, RocketPositionPanePosition> getPositionsTrial(){
        return positionsTrial;
    }


}
