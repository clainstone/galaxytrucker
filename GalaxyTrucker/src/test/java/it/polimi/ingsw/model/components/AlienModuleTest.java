package it.polimi.ingsw.model.components;

import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.model.Crew.AlienColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;


public class AlienModuleTest {
    AlienModule alienModule;

    @BeforeEach
    void setUp() {
        alienModule = new AlienModule(new Side(), new Side(), new Side(), new Side(), AlienColor.BROWN);
    }

    /**
     * Test setter and getter.
     */
    @Test
    void testColor() {
        assertEquals(AlienColor.BROWN, alienModule.getColor());
        alienModule.setColor(AlienColor.PURPLE);
        assertEquals(AlienColor.PURPLE, alienModule.getColor());
    }

    /**
     * Test clone.
     */
    @Test
    void testClone() {
        alienModule.setColor(AlienColor.BROWN);
        AlienModule copy = alienModule.clone();
        assertNotSame(alienModule, copy);
        assertEquals(alienModule.getColor(), copy.getColor());
    }

    /**
     * Test that accept(PrintVisitor) calls visit(this).
     */
    @Test
    void testAcceptPrintVisitor() {
        PrintVisitor visitor = mock(PrintVisitor.class);
        alienModule.accept(visitor);
        verify(visitor).visit(alienModule);
    }
}
