package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.GameContextBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.exceptions.StillRunningTimerException;

public class BuildingTurnHandler extends TurnHandler {

    public BuildingTurnHandler(GameController gameController) {
        super(gameController);
        GameContextBean gameContextBean = gameController.getGame().getGameContextBean();
        synchronized (gameContextBean) {
            gameContextBean.setCurrentTimerPosition(1);
            gameContextBean.setFirstDeckHolder("null");
            gameContextBean.setSecondDeckHolder("null");
            gameContextBean.setThirdDeckHolder("null");
        }
        try {
            getGameController().getTimer().start();
        } catch (StillRunningTimerException e) {
            throw new RuntimeException(e);
        }
    }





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
    public void handleTurn() {

    }
}
