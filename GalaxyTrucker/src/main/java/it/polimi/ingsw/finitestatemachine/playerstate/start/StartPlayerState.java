package it.polimi.ingsw.finitestatemachine.playerstate.start;

import it.polimi.ingsw.finitestatemachine.Command;
import it.polimi.ingsw.finitestatemachine.playerstate.PlayerState;
import it.polimi.ingsw.messages.InputMessage;
import it.polimi.ingsw.messages.ModelStateMessage;
import it.polimi.ingsw.model.Game.Game;

import java.util.HashMap;
import java.util.Map;

public class StartPlayerState implements PlayerState {

    private Game game;
    private String name;
    private Map<String, Command> commandMap;

    // FUNCTIONAL INTERFACE : STARTCOMMAND
    private final Command startCommand = (message) -> {
        //fa cose
        ModelStateMessage modelStateMessage = new ModelStateMessage(game);
        try {
            modelStateMessage.serialize();
            modelStateMessage.registerAll("Il model del gioco é stato creato!");
            modelStateMessage.sendMessage();
            //bisogna invocare la prossima transizione
        } catch (Exception e) {
            System.out.println("error serializing ModelStateMessage");
        }

    };

    public StartPlayerState() {
    }

    public StartPlayerState(Game game) {
        this.game = game;
        name = "START_STATE";
        commandMap = new HashMap<>();
        commandMap.put("START", startCommand);
    }

    @Override
    public void enter() {

    }

    @Override
    public void acceptMessage(InputMessage message) {
        commandMap.get(message.getCommand()).execute(message);
    }

    @Override
    public void exit() {

    }

    @Override
    public String getName() {
        return name;
    }
}
