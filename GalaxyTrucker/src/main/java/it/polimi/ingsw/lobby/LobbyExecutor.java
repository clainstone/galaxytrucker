package it.polimi.ingsw.lobby;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.LobbyController;
import it.polimi.ingsw.lobby.commands.GetStatusCommand;
import it.polimi.ingsw.lobby.commands.SetupCommand;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.messages.MessageWrapper;
import it.polimi.ingsw.controller.playerController.Command;

import java.util.HashMap;

/**
 * Executes the correct commands based on the input received by the Client (via LobbyController).
 * @author Daniele Panza
 */
public class LobbyExecutor {
    //contiene la mappa dei comandi
    //ha dentro alcuni metodi di PlayerState (ovvero grantCommand singolo). Non lo estende però, perché concettualmente
    // differenti
    private HashMap<String, Command> commandMap;
    private LobbyController lobbyController;

    /**
     * Class constructor.
     * @param lobbyController the LobbyController that this LobbyExecutor applies its commands on
     */
    public LobbyExecutor(LobbyController lobbyController) {
        commandMap = new HashMap<>();
        this.lobbyController = lobbyController;
        addCommand("SETUP_COMMAND", new SetupCommand(lobbyController) {});
        addCommand("GET_STATUS_COMMAND", new GetStatusCommand(lobbyController) {});
    }

    /**
     * handles the InputMessage correctly
     * @param message the InputMessage to be handled
     */
    public void acceptMessage(InputMessage message) {
        if (commandMap.containsKey(message.getCommand())) {
            commandMap.get(message.getCommand()).execute(message);
        } else {
            MessageBean messageBean = new MessageBean(message.getSender());
            messageBean.setPrompt("Invalid command");
            send(messageBean);
        }
    }

    /**
     * Adds the specified Command associated with his name to the commandMap in this LobbyExecutor.
     */
    public void addCommand(String commandName, Command command) {
        commandMap.put(commandName, command);
    }

    /**
     * Sends a serialized version of the message to the correct players.
     * @param message the message to be sent
     */
    public void send(MessageBean message) {
        try{
            message.serialize();
            MessageWrapper messageWrapper = new MessageWrapper(message.getSerializedString(), message.getMessageId());
            lobbyController.sendMessage(messageWrapper);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }

    /*
    É molto piú semplice mettere tutto ció all'interno di lobby. Preferibile le lambda references. Il lobby executor é un overhead eccessivo a mio avviso.
     */
}
