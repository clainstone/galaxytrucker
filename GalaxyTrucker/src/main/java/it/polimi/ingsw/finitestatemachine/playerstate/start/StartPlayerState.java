package it.polimi.ingsw.finitestatemachine.playerstate.start;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.finitestatemachine.Command;
import it.polimi.ingsw.finitestatemachine.PlayerFiniteStateMachine;
import it.polimi.ingsw.finitestatemachine.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.beans.ModelStateBean;
import it.polimi.ingsw.model.Game.Game;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents the first state that is assigned to PlayerFiniteStateMachine
 */
@JsonIgnoreProperties(value = {"game", "playerFiniteStateMachine", "modelStateBean"})
public class StartPlayerState extends PlayerState {

    public StartPlayerState() {
    }

    /**
     * Class constructor
     *
     * @param game                     reference to current game
     * @param playerFiniteStateMachine reference to playerFiniteStateMachine
     */
    public StartPlayerState(Game game, PlayerFiniteStateMachine playerFiniteStateMachine) {
        super(game, playerFiniteStateMachine);
        setName("START_STATE");
        waitBeforeStart();
        if (isSuperUser()) prepareContext();
    }

    @Override
    public void prepareContext() {
        getPlayerFiniteStateMachine().getCommonLock().notifyAll();
    }

    @Override
    public void changeContext() {
        getPlayerFiniteStateMachine().getCommonLock().notify();
    }

    public void waitBeforeStart() {
        new Thread(() -> {
            try {
                getPlayerFiniteStateMachine().getCommonLock().wait();
            } catch (InterruptedException e) {
                System.out.println("Interrupted while waiting for common lock");
            }
            Map<String, Command> commandMap = getCommandMap();
            commandMap.put("INITIALIZE", new InitializeCommand());
        }).start();
    }

    public void waitBeforeTransition() {
        new Thread(() -> {
            try {
                getPlayerFiniteStateMachine().getCommonLock().wait();
            } catch (InterruptedException e) {
                System.out.println("Interrupted while waiting for common lock");
            }
            getPlayerFiniteStateMachine().transition(new ChoosingRocketState(getGame(), getPlayerFiniteStateMachine()));
        }).start();
    }

    @Override
    public void acceptMessage(InputMessage message) {
        synchronized (getStatelock()) {
            try {
                Map<String, Command> commandMap = getCommandMap();
                commandMap.get(message.getCommand()).execute(message);
            } catch (NullPointerException e) {
                throw new IllegalStateException("ERROR : Impossible state");
            }
        }
    }

    public class InitializeCommand implements Command {
        public void execute(InputMessage message) {
            ModelStateBean modelStateBean = getModelStateBean();
            modelStateBean = new ModelStateBean(getGame(), getPlayerFiniteStateMachine().getPlayer());
            modelStateBean.setPrompt("The game has been initialized");
            getCommandMap().remove("INITIALIZE"); //questo pattern puó essere utile se non vogliamo far eseguire ad un player lo stesso comando di seguito
            if(isSuperUser()) send(); //only the superUser can send the first ModelStateMessage
            waitBeforeTransition();
            //se é il superuser cambia il contesto per fare la transizione
            //questo tipo di architettura del comando é usato solo in fase di transizione tra stati, sennó non serve
            if (isSuperUser()) changeContext();
        }
    }

}
