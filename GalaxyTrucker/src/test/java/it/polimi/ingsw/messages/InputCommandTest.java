package it.polimi.ingsw.messages;

import org.junit.Assert;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

public class InputCommandTest {
    private InputCommand testCommand;

    @BeforeEach
    public void setUp() {
        testCommand = new InputCommand();
    }

    @Test
    public void testsetAttributes() {
        String attributes = "CONN pietro";
        testCommand.setAttributes(attributes);
        ArrayList<String> attributesList = new ArrayList<>();
        attributesList.add("CONN");
        attributesList.add("pietro");
        Assert.assertEquals(attributesList, testCommand.getAttributesList());
        /*
        String attr = "";
        testCommand.setAttributes(attr);
        Assert.assertEquals(new ArrayList<>(), testCommand.getAttributesList());

         */

    }

}
