package it.polimi.ingsw.model.components;

/**
 * Represents the type of cargo hold, determining which goods can be stored.
 * @author Giosia Pacilli
 */
public enum CargoHoldType {
    /**
     * A red cargo hold. Can store any type of goods except red cubes.
     */
    RED,
    /**
     * A white cargo hold. Can store red cubes and any other goods.
     */
    WHITE
}
