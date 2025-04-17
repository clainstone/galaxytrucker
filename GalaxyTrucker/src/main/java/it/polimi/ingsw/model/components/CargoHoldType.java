package it.polimi.ingsw.model.components;

/**
 * Represents the type of cargo hold, determining which goods can be stored.
 * @author Giosia Pacilli
 */
public enum CargoHoldType {
    /**
     * Cargo hold with 2/3 cabin, but cannot hold RED goods
     */
    NORMAL,
    /**
     * Cargo hold with 1/2 cabin, but can hold RED goods
     */
    SPECIAL
}
