package it.polimi.ingsw.model.components;

/**
 * Class Side.
 * Represents a side of a ship component, managing its type and exposure status.
 * Exposure is important for calculating penalties and validating connections.
 *
 * @author Giosia Pacilli
 */

public class Side {
    private SideType type;
    private boolean exposed;
    /**
     * Constructor a side with the specified type.
     * @param type the type of the Side
     */
    public Side(SideType type) {
        this.type = type;
        this.exposed = false;
    }

    public Side(){}

    /**
     * Gets the type of the side (ex. SINGLE_CONNECTOR, SHIELD)
     */
    public SideType getType() { return type; }

    public void setType(String type) {
        this.type = SideType.valueOf(type);
    }
    /**
     * Check if the side is exposed.
     */
    public boolean isExposed() { return exposed; }
    /**
     * Update the exposure status.
     * @param exposed true to mark as exposed, false otherwise.
     */
    public void setExposed(boolean exposed) { this.exposed = exposed; }


}