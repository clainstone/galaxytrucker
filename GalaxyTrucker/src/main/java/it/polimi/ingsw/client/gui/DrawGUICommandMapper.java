package it.polimi.ingsw.client.gui;

import it.polimi.ingsw.controller.playerController.PlayerStateName;

import java.util.HashMap;

public class DrawGUICommandMapper {

    private static DrawGUICommandMapper instance;
    private final HashMap<PlayerStateName, Runnable> commandMap;


    private DrawGUICommandMapper() {
        commandMap = new HashMap<>();
    }

    public static DrawGUICommandMapper getInstance() {
        if (instance == null)
            instance = new DrawGUICommandMapper();
        return instance;
    }

    public void executeCommand(PlayerStateName playerStateName) {
        if (commandMap.get(playerStateName) != null) {
            commandMap.get(playerStateName).run();
        }
    }


    public void addCommand(PlayerStateName playerStateName, Runnable command) {
        commandMap.put(playerStateName, command);
    }

    public void map() {
        //TODO list of addCommand calls
    }


}
