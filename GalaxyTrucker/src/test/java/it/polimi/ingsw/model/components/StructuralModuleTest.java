package it.polimi.ingsw.model.components;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
/**
 * @author Giosia Pacilli
 */


public class StructuralModuleTest {
    StructuralModule structuralModule;

    @BeforeEach
    void setUp() {
        structuralModule = new StructuralModule();
    }

    @Test
    void getName() {
        structuralModule.setName("test");
        assertEquals("test", structuralModule.getName());
    }
}
