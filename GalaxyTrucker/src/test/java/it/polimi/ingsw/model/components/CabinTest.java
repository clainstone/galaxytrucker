package it.polimi.ingsw.model.components;

import it.polimi.ingsw.exceptions.AlreadyPresentException;
import it.polimi.ingsw.model.others.AlienColor;
import it.polimi.ingsw.model.others.CrewMember;
import org.junit.Assert;
import org.junit.Test;
import org.junit.jupiter.api.BeforeEach;

import java.util.LinkedList;

public class CabinTest {
    Cabin cabin;
    @BeforeEach
    public void setUp(){
        cabin = new Cabin(new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), true);
        LoadType ExpectedLoadType = LoadType.HUMAN;
        Assert.assertEquals(ExpectedLoadType, cabin.getLoadType());
    }

    @Test
    public void TestconnectAlienModule() {
        Cabin cabin = new Cabin(new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), true);
        AlienModule alienModule = new AlienModule(new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SMOOTH), new Side(SideType.SINGLE_CONNECTOR), AlienColor.BROWN);
        cabin.connectAlienModule(alienModule);
        Assert.assertSame(true, cabin.getModules().contains(alienModule));
        Assert.assertThrows("The alien module is already connected", AlreadyPresentException.class, () -> cabin.connectAlienModule(alienModule) );
    }

    @Test
    public void TestgetCrewMembers() {
        Cabin cabin = new Cabin(new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), true);
        LinkedList<CrewMember> result = cabin.getCrewMembers();
        result.add(new CrewMember(true));
        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        result.remove(0);
        Assert.assertNull(result);
    }

    @Test
    public void Testhabitability() {

    }

/*
    @Test
    public void TestdisconnectAlienModule() {
        Cabin cabin = new Cabin(new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), true);
        AlienModule alienModule = new AlienModule(new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SMOOTH), new Side(SideType.SINGLE_CONNECTOR), AlienColor.BROWN);
        cabin.disconnectAlienModule(alienModule);

    }

 */
}
