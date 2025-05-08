package it.polimi.ingsw.controller.playerController.playerstate;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.messages.InputCommand;
import it.polimi.ingsw.controller.playerController.Command;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.view.CommandDefinition;
import it.polimi.ingsw.view.CommandRegistry;
import it.polimi.ingsw.view.tui.CommandName;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;

/**
 * Represents the abstract base class for various player states in the game. It manages
 * the transition logic, command initialization, and communication between the
 * player and the game controller.
 */
public abstract class PlayerState {
    protected Game game;
    protected PlayerStateName playerStateName;
    private HashMap<CommandName, Command> commandByName;
    protected PlayerFiniteStateMachine playerFiniteStateMachine;
    private CommandRegistry commandRegistry;
    protected GameController gameController;
    protected MessageBean messageBean;
    protected static Logger logger = LogManager.getLogger(PlayerState.class);

    /**
     * Constructs a new PlayerState object, associating it with the specified game,
     * player finite state machine, and player state name.
     * @param game the Game instance to associate this PlayerState with
     * @param playerFiniteStateMachine the PlayerFiniteStateMachine instance to link with this state
     * @param playerStateName the name of the state as a PlayerStateName instance
     */
    public PlayerState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine, PlayerStateName playerStateName) {
        this.game = game;
        commandByName = new HashMap<>();
        this.gameController = playerFiniteStateMachine.getGameController();
        this.playerStateName = playerStateName;
        this.playerFiniteStateMachine = playerFiniteStateMachine;
        commandRegistry = new CommandRegistry();
        prepareContext();
    }


    /**
     * Sends a message to the game controller for further processing.
     * @param messageBean the MessageBean object containing the message(deltas) to be sent.
     */
    protected void send(MessageBean messageBean){
        playerFiniteStateMachine.getGameController().sendMessage(messageBean);
    }

    /**
     * Sends a message to all players in the game by setting the prompt flag to indicate
     * that all players should receive the prompt
     * @param messageBean the MessageBean object containing the message(deltas) to be sent to all players.
     */
    protected void sendToAll(MessageBean messageBean){
        messageBean.setPromptForAll(true); //getPlayerNickList restituisce la lista di tutti i giocatori in gioco
        send(messageBean);
    }

    /**
     * Processes an input command sent by a player. If the command exists in the command map,
     * it is executed. Otherwise, an invalid command message is sent to the player.
     * @param message the InputCommand object containing the command and its associated details.
     */
    public void acceptMessage(InputCommand message) {
        if (commandByName.containsKey(message.getCommand())) {
            //Initialize the messageBean to send to the player
            this.messageBean = new MessageBean(playerFiniteStateMachine.getPlayerName());
            this.messageBean.setMessageId(message.getMessageId());

            //Executes the command
            Command command = commandByName.get(message.getCommand());
            command.execute(message);
        } else {
            MessageBean messageBean = new MessageBean(playerFiniteStateMachine.getPlayer());
            messageBean.setPrompt("Invalid command, try again");
            send(messageBean);
            logger.debug("Player :" + playerFiniteStateMachine.getPlayer().getNickname() + "inserted an invalid command :" + message.getCommand());
        }
    }

    /**
     * Retrieves the player associated with the player
     * finite state machine.
     * @return the Player instance linked to the player finite state machine
     */
    protected Player getPlayer() {
        return playerFiniteStateMachine.getPlayer();
    }

    /**
     * Retrieves the nickname of the player associated with the
     * player finite state machine.
     * @return the nickname of the player as a String
     */
    protected String getPlayerNick() {
        return getPlayer().getNickname();
    }

    /**
     * Clears the current command map associated with this state. This is useful
     * during state transitions or reinitialization when the existing commands
     * tied to a player's state need to be reset.
     */
    protected void clearCommandMap() {
        commandByName.clear();
    }

    /**
     * This method creates a new MessageBean instance associated with the player's
     * nickname, initializes state-specific commands, sets the name of the current
     * player state, and assigns the command registry before sending the message.
     * It serves as a utility for handling state transitions and communicating
     * changes effectively.
     */
    private void prepareContext(){
        MessageBean messageBean = new MessageBean(playerFiniteStateMachine.getPlayer().getNickname());
        initializeCommands(messageBean);
        setStateName(messageBean);
        setCommandRegistry(messageBean);
        send(messageBean);
    }

    protected abstract void initializeCommands(MessageBean messageBean);

    /**
     * Registers a command and its associated definition within the command map and command registry.
     * This should be used in every implementation of {@code initializeCommands} method.
     * @param commandDefinition the definition of the command, including metadata such as its name, hints, and keys
     * @param command the command instance to be associated with the specified definition
     */
    protected void initializeCommand(CommandDefinition commandDefinition, Command command) {
        commandRegistry.addCommand(commandDefinition);
        commandByName.put(commandDefinition.getName(), command);
    }

    /**
     * Sets the state name for the specified message bean.
     * @param messageBean the MessageBean object for which the state name will be set(this will cause a state transition
     *                    in the client)
     */
    private void setStateName(MessageBean messageBean) {
        messageBean.setPlayerStateName(playerStateName);
    }

    /**
     * Assigns the command registry to the specified MessageBean instance.
     * @param messageBean the MessageBean instance to which the command registry will be set
     */
    private void setCommandRegistry(MessageBean messageBean) {
        messageBean.setCommandRegistry(commandRegistry);
    }

    public void timerCallBack(){
        MessageBean messageBean = new MessageBean(playerFiniteStateMachine.getPlayerName());
        messageBean.setPrompt("Timer has elapsed");
        send(messageBean);
    }
}
