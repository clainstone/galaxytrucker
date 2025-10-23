package it.polimi.ingsw.model;

/**
 * Defines objects capable of in-place conversion of their internal state
 * between a primary entity representation and a DTO-representative form,
 * typically for serialization, deserialization.
 */
public interface DtoStateConvertible {

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Converts this object's internal state to its DTO-representative form.
     * This usually (in some cases there are not direct dto attributes, for example in {@link it.polimi.ingsw.model.Game.Game})
     * involves populating specific internal fields (DTO-surrogates)
     * from the primary entity data, preparing the object for external use like sending over a network.
     * This operation modifies the object in-place.
     */
    public void toDTO();

    /**
     * Converts this object's internal DTO-representative state back to its
     * primary entity form. This is used after receiving data,
     * to reconstruct the full entity state from internal DTO-surrogate fields.
     * This operation modifies the object in-place.
     */
    public void toEntity();
}
