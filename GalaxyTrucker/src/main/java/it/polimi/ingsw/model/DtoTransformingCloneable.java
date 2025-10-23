package it.polimi.ingsw.model;

/**
 * Every class that implements this interface defines a clone method that returns a copy of itself that can be used
 * as a dto object to be sent to the client. Every implementation of the clone method should return a copy of the object
 * with all dto attributes initialized if present.
 * A DTO class is a particular type of object that represents a class that can't be sent directly to the client.
 * <div>  {@link it.polimi.ingsw.model.Deck.SmallDeck} -> {@link it.polimi.ingsw.dto.dto.Deck.SmallDeckDTO} </div>
 * <div>  {@link it.polimi.ingsw.model.Player.PlayerHand} -> {@link it.polimi.ingsw.dto.dto.Player.PlayerHandDTO}</div>
 * <div>   {@link it.polimi.ingsw.model.Card.AttributeCards} -> {@link it.polimi.ingsw.dto.dto.Card.AttributeCardsDTO}</div>
 * <div>{@link it.polimi.ingsw.model.Card.Penalty} -> {@link it.polimi.ingsw.dto.dto.Card.PenaltyDTO}</div>
 * <p>
 * These classes are not serializable because uses {@link java.util.Optional} as attribute, so every DTO class
 * defines optional attributes with their inner type value, if the optional is non-empty, otherwise as null.
 */
public interface DtoTransformingCloneable extends Cloneable {
/*================================OVERRIDDEN METHODS AREA==================================*/
    /**
     * Creates a deep clone of this object, initializing internal "DTO attributes" (if present)
     * (fields substituting non-serializable data for client transmission).
     * Other fields are also deep-cloned, often recursively applying this DTO transformation.
     *
     * @return A copy of this object, prepared for DTO usage with its DTO fields(if present) initialized.
     */
    public Object clone();
}
