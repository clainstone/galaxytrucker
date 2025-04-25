package it.polimi.ingsw.lobby.commands;

import it.polimi.ingsw.controller.LobbyController;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.controller.playerController.Command;

/**
 * Executes the command GetStatus, in according to the command pattern.
 * @author Daniele Panza
 */
public class GetStatusCommand implements Command {
    private LobbyController lobbyController;

    /**
     * Class constructor.
     * @param lobbyController the LobbyController that this Command is applied on
     */
    public GetStatusCommand(LobbyController lobbyController) {
        this.lobbyController = lobbyController;
    }

    /**
     * Executes the command by calling the proper method in the LobbyController.
     * @param message the InputMessage containing the info passed by the Client
     */
    @Override
    public void execute(InputMessage message) {
        lobbyController.getStatus(message);
    }
}
