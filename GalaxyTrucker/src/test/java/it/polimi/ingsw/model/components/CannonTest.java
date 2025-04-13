package it.polimi.ingsw.model.components;

import org.junit.Assert;
import org.junit.Test;
import org.junit.jupiter.api.BeforeEach;

import static it.polimi.ingsw.model.components.SideType.CANNON_HEAD;

//PIETRO
public class CannonTest {
    private Cannon cannon;
    @BeforeEach
    public void setUp() {
        Cannon cannon = new Cannon(new Side(CANNON_HEAD), new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SMOOTH), new Side(SideType.SMOOTH), false);
    }

    @Test
    public void testCalculateFirepower() {
        Cannon cannon = new Cannon(new Side(CANNON_HEAD), new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SMOOTH), new Side(SideType.SMOOTH), false);
        float ExpectedValue = 1.0f;
        float actualValue = cannon.calculateFirepower();
        Assert.assertEquals(ExpectedValue, actualValue, 0.0f);
        cannon.deactivate();
        Assert.assertEquals(0, cannon.calculateFirepower(), 0.0f);
    }

    @Test
    public void testsetIsDouble() {
        Cannon cannon = new Cannon(new Side(CANNON_HEAD), new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SMOOTH), new Side(SideType.SMOOTH), true);
        Boolean isDouble = cannon.isDouble();
        Assert.assertEquals(true, isDouble);

    }

}
