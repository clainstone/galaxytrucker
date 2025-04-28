package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.controller.playerController.PlayerFiniteStateMachine;
import it.polimi.ingsw.controller.playerController.playerstate.cards.DrawCardShuffleState;
import it.polimi.ingsw.controller.playerController.playerstate.cards.DrawCardState;
import it.polimi.ingsw.exceptions.StillRunningTimerException;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.model.Player.Player;

public class BuildingTurnHandler extends TurnHandler {

    private int startingPlayers;
    private int registeredPlayers;


    public BuildingTurnHandler(GameController gameController) {
        super(gameController);
        startingPlayers=game.getPlayerList().size();
        registeredPlayers=0;
    }

//COSA STAVO FACENDO : STO LEVANDO OGNI SINGOLA TRANSIZIONE ALLO STATO DI WAIT, SI FA PRIMA A LEVARI I COMANDI, COSI LA IL VIEWMODEL RIMANE IN QUELLO STATO
    //E NON DEVO CAMBIARE LA LOGICA DI VISUALIZZAZIONE PER OGNI STATO DI WAIT, INOLTRE SI EVITANO SPAM DI CAMBI DI STATO DA WAIT A NON WAIT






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

    //É QUESTO STATO CHE GESTISCE LE CALLBACK DEI VARI TIMER, MOLTO PIÚ COMODO E CENTRALIZZATO.

    @Override
    public synchronized void handleTurn() {
        Game game = getGameController().getGame();
        Player firstPlayer;
        registeredPlayers++;
        if(registeredPlayers==startingPlayers){
            firstPlayer = game.getFlightRoute().getFirstPlayer();
            firstPlayer.getLock().lock();
            PlayerFiniteStateMachine finiteStateMachine = getGameController().getPlayerFiniteStateMachine(firstPlayer);
            //il prossimo turnHandler viene settato non appena la carta viene girata
            finiteStateMachine.transition(new DrawCardShuffleState(getGameController().getGame(), finiteStateMachine));
            firstPlayer.getLock().unlock();
        }
    }

    @Override
    public void start(){
        GameContextBean gameContextBean = gameController.getGame().getGameContextBean();
        MessageBean messageBean = new MessageBean();
        synchronized (gameContextBean) {
            gameContextBean.setCurrentTimerPosition(1);
            gameContextBean.setFirstDeckHolder("null");
            gameContextBean.setSecondDeckHolder("null");
            gameContextBean.setThirdDeckHolder("null");
        }
        try {
            messageBean.setTriggerTimer(true);
            messageBean.setPrompt("Someone said Start, game has started.");
            sendToAll(messageBean);
            getGameController().getTimer().start();
        } catch (StillRunningTimerException e) {
            throw new RuntimeException(e);
        }
    }
}
