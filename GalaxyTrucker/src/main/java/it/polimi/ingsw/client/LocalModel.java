package it.polimi.ingsw.client;

import it.polimi.ingsw.model.Game.Game;
import it.polimi.ingsw.utils.EventRegistry;


public class LocalModel {
    private static LocalModel instance;
    private Game game;
    private EventRegistry eventRegistry;

/*================================CONSTRUCTORS AREA==================================*/
    private LocalModel() {
        eventRegistry = new EventRegistry();
    }

/*================================PUBBLIC METHODS AREA==================================*/
    public void reset() {
        game = null;
        eventRegistry = new EventRegistry();
    }

/*================================GETTERS AREA==================================*/
    public static LocalModel getInstance() {
        if (instance == null) {
            instance = new LocalModel();
        }
        return instance;
    }

    public Game getGame() {
        return game;
    }

    public EventRegistry getEventRegistry() {
        return eventRegistry;
    }

//*================================SETTERS AREA==================================*/
    public void setGame(Game game) {
        this.game = game;
    }

    public void setEventRegistry(EventRegistry eventRegistry) {
        this.eventRegistry = eventRegistry;
    }


}
