package it.polimi.ingsw.model.components;

import it.polimi.ingsw.exceptions.AlreadyPresentException;
import it.polimi.ingsw.exceptions.CollectionSizeLimitExceeded;
import it.polimi.ingsw.model.Ship.ShipGrid;
import it.polimi.ingsw.model.Crew.*;
import org.junit.Assert;
import org.junit.Test;
import org.junit.jupiter.api.BeforeEach;

import javax.swing.plaf.synth.ColorType;
import java.util.LinkedList;
import java.util.NoSuchElementException;

public class AlienModuleTest {
    AlienModule alienModule;
    @BeforeEach
    public void setUp() {
        alienModule = new AlienModule(new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SMOOTH), new Side(SideType.SINGLE_CONNECTOR), AlienColor.BROWN);
        LoadType ExpectedLoadType = LoadType.ALIEN;
        Assert.assertEquals(ExpectedLoadType, alienModule.getLoadType());
    }

    /*
    @Test
    public void testConnectCabin() {
        AlienModule alienModule1 = new AlienModule(new Side(SideType.DOUBLE_CONNECTOR), new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SMOOTH), new Side(SideType.SINGLE_CONNECTOR), AlienColor.BROWN);
        Cabin cabin = new Cabin(new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), true);
        System.out.println(alienModule1.getConnectedCabins());
        alienModule1.connectCabin(cabin);

        Assert.assertSame(true, alienModule1.getConnectedCabins().contains(cabin));
        Assert.assertThrows(AlreadyPresentException.class, () -> alienModule1.connectCabin(cabin));
        alienModule1.connectCabin(new Cabin());
        alienModule1.connectCabin(new Cabin());
        alienModule1.connectCabin(new Cabin());
        Assert.assertThrows("Max number of cabins (4) already connected", CollectionSizeLimitExceeded.class, () -> alienModule1.connectCabin(cabin));
    }



    @Test
    public void testDisconnectCabin() {
        AlienModule alienModule1 = new AlienModule(new Side(SideType.DOUBLE_CONNECTOR), new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SMOOTH), new Side(SideType.SINGLE_CONNECTOR), AlienColor.BROWN);
        Cabin cabin = new Cabin(new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), true);
        alienModule1.connectCabin(cabin);
        alienModule1.disconnectCabin(cabin);
        Assert.assertSame(false, alienModule1.getConnectedCabins().contains(cabin));
        Assert.assertThrows(NoSuchElementException.class, () -> alienModule1.disconnectCabin(cabin));
    }

    @Test
    public void testRemoveFromCabin() {
        Cabin cabin = new Cabin(new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), true);
        AlienModule alienModule = new AlienModule(new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SMOOTH), new Side(SideType.SINGLE_CONNECTOR), AlienColor.BROWN);
        alienModule.connectCabin(cabin);
        cabin.connectAlienModule(alienModule);
        alienModule.removeFromCabins();
        Assert.assertEquals(false, cabin.getModules().contains(alienModule));
    }

     */
}
