package it.polimi.ingsw.controller.turnHandler;

import it.polimi.ingsw.beans.MessageBean;
import it.polimi.ingsw.controller.GameController;
import it.polimi.ingsw.model.Card.Criterion;
import it.polimi.ingsw.model.Card.Penalty;

import java.util.ArrayList;
import java.util.HashMap;

public class CombatZoneTurnHandler extends TurnHandler {
    private int criterionIndex;
    private Criterion currentCriterion;
    private Penalty currentPenalty;

    public CombatZoneTurnHandler(GameController gameController, TurnHandlerContainer turnHandlerContainer) {
        super(gameController, turnHandlerContainer);
       criterionIndex = 0;
    }

    @Override
    protected void handle() {

    }

    @Override
    public void start() {
        Criterion firstCriterion = game.getAttributeExtractorVisitor().getCriterionList().get(0);
        synchronized (game.getGameContextBean()){
            game.getGameContextBean().setCurrentCriterion(firstCriterion);
        }
        MessageBean messageBean = new MessageBean();
        messageBean.setGameContextBean(game.getGameContextBean());
        //riparti qui
    }


}
