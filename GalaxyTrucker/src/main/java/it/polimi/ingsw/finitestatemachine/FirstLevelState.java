package it.polimi.ingsw.finitestatemachine;

import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.command.Command;
import it.polimi.ingsw.finitestatemachine.secondlevelstates.*;
import java.util.Map;
import it.polimi.ingsw.messages.*;
abstract public class FirstLevelState {
    String playerName;
    GameController gameController;
    SecondLevelState currentSecondLevelState;
    Map<SecondLevelState, Map<String, Command>> possibleCommandsMap;



    public void accept(Message message){
        possibleCommandsMap.get(currentSecondLevelState).get(message.getCommand()).execute(message, gameController);
    }

    public GameController getGameController() {
        return gameController;
    }

    public void setGameController(GameController gameController) {
        this.gameController = gameController;
    }

    public SecondLevelState getCurrentSecondLevelState() {
        return currentSecondLevelState;
    }

    private void setCurrentSecondLevelState(SecondLevelState currentSecondLevelState) {
        this.currentSecondLevelState = currentSecondLevelState;
    }

    public Map<SecondLevelState, Map<String, Command>> getPossibleCommandsMap() {
        return possibleCommandsMap;
    }

    public void getplayerName(String playerName) {
        this.playerName = playerName;
    }

    public void transition(SecondLevelState nextSecondLevelState) {

    }

    public void transition() {

    }

}
