package it.polimi.ingsw.model.components;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.model.DtoTransformingCloneable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.Serial;
import java.io.Serializable;

/**
 * Class Side.
 * Represents a side of a ship component, managing its type and exposure status.
 * Exposure is important for calculating penalties and validating connections.
 *
 * @author Giosia Pacilli
 */
@JsonIgnoreProperties("exposed")
public class Side implements Serializable, DtoTransformingCloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LogManager.getLogger(Side.class);
    private SideType type;
    private transient boolean exposed;

    /**
     * Empty class constructor
     */
    public Side() {
    }

    /**
     * Class constructor
     * @param type
     */
    public Side(SideType type) {
        this.type = type;
        this.exposed = false;
    }

    @Override
    public Side clone() {
        try {
            Side clone = (Side) super.clone();
            clone.type = this.type;
            return clone;
        } catch (CloneNotSupportedException e) {
            logger.error("Clone not supported", e);
            throw new RuntimeException();
        }
    }

    /**
     * Gets the type of the side (ex. SINGLE_CONNECTOR, SHIELD)
     */
    public SideType getType() {
        return type;
    }
    public void setType(SideType type) {
        this.type = type;
    }

    @JsonIgnore
    public boolean isConnector() {
        return type.equals(SideType.DOUBLE_CONNECTOR) || type.equals(SideType.SINGLE_CONNECTOR) || type.equals(SideType.UNIVERSAL_CONNECTOR);
    }

    /* All of these methods are deprecated because are unused */
    /**
     * Check if the side is exposed.
     * @deprecated
     */
    public boolean isExposed() {
        return exposed;
    }
    /**
     * Update the exposure status.
     * @param exposed true to mark as exposed, false otherwise.
     * @deprecated
     */
    public void setExposed(boolean exposed) {
        this.exposed = exposed;
    }

    @Override
    public boolean equals(Object o){
        if(this == o) return true;
        if(o == null || getClass() != o.getClass()) return false;
        Side side = (Side) o;
        return type == side.type;
    }
}