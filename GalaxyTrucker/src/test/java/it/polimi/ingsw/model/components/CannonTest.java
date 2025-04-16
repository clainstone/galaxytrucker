package it.polimi.ingsw.model.components;

import org.junit.Assert;
import org.junit.Test;
import org.junit.jupiter.api.BeforeEach;

import static it.polimi.ingsw.model.components.SideType.CANNON_HEAD;
import static it.polimi.ingsw.model.components.SideType.SINGLE_CONNECTOR;

//PIETRO
public class CannonTest {
    private Cannon cannon;
    @BeforeEach
    public void setUp() {
        Cannon cannon = new Cannon(new Side(CANNON_HEAD), new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SMOOTH), new Side(SideType.SMOOTH), false);
    }

    @Test
    public void testCalculateFirepower() {
        Cannon cannon = new Cannon(new Side(CANNON_HEAD), new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SMOOTH), new Side(SideType.SMOOTH), true);
        float ExpectedValue = 2.0f;
        float actualValue = cannon.calculateFirepower();
        Assert.assertEquals(ExpectedValue, actualValue, 0.0f);
        cannon.deactivate();
        Assert.assertEquals(0, cannon.calculateFirepower(), 0.0f);
        cannon.activate();
        Assert.assertEquals(2.0f, cannon.calculateFirepower(), 0.0f);
        Cannon cannon2 = new Cannon(new Side(CANNON_HEAD), new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SMOOTH), new Side(SideType.SMOOTH), false);
        actualValue = cannon2.calculateFirepower();
        Assert.assertEquals(1.0f, actualValue, 0.0f);
        Cannon cannon4 = new Cannon(new Side(CANNON_HEAD), new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SMOOTH), new Side(SideType.SMOOTH), true);
        actualValue = cannon4.calculateFirepower();
        Assert.assertEquals(2.0f, actualValue, 0.0f);
        Cannon cannon3 = new Cannon(new Side(SINGLE_CONNECTOR), new Side(CANNON_HEAD), new Side(SideType.SMOOTH), new Side(SideType.SMOOTH), false);
        actualValue = cannon3.calculateFirepower();
        Assert.assertEquals(0.5f, actualValue, 0.0f);
        Cannon cannon5 = new Cannon(new Side(SINGLE_CONNECTOR), new Side(CANNON_HEAD), new Side(SideType.SMOOTH), new Side(SideType.SMOOTH), true);
        actualValue = cannon5.calculateFirepower();
        Assert.assertEquals(1.0f, actualValue, 0.0f);


    }

    @Test
    public void testsetIsDouble() {
        Cannon cannon = new Cannon(new Side(CANNON_HEAD), new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SMOOTH), new Side(SideType.SMOOTH), true);
        Boolean isDouble = cannon.isDouble();
        Assert.assertEquals(true, isDouble);

    }

}
