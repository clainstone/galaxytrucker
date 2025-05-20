package it.polimi.ingsw.view;

import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.model.Game.Game;

/**
 * Wrapper class for local game instance.
 */
public class ViewModel {
    private Game game;

    public ViewModel() {
    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }

}
