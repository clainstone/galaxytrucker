package it.polimi.ingsw.view.gui;

import it.polimi.ingsw.beans.StatusCode;
import it.polimi.ingsw.controller.playerController.PlayerStateName;
import it.polimi.ingsw.utils.Event;
import it.polimi.ingsw.view.CommandRegistry;
import it.polimi.ingsw.view.Draw;

import java.util.ArrayList;

public class DrawGUI implements Draw {


    @Override
    public void showError(String error) {

    }

    @Override
    public void renderCurrentState(PlayerStateName stateName) {

    }

    @Override
    public void executeDrawCommand(String command) {

    }

    @Override
    public void renderLastDrawCommand() {

    }

    @Override
    public void showHelpMessage(CommandRegistry remoteCommandRegistry, CommandRegistry localCommandRegistry, PlayerStateName stateName) {

    }

    @Override
    public void displayUpdate(String prompt, PlayerStateName playerStateName, CommandRegistry remoteCommandRegistry, CommandRegistry localCommandRegistry, StatusCode statusCode, Integer messageID, ArrayList<Event> eventsToBeShown) {

    }


    @Override
    public void drawStart() {

    }
}
