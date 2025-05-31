package it.polimi.ingsw.view;

import it.polimi.ingsw.controller.visitor.AttributeExtractorVisitor;
import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.utils.EventRegistry;

/**
 * Wrapper class for local game instance.
 */
public class ViewModel {
    private Game game;
    private EventRegistry eventRegistry;

    public ViewModel() {
        eventRegistry = new EventRegistry();
    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }


    public EventRegistry getEventRegistry() {
        return eventRegistry;
    }

    public void setEventRegistry(EventRegistry eventRegistry) {
        this.eventRegistry = eventRegistry;
    }


}
