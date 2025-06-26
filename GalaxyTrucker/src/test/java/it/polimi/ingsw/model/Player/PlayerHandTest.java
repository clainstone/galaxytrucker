package it.polimi.ingsw.model.Player;

import it.polimi.ingsw.model.Deck.SmallDeck;
import it.polimi.ingsw.dto.dto.Player.PlayerHandDTO;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.model.components.StructuralModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class PlayerHandTest {

    private PlayerHand playerHad;
    private ShipComponent component;
    private SmallDeck sDeck;

    @BeforeEach
    void setUp() {
        playerHad = new PlayerHand();
        component = new StructuralModule();
        sDeck = new SmallDeck();
    }

    @Test
    void constructorTest() {
        assertFalse(playerHad.getCurrentTile().isPresent());
        assertFalse(playerHad.getWatchedSmallDeck().isPresent());
    }

    @Test
    void currentTileTest() {
        playerHad.setCurrentTile(component);
        Optional<ShipComponent> currentTile = playerHad.getCurrentTile();
        assertTrue(currentTile.isPresent());
        assertSame(component, currentTile.get());
    }

    @Test
    void currentTileNullTest() {
        playerHad.setCurrentTile(null);
        assertFalse(playerHad.getCurrentTile().isPresent());
    }

    @Test
    void removeCurrentTileTest() {
        playerHad.setCurrentTile(component);
        playerHad.removeCurrentTile();
        assertFalse(playerHad.getCurrentTile().isPresent());
    }

    @Test
    void smallDeckTest() {
        playerHad.setWatchedSmallDeck(sDeck);
        Optional<SmallDeck> got = playerHad.getWatchedSmallDeck();
        assertTrue(got.isPresent());
        assertSame(sDeck, got.get());
    }

    @Test
    void smallDeckNullTest() {
        playerHad.setWatchedSmallDeck(null);
        assertFalse(playerHad.getWatchedSmallDeck().isPresent());
    }

    @Test
    void clonePlayerHandTest() {
        playerHad.setCurrentTile(component);
        playerHad.setWatchedSmallDeck(sDeck);
        PlayerHand clone = playerHad.clone();

        assertTrue(clone.getCurrentTile().isPresent());
        assertNotSame(component, clone.getCurrentTile().get());
        assertTrue(clone.getWatchedSmallDeck().isPresent());
        assertNotSame(sDeck, clone.getWatchedSmallDeck().get());
    }
}
