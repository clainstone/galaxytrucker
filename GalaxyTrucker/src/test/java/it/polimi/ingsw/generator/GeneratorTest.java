package it.polimi.ingsw.generator;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.model.card.Card;
import it.polimi.ingsw.model.card.SlaversCard;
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
                FileReader reader = new FileReader("src/main/resources/cards/slaversCards.json");
                BufferedReader bufferedReader = new BufferedReader(reader);
        ) {
                ArrayList<SlaversCard> cars = mapper.readValue(bufferedReader, new TypeReference<ArrayList<SlaversCard>>() {
            });
                System.out.println(cars.get(0).getLostCrewMembers().get());
            ArrayList<Card> tiles = new ArrayList<>(cars);
            //System.out.println(tiles.get(0).getWest().getType());

        }
        catch(JsonMappingException e){
            System.out.println("hai sbagliato ad inserire l'input");
        }
        catch (Exception e){
            e.printStackTrace();
    }
    }
}
