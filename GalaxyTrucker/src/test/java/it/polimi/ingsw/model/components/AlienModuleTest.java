package it.polimi.ingsw.model.components;


import it.polimi.ingsw.model.Crew.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


public class AlienModuleTest {
    AlienModule alienModule;
    @BeforeEach
    public void setUp() {
        alienModule = new AlienModule(
                new Side(),
                new Side(),
                new Side(),
                new Side(),
                AlienColor.BROWN);
    }

    @Test
    public void testColor() {
        assertEquals(AlienColor.BROWN, alienModule.getColor());
        alienModule.setColor(AlienColor.PURPLE);
        assertEquals(AlienColor.PURPLE, alienModule.getColor());
    }

}
