package it.polimi.ingsw.finitestatemachine;

import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.command.Command;
import it.polimi.ingsw.finitestatemachine.secondlevelstates.*;
import java.util.Map;
import it.polimi.ingsw.messages.*;

/**
 * @author Alessandro Palliccia
 * Every implementation of this class represents a high level state of the player in the game, in particular every
 * subclass of this one got his map of possible atomic states that can occur; every atomic state got his list of
 * possible command that the player can invoke
 */

abstract public class FirstLevelState {
    /**
     * Represents the name of the player which belong this state, this is the same as the attribute stored inside
     * Player model class
     */
    String playerName;
    /**
     * A reference to game's controller
     */
    GameController gameController;
    /**
     * Represents the current low level state
     */
    SecondLevelState currentSecondLevelState;
    Map<SecondLevelState, Map<String, Command>> possibleCommandsMap;

    /**
     * This method starts all the logic of the state pattern architecture. It reads the message passed from the controller,
     * gets the map of possible commands in the current low level state (currentSecondLevelState), then gets the command
     * looking up at the command added by the player in the message, and then execute the correct command passing
     * it the reference to the message, and the reference to the gameController.
     * @param message represents the message arrived from the player
     */
    public void accept(Message message){
        possibleCommandsMap.get(currentSecondLevelState).get(message.getCommand()).execute(message, gameController);
    }

    /**
     * Getter of the gameController
     * @return
     */
    public GameController getGameController() {
        return gameController;
    }

    /**
     * Setter of gameController
     * @param gameController
     */
    public void setGameController(GameController gameController) {
        this.gameController = gameController;
    }

    /**
     * Retrieves the current second-level state of the player in the game.
     * @return the current instance of SecondLevelState representing the player's current lower-level state
     */
    public SecondLevelState getCurrentSecondLevelState() {
        return currentSecondLevelState;
    }

    /**
     * Setter of setCurrentSecondLevelState
     * @param currentSecondLevelState
     */
    private void setCurrentSecondLevelState(SecondLevelState currentSecondLevelState) {
        this.currentSecondLevelState = currentSecondLevelState;
    }

    /**
     * Retrieves the map of possible low level states of this high level state
     * @return the current instance of possibleCommandsMap
     */

    public Map<SecondLevelState, Map<String, Command>> getPossibleCommandsMap() {
        return possibleCommandsMap;
    }

    /**
     * Getter of playerName attribute
     */
    public String getplayerName() {
        return playerName;
    }

    /**
     * This method execute the transition to the next nextSecondLevelState
     * @param nextSecondLevelState the next state
     */
    public void transition(SecondLevelState nextSecondLevelState) {

    }

    /**
     * This method execute the transition to the next high level state, so changes the reference of the
     * FirstLevel state in fsmMachineList of the gameController
     */
    public void transition() {

    }

}
