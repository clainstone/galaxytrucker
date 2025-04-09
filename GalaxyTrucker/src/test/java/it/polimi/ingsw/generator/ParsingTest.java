package it.polimi.ingsw.generator;

import org.junit.Test;

public class ParsingTest {


    @Test
    public void parserTest() throws Exception {
        String string = new String("ciao");
        Integer intero;

        try {
            intero = Integer.parseInt(string);
        } catch (NumberFormatException e) {
            throw new Exception("Not a number"); //testing if parseInt can throw exceptions
        }
        System.out.println(intero);
    }
}
