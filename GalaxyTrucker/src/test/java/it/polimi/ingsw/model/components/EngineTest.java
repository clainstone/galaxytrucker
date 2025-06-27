package it.polimi.ingsw.model.components;

import it.polimi.ingsw.client.tui.PrintVisitor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * @author Giosia Pacilli
 */

public class EngineTest {
    Engine engine;

    @BeforeEach
    void setUp() {
        engine = new Engine(new Side(), new Side(), new Side(), new Side(), false);
    }

    /**
     * Test that activate() and deactivate().
     */
    @Test
    void activateDeactivateTest() {
        engine.activate();
        assertTrue(engine.getIsActive());
        engine.deactivate();
        assertFalse(engine.getIsActive());
    }

    /**
     * Test set and get.
     */
    @Test
    void setIsDoubleTest() {
        engine.setIsDouble(true);
        assertTrue(engine.isDouble());
        engine.setIsDouble(false);
        assertFalse(engine.isDouble());
    }

    /**
     * Test calculatePowerTest().
     */
    @Test
    void calculatePowerTest() {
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

    /**
     * Test that accept(PrintVisitor) calls visit(this).
     */
    @Test
    void testAcceptPrintVisitor() {
        PrintVisitor visitor = mock(PrintVisitor.class);
        engine.accept(visitor);
        verify(visitor).visit(engine);
    }
}
