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
        engine = new Engine(
                    new Side(),
                    new Side(),
                    new Side(),
                    new Side(),
                    false);
    }

    @Test
    public void activateDeactivateTest() {
        engine.activate();
        assertTrue(engine.getIsActive());
        engine.deactivate();
        assertFalse(engine.getIsActive());
    }

    @Test
    public void setIsDoubleTest() {
        engine.setIsDouble(true);
        assertTrue(engine.getIsDouble());
        engine.setIsDouble(false);
        assertFalse(engine.getIsDouble());
    }

    @Test
    public void calculatePowerTest() {
        engine.activate();
        engine.setIsDouble(true);
        assertEquals(2, engine.calculatePower());

        engine.deactivate();
        engine.setIsDouble(true);
        assertEquals(1, engine.calculatePower());

        engine.activate();
        engine.setIsDouble(false);
        assertEquals(1, engine.calculatePower());

        engine.deactivate();
        engine.setIsDouble(false);
        assertEquals(1, engine.calculatePower());
    }
}
