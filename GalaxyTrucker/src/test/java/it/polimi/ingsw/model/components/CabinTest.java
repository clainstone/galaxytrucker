package it.polimi.ingsw.model.components;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import it.polimi.ingsw.exceptions.AlreadyPresentException;
import it.polimi.ingsw.exceptions.CrewMembersLimitExceeded;
import it.polimi.ingsw.model.Ship.ShipGrid;
import it.polimi.ingsw.model.others.Alien;
import it.polimi.ingsw.model.others.AlienColor;
import it.polimi.ingsw.model.others.CrewMember;
import org.junit.Assert;
import org.junit.Test;
import org.junit.jupiter.api.BeforeEach;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.NoSuchElementException;
import java.util.Optional;

public class CabinTest {
    Cabin cabin;
    @BeforeEach
    public void setUp(){
        cabin = new Cabin(new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), true);
        LoadType ExpectedLoadType = LoadType.HUMAN;
        Assert.assertEquals(ExpectedLoadType, cabin.getLoadType());
    }

    /*
    public void TestconnectToNearByModules() {
        ShipGrid shipGrid = new ShipGrid();
        Cabin cabin = new Cabin(new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), true);


        shipGrid.setConfiguration(shipGrid.getConfiguration(), new Coordinates(3, 1), Optional.of(new AlienModule(new Side(SideType.SINGLE_CONNECTOR),
                new Side(SideType.SINGLE_CONNECTOR),
                new Side(SideType.SMOOTH),
                new Side(SideType.SINGLE_CONNECTOR),
                AlienColor.BROWN)));

        //shipGrid.setComponentAt(new Coordinates(4, 2), new AlienModule(new Side(SideType.SMOOTH), new Side(SideType.SMOOTH), new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), AlienColor.BROWN));

        shipGrid.setConfiguration(shipGrid.getConfiguration(), new Coordinates(2, 2), Optional.of(new AlienModule(new Side(SideType.DOUBLE_CONNECTOR),
                new Side(SideType.SINGLE_CONNECTOR),
                new Side(SideType.SMOOTH),
                new Side(SideType.SINGLE_CONNECTOR),
                AlienColor.BROWN)));
        shipGrid.setConfiguration(shipGrid.getConfiguration(), new Coordinates(3, 3), Optional.of(new AlienModule(new Side(SideType.SMOOTH),
                new Side(SideType.DOUBLE_CONNECTOR),
                new Side(SideType.SMOOTH),
                new Side(SideType.UNIVERSAL_CONNECTOR),
                AlienColor.BROWN)));


        shipGrid.setConfiguration(shipGrid.getConfiguration(), new Coordinates(3, 2), Optional.of(cabin));


        cabin.connectToNearbyModules(shipGrid);
        int sum = 0;
        for (ArrayList<Optional<ShipComponent>> list : shipGrid.getConfiguration()){
            for (Optional<ShipComponent> optionalShipComponent : list) {
                if (optionalShipComponent.isPresent())
                    sum += 1;
            }
        }
        System.out.println(sum);
        Assert.assertTrue(sum == 4);

    }


     */
    //Testeremo questo metodo con setComponentAt

    @Test
    public void TestconnectAlienModule() {
        Cabin cabin = new Cabin(new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), true);
        AlienModule alienModule = new AlienModule(new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SMOOTH), new Side(SideType.SINGLE_CONNECTOR), AlienColor.BROWN);
        cabin.connectAlienModule(alienModule);
        Assert.assertSame(true, cabin.getModules().contains(alienModule));
        Assert.assertThrows("The alien module is already connected", AlreadyPresentException.class, () -> cabin.connectAlienModule(alienModule) );
    }
    /*
    @Test public void TestisFull() {
        Cabin cabin = new Cabin(new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), true);
        Assert.assertArrayEquals(false, cabin.isFull());
    }
    
    
    @Test
    public void Testhabitability() {
        Cabin cabin = new Cabin(new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), true);
        Assert.assertArrayEquals(true, cabin.habitability());

    }


     */
    @Test
    public void removeCrewMember() {
        Cabin cabin = new Cabin(new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), true);
        cabin.addCrewMember(new CrewMember(true));
        cabin.removeCrewMember();
        Assert.assertFalse(cabin.getCrewMembers().contains(new CrewMember(true)));
        Assert.assertThrows("No crew member found", NoSuchElementException.class, () -> cabin.removeCrewMember());

    }

    @Test
    public void TestaddCrewMember() {
        Cabin cabin = new Cabin(new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), true);
        CrewMember crewMember = new CrewMember(true);
        cabin.addCrewMember(crewMember);
        Assert.assertEquals(crewMember, cabin.getCrewMembers().get(0));
        Assert.assertThrows("Max number of CrewMembers (1 Alien) already present on board", CrewMembersLimitExceeded.class, ()->cabin.addCrewMember(new CrewMember(true)));
        cabin.removeCrewMember();
        cabin.addCrewMember(new CrewMember(false));
        cabin.addCrewMember(new CrewMember(false));
        Assert.assertThrows("Max number of CrewMembers (2 Humans) already present on board", CrewMembersLimitExceeded.class, ()->cabin.addCrewMember(new CrewMember(false)));

    }

    @Test
    public void TestdisconnectAlienModule() {
        Cabin cabin = new Cabin(new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), true);
        AlienModule alienModule = new AlienModule(new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SMOOTH), new Side(SideType.SINGLE_CONNECTOR), AlienColor.BROWN);
        cabin.connectAlienModule(alienModule);
        cabin.disconnectAlienModule(alienModule);
        Assert.assertSame(false, cabin.getModules().contains(alienModule));


        Assert.assertEquals(new LinkedList<CrewMember>(), cabin.getCrewMembers());
        AlienModule alienModule1 = new AlienModule(new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SMOOTH), new Side(SideType.SINGLE_CONNECTOR), AlienColor.BROWN);
        cabin.connectAlienModule(alienModule);
        cabin.connectAlienModule(alienModule1);
        cabin.addCrewMember(new Alien(AlienColor.BROWN));
        cabin.disconnectAlienModule(alienModule);
        Assert.assertSame(false, cabin.getModules().contains(alienModule));
        Assert.assertEquals(1, cabin.getCrewMembers().size());
        cabin.disconnectAlienModule(alienModule1);
        Assert.assertEquals(0, cabin.getCrewMembers().size());
        Assert.assertThrows("The alien module was not found connected to this cabin", NoSuchElementException.class, ()->cabin.disconnectAlienModule(alienModule));
        cabin.connectAlienModule(alienModule1);
        cabin.addCrewMember(new CrewMember(false));
        cabin.disconnectAlienModule(alienModule1);
        Assert.assertSame(false, cabin.getModules().contains(alienModule));

    }

    @Test
    public void TestremoveFromModules(){
        Cabin cabin = new Cabin(new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), new Side(SideType.UNIVERSAL_CONNECTOR), true);
        AlienModule alienModule = new AlienModule(new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SMOOTH), new Side(SideType.SINGLE_CONNECTOR), AlienColor.BROWN);
        alienModule.connectCabin(cabin);
        cabin.connectAlienModule(alienModule);
        cabin.removeFromModules();
        Assert.assertEquals(false, alienModule.getConnectedCabins().contains(cabin));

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
