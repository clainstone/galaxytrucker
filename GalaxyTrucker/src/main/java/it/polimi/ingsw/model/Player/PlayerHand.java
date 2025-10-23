package it.polimi.ingsw.model.Player;

import it.polimi.ingsw.dto.dto.Player.PlayerHandDTO;
import it.polimi.ingsw.model.Deck.SmallDeck;
import it.polimi.ingsw.model.components.ShipComponent;

import java.io.Serial;
import java.util.Optional;

/**
 * This class describes the virtual hand of the player in the game during the building phase of the game
 *
 * @author alessandro
 */
public class PlayerHand implements Cloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private Optional<ShipComponent> currentTile;
    private Optional<SmallDeck> watchedSmallDeck;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Class constructor
     */
    public PlayerHand() {
        currentTile = Optional.empty();
        watchedSmallDeck = Optional.empty();
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Method used to remove the current tile from the player's hand
     */
    public void removeCurrentTile() {
        currentTile = Optional.empty();
    }

/*================================GETTERS AREA==================================*/
    /**
     * @return the option of the tile that the player is holding
     */
    public Optional<ShipComponent> getCurrentTile() {
        return currentTile;
    }

    /**
     * Retrieves the watched small deck
     *
     * @return the optional of the watched small deck, or an empty optional if there is no watched small deck
     */
    public Optional<SmallDeck> getWatchedSmallDeck() {
        return watchedSmallDeck;
    }

    public PlayerHandDTO getDTO() {
        PlayerHandDTO dto = new PlayerHandDTO();
        if (currentTile != null) dto.setCurrentTile(currentTile.orElse(null));
        if (watchedSmallDeck != null) dto.setWatchedSmallDeck(watchedSmallDeck.map(SmallDeck::getDTO).orElse(null));
        return dto;
    }

//*================================SETTERS AREA==================================*/
    /**
     * Sets the current tile in the player's hand to the specified ship component.
     * If the provided tile is null, the current tile is set to an empty {@link Optional}.
     *
     * @param tile the {@link ShipComponent} to set as the current tile; can be null
     */
    public void setCurrentTile(ShipComponent tile) {
        currentTile = Optional.ofNullable(tile);
    }

    /**
     * Sets the watched small deck for the player hand to the specified {@link SmallDeck}.
     * If the provided small deck is null, the watched small deck is set to an empty {@link Optional}.
     *
     * @param smalldeck the {@link SmallDeck} to set as the watched small deck; can be null
     */
    public void setWatchedSmallDeck(SmallDeck smalldeck) {
        watchedSmallDeck = Optional.ofNullable(smalldeck);
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public PlayerHand clone() {
        try {
            PlayerHand clone = (PlayerHand) super.clone();
            clone.currentTile = this.currentTile.map(ShipComponent::clone);
            clone.watchedSmallDeck = this.watchedSmallDeck.map(SmallDeck::clone);
            return clone;
        } catch (CloneNotSupportedException e) {
            throw new InternalError(e);
        }
    }
}
