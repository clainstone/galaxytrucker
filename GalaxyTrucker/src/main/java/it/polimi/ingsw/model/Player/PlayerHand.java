package it.polimi.ingsw.model.Player;

import it.polimi.ingsw.dto.dto.Player.PlayerHandDTO;
import it.polimi.ingsw.model.Deck.SmallDeck;
import it.polimi.ingsw.model.components.ShipComponent;
import it.polimi.ingsw.utils.MyLock;

import java.io.Serial;
import java.util.Optional;

/**
 * This class describes the virtual hand of the player in the game during the building phase of the game
 *
 * @author alessandro
 */
public class PlayerHand {
    @Serial
    private static final long serialVersionUID = 1L;
    private MyLock lock;

    private Optional<ShipComponent> currentTile;
    private Optional<SmallDeck> watchedSmallDeck;


    /**
     * Used by the jackson framework
     */
    public PlayerHand() {
        lock = new MyLock();
    }

    /**
     * Class constructor
     *
     * @param lock lock used for synchronization
     */
    public PlayerHand(MyLock lock) {
        this.lock = lock;
        currentTile = Optional.empty();
        watchedSmallDeck = Optional.empty();
    }

    /**
     * Method used to remove the current tile from the player's hand
     */
    public void removeCurrentTile() {
        synchronized (lock) {
            currentTile = Optional.empty();
        }
    }

    /**
     * @return the option of the tile that the player is holding
     */
    public Optional<ShipComponent> getCurrentTile() {
        synchronized (lock) {
            return currentTile;
        }
    }

    /**
     * Sets the current tile in the player's hand to the specified ship component.
     * If the provided tile is null, the current tile is set to an empty {@link Optional}.
     *
     * @param tile the {@link ShipComponent} to set as the current tile; can be null
     */
    public void setCurrentTile(ShipComponent tile) {
        synchronized (lock) {
            currentTile = Optional.ofNullable(tile);
        }
    }

    /**
     * Retrieves the watched small deck
     *
     * @return the optional of the watched small deck, or an empty optional if there is no watched small deck
     */
    public Optional<SmallDeck> getWatchedSmallDeck() {
        synchronized (lock) {
            return watchedSmallDeck;
        }
    }

    /**
     * Sets the watched small deck for the player hand to the specified {@link SmallDeck}.
     * If the provided small deck is null, the watched small deck is set to an empty {@link Optional}.
     *
     * @param smalldeck the {@link SmallDeck} to set as the watched small deck; can be null
     */
    public void setWatchedSmallDeck(SmallDeck smalldeck) {
        synchronized (lock) {
            watchedSmallDeck = Optional.ofNullable(smalldeck);
        }
    }

    public PlayerHandDTO getDTO() {
        PlayerHandDTO dto = new PlayerHandDTO();
        if (currentTile != null) dto.setCurrentTile(currentTile.orElse(null));
        if (watchedSmallDeck != null) dto.setWatchedSmallDeck(watchedSmallDeck.map(SmallDeck::getDTO).orElse(null));
        return dto;
    }

    public MyLock getLock() {
        return lock;
    }


}
