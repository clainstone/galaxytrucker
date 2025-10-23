package it.polimi.ingsw.model.components;

import java.io.Serializable;

/**
 * Enum for the type of the side.
 *
 * @author Giosia Pacilli
 */
public enum SideType implements Serializable {
    /**
     * A smooth side with no connectors. Cannot be adjacent to any connector.
     */
    SMOOTH,
    /**
     * A side with one connector. Can only connect to another single or universal connector.
     */
    SINGLE_CONNECTOR,
    /**
     * A side with two connectors. Requires a matching double or universal connector.
     */
    DOUBLE_CONNECTOR,
    /**
     * A side with a universal connector. Compatible with any connector type.
     */
    UNIVERSAL_CONNECTOR,
    /**
     * The rear side of an engine. No components can be placed behind it.
     */
    ENGINE_BACK,
    /**
     * The front side of a cannon. No components can be placed in front of it.
     */
    CANNON_HEAD,
    /**
     * A shielded side. Protects from light cannon fire and small meteors if powered.
     */
    SHIELD
}