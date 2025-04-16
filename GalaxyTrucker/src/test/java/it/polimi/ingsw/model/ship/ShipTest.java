
package it.polimi.ingsw.model.ship;

import static it.polimi.ingsw.model.components.SideType.CANNON_HEAD;
import static javafx.beans.binding.Bindings.when;
import static junit.framework.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;

import it.polimi.ingsw.exceptions.OutOfBoundException;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Ship.ShipGrid;
import it.polimi.ingsw.model.components.*;
import it.polimi.ingsw.model.player.Player;
import it.polimi.ingsw.model.player.RocketColor;
import org.junit.Assert;
import org.junit.Before;
import it.polimi.ingsw.model.Ship.Ship;
import org.junit.Test;
import org.junit.jupiter.api.BeforeEach;

import java.util.ArrayList;

public class ShipTest {
    private Ship ship;
    /**
    @BeforeEach
    public void setUp() throws Exception{
        Ship ship = new Ship(new Player("Pietro", RocketColor.RED, new Game()));
    }
    */
/*
    @Test
    public void testgetShipgrid() throws OutOfBoundException {
        ShipComponent shipComponent = new Cannon(new Side(CANNON_HEAD), new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SMOOTH), new Side(SideType.SMOOTH), false);
        ShipGrid Actualshipgrid = ship.getShipgrid();
        ShipGrid Expectedshipgrid = new ShipGrid(ship, ship.getP1().getGame().isTrial());
        assertNotNull(Actualshipgrid);
        assertEquals(Expectedshipgrid.getShip(), ship.getShipgrid().getShip());
        assertEquals(Expectedshipgrid.getCabins(), ship.getShipgrid().getCabins());
        assertEquals(Expectedshipgrid.getCannons(), ship.getShipgrid().getCannons());
        assertEquals(Expectedshipgrid.getConfiguration(), ship.getShipgrid().getConfiguration());
        assertEquals(Expectedshipgrid.getCargoBays(), ship.getShipgrid().getCargoBays());
        assertEquals(Expectedshipgrid.getBatteriesContainer(), ship.getShipgrid().getBatteriesContainer());
        assertEquals(Expectedshipgrid.getComponentAt(new Coordinates(3, 3)), ship.getShipgrid().getComponentAt(new Coordinates(3, 3)));
        assertEquals(Expectedshipgrid.getEastComponent(shipComponent), ship.getShipgrid().getEastComponent(shipComponent));
        assertEquals(Expectedshipgrid.getNorthComponent(shipComponent), ship.getShipgrid().getNorthComponent(shipComponent));
        assertEquals(Expectedshipgrid.getSouthComponent(shipComponent), ship.getShipgrid().getSouthComponent(shipComponent));
        assertEquals(Expectedshipgrid.getWestComponent(shipComponent), ship.getShipgrid().getWestComponent(shipComponent));
        assertEquals(Expectedshipgrid.getEngines(), ship.getShipgrid().getEngines());
        assertEquals(Expectedshipgrid.getHeight(), ship.getShipgrid().getHeight());
        assertEquals(Expectedshipgrid.getWidth(), ship.getShipgrid().getWidth());
        assertEquals(Expectedshipgrid.getShields(), ship.getShipgrid().getShields());
        assertEquals(Expectedshipgrid.getNumOfComponents(), ship.getShipgrid().getNumOfComponents());
    }
*/

    /*
    @Test
    public void testgetFirePower() {
        Ship ship = new Ship(new Player("Pietro", RocketColor.RED, new Game()));
        //boolean isTrial = ship.getP1().getGame().isTrial();

        //isTrial = false;
        //ShipGrid shipgrid = new ShipGrid(ship, false);
        ShipGrid shipgrid = new ShipGrid();

        Cannon cannon1 = new Cannon(new Side(CANNON_HEAD), new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SMOOTH), new Side(SideType.SMOOTH), false);

        Cannon cannon2 = new Cannon(new Side(CANNON_HEAD), new Side(SideType.SINGLE_CONNECTOR), new Side(SideType.SMOOTH), new Side(SideType.SMOOTH), false);


        shipgrid.setComponentAt(new Coordinates(3, 3), cannon1);
        shipgrid.setComponentAt(new Coordinates(4, 3), cannon2);

        float firepower = ship.getFirePower();
        assertEquals(2.0f, firepower);

        /*ArrayList<Cannon> cannons = new ArrayList<>();
        cannons.add(cannon1);
        cannons.add(cannon2);
        */
    }


