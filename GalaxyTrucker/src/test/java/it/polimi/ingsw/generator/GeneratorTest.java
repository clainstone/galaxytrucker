package it.polimi.ingsw.generator;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.model.components.*;
import org.junit.Test;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;

public class GeneratorTest {

    @Test
    public void start(){
        /*PolymorphicTypeValidator ptv = BasicPolymorphicTypeValidator.builder()
                .allowIfSubType("com.baeldung.jackson.inheritance")
                .allowIfSubType("java.util.ArrayList")
                .build();*/
        ObjectMapper mapper = new ObjectMapper();
        /*mapper.activateDefaultTyping(ptv, ObjectMapper.DefaultTyping.NON_FINAL);*/

        try(
                FileReader reader = new FileReader("src/main/resources/components/shields.json");
                BufferedReader bufferedReader = new BufferedReader(reader);
        ) {
                ArrayList<Shield> cars = mapper.readValue(bufferedReader, new TypeReference<ArrayList<Shield>>() {
            });
            ArrayList<ShipComponent> tiles = new ArrayList<>(cars);
            //System.out.println(tiles.get(0).getWest().getType());

        }
        catch (Exception e){
            e.printStackTrace();
    }
    }
}
