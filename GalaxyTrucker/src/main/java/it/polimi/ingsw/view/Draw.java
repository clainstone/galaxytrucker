package it.polimi.ingsw.view;

import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.controller.playerController.PlayerStateName;

/**
 * The Draw interface provides a contract for implementing basic rendering and display functionality
 */
public interface Draw {
    public void showError(String error);
    public void renderCurrentState(PlayerStateName stateName);
    public void executeDrawCommand(String command);
    public void renderLastDrawCommand();
    public void showHelpMessage(CommandRegistry localCommandRegistry, CommandRegistry remoteCommandRegistry, PlayerStateName stateName);
    public void displayUpdate(String prompt, PlayerStateName playerStateName, CommandRegistry remoteCommandRegistry,
                              CommandRegistry localCommandRegistry,StatusCode statusCode, Integer messageID);

    public void drawStart();
}
