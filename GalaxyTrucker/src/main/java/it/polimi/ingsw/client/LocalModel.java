package it.polimi.ingsw.client;

import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.utils.EventRegistry;


public class LocalModel {
    private Game game;
    private EventRegistry eventRegistry;

    private static LocalModel instance;

    private LocalModel() {
        eventRegistry = new EventRegistry();
    }

    public static LocalModel getInstance() {
        if(instance == null) {
            instance = new LocalModel();
        }
        return instance;
    }

    public void reset() {
        game = null;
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
