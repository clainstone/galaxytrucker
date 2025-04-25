package it.polimi.ingsw.controller.playerController.playerstate.start;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.PlayerState;
import it.polimi.ingsw.exceptions.StillRunningTimerException;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.model.Game.Game;

/**
 * Represents the first state that is assigned to PlayerFiniteStateMachine
 */
@JsonIgnoreProperties(value = {"game", "playerFiniteStateMachine", "modelStateBean"})
public class StartPlayerState extends PlayerState {

    public StartPlayerState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        MessageBean messageBean = new MessageBean(getPlayer());
        //each time the state changes the name to be sent to the views is set
        setName("START", messageBean);
        grantCommand("START_COMMAND", this::StartGameCommand);
        messageBean.addCommand("START_COMMAND");
        messageBean.setPrompt("Say start to start the game");
        synchronized (getGame().getGameContextBean()) {
            messageBean.setGameContextBean(getGame().getGameContextBean());
        }
        send(messageBean);
    }


    private void StartGameCommand(InputMessage inputMessage) {
        GameContextBean gameContextBean = getGame().getGameContextBean();
        synchronized (gameContextBean) {
            Boolean someoneSaidStart = getGame().getGameContextBean().getSomeoneSaidStart();
            MessageBean messageBean = new MessageBean(getPlayer());
            if (!someoneSaidStart) {
                messageBean.setPrompt("Someone said Start, game has started.");
                //This command below means that this prompt will arrive to alle players
                sendToAll(messageBean);
                gameContextBean.setSomeoneSaidStart(true);
                //GUARDA QUI----------------------------------
                //queste qui sotto sono tutte cose che sono fatte dal turnHandler
                /*
                if(!getGame().isTrial()) {gameContextBean.setCurrentTimerPosition(1);}
                gameContextBean.setFirstDeckHolder("null");
                gameContextBean.setSecondDeckHolder("null");
                gameContextBean.setThirdDeckHolder("null");
                initializeLastPlacedComponents(gameContextBean);
                */
                //playerFiniteStateMachine.getGameController().getTimer().start(); NON VA BENE, VIENE FATTO DIRETTAMENTE DAL TURNHANDLER
                getTurnHandler().handleTurn();
            } else {
                messageBean.setPrompt("Someone already said 'Start'");
                send(messageBean);
                return;
            }
        }
        //INSERIRE IL SOSTITUTO DI TRANSITION ALL PLAYERS
    }
}
