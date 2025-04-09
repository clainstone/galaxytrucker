
package it.polimi.ingsw;

import static junit.framework.Assert.assertEquals;

import org.junit.Before;
import org.junit.jupiter.api.*;
import it.polimi.ingsw.model.Ship.Ship;
import org.junit.Test;

public class ShipTest {
    private Ship ship;

    @Before
    public void shipTest() throws Exception{
        Ship ship = new Ship();
    }

}
