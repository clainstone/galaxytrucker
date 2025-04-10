package it.polimi.ingsw.finitestatemachine.playerstate.start;

import it.polimi.ingsw.finitestatemachine.playerstate.PlayerState;
import it.polimi.ingsw.messages.Message;
import it.polimi.ingsw.model.Game.Game;

public class startPlayerState implements PlayerState {

    public startPlayerState() {}

    @Override
    public void enter() {

    }
    @Override
    public void acceptMessage(Message message) {

    }

    @Override
    public void exit() {

    }

    @Override
    public String getName() {
        return name;
    }
}
