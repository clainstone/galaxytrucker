package it.polimi.ingsw.model.finitestatemachine.playerstate;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.model.Ship.ShipDiscart;
import it.polimi.ingsw.model.finitestatemachine.Command;
import it.polimi.ingsw.model.finitestatemachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.messages.MessageWrapper;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.player.Player;
import it.polimi.ingsw.model.player.PlayerHand;
import it.polimi.ingsw.visitor.TimerVisitor;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Interface representing the state of a player in a finite state machine (FSM) during the game.
 * The PlayerState defines the behavior and transitions for a player's state.
 */

public abstract class PlayerState {
    protected Game game;
    private String name;
    private HashMap<String, Command> commandMap;
    protected PlayerFiniteStateMachine playerFiniteStateMachine;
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
        for (Player player : game.getPlayerList()) {
            HashMap<String, Command> playerCommandMap = game.getPlayerCommandMap(player);
            playerCommandMap.put(commandName, command);
        }
    }

    /**
     * Grants the specified Command associated with his name to the player that owns this finite state machine,
     * and notify it to the player.
     */
    public void grantCommand(String commandName, Command command) {
        commandMap.put(commandName, command);
    }

    /**
     * Clears all players command map
     * not thread safe
     */
    public void clearCommandMapToAll() {
        Game game = getGame();
        for (Player player : game.getPlayerList()) {
            HashMap<String, Command> playerCommandMap = game.getPlayerCommandMap(player);
            playerCommandMap.clear();
        }
    }

    public void acceptTimerVisitor(TimerVisitor timerVisitor) {
        MessageBean messageBean = new MessageBean(getPlayerFiniteStateMachine().getPlayer());
        messageBean.setPrompt("Timer has elapsed");
        send(messageBean); //è necessario effettuare la transizione solo nel caso in cui il giocatore sta ancora costruendo la nave sennò non server
    }

    public void TimerCallBack() {
        //non viene mai chiamata
    }

    public Boolean validCoordinates(int x, int y) {
        int height = game.getShipHeight();
        int width = game.getShipWidth();
        return (x > 0 && x <= width && y > 0 && y <= height);
    }

    public Player getPlayer(){
        return playerFiniteStateMachine.getPlayer();
    }

    public String getPlayerNick(){
        return getPlayer().getNickname();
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

    public PlayerHand getPlayerHand() {
        return getPlayer().getPlayerHand();
    }

    public ShipDiscart getShipDiscart() {
        return game.getShipByPlayer(getPlayer()).getShipdiscart();
    }


}
