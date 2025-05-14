package it.polimi.ingsw.model.components;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Giosia Pacilli
 */

public class EngineTest {
    Engine engine;

    @BeforeEach
    public void setUp(){
        engine = new Engine(new Side(), new Side(), new Side(), new Side(), false);
    }
/*
    @Test
    public void testGetSetEngine(){
        engine.setIsDouble(true);
        assertTrue(engine.IsDouble());
        engine.activate();
        assertTrue(engine.isActive());
        engine.deactivate();
        assertFalse(engine.isActive());
    }
*/
    @Test
    public void testCalculateBattery() {
        engine.activate();
        engine.setIsDouble(true);
        assertEquals(2, engine.calculatePower());
        engine.deactivate();
        assertEquals(1, engine.calculatePower());
        engine.activate();
        engine.setIsDouble(false);
        assertEquals(1, engine.calculatePower());
    }

}
