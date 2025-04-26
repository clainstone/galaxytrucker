package it.polimi.ingsw.controller.playerController.playerstate;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.turnHandler.TurnHandler;
import it.polimi.ingsw.exceptions.LastPlayerException;
import it.polimi.ingsw.exceptions.StillRunningTimerException;
import it.polimi.ingsw.model.Board.FlightRoute;
import it.polimi.ingsw.model.Ship.Ship;
import it.polimi.ingsw.model.Ship.ShipDiscart;
import it.polimi.ingsw.controller.playerController.Command;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.messages.MessageWrapper;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;
import it.polimi.ingsw.model.Player.PlayerHand;
import it.polimi.ingsw.model.components.Cabin;
import it.polimi.ingsw.controller.visitor.TimerVisitor;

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
            MessageWrapper messageWrapper = new MessageWrapper(message.getSerializedString(), message.getMessageId());
            playerFiniteStateMachine.getGameController().sendMessage(messageWrapper);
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
            messageBean.setPrompt("Invalid command, try again");
            send(messageBean);
        }
    }

    /**
     * Grants the specified Command associated with his name to the player that owns this finite state machine,
     * and notify it to the player.
     */
    public void grantCommand(String commandName, Command command) {
        commandMap.put(commandName, command);
    }

    public void acceptTimerVisitor(TimerVisitor timerVisitor) {
        MessageBean messageBean = new MessageBean(getPlayerFiniteStateMachine().getPlayer());
        messageBean.setPrompt("Timer has elapsed");
        send(messageBean); //è necessario effettuare la transizione solo nel caso in cui il giocatore sta ancora costruendo la nave sennò non server
    }

    public void TimerCallBack() {
        //non viene mai chiamata
    }

    /**
     * Checks when a player should be eliminated or not. This function returns true every time a player has been doubled
     * or when he has no sufficient humans in his ship.
     * @return true if the player should be eliminated
     */
    public boolean lossCheck(){
        Ship ship = getShip();
        boolean found = false;
        ArrayList<Cabin> cabins = ship.getCabins();
        if(cabins.isEmpty()) return true;
        for(Cabin cabin : cabins){
            if(!cabin.getCrewMembers().isEmpty()){
                found = true;
                break;
            }
        }
        if(!found) return true;
        return game.getFlightBoard().checkDoubled(getPlayer());
    }


    public Ship getShip(){
        return getPlayer().getShip();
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

    public void setName(String name, MessageBean messageBean) {
        this.name = name;
        Player player = getPlayer();
        player.setPlayerState(name);
        messageBean.setPlayer(player);
    }

    protected void StartNewTimerCommand(InputMessage inputMessage) {
        MessageBean messageBean = new MessageBean(getPlayer());
        messageBean.setMessageId(inputMessage.getMessageId());
        Game game = getGame();
        GameContextBean gameContextBean = getGame().getGameContextBean();
        synchronized (gameContextBean) {
            if (gameContextBean.getCurrentTimerPosition() == game.getFlightBoard().getTimerMaxSlots()) {
                messageBean.setPrompt("The timer is on the last slot, you can't start it again");
                send(messageBean);
                return;
            }
            try {
                playerFiniteStateMachine.getGameController().getTimer().start();
                messageBean.setTriggerTimer(true);
                int oldValue = gameContextBean.getCurrentTimerPosition();
                gameContextBean.setCurrentTimerPosition(oldValue + 1);
                messageBean.setGameContextBean(gameContextBean);
                messageBean.setPrompt("You started the timer");
            } catch (StillRunningTimerException e) {
                messageBean.setPrompt(e.getMessage());
            }
        }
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

    public FlightRoute getFlightRoute() {
        return game.getFlightBoard().getFlightRoute();
    }

    public TurnHandler getTurnHandler() {
        return playerFiniteStateMachine.getGameController().getTurnHandler();
    }

    public GameController getGameController() {
        return playerFiniteStateMachine.getGameController();
    }


}
