package it.polimi.ingsw.model.components;

/**
 * @author Giosia Pacilli
 */

public class Side  {
    private final SideType type;
    private boolean exposed;

    /**
     * Constructor of Side
     * Set the type
     * Set default boolean exposed to false
     * @param type
     */
    public Side(SideType type) {
        this.type = type;
        this.exposed = false;
    }

    /**
     * Getter of the Type of the Side
     * @return the Type of the Side
     */
    public SideType getType() { return type; }

    /**
     * Check if the Side it's exposed or not
     * @return True if it's exposed, false otherwise
     */
    public boolean isExposed() { return exposed; }

    /**
     * Set exposed to true of false if it's Exposed
     * @param exposed
     */
    public void setExposed(boolean exposed) { this.exposed = exposed; }
}