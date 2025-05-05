package it.polimi.ingsw.model.components;

import java.io.Serializable;

/**
 * Represents the type of load carried by a ship component.
 * Used to track cargo, crew, and functional elements during assembly and flight.
 * @author Giosia Pacilli
 */

public enum LoadType implements Serializable {
        /**
         * Used for structural modules.
         */
        NONE,
        /**
         * Used for cannon.
         */
        CANNON,
        /**
         * Used for Shield
         */
        SHIELD,
        /**
         * Used for CrewMember.
         */
        HUMAN,
        /**
         * Used for Alien.
         */
        ALIEN,
        /**
         * Used for Engine.
         */
        ENGINE,
        /**
         * Used for CargoBay.
         */
        GOODS,
        /**
         * Used for Battery.
         */
        BATTERY
}