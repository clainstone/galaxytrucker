package it.polimi.ingsw.finitestatemachine.playerstate;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.beans.ModelStateBean;
import it.polimi.ingsw.finitestatemachine.Command;
import it.polimi.ingsw.finitestatemachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.messages.Message;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.player.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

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
    private final Object Statelock = new Object();
    private ModelStateBean modelStateBean;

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
     * Sends model state to this player. This is used in the first state and when a players disconnect
     */
    public void send() {
        ModelStateBean modelStateBean = getModelStateBean();
        try {
            modelStateBean.serialize();
            modelStateBean.sendMessage();
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }

    /**
     * Sends and update private attributes of this message only to the player who owns this state
     * An example of private attributes are : prompt to be displayed on screen, playerHand, ship, current firepower,
     * current credits and so on
     * @param message the message to be sent, it contains only deltas about previous state
     */
    public void send(MessageBean message) {
        try {
            message.serialize();
            message.sendMessage();
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }

    /**
     * Sends and update private attributes of this message to all players. An example of private attributes are : prompt to
     * be displayed on screen, playerHand, ship, current firepower, current credits and so on
     * @param message the message to be sent, it contains only deltas about previous state
     */
    public void sendToAll(MessageBean message) {
        ArrayList<String> promptReceiversList = message.getPromptReceivers();
        for(String playerNick : getGame().getPlayerNickList()){
            promptReceiversList.add(playerNick);
        }
        send(message);
    }


    public void acceptMessage(InputMessage message) {
        synchronized (Statelock) {
                if(commandMap.containsKey(message.getCommand())) {
                    commandMap.get(message.getCommand()).execute(message);
                }
                MessageBean messageBean = new MessageBean(playerFiniteStateMachine.getPlayer(), game);
                messageBean.setPrompt("Invalid command");
                send(messageBean);
        }
    }

    /**
     * Grants the specified command to all players in this current state.
     * @param commandName the name of the command to be grant
     * @param command the command to be granted
     */
    public void grantCommandToAllPlayers(String commandName, Command command) {
        Game game = getGame();
        for(Player player : game.getPlayerList()){
            HashMap<String, Command> playerCommandMap = game.getPlayerCommandMap(player);
            playerCommandMap.put(commandName, command);
        }
    }

    public void grantCommand(String commandName, Command command) {
        commandMap.put(commandName, command);
    }

    /**
     * Clears all players command map
     */
    public void clearCommandMapToAll() {
        Game game = getGame();
        for(Player player : game.getPlayerList()){
            HashMap<String, Command> playerCommandMap = game.getPlayerCommandMap(player);
            playerCommandMap.clear();
        }
    }

    public void clearCommandMap(){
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

    public Object getStatelock() {
        return Statelock;
    }

    public ModelStateBean getModelStateBean() {
        return modelStateBean;
    }

    public void setModelStateBean(ModelStateBean modelStateBean) {
        this.modelStateBean = modelStateBean;
    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }


}
