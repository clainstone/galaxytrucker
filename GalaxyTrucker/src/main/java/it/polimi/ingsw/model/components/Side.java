package it.polimi.ingsw.model.components;

import java.io.Serializable;

/**
 * Class Side.
 * Represents a side of a ship component, managing its type and exposure status.
 * Exposure is important for calculating penalties and validating connections.
 *
 * @author Giosia Pacilli
 */

public class Side implements Serializable {
    private SideType type;
    private boolean exposed;

    public Side(){
    }
    public Side(SideType type) {
        this.type = type;
        this.exposed = false;
    }

    /**
     * Gets the type of the side (ex. SINGLE_CONNECTOR, SHIELD)
     */
    public SideType getType() { return type; }
    public void setType(SideType type) {
        this.type = type;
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

    public boolean isConnector(){
        return type.equals(SideType.DOUBLE_CONNECTOR) || type.equals(SideType.SINGLE_CONNECTOR) || type.equals(SideType.UNIVERSAL_CONNECTOR);
    }
}