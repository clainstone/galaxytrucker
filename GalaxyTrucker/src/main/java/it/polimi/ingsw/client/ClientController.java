package it.polimi.ingsw.client;

import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.controller.playerController.PlayerStateName;

public interface ClientController {

    public void notifyError(String text);
    public void displayUpdate(String prompt, PlayerStateName playerStateName, CommandRegistry remoteCommandRegistry, StatusCode statusCode, Integer messageID, Boolean timerTrigger);
    public String getNickname();

}
