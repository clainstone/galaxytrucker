package it.polimi.ingsw.model.components;

import it.polimi.ingsw.client.tui.PrintVisitor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * @author Giosia Pacilli
 */


public class StructuralModuleTest {
    StructuralModule structuralModule;

    @BeforeEach
    void setUp() {
        structuralModule = new StructuralModule();
    }

    /**
     * Test getName().
     */
    @Test
    void getName() {
        structuralModule.setName("test");
        assertEquals("test", structuralModule.getName());
    }

    /**
     * Test that accept(PrintVisitor) calls visit(this).
     */
    @Test
    void testAcceptPrintVisitor() {
        PrintVisitor visitor = mock(PrintVisitor.class);
        structuralModule.accept(visitor);
        verify(visitor).visit(structuralModule);
    }
}
