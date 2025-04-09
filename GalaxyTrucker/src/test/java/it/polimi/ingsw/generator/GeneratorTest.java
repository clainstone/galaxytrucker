package it.polimi.ingsw.generator;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import it.polimi.ingsw.model.card.Card;
import it.polimi.ingsw.model.card.SlaversCard;
import it.polimi.ingsw.model.components.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;

public class GeneratorTest {

    @Test
    public void CardGeneratorNoSubType(){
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
            System.out.println(e.getMessage());

            //Cannot deserialize value of type `it.polimi.ingsw.model.card.CardLevel` from String "8": not one of the values accepted for Enum class: [TWO, ONE, THREE]
        }
        catch (Exception e){
            e.printStackTrace();
    }
    }
    @Test
    public void CardGeneratorSubType(){
        /*PolymorphicTypeValidator ptv = BasicPolymorphicTypeValidator.builder()
                .allowIfSubType("com.baeldung.jackson.inheritance")
                .allowIfSubType("java.util.ArrayList")
                .build();*/
        ObjectMapper mapper = new ObjectMapper();
        /*mapper.activateDefaultTyping(ptv, ObjectMapper.DefaultTyping.NON_FINAL);*/

        try(
                FileReader reader = new FileReader("src/main/resources/cards/abandonedShipCards.json");
                BufferedReader bufferedReader = new BufferedReader(reader);
        ) {
            ArrayList<Card> cards = mapper.readValue(bufferedReader, new TypeReference<ArrayList<Card>>(){});
            String s = new String();
            s = mapper.registerModule(new Jdk8Module()).writeValueAsString(cards);
            System.out.println(s);



        }

        catch (Exception e){
            e.printStackTrace();
        }
    }
@Test
    public void ComponentGeneratorSubType(){
        ObjectMapper mapper = new ObjectMapper();
        try(
                FileReader reader = new FileReader("src/main/resources/components/structuralmodules.json");
                BufferedReader bufferedReader = new BufferedReader(reader);
        ) {
            ArrayList<ShipComponent> cards = mapper.readValue(bufferedReader, new TypeReference<ArrayList<ShipComponent>>(){});



            String s = new String();
            s = mapper.registerModule(new Jdk8Module()).writeValueAsString(cards);
            System.out.println(s);



        }

        catch (Exception e){
            e.printStackTrace();
        }
    }
}

