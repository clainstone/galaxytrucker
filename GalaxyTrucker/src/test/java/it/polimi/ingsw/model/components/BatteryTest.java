package it.polimi.ingsw.model.components;

import org.junit.Assert;
import org.junit.Test;
import org.junit.jupiter.api.BeforeEach;

public class BatteryTest {
    Battery battery;
    @BeforeEach
    public void setUp() {
        Battery battery = new Battery(new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.DOUBLE_CONNECTOR), new Side(SideType.SMOOTH), 3);
    }

    @Test
    public void testConsumeCharges() {
        Battery battery = new Battery(new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.DOUBLE_CONNECTOR), new Side(SideType.SMOOTH), 3);
        Assert.assertSame(true, battery.consumeCharges(1));
        Assert.assertSame(false, battery.consumeCharges(3));
    }


}
