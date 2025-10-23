package it.polimi.ingsw.client;

import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.controller.playerController.PlayerStateName;

/**
 * The ClientController interface serves as a contract for controlling the client-side
 * operations in a client-server application.
 */
public interface ClientController {

/*================================PUBBLIC METHODS AREA==================================*/
    public void notifyError(String text);

    public void displayUpdate(String prompt, PlayerStateName playerStateName, CommandRegistry remoteCommandRegistry, StatusCode statusCode, Integer messageID, Boolean timerTrigger);

/*================================GETTERS AREA==================================*/
    public String getNickname();

}
