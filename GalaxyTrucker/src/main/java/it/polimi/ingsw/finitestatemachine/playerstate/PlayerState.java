package it.polimi.ingsw.finitestatemachine.playerstate;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.finitestatemachine.Command;
import it.polimi.ingsw.finitestatemachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.messages.MessageWrapper;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.player.Player;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Interface representing the state of a player in a finite state machine (FSM) during the game.
 * The PlayerState defines the behavior and transitions for a player's state.
 */

public abstract class PlayerState {
    private Game game;
    private String name;
    private HashMap<String, Command> commandMap;
    private PlayerFiniteStateMachine playerFiniteStateMachine;
    private Boolean isSuperUser;

    public PlayerState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        this.game = game;
        commandMap = new HashMap<>();
        this.playerFiniteStateMachine = playerFiniteStateMachine;
        isSuperUser = playerFiniteStateMachine.getPlayer().isSuperUser();
    }

    public PlayerState() {
    }

    /*
     ROUTINE DI SISTEMA FATTE DAL SUPERUSER ALL'INIZIO DI UNO STATO (anche niente)
     */
    abstract public void prepareContext();

    /*ROUTINE DI SISTEMA FATTE DAL SUPERUSER ALLA FINE DELLO STATO (anche niente), viene invocato alla fine di un comando
    che fa da frontiera tra uno stato e l'altro. Quando questo metodo termina risveglia tutti i thread dormienti con una notifyAll
    sul lock CommonLock */
    abstract public void changeContext();

    /*
     * Aspetta che il super user ha effettuato la commutazione di contesto nel sistema, poi esegue la transizione al prossimo stato
     * La transizione al prossimo stato é determinata o dalle azioni del super user (ha pescato una carta) oppure é deterministico
     */
    abstract public void waitBeforeTransition();

    /*
     * Aspetta che il superuser abbia preparato il contesto per questo stato(context bean) dopodiché imposta la mappa
     * comandi e notifica al player la possiblitá di poter inserire un comando nel nuovo stato
     */
    abstract public void waitBeforeStart();


    /**
     * Sends and update private attributes of this message only to the player who owns this state
     * An example of private attributes are : prompt to be displayed on screen, playerHand, ship, current firepower,
     * current credits and so on
     *
     * @param message the message to be sent, it contains only deltas about previous state
     */
    public void send(MessageBean message) {
        try {
            message.serialize();
            MessageWrapper messageWrapper = new MessageWrapper(message.getSerializedString());
            game.sendMessage(messageWrapper);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }

    /**
     * Sends and update private attributes of this message to all players. An example of private attributes are : prompt to
     * be displayed on screen, playerHand, ship, current firepower, current credits and so on
     *
     * @param message the message to be sent, it contains only deltas about previous state
     */
    public void sendToAll(MessageBean message) {
        ArrayList<String> promptReceiversList = message.getPromptReceivers();
        promptReceiversList.addAll(getGame().getPlayerNickList()); //getPlayerNickList restituisce la lista di tutti i giocatori in gioco
        send(message);
    }


    public void acceptMessage(InputMessage message) {
        if (commandMap.containsKey(message.getCommand())) {
            commandMap.get(message.getCommand()).execute(message);
        } else {
            MessageBean messageBean = new MessageBean(playerFiniteStateMachine.getPlayer());
            messageBean.setPrompt("Invalid command");
            send(messageBean);
        }
    }

    /**
     * Grants and sends the specified command to all players in this current state.
     *
     * @param commandName the name of the command to be grant
     * @param command     the command to be granted
     */
    public void grantCommandToAllPlayers(String commandName, Command command) {
        MessageBean messageBean = new MessageBean(playerFiniteStateMachine.getPlayer());
        for (Player player : game.getPlayerList()) {
            HashMap<String, Command> playerCommandMap = game.getPlayerCommandMap(player);
            playerCommandMap.put(commandName, command);
            messageBean.addCommand(commandName);
        }
        sendToAll(messageBean);
    }

    /**
     * Grants the specified Command associated with his name to the player that owns this finite state machine,
     * and notify it to the player.
     */
    public void grantCommand(String commandName, Command command) {
        commandMap.put(commandName, command);
        MessageBean messageBean = new MessageBean(playerFiniteStateMachine.getPlayer());
        messageBean.addCommand(commandName);
        send(messageBean);
    }

    /**
     * Clears all players command map
     *
     * @deprecated not thread safe
     */
    public void clearCommandMapToAll() {
        Game game = getGame();
        for (Player player : game.getPlayerList()) {
            HashMap<String, Command> playerCommandMap = game.getPlayerCommandMap(player);
            playerCommandMap.clear();
        }
    }

    /**
     * This is used to clear player's command map
     */
    public void clearCommandMap() {
        commandMap.clear();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public HashMap<String, Command> getCommandMap() {
        return commandMap;
    }

    public PlayerFiniteStateMachine getPlayerFiniteStateMachine() {
        return playerFiniteStateMachine;
    }

    public Boolean isSuperUser() {
        return isSuperUser;
    }

    public void setIsSuperUser(Boolean isSuperUser) {
        this.isSuperUser = isSuperUser;
    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }


}
