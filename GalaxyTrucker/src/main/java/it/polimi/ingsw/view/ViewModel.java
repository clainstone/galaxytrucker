package it.polimi.ingsw.view;

import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.model.Game.Game;

/**
 * Wrapper class for local game instance.
 */
public class ViewModel {
    private Game game;

    private AttributeExtractorVisitor attributeExtractorVisitor;

    public ViewModel(Game game) {
        this.game = game;
        this.attributeExtractorVisitor = new AttributeExtractorVisitor(game);
    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }

    public AttributeExtractorVisitor getAttributeExtractorVisitor() {
        return attributeExtractorVisitor;
    }

    public void setAttributeExtractorVisitor(AttributeExtractorVisitor attributeExtractorVisitor) {
        this.attributeExtractorVisitor = attributeExtractorVisitor;
    }
}
